// The Bitwarden/Vaultwarden HTTP API the standalone vault talks to:
// prelogin, the password/refresh token grants, sync, and cipher writes.
// The persona is the official browser client's (`client_id: "browser"`),
// which both bitwarden.com and Vaultwarden accept.
import { toBase64, utf8 } from "@keyvault/browser-shared/bytes";
import type { KdfConfig } from "./crypto";
import { isObject } from "../util/json";

export interface ServerEndpoints {
  /** What the user typed, normalized: no trailing slash. */
  base: string;
  identity: string;
  api: string;
}

/**
 * Resolves a server URL to its identity/API bases. The cloud regions split
 * them across subdomains; a self-hosted server serves both under the base
 * (Vaultwarden: `/identity`, `/api`), possibly below a path prefix.
 */
export function serverEndpoints(input: string): ServerEndpoints {
  let text = input.trim();
  if (text === "") text = "https://vault.bitwarden.com";
  if (!/^[a-z][a-z0-9+.-]*:\/\//i.test(text)) text = `https://${text}`;
  const url = new URL(text);
  const host = url.hostname.toLowerCase();
  if (host === "bitwarden.com" || host === "vault.bitwarden.com") {
    return {
      base: "https://vault.bitwarden.com",
      identity: "https://identity.bitwarden.com",
      api: "https://api.bitwarden.com",
    };
  }
  if (host === "bitwarden.eu" || host === "vault.bitwarden.eu") {
    return {
      base: "https://vault.bitwarden.eu",
      identity: "https://identity.bitwarden.eu",
      api: "https://api.bitwarden.eu",
    };
  }
  const base = url.origin + url.pathname.replace(/\/+$/, "");
  return { base, identity: `${base}/identity`, api: `${base}/api` };
}

export class ApiError extends Error {
  constructor(
    readonly status: number,
    message: string,
    readonly body?: unknown,
  ) {
    super(message);
    this.name = "ApiError";
  }
}

/** The token grant needs a second factor; `providers` are Bitwarden provider ids. */
export class TwoFactorRequired extends Error {
  constructor(readonly providers: number[]) {
    super("Two-factor authentication is required");
    this.name = "TwoFactorRequired";
  }
}

export interface TokenResult {
  accessToken: string;
  refreshToken: string;
  expiresAt: number;
  /** The wrapped user key, when the server sends it with the token. */
  key?: string;
  privateKey?: string;
}

export type FetchFn = (url: string, init: RequestInit) => Promise<Response>;

const CLIENT_VERSION = "2026.10.4";

function headers(extra: Record<string, string> = {}): Record<string, string> {
  return {
    "Bitwarden-Client-Name": "browser",
    "Bitwarden-Client-Version": CLIENT_VERSION,
    "Device-Type": "3",
    ...extra,
  };
}

async function readJson(response: Response): Promise<unknown> {
  const text = await response.text();
  if (text === "") return null;
  try {
    return JSON.parse(text) as unknown;
  } catch {
    return null;
  }
}

function errorMessage(body: unknown, status: number): string {
  if (isObject(body)) {
    for (const key of ["error_description", "message", "Message", "error"]) {
      if (typeof body[key] === "string" && body[key] !== "") return body[key];
    }
    if (isObject(body.errorModel) && typeof body.errorModel.message === "string") return body.errorModel.message;
  }
  return `Server answered HTTP ${status}`;
}

/** Case-insensitive field read: Vaultwarden answers camelCase, Bitwarden PascalCase. */
export function field(body: unknown, name: string): unknown {
  if (!isObject(body)) return undefined;
  if (name in body) return body[name];
  const lower = name.toLowerCase();
  for (const key of Object.keys(body)) if (key.toLowerCase() === lower) return body[key];
  return undefined;
}

export interface Prelogin {
  kdf: KdfConfig;
  salt: string;
}

export class BitwardenApi {
  constructor(
    readonly endpoints: ServerEndpoints,
    private readonly deviceId: string,
    private readonly fetchFn: FetchFn = (url, init) => fetch(url, init),
  ) {}

  /** KDF parameters for the account; refuses a downgrade below Bitwarden's floors. */
  async prelogin(email: string): Promise<Prelogin> {
    const normalized = email.trim().toLowerCase();
    let response = await this.postJson(`${this.endpoints.identity}/accounts/prelogin/password`, { email: normalized });
    if (response.status === 404 || response.status === 405) {
      response = await this.postJson(`${this.endpoints.identity}/accounts/prelogin`, { email: normalized });
    }
    const body = await readJson(response);
    if (!response.ok) throw new ApiError(response.status, errorMessage(body, response.status), body);
    const settings = field(body, "kdfSettings");
    const pick = (name: string) => field(settings, name) ?? field(body, name);
    const kdfType = pick("kdfType") ?? pick("kdf") ?? 0;
    const iterations = pick("iterations") ?? pick("kdfIterations");
    const salt = field(body, "salt");
    const resolvedSalt = typeof salt === "string" && salt !== "" ? salt : normalized;
    if (kdfType === 1) {
      const memoryMiB = pick("memory") ?? pick("kdfMemory") ?? 64;
      const parallelism = pick("parallelism") ?? pick("kdfParallelism") ?? 4;
      const count = typeof iterations === "number" && iterations !== 0 ? iterations : 3;
      if (
        count < 2 ||
        count > 10 ||
        typeof memoryMiB !== "number" ||
        memoryMiB < 16 ||
        memoryMiB > 1024 ||
        typeof parallelism !== "number" ||
        parallelism < 1 ||
        parallelism > 16
      ) {
        throw new ApiError(0, "The server asked for unsafe Argon2id parameters");
      }
      return { kdf: { type: 1, iterations: count, memoryMiB, parallelism }, salt: resolvedSalt };
    }
    const count = typeof iterations === "number" && iterations !== 0 ? iterations : 600_000;
    if (count < 600_000 || count > 2_000_000) {
      throw new ApiError(0, "The server asked for unsafe PBKDF2 iterations");
    }
    return { kdf: { type: 0, iterations: count }, salt: resolvedSalt };
  }

  async passwordToken(args: {
    email: string;
    passwordHash: Uint8Array;
    twoFactor?: { provider: number; token: string; remember: boolean };
  }): Promise<TokenResult> {
    const form = new URLSearchParams({
      grant_type: "password",
      username: args.email.trim().toLowerCase(),
      password: toBase64(args.passwordHash),
      client_id: "browser",
      scope: "api offline_access",
      deviceIdentifier: this.deviceId,
      deviceType: "3",
      deviceName: "chrome",
    });
    if (args.twoFactor !== undefined) {
      form.set("twoFactorProvider", String(args.twoFactor.provider));
      form.set("twoFactorToken", args.twoFactor.token.trim());
      form.set("twoFactorRemember", args.twoFactor.remember ? "1" : "0");
    }
    const emailBase64 = toBase64(utf8(args.email.trim().toLowerCase()))
      .replaceAll("+", "-")
      .replaceAll("/", "_")
      .replace(/=+$/, "");
    return this.token(form, { "Auth-Email": emailBase64 });
  }

  async refreshToken(refreshToken: string): Promise<TokenResult> {
    const form = new URLSearchParams({
      grant_type: "refresh_token",
      client_id: "browser",
      refresh_token: refreshToken,
    });
    return this.token(form);
  }

  private async token(form: URLSearchParams, extra: Record<string, string> = {}): Promise<TokenResult> {
    const response = await this.fetchFn(`${this.endpoints.identity}/connect/token`, {
      method: "POST",
      headers: headers({ "Content-Type": "application/x-www-form-urlencoded", "cache-control": "no-store", ...extra }),
      body: form.toString(),
    });
    const body = await readJson(response);
    if (!response.ok) {
      const providers = twoFactorProviders(body);
      if (providers !== null) throw new TwoFactorRequired(providers);
      throw new ApiError(response.status, errorMessage(body, response.status), body);
    }
    const accessToken = field(body, "access_token");
    const refreshToken = field(body, "refresh_token");
    const expiresIn = field(body, "expires_in");
    if (typeof accessToken !== "string" || typeof refreshToken !== "string") {
      throw new ApiError(response.status, "The server sent no tokens", body);
    }
    const key = field(body, "key");
    const privateKey = field(body, "privateKey");
    return {
      accessToken,
      refreshToken,
      expiresAt: Date.now() + (typeof expiresIn === "number" ? expiresIn : 3600) * 1000,
      ...(typeof key === "string" ? { key } : {}),
      ...(typeof privateKey === "string" ? { privateKey } : {}),
    };
  }

  async sync(accessToken: string): Promise<unknown> {
    const response = await this.fetchFn(`${this.endpoints.api}/sync?excludeDomains=true`, {
      headers: headers({ Authorization: `Bearer ${accessToken}` }),
    });
    const body = await readJson(response);
    if (!response.ok) throw new ApiError(response.status, errorMessage(body, response.status), body);
    return body;
  }

  /** Creates (POST /ciphers) or replaces (PUT /ciphers/:id) a cipher; returns the stored cipher. */
  async saveCipher(accessToken: string, cipher: Record<string, unknown>, id?: string): Promise<unknown> {
    const response = await this.fetchFn(
      id === undefined ? `${this.endpoints.api}/ciphers` : `${this.endpoints.api}/ciphers/${id}`,
      {
        method: id === undefined ? "POST" : "PUT",
        headers: headers({ Authorization: `Bearer ${accessToken}`, "Content-Type": "application/json" }),
        body: JSON.stringify(cipher),
      },
    );
    const body = await readJson(response);
    if (!response.ok) throw new ApiError(response.status, errorMessage(body, response.status), body);
    return body;
  }

  private postJson(url: string, payload: unknown): Promise<Response> {
    return this.fetchFn(url, {
      method: "POST",
      headers: headers({ "Content-Type": "application/json" }),
      body: JSON.stringify(payload),
    });
  }
}

/**
 * The 2FA providers of a refused token grant, or `null` when the refusal is
 * something else. Bitwarden sends `TwoFactorProviders` (ids) and/or
 * `TwoFactorProviders2` (id → data); Vaultwarden sends both spellings too.
 */
export function twoFactorProviders(body: unknown): number[] | null {
  if (!isObject(body)) return null;
  const list = field(body, "twoFactorProviders");
  if (Array.isArray(list) && list.length > 0) {
    return list.filter((it): it is number => typeof it === "number");
  }
  const map = field(body, "twoFactorProviders2");
  if (isObject(map) && Object.keys(map).length > 0) {
    return Object.keys(map)
      .map(Number)
      .filter((it) => Number.isInteger(it));
  }
  return null;
}

/** Bitwarden two-factor provider ids this extension can answer. */
export const TWO_FACTOR = {
  authenticator: 0,
  email: 1,
  yubikey: 3,
  remember: 5,
} as const;
