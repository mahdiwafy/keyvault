package com.mahdiwafy.keyvault.provider.bitwarden.entity

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.provider.bitwarden.entity.serializer.IntEnum
import com.mahdiwafy.keyvault.provider.bitwarden.entity.serializer.commonEnumIntSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

@Serializable(CipherRepromptTypeEntitySerializer::class)
enum class CipherRepromptTypeEntity(
    override val int: Int,
) : IntEnum {
    None(0),
    Password(1),
    ;

    companion object
}

object CipherRepromptTypeEntitySerializer :
    KSerializer<CipherRepromptTypeEntity> by commonEnumIntSerializer<CipherRepromptTypeEntity>()

fun CipherRepromptTypeEntity.Companion.of(
    model: BitwardenCipher.RepromptType,
) = when (model) {
    BitwardenCipher.RepromptType.None -> CipherRepromptTypeEntity.None
    BitwardenCipher.RepromptType.Password -> CipherRepromptTypeEntity.Password
}

fun CipherRepromptTypeEntity.domain() = when (this) {
    CipherRepromptTypeEntity.None -> BitwardenCipher.RepromptType.None
    CipherRepromptTypeEntity.Password -> BitwardenCipher.RepromptType.Password
}
