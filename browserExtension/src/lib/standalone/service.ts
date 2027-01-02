// The standalone vault session: a direct Bitwarden/Vaultwarden account in the
// extension, no desktop app needed. The encrypted sync payload, tokens and
// the wrapped user key live in the extension-origin IndexedDB (content
// scripts cannot read it, unlike storage.local); the user key itself lives
// only in memory and, to survive service-worker restarts, in
// storage.session. The master password is never stored.
import { fromBase64, randomBytes, toBase64, utf8 } from "@keyvault/browser-shared/bytes";
import type { ExtensionStatus } from "../background/api";
import { CallFailure } from "../background/calls";
import type { Capability, RequestOf, RequestType, ResponseOf } from "../protocol/messages";
import { ProtocolError } from "../protocol/session";
import { ApiError, BitwardenApi, serverEndpoints, TwoFactorRequired, field, type FetchFn } from "./api";
import {
  decryptEncString,
  deriveMasterKey,
  encryptBytes,
  encodedKeyBytes,
  generatePassword,
  masterPasswordHash,
  parseEncString,
  parseVaultKey,
  pbkdf2Sha256,
  stretchMasterKey,
  totpCode,
  type KdfConfig,
  type VaultKey,
} from "./crypto";
import {
  attachPasskeyPayload,
  decryptSync,
  fillCard,
  fillIdentity,
  fillLogin,
  itemMatchesUrl,
  listLinks,
  passkeyAssertion,
  passkeyCreate,
  saveLoginPayload,
  searchLogins,
  suggestCards,
  suggestIdentities,
  suggestKeys,
  suggestLogins,
  updatePasskeyCounterPayload,
  safeDetail,
  UntrustedAccountKeysError,
  type AccountKeysVerifier,
  type DecryptedVault,
  type VaultItem,
  type VaultPasskey,
} from "./vault";

const STORAGE_KEY = "keyvaultStandalone";
const SESSION_KEY = "keyvaultStandaloneSession";
const DEFAULT_LOCK_MINUTES = 30;
const MAX_PIN_ATTEMPTS = 5;

export interface StandaloneStorage {
  get(key: string): Promise<Record<string, unknown>>;
  set(items: Record<string, unknown>): Promise<void>;
  remove(key: string): Promise<void>;
}

interface StoredAccount {
  version: 1;
  server: string;
  email: string;
  deviceId: string;
  kdf: KdfConfig;
  salt: string;
  /** The user key wrapped by the stretched master key (profile `key`). */
  wrappedUserKey: string;
  accessToken: string;
  refreshToken: string;
  expiresAt: number;
  /** The last /api/sync payload, still encrypted. */
  sync: unknown;
  syncAt: number;
  pin?: { salt: string; wrapped: string; attempts: number };
  lockTimeoutMinutes: number;
  neverSaveHosts: string[];
}

export interface StandaloneDeps {
  storage: StandaloneStorage;
  sessionStorage: StandaloneStorage | null | Promise<StandaloneStorage | null>;
  onStatus(status: ExtensionStatus | null): void;
  /** Opens the toolbar popup so the user can type the master password. */
  openPopup(): Promise<void>;
  /** Verifies signed v2 account keys in the native crypto core. */
  verifyAccountKeys?: AccountKeysVerifier;
  fetchFn?: FetchFn;
}

export interface StandaloneInfo {
  account: { server: string; email: string } | null;
  locked: boolean;
  pinAvailable: boolean;
  lockTimeoutMinutes: number;
  syncAt: number | null;
}

const SUPPORTED: ReadonlySet<Capability> = new Set([
  "passkeys",
  "save",
  "links",
  "cards",
  "identities",
  "keys",
  "totp_step",
  "save_preview",
]);

export class StandaloneVault {
  private account: StoredAccount | null = null;
  private vault: DecryptedVault | null = null;
  private userKey: VaultKey | null = null;
  private generation = 0;
  private vaultRevision = 0;
  private lastActiveAt = 0;
  private lockTimer: ReturnType<typeof setTimeout> | null = null;
  private readonly handles = new Map<string, { item: VaultItem; passkey?: VaultPasskey }>();
  private readonly handleByKey = new Map<string, string>();
  /** Handles minted before a service-worker restart, restored from session storage. */
  private restoredHandles: [string, string][] = [];
  private unlockWaiters: { resolve(): void; reject(error: Error): void }[] = [];
  private syncInFlight: Promise<void> | null = null;
  private syncAgain = false;
  private sessionArea: StandaloneStorage | null | undefined;

  constructor(private readonly deps: StandaloneDeps) {}

  /** Whether a standalone account exists; the facade then prefers it over pairing. */
  get active(): boolean {
    return this.account !== null;
  }

  get snapshot(): ExtensionStatus | null {
    if (this.account === null) return null;
    if (this.vault !== null) return { kind: "unlocked" };
    return {
      kind: "locked",
      unlocking: false,
      standalone: {
        server: this.account.server,
        email: this.account.email,
        pinAvailable: this.account.pin !== undefined,
      },
    };
  }

  get sessionId(): number | null {
    return this.account === null ? null : this.generation;
  }

  get info(): StandaloneInfo {
    return {
      account: this.account === null ? null : { server: this.account.server, email: this.account.email },
      locked: this.vault === null,
      pinAvailable: this.account?.pin !== undefined,
      lockTimeoutMinutes: this.account?.lockTimeoutMinutes ?? DEFAULT_LOCK_MINUTES,
      syncAt: this.account?.syncAt ?? null,
    };
  }

  supports(capability: Capability): boolean {
    return this.account !== null && SUPPORTED.has(capability);
  }

  vaultGuard(): () => boolean {
    const generation = this.generation;
    const revision = this.vaultRevision;
    return () => this.vault !== null && this.generation === generation && this.vaultRevision === revision;
  }

  /** Loads the stored account and, if the session still holds the user key, unlocks. */
  async init(): Promise<void> {
    const stored = (await this.deps.storage.get(STORAGE_KEY))[STORAGE_KEY] as StoredAccount | undefined;
    if (stored === undefined || stored.version !== 1) return;
    this.account = stored;
    const session = await this.session();
    const sessionValue = session === null ? undefined : (await session.get(SESSION_KEY))[SESSION_KEY];
    if (typeof sessionValue === "object" && sessionValue !== null) {
      const { userKey, lastActiveAt, handles } = sessionValue as {
        userKey?: string;
        lastActiveAt?: number;
        handles?: [string, string][];
      };
      if (Array.isArray(handles)) {
        this.restoredHandles = handles.filter(
          (entry): entry is [string, string] =>
            Array.isArray(entry) && typeof entry[0] === "string" && typeof entry[1] === "string",
        );
      }
      const bytes = typeof userKey === "string" ? fromBase64(userKey) : null;
      const idleMs = Date.now() - (lastActiveAt ?? 0);
      const timeoutMs = stored.lockTimeoutMinutes * 60_000;
      if (bytes !== null && (timeoutMs === 0 || idleMs < timeoutMs)) {
        try {
          await this.setUnlocked(parseVaultKey(bytes), stored.sync, false);
          return;
        } catch (error) {
          console.error("KeyVault standalone: session restore failed", safeDetail(error));
          await session?.remove(SESSION_KEY).catch(() => undefined);
        }
      }
    }
    this.emit();
  }

  /**
   * Signs in directly: prelogin → KDF → token grant (2FA when asked) → sync.
   * Returns the 2FA provider ids instead of throwing when a code is needed.
   */
  async login(args: {
    server: string;
    email: string;
    password: string;
    twoFactorToken?: string;
    twoFactorProvider?: number;
  }): Promise<{ twoFactor?: number[] }> {
    const endpoints = serverEndpoints(args.server);
    const email = args.email.trim().toLowerCase();
    const deviceId = this.account?.deviceId ?? crypto.randomUUID();
    const api = new BitwardenApi(endpoints, deviceId, this.deps.fetchFn);
    let prelogin;
    try {
      prelogin = await api.prelogin(email);
    } catch (error) {
      throw loginFailure(error);
    }
    const masterKey = await deriveMasterKey(args.password, prelogin.salt, prelogin.kdf);
    const passwordHash = await masterPasswordHash(masterKey, args.password);
    let token;
    try {
      token = await api.passwordToken({
        email,
        passwordHash,
        ...(args.twoFactorToken !== undefined
          ? {
              twoFactor: {
                provider: args.twoFactorProvider ?? 0,
                token: args.twoFactorToken,
                remember: true,
              },
            }
          : {}),
      });
    } catch (error) {
      if (error instanceof TwoFactorRequired) return { twoFactor: error.providers };
      throw loginFailure(error);
    }
    const sync = await api.sync(token.accessToken).catch((error: unknown) => {
      throw loginFailure(error);
    });
    const wrappedUserKey = token.key ?? (field(field(sync, "profile"), "key") as string | undefined);
    if (typeof wrappedUserKey !== "string") {
      console.error("KeyVault standalone: login sync carried no wrapped user key");
      throw new CallFailure("standalone_no_user_key");
    }
    const userKey = await this.unwrapUserKey(masterKey, wrappedUserKey);
    // Decrypt before persisting: a vault that cannot be read must not leave a
    // stored account behind that fails the same way at every unlock.
    const vault = await decryptSync(sync, userKey, this.deps.verifyAccountKeys).catch((error: unknown) => {
      throw decryptFailure(error);
    });
    this.account = {
      version: 1,
      server: endpoints.base,
      email,
      deviceId,
      kdf: prelogin.kdf,
      salt: prelogin.salt,
      wrappedUserKey,
      accessToken: token.accessToken,
      refreshToken: token.refreshToken,
      expiresAt: token.expiresAt,
      sync,
      syncAt: Date.now(),
      lockTimeoutMinutes: this.account?.lockTimeoutMinutes ?? DEFAULT_LOCK_MINUTES,
      neverSaveHosts: this.account?.neverSaveHosts ?? [],
    };
    await this.persist().catch((error: unknown) => {
      this.account = null;
      throw stageFailure("standalone_store_failed", error);
    });
    await this.setUnlocked(userKey, sync, true, vault);
    return {};
  }

  async unlockWithPassword(password: string): Promise<void> {
    const account = this.requireAccount();
    const masterKey = await deriveMasterKey(password, account.salt, account.kdf);
    let userKey: VaultKey;
    try {
      userKey = await this.unwrapUserKey(masterKey, account.wrappedUserKey);
    } catch (error) {
      // An authentication failure means the password is wrong; anything else
      // (an unsupported key shape) keeps its specific code.
      if (error instanceof CallFailure && error.code.includes(":auth")) {
        throw new CallFailure("standalone_wrong_password");
      }
      throw error;
    }
    await this.setUnlocked(userKey, account.sync, true).catch((error: unknown) => {
      throw decryptFailure(error);
    });
    void this.syncNow().catch(() => undefined);
  }

  async unlockWithPin(pin: string): Promise<void> {
    const account = this.requireAccount();
    if (account.pin === undefined) throw new CallFailure("standalone_no_pin");
    if (account.pin.attempts >= MAX_PIN_ATTEMPTS) {
      account.pin = undefined;
      await this.persist();
      this.emit();
      throw new CallFailure("standalone_pin_disabled");
    }
    const salt = fromBase64(account.pin.salt) ?? new Uint8Array(16);
    const pinKey = await stretchMasterKey(await pbkdf2Sha256(utf8(pin), salt, 600_000));
    const enc = parseEncString(account.pin.wrapped);
    if (enc === null) throw new CallFailure("standalone_no_pin");
    let bytes: Uint8Array;
    try {
      bytes = await decryptEncString(enc, pinKey);
    } catch {
      account.pin.attempts += 1;
      await this.persist();
      throw new CallFailure("standalone_wrong_pin");
    }
    account.pin.attempts = 0;
    await this.persist();
    let userKey: VaultKey;
    try {
      userKey = parseVaultKey(bytes);
    } catch (error) {
      throw stageFailure("standalone_unwrap_failed", error, `pin-wrapped key is ${bytes.length} bytes`);
    }
    await this.setUnlocked(userKey, account.sync, true).catch((error: unknown) => {
      throw decryptFailure(error);
    });
    void this.syncNow().catch(() => undefined);
  }

  /** Sets or clears the PIN that wraps the user key for quick unlock. */
  async setPin(pin: string | null): Promise<void> {
    const account = this.requireAccount();
    if (pin === null) {
      account.pin = undefined;
    } else {
      if (this.userKey === null) throw new ProtocolError("vault_locked");
      if (pin.length < 4) throw new CallFailure("standalone_pin_too_short");
      const salt = randomBytes(16);
      const pinKey = await stretchMasterKey(await pbkdf2Sha256(utf8(pin), salt, 600_000));
      account.pin = {
        salt: toBase64(salt),
        wrapped: await encryptBytes(encodedKeyBytes(this.userKey), pinKey),
        attempts: 0,
      };
    }
    await this.persist();
    this.emit();
  }

  async setLockTimeout(minutes: number): Promise<void> {
    const account = this.requireAccount();
    account.lockTimeoutMinutes = Math.max(0, Math.min(24 * 60, Math.floor(minutes)));
    await this.persist();
    this.armLockTimer();
  }

  async lock(): Promise<void> {
    this.vault = null;
    this.userKey = null;
    this.handles.clear();
    this.handleByKey.clear();
    this.vaultRevision++;
    if (this.lockTimer !== null) clearTimeout(this.lockTimer);
    this.lockTimer = null;
    const session = await this.session();
    await session?.remove(SESSION_KEY).catch(() => undefined);
    this.emit();
  }

  async logout(): Promise<void> {
    await this.lock();
    this.account = null;
    this.generation++;
    await this.deps.storage.remove(STORAGE_KEY).catch(() => undefined);
    this.emit();
  }

  /**
   * Refreshes the token when needed and re-syncs; re-decrypts when unlocked.
   * Concurrent callers share one run; a call during a run queues one more,
   * so a write that lands mid-sync is not missed. The new payload is
   * verified/decrypted before it replaces the stored one.
   */
  async syncNow(): Promise<void> {
    if (this.syncInFlight !== null) {
      this.syncAgain = true;
      return this.syncInFlight;
    }
    const run = (async () => {
      do {
        this.syncAgain = false;
        await this.syncOnce();
      } while (this.syncAgain);
    })();
    this.syncInFlight = run;
    try {
      await run;
    } finally {
      if (this.syncInFlight === run) this.syncInFlight = null;
    }
  }

  private async syncOnce(): Promise<void> {
    const account = this.requireAccount();
    const api = this.api();
    if (account.expiresAt - 60_000 < Date.now()) {
      const token = await api.refreshToken(account.refreshToken);
      account.accessToken = token.accessToken;
      account.refreshToken = token.refreshToken;
      account.expiresAt = token.expiresAt;
    }
    const sync = await api.sync(account.accessToken);
    let vault: DecryptedVault | null = null;
    if (this.userKey !== null) {
      vault = await decryptSync(sync, this.userKey, this.deps.verifyAccountKeys).catch((error: unknown) => {
        throw decryptFailure(error);
      });
    }
    account.sync = sync;
    account.syncAt = Date.now();
    const wrapped = field(field(sync, "profile"), "key");
    if (typeof wrapped === "string") account.wrappedUserKey = wrapped;
    await this.persist();
    if (vault !== null) {
      this.vault = vault;
      this.vaultRevision++;
      this.rebindHandles();
      this.emit();
    }
  }

  /**
   * Asks the user to unlock: opens the popup and waits. Resolves once
   * unlocked; rejects `cancelled` on abort or after three minutes.
   */
  unlock(signal?: AbortSignal): Promise<void> {
    if (this.vault !== null) return Promise.resolve();
    if (this.account === null) return Promise.reject(new CallFailure("disconnected"));
    return new Promise<void>((resolve, reject) => {
      const waiter = {
        resolve: () => {
          cleanup();
          resolve();
        },
        reject: (error: Error) => {
          cleanup();
          reject(error);
        },
      };
      const timer = setTimeout(() => waiter.reject(new ProtocolError("vault_locked")), 180_000);
      const onAbort = () => waiter.reject(new ProtocolError("cancelled"));
      const cleanup = () => {
        clearTimeout(timer);
        signal?.removeEventListener("abort", onAbort);
        this.unlockWaiters = this.unlockWaiters.filter((it) => it !== waiter);
      };
      signal?.addEventListener("abort", onAbort, { once: true });
      this.unlockWaiters.push(waiter);
      void this.deps.openPopup().catch(() => undefined);
    });
  }

  /** Answers a protocol request from the local vault. */
  async request<T extends RequestType>(type: T, fields: RequestOf<T>, signal?: AbortSignal): Promise<ResponseOf<T>> {
    if (signal?.aborted) throw new ProtocolError("cancelled");
    this.touch();
    if (type === "generate") return { password: generatePassword() } as ResponseOf<T>;
    const vault = this.vault;
    if (vault === null) throw new ProtocolError("vault_locked");
    const handleFor = (item: VaultItem, passkey?: VaultPasskey) => this.handleFor(item, passkey);
    switch (type) {
      case "suggest": {
        const req = fields as RequestOf<"suggest">;
        const host = hostOf(req.url);
        const blocked = host !== null && (this.account?.neverSaveHosts.includes(host) ?? false);
        const items = blocked ? [] : suggestLogins(vault, req.url, req.rp_id, req.kinds, handleFor);
        return { blocked, save_blocked: blocked, truncated: false, items } as ResponseOf<T>;
      }
      case "search": {
        const req = fields as RequestOf<"search">;
        return {
          blocked: false,
          truncated: false,
          items: searchLogins(vault, req.query, req.url, handleFor),
        } as ResponseOf<T>;
      }
      case "list_links": {
        const req = fields as RequestOf<"list_links">;
        return listLinks(vault, req.query, req.offset ?? 0) as ResponseOf<T>;
      }
      case "fill": {
        const req = fields as RequestOf<"fill">;
        const item = this.itemFor(req.handle);
        return (await fillLogin(item, req.totp === true)) as ResponseOf<T>;
      }
      case "totp":
      case "totp_step": {
        const req = fields as RequestOf<"totp">;
        const item = this.itemFor(req.handle);
        if (item.login?.totp === undefined) throw new ProtocolError("not_supported");
        return { code: await totpCode(item.login.totp) } as ResponseOf<T>;
      }
      case "suggest_cards": {
        const req = fields as RequestOf<"suggest_cards">;
        return suggestCards(vault, req.offset, req.include_details === true, handleFor) as ResponseOf<T>;
      }
      case "fill_card": {
        const req = fields as RequestOf<"fill_card">;
        return fillCard(this.itemFor(req.handle)) as ResponseOf<T>;
      }
      case "suggest_identities": {
        const req = fields as RequestOf<"suggest_identities">;
        return suggestIdentities(
          vault,
          req.fields,
          req.offset,
          req.include_details === true,
          handleFor,
        ) as ResponseOf<T>;
      }
      case "fill_identity": {
        const req = fields as RequestOf<"fill_identity">;
        return { values: fillIdentity(this.itemFor(req.handle), req.fields) } as ResponseOf<T>;
      }
      case "suggest_keys": {
        const req = fields as RequestOf<"suggest_keys">;
        return suggestKeys(vault, req.kind, handleFor) as ResponseOf<T>;
      }
      case "fill_key": {
        const req = fields as RequestOf<"fill_key">;
        const item = this.itemFor(req.handle);
        if (item.sshKey?.publicKey === undefined) throw new ProtocolError("not_supported");
        return { public_key: item.sshKey.publicKey, name: item.name } as ResponseOf<T>;
      }
      case "save_preview":
        return {} as ResponseOf<T>;
      case "never_save": {
        const req = fields as RequestOf<"never_save">;
        const host = hostOf(req.url);
        if (host !== null && this.account !== null && !this.account.neverSaveHosts.includes(host)) {
          this.account.neverSaveHosts.push(host);
          await this.persist();
        }
        return {} as ResponseOf<T>;
      }
      case "save": {
        const req = fields as RequestOf<"save">;
        await this.saveLogin(req).catch((error: unknown) => {
          throw writeFailure(error);
        });
        return {} as ResponseOf<T>;
      }
      case "passkey_get": {
        const req = fields as RequestOf<"passkey_get">;
        return { credential: await this.passkeyGet(req) } as ResponseOf<T>;
      }
      case "passkey_create": {
        const req = fields as RequestOf<"passkey_create">;
        return {
          credential: await this.passkeyCreate(req).catch((error: unknown) => {
            throw writeFailure(error);
          }),
        } as ResponseOf<T>;
      }
      default:
        throw new ProtocolError("not_supported");
    }
  }

  // region Internals

  private requireAccount(): StoredAccount {
    if (this.account === null) throw new CallFailure("disconnected");
    return this.account;
  }

  private api(): BitwardenApi {
    const account = this.requireAccount();
    return new BitwardenApi(serverEndpoints(account.server), account.deviceId, this.deps.fetchFn);
  }

  /**
   * Unwraps the user key with the stretched master key. Failures carry a
   * specific code with secret-free detail (EncString type, unwrapped length);
   * an authentication failure is tagged `auth` so unlock can call it a wrong
   * password.
   */
  private async unwrapUserKey(masterKey: Uint8Array, wrapped: string): Promise<VaultKey> {
    const enc = parseEncString(wrapped);
    if (enc === null) throw new CallFailure("standalone_no_user_key");
    const stretched = await stretchMasterKey(masterKey);
    let bytes: Uint8Array;
    try {
      bytes = await decryptEncString(enc, stretched);
    } catch (error) {
      const auth =
        error instanceof Error &&
        (error.message.includes("MAC mismatch") ||
          error.message.includes("authentication failed") ||
          error.name === "OperationError");
      throw stageFailure("standalone_unwrap_failed", error, `${auth ? "auth, " : ""}EncString type ${enc.type}`);
    }
    try {
      return parseVaultKey(bytes);
    } catch (error) {
      throw stageFailure(
        "standalone_unwrap_failed",
        error,
        `EncString type ${enc.type}, unwrapped ${bytes.length} bytes`,
      );
    }
  }

  private async setUnlocked(
    userKey: VaultKey,
    sync: unknown,
    storeSession: boolean,
    preDecrypted?: DecryptedVault,
  ): Promise<void> {
    this.userKey = userKey;
    this.vault = preDecrypted ?? (await decryptSync(sync, userKey, this.deps.verifyAccountKeys));
    this.generation++;
    this.rebindHandles();
    this.lastActiveAt = Date.now();
    if (storeSession) await this.storeSession();
    this.armLockTimer();
    const waiters = this.unlockWaiters;
    this.unlockWaiters = [];
    for (const waiter of waiters) waiter.resolve();
    this.emit();
  }

  private async storeSession(): Promise<void> {
    const session = await this.session();
    if (session === null || this.userKey === null) return;
    await session
      .set({
        [SESSION_KEY]: {
          userKey: toBase64(encodedKeyBytes(this.userKey)),
          lastActiveAt: this.lastActiveAt,
          // Handles the inline menu/popup already show must survive a
          // service-worker restart, or clicking a shown item fills nothing.
          handles: [...this.handleByKey.entries()].map(([key, handle]) => [handle, key]),
        },
      })
      .catch(() => undefined);
  }

  private async session(): Promise<StandaloneStorage | null> {
    if (this.sessionArea === undefined) {
      this.sessionArea = await Promise.resolve(this.deps.sessionStorage).catch(() => null);
    }
    return this.sessionArea;
  }

  private async persist(): Promise<void> {
    if (this.account !== null) await this.deps.storage.set({ [STORAGE_KEY]: this.account });
  }

  private emit(): void {
    this.deps.onStatus(this.snapshot);
  }

  private touch(): void {
    if (this.vault === null) return;
    const now = Date.now();
    if (now - this.lastActiveAt > 30_000) {
      this.lastActiveAt = now;
      void this.storeSession();
      this.armLockTimer();
    }
  }

  private armLockTimer(): void {
    if (this.lockTimer !== null) clearTimeout(this.lockTimer);
    this.lockTimer = null;
    const minutes = this.account?.lockTimeoutMinutes ?? 0;
    if (this.vault === null || minutes === 0) return;
    this.lockTimer = setTimeout(() => void this.lock(), minutes * 60_000);
  }

  private handleFor(item: VaultItem, passkey?: VaultPasskey): string {
    const key = passkey === undefined ? item.id : `${item.id}:${passkey.credentialId}`;
    let handle = this.handleByKey.get(key);
    if (handle === undefined) {
      handle = toBase64(randomBytes(18));
      this.handleByKey.set(key, handle);
      void this.storeSession();
    }
    this.handles.set(handle, { item, ...(passkey !== undefined ? { passkey } : {}) });
    return handle;
  }

  /** After a re-sync, handles keep naming the same cipher ids with fresh items. */
  private rebindHandles(): void {
    if (this.vault === null) return;
    // Rebind handles restored from session storage (service-worker restart):
    // the menu still shows those items, so their handles must fill again.
    for (const [handle, key] of this.restoredHandles) {
      if (this.handles.has(handle)) continue;
      const separator = key.indexOf(":");
      const itemId = separator < 0 ? key : key.slice(0, separator);
      const credentialId = separator < 0 ? undefined : key.slice(separator + 1);
      const item = this.vault.items.find((it) => it.id === itemId);
      if (item === undefined) continue;
      const passkey =
        credentialId === undefined ? undefined : item.login?.passkeys.find((p) => p.credentialId === credentialId);
      if (credentialId !== undefined && passkey === undefined) continue;
      this.handleByKey.set(key, handle);
      this.handles.set(handle, { item, ...(passkey !== undefined ? { passkey } : {}) });
    }
    this.restoredHandles = [];
    for (const [handle, entry] of this.handles) {
      const item = this.vault.items.find((it) => it.id === entry.item.id);
      if (item === undefined) {
        this.handles.delete(handle);
        continue;
      }
      const passkey =
        entry.passkey === undefined
          ? undefined
          : item.login?.passkeys.find((p) => p.credentialId === entry.passkey!.credentialId);
      this.handles.set(handle, { item, ...(passkey !== undefined ? { passkey } : {}) });
    }
  }

  private itemFor(handle: string): VaultItem {
    const entry = this.handles.get(handle);
    if (entry === undefined) throw new ProtocolError("invalid_request");
    return entry.item;
  }

  private async saveLogin(req: RequestOf<"save">): Promise<void> {
    const vault = this.vault!;
    const existing = vault.items.find(
      (item) =>
        item.type === 1 &&
        itemMatchesUrl(item, req.url) &&
        (req.username === undefined || item.login?.username === req.username),
    );
    const { payload, id } = await saveLoginPayload(vault, req, existing);
    await this.writeCipher(payload, id);
  }

  private async writeCipher(payload: Record<string, unknown>, id?: string): Promise<void> {
    const account = this.requireAccount();
    const api = this.api();
    if (account.expiresAt - 60_000 < Date.now()) {
      const token = await api.refreshToken(account.refreshToken);
      account.accessToken = token.accessToken;
      account.refreshToken = token.refreshToken;
      account.expiresAt = token.expiresAt;
      await this.persist();
    }
    await api.saveCipher(account.accessToken, payload, id);
    await this.syncNow();
  }

  private async passkeyGet(req: RequestOf<"passkey_get">): Promise<Record<string, unknown>> {
    const vault = this.vault!;
    const options = req.options as Record<string, unknown>;
    const rpId = typeof options.rpId === "string" ? options.rpId : new URL(req.origin).hostname;
    let passkey: VaultPasskey | undefined;
    if (req.handle !== undefined) {
      passkey = this.handles.get(req.handle)?.passkey;
    }
    if (passkey === undefined) {
      const allow = Array.isArray(options.allowCredentials) ? options.allowCredentials : [];
      const allowedIds = new Set(
        allow
          .map((entry) => (typeof entry === "object" && entry !== null ? (entry as { id?: unknown }).id : undefined))
          .filter((id): id is string => typeof id === "string"),
      );
      const candidates = vault.items.flatMap((item) =>
        (item.login?.passkeys ?? [])
          .filter((p) => p.rpId === rpId && (allowedIds.size === 0 ? p.discoverable : allowedIds.has(p.credentialId)))
          .map((p) => ({ item, passkey: p })),
      );
      passkey = candidates[0]?.passkey;
    }
    if (passkey === undefined) throw new ProtocolError("not_supported");
    const credential = await passkeyAssertion(passkey, options, req.origin);
    // Persist the incremented counter best-effort; the assertion stands either way.
    const item = vault.items.find((it) => it.login?.passkeys.includes(passkey!));
    if (item !== undefined) {
      void updatePasskeyCounterPayload(vault, item, passkey)
        .then((update) => (update === null ? undefined : this.writeCipher(update.payload, update.id)))
        .catch(() => undefined);
    }
    return credential;
  }

  private async passkeyCreate(req: RequestOf<"passkey_create">): Promise<Record<string, unknown>> {
    const vault = this.vault!;
    const options = req.options as Record<string, unknown>;
    const rp = typeof options.rp === "object" && options.rp !== null ? (options.rp as { id?: unknown }) : {};
    const rpId = typeof rp.id === "string" ? rp.id : new URL(req.origin).hostname;
    const exclude = Array.isArray(options.excludeCredentials) ? options.excludeCredentials : [];
    const excludedIds = new Set(
      exclude
        .map((entry) => (typeof entry === "object" && entry !== null ? (entry as { id?: unknown }).id : undefined))
        .filter((id): id is string => typeof id === "string"),
    );
    const already = vault.items.some((item) =>
      (item.login?.passkeys ?? []).some((p) => p.rpId === rpId && excludedIds.has(p.credentialId)),
    );
    if (already) throw new ProtocolError("invalid_state");
    const created = await passkeyCreate(options, req.origin);
    const existing = vault.items.find(
      (item) =>
        item.type === 1 &&
        (item.login?.passkeys.some((p) => p.rpId === rpId) === true ||
          (itemMatchesUrl(item, req.origin) &&
            (created.stored.userName === undefined || item.login?.username === created.stored.userName))),
    );
    const { payload, id } = await attachPasskeyPayload(vault, created.stored, req.origin, existing);
    await this.writeCipher(payload, id);
    return created.credential;
  }

  // endregion
}

function hostOf(url: string): string | null {
  try {
    return new URL(url).hostname.toLowerCase();
  } catch {
    return null;
  }
}

/**
 * A stage-specific login/unlock failure: `code:detail`, where the detail is
 * secret-free (EncString type, key length, algorithm) and shown in the popup.
 * The full error goes to the background console.
 */
function decryptFailure(error: unknown): Error {
  if (error instanceof UntrustedAccountKeysError) {
    console.error(`KeyVault standalone: untrusted account keys: ${error.message}`);
    const clean = error.message.replace(/[^a-zA-Z0-9 .,()_-]/g, "").slice(0, 140);
    return new CallFailure(`standalone_untrusted_account_keys:${clean}`);
  }
  return stageFailure("standalone_sync_decrypt_failed", error);
}

function stageFailure(code: string, error: unknown, context?: string): CallFailure {
  if (error instanceof CallFailure) return error;
  const detail = [context, safeDetail(error)].filter(Boolean).join(", ");
  console.error(`KeyVault standalone: ${code}: ${detail}`, error);
  const clean = detail.replace(/[^a-zA-Z0-9 .,()_-]/g, "").slice(0, 140);
  return new CallFailure(clean === "" ? code : `${code}:${clean}`);
}

/** A cipher write that failed (e.g. a sealed item that cannot be re-sealed). */
function writeFailure(error: unknown): Error {
  if (error instanceof CallFailure || error instanceof ProtocolError) return error;
  return stageFailure("standalone_write_failed", error);
}

function loginFailure(error: unknown): Error {
  if (error instanceof ApiError) {
    if (error.status === 400 || error.status === 401) return new CallFailure("standalone_bad_credentials");
    if (error.status === 404) return new CallFailure("standalone_server_not_found");
    return new CallFailure(`standalone_server_error_${error.status}`);
  }
  return new CallFailure("standalone_network_error");
}
