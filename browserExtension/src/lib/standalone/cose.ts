// COSE_Encrypt0 (RFC 9052) for Bitwarden account encryption v2, mirroring
// util/crypto's bitwarden/{cose,aead,xaes256gcm}.rs: the protected header
// names the algorithm, the content type and the key ID; the unprotected
// header carries only the nonce; the AEAD associated data is the
// Enc_structure over the protected header exactly as received.
//
// Content ciphers: XAES-256-GCM and AES-256-GCM on WebCrypto (the XAES key
// derivation needs single AES blocks, taken from AES-CBC with a zero IV),
// XChaCha20-Poly1305 in plain code (WebCrypto has no ChaCha), and
// Bitwarden's AES-256-CBC-HMAC-SHA256 AEAD profile for 64-byte keys
// (open only, as in the Rust core).
import { bytesEqual, concatBytes, randomBytes, utf8 } from "@keyvault/browser-shared/bytes";
import { cborDecode, cborEncode, cborMap, type CborValue } from "./cbor";

export type ContentAlgorithm = "A256GCM" | "XAES-256-GCM" | "XChaCha20-Poly1305" | "AES-256-CBC-HMAC-SHA256";

export const COSE_ALGORITHM: Record<ContentAlgorithm, number> = {
  A256GCM: 3,
  "XChaCha20-Poly1305": -70000,
  "XAES-256-GCM": -70010,
  "AES-256-CBC-HMAC-SHA256": -70011,
};

export function algorithmOfCoseId(id: number): ContentAlgorithm | null {
  for (const [name, value] of Object.entries(COSE_ALGORITHM)) {
    if (value === id) return name as ContentAlgorithm;
  }
  return null;
}

export function nonceBytes(algorithm: ContentAlgorithm): number {
  switch (algorithm) {
    case "A256GCM":
      return 12;
    case "XAES-256-GCM":
    case "XChaCha20-Poly1305":
      return 24;
    case "AES-256-CBC-HMAC-SHA256":
      return 16;
  }
}

/** The key a COSE message is opened or sealed with. */
export interface CoseKeyMaterial {
  algorithm: ContentAlgorithm;
  keyId: Uint8Array;
  /** 32 bytes, or 64 (encryption‖MAC) for the CBC-HMAC profile. */
  material: Uint8Array;
  operations: ReadonlySet<number>;
}

export const KEY_OP_ENCRYPT = 3;
export const KEY_OP_DECRYPT = 4;

const subtle = () => globalThis.crypto.subtle;

function buf(bytes: Uint8Array): ArrayBuffer {
  return bytes.slice().buffer as ArrayBuffer;
}

async function aesGcm(
  key: Uint8Array,
  nonce: Uint8Array,
  aad: Uint8Array,
  payload: Uint8Array,
  decrypt: boolean,
): Promise<Uint8Array> {
  const cryptoKey = await subtle().importKey("raw", buf(key), { name: "AES-GCM" }, false, [
    decrypt ? "decrypt" : "encrypt",
  ]);
  const params = { name: "AES-GCM", iv: buf(nonce), additionalData: buf(aad), tagLength: 128 };
  const result = decrypt
    ? await subtle().decrypt(params, cryptoKey, buf(payload))
    : await subtle().encrypt(params, cryptoKey, buf(payload));
  return new Uint8Array(result);
}

/** One AES-256 block encryption, via AES-CBC with a zero IV (first block). */
async function aesBlock(key: Uint8Array, block: Uint8Array): Promise<Uint8Array> {
  const cryptoKey = await subtle().importKey("raw", buf(key), { name: "AES-CBC" }, false, ["encrypt"]);
  const out = new Uint8Array(
    await subtle().encrypt({ name: "AES-CBC", iv: buf(new Uint8Array(16)) }, cryptoKey, buf(block)),
  );
  return out.slice(0, 16);
}

/** Doubles a block in GF(2^128), as CMAC derives its first subkey. */
function doubleCmacSubkey(input: Uint8Array): Uint8Array {
  const output = new Uint8Array(16);
  let carry = 0;
  for (let i = 15; i >= 0; i--) {
    const nextCarry = input[i]! >> 7;
    output[i] = ((input[i]! << 1) | carry) & 0xff;
    carry = nextCarry;
  }
  if (carry !== 0) output[15]! ^= 0x87;
  return output;
}

/** XAES-256-GCM (c2sp.org/XAES-256-GCM): CMAC-counter key derivation, then AES-256-GCM. */
export async function xaes256Gcm(
  key: Uint8Array,
  nonce: Uint8Array,
  aad: Uint8Array,
  payload: Uint8Array,
  decrypt: boolean,
): Promise<Uint8Array> {
  const l = await aesBlock(key, new Uint8Array(16));
  const subkey = doubleCmacSubkey(l);
  const derived = new Uint8Array(32);
  for (const counter of [1, 2]) {
    const message = new Uint8Array(16);
    message.set([0, counter, 0x58 /* 'X' */, 0], 0);
    message.set(nonce.slice(0, 12), 4);
    for (let i = 0; i < 16; i++) message[i]! ^= subkey[i]!;
    derived.set(await aesBlock(key, message), (counter - 1) * 16);
  }
  return aesGcm(derived, nonce.slice(12, 24), aad, payload, decrypt);
}

// region XChaCha20-Poly1305 (draft-irtf-cfrg-xchacha-03)

function rotl(value: number, bits: number): number {
  return ((value << bits) | (value >>> (32 - bits))) >>> 0;
}

function quarterRound(state: Uint32Array, a: number, b: number, c: number, d: number): void {
  state[a] = (state[a]! + state[b]!) >>> 0;
  state[d] = rotl(state[d]! ^ state[a]!, 16);
  state[c] = (state[c]! + state[d]!) >>> 0;
  state[b] = rotl(state[b]! ^ state[c]!, 12);
  state[a] = (state[a]! + state[b]!) >>> 0;
  state[d] = rotl(state[d]! ^ state[a]!, 8);
  state[c] = (state[c]! + state[d]!) >>> 0;
  state[b] = rotl(state[b]! ^ state[c]!, 7);
}

function chachaBlock(
  key: Uint8Array,
  nonce: Uint8Array,
  counter: number,
  rounds: number,
  feedForward: boolean,
): Uint8Array {
  const constants = utf8("expand 32-byte k");
  const state = new Uint32Array(16);
  const view = (bytes: Uint8Array, offset: number) =>
    new DataView(bytes.buffer, bytes.byteOffset + offset, 4).getUint32(0, true);
  for (let i = 0; i < 4; i++) state[i] = view(constants, i * 4);
  for (let i = 0; i < 8; i++) state[4 + i] = view(key, i * 4);
  if (feedForward) {
    state[12] = counter >>> 0;
    for (let i = 0; i < 3; i++) state[13 + i] = view(nonce, i * 4);
  } else {
    // HChaCha20: the 16-byte input fills the counter and nonce words.
    for (let i = 0; i < 4; i++) state[12 + i] = view(nonce, i * 4);
  }
  const initial = new Uint32Array(state);
  for (let round = 0; round < rounds; round += 2) {
    quarterRound(state, 0, 4, 8, 12);
    quarterRound(state, 1, 5, 9, 13);
    quarterRound(state, 2, 6, 10, 14);
    quarterRound(state, 3, 7, 11, 15);
    quarterRound(state, 0, 5, 10, 15);
    quarterRound(state, 1, 6, 11, 12);
    quarterRound(state, 2, 7, 8, 13);
    quarterRound(state, 3, 4, 9, 14);
  }
  const out = new Uint8Array(64);
  const outView = new DataView(out.buffer);
  if (feedForward) {
    for (let i = 0; i < 16; i++) outView.setUint32(i * 4, (state[i]! + initial[i]!) >>> 0, true);
  } else {
    // HChaCha20 outputs words 0-3 and 12-15, no feed-forward.
    [0, 1, 2, 3, 12, 13, 14, 15].forEach((word, i) => outView.setUint32(i * 4, state[word]!, true));
    return out.slice(0, 32);
  }
  return out;
}

function chacha20Xor(key: Uint8Array, nonce: Uint8Array, counter: number, data: Uint8Array): Uint8Array {
  const out = new Uint8Array(data.length);
  for (let offset = 0, block = counter; offset < data.length; offset += 64, block++) {
    const keystream = chachaBlock(key, nonce, block, 20, true);
    for (let i = 0; i < Math.min(64, data.length - offset); i++) out[offset + i] = data[offset + i]! ^ keystream[i]!;
  }
  return out;
}

/** Poly1305 one-time authenticator (RFC 8439 §2.5), with BigInt arithmetic. */
function poly1305Mac(message: Uint8Array, key: Uint8Array): Uint8Array {
  const le = (bytes: Uint8Array) => {
    let value = 0n;
    for (let i = bytes.length - 1; i >= 0; i--) value = (value << 8n) | BigInt(bytes[i]!);
    return value;
  };
  const r = le(key.slice(0, 16)) & 0x0ffffffc0ffffffc0ffffffc0fffffffn;
  const s = le(key.slice(16, 32));
  const p = (1n << 130n) - 5n;
  let accumulator = 0n;
  for (let offset = 0; offset < message.length; offset += 16) {
    const block = message.slice(offset, offset + 16);
    accumulator = ((accumulator + le(block) + (1n << BigInt(block.length * 8))) * r) % p;
  }
  const tag = (accumulator + s) % (1n << 128n);
  const out = new Uint8Array(16);
  let rest = tag;
  for (let i = 0; i < 16; i++) {
    out[i] = Number(rest & 0xffn);
    rest >>= 8n;
  }
  return out;
}

function poly1305Pad16(length: number): Uint8Array {
  return new Uint8Array((16 - (length % 16)) % 16);
}

export function xchacha20Poly1305(
  key: Uint8Array,
  nonce: Uint8Array,
  aad: Uint8Array,
  payload: Uint8Array,
  decrypt: boolean,
): Uint8Array {
  const subkey = chachaBlock(key, nonce.slice(0, 16), 0, 20, false);
  const chachaNonce = concatBytes(new Uint8Array(4), nonce.slice(16, 24));
  const polyKey = chachaBlock(subkey, chachaNonce, 0, 20, true).slice(0, 32);
  const macData = (ciphertext: Uint8Array) => {
    const lengths = new Uint8Array(16);
    const view = new DataView(lengths.buffer);
    view.setBigUint64(0, BigInt(aad.length), true);
    view.setBigUint64(8, BigInt(ciphertext.length), true);
    return concatBytes(aad, poly1305Pad16(aad.length), ciphertext, poly1305Pad16(ciphertext.length), lengths);
  };
  if (decrypt) {
    if (payload.length < 16) throw new Error("XChaCha20-Poly1305 payload too short");
    const ciphertext = payload.slice(0, payload.length - 16);
    const tag = payload.slice(payload.length - 16);
    if (!bytesEqual(poly1305Mac(macData(ciphertext), polyKey), tag)) {
      throw new Error("XChaCha20-Poly1305 authentication failed");
    }
    return chacha20Xor(subkey, chachaNonce, 1, ciphertext);
  }
  const ciphertext = chacha20Xor(subkey, chachaNonce, 1, payload);
  return concatBytes(ciphertext, poly1305Mac(macData(ciphertext), polyKey));
}

// endregion

const CBC_HMAC_DOMAIN = utf8("bitwarden.aes256-cbc-hmac-sha256-aead.v1");

async function hmacSha256(key: Uint8Array, data: Uint8Array): Promise<Uint8Array> {
  const cryptoKey = await subtle().importKey("raw", buf(key), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  return new Uint8Array(await subtle().sign("HMAC", cryptoKey, buf(data)));
}

/** Opens Bitwarden's AES-256-CBC-HMAC-SHA256 AEAD: CBC ciphertext ‖ 32-byte tag. */
async function cbcHmacOpen(key: Uint8Array, iv: Uint8Array, aad: Uint8Array, payload: Uint8Array): Promise<Uint8Array> {
  if (key.length !== 64 || payload.length < 48 || (payload.length - 32) % 16 !== 0) {
    throw new Error("Malformed AES-256-CBC-HMAC-SHA256 payload");
  }
  const ciphertext = payload.slice(0, payload.length - 32);
  const tag = payload.slice(payload.length - 32);
  const u64be = (n: number) => {
    const bytes = new Uint8Array(8);
    new DataView(bytes.buffer).setBigUint64(0, BigInt(n));
    return bytes;
  };
  const expected = await hmacSha256(
    key.slice(32, 64),
    concatBytes(CBC_HMAC_DOMAIN, iv, u64be(ciphertext.length), ciphertext, u64be(aad.length), aad),
  );
  if (!bytesEqual(expected, tag)) throw new Error("AES-256-CBC-HMAC-SHA256 authentication failed");
  const cryptoKey = await subtle().importKey("raw", buf(key.slice(0, 32)), { name: "AES-CBC" }, false, ["decrypt"]);
  return new Uint8Array(await subtle().decrypt({ name: "AES-CBC", iv: buf(iv) }, cryptoKey, buf(ciphertext)));
}

async function aead(
  algorithm: ContentAlgorithm,
  key: Uint8Array,
  nonce: Uint8Array,
  aad: Uint8Array,
  payload: Uint8Array,
  decrypt: boolean,
): Promise<Uint8Array> {
  if (nonce.length !== nonceBytes(algorithm)) {
    throw new Error(`${algorithm} nonce is ${nonce.length} bytes, expected ${nonceBytes(algorithm)}`);
  }
  switch (algorithm) {
    case "A256GCM":
      return aesGcm(key, nonce, aad, payload, decrypt);
    case "XAES-256-GCM":
      return xaes256Gcm(key, nonce, aad, payload, decrypt);
    case "XChaCha20-Poly1305":
      return xchacha20Poly1305(key, nonce, aad, payload, decrypt);
    case "AES-256-CBC-HMAC-SHA256":
      if (!decrypt) throw new Error("The AES-256-CBC-HMAC-SHA256 profile is never sealed");
      return cbcHmacOpen(key, nonce, aad, payload);
  }
}

// region COSE_Encrypt0 framing

export interface OpenedCose {
  /** The authenticated protected header. */
  header: Map<number | string, CborValue>;
  plaintext: Uint8Array;
}

function encStructure(protectedBytes: Uint8Array): Uint8Array {
  return cborEncode(["Encrypt0", protectedBytes, new Uint8Array(0)]);
}

/**
 * Parses and opens a COSE_Encrypt0 with [key], with the header checks of the
 * Rust core: the message must name this key and its algorithm, carry nothing
 * but the nonce unprotected, and no critical headers.
 */
export async function openCoseEncrypt0(key: CoseKeyMaterial, message: Uint8Array): Promise<OpenedCose> {
  if (!key.operations.has(KEY_OP_DECRYPT)) throw new Error("The key may not decrypt");
  const decoded = cborDecode(message);
  if (!Array.isArray(decoded) || decoded.length !== 3) throw new Error("Not a COSE_Encrypt0 message");
  const [protectedBytes, unprotected, ciphertext] = decoded as [CborValue, CborValue, CborValue];
  if (!(protectedBytes instanceof Uint8Array) || protectedBytes.length === 0) {
    throw new Error("COSE_Encrypt0 without a protected header");
  }
  if (!(unprotected instanceof Map) || !(ciphertext instanceof Uint8Array)) {
    throw new Error("Malformed COSE_Encrypt0 message");
  }
  const header = cborDecode(protectedBytes);
  if (!(header instanceof Map)) throw new Error("COSE protected header is not a map");
  if (header.has(2)) throw new Error("COSE critical headers are not supported");
  if (header.has(5) || header.has(6)) throw new Error("COSE nonce belongs in the unprotected header");
  const algorithmId = header.get(1);
  const algorithm = typeof algorithmId === "number" ? algorithmOfCoseId(algorithmId) : null;
  if (algorithm === null) throw new Error(`Unsupported COSE algorithm ${String(algorithmId)}`);
  if (algorithm !== key.algorithm) {
    throw new Error(`COSE message is ${algorithm}, the key is ${key.algorithm}`);
  }
  const keyId = header.get(4);
  if (!(keyId instanceof Uint8Array) || keyId.length !== 16) throw new Error("COSE message without a key ID");
  if (!bytesEqual(keyId, key.keyId)) throw new Error("COSE message names another key");
  for (const label of unprotected.keys()) {
    if (label !== 5) throw new Error(`Unexpected unprotected COSE header ${String(label)}`);
  }
  const nonce = unprotected.get(5);
  if (!(nonce instanceof Uint8Array)) throw new Error("COSE message without a nonce");
  const plaintext = await aead(algorithm, key.material, nonce, encStructure(protectedBytes), ciphertext, true);
  return { header, plaintext };
}

/** Seals [plaintext] as a COSE_Encrypt0 under a fresh nonce. */
export async function sealCoseEncrypt0(
  key: CoseKeyMaterial,
  protectedEntries: [number | string, CborValue][],
  plaintext: Uint8Array,
): Promise<Uint8Array> {
  if (!key.operations.has(KEY_OP_ENCRYPT)) throw new Error("The key may not encrypt");
  const header = cborMap([[1, COSE_ALGORITHM[key.algorithm]], ...protectedEntries, [4, key.keyId]]);
  const protectedBytes = cborEncode(header);
  const nonce = randomBytes(nonceBytes(key.algorithm));
  const ciphertext = await aead(key.algorithm, key.material, nonce, encStructure(protectedBytes), plaintext, false);
  return cborEncode([protectedBytes, cborMap([[5, nonce]]), ciphertext]);
}

// endregion
