package com.mahdiwafy.keyvault.common.service.serialization

import com.mahdiwafy.keyvault.common.service.gpmprivapps.PrivilegedAppListEntity
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import com.mahdiwafy.keyvault.core.store.bitwarden.UnknownServiceToken
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

/** Application and persisted-data JSON, including legacy polymorphic fallbacks. */
fun createApplicationJson(): Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    prettyPrint = false
    isLenient = true
    serializersModule = SerializersModule {
        polymorphic(BitwardenCipher.Attachment::class) {
            subclass(BitwardenCipher.Attachment.Remote::class)
            subclass(BitwardenCipher.Attachment.Local::class)
            defaultDeserializer { BitwardenCipher.Attachment.Remote.serializer() }
        }
        polymorphic(ServiceToken::class) {
            subclass(BitwardenToken::class)
            subclass(NativeAccountToken::class)
            subclass(UnknownServiceToken::class)
            // Accounts of removed providers (e.g. the old "keepass"
            // discriminator) decode as UnknownServiceToken so they are
            // skipped gracefully instead of crashing the vault load or
            // being misread as Bitwarden accounts.
            defaultDeserializer { UnknownServiceToken.serializer() }
        }
        polymorphic(PrivilegedAppListEntity.App::class) {
            subclass(PrivilegedAppListEntity.App.AndroidApp::class)
            subclass(PrivilegedAppListEntity.App.Unknown::class)
            defaultDeserializer { PrivilegedAppListEntity.App.Unknown.serializer() }
        }
    }
}
