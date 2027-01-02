// Minimal CBOR (RFC 8949) codec for the standalone vault: COSE_Encrypt0
// messages, COSE_Keys and the sealed cipher document. Maps keep their
// entries in wire order; integer keys stay numbers, text keys strings.

export type CborValue = null | boolean | number | string | Uint8Array | CborValue[] | Map<number | string, CborValue>;

const MAX_DEPTH = 64;

class Reader {
  offset = 0;
  constructor(private readonly bytes: Uint8Array) {}

  get done(): boolean {
    return this.offset >= this.bytes.length;
  }

  byte(): number {
    if (this.offset >= this.bytes.length) throw new Error("Truncated CBOR");
    return this.bytes[this.offset++]!;
  }

  take(length: number): Uint8Array {
    if (length < 0 || this.offset + length > this.bytes.length) throw new Error("Truncated CBOR");
    const out = this.bytes.slice(this.offset, this.offset + length);
    this.offset += length;
    return out;
  }

  /** The argument of a head; `null` for the indefinite-length marker. */
  argument(info: number): number | null {
    if (info < 24) return info;
    if (info === 24) return this.byte();
    if (info === 25) return (this.byte() << 8) | this.byte();
    if (info === 26) {
      const view = new DataView(this.take(4).buffer);
      return view.getUint32(0);
    }
    if (info === 27) {
      const view = new DataView(this.take(8).buffer);
      const value = view.getBigUint64(0);
      if (value > BigInt(Number.MAX_SAFE_INTEGER)) throw new Error("CBOR integer too large");
      return Number(value);
    }
    if (info === 31) return null;
    throw new Error(`Reserved CBOR additional information ${info}`);
  }

  value(depth: number): CborValue {
    if (depth > MAX_DEPTH) throw new Error("CBOR nested too deeply");
    const head = this.byte();
    const major = head >> 5;
    const info = head & 0x1f;
    switch (major) {
      case 0: {
        const arg = this.argument(info);
        if (arg === null) throw new Error("Indefinite CBOR integer");
        return arg;
      }
      case 1: {
        const arg = this.argument(info);
        if (arg === null) throw new Error("Indefinite CBOR integer");
        return -1 - arg;
      }
      case 2:
      case 3: {
        const arg = this.argument(info);
        if (arg === null) {
          // Indefinite-length string: definite chunks of the same major type.
          const chunks: Uint8Array[] = [];
          while (true) {
            if (this.done) throw new Error("Truncated CBOR");
            if (this.bytes[this.offset] === 0xff) {
              this.offset++;
              break;
            }
            const chunk = this.value(depth + 1);
            if (major === 2 && chunk instanceof Uint8Array) chunks.push(chunk);
            else if (major === 3 && typeof chunk === "string") chunks.push(new TextEncoder().encode(chunk));
            else throw new Error("Malformed indefinite CBOR string");
          }
          const joined = concat(chunks);
          return major === 2 ? joined : new TextDecoder("utf-8", { fatal: true }).decode(joined);
        }
        const raw = this.take(arg);
        return major === 2 ? raw : new TextDecoder("utf-8", { fatal: true }).decode(raw);
      }
      case 4: {
        const arg = this.argument(info);
        const items: CborValue[] = [];
        if (arg === null) {
          while (!this.done && this.bytes[this.offset] !== 0xff) items.push(this.value(depth + 1));
          this.byte(); // break
        } else {
          for (let i = 0; i < arg; i++) items.push(this.value(depth + 1));
        }
        return items;
      }
      case 5: {
        const arg = this.argument(info);
        const map = new Map<number | string, CborValue>();
        const entry = () => {
          const key = this.value(depth + 1);
          if (typeof key !== "number" && typeof key !== "string") throw new Error("Unsupported CBOR map key");
          if (map.has(key)) throw new Error("Duplicate CBOR map key");
          map.set(key, this.value(depth + 1));
        };
        if (arg === null) {
          while (!this.done && this.bytes[this.offset] !== 0xff) entry();
          this.byte(); // break
        } else {
          for (let i = 0; i < arg; i++) entry();
        }
        return map;
      }
      case 6: {
        // A tag: the tagged value is what matters here (COSE may be tagged).
        if (this.argument(info) === null) throw new Error("Indefinite CBOR tag");
        return this.value(depth + 1);
      }
      default: {
        if (info < 20) throw new Error(`Unsupported CBOR simple value ${info}`);
        if (info === 20) return false;
        if (info === 21) return true;
        if (info === 22) return null;
        if (info === 23) return null; // undefined reads as null
        if (info === 25) {
          const bits = (this.byte() << 8) | this.byte();
          return halfToFloat(bits);
        }
        if (info === 26) return new DataView(this.take(4).buffer).getFloat32(0);
        if (info === 27) return new DataView(this.take(8).buffer).getFloat64(0);
        throw new Error(`Unsupported CBOR simple value ${info}`);
      }
    }
  }
}

function halfToFloat(bits: number): number {
  const sign = bits & 0x8000 ? -1 : 1;
  const exponent = (bits >> 10) & 0x1f;
  const fraction = bits & 0x3ff;
  if (exponent === 0) return sign * (fraction / 1024) * 2 ** -14;
  if (exponent === 31) return fraction === 0 ? sign * Infinity : NaN;
  return sign * (1 + fraction / 1024) * 2 ** (exponent - 15);
}

function concat(chunks: Uint8Array[]): Uint8Array {
  const out = new Uint8Array(chunks.reduce((n, chunk) => n + chunk.length, 0));
  let offset = 0;
  for (const chunk of chunks) {
    out.set(chunk, offset);
    offset += chunk.length;
  }
  return out;
}

/** Decodes exactly one CBOR item; trailing bytes are an error. */
export function cborDecode(bytes: Uint8Array): CborValue {
  const reader = new Reader(bytes);
  const value = reader.value(0);
  if (!reader.done) throw new Error("Trailing bytes after CBOR value");
  return value;
}

export function cborEncode(value: CborValue): Uint8Array {
  const chunks: Uint8Array[] = [];
  const head = (major: number, argument: number) => {
    if (!Number.isSafeInteger(argument) || argument < 0) throw new Error("CBOR argument out of range");
    if (argument < 24) chunks.push(new Uint8Array([(major << 5) | argument]));
    else if (argument < 256) chunks.push(new Uint8Array([(major << 5) | 24, argument]));
    else if (argument < 65536) chunks.push(new Uint8Array([(major << 5) | 25, argument >> 8, argument & 0xff]));
    else if (argument <= 0xffffffff) {
      const bytes = new Uint8Array(5);
      bytes[0] = (major << 5) | 26;
      new DataView(bytes.buffer).setUint32(1, argument);
      chunks.push(bytes);
    } else {
      const bytes = new Uint8Array(9);
      bytes[0] = (major << 5) | 27;
      new DataView(bytes.buffer).setBigUint64(1, BigInt(argument));
      chunks.push(bytes);
    }
  };
  const encode = (v: CborValue): void => {
    if (v === null) chunks.push(new Uint8Array([0xf6]));
    else if (typeof v === "boolean") chunks.push(new Uint8Array([v ? 0xf5 : 0xf4]));
    else if (typeof v === "number") {
      if (!Number.isInteger(v)) throw new Error("Only integer CBOR numbers are written");
      if (v >= 0) head(0, v);
      else head(1, -1 - v);
    } else if (typeof v === "string") {
      const bytes = new TextEncoder().encode(v);
      head(3, bytes.length);
      chunks.push(bytes);
    } else if (v instanceof Uint8Array) {
      head(2, v.length);
      chunks.push(v);
    } else if (Array.isArray(v)) {
      head(4, v.length);
      v.forEach(encode);
    } else {
      head(5, v.size);
      for (const [k, val] of v) {
        encode(k);
        encode(val);
      }
    }
  };
  encode(value);
  return concat(chunks);
}

/** A CBOR map from ordered entries. */
export function cborMap(entries: [number | string, CborValue][]): Map<number | string, CborValue> {
  return new Map(entries);
}
