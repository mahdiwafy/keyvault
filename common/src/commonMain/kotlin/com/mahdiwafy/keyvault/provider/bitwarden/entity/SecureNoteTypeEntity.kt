package com.mahdiwafy.keyvault.provider.bitwarden.entity

import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.provider.bitwarden.entity.serializer.IntEnum
import com.mahdiwafy.keyvault.provider.bitwarden.entity.serializer.commonEnumIntSerializer
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

@Serializable(SecureNoteTypeEntitySerializer::class)
enum class SecureNoteTypeEntity(
    override val int: Int,
) : IntEnum {
    Generic(0),
    ;

    companion object
}

object SecureNoteTypeEntitySerializer :
    KSerializer<SecureNoteTypeEntity> by commonEnumIntSerializer<SecureNoteTypeEntity>()

fun SecureNoteTypeEntity.Companion.of(
    model: BitwardenCipher.SecureNote.Type,
) = when (model) {
    BitwardenCipher.SecureNote.Type.Generic -> SecureNoteTypeEntity.Generic
}

fun SecureNoteTypeEntity.domain() = when (this) {
    SecureNoteTypeEntity.Generic -> BitwardenCipher.SecureNote.Type.Generic
}
