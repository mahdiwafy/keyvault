package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.GpgCertificateMaterialReconciler
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyEditorImportReconciler
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyMetadataResolver
import com.mahdiwafy.keyvault.common.service.crypto.GpgPublicKeyParser
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdUpdateService
import com.mahdiwafy.keyvault.crypto.NativeGpgUserIdUpdateService
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdReplacementService
import com.mahdiwafy.keyvault.common.service.crypto.GpgUserIdRevocationService
import com.mahdiwafy.keyvault.common.service.crypto.KeyPairGenerator
import com.mahdiwafy.keyvault.common.service.crypto.PemParser
import com.mahdiwafy.keyvault.common.service.crypto.SshCertificateParser
import com.mahdiwafy.keyvault.common.service.crypto.SshKeyImportService
import com.mahdiwafy.keyvault.common.service.googleauthenticator.OtpMigrationService
import com.mahdiwafy.keyvault.common.service.googleauthenticator.impl.OtpMigrationServiceImpl
import com.mahdiwafy.keyvault.common.service.googleauthenticator.util.OtpMigrationParser
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.GpgKeyserverClient
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.impl.GpgKeyserverClientImpl
import com.mahdiwafy.keyvault.common.service.passkey.KEYVAULT_PASSKEY_AAGUID
import com.mahdiwafy.keyvault.common.service.totp.TotpService
import com.mahdiwafy.keyvault.common.service.totp.impl.TotpServiceImpl
import com.mahdiwafy.keyvault.common.usecase.GetAutofillCopyTotp
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverAutoRefresh
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverConfig
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverLastRefresh
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverRefreshInterval
import com.mahdiwafy.keyvault.common.usecase.GetGpgKeyserverRefreshIntervalVariants
import com.mahdiwafy.keyvault.common.usecase.GetTotpCode
import com.mahdiwafy.keyvault.common.usecase.GetTotpCodeWithOffset
import com.mahdiwafy.keyvault.common.usecase.PutAutofillCopyTotp
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverAutoRefresh
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverConfig
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverLastRefresh
import com.mahdiwafy.keyvault.common.usecase.PutGpgKeyserverRefreshInterval
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillCopyTotpImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgKeyserverAutoRefreshImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgKeyserverConfigImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgKeyserverLastRefreshImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgKeyserverRefreshIntervalImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetGpgKeyserverRefreshIntervalVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetTotpCodeImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetTotpCodeWithOffsetImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillCopyTotpImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgKeyserverAutoRefreshImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgKeyserverConfigImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgKeyserverLastRefreshImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGpgKeyserverRefreshIntervalImpl
import com.mahdiwafy.keyvault.crypto.NativeCipherEncryptor
import com.mahdiwafy.keyvault.crypto.NativeCryptoGenerator
import com.mahdiwafy.keyvault.crypto.NativeGpgCertificateMaterialReconciler
import com.mahdiwafy.keyvault.crypto.NativeGpgKeyMetadataResolver
import com.mahdiwafy.keyvault.crypto.NativeGpgPublicKeyParser
import com.mahdiwafy.keyvault.crypto.NativeGpgUserIdReplacementService
import com.mahdiwafy.keyvault.crypto.NativeGpgUserIdRevocationService
import com.mahdiwafy.keyvault.crypto.NativeKeyPairGenerator
import com.mahdiwafy.keyvault.crypto.NativePemParser
import com.mahdiwafy.keyvault.crypto.NativeSshCertificateParser
import com.mahdiwafy.keyvault.crypto.NativeSshKeyImportService
import com.mahdiwafy.keyvault.util.webauthn.WebAuthnAuthenticator
import com.mahdiwafy.keyvault.util.webauthn.WebAuthnAuthenticatorDataFactory
import com.mahdiwafy.keyvault.util.webauthn.crypto.NativePasskeyCrypto
import com.mahdiwafy.keyvault.util.webauthn.crypto.PasskeyCrypto
import com.mahdiwafy.keyvault.util.zip.ZipService
import com.mahdiwafy.keyvault.util.zip.createZipService
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

internal class ApplicationCryptoModule {
    val module = module {
        single<NativeCryptoGenerator>() bind CryptoGenerator::class

        single<NativeCipherEncryptor>() bind CipherEncryptor::class

        single<NativeKeyPairGenerator>() bind KeyPairGenerator::class

        single<PasskeyCrypto> {
            NativePasskeyCrypto
        }

        single {
            WebAuthnAuthenticatorDataFactory(aaguid = KEYVAULT_PASSKEY_AAGUID)
        }
        single {
            WebAuthnAuthenticator(
                json = get(),
                authenticatorDataFactory = get(),
                passkeyCrypto = get(),
            )
        }

        single<SshKeyImportService> {
            NativeSshKeyImportService
        }

        single<SshCertificateParser> {
            NativeSshCertificateParser
        }

        single<GpgPublicKeyParser> {
            NativeGpgPublicKeyParser
        }

        single<PemParser> {
            NativePemParser
        }

        single<GpgCertificateMaterialReconciler> {
            NativeGpgCertificateMaterialReconciler
        }

        single<GpgUserIdRevocationService> {
            NativeGpgUserIdRevocationService
        }

        single<GpgUserIdUpdateService> { NativeGpgUserIdUpdateService }
        single<GpgUserIdReplacementService> {
            NativeGpgUserIdReplacementService
        }

        single<GpgKeyMetadataResolver> {
            NativeGpgKeyMetadataResolver
        }

        single {
            GpgKeyEditorImportReconciler(
                materialReconciler = get(),
                metadataResolver = get(),
                publicKeyParser = get(),
            )
        }

        single<GetTotpCodeImpl>() bind GetTotpCode::class

        single<GetTotpCodeWithOffsetImpl>() bind GetTotpCodeWithOffset::class

        single<GetAutofillCopyTotpImpl>() bind GetAutofillCopyTotp::class

        single<PutGpgKeyserverConfigImpl>() bind PutGpgKeyserverConfig::class

        single<PutGpgKeyserverLastRefreshImpl>() bind PutGpgKeyserverLastRefresh::class

        single<PutGpgKeyserverAutoRefreshImpl>() bind PutGpgKeyserverAutoRefresh::class

        single<PutGpgKeyserverRefreshIntervalImpl>() bind PutGpgKeyserverRefreshInterval::class

        single<GetGpgKeyserverConfigImpl>() bind GetGpgKeyserverConfig::class

        single<GetGpgKeyserverAutoRefreshImpl>() bind GetGpgKeyserverAutoRefresh::class

        single<GetGpgKeyserverRefreshIntervalImpl>() bind GetGpgKeyserverRefreshInterval::class

        single<GetGpgKeyserverRefreshIntervalVariantsImpl>() bind GetGpgKeyserverRefreshIntervalVariants::class

        single<GetGpgKeyserverLastRefreshImpl>() bind GetGpgKeyserverLastRefresh::class

        single<GpgKeyserverClient> {
            GpgKeyserverClientImpl(
                httpClient = get(),
                parser = get(),
                json = get(),
            )
        }

        single<PutAutofillCopyTotpImpl>() bind PutAutofillCopyTotp::class

        single<ZipService> { createZipService() }

        single<OtpMigrationServiceImpl>() bind OtpMigrationService::class

        single<OtpMigrationParser>()

        single<TotpServiceImpl>() bind TotpService::class
    }
}
