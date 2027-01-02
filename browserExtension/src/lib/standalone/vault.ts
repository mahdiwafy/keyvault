// The decrypted standalone vault: sync payload decryption (user key, org keys
// via RSA, per-cipher keys), URI matching, and the answers to the extension's
// protocol requests (../protocol/messages.ts) from local data. Handles are
// minted by the service; this module maps items to response shapes.
import { concatBytes, fromBase64, randomBytes, toBase64, utf8 } from "@keyvault/browser-shared/bytes";
import { field } from "./api";
import { cborDecode, cborEncode, cborMap, type CborValue } from "./cbor";
import {
  decryptRsaEncString,
  decryptText,
  encryptBytes,
  encryptText,
  fromBase64Url,
  generatePassword,
  isEncString,
  openDataEnvelope,
  openEncString,
  parseEncString,
  parseVaultKey,
  sealDataEnvelope,
  sha256,
  toBase64Url,
  totpCode,
  type VaultKey,
} from "./crypto";
import { isObject } from "../util/json";
import type { IdentityRole } from "../protocol/identityFields";
import type {
  CardSuggestion,
  CardValues,
  FillResponse,
  IdentitySuggestion,
  IdentityValues,
  KeySuggestion,
  LinkPage,
  SearchItem,
  SuggestItem,
  SuggestPasskey,
} from "../protocol/messages";

export interface VaultUri {
  uri: string;
  match: number | null;
}

export interface VaultPasskey {
  credentialId: string;
  keyValue: string;
  rpId: string;
  rpName?: string;
  counter: number;
  userHandle?: string;
  userName?: string;
  userDisplayName?: string;
  discoverable: boolean;
}

export interface VaultItem {
  id: string;
  type: number;
  name: string;
  notes?: string;
  favorite: boolean;
  reprompt: boolean;
  folderId?: string;
  organizationId?: string;
  revisionDate: string;
  viewPassword: boolean;
  login?: {
    username?: string;
    password?: string;
    totp?: string;
    uris: VaultUri[];
    passkeys: VaultPasskey[];
  };
  card?: {
    cardholderName?: string;
    brand?: string;
    number?: string;
    expMonth?: string;
    expYear?: string;
    code?: string;
  };
  identity?: Record<string, string | undefined>;
  sshKey?: { privateKey?: string; publicKey?: string; fingerprint?: string };
  /** The raw cipher as synced, for write-back that preserves unknown fields. */
  raw: Record<string, unknown>;
  /** The sealed document this item was read from, when it has one (encryption v2). */
  sealedDocument?: Map<number | string, CborValue>;
}

export type AccountKeysVerifier = (args: {
  userKey: Uint8Array;
  wrappedSigningKey: Uint8Array;
  signedPublicKey: Uint8Array;
  signedSecurityState: Uint8Array;
}) => Promise<{ publicKeySpki: Uint8Array; securityVersion: bigint }>;

/** The signed account keys are missing or do not verify: possible MITM. */
export class UntrustedAccountKeysError extends Error {
  constructor(message: string) {
    super(message);
    this.name = "UntrustedAccountKeysError";
  }
}

export interface DecryptedVault {
  items: VaultItem[];
  folders: Map<string, string>;
  userKey: VaultKey;
  orgKeys: Map<string, VaultKey>;
  email: string;
  /** The account name of every item, as the popup shows it. */
  account: string;
  /** Version from the verified signed security state; null for legacy accounts. */
  securityVersion: bigint | null;
}

type Raw = Record<string, unknown>;

function str(value: unknown): string | undefined {
  return typeof value === "string" && value !== "" ? value : undefined;
}

async function dec(value: unknown, key: VaultKey): Promise<string | undefined> {
  if (typeof value !== "string" || value === "") return undefined;
  if (!isEncString(value)) return value;
  try {
    return await decryptText(value, key);
  } catch {
    return undefined;
  }
}

/**
 * Decrypts a `/api/sync` payload with the user key. The account private key
 * (legacy Base64 DER text, or type 7 PKCS#8 bytes) unwraps RSA org keys;
 * org keys may also arrive wrapped by the user key itself (type 2/7). A
 * cipher with its own key is decrypted with that, and a sealed cipher
 * (encryption v2) from its document. Items that fail to decrypt are skipped
 * rather than failing the whole vault; the count is logged, secret-free.
 */
export async function decryptSync(
  sync: unknown,
  userKey: VaultKey,
  verifyAccountKeys?: AccountKeysVerifier,
): Promise<DecryptedVault> {
  const profile = field(sync, "profile");
  const securityVersion = await verifySignedAccountKeys(profile, userKey, verifyAccountKeys);
  const email = str(field(profile, "email")) ?? "";
  const orgKeys = new Map<string, VaultKey>();
  const wrappedPrivate =
    str(field(field(field(profile, "accountKeys"), "publicKeyEncryptionKeyPair"), "wrappedPrivateKey")) ??
    str(field(profile, "privateKey"));
  let privateKeyPkcs8: Uint8Array | null = null;
  if (wrappedPrivate !== undefined && isEncString(wrappedPrivate)) {
    try {
      const opened = await openEncString(wrappedPrivate, userKey);
      if (opened.contentFormat === "pkcs8" || opened.contentFormat === "octet-stream") {
        privateKeyPkcs8 = opened.data;
      } else {
        // Legacy: the plaintext is the Base64 (sometimes Base64url) DER text.
        const der = new TextDecoder().decode(opened.data);
        privateKeyPkcs8 = fromBase64(der) ?? fromBase64Url(der);
      }
    } catch (error) {
      console.error("KeyVault standalone: could not unwrap the account private key", safeDetail(error));
      privateKeyPkcs8 = null;
    }
  }
  const organizations = field(profile, "organizations");
  if (Array.isArray(organizations)) {
    for (const org of organizations) {
      const id = str(field(org, "id"));
      const key = str(field(org, "key"));
      if (id === undefined || key === undefined) continue;
      const enc = parseEncString(key);
      if (enc === null) continue;
      try {
        const opened =
          enc.type >= 3 && enc.type <= 6
            ? privateKeyPkcs8 === null
              ? null
              : { data: await decryptRsaEncString(enc, privateKeyPkcs8), contentFormat: null }
            : await openEncString(key, userKey);
        if (opened !== null) orgKeys.set(id, parseVaultKey(opened.data));
      } catch (error) {
        // An org we cannot unwrap: its ciphers are skipped below.
        console.error(
          `KeyVault standalone: could not unwrap an organization key (EncString type ${enc.type})`,
          safeDetail(error),
        );
      }
    }
  }

  const folders = new Map<string, string>();
  const rawFolders = field(sync, "folders");
  if (Array.isArray(rawFolders)) {
    for (const folder of rawFolders) {
      const id = str(field(folder, "id"));
      const name = await dec(field(folder, "name"), userKey);
      if (id !== undefined && name !== undefined) folders.set(id, name);
    }
  }

  const items: VaultItem[] = [];
  let skipped = 0;
  const ciphers = field(sync, "ciphers");
  if (Array.isArray(ciphers)) {
    for (const cipher of ciphers) {
      if (!isObject(cipher)) continue;
      if (field(cipher, "deletedDate") != null) continue;
      const item = await decryptCipher(cipher, userKey, orgKeys).catch((error: unknown) => {
        skipped++;
        console.error("KeyVault standalone: skipped a cipher that did not decrypt", safeDetail(error));
        return null;
      });
      if (item !== null) items.push(item);
    }
  }
  if (skipped > 0) console.error(`KeyVault standalone: ${skipped} cipher(s) skipped during sync decrypt`);
  return { items, folders, userKey, orgKeys, email, account: email, securityVersion };
}

/**
 * Encryption-v2 accounts sign their public encryption key and security
 * state. Verify both before any account key from this sync is used, exactly
 * as the native client does: the verifying key is derived inside the native
 * core from the signing key wrapped by the user key. Legacy accounts have
 * no signed state and return null.
 */
async function verifySignedAccountKeys(
  profile: unknown,
  userKey: VaultKey,
  verifyAccountKeys?: AccountKeysVerifier,
): Promise<bigint | null> {
  if (userKey.kind !== "cose") return null;
  if (userKey.algorithm !== "XAES-256-GCM") {
    throw new UntrustedAccountKeysError(`unsupported v2 user key algorithm ${userKey.algorithm}`);
  }
  const accountKeys = field(profile, "accountKeys");
  const wrappedSigningKeyText = str(field(field(accountKeys, "signatureKeyPair"), "wrappedSigningKey"));
  const signedPublicKeyText = str(field(field(accountKeys, "publicKeyEncryptionKeyPair"), "signedPublicKey"));
  const signedSecurityStateText = str(field(field(accountKeys, "securityState"), "securityState"));
  const wrappedSigningKey = wrappedSigningKeyText === undefined ? null : parseEncString(wrappedSigningKeyText);
  const signedPublicKey = signedPublicKeyText === undefined ? null : fromBase64(signedPublicKeyText);
  const signedSecurityState = signedSecurityStateText === undefined ? null : fromBase64(signedSecurityStateText);
  if (
    verifyAccountKeys === undefined ||
    wrappedSigningKey === null ||
    wrappedSigningKey.type !== 7 ||
    signedPublicKey === null ||
    signedSecurityState === null
  ) {
    throw new UntrustedAccountKeysError("server did not send the signed account keys");
  }
  let verified: { publicKeySpki: Uint8Array; securityVersion: bigint };
  try {
    verified = await verifyAccountKeys({
      userKey: userKey.encoded,
      wrappedSigningKey: wrappedSigningKey.data,
      signedPublicKey,
      signedSecurityState,
    });
  } catch (error) {
    throw new UntrustedAccountKeysError(`signed account keys did not verify (${safeDetail(error)})`);
  }
  // Like the app (BitwardenKeyring.verifyAccountKeys), the unsigned
  // publicKey copy is never used or trusted here: only the signed state
  // above decides whether the account keys may be used.
  return verified.securityVersion;
}

/** An error's message only: our crypto errors carry types/lengths, never secrets. */
export function safeDetail(error: unknown): string {
  return error instanceof Error ? error.message : "unknown error";
}

/** The key of a cipher: its own wrapped key when it has one, else its owner's. */
async function cipherKey(cipher: Raw, userKey: VaultKey, orgKeys: Map<string, VaultKey>): Promise<VaultKey> {
  const organizationId = str(field(cipher, "organizationId"));
  const base = organizationId !== undefined ? orgKeys.get(organizationId) : userKey;
  if (base === undefined) throw new Error("No key for cipher (organization key missing)");
  const wrapped = str(field(cipher, "key"));
  if (wrapped === undefined) return base;
  const opened = await openEncString(wrapped, base);
  if (opened.contentFormat !== null && opened.contentFormat !== "symmetric-key") {
    throw new Error(`Cipher key holds ${opened.contentFormat}, not a symmetric key`);
  }
  return parseVaultKey(opened.data);
}

async function decryptCipher(
  cipher: Raw,
  userKey: VaultKey,
  orgKeys: Map<string, VaultKey>,
): Promise<VaultItem | null> {
  const id = str(field(cipher, "id"));
  if (id === undefined) return null;
  const key = await cipherKey(cipher, userKey, orgKeys);
  const type = typeof field(cipher, "type") === "number" ? (field(cipher, "type") as number) : 1;
  const item: VaultItem = {
    id,
    type,
    name: (await dec(field(cipher, "name"), key)) ?? "",
    notes: await dec(field(cipher, "notes"), key),
    favorite: field(cipher, "favorite") === true,
    reprompt: field(cipher, "reprompt") === 1,
    folderId: str(field(cipher, "folderId")),
    organizationId: str(field(cipher, "organizationId")),
    revisionDate: str(field(cipher, "revisionDate")) ?? new Date(0).toISOString(),
    viewPassword: field(cipher, "viewPassword") !== false,
    raw: cipher,
  };
  const sealed = sealedData(cipher);
  if (sealed !== null) {
    await readSealedDocument(item, sealed, key);
    return item;
  }
  const login = field(cipher, "login");
  if (isObject(login)) {
    const uris: VaultUri[] = [];
    const rawUris = field(login, "uris");
    if (Array.isArray(rawUris)) {
      for (const entry of rawUris) {
        const uri = await dec(field(entry, "uri"), key);
        if (uri === undefined) continue;
        const match = field(entry, "match");
        uris.push({ uri, match: typeof match === "number" ? match : null });
      }
    }
    const passkeys: VaultPasskey[] = [];
    const rawPasskeys = field(login, "fido2Credentials");
    if (Array.isArray(rawPasskeys)) {
      for (const entry of rawPasskeys) {
        const credentialId = await dec(field(entry, "credentialId"), key);
        const keyValue = await dec(field(entry, "keyValue"), key);
        const rpId = await dec(field(entry, "rpId"), key);
        if (credentialId === undefined || keyValue === undefined || rpId === undefined) continue;
        const counter = await dec(field(entry, "counter"), key);
        passkeys.push({
          credentialId,
          keyValue,
          rpId,
          rpName: await dec(field(entry, "rpName"), key),
          counter: counter === undefined ? 0 : Number(counter) || 0,
          userHandle: await dec(field(entry, "userHandle"), key),
          userName: await dec(field(entry, "userName"), key),
          userDisplayName: await dec(field(entry, "userDisplayName"), key),
          discoverable: (await dec(field(entry, "discoverable"), key)) === "true",
        });
      }
    }
    item.login = {
      username: await dec(field(login, "username"), key),
      password: await dec(field(login, "password"), key),
      totp: await dec(field(login, "totp"), key),
      uris,
      passkeys,
    };
  }
  const card = field(cipher, "card");
  if (isObject(card)) {
    item.card = {
      cardholderName: await dec(field(card, "cardholderName"), key),
      brand: await dec(field(card, "brand"), key),
      number: await dec(field(card, "number"), key),
      expMonth: await dec(field(card, "expMonth"), key),
      expYear: await dec(field(card, "expYear"), key),
      code: await dec(field(card, "code"), key),
    };
  }
  const identity = field(cipher, "identity");
  if (isObject(identity)) {
    const values: Record<string, string | undefined> = {};
    for (const name of [
      "title",
      "firstName",
      "middleName",
      "lastName",
      "address1",
      "address2",
      "address3",
      "city",
      "state",
      "postalCode",
      "country",
      "company",
      "email",
      "phone",
      "username",
    ]) {
      values[name] = await dec(field(identity, name), key);
    }
    item.identity = values;
  }
  const sshKey = field(cipher, "sshKey");
  if (isObject(sshKey)) {
    item.sshKey = {
      privateKey: await dec(field(sshKey, "privateKey"), key),
      publicKey: await dec(field(sshKey, "publicKey"), key),
      fingerprint: await dec(field(sshKey, "keyFingerprint"), key),
    };
  }
  return item;
}

// region Sealed cipher documents (encryption v2)

interface SealedData {
  wrappedCek: string;
  envelope: string;
}

/** The sealed-document payload of a cipher's `data`, as a JSON string or object. */
function sealedData(cipher: Raw): SealedData | null {
  let data: unknown = field(cipher, "data");
  if (typeof data === "string") {
    if (!data.trimStart().startsWith("{")) return null;
    try {
      data = JSON.parse(data) as unknown;
    } catch {
      return null;
    }
  }
  if (!isObject(data)) return null;
  const version = field(data, "format_version") ?? field(data, "formatVersion");
  if (version === undefined) return null;
  if (version !== 1) throw new Error(`Sealed cipher format_version ${String(version)} is not supported`);
  const wrappedCek = str(field(data, "wrapped_cek") ?? field(data, "wrappedCek"));
  const envelope = str(field(data, "envelope"));
  if (wrappedCek === undefined || envelope === undefined)
    throw new Error("Sealed cipher without a wrapped key or envelope");
  return { wrappedCek, envelope };
}

type CborMap = Map<number | string, CborValue>;

function cborText(map: CborMap, name: string): string | undefined {
  const value = map.get(name);
  return typeof value === "string" && value !== "" ? value : undefined;
}

function cborMaps(map: CborMap, name: string): CborMap[] {
  const value = map.get(name);
  if (!Array.isArray(value)) return [];
  return value.filter((entry): entry is CborMap => entry instanceof Map);
}

const SEALED_TYPES: Record<string, number> = {
  login: 1,
  secureNote: 2,
  card: 3,
  identity: 4,
  sshKey: 5,
  bankAccount: 6,
  driversLicense: 7,
  passport: 8,
};

/** Fills [item] from its sealed document: plain CBOR, named as legacy JSON. */
async function readSealedDocument(item: VaultItem, sealed: SealedData, itemKey: VaultKey): Promise<void> {
  const opened = await openEncString(sealed.wrappedCek, itemKey);
  if (opened.contentFormat !== null && opened.contentFormat !== "symmetric-key") {
    throw new Error(`Sealed cipher key holds ${opened.contentFormat}, not a symmetric key`);
  }
  const envelope = fromBase64(sealed.envelope);
  if (envelope === null) throw new Error("Sealed cipher envelope is not Base64");
  const document = cborDecode(await openDataEnvelope(opened.data, envelope));
  if (!(document instanceof Map)) throw new Error("Sealed cipher document is not a map");
  if (document.get("version") !== "1") {
    throw new Error(`Sealed cipher document version ${String(document.get("version"))} is not supported`);
  }
  const content = document.get("content");
  if (!(content instanceof Map)) throw new Error("Sealed cipher document without content");
  const typeData = content.get("typeData");
  if (!(typeData instanceof Map)) throw new Error("Sealed cipher document without typeData");
  item.sealedDocument = document;
  item.name = cborText(content, "name") ?? "";
  item.notes = cborText(content, "notes");
  const typeName = cborText(typeData, "type") ?? "";
  item.type = SEALED_TYPES[typeName] ?? item.type;
  if (typeName === "login") {
    item.login = {
      username: cborText(typeData, "username"),
      password: cborText(typeData, "password"),
      totp: cborText(typeData, "totp"),
      uris: cborMaps(typeData, "uris").flatMap((uri) => {
        const value = cborText(uri, "uri");
        if (value === undefined) return [];
        const match = uri.get("match");
        return [{ uri: value, match: typeof match === "number" ? match : null }];
      }),
      passkeys: cborMaps(typeData, "fido2Credentials").flatMap((credential) => {
        const credentialId = cborText(credential, "credentialId");
        const keyValue = cborText(credential, "keyValue");
        const rpId = cborText(credential, "rpId");
        if (credentialId === undefined || keyValue === undefined || rpId === undefined) return [];
        const counter = credential.get("counter");
        return [
          {
            credentialId,
            keyValue,
            rpId,
            rpName: cborText(credential, "rpName"),
            counter: typeof counter === "number" ? counter : Number(counter) || 0,
            userHandle: cborText(credential, "userHandle"),
            userName: cborText(credential, "userName"),
            userDisplayName: cborText(credential, "userDisplayName"),
            discoverable: credential.get("discoverable") === true,
          },
        ];
      }),
    };
  } else if (typeName === "card") {
    item.card = {
      cardholderName: cborText(typeData, "cardholderName"),
      brand: cborText(typeData, "brand"),
      number: cborText(typeData, "number"),
      expMonth: cborText(typeData, "expMonth"),
      expYear: cborText(typeData, "expYear"),
      code: cborText(typeData, "code"),
    };
  } else if (typeName === "identity") {
    const values: Record<string, string | undefined> = {};
    for (const name of [
      "title",
      "firstName",
      "middleName",
      "lastName",
      "address1",
      "address2",
      "address3",
      "city",
      "state",
      "postalCode",
      "country",
      "company",
      "email",
      "phone",
      "username",
    ]) {
      values[name] = cborText(typeData, name);
    }
    item.identity = values;
  } else if (typeName === "sshKey") {
    item.sshKey = {
      privateKey: cborText(typeData, "privateKey"),
      publicKey: cborText(typeData, "publicKey"),
      fingerprint: cborText(typeData, "fingerprint"),
    };
  }
}

/** A fresh sealed login document, shaped as CipherBlob.build writes it. */
function sealedLoginDocument(args: {
  name: string;
  username?: string;
  password?: string;
  uris: { uri: string; match: number | null }[];
  passkeys?: CborMap[];
}): CborMap {
  const typeData: [string, CborValue][] = [
    ["type", "login"],
    ["username", args.username ?? null],
    ["password", args.password ?? null],
    ["passwordRevisionDate", null],
    ...(args.uris.length > 0
      ? [
          [
            "uris",
            args.uris.map((uri) =>
              cborMap([
                ["uri", uri.uri],
                ["match", uri.match],
              ]),
            ),
          ] as [string, CborValue],
        ]
      : []),
    ["totp", null],
    ...(args.passkeys !== undefined && args.passkeys.length > 0
      ? [["fido2Credentials", args.passkeys] as [string, CborValue]]
      : []),
  ];
  return cborMap([
    ["version", "1"],
    [
      "content",
      cborMap([
        ["name", args.name],
        ["notes", null],
        ["typeData", cborMap(typeData)],
      ]),
    ],
  ]);
}

/** The typeData map of a sealed document, for in-place edits that keep unknown members. */
function sealedTypeData(item: VaultItem): CborMap {
  const content = item.sealedDocument?.get("content");
  const typeData = content instanceof Map ? content.get("typeData") : undefined;
  if (!(typeData instanceof Map)) throw new Error("Sealed item document is malformed");
  return typeData;
}

/**
 * The `data` payload sealing [document] under a fresh content key wrapped by
 * [itemKey]. The document is the item's own (unknown members carried over).
 */
async function sealDocumentData(document: CborMap, itemKey: VaultKey): Promise<string> {
  const { envelope, cekEncoded } = await sealDataEnvelope(cborEncode(document));
  const wrappedCek = await encryptBytes(cekEncoded, itemKey, "symmetric-key");
  const data = JSON.stringify({ format_version: 1, wrapped_cek: wrappedCek, envelope: toBase64(envelope) });
  if (data.length > 500_000) throw new Error("The item is too large for the server");
  return data;
}

/** The shell of a sealed cipher: content lives in `data`, outside it only ids and the key. */
function sealedShell(raw: Raw, data: string): Record<string, unknown> {
  const payload = normalizeCipherPayload(structuredClone(raw));
  payload.data = data;
  payload.name = null;
  payload.notes = null;
  payload.login = null;
  payload.card = null;
  payload.identity = null;
  payload.sshKey = null;
  payload.secureNote = null;
  payload.fields = [];
  payload.passwordHistory = [];
  return payload;
}

// endregion

// region URI matching

const SECOND_LEVEL = new Set(["co", "com", "net", "org", "ac", "gov", "sch", "or", "go", "web", "my", "edu"]);

/** The registrable domain, approximated: last two labels, three under a known second level. */
export function registrableDomain(host: string): string {
  const labels = host.toLowerCase().replace(/\.$/, "").split(".").filter(Boolean);
  if (labels.length <= 2) return labels.join(".");
  const take = SECOND_LEVEL.has(labels[labels.length - 2]!) && labels[labels.length - 1]!.length === 2 ? 3 : 2;
  return labels.slice(-take).join(".");
}

function uriHost(uri: string): string | null {
  try {
    return new URL(/^[a-z][a-z0-9+.-]*:\/\//i.test(uri) ? uri : `https://${uri}`).hostname.toLowerCase();
  } catch {
    return null;
  }
}

/** Bitwarden URI match types: 0 domain, 1 host, 2 starts-with, 3 exact, 4 regex, 5 never. */
export function uriMatches(vaultUri: VaultUri, pageUrl: string): boolean {
  const match = vaultUri.match ?? 0;
  if (match === 5) return false;
  let page: URL;
  try {
    page = new URL(pageUrl);
  } catch {
    return false;
  }
  switch (match) {
    case 3:
      return vaultUri.uri === pageUrl;
    case 2:
      return pageUrl.startsWith(vaultUri.uri);
    case 4:
      try {
        return new RegExp(vaultUri.uri).test(pageUrl);
      } catch {
        return false;
      }
    case 1: {
      const host = uriHost(vaultUri.uri);
      return host !== null && host === page.hostname.toLowerCase();
    }
    default: {
      const host = uriHost(vaultUri.uri);
      return host !== null && registrableDomain(host) === registrableDomain(page.hostname);
    }
  }
}

export function itemMatchesUrl(item: VaultItem, pageUrl: string): boolean {
  return item.login?.uris.some((uri) => uriMatches(uri, pageUrl)) === true;
}

/** A login whose name/username looks like the page's site, suggested unmatched. */
function itemResembles(item: VaultItem, pageUrl: string): boolean {
  let host: string;
  try {
    host = registrableDomain(new URL(pageUrl).hostname).split(".")[0] ?? "";
  } catch {
    return false;
  }
  if (host.length < 3) return false;
  const name = item.name.toLowerCase().replace(/[^a-z0-9]/g, "");
  return name.includes(host) || (host.includes(name) && name.length >= 3);
}

// endregion

export type HandleFor = (item: VaultItem, passkey?: VaultPasskey) => string;

function suggestPasskeys(item: VaultItem, rpId: string | undefined, handleFor: HandleFor): SuggestPasskey[] {
  if (rpId === undefined) return [];
  return (item.login?.passkeys ?? [])
    .filter((passkey) => passkey.rpId === rpId)
    .map((passkey) => ({
      handle: handleFor(item, passkey),
      user_name: passkey.userName ?? item.login?.username ?? item.name,
      ...(passkey.userDisplayName !== undefined ? { user_display_name: passkey.userDisplayName } : {}),
    }));
}

function toSuggestItem(
  vault: DecryptedVault,
  item: VaultItem,
  matched: boolean,
  rpId: string | undefined,
  handleFor: HandleFor,
): SuggestItem {
  const passkeys = suggestPasskeys(item, rpId, handleFor);
  const uris = item.login?.uris.map((uri) => uri.uri) ?? [];
  const folder = item.folderId !== undefined ? vault.folders.get(item.folderId) : undefined;
  return {
    handle: handleFor(item),
    name: item.name,
    ...(item.login?.username !== undefined ? { username: item.login.username } : {}),
    account: vault.account,
    has_password: item.login?.password !== undefined,
    has_totp: item.login?.totp !== undefined,
    reprompt: item.reprompt,
    ...(passkeys.length > 0 ? { passkeys } : {}),
    ...(!item.viewPassword ? { password_hidden: true } : {}),
    ...(item.favorite ? { favorite: true } : {}),
    matched,
    ...(uris.length > 0 ? { uris: uris.slice(0, 5) } : {}),
    ...(uris.length > 5 ? { uri_count: uris.length } : {}),
    ...(folder !== undefined ? { folder } : {}),
    revision_date: item.revisionDate,
  };
}

export function suggestLogins(
  vault: DecryptedVault,
  url: string,
  rpId: string | undefined,
  kinds: readonly string[] | undefined,
  handleFor: HandleFor,
): SuggestItem[] {
  const logins = vault.items.filter((item) => item.type === 1 && item.login !== undefined);
  const matched = logins.filter((item) => itemMatchesUrl(item, url));
  const wantPasskeys = kinds === undefined || kinds.includes("passkey");
  const passkeyItems =
    wantPasskeys && rpId !== undefined
      ? logins.filter((item) => !matched.includes(item) && item.login!.passkeys.some((p) => p.rpId === rpId))
      : [];
  const resembling = logins.filter(
    (item) => !matched.includes(item) && !passkeyItems.includes(item) && itemResembles(item, url),
  );
  const byName = (a: VaultItem, b: VaultItem) => a.name.localeCompare(b.name);
  return [
    ...matched.sort(byName).map((item) => toSuggestItem(vault, item, true, rpId, handleFor)),
    ...passkeyItems.sort(byName).map((item) => toSuggestItem(vault, item, true, rpId, handleFor)),
    ...resembling.sort(byName).map((item) => toSuggestItem(vault, item, false, rpId, handleFor)),
  ];
}

export function searchLogins(vault: DecryptedVault, query: string, url: string, handleFor: HandleFor): SearchItem[] {
  const needle = query.toLowerCase();
  return vault.items
    .filter((item) => item.type === 1 && item.login !== undefined)
    .filter(
      (item) =>
        item.name.toLowerCase().includes(needle) ||
        (item.login!.username ?? "").toLowerCase().includes(needle) ||
        item.login!.uris.some((uri) => uri.uri.toLowerCase().includes(needle)),
    )
    .sort((a, b) => a.name.localeCompare(b.name))
    .slice(0, 50)
    .map((item) => {
      const {
        passkeys: _p,
        last_used: _l,
        folder: _f,
        revision_date: _r,
        ...rest
      } = toSuggestItem(vault, item, itemMatchesUrl(item, url), undefined, handleFor);
      return rest;
    });
}

export function listLinks(vault: DecryptedVault, query: string | undefined, offset: number): LinkPage {
  const needle = (query ?? "").toLowerCase();
  const all = vault.items
    .filter((item) => item.type === 1 && (item.login?.uris.length ?? 0) > 0)
    .filter((item) => needle === "" || item.name.toLowerCase().includes(needle))
    .sort((a, b) => a.name.localeCompare(b.name));
  const page = all.slice(offset, offset + 50);
  return {
    items: page.map((item) => ({ name: item.name, uris: item.login!.uris.map((uri) => uri.uri) })),
    truncated: all.length > offset + page.length,
  };
}

export async function fillLogin(item: VaultItem, withTotp: boolean): Promise<FillResponse> {
  const result: FillResponse = {
    ...(item.login?.username !== undefined ? { username: item.login.username } : {}),
    ...(item.login?.password !== undefined ? { password: item.login.password } : {}),
  };
  if (withTotp && item.login?.totp !== undefined) {
    // A broken/unsupported TOTP secret must not block the login fill itself.
    result.totp = await totpCode(item.login.totp).catch(() => undefined);
    if (result.totp === undefined) delete result.totp;
  }
  return result;
}

export function suggestCards(
  vault: DecryptedVault,
  offset: number,
  includeDetails: boolean,
  handleFor: HandleFor,
): { items: CardSuggestion[]; truncated: boolean } {
  const cards = vault.items.filter((item) => item.type === 3 && item.card?.number !== undefined);
  const page = cards.slice(offset, offset + 20);
  return {
    items: page.map((item) => ({
      handle: handleFor(item),
      ...(item.card!.brand !== undefined ? { brand: item.card!.brand } : {}),
      last4: item.card!.number!.replace(/\D/g, "").slice(-4).padStart(4, "0"),
      ...(includeDetails
        ? {
            details: {
              title: item.name,
              account: vault.account,
              ...(item.folderId !== undefined && vault.folders.has(item.folderId)
                ? { folder: vault.folders.get(item.folderId) }
                : {}),
              revision_date: item.revisionDate,
            },
          }
        : {}),
    })),
    truncated: cards.length > offset + page.length,
  };
}

export function fillCard(item: VaultItem): CardValues & { number: string } {
  const card = item.card!;
  return {
    number: card.number ?? "",
    ...(card.cardholderName !== undefined ? { name: card.cardholderName } : {}),
    ...(card.expMonth !== undefined ? { month: card.expMonth.padStart(2, "0") } : {}),
    ...(card.expYear !== undefined ? { year: card.expYear } : {}),
    ...(card.code !== undefined ? { code: card.code } : {}),
    ...(card.brand !== undefined ? { brand: card.brand } : {}),
  };
}

function identityValues(item: VaultItem): IdentityValues {
  const id = item.identity ?? {};
  const fullName = [id.firstName, id.middleName, id.lastName].filter(Boolean).join(" ");
  const street = [id.address1, id.address2, id.address3].filter(Boolean).join(", ");
  const values: Partial<Record<IdentityRole, string>> = {
    "honorific-prefix": id.title,
    "given-name": id.firstName,
    "additional-name": id.middleName,
    "family-name": id.lastName,
    name: fullName || undefined,
    organization: id.company,
    email: id.email,
    tel: id.phone,
    "street-address": street || undefined,
    "address-line1": id.address1,
    "address-line2": id.address2,
    "address-line3": id.address3,
    "address-level2": id.city,
    "address-level1": id.state,
    "postal-code": id.postalCode,
    country: id.country,
    "country-name": id.country,
  };
  return Object.fromEntries(Object.entries(values).filter(([, v]) => v !== undefined && v.trim() !== ""));
}

export function suggestIdentities(
  vault: DecryptedVault,
  fields: IdentityRole[],
  offset: number,
  includeDetails: boolean,
  handleFor: HandleFor,
): { items: IdentitySuggestion[]; truncated: boolean } {
  const identities = vault.items.filter((item) => item.type === 4 && item.identity !== undefined);
  const page = identities.slice(offset, offset + 20);
  return {
    items: page.map((item) => {
      const values = identityValues(item);
      return {
        handle: handleFor(item),
        title: item.name,
        available: fields.filter((role) => values[role] !== undefined),
        ...(includeDetails
          ? {
              details: {
                account: vault.account,
                ...(item.folderId !== undefined && vault.folders.has(item.folderId)
                  ? { folder: vault.folders.get(item.folderId) }
                  : {}),
              },
            }
          : {}),
      };
    }),
    truncated: identities.length > offset + page.length,
  };
}

export function fillIdentity(item: VaultItem, fields: IdentityRole[]): IdentityValues {
  const values = identityValues(item);
  return Object.fromEntries(fields.filter((role) => values[role] !== undefined).map((role) => [role, values[role]]));
}

export function suggestKeys(
  vault: DecryptedVault,
  kind: "ssh" | "gpg",
  handleFor: HandleFor,
): { blocked: boolean; truncated: boolean; items: KeySuggestion[] } {
  const keys =
    kind === "ssh" ? vault.items.filter((item) => item.type === 5 && item.sshKey?.publicKey !== undefined) : [];
  return {
    blocked: false,
    truncated: false,
    items: keys.map((item) => ({
      handle: handleFor(item),
      name: item.name,
      account: vault.account,
      ...(item.sshKey!.fingerprint !== undefined ? { fingerprint: item.sshKey!.fingerprint } : {}),
      reprompt: item.reprompt,
      ...(item.favorite ? { favorite: true } : {}),
    })),
  };
}

export { generatePassword };

// region Cipher writes

/**
 * The cipher payload for saving a login: an update of [existing] (raw cipher
 * cloned, password replaced) or a new personal login for the page.
 */
export async function saveLoginPayload(
  vault: DecryptedVault,
  args: { url: string; username?: string; password?: string },
  existing: VaultItem | undefined,
): Promise<{ payload: Record<string, unknown>; id?: string }> {
  const host = (() => {
    try {
      return new URL(args.url).hostname;
    } catch {
      return args.url;
    }
  })();
  if (existing !== undefined) {
    const key = await cipherKey(existing.raw, vault.userKey, vault.orgKeys);
    if (existing.sealedDocument !== undefined) {
      const document = structuredClone(existing.sealedDocument);
      const typeData = sealedTypeData({ ...existing, sealedDocument: document });
      if (args.username !== undefined) typeData.set("username", args.username);
      if (args.password !== undefined) typeData.set("password", args.password);
      return { payload: sealedShell(existing.raw, await sealDocumentData(document, key)), id: existing.id };
    }
    const payload = structuredClone(existing.raw);
    const login = isObject(field(payload, "login")) ? (field(payload, "login") as Raw) : {};
    if (args.username !== undefined) login.username = await encryptText(args.username, key);
    if (args.password !== undefined) login.password = await encryptText(args.password, key);
    payload.login = login;
    return { payload: normalizeCipherPayload(payload), id: existing.id };
  }
  if (vault.userKey.kind === "cose") {
    // An account of encryption v2 seals its own items; a new one is sealed too.
    return {
      payload: await newSealedLoginPayload(
        vault,
        sealedLoginDocument({
          name: host,
          username: args.username,
          password: args.password,
          uris: [{ uri: args.url, match: null }],
        }),
      ),
    };
  }
  const key = vault.userKey;
  const payload: Record<string, unknown> = {
    type: 1,
    name: await encryptText(host, key),
    notes: null,
    favorite: false,
    reprompt: 0,
    folderId: null,
    organizationId: null,
    collectionIds: [],
    login: {
      username: args.username !== undefined ? await encryptText(args.username, key) : null,
      password: args.password !== undefined ? await encryptText(args.password, key) : null,
      totp: null,
      uris: [{ uri: await encryptText(args.url, key), match: null }],
      fido2Credentials: [],
    },
    fields: [],
    passwordHistory: [],
  };
  return { payload };
}

/** A new sealed login cipher: fresh legacy cipher key wrapped by the user key. */
async function newSealedLoginPayload(vault: DecryptedVault, document: CborMap): Promise<Record<string, unknown>> {
  const cipherKeyBytes = randomBytes(64);
  const itemKey = parseVaultKey(cipherKeyBytes);
  return {
    type: 1,
    name: null,
    notes: null,
    favorite: false,
    reprompt: 0,
    folderId: null,
    organizationId: null,
    collectionIds: [],
    key: await encryptBytes(cipherKeyBytes, vault.userKey, "symmetric-key"),
    data: await sealDocumentData(document, itemKey),
    login: null,
    fields: [],
    passwordHistory: [],
  };
}

/** The plain fido2Credentials entry of a sealed document. */
function sealedPasskeyEntry(stored: CreatedPasskey["stored"]): CborMap {
  return cborMap([
    ["credentialId", stored.credentialId],
    ["keyType", "public-key"],
    ["keyAlgorithm", "ECDSA"],
    ["keyCurve", "P-256"],
    ["keyValue", stored.keyValue],
    ["rpId", stored.rpId],
    ["userHandle", stored.userHandle ?? null],
    ["userName", stored.userName ?? null],
    ["counter", stored.counter],
    ["rpName", stored.rpName ?? null],
    ["userDisplayName", stored.userDisplayName ?? null],
    ["discoverable", stored.discoverable],
    ["creationDate", stored.creationDate],
  ]);
}

/** Drops read-only sync fields a write must not echo back. */
function normalizeCipherPayload(payload: Raw): Record<string, unknown> {
  const out: Record<string, unknown> = { ...payload };
  for (const name of [
    "edit",
    "viewPassword",
    "revisionDate",
    "creationDate",
    "deletedDate",
    "archivedDate",
    "permissions",
    "organizationUseTotp",
    "attachments",
  ]) {
    delete out[name];
    delete out[name[0]!.toUpperCase() + name.slice(1)];
  }
  return out;
}

// endregion

// region Passkeys (FIDO2)

const AAGUID = new Uint8Array([
  0xd5, 0x48, 0x82, 0x6e, 0x79, 0xb4, 0xdb, 0x40, 0xa3, 0xd8, 0x11, 0x11, 0x6f, 0x7e, 0x83, 0x49,
]);

function derSignature(raw: Uint8Array): Uint8Array {
  const integer = (bytes: Uint8Array) => {
    let trimmed = bytes;
    while (trimmed.length > 1 && trimmed[0] === 0 && (trimmed[1]! & 0x80) === 0) trimmed = trimmed.slice(1);
    if ((trimmed[0]! & 0x80) !== 0) trimmed = concatBytes(new Uint8Array([0]), trimmed);
    return concatBytes(new Uint8Array([0x02, trimmed.length]), trimmed);
  };
  const body = concatBytes(integer(raw.slice(0, 32)), integer(raw.slice(32, 64)));
  return concatBytes(new Uint8Array([0x30, body.length]), body);
}

async function authenticatorData(
  rpId: string,
  flags: number,
  counter: number,
  attested?: Uint8Array,
): Promise<Uint8Array> {
  const rpIdHash = await sha256(utf8(rpId));
  const counterBytes = new Uint8Array(4);
  new DataView(counterBytes.buffer).setUint32(0, counter);
  return concatBytes(rpIdHash, new Uint8Array([flags]), counterBytes, attested ?? new Uint8Array(0));
}

function clientData(type: string, challenge: string, origin: string): Uint8Array {
  return utf8(JSON.stringify({ type, challenge, origin, crossOrigin: false }));
}

/**
 * A WebAuthn assertion for [passkey]. The counter is incremented in memory;
 * persisting it is the caller's job. User verification is claimed: the vault
 * was unlocked by the user to get here.
 */
export async function passkeyAssertion(
  passkey: VaultPasskey,
  options: Record<string, unknown>,
  origin: string,
): Promise<Record<string, unknown>> {
  const rpId = typeof options.rpId === "string" ? options.rpId : new URL(origin).hostname;
  const challenge = typeof options.challenge === "string" ? options.challenge : "";
  const pkcs8 = fromBase64Url(passkey.keyValue);
  if (pkcs8 === null) throw new Error("Passkey key is malformed");
  const key = await crypto.subtle.importKey(
    "pkcs8",
    pkcs8.slice().buffer as ArrayBuffer,
    { name: "ECDSA", namedCurve: "P-256" },
    false,
    ["sign"],
  );
  passkey.counter += 1;
  // UP | UV | BE | BS
  const authData = await authenticatorData(rpId, 0x1d, passkey.counter);
  const data = clientData("webauthn.get", challenge, origin);
  const signed = concatBytes(authData, await sha256(data));
  const signature = new Uint8Array(
    await crypto.subtle.sign({ name: "ECDSA", hash: "SHA-256" }, key, signed.slice().buffer as ArrayBuffer),
  );
  const credentialId = fromBase64Url(passkey.credentialId) ?? new Uint8Array(0);
  return {
    id: passkey.credentialId,
    rawId: toBase64Url(credentialId),
    type: "public-key",
    authenticatorAttachment: "platform",
    clientExtensionResults: {},
    response: {
      authenticatorData: toBase64Url(authData),
      clientDataJSON: toBase64Url(data),
      signature: toBase64Url(derSignature(signature)),
      ...(passkey.userHandle !== undefined ? { userHandle: passkey.userHandle } : {}),
    },
  };
}

export interface CreatedPasskey {
  credential: Record<string, unknown>;
  /** The credential to store in the cipher, plaintext fields. */
  stored: VaultPasskey & { creationDate: string };
}

/** Creates a P-256 passkey with `none` attestation, as Bitwarden does. */
export async function passkeyCreate(options: Record<string, unknown>, origin: string): Promise<CreatedPasskey> {
  const rp = isObject(options.rp) ? options.rp : {};
  const user = isObject(options.user) ? options.user : {};
  const rpId = typeof rp.id === "string" ? rp.id : new URL(origin).hostname;
  const challenge = typeof options.challenge === "string" ? options.challenge : "";
  const pair = await crypto.subtle.generateKey({ name: "ECDSA", namedCurve: "P-256" }, true, ["sign", "verify"]);
  const pkcs8 = new Uint8Array(await crypto.subtle.exportKey("pkcs8", pair.privateKey));
  const jwk = await crypto.subtle.exportKey("jwk", pair.publicKey);
  const x = fromBase64Url(jwk.x ?? "") ?? new Uint8Array(32);
  const y = fromBase64Url(jwk.y ?? "") ?? new Uint8Array(32);
  const credentialId = randomBytes(32);
  const coseKey = cborEncode(
    cborMap([
      [1, 2],
      [3, -7],
      [-1, 1],
      [-2, x],
      [-3, y],
    ]),
  );
  const credIdLength = new Uint8Array(2);
  new DataView(credIdLength.buffer).setUint16(0, credentialId.length);
  const attested = concatBytes(AAGUID, credIdLength, credentialId, coseKey);
  // UP | UV | BE | BS | AT
  const authData = await authenticatorData(rpId, 0x5d, 0, attested);
  const attestationObject = cborEncode(
    cborMap([
      ["fmt", "none"],
      ["attStmt", cborMap([])],
      ["authData", authData],
    ]),
  );
  const data = clientData("webauthn.create", challenge, origin);
  const stored: CreatedPasskey["stored"] = {
    credentialId: toBase64Url(credentialId),
    keyValue: toBase64Url(pkcs8),
    rpId,
    rpName: typeof rp.name === "string" ? rp.name : undefined,
    counter: 0,
    userHandle: typeof user.id === "string" ? user.id : undefined,
    userName: typeof user.name === "string" ? user.name : undefined,
    userDisplayName: typeof user.displayName === "string" ? user.displayName : undefined,
    discoverable: true,
    creationDate: new Date().toISOString(),
  };
  return {
    stored,
    credential: {
      id: stored.credentialId,
      rawId: stored.credentialId,
      type: "public-key",
      authenticatorAttachment: "platform",
      clientExtensionResults: {},
      response: {
        attestationObject: toBase64Url(attestationObject),
        clientDataJSON: toBase64Url(data),
        transports: ["internal", "hybrid"],
        publicKeyAlgorithm: -7,
        publicKey: toBase64Url(new Uint8Array(await crypto.subtle.exportKey("spki", pair.publicKey))),
        authenticatorData: toBase64Url(authData),
      },
    },
  };
}

/** The encrypted fido2Credentials entry for a created passkey. */
export async function encryptPasskey(
  stored: CreatedPasskey["stored"],
  key: VaultKey,
): Promise<Record<string, unknown>> {
  const enc = async (value: string | undefined) => (value === undefined ? null : encryptText(value, key));
  return {
    credentialId: await enc(stored.credentialId),
    keyType: await enc("public-key"),
    keyAlgorithm: await enc("ECDSA"),
    keyCurve: await enc("P-256"),
    keyValue: await enc(stored.keyValue),
    rpId: await enc(stored.rpId),
    rpName: await enc(stored.rpName),
    counter: await enc(String(stored.counter)),
    userHandle: await enc(stored.userHandle),
    userName: await enc(stored.userName),
    userDisplayName: await enc(stored.userDisplayName),
    discoverable: await enc(stored.discoverable ? "true" : "false"),
    creationDate: stored.creationDate,
  };
}

/** Payload attaching [stored] to [existing], or a new login cipher holding it. */
export async function attachPasskeyPayload(
  vault: DecryptedVault,
  stored: CreatedPasskey["stored"],
  origin: string,
  existing: VaultItem | undefined,
): Promise<{ payload: Record<string, unknown>; id?: string }> {
  if (existing !== undefined) {
    const key = await cipherKey(existing.raw, vault.userKey, vault.orgKeys);
    if (existing.sealedDocument !== undefined) {
      const document = structuredClone(existing.sealedDocument);
      const typeData = sealedTypeData({ ...existing, sealedDocument: document });
      const current = typeData.get("fido2Credentials");
      const entries = Array.isArray(current) ? [...current] : [];
      entries.push(sealedPasskeyEntry(stored));
      typeData.set("fido2Credentials", entries);
      return { payload: sealedShell(existing.raw, await sealDocumentData(document, key)), id: existing.id };
    }
    const payload = structuredClone(existing.raw);
    const login = isObject(field(payload, "login")) ? (field(payload, "login") as Raw) : {};
    const current = Array.isArray(field(login, "fido2Credentials"))
      ? (field(login, "fido2Credentials") as unknown[])
      : [];
    login.fido2Credentials = [...current, await encryptPasskey(stored, key)];
    payload.login = login;
    return { payload: normalizeCipherPayload(payload), id: existing.id };
  }
  if (vault.userKey.kind === "cose") {
    return {
      payload: await newSealedLoginPayload(
        vault,
        sealedLoginDocument({
          name: stored.rpName ?? stored.rpId,
          username: stored.userName,
          uris: [{ uri: origin, match: null }],
          passkeys: [sealedPasskeyEntry(stored)],
        }),
      ),
    };
  }
  const key = vault.userKey;
  const payload: Record<string, unknown> = {
    type: 1,
    name: await encryptText(stored.rpName ?? stored.rpId, key),
    notes: null,
    favorite: false,
    reprompt: 0,
    folderId: null,
    organizationId: null,
    collectionIds: [],
    login: {
      username: stored.userName !== undefined ? await encryptText(stored.userName, key) : null,
      password: null,
      totp: null,
      uris: [{ uri: await encryptText(origin, key), match: null }],
      fido2Credentials: [await encryptPasskey(stored, key)],
    },
    fields: [],
    passwordHistory: [],
  };
  return { payload };
}

// endregion

/** Payload with [passkey]'s counter updated in [item], or null when not found. */
export async function updatePasskeyCounterPayload(
  vault: DecryptedVault,
  item: VaultItem,
  passkey: VaultPasskey,
): Promise<{ payload: Record<string, unknown>; id: string } | null> {
  const key = await cipherKey(item.raw, vault.userKey, vault.orgKeys);
  if (item.sealedDocument !== undefined) {
    const document = structuredClone(item.sealedDocument);
    const typeData = sealedTypeData({ ...item, sealedDocument: document });
    for (const entry of cborMaps(typeData, "fido2Credentials")) {
      if (cborText(entry, "credentialId") === passkey.credentialId) {
        entry.set("counter", passkey.counter);
        return { payload: sealedShell(item.raw, await sealDocumentData(document, key)), id: item.id };
      }
    }
    return null;
  }
  const payload = structuredClone(item.raw);
  const login = isObject(field(payload, "login")) ? (field(payload, "login") as Raw) : null;
  const entries =
    login !== null && Array.isArray(field(login, "fido2Credentials"))
      ? (field(login, "fido2Credentials") as unknown[])
      : null;
  if (login === null || entries === null) return null;
  for (const entry of entries) {
    if (!isObject(entry)) continue;
    if ((await dec(field(entry, "credentialId"), key)) === passkey.credentialId) {
      entry.counter = await encryptText(String(passkey.counter), key);
      login.fido2Credentials = entries;
      payload.login = login;
      return { payload: normalizeCipherPayload(payload), id: item.id };
    }
  }
  return null;
}
