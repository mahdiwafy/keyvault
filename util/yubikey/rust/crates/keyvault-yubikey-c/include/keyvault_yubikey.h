#ifndef KEYVAULT_YUBIKEY_H
#define KEYVAULT_YUBIKEY_H
#include <stddef.h>
#include <stdint.h>
uint32_t keyvault_yubikey_abi_version(void);
uint64_t keyvault_yubikey_create(void);
void keyvault_yubikey_cancel(uint64_t id);
void keyvault_yubikey_close(uint64_t id);
size_t keyvault_yubikey_execute(uint64_t id, const uint8_t *input, size_t length, uint8_t *output, size_t capacity);
#endif
