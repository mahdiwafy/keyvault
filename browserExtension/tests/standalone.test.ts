// Standalone vault: Bitwarden crypto vectors and the full login → sync →
// unlock → fill/save/passkey flow against a fake Vaultwarden.
import { readFileSync } from "node:fs";
import { describe, expect, it } from "vitest";
import { fromBase64, fromHex, toBase64, toHex, utf8 } from "@keyvault/browser-shared/bytes";
import { serverEndpoints, twoFactorProviders } from "../src/lib/standalone/api";
import {
  buildCoseKey,
  decryptEncString,
  decryptText,
  deriveMasterKey,
  encryptBytes,
  encryptText,
  masterPasswordHash,
  openDataEnvelope,
  openEncString,
  parseEncString,
  parseVaultKey,
  pbkdf2Sha256,
  sealDataEnvelope,
  stretchMasterKey,
  symmetricKey,
  totpCode,
} from "../src/lib/standalone/crypto";
import { StandaloneVault, type StandaloneStorage } from "../src/lib/standalone/service";
import { decryptSync, registrableDomain, uriMatches } from "../src/lib/standalone/vault";
import { cborEncode, cborMap } from "../src/lib/standalone/cbor";
import { xchacha20Poly1305, xaes256Gcm } from "../src/lib/standalone/cose";
import { loadNoise } from "@keyvault/browser-shared/wasm";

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
    verifyAccountKeys: async (args) => (await loadNoise()).verifyAccountState(args),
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
      verifyAccountKeys: async (args) => (await loadNoise()).verifyAccountState(args),
      fetchFn: server.fetchFn,
    });
    await second.init();
    expect(second.snapshot).toEqual({ kind: "unlocked" });
  });

  it("fills with a handle minted before a service-worker restart", async () => {
    const server = await fakeServer();
    const first = makeVault(server.fetchFn);
    await first.vault.login({ server: "https://vault.example.test", email: EMAIL, password: PASSWORD });
    const suggest = await first.vault.request("suggest", { url: "https://login.example.com/" });
    const handle = suggest.items[0]!.handle;
    // The handle is persisted to session storage asynchronously.
    await new Promise((resolve) => setTimeout(resolve, 0));
    const second = new StandaloneVault({
      storage: first.storage,
      sessionStorage: first.sessionStorage,
      onStatus: () => undefined,
      openPopup: async () => undefined,
      verifyAccountKeys: async (args) => (await loadNoise()).verifyAccountState(args),
      fetchFn: server.fetchFn,
    });
    await second.init();
    expect(second.snapshot).toEqual({ kind: "unlocked" });
    // The inline menu still shows the item with this handle; clicking it fills.
    expect(await second.request("fill", { handle, url: "https://example.com/", totp: true })).toMatchObject({
      username: "alice",
      password: "s3cret",
    });
  });
});

// endregion

// region Account encryption v2 (captured vectors)

// Captured from a Bitwarden account encryption v2 test account, as in
// common/src/commonTest/.../BitwardenV2TestVectors.kt: fixture@keyvault.test,
// Argon2id 6 iterations / 32 MiB / parallelism 4.
const V2_EMAIL = "fixture@keyvault.test";
const V2_PASSWORD = "KeyVault fixture password 1";
const V2_PROTECTED_USER_KEY =
  "2.bDZNpAw7Qst3NawkW36j6A==|Ja6SsAQtT0pqjdwKnpuSfNBFK6XhoWq0OS4UK4VQrqYWunjryFHAvgIJSnRqfKE5oUKAXl/sbF3S2jMBiaxTFxIjgU1tqv60n2tij9h51Zo=|HZxfIdcWpUYIWjHdIsuT4kDSINu93niisHKZZn0xMeE=";
const V2_USER_KEY = "pQEEAlAowxjK3Qgs3FXg/iXIHyyiAzoAARF5BIQDBAUGIFggLaNRz23ziXhDjgS0NFRmT4sGog3iQMtv8dqZr6DtS98B";
const V2_PRIVATE_KEY_ENC =
  "7.g1gdowE6AAEReQMZARwEUCjDGMrdCCzcVeD+JcgfLKKhBVgYg3Pj/CxJIR9cNae+ymEKc31dyXAzmpFHWQTR+S9SAomtgUVOGhOI57soXm6zcjpp9Z91JduafpS+LSZ3CwXtVh5xVWqfcSQXf47PFFHzTFq3jvEVYYdn00Eje390kFnIs0bsj8/zN+7wTlgvM6MNRFDOiYFUhqpF/J5m/tuCwEPbzgAY7TEAuJ16/s37SgNFTHeaWYp45YB6/5ub2EYmuDepynWGhZ2dc6yke+zCCEMQPPfHy6qO6QlHuZldWAA9Ob9uZQgLKs9+18gBewwkuyQw3SzM8LHkPFyKPa2lHbspHtPpdYL+IO+gxmAfr92JAWIj3+Wt3fmhjEuWXpdSC164LGAiOIl4VE2Y9i39h4aWiCeFPEBvSfBmUbZZGFogFtUVno5dszJY2U+AolbFoTHxOgShaP1R/Mvbpa7RULBnJCpATLPQ7ttXZ7R9eLXc9sbswdsQ95zdWZdWqpSP0te7mvSF2JEXODxuBf9/bWQY2bnEBNOeIwW5sLfRJbOHycVGD+clXq2BwexO2dbCmy6hgUB1ftGUlZP5NUH8cgQgx95coXEkVIjxYyOvbz1aXrIWlz5iEtyCh/Z0/euVuvjkcOMVCDRJ5XqJNBqkXJS6t0+m71tgnhlz7HQzOFide+AQwCj183PlRUqN3tG/KdYCchfDVTENBWfCBIBAh7ZcA4zG1hJKNGa0eGuV2kZzWGAA1W8k3Kf2cHQEavDFAXB1VxOW6ggILSG9bXSnuS4ZpUqeIaJ5/xpU4h02veJJAayht/S73Ymg5XdKvo++7ieQL+FZgmjGXi51Ajm0kp4EU7EvhRiQ1vJtOdIWRWDUl8Pr0frIErQ9KRXacIW2g5m6JWbxk19R5ItkqOqjAcHXN4UxgXFoekm2L1sNGSFaERcsvVzgu+THdkcepRUrESa8CBCGsLyHR1OatVRZivSaezTmH7Bm4+QmeVH6jzceL4AeXNgVYrcTFvqyBoC53mFBbSrjDnp4p3zfBMK5YvzmRqGPVZt3Wl3P398S3n0qsVPuS9sPA4RDByqF033dj8i92HtNZZYFrjK3Zyq35hfFk/DymztY4bAKJZcExKX6s7mK2ypmcPOXvekyac1mQjxEJpPcM+7et05Nc68YXFAvCPCZP70VkfGf5NwzuT0UaAz6oGMPC1b7YoVnKqpTHLZlkU8eRypSEkQqA5qn95JFvQYiTitZu7ZgECq6pm6EMTDWayfiggvg2s3d/7grtV7XHJdtdZIRJuONXtmuh2I3TeObDoK1e6pElrIwEe5ak/pcQ23Ebg9pFGmSvikO4kuI44ouT+ZN7hLColrMEsIFhXvCuySERmbBj55bBfv48PO1Agrmw3oHIbeE+xop4xoIa3OKMaZc/xExkMUV7R2t9ytAM98cKKcB4mRQfAkFQND4gpOvl6ZSYMEBe6+O6FWRWr2L/K2k3dct5Th8omoh3h08M0M6Z1nv5qffPs5N3j8W+4tFkjwGSWMjVi0IJWmoBZO1hNY5nj7SbwjDBhBc0iOPE2ellGU9u7MGnZRqJBXP3BHzbnTzU6xJtxdnX8m0AylgEaDTsDOqJl32bKwZ8gMEeHSuIOLSabKUOyMvtIqdCEjSKzCyJdczTxd3gwF7JN5TzM2/htlKTGhgzsRQkYNLPEG86AV795PvrpW6k7iFgtDP2Sull6Lo";
const V2_FOLDER_NAME_ENC =
  "7.g1g/owE6AAEReQN4I2FwcGxpY2F0aW9uL3guYml0d2FyZGVuLnV0ZjgtcGFkZGVkBFAowxjK3Qgs3FXg/iXIHyyioQVYGPv9CjbmzZ69K/RoivCZx8w+SC0V3LICGFgw/J4vsoCeSMsCShKmWgRY2CtgP3mEX2wtoKcbyYFNPZFK8PZwCZRlS0/F/XaqNqjM";
const V2_SEALED_BLOB_CIPHER_KEY =
  "vWT6Q8z7HVj7TwVdU79FJlI/LmYWn4/834wSt4zUs3Rot50kpRi7Ys28xvuehFjHAnyXJt126JNf7b8+i4Cicw==";
const V2_SEALED_BLOB =
  '{"format_version":1,"wrapped_cek":"2.gKC0UFChLok8YtyZrxAENw==|q4E16iwtjwaiy4LF4sASYjnYa4ClyL1VBqfton9vaEbuIJitvGfEQOaPtF6lxmAL38W4m0EvQbbJh7r4TCAYmdgOz+nMjeDJh9GZ3xvYIKs=|GbVFGINhwQhFgpLJoJr66OmpDBJ2sgnOacQnBr9Ak7w=","envelope":"g1hHpQEDA3gjYXBwbGljYXRpb24veC5iaXR3YXJkZW4uY2Jvci1wYWRkZWQEUPiwwa58WNl/R8WBDz1uWF86AAE4gQI6AAE4gAGhBUyLetPx1YshDSRFPd9YecoF/nhOxeF8v1Ow84woisfFGkddjCrxZBFGyE897iIIGC+4WpsY4xfFsFcAIGhqZ2NYCTuHAM/pX4sxZuGnBWPoiF7kGIN+B41B8WkPLfDnkr11jTgw3qqx35kBNaJvCE6OwbIYlamFnOEkeE77RzP3SHD5ebfsk1g="}';
const V2_SEALED_LOGIN_CEK = "pQEEAlB8+9YF/hHY0/yVHeUNTTWZAwMEgQQgWCBFQEOa/pFEAAoT6B58DijsgXWk6q/FZcsxI9yTaxl20gQEBAQ=";
const V2_SEALED_LOGIN_ENVELOPE =
  "g1hHpQEDA3gjYXBwbGljYXRpb24veC5iaXR3YXJkZW4uY2Jvci1wYWRkZWQEUHz71gX+EdjT/JUd5Q1NNZk6AAE4gQI6AAE4gAGhBUzDD7STJEdYUa1mXsdZAhLX5BXcwsQp+KJMZPASLkQx8p1jR8Tplk8fwxB20xJbTACk+aN0aCdL/tKwNK3rLm3UjW33llbd6Ylv6YxXxhm13ibOLBzO3l+3061Bfrwaffua3kxA/UWPlclLAz2dvQwQewTXxyxX4CWuOQs6QMDg6GoOINMWB8hW17ruyyVX1HW4JmxvGx33XuAR+V2ef8qWSEC5HJuowzfmVY7ajbqmyYnANnv8uZwd/3hYVFOHQ5pOjn5WV4zvddAZL0bcg+TiEd5jd5WQqGw0tTZrxACawIq/ZaGVp2juJztT1omlOvDB+X53w+BY+rq02kr3S/TvQ94cHY5KIhQtNUKWfXbbvrcZD3dJspOlQ8glbltH3qOSPw9K48RA9bN1P3DiczKC0xAZcdH/I57+7cNDC01DpxWFFov8Pe28Q94emnI+BKtyvBXJNvrKm8IvYhSrKy851LogsBph3lbNqkIwLyk3OAHQDld/TR2ILiHExD0GeECmnJCS9hw2akBPYxy2OcS/yKUa2/qGV5nwAzBM1UshV7b86I94JlClBXCEiR/3MvPJnA9PxZkrH6xIJxsSLvtKYmvPHgq/JZ6e4GbYYSlUbtuCB4r8M0zh/Q6Ii9u1vZmLwsMpVCFOopHOkVsKnF3kVtVdBabhs7epJW68dnoUTnwcaqSOEwUJbKQNm1IMZdPqsNeyvX3WW1DS7IkacALa4g==";

describe("encryption v2 crypto", () => {
  it("unwraps the COSE user key and opens type 7 values", async () => {
    // The captured protected user key is type 2; its prelogin salt was not
    // captured with the vectors (a v2 account's salt is not its email), so
    // the unwrap is exercised with the same user key wrapped here.
    expect(parseEncString(V2_PROTECTED_USER_KEY)?.type).toBe(2);
    const masterKey = await deriveMasterKey(V2_PASSWORD, "fixture-salt", {
      type: 1,
      iterations: 6,
      memoryMiB: 32,
      parallelism: 4,
    });
    const stretched = await stretchMasterKey(masterKey);
    const protectedKey = await encryptBytes(fromBase64(V2_USER_KEY)!, stretched);
    const unwrapped = await decryptEncString(parseEncString(protectedKey)!, stretched);
    expect(toBase64(unwrapped)).toBe(V2_USER_KEY);
    const userKey = parseVaultKey(unwrapped);
    expect(userKey.kind).toBe("cose");
    if (userKey.kind === "cose") expect(userKey.algorithm).toBe("XAES-256-GCM");
    expect(await decryptText(V2_FOLDER_NAME_ENC, userKey)).toBe("Fixture folder");
    // The private key is type 7 PKCS#8 raw bytes, not Base64 text.
    const privateKey = await openEncString(V2_PRIVATE_KEY_ENC, userKey);
    expect(privateKey.contentFormat).toBe("pkcs8");
    expect(privateKey.data.length).toBeGreaterThan(1000);
    // Sealing under the XAES key writes type 7 that opens again.
    const sealed = await encryptText("hello v2", userKey);
    expect(sealed.startsWith("7.")).toBe(true);
    expect(await decryptText(sealed, userKey)).toBe("hello v2");
    // A wrapped legacy key round-trips as a symmetric key.
    const legacy = new Uint8Array(64).map((_, i) => i + 7);
    const wrapped = await encryptBytes(legacy, userKey, "symmetric-key");
    const opened = await openEncString(wrapped, userKey);
    expect(opened.contentFormat).toBe("symmetric-key");
    expect(toBase64(opened.data)).toBe(toBase64(legacy));
  });

  it("opens the sealed login envelope and re-seals a document", async () => {
    const document = await openDataEnvelope(fromBase64(V2_SEALED_LOGIN_CEK)!, fromBase64(V2_SEALED_LOGIN_ENVELOPE)!);
    expect(new TextDecoder().decode(document)).toContain("Fixture login");
    const resealed = await sealDataEnvelope(document);
    const reopened = await openDataEnvelope(resealed.cekEncoded, resealed.envelope);
    expect(toBase64(reopened)).toBe(toBase64(document));
  });

  it("opens XChaCha20-Poly1305 and AES-CBC-HMAC profile type 7 values", async () => {
    // XChaCha key: opens what it seals through the COSE layer directly is not
    // allowed for EncStrings, so build the message with a sealing twin.
    const xchacha = buildCoseKey("XChaCha20-Poly1305", new Uint8Array(16).fill(3), new Uint8Array(32).fill(9), [3, 4]);
    await expect(encryptText("nope", xchacha)).rejects.toThrow(/cannot seal/);
    const { sealCoseEncrypt0 } = await import("../src/lib/standalone/cose");
    const { paddedBytes } = await import("../src/lib/standalone/crypto");
    const message = await sealCoseEncrypt0(
      {
        algorithm: "XChaCha20-Poly1305",
        keyId: new Uint8Array(16).fill(3),
        material: new Uint8Array(32).fill(9),
        operations: new Set([3, 4]),
      },
      [[3, "application/x.bitwarden.utf8-padded"]],
      paddedBytes(utf8("xchacha text"), 32),
    );
    expect(await decryptText(`7.${toBase64(message)}`, xchacha)).toBe("xchacha text");
  });
});

/** Reads a captured vector constant from the Kotlin test vectors (single source). */
function kotlinVector(name: string): string {
  const source = readFileSync(
    new URL(
      "../../common/src/commonTest/kotlin/com/mahdiwafy/keyvault/provider/bitwarden/crypto/BitwardenV2TestVectors.kt",
      import.meta.url,
    ),
    "utf8",
  );
  const start = source.indexOf(`const val ${name} =`);
  if (start < 0) throw new Error(`vector ${name} not found`);
  const lines = source.slice(start).split("\n");
  const parts: string[] = [];
  for (const line of lines.slice(1)) {
    parts.push(...[...line.matchAll(/"([^"]*)"/g)].map((match) => match[1]!));
    if (!line.trimEnd().endsWith("+")) break;
  }
  return parts.join("");
}

async function fakeV2Server(options: { tamperSignedPublicKey?: boolean; omitSignedKeys?: boolean } = {}) {
  const userKey = parseVaultKey(fromBase64(V2_USER_KEY)!);
  const masterKey = await deriveMasterKey(V2_PASSWORD, "fixture-salt", {
    type: 1,
    iterations: 6,
    memoryMiB: 32,
    parallelism: 4,
  });
  const protectedUserKey = await encryptBytes(fromBase64(V2_USER_KEY)!, await stretchMasterKey(masterKey));
  // An organization whose key is wrapped by the user key (type 7), and a
  // sealed login whose cipher key is a legacy key wrapped the same way.
  const orgKeyBytes = new Uint8Array(64).map((_, i) => 200 - i);
  const orgKey = symmetricKey(orgKeyBytes);
  const loginCipherKeyBytes = new Uint8Array(64).map((_, i) => i + 40);
  const loginCipherKey = symmetricKey(loginCipherKeyBytes);
  const noteCipherKeyBytes = fromBase64(V2_SEALED_BLOB_CIPHER_KEY)!;
  const ciphers: Record<string, unknown>[] = [
    {
      id: "sealed-login",
      type: 1,
      name: null,
      notes: null,
      favorite: false,
      reprompt: 0,
      folderId: "folder-1",
      organizationId: null,
      revisionDate: "2027-01-01T00:00:00Z",
      key: await encryptBytes(loginCipherKeyBytes, userKey, "symmetric-key"),
      data: JSON.stringify({
        format_version: 1,
        wrapped_cek: await encryptBytes(fromBase64(V2_SEALED_LOGIN_CEK)!, loginCipherKey, "symmetric-key"),
        envelope: V2_SEALED_LOGIN_ENVELOPE,
      }),
      login: null,
      fields: null,
      attachments: null,
    },
    {
      id: "sealed-note",
      type: 2,
      name: null,
      organizationId: null,
      revisionDate: "2027-01-01T00:00:00Z",
      key: await encryptBytes(noteCipherKeyBytes, userKey, "symmetric-key"),
      data: V2_SEALED_BLOB,
      secureNote: null,
    },
    {
      id: "type7-login",
      type: 1,
      name: await encryptText("Type Seven", userKey),
      organizationId: null,
      revisionDate: "2027-01-01T00:00:00Z",
      key: null,
      data: null,
      login: {
        username: await encryptText("seven-user", userKey),
        password: await encryptText("seven-pw", userKey),
        totp: null,
        uris: [{ uri: await encryptText("https://seven.example.com/", userKey), match: null }],
        fido2Credentials: null,
      },
      fields: [],
    },
    {
      id: "org-login",
      type: 1,
      name: await encryptText("Org Login", orgKey),
      organizationId: "org-1",
      revisionDate: "2027-01-01T00:00:00Z",
      key: null,
      data: null,
      login: {
        username: await encryptText("org-user", orgKey),
        password: await encryptText("org-pw", orgKey),
        totp: null,
        uris: [{ uri: await encryptText("https://org.example.com/", orgKey), match: null }],
        fido2Credentials: [],
      },
    },
  ];
  const requests: { url: string; method: string; body?: string }[] = [];
  const fetchFn = async (url: string, init: RequestInit): Promise<Response> => {
    const method = init.method ?? "GET";
    requests.push({ url, method, body: typeof init.body === "string" ? init.body : undefined });
    const json = (body: unknown, status = 200) =>
      new Response(JSON.stringify(body), { status, headers: { "Content-Type": "application/json" } });
    if (url.endsWith("/identity/accounts/prelogin/password")) {
      return json({ kdf: 1, kdfIterations: 6, kdfMemory: 32, kdfParallelism: 4, salt: "fixture-salt" });
    }
    if (url.endsWith("/identity/connect/token")) {
      const form = new URLSearchParams(String(init.body));
      if (form.get("grant_type") === "refresh_token") {
        return json({ access_token: "access-2", refresh_token: "refresh-2", expires_in: 3600 });
      }
      const expectedHash = toBase64(await masterPasswordHash(masterKey, V2_PASSWORD));
      if (form.get("password") !== expectedHash) return json({ error: "invalid_grant" }, 400);
      return json({
        access_token: "access-1",
        refresh_token: "refresh-1",
        expires_in: 3600,
        Key: protectedUserKey,
        PrivateKey: V2_PRIVATE_KEY_ENC,
      });
    }
    if (url.includes("/api/sync")) {
      return json({
        profile: {
          id: "user-v2",
          email: V2_EMAIL,
          key: protectedUserKey,
          privateKey: null,
          accountKeys: options.omitSignedKeys
            ? {
                signatureKeyPair: null,
                publicKeyEncryptionKeyPair: {
                  wrappedPrivateKey: V2_PRIVATE_KEY_ENC,
                  publicKey: null,
                  signedPublicKey: null,
                },
                securityState: null,
              }
            : {
                signatureKeyPair: {
                  wrappedSigningKey: kotlinVector("ACCOUNT_SIGNING_KEY_ENC_STRING"),
                  verifyingKey: kotlinVector("ACCOUNT_VERIFYING_KEY"),
                },
                publicKeyEncryptionKeyPair: {
                  wrappedPrivateKey: V2_PRIVATE_KEY_ENC,
                  publicKey: kotlinVector("ACCOUNT_PUBLIC_KEY"),
                  signedPublicKey: options.tamperSignedPublicKey
                    ? kotlinVector("ACCOUNT_SIGNED_PUBLIC_KEY").replace(/.$/, "A")
                    : kotlinVector("ACCOUNT_SIGNED_PUBLIC_KEY"),
                },
                securityState: {
                  securityState: kotlinVector("ACCOUNT_SECURITY_STATE"),
                  securityVersion: 2,
                },
              },
          organizations: [
            { id: "org-1", name: "Org", key: await encryptBytes(orgKeyBytes, userKey, "symmetric-key"), status: 2 },
          ],
        },
        folders: [{ id: "folder-1", name: V2_FOLDER_NAME_ENC, revisionDate: "2027-01-01T00:00:00Z" }],
        collections: null,
        ciphers,
        sends: null,
        policies: null,
        domains: null,
      });
    }
    if (url.includes("/api/ciphers/") && method === "PUT") {
      const cipher = JSON.parse(String(init.body)) as Record<string, unknown>;
      cipher.id = url.split("/").pop()!;
      cipher.revisionDate = new Date().toISOString();
      const index = ciphers.findIndex((it) => it.id === cipher.id);
      ciphers[index] = cipher;
      return json(cipher);
    }
    if (url.endsWith("/api/ciphers") && method === "POST") {
      const cipher = JSON.parse(String(init.body)) as Record<string, unknown>;
      cipher.id = `cipher-${ciphers.length + 1}`;
      cipher.revisionDate = new Date().toISOString();
      ciphers.push(cipher);
      return json(cipher);
    }
    return json({ message: "not found" }, 404);
  };
  return { fetchFn, requests, ciphers, userKey };
}

describe("standalone v2 flow", () => {
  it("logs in to an encryption v2 account and reads sealed and type 7 items", async () => {
    const server = await fakeV2Server();
    const { vault, storage, sessionStorage } = makeVault(server.fetchFn);
    await vault.login({ server: "https://vault.example.test", email: V2_EMAIL, password: V2_PASSWORD });
    expect(vault.snapshot).toEqual({ kind: "unlocked" });

    const suggest = await vault.request("suggest", { url: "https://keyguard.test/login" });
    const fixture = suggest.items.find((item) => item.name === "Fixture login");
    expect(fixture).toBeDefined();
    expect(fixture?.username).toBe("fixture-user");
    expect(fixture?.folder).toBe("Fixture folder");
    const fill = await vault.request("fill", { handle: fixture!.handle, url: "https://keyguard.test/login" });
    expect(fill.username).toBe("fixture-user");
    expect(fill.password).toBeTruthy();

    const search = await vault.request("search", { query: "seven", url: "https://seven.example.com/" });
    expect(search.items[0]?.name).toBe("Type Seven");
    const org = await vault.request("search", { query: "org", url: "https://org.example.com/" });
    expect(org.items[0]?.name).toBe("Org Login");

    // Saving over the sealed login re-seals its document, keeping the rest.
    await vault.request("save", { url: "https://keyguard.test/login", username: "fixture-user", password: "new-pw" });
    const put = server.requests.find((r) => r.method === "PUT");
    expect(put).toBeDefined();
    const payload = JSON.parse(put!.body!) as Record<string, unknown>;
    expect(typeof payload.data).toBe("string");
    expect(payload.name).toBeNull();
    const after = await vault.request("suggest", { url: "https://keyguard.test/login" });
    const updated = after.items.find((item) => item.name === "Fixture login");
    const refilled = await vault.request("fill", { handle: updated!.handle, url: "https://keyguard.test/login" });
    expect(refilled.password).toBe("new-pw");
    expect(refilled.username).toBe("fixture-user");

    // A new login on a v2 account is created sealed.
    await vault.request("save", { url: "https://fresh.example.org/login", username: "bob", password: "pw1" });
    const post = server.requests.find((r) => r.method === "POST" && r.url.endsWith("/api/ciphers"));
    const created = JSON.parse(post!.body!) as Record<string, unknown>;
    expect(typeof created.data).toBe("string");
    expect(String(created.key).startsWith("7.")).toBe(true);
    const fresh = await vault.request("search", { query: "fresh", url: "https://fresh.example.org/" });
    expect(fresh.items).toHaveLength(1);

    // PIN unlock and session restore carry the COSE key.
    await vault.setPin("2468");
    await vault.lock();
    await vault.unlockWithPin("2468");
    expect(vault.snapshot).toEqual({ kind: "unlocked" });
    const restored = new StandaloneVault({
      storage,
      sessionStorage,
      onStatus: () => undefined,
      openPopup: async () => undefined,
      verifyAccountKeys: async (args) => (await loadNoise()).verifyAccountState(args),
      fetchFn: server.fetchFn,
    });
    await restored.init();
    expect(restored.snapshot).toEqual({ kind: "unlocked" });
    await restored.lock();
    await expect(restored.unlockWithPassword("wrong")).rejects.toMatchObject({ code: "standalone_wrong_password" });
    await restored.unlockWithPassword(V2_PASSWORD);
    expect(restored.snapshot).toEqual({ kind: "unlocked" });
  });

  it("rejects v2 account keys whose signature does not verify", async () => {
    const server = await fakeV2Server({ tamperSignedPublicKey: true });
    const { vault } = makeVault(server.fetchFn);
    await expect(
      vault.login({ server: "https://vault.example.test", email: V2_EMAIL, password: V2_PASSWORD }),
    ).rejects.toMatchObject({ code: expect.stringContaining("standalone_untrusted_account_keys") });
    expect(vault.active).toBe(false);
  });

  it("rejects a v2 account without signed account keys", async () => {
    const server = await fakeV2Server({ omitSignedKeys: true });
    const { vault } = makeVault(server.fetchFn);
    await expect(
      vault.login({ server: "https://vault.example.test", email: V2_EMAIL, password: V2_PASSWORD }),
    ).rejects.toMatchObject({ code: expect.stringContaining("standalone_untrusted_account_keys") });
    expect(vault.active).toBe(false);
  });

  it("periodic/manual sync picks up items added elsewhere without re-unlock", async () => {
    const server = await fakeServer();
    const { vault } = makeVault(server.fetchFn);
    await vault.login({ server: "https://vault.example.test", email: EMAIL, password: PASSWORD });
    // Another device adds an item directly on the server.
    server.ciphers.push({
      id: "cipher-phone",
      type: 1,
      name: await encryptText("From Phone", server.userKey),
      revisionDate: "2027-01-02T00:00:00Z",
      login: {
        username: await encryptText("phone-user", server.userKey),
        password: await encryptText("phone-pw", server.userKey),
        uris: [{ uri: await encryptText("https://phone.example.com/", server.userKey), match: null }],
        fido2Credentials: [],
      },
    });
    expect((await vault.request("search", { query: "phone", url: "https://phone.example.com/" })).items).toHaveLength(
      0,
    );
    await vault.syncNow();
    const found = await vault.request("search", { query: "phone", url: "https://phone.example.com/" });
    expect(found.items).toHaveLength(1);
    expect(found.items[0]?.name).toBe("From Phone");
  });

  it("reports the failing stage with secret-free detail", async () => {
    const server = await fakeV2Server();
    // Corrupt the wrapped user key's MAC: unwrap must fail specifically.
    const badFetch = async (url: string, init: RequestInit): Promise<Response> => {
      const response = await server.fetchFn(url, init);
      if (!url.endsWith("/identity/connect/token")) return response;
      const body = (await response.clone().json()) as Record<string, unknown>;
      if (typeof body.Key === "string") body.Key = body.Key.replace(/.$/, "A");
      return new Response(JSON.stringify(body), { status: response.status });
    };
    const { vault } = makeVault(badFetch);
    await expect(
      vault.login({ server: "https://vault.example.test", email: V2_EMAIL, password: V2_PASSWORD }),
    ).rejects.toMatchObject({ code: expect.stringContaining("standalone_unwrap_failed:") });
    expect(vault.active).toBe(false);
  });
});

// endregion

describe("realistic legacy payloads", () => {
  it("reads PascalCase sync with null fields and a type 2 org key", async () => {
    const userKeyBytes = new Uint8Array(64).map((_, i) => i + 3);
    const userKey = symmetricKey(userKeyBytes);
    const orgKeyBytes = new Uint8Array(64).map((_, i) => 90 + i);
    const orgKey = symmetricKey(orgKeyBytes);
    const enc = (text: string) => encryptText(text, userKey);
    const orgEnc = (text: string) => encryptText(text, orgKey);
    const sync = {
      Profile: {
        Id: "user-1",
        Email: EMAIL,
        Key: "2.unused",
        PrivateKey: null,
        AccountKeys: null,
        Organizations: [{ Id: "org-9", Name: "Org", Key: await encryptBytes(orgKeyBytes, userKey), Status: 2 }],
      },
      Folders: [{ Id: "folder-9", Name: await enc("Legacy folder") }],
      Collections: null,
      Ciphers: [
        {
          Id: "cipher-9",
          Type: 1,
          Name: await orgEnc("Pascal Org Login"),
          Notes: null,
          Favorite: false,
          Reprompt: 0,
          FolderId: null,
          OrganizationId: "org-9",
          RevisionDate: "2027-01-01T00:00:00Z",
          Key: null,
          Data: null,
          Login: {
            Username: await orgEnc("pascal-user"),
            Password: await orgEnc("pascal-pw"),
            Totp: null,
            Uris: [{ Uri: await orgEnc("https://pascal.example.com/"), Match: null }],
            Fido2Credentials: null,
          },
          Fields: null,
          Attachments: null,
          PasswordHistory: null,
        },
      ],
      Sends: null,
      Policies: null,
    };
    const vault = await decryptSync(sync, userKey);
    expect(vault.folders.get("folder-9")).toBe("Legacy folder");
    expect(vault.items).toHaveLength(1);
    expect(vault.items[0]?.name).toBe("Pascal Org Login");
    expect(vault.items[0]?.login?.username).toBe("pascal-user");
  });

  it("unwraps an RSA org key with the legacy wrapped private key", async () => {
    const pair = await crypto.subtle.generateKey(
      { name: "RSA-OAEP", modulusLength: 2048, publicExponent: new Uint8Array([1, 0, 1]), hash: "SHA-256" },
      true,
      ["encrypt", "decrypt"],
    );
    const pkcs8 = new Uint8Array(await crypto.subtle.exportKey("pkcs8", pair.privateKey));
    const userKey = symmetricKey(new Uint8Array(64).map((_, i) => i + 11));
    const orgKeyBytes = new Uint8Array(64).map((_, i) => 150 - i);
    const orgKey = symmetricKey(orgKeyBytes);
    const wrappedOrg = new Uint8Array(
      await crypto.subtle.encrypt({ name: "RSA-OAEP" }, pair.publicKey, orgKeyBytes.slice().buffer as ArrayBuffer),
    );
    const sync = {
      profile: {
        email: EMAIL,
        privateKey: await encryptText(toBase64(pkcs8), userKey),
        organizations: [{ id: "org-rsa", key: `3.${toBase64(wrappedOrg)}` }],
      },
      folders: [],
      ciphers: [
        {
          id: "cipher-rsa",
          type: 1,
          name: await encryptText("RSA Org", orgKey),
          organizationId: "org-rsa",
          revisionDate: "2027-01-01T00:00:00Z",
          login: { username: await encryptText("rsa-user", orgKey), uris: [], fido2Credentials: [] },
        },
      ],
    };
    const vault = await decryptSync(sync, userKey);
    expect(vault.items[0]?.name).toBe("RSA Org");
    expect(vault.items[0]?.login?.username).toBe("rsa-user");
  });
});

describe("COSE content ciphers", () => {
  it("XAES-256-GCM matches the C2SP known-answer vectors", async () => {
    const nonce = utf8("ABCDEFGHIJKLMNOPQRSTUVWX");
    const first = await xaes256Gcm(new Uint8Array(32).fill(1), nonce, new Uint8Array(0), utf8("XAES-256-GCM"), false);
    expect(toHex(first)).toBe("ce546ef63c9cc60765923609b33a9a1974e96e52daf2fcf7075e2271");
    const second = await xaes256Gcm(
      new Uint8Array(32).fill(3),
      nonce,
      utf8("c2sp.org/XAES-256-GCM"),
      utf8("XAES-256-GCM"),
      false,
    );
    expect(toHex(second)).toBe("986ec1832593df5443a179437fd083bf3fdb41abd740a21f71eb769d");
    expect(
      new TextDecoder().decode(await xaes256Gcm(new Uint8Array(32).fill(1), nonce, new Uint8Array(0), first, true)),
    ).toBe("XAES-256-GCM");
  });

  it("XChaCha20-Poly1305 matches the draft vector", () => {
    const key = fromHex("808182838485868788898a8b8c8d8e8f909192939495969798999a9b9c9d9e9f");
    const nonce = fromHex("404142434445464748494a4b4c4d4e4f5051525354555657");
    const aad = fromHex("50515253c0c1c2c3c4c5c6c7");
    const plaintext = utf8(
      "Ladies and Gentlemen of the class of '99: If I could offer you only one tip for the future, sunscreen would be it.",
    );
    const sealed = xchacha20Poly1305(key, nonce, aad, plaintext, false);
    expect(toHex(sealed)).toBe(
      "bd6d179d3e83d43b9576579493c0e939572a1700252bfaccbed2902c21396cbb" +
        "731c7f1b0b4aa6440bf3a82f4eda7e39ae64c6708c54c216cb96b72e1213b452" +
        "2f8c9ba40db5d945b11b69b982c1bb9e3f3fac2bc369488f76b2383565d3fff9" +
        "21f9664c97637da9768812f615c68b13b52e" +
        "c0875924c1c7987947deafd8780acf49",
    );
    expect(new TextDecoder().decode(xchacha20Poly1305(key, nonce, aad, sealed, true))).toBe(
      new TextDecoder().decode(plaintext),
    );
  });

  it("opens the AES-256-CBC-HMAC-SHA256 profile under a legacy key", async () => {
    // Built as the Rust core's legacy_encrypt0 test builder builds it.
    const keyBytes = new Uint8Array(64).map((_, i) => (i * 5 + 3) & 0xff);
    const key = symmetricKey(keyBytes);
    const thumbprint = new Uint8Array(
      await crypto.subtle.digest(
        "SHA-256",
        new Uint8Array([0xa2, 0x01, 0x04, 0x20, 0x58, 0x40, ...keyBytes]).slice().buffer as ArrayBuffer,
      ),
    );
    const iv = new Uint8Array(16).map((_, i) => 0xe0 + i);
    const protectedBytes = cborEncode(
      cborMap([
        [1, -70011],
        [3, "application/x.bitwarden.utf8-padded"],
        [4, thumbprint.slice(0, 16)],
      ]),
    );
    const aad = cborEncode(["Encrypt0", protectedBytes, new Uint8Array(0)]);
    const { paddedBytes } = await import("../src/lib/standalone/crypto");
    const plaintext = paddedBytes(utf8("KeyVault type 7 text message"), 32);
    const encKey = await crypto.subtle.importKey(
      "raw",
      key.enc.slice().buffer as ArrayBuffer,
      { name: "AES-CBC" },
      false,
      ["encrypt"],
    );
    const ciphertext = new Uint8Array(
      await crypto.subtle.encrypt(
        { name: "AES-CBC", iv: iv.slice().buffer as ArrayBuffer },
        encKey,
        plaintext.slice().buffer as ArrayBuffer,
      ),
    );
    const u64be = (n: number) => {
      const bytes = new Uint8Array(8);
      new DataView(bytes.buffer).setBigUint64(0, BigInt(n));
      return bytes;
    };
    const macKey = await crypto.subtle.importKey(
      "raw",
      key.mac.slice().buffer as ArrayBuffer,
      { name: "HMAC", hash: "SHA-256" },
      false,
      ["sign"],
    );
    const macData = new Uint8Array([
      ...utf8("bitwarden.aes256-cbc-hmac-sha256-aead.v1"),
      ...iv,
      ...u64be(ciphertext.length),
      ...ciphertext,
      ...u64be(aad.length),
      ...aad,
    ]);
    const mac = new Uint8Array(await crypto.subtle.sign("HMAC", macKey, macData.slice().buffer as ArrayBuffer));
    const message = cborEncode([protectedBytes, cborMap([[5, iv]]), new Uint8Array([...ciphertext, ...mac])]);
    expect(await decryptText(`7.${toBase64(message)}`, key)).toBe("KeyVault type 7 text message");
  });
});
