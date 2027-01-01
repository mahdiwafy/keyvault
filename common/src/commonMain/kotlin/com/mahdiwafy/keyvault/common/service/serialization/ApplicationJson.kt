package com.mahdiwafy.keyvault.common.service.serialization

import com.mahdiwafy.keyvault.common.service.gpmprivapps.PrivilegedAppListEntity
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipher
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenToken
import com.mahdiwafy.keyvault.core.store.bitwarden.NativeAccountToken
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceToken
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PolymorphicKind
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.CompositeDecoder
import kotlinx.serialization.encoding.Decoder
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
            // Old KeePass discriminator ("keepass") is not registered; unknown discriminators
            // are skipped gracefully by the default deserializer below, so persisted KeePass
            // accounts are dropped rather than crashing or misinterpreting as Bitwarden.
            defaultDeserializer { UnknownServiceTokenDeserializer }
        }
        polymorphic(PrivilegedAppListEntity.App::class) {
            subclass(PrivilegedAppListEntity.App.AndroidApp::class)
            subclass(PrivilegedAppListEntity.App.Unknown::class)
            defaultDeserializer { PrivilegedAppListEntity.App.Unknown.serializer() }
        }
    }
}

/**
 * Deserializer that skips unknown ServiceToken discriminators (e.g., old "keepass" records)
 * by returning null. The caller uses mapNotNull to drop skipped records.
 */
private object UnknownServiceTokenDeserializer : KSerializer<ServiceToken?> {
    override val descriptor: SerialDescriptor =
        kotlinx.serialization.descriptors.buildClassSerialDescriptor("ServiceToken") { type ->
            type.kind = PolymorphicKind.SEALED
        }

    override fun deserialize(decoder: Decoder): ServiceToken? {
        val composite = decoder as CompositeDecoder
        // Peek at the discriminator; if unknown, skip the element.
        val index = composite.decodeElementIndex(descriptor)
        if (index < 0) return null
        // Unknown discriminator - skip it by returning null
        // The polymorphic framework will call this for unknown discriminators
        composite.decodeSerializableElement(descriptor, index, ServiceToken.serializer()) as? ServiceToken
    }
}
