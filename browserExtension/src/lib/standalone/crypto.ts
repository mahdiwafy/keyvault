// Bitwarden-compatible cryptography for the standalone vault, built only on
// WebCrypto and hash-wasm's Argon2id. No primitive is implemented here: AES-CBC,
// HMAC, PBKDF2, HKDF, RSA-OAEP and ECDSA come from `crypto.subtle`.
import { argon2id } from "hash-wasm";
import { bytesEqual, concatBytes, fromBase64, randomBytes, toBase64, utf8 } from "@keyvault/browser-shared/bytes";

/** A symmetric key pair: 32-byte encryption key and 32-byte MAC key. */
export interface SymmetricKey {
  enc: Uint8Array;
  mac: Uint8Array;
}

export function symmetricKey(bytes: Uint8Array): SymmetricKey {
  if (bytes.length !== 64) throw new Error(`A Bitwarden symmetric key is 64 bytes, got ${bytes.length}`);
  return { enc: bytes.slice(0, 32), mac: bytes.slice(32, 64) };
}

export function keyBytes(key: SymmetricKey): Uint8Array {
  return concatBytes(key.enc, key.mac);
}

const subtle = () => globalThis.crypto.subtle;

function buf(bytes: Uint8Array): ArrayBuffer {
  return bytes.slice().buffer as ArrayBuffer;
}

async function hmacSha256(key: Uint8Array, data: Uint8Array): Promise<Uint8Array> {
  const cryptoKey = await subtle().importKey("raw", buf(key), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  return new Uint8Array(await subtle().sign("HMAC", cryptoKey, buf(data)));
}

export async function sha256(data: Uint8Array): Promise<Uint8Array> {
  return new Uint8Array(await subtle().digest("SHA-256", buf(data)));
}

/** PBKDF2-HMAC-SHA256, as Bitwarden's KDF and master-password hash use it. */
export async function pbkdf2Sha256(
  password: Uint8Array,
  salt: Uint8Array,
  iterations: number,
  length = 32,
): Promise<Uint8Array> {
  const key = await subtle().importKey("raw", buf(password), "PBKDF2", false, ["deriveBits"]);
  const bits = await subtle().deriveBits(
    { name: "PBKDF2", hash: "SHA-256", salt: buf(salt), iterations },
    key,
    length * 8,
  );
  return new Uint8Array(bits);
}

export type KdfConfig =
  { type: 0; iterations: number } | { type: 1; iterations: number; memoryMiB: number; parallelism: number };

/**
 * The master key: PBKDF2-HMAC-SHA256(password, salt) or Argon2id with
 * salt = SHA-256(salt), exactly as Bitwarden derives it.
 */
export async function deriveMasterKey(password: string, salt: string, kdf: KdfConfig): Promise<Uint8Array> {
  if (kdf.type === 0) return pbkdf2Sha256(utf8(password), utf8(salt), kdf.iterations);
  const saltHash = await sha256(utf8(salt));
  return argon2id({
    password,
    salt: saltHash,
    parallelism: kdf.parallelism,
    iterations: kdf.iterations,
    memorySize: kdf.memoryMiB * 1024,
    hashLength: 32,
    outputType: "binary",
  });
}

/** What the token endpoint receives as `password`: PBKDF2(masterKey, password, 1). */
export async function masterPasswordHash(masterKey: Uint8Array, password: string): Promise<Uint8Array> {
  return pbkdf2Sha256(masterKey, utf8(password), 1);
}

/** HKDF-Expand (RFC 5869) with the master key as PRK, as Bitwarden stretches it. */
async function hkdfExpand(prk: Uint8Array, info: string, length = 32): Promise<Uint8Array> {
  const out: Uint8Array[] = [];
  let previous: Uint8Array = new Uint8Array(0);
  for (let counter = 1; out.reduce((n, part) => n + part.length, 0) < length; counter++) {
    previous = await hmacSha256(prk, concatBytes(previous, utf8(info), new Uint8Array([counter])));
    out.push(previous);
  }
  return concatBytes(...out).slice(0, length);
}

/** The stretched master key that unwraps the user key. */
export async function stretchMasterKey(masterKey: Uint8Array): Promise<SymmetricKey> {
  return { enc: await hkdfExpand(masterKey, "enc"), mac: await hkdfExpand(masterKey, "mac") };
}

/**
 * A Bitwarden EncString: `type.iv|ciphertext|mac` in Base64. Types:
 * 0 = AES-256-CBC, 2 = AES-256-CBC + HMAC-SHA256, 3 = RSA-OAEP-SHA256,
 * 4 = RSA-OAEP-SHA1, 5/6 = the HMAC variants of 3/4. Only 0/2/3/4 are read;
 * everything written here is type 2.
 */
export interface EncString {
  type: number;
  iv?: Uint8Array;
  data: Uint8Array;
  mac?: Uint8Array;
}

export function parseEncString(text: string): EncString | null {
  const dot = text.indexOf(".");
  if (dot < 1) return null;
  const type = Number(text.slice(0, dot));
  if (!Number.isInteger(type) || type < 0 || type > 6) return null;
  const parts = text
    .slice(dot + 1)
    .split("|")
    .map((part) => fromBase64(part));
  if (parts.some((part) => part === null)) return null;
  const [first, second, third] = parts as Uint8Array[];
  if (type <= 2) {
    if (first === undefined || second === undefined) return null;
    return { type, iv: first, data: second, ...(third !== undefined ? { mac: third } : {}) };
  }
  if (first === undefined) return null;
  return { type, data: first, ...(second !== undefined ? { mac: second } : {}) };
}

export function isEncString(text: unknown): text is string {
  return typeof text === "string" && parseEncString(text) !== null;
}

async function aesCbc(key: Uint8Array, iv: Uint8Array, data: Uint8Array, decrypt: boolean): Promise<Uint8Array> {
  const cryptoKey = await subtle().importKey("raw", buf(key), { name: "AES-CBC" }, false, [
    decrypt ? "decrypt" : "encrypt",
  ]);
  const result = decrypt
    ? await subtle().decrypt({ name: "AES-CBC", iv: buf(iv) }, cryptoKey, buf(data))
    : await subtle().encrypt({ name: "AES-CBC", iv: buf(iv) }, cryptoKey, buf(data));
  return new Uint8Array(result);
}

/** Decrypts a symmetric EncString (type 0 or 2); the MAC is checked before decrypting. */
export async function decryptEncString(enc: EncString, key: SymmetricKey): Promise<Uint8Array> {
  if (enc.type !== 0 && enc.type !== 2) throw new Error(`EncString type ${enc.type} is not symmetric`);
  if (enc.iv === undefined) throw new Error("EncString without IV");
  if (enc.type === 2) {
    if (enc.mac === undefined) throw new Error("EncString type 2 without MAC");
    const expected = await hmacSha256(key.mac, concatBytes(enc.iv, enc.data));
    if (!bytesEqual(expected, enc.mac)) throw new Error("EncString MAC mismatch");
  }
  return aesCbc(key.enc, enc.iv, enc.data, true);
}

export async function decryptText(text: string, key: SymmetricKey): Promise<string> {
  const enc = parseEncString(text);
  if (enc === null) throw new Error("Malformed EncString");
  return new TextDecoder().decode(await decryptEncString(enc, key));
}

/** Encrypts as a type 2 EncString with a fresh IV. */
export async function encryptText(plaintext: string, key: SymmetricKey): Promise<string> {
  const iv = randomBytes(16);
  const data = await aesCbc(key.enc, iv, utf8(plaintext), false);
  const mac = await hmacSha256(key.mac, concatBytes(iv, data));
  return `2.${toBase64(iv)}|${toBase64(data)}|${toBase64(mac)}`;
}

export async function encryptBytes(plaintext: Uint8Array, key: SymmetricKey): Promise<string> {
  const iv = randomBytes(16);
  const data = await aesCbc(key.enc, iv, plaintext, false);
  const mac = await hmacSha256(key.mac, concatBytes(iv, data));
  return `2.${toBase64(iv)}|${toBase64(data)}|${toBase64(mac)}`;
}

/** Imports the account's RSA private key (PKCS#8 DER) for org-key unwrapping. */
export async function importRsaPrivateKey(pkcs8: Uint8Array, hash: "SHA-1" | "SHA-256"): Promise<CryptoKey> {
  return subtle().importKey("pkcs8", buf(pkcs8), { name: "RSA-OAEP", hash }, false, ["decrypt"]);
}

/** Decrypts an RSA EncString (type 3 = OAEP-SHA256, type 4 = OAEP-SHA1). */
export async function decryptRsaEncString(enc: EncString, privateKeyPkcs8: Uint8Array): Promise<Uint8Array> {
  if (enc.type !== 3 && enc.type !== 4) throw new Error(`EncString type ${enc.type} is not RSA`);
  const key = await importRsaPrivateKey(privateKeyPkcs8, enc.type === 3 ? "SHA-256" : "SHA-1");
  return new Uint8Array(await subtle().decrypt({ name: "RSA-OAEP" }, key, buf(enc.data)));
}

/** Base64url without padding, as WebAuthn JSON uses. */
export function toBase64Url(bytes: Uint8Array): string {
  return toBase64(bytes).replaceAll("+", "-").replaceAll("/", "_").replace(/=+$/, "");
}

export function fromBase64Url(text: string): Uint8Array | null {
  const normalized = text.replaceAll("-", "+").replaceAll("_", "/");
  const padded = normalized + "=".repeat((4 - (normalized.length % 4)) % 4);
  return fromBase64(padded);
}

/**
 * A TOTP code (RFC 6238) from a raw secret or an `otpauth://` URL, as stored
 * in a login's `totp` field. Steam codes (`steam://`) are not supported.
 */
export async function totpCode(secret: string, nowMs: number = Date.now()): Promise<string> {
  let key = secret.trim();
  let digits = 6;
  let period = 30;
  let algorithm = "SHA-1";
  if (/^otpauth:\/\//i.test(key)) {
    const url = new URL(key);
    key = url.searchParams.get("secret") ?? "";
    digits = Number(url.searchParams.get("digits") ?? digits) || digits;
    period = Number(url.searchParams.get("period") ?? period) || period;
    algorithm = (url.searchParams.get("algorithm") ?? "SHA1").replace(/^SHA(\d+)$/i, "SHA-$1").toUpperCase();
  }
  const keyBytes = base32Decode(key.replace(/[\s-]/g, "").toUpperCase());
  if (keyBytes === null || keyBytes.length === 0) throw new Error("Invalid TOTP secret");
  const counter = Math.floor(nowMs / 1000 / period);
  const message = new Uint8Array(8);
  new DataView(message.buffer).setBigUint64(0, BigInt(counter));
  const cryptoKey = await subtle().importKey("raw", buf(keyBytes), { name: "HMAC", hash: algorithm }, false, ["sign"]);
  const hash = new Uint8Array(await subtle().sign("HMAC", cryptoKey, buf(message)));
  const offset = hash[hash.length - 1]! & 0x0f;
  const binary =
    ((hash[offset]! & 0x7f) << 24) | (hash[offset + 1]! << 16) | (hash[offset + 2]! << 8) | hash[offset + 3]!;
  return String(binary % 10 ** digits).padStart(digits, "0");
}

const BASE32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567";

export function base32Decode(text: string): Uint8Array | null {
  const clean = text.replace(/=+$/, "");
  const out: number[] = [];
  let bits = 0;
  let value = 0;
  for (const char of clean) {
    const index = BASE32.indexOf(char);
    if (index < 0) return null;
    value = (value << 5) | index;
    bits += 5;
    if (bits >= 8) {
      out.push((value >>> (bits - 8)) & 0xff);
      bits -= 8;
    }
  }
  return new Uint8Array(out);
}

/** A generated password for the popup's generator: 20 chars, all classes. */
export function generatePassword(length = 20): string {
  const classes = ["abcdefghijkmnopqrstuvwxyz", "ABCDEFGHJKLMNPQRSTUVWXYZ", "23456789", "!@#$%^&*"];
  const all = classes.join("");
  const pick = (set: string) => set[crypto.getRandomValues(new Uint32Array(1))[0]! % set.length]!;
  const chars = classes.map(pick);
  while (chars.length < length) chars.push(pick(all));
  // Fisher-Yates with the CSPRNG.
  for (let i = chars.length - 1; i > 0; i--) {
    const j = crypto.getRandomValues(new Uint32Array(1))[0]! % (i + 1);
    [chars[i], chars[j]] = [chars[j]!, chars[i]!];
  }
  return chars.join("");
}
