#ifndef KEYVAULT_AGE_H
#define KEYVAULT_AGE_H
#include <stddef.h>
#include <stdint.h>
uint32_t keyvault_age_abi_version(void);
uint64_t keyvault_age_create(void);
void keyvault_age_close(uint64_t id);
size_t keyvault_age_execute(uint64_t id, const uint8_t *input, size_t length, uint8_t *output, size_t capacity);
#endif
