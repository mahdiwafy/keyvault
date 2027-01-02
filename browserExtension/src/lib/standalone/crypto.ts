// Bitwarden-compatible cryptography for the standalone vault, built on
// WebCrypto and hash-wasm's Argon2id. AES-CBC, AES-GCM, HMAC, PBKDF2, HKDF,
// RSA-OAEP and ECDSA come from `crypto.subtle`; the COSE framing of account
// encryption v2 (type 7 EncStrings, sealed documents) is in ./cose.ts.
//
// A vault key in its encoded form tells its kind by its length, as in the
// Rust core: 64 bytes are a legacy AES-256-CBC-HMAC key (encryption key
// followed by MAC key); anything longer is a COSE_Key padded to at least 65
// bytes (the last n bytes each hold n).
import { argon2id } from "hash-wasm";
import { bytesEqual, concatBytes, fromBase64, randomBytes, toBase64, utf8 } from "@keyvault/browser-shared/bytes";
import { cborDecode, cborEncode, cborMap } from "./cbor";
import {
  algorithmOfCoseId,
  COSE_ALGORITHM,
  KEY_OP_DECRYPT,
  KEY_OP_ENCRYPT,
  openCoseEncrypt0,
  sealCoseEncrypt0,
  type ContentAlgorithm,
  type CoseKeyMaterial,
} from "./cose";

/** A legacy symmetric key pair: 32-byte encryption key and 32-byte MAC key. */
export interface SymmetricKey {
  enc: Uint8Array;
  mac: Uint8Array;
}

/** A legacy AES-256-CBC-HMAC vault key; it seals type 2 EncStrings. */
export interface LegacyKey extends SymmetricKey {
  kind: "legacy";
  encoded: Uint8Array;
}

/** A COSE vault key of account encryption v2; an XAES-256-GCM one seals type 7. */
export interface CoseVaultKey {
  kind: "cose";
  algorithm: ContentAlgorithm;
  keyId: Uint8Array;
  material: Uint8Array;
  operations: ReadonlySet<number>;
  encoded: Uint8Array;
}

export type VaultKey = LegacyKey | CoseVaultKey;

/** A vault key, or a bare legacy pair as older call sites build one. */
export type AnyKey = VaultKey | SymmetricKey;

export function symmetricKey(bytes: Uint8Array): LegacyKey {
  if (bytes.length !== 64) throw new Error(`A legacy Bitwarden symmetric key is 64 bytes, got ${bytes.length}`);
  return { kind: "legacy", enc: bytes.slice(0, 32), mac: bytes.slice(32, 64), encoded: bytes.slice() };
}

export function asVaultKey(key: AnyKey): VaultKey {
  if ("kind" in key) return key;
  return symmetricKey(concatBytes(key.enc, key.mac));
}

/** The encoded form of a key: what PIN/session storage wraps and restores. */
export function encodedKeyBytes(key: AnyKey): Uint8Array {
  return asVaultKey(key).encoded.slice();
}

export function keyBytes(key: AnyKey): Uint8Array {
  return encodedKeyBytes(key);
}

/** A secret-free description of a key, for error details: kind, algorithm, length. */
export function describeKey(key: AnyKey): string {
  const vaultKey = asVaultKey(key);
  return vaultKey.kind === "legacy"
    ? `legacy key, ${vaultKey.encoded.length} bytes`
    : `${vaultKey.algorithm} COSE key, ${vaultKey.encoded.length} bytes`;
}

/** Removes the padding: the last n bytes each hold n. Returns the unpadded length. */
export function unpaddedLength(padded: Uint8Array): number {
  const padding = padded[padded.length - 1];
  if (padding === undefined || padding === 0 || padding > padded.length) {
    throw new Error("Invalid padding");
  }
  const length = padded.length - padding;
  for (let i = length; i < padded.length; i++) {
    if (padded[i] !== padding) throw new Error("Invalid padding");
  }
  return length;
}

/** Pads to at least `minimum` bytes, always by at least one. */
export function paddedBytes(data: Uint8Array, minimum: number): Uint8Array {
  const padding = Math.max(minimum - data.length, 1);
  if (padding > 255) throw new Error("Padding too long");
  const out = new Uint8Array(data.length + padding);
  out.set(data);
  out.fill(padding, data.length);
  return out;
}

/**
 * Parses an encoded vault key: 64 bytes legacy, longer a padded COSE_Key in
 * the one shape the official clients write ({1: 4, 2: kid16, 3: alg,
 * 4: ops, -1: k32}), mirroring the Rust core's key parser.
 */
export function parseVaultKey(encoded: Uint8Array): VaultKey {
  if (encoded.length === 64) return symmetricKey(encoded);
  if (encoded.length < 65 || encoded.length > 1024) {
    throw new Error(`A Bitwarden key is 64 bytes or a padded COSE key, got ${encoded.length} bytes`);
  }
  const coseKey = encoded.slice(0, unpaddedLength(encoded));
  const decoded = cborDecode(coseKey);
  if (!(decoded instanceof Map) || decoded.size > 5) throw new Error("Malformed COSE key");
  const kty = decoded.get(1);
  const keyId = decoded.get(2);
  const algorithmId = decoded.get(3);
  const ops = decoded.get(4);
  const material = decoded.get(-1);
  for (const label of decoded.keys()) {
    if (![1, 2, 3, 4, -1].includes(label as number)) throw new Error(`Unexpected COSE key parameter ${String(label)}`);
  }
  if (kty !== 4) throw new Error("COSE key is not symmetric");
  if (!(keyId instanceof Uint8Array) || keyId.length !== 16) throw new Error("COSE key without a 16-byte key ID");
  const algorithm = typeof algorithmId === "number" ? algorithmOfCoseId(algorithmId) : null;
  if (algorithm === null || algorithm === "AES-256-CBC-HMAC-SHA256") {
    throw new Error(`Unsupported COSE key algorithm ${String(algorithmId)}`);
  }
  if (!(material instanceof Uint8Array) || material.length !== 32) throw new Error("COSE key without 32-byte material");
  const operations = new Set<number>();
  if (ops !== undefined) {
    if (!Array.isArray(ops) || ops.length > 4) throw new Error("Malformed COSE key operations");
    for (const op of ops) {
      if (typeof op !== "number" || ![3, 4, 5, 6].includes(op) || operations.has(op)) {
        throw new Error("Malformed COSE key operations");
      }
      operations.add(op);
    }
  }
  return { kind: "cose", algorithm, keyId, material, operations, encoded: encoded.slice() };
}

/** Builds the encoded form of a COSE key. */
export function buildCoseKey(
  algorithm: ContentAlgorithm,
  keyId: Uint8Array,
  material: Uint8Array,
  operations: number[],
): CoseVaultKey {
  const coseKey = cborEncode(
    cborMap([
      [1, 4],
      [2, keyId],
      [3, COSE_ALGORITHM[algorithm]],
      [4, operations],
      [-1, material],
    ]),
  );
  return parseVaultKey(paddedBytes(coseKey, 65)) as CoseVaultKey;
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
export async function stretchMasterKey(masterKey: Uint8Array): Promise<LegacyKey> {
  return symmetricKey(concatBytes(await hkdfExpand(masterKey, "enc"), await hkdfExpand(masterKey, "mac")));
}

/**
 * A Bitwarden EncString: `type.iv|ciphertext|mac` in Base64 for the legacy
 * types (0 = AES-256-CBC, 2 = AES-256-CBC + HMAC-SHA256, 3/5 = RSA-OAEP-SHA256,
 * 4/6 = RSA-OAEP-SHA1), and `7.<base64 COSE_Encrypt0>` for account
 * encryption v2.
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
  if (!Number.isInteger(type) || type < 0 || type > 7) return null;
  const parts = text
    .slice(dot + 1)
    .split("|")
    .map((part) => fromBase64(part));
  if (parts.some((part) => part === null)) return null;
  const [first, second, third] = parts as Uint8Array[];
  if (type === 7) {
    if (first === undefined || second !== undefined) return null;
    return { type, data: first };
  }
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

/** What a type 7 EncString says its plaintext is; `null` for legacy types. */
export type ContentFormat = "utf8" | "pkcs8" | "spki" | "symmetric-key" | "octet-stream" | "cbor";

const CONTENT_TYPE_UTF8 = "application/x.bitwarden.utf8-padded";
const CONTENT_TYPE_LEGACY_KEY = "application/x.bitwarden.legacy-key";
const CONTENT_TYPE_SPKI = "application/x.bitwarden.spki-public-key";
// CoAP content formats (label 3 as an integer).
const COAP_OCTET_STREAM = 42;
const COAP_CBOR = 60;
const COAP_COSE_KEY = 101;
const COAP_PKCS8 = 284;

/** The COSE view of a vault key; a legacy key's ID is its RFC 9679 thumbprint. */
async function coseMaterial(key: VaultKey): Promise<CoseKeyMaterial> {
  if (key.kind === "cose") {
    return { algorithm: key.algorithm, keyId: key.keyId, material: key.material, operations: key.operations };
  }
  const thumbprint = await sha256(concatBytes(new Uint8Array([0xa2, 0x01, 0x04, 0x20, 0x58, 0x40]), key.encoded));
  return {
    algorithm: "AES-256-CBC-HMAC-SHA256",
    keyId: thumbprint.slice(0, 16),
    material: key.encoded,
    operations: new Set([KEY_OP_ENCRYPT, KEY_OP_DECRYPT, 5, 6]),
  };
}

export interface OpenedEncString {
  data: Uint8Array;
  contentFormat: ContentFormat | null;
}

/**
 * Opens an EncString with a symmetric vault key. Type 7 plaintext comes back
 * in the form its content type promises: text unpadded, a symmetric key in
 * its encoded form (64 raw bytes or a padded COSE key).
 */
export async function openEncString(text: string, key: AnyKey): Promise<OpenedEncString> {
  const enc = parseEncString(text);
  if (enc === null) throw new Error("Malformed EncString");
  return openParsedEncString(enc, key);
}

export async function openParsedEncString(enc: EncString, key: AnyKey): Promise<OpenedEncString> {
  const vaultKey = asVaultKey(key);
  if (enc.type === 7) return openType7(enc.data, vaultKey);
  if (enc.type !== 0 && enc.type !== 2) throw new Error(`EncString type ${enc.type} is not symmetric`);
  if (vaultKey.kind !== "legacy") {
    throw new Error(`EncString type ${enc.type} needs a legacy key, not a ${describeKey(vaultKey)}`);
  }
  if (enc.iv === undefined) throw new Error("EncString without IV");
  if (enc.type === 2) {
    if (enc.mac === undefined) throw new Error("EncString type 2 without MAC");
    const expected = await hmacSha256(vaultKey.mac, concatBytes(enc.iv, enc.data));
    if (!bytesEqual(expected, enc.mac)) throw new Error("EncString MAC mismatch");
  }
  return { data: await aesCbc(vaultKey.enc, enc.iv, enc.data, true), contentFormat: null };
}

async function openType7(message: Uint8Array, key: VaultKey): Promise<OpenedEncString> {
  if (key.kind === "cose" && key.algorithm === "A256GCM") {
    throw new Error("An A256GCM key does not open EncStrings");
  }
  const { header, plaintext } = await openCoseEncrypt0(await coseMaterial(key), message);
  // The sealed-object namespaces mark a DataEnvelope, not an EncString.
  if (header.has(-80001) || header.has(-80002)) throw new Error("COSE message is a sealed document, not an EncString");
  const contentType = header.get(3);
  switch (contentType) {
    case CONTENT_TYPE_UTF8: {
      const data = plaintext.slice(0, unpaddedLength(plaintext));
      new TextDecoder("utf-8", { fatal: true }).decode(data);
      return { data, contentFormat: "utf8" };
    }
    case CONTENT_TYPE_LEGACY_KEY:
      if (plaintext.length !== 64) throw new Error(`Legacy key content is ${plaintext.length} bytes, expected 64`);
      return { data: plaintext, contentFormat: "symmetric-key" };
    case CONTENT_TYPE_SPKI:
      return { data: plaintext, contentFormat: "spki" };
    case COAP_PKCS8:
      return { data: plaintext, contentFormat: "pkcs8" };
    case COAP_COSE_KEY: {
      const encoded = paddedBytes(plaintext, 65);
      parseVaultKey(encoded); // a signing key travels the same way; it must not pass as symmetric
      return { data: encoded, contentFormat: "symmetric-key" };
    }
    case COAP_OCTET_STREAM:
      return { data: plaintext, contentFormat: "octet-stream" };
    case COAP_CBOR:
      return { data: plaintext, contentFormat: "cbor" };
    default:
      throw new Error(`Unsupported EncString content type ${String(contentType)}`);
  }
}

/** Decrypts a symmetric EncString (type 0, 2 or 7); the MAC/tag is checked first. */
export async function decryptEncString(enc: EncString, key: AnyKey): Promise<Uint8Array> {
  return (await openParsedEncString(enc, key)).data;
}

export async function decryptText(text: string, key: AnyKey): Promise<string> {
  return new TextDecoder().decode((await openEncString(text, key)).data);
}

/**
 * Seals bytes as an EncString of [contentFormat]: type 2 under a legacy key,
 * type 7 under an XAES-256-GCM key. Other COSE keys only open, as in the
 * Rust core — sealing under them fails explicitly instead of downgrading.
 */
export async function encryptBytes(
  plaintext: Uint8Array,
  key: AnyKey,
  contentFormat: ContentFormat = "octet-stream",
): Promise<string> {
  const vaultKey = asVaultKey(key);
  if (vaultKey.kind === "legacy") {
    const iv = randomBytes(16);
    const data = await aesCbc(vaultKey.enc, iv, plaintext, false);
    const mac = await hmacSha256(vaultKey.mac, concatBytes(iv, data));
    return `2.${toBase64(iv)}|${toBase64(data)}|${toBase64(mac)}`;
  }
  if (vaultKey.algorithm !== "XAES-256-GCM" || !vaultKey.operations.has(KEY_OP_ENCRYPT)) {
    throw new Error(`A ${describeKey(vaultKey)} cannot seal EncStrings`);
  }
  let contentType: string | number;
  let payload = plaintext;
  switch (contentFormat) {
    case "utf8":
      contentType = CONTENT_TYPE_UTF8;
      payload = paddedBytes(plaintext, 32 * (1 + Math.floor(plaintext.length / 32)));
      break;
    case "symmetric-key": {
      parseVaultKey(plaintext);
      if (plaintext.length === 64) {
        contentType = CONTENT_TYPE_LEGACY_KEY;
      } else {
        contentType = COAP_COSE_KEY;
        payload = plaintext.slice(0, unpaddedLength(plaintext));
      }
      break;
    }
    case "pkcs8":
      contentType = COAP_PKCS8;
      break;
    case "spki":
      contentType = CONTENT_TYPE_SPKI;
      break;
    case "octet-stream":
      contentType = COAP_OCTET_STREAM;
      break;
    case "cbor":
      contentType = COAP_CBOR;
      break;
  }
  const message = await sealCoseEncrypt0(await coseMaterial(vaultKey), [[3, contentType]], payload);
  return `7.${toBase64(message)}`;
}

/** Encrypts text: type 2 under a legacy key, type 7 under an XAES-256-GCM key. */
export async function encryptText(plaintext: string, key: AnyKey): Promise<string> {
  return encryptBytes(utf8(plaintext), key, "utf8");
}

/**
 * Opens a sealed-document envelope (DataEnvelope) with its content-encryption
 * key and returns the CBOR document, unpadded.
 */
export async function openDataEnvelope(cekEncoded: Uint8Array, envelope: Uint8Array): Promise<Uint8Array> {
  const cek = parseVaultKey(cekEncoded);
  if (cek.kind === "legacy") throw new Error("A legacy key does not open a sealed document");
  const { header, plaintext } = await openCoseEncrypt0(await coseMaterial(cek), envelope);
  if (header.get(3) !== "application/x.bitwarden.cbor-padded") {
    throw new Error("Sealed document has an unexpected content type");
  }
  const objectKind = header.get(-80002);
  const contentKind = header.get(-80001);
  if (objectKind !== undefined && objectKind !== 2) throw new Error("Sealed document is of another object kind");
  if (contentKind !== undefined && contentKind !== 1) throw new Error("Sealed document is of another content kind");
  const document = plaintext.slice(0, unpaddedLength(plaintext));
  if (document.length === 0) throw new Error("Sealed document is empty");
  return document;
}

/**
 * Seals a CBOR document under a fresh decrypt-only A256GCM content-encryption
 * key, as the official clients and the Rust core write it.
 */
export async function sealDataEnvelope(
  document: Uint8Array,
): Promise<{ envelope: Uint8Array; cekEncoded: Uint8Array }> {
  if (document.length === 0) throw new Error("Sealed document is empty");
  const cek = buildCoseKey("A256GCM", randomBytes(16), randomBytes(32), [KEY_OP_DECRYPT]);
  // The envelope is sealed with the encrypt operation the stored key then lacks.
  const sealing: CoseVaultKey = { ...cek, operations: new Set([KEY_OP_ENCRYPT, KEY_OP_DECRYPT]) };
  const envelope = await sealCoseEncrypt0(
    await coseMaterial(sealing),
    [
      [3, "application/x.bitwarden.cbor-padded"],
      [-80002, 2],
      [-80001, 1],
    ],
    paddedBytes(document, 64),
  );
  return { envelope, cekEncoded: cek.encoded };
}

/** Imports the account's RSA private key (PKCS#8 DER) for org-key unwrapping. */
export async function importRsaPrivateKey(pkcs8: Uint8Array, hash: "SHA-1" | "SHA-256"): Promise<CryptoKey> {
  return subtle().importKey("pkcs8", buf(pkcs8), { name: "RSA-OAEP", hash }, false, ["decrypt"]);
}

/** Decrypts an RSA EncString (types 3/5 = OAEP-SHA256, 4/6 = OAEP-SHA1). */
export async function decryptRsaEncString(enc: EncString, privateKeyPkcs8: Uint8Array): Promise<Uint8Array> {
  if (enc.type < 3 || enc.type > 6) throw new Error(`EncString type ${enc.type} is not RSA`);
  const key = await importRsaPrivateKey(privateKeyPkcs8, enc.type === 3 || enc.type === 5 ? "SHA-256" : "SHA-1");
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
