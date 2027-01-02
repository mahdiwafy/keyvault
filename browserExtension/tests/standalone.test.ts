// Standalone vault: Bitwarden crypto vectors and the full login → sync →
// unlock → fill/save/passkey flow against a fake Vaultwarden.
import { describe, expect, it } from "vitest";
import { fromHex, toBase64, toHex, utf8 } from "@keyvault/browser-shared/bytes";
import { serverEndpoints, twoFactorProviders } from "../src/lib/standalone/api";
import {
  decryptEncString,
  decryptText,
  deriveMasterKey,
  encryptText,
  masterPasswordHash,
  parseEncString,
  pbkdf2Sha256,
  stretchMasterKey,
  symmetricKey,
  totpCode,
} from "../src/lib/standalone/crypto";
import { StandaloneVault, type StandaloneStorage } from "../src/lib/standalone/service";
import { registrableDomain, uriMatches } from "../src/lib/standalone/vault";

describe("crypto vectors", () => {
  it("PBKDF2-HMAC-SHA256 matches the known vector", async () => {
    // RFC-style vector, also used by util/crypto's wasm smoke test.
    const key = await pbkdf2Sha256(utf8("password"), utf8("salt"), 1);
    expect(toHex(key)).toBe("120fb6cffcf8b32c43e7225256c4f837a86548c92ccc35480805987cb70be17b");
  });

  it("master key + password hash derivation is deterministic and salted", async () => {
    const a = await deriveMasterKey("correct horse", "user@example.com", { type: 0, iterations: 600_000 });
    const b = await deriveMasterKey("correct horse", "user@example.com", { type: 0, iterations: 600_000 });
    const c = await deriveMasterKey("correct horse", "other@example.com", { type: 0, iterations: 600_000 });
    expect(toHex(a)).toBe(toHex(b));
    expect(toHex(a)).not.toBe(toHex(c));
    const hash = await masterPasswordHash(a, "correct horse");
    expect(hash).toHaveLength(32);
    expect(toHex(hash)).not.toBe(toHex(a));
  });

  it("Argon2id master key derivation works and depends on parameters", async () => {
    const a = await deriveMasterKey("pw", "user@example.com", {
      type: 1,
      iterations: 2,
      memoryMiB: 16,
      parallelism: 1,
    });
    const b = await deriveMasterKey("pw", "user@example.com", {
      type: 1,
      iterations: 3,
      memoryMiB: 16,
      parallelism: 1,
    });
    expect(a).toHaveLength(32);
    expect(toHex(a)).not.toBe(toHex(b));
  });

  it("decrypts the fused AES-CBC/HMAC EncString vector", async () => {
    // util/crypto/wasm/smoke.mjs: enc 0..31, mac 32..63, iv 64..79.
    const enc = new Uint8Array(32).map((_, i) => i);
    const mac = new Uint8Array(32).map((_, i) => i + 32);
    const iv = new Uint8Array(16).map((_, i) => i + 64);
    const ciphertext = fromHex(
      "b3ae5dcb9dd806f8266f89d2e9e3489d37964364df9a2b1767d16f3fda8f82ae088a3c1a342b9b5b72417ed002bc0248",
    );
    const macBytes = fromHex("6f9cc3bd0c5cd61850923fe87d0edb133fc1f84e7f7a513658b87dd2d35359c8");
    const text = `2.${toBase64(iv)}|${toBase64(ciphertext)}|${toBase64(macBytes)}`;
    const parsed = parseEncString(text)!;
    const plain = await decryptEncString(parsed, { enc, mac });
    expect(new TextDecoder().decode(plain)).toBe("Bitwarden fused AES-CBC/HMAC test vector");
    // A tampered MAC is rejected before decryption.
    const bad = parseEncString(`2.${toBase64(iv)}|${toBase64(ciphertext)}|${toBase64(new Uint8Array(32))}`)!;
    await expect(decryptEncString(bad, { enc, mac })).rejects.toThrow();
  });

  it("encrypt/decrypt round-trips and stretch differs from the master key", async () => {
    const master = await deriveMasterKey("pw", "a@b.c", { type: 0, iterations: 600_000 });
    const stretched = await stretchMasterKey(master);
    expect(toHex(stretched.enc)).not.toBe(toHex(master));
    const enc = await encryptText("hello vault", stretched);
    expect(enc.startsWith("2.")).toBe(true);
    expect(await decryptText(enc, stretched)).toBe("hello vault");
  });

  it("TOTP matches RFC 6238", async () => {
    // Secret "12345678901234567890" in Base32; T=59s → 94287082 (8 digits).
    const secret = "GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ";
    expect(await totpCode(secret, 59_000)).toBe("287082");
    expect(await totpCode(`otpauth://totp/x?secret=${secret}&digits=8`, 59_000)).toBe("94287082");
  });
});

describe("server endpoints", () => {
  it("resolves cloud and self-hosted servers", () => {
    expect(serverEndpoints("")).toEqual({
      base: "https://vault.bitwarden.com",
      identity: "https://identity.bitwarden.com",
      api: "https://api.bitwarden.com",
    });
    expect(serverEndpoints("bitwarden.eu").api).toBe("https://api.bitwarden.eu");
    expect(serverEndpoints("https://vault.mahdiwafy.my.id/")).toEqual({
      base: "https://vault.mahdiwafy.my.id",
      identity: "https://vault.mahdiwafy.my.id/identity",
      api: "https://vault.mahdiwafy.my.id/api",
    });
    expect(serverEndpoints("example.com/bw").identity).toBe("https://example.com/bw/identity");
  });

  it("reads two-factor providers in both spellings", () => {
    expect(twoFactorProviders({ TwoFactorProviders: [0, 1] })).toEqual([0, 1]);
    expect(twoFactorProviders({ twoFactorProviders2: { "0": null } })).toEqual([0]);
    expect(twoFactorProviders({ error: "invalid_grant" })).toBeNull();
  });
});

describe("URI matching", () => {
  it("matches by domain, host, exact, regex and never", () => {
    expect(uriMatches({ uri: "https://example.com", match: null }, "https://login.example.com/x")).toBe(true);
    expect(uriMatches({ uri: "https://example.com", match: 1 }, "https://login.example.com/x")).toBe(false);
    expect(uriMatches({ uri: "https://example.com/login", match: 3 }, "https://example.com/login")).toBe(true);
    expect(uriMatches({ uri: "https://example.com/login", match: 3 }, "https://example.com/other")).toBe(false);
    expect(uriMatches({ uri: "^https://.*\\.example\\.com", match: 4 }, "https://a.example.com/")).toBe(true);
    expect(uriMatches({ uri: "https://example.com", match: 5 }, "https://example.com/")).toBe(false);
    expect(registrableDomain("login.bank.co.id")).toBe("bank.co.id");
  });
});

// region Fake Vaultwarden

class MemoryStorage implements StandaloneStorage {
  readonly values = new Map<string, unknown>();
  async get(key: string) {
    return this.values.has(key) ? { [key]: structuredClone(this.values.get(key)) } : {};
  }
  async set(items: Record<string, unknown>) {
    for (const [key, value] of Object.entries(items)) this.values.set(key, structuredClone(value));
  }
  async remove(key: string) {
    this.values.delete(key);
  }
}

const EMAIL = "user@example.com";
const PASSWORD = "correct horse battery staple";

async function fakeServer(options: { twoFactor?: boolean } = {}) {
  const userKeyBytes = new Uint8Array(64).map((_, i) => i + 1);
  const userKey = symmetricKey(userKeyBytes);
  const masterKey = await deriveMasterKey(PASSWORD, EMAIL, { type: 0, iterations: 600_000 });
  const stretched = await stretchMasterKey(masterKey);
  const { encryptBytes } = await import("../src/lib/standalone/crypto");
  const wrappedUserKey = await encryptBytes(userKeyBytes, stretched);
  const enc = (text: string) => encryptText(text, userKey);
  const ciphers: Record<string, unknown>[] = [
    {
      id: "cipher-1",
      type: 1,
      name: await enc("Example"),
      favorite: true,
      revisionDate: "2027-01-01T00:00:00Z",
      login: {
        username: await enc("alice"),
        password: await enc("s3cret"),
        totp: await enc("GEZDGNBVGY3TQOJQGEZDGNBVGY3TQOJQ"),
        uris: [{ uri: await enc("https://example.com"), match: null }],
        fido2Credentials: [],
      },
    },
    {
      id: "cipher-2",
      type: 3,
      name: await enc("My Card"),
      revisionDate: "2027-01-01T00:00:00Z",
      card: {
        cardholderName: await enc("Alice L"),
        brand: await enc("Visa"),
        number: await enc("4111111111111111"),
        expMonth: await enc("12"),
        expYear: await enc("2030"),
        code: await enc("123"),
      },
    },
  ];
  const requests: { url: string; method: string; body?: string }[] = [];
  let tokenCount = 0;
  const fetchFn = async (url: string, init: RequestInit): Promise<Response> => {
    const method = init.method ?? "GET";
    requests.push({ url, method, body: typeof init.body === "string" ? init.body : undefined });
    const json = (body: unknown, status = 200) =>
      new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });
    if (url.endsWith("/identity/accounts/prelogin/password")) {
      return json({ kdf: 0, kdfIterations: 600_000, kdfMemory: null, kdfParallelism: null });
    }
    if (url.endsWith("/identity/connect/token")) {
      const form = new URLSearchParams(String(init.body));
      if (form.get("grant_type") === "refresh_token") {
        tokenCount++;
        return json({ access_token: `access-${tokenCount}`, refresh_token: "refresh-2", expires_in: 3600 });
      }
      if (options.twoFactor && form.get("twoFactorToken") !== "123456") {
        return json({ error: "invalid_grant", TwoFactorProviders: [0], TwoFactorProviders2: { "0": null } }, 400);
      }
      const expectedHash = toBase64(await masterPasswordHash(masterKey, PASSWORD));
      if (form.get("password") !== expectedHash) return json({ error: "invalid_grant" }, 400);
      return json({
        access_token: "access-1",
        refresh_token: "refresh-1",
        expires_in: 3600,
        key: wrappedUserKey,
      });
    }
    if (url.includes("/api/sync")) {
      return json({
        profile: { id: "user-1", email: EMAIL, key: wrappedUserKey, organizations: [] },
        folders: [],
        ciphers,
      });
    }
    if (url.endsWith("/api/ciphers") && method === "POST") {
      const cipher = JSON.parse(String(init.body)) as Record<string, unknown>;
      cipher.id = `cipher-${ciphers.length + 1}`;
      cipher.revisionDate = new Date().toISOString();
      ciphers.push(cipher);
      return json(cipher);
    }
    if (url.includes("/api/ciphers/") && method === "PUT") {
      const id = url.split("/").pop()!;
      const cipher = JSON.parse(String(init.body)) as Record<string, unknown>;
      cipher.id = id;
      cipher.revisionDate = new Date().toISOString();
      const index = ciphers.findIndex((it) => it.id === id);
      ciphers[index] = cipher;
      return json(cipher);
    }
    return json({ message: "not found" }, 404);
  };
  return { fetchFn, requests, ciphers, userKey };
}

function makeVault(fetchFn: (url: string, init: RequestInit) => Promise<Response>) {
  const storage = new MemoryStorage();
  const sessionStorage = new MemoryStorage();
  const statuses: unknown[] = [];
  const vault = new StandaloneVault({
    storage,
    sessionStorage,
    onStatus: (status) => statuses.push(status),
    openPopup: async () => undefined,
    fetchFn,
  });
  return { vault, storage, sessionStorage, statuses };
}

describe("standalone flow", () => {
  it("logs in, syncs, fills, saves, locks and unlocks", async () => {
    const server = await fakeServer();
    const { vault, storage } = makeVault(server.fetchFn);
    await vault.init();
    expect(vault.active).toBe(false);

    const result = await vault.login({ server: "https://vault.example.test", email: EMAIL, password: PASSWORD });
    expect(result).toEqual({});
    expect(vault.snapshot).toEqual({ kind: "unlocked" });
    // The master password is nowhere in storage.
    expect(JSON.stringify([...storage.values.values()])).not.toContain(PASSWORD);

    const suggest = await vault.request("suggest", { url: "https://login.example.com/" });
    expect(suggest.items).toHaveLength(1);
    expect(suggest.items[0]).toMatchObject({ name: "Example", username: "alice", matched: true, favorite: true });
    const handle = suggest.items[0]!.handle;
    expect(await vault.request("fill", { handle, url: "https://example.com/", totp: true })).toMatchObject({
      username: "alice",
      password: "s3cret",
    });
    expect((await vault.request("totp", { handle, url: "https://example.com/" })).code).toMatch(/^\d{6}$/);

    const cards = await vault.request("suggest_cards", {
      origin: "https://example.com",
      targets: { number: "x" },
      offset: 0,
    });
    expect(cards.items[0]).toMatchObject({ last4: "1111", brand: "Visa" });

    // Save a new login, then update its password.
    await vault.request("save", { url: "https://newsite.example.org/login", username: "bob", password: "pw1" });
    const search = await vault.request("search", { query: "newsite", url: "https://newsite.example.org/" });
    expect(search.items).toHaveLength(1);
    await vault.request("save", { url: "https://newsite.example.org/login", username: "bob", password: "pw2" });
    const after = await vault.request("suggest", { url: "https://newsite.example.org/" });
    const fill = await vault.request("fill", { handle: after.items[0]!.handle, url: "https://newsite.example.org/" });
    expect(fill.password).toBe("pw2");

    // Lock, wrong password, right password, PIN.
    await vault.setPin("1357");
    await vault.lock();
    expect(vault.snapshot?.kind).toBe("locked");
    await expect(vault.request("suggest", { url: "https://example.com/" })).rejects.toThrow();
    await expect(vault.unlockWithPassword("wrong")).rejects.toThrow();
    await vault.unlockWithPin("1357");
    expect(vault.snapshot).toEqual({ kind: "unlocked" });
    await vault.lock();
    await vault.unlockWithPassword(PASSWORD);
    expect(vault.snapshot).toEqual({ kind: "unlocked" });

    await vault.logout();
    expect(vault.active).toBe(false);
    expect(storage.values.size).toBe(0);
  });

  it("asks for a two-factor code and accepts it", async () => {
    const server = await fakeServer({ twoFactor: true });
    const { vault } = makeVault(server.fetchFn);
    const first = await vault.login({ server: "https://vault.example.test", email: EMAIL, password: PASSWORD });
    expect(first.twoFactor).toEqual([0]);
    expect(vault.active).toBe(false);
    const second = await vault.login({
      server: "https://vault.example.test",
      email: EMAIL,
      password: PASSWORD,
      twoFactorToken: "123456",
    });
    expect(second).toEqual({});
    expect(vault.snapshot).toEqual({ kind: "unlocked" });
  });

  it("creates and uses a passkey stored in the vault", async () => {
    const server = await fakeServer();
    const { vault } = makeVault(server.fetchFn);
    await vault.login({ server: "https://vault.example.test", email: EMAIL, password: PASSWORD });
    const created = await vault.request("passkey_create", {
      origin: "https://example.com",
      same_origin_with_ancestors: true,
      options: {
        challenge: "Y2hhbGxlbmdl",
        rp: { id: "example.com", name: "Example" },
        user: { id: "dXNlcg", name: "alice", displayName: "Alice" },
        pubKeyCredParams: [{ type: "public-key", alg: -7 }],
        excludeCredentials: [],
      },
    });
    const credential = created.credential as { id: string; response: { attestationObject: string } };
    expect(credential.id).toBeTruthy();
    expect(credential.response.attestationObject).toBeTruthy();
    // It was written to the server and re-synced.
    expect(server.requests.some((r) => r.method === "PUT" || r.method === "POST")).toBe(true);

    const assertion = await vault.request("passkey_get", {
      origin: "https://example.com",
      mediation: "required",
      same_origin_with_ancestors: true,
      options: {
        challenge: "Y2hhbGxlbmdlMg",
        rpId: "example.com",
        allowCredentials: [{ type: "public-key", id: credential.id }],
      },
    });
    const got = assertion.credential as { id: string; response: { signature: string; userHandle?: string } };
    expect(got.id).toBe(credential.id);
    expect(got.response.signature).toBeTruthy();
    expect(got.response.userHandle).toBe("dXNlcg");

    // Excluding the existing credential refuses a second create.
    await expect(
      vault.request("passkey_create", {
        origin: "https://example.com",
        same_origin_with_ancestors: true,
        options: {
          challenge: "Y2hhbGxlbmdl",
          rp: { id: "example.com", name: "Example" },
          user: { id: "dXNlcg", name: "alice" },
          excludeCredentials: [{ type: "public-key", id: credential.id }],
        },
      }),
    ).rejects.toThrow();
  });

  it("restores the unlocked session from session storage", async () => {
    const server = await fakeServer();
    const first = makeVault(server.fetchFn);
    await first.vault.login({ server: "https://vault.example.test", email: EMAIL, password: PASSWORD });
    const second = new StandaloneVault({
      storage: first.storage,
      sessionStorage: first.sessionStorage,
      onStatus: () => undefined,
      openPopup: async () => undefined,
      fetchFn: server.fetchFn,
    });
    await second.init();
    expect(second.snapshot).toEqual({ kind: "unlocked" });
  });
});

// endregion
