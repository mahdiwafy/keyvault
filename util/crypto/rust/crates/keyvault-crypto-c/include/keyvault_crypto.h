#ifndef KEYVAULT_CRYPTO_H
#define KEYVAULT_CRYPTO_H

#include <stddef.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

typedef struct KeyVaultCryptoBuffer {
    uint8_t *ptr;
    size_t len;
    size_t capacity;
} KeyVaultCryptoBuffer;

enum KeyVaultCryptoTransportStatus {
    KEYVAULT_CRYPTO_TRANSPORT_OK = 0,
    KEYVAULT_CRYPTO_TRANSPORT_INVALID_POINTER = -1,
    KEYVAULT_CRYPTO_TRANSPORT_PANIC = -2,
    KEYVAULT_CRYPTO_TRANSPORT_INTERNAL = -3,
};

/* Stable operation codes shared with NativeCryptoErrorCode. */
enum KeyVaultCryptoErrorCode {
    KEYVAULT_CRYPTO_OK = 0,
    KEYVAULT_CRYPTO_INVALID_REQUEST = 1,
    KEYVAULT_CRYPTO_UNSUPPORTED_PROTOCOL = 2,
    KEYVAULT_CRYPTO_INVALID_ARGUMENT = 3,
    KEYVAULT_CRYPTO_RESOURCE_LIMIT = 4,
    KEYVAULT_CRYPTO_CRYPTO_FAILURE = 5,
    KEYVAULT_CRYPTO_AUTHENTICATION_FAILED = 6,
    KEYVAULT_CRYPTO_INVALID_SESSION = 7,
    KEYVAULT_CRYPTO_PANIC = 8,
    KEYVAULT_CRYPTO_INTERNAL = 9,
    KEYVAULT_CRYPTO_UNSUPPORTED_KEY_VERSION = 10,
    KEYVAULT_CRYPTO_NO_USABLE_KEY = 11,
    KEYVAULT_CRYPTO_UNSUPPORTED_OPERATION = 12,
};

uint32_t keyvault_crypto_abi_version(void);
uint64_t keyvault_crypto_capabilities(void);

/*
 * Generates a secure random integer without a protobuf control envelope.
 * An `exclusive_upper_bound` of 0 requests an unbounded signed integer;
 * positive values return a value in [0, exclusive_upper_bound). On failure,
 * `output` is cleared to 0 and a stable KeyVaultCryptoErrorCode is returned.
 */
int32_t keyvault_crypto_random_int(
    uint32_t exclusive_upper_bound,
    int32_t *output
);

int32_t keyvault_crypto_call(
    const uint8_t *input_ptr,
    size_t input_len,
    KeyVaultCryptoBuffer *output
);

int32_t keyvault_crypto_stream_open(
    const uint8_t *input_ptr,
    size_t input_len,
    KeyVaultCryptoBuffer *output
);

int32_t keyvault_crypto_stream_update(
    uint64_t handle,
    const uint8_t *input_ptr,
    size_t input_len,
    KeyVaultCryptoBuffer *output
);

int32_t keyvault_crypto_stream_finish(
    uint64_t handle,
    KeyVaultCryptoBuffer *output
);

int32_t keyvault_crypto_stream_close(
    uint64_t handle,
    KeyVaultCryptoBuffer *output
);

/*
 * Encrypts plaintext with AES-CBC-PKCS7 and authenticates IV || ciphertext
 * with HMAC-SHA256. All output storage is caller-owned. `ciphertext_capacity`
 * must equal the PKCS7 ciphertext length and `mac_capacity` must equal 32.
 * On success, returns KEYVAULT_CRYPTO_OK and writes the ciphertext length to
 * `ciphertext_len`. On failure, output buffers are cleared and the length is 0.
 * Every non-empty pointer range must be readable/writable for its declared
 * length and output ranges must not overlap any input or each other. The
 * `ciphertext_len` slot must not overlap any byte range.
 */
int32_t keyvault_crypto_aes_cbc_pkcs7_hmac_sha256_encrypt(
    const uint8_t *encryption_key_ptr,
    size_t encryption_key_len,
    const uint8_t *mac_key_ptr,
    size_t mac_key_len,
    const uint8_t *iv_ptr,
    size_t iv_len,
    const uint8_t *plaintext_ptr,
    size_t plaintext_len,
    uint8_t *ciphertext_ptr,
    size_t ciphertext_capacity,
    uint8_t *mac_ptr,
    size_t mac_capacity,
    size_t *ciphertext_len
);

/*
 * Authenticates IV || ciphertext with HMAC-SHA256 before AES-CBC-PKCS7
 * decryption. `plaintext_capacity` must equal `ciphertext_len`. Any expected
 * MAC length or value mismatch is reported as authentication failure. On
 * success, writes the unpadded plaintext length to `plaintext_len`; unused
 * output bytes are cleared. On failure, the complete plaintext buffer is
 * cleared and the reported length is 0. Pointer validity and non-overlap
 * requirements match the encrypt operation, and the `plaintext_len` slot must
 * not overlap any byte range.
 */
int32_t keyvault_crypto_aes_cbc_pkcs7_hmac_sha256_decrypt(
    const uint8_t *encryption_key_ptr,
    size_t encryption_key_len,
    const uint8_t *mac_key_ptr,
    size_t mac_key_len,
    const uint8_t *iv_ptr,
    size_t iv_len,
    const uint8_t *ciphertext_ptr,
    size_t ciphertext_len,
    const uint8_t *expected_mac_ptr,
    size_t expected_mac_len,
    uint8_t *plaintext_ptr,
    size_t plaintext_capacity,
    size_t *plaintext_len
);

/*
 * Writes SHA-256 of prefix || data to `digest_ptr`, without joining the inputs
 * or a protobuf envelope. `digest_capacity` must be 32. On success, writes 32
 * to `digest_len`. On failure, the digest buffer is cleared and the reported
 * length is 0. The output must not overlap an input, and the `digest_len` slot
 * must not overlap any byte range.
 */
int32_t keyvault_crypto_sha256_prefixed(
    const uint8_t *prefix_ptr,
    size_t prefix_len,
    const uint8_t *data_ptr,
    size_t data_len,
    uint8_t *digest_ptr,
    size_t digest_capacity,
    size_t *digest_len
);

void keyvault_crypto_buffer_free(KeyVaultCryptoBuffer *buffer);

#ifdef __cplusplus
}
#endif

#endif
