package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgPublicKeyRepository
import com.mahdiwafy.keyvault.common.service.gpgagent.impl.GpgPublicKeyRepositoryImpl
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.notification.NotificationFingerprintRepository
import com.mahdiwafy.keyvault.common.service.notification.impl.NotificationFingerprintRepositoryImpl
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.common.service.session.VaultSessionPersister
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentPublicKeyRepository
import com.mahdiwafy.keyvault.common.service.sshagent.impl.SshAgentPublicKeyRepositoryImpl
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.SessionMetadataReadRepository
import com.mahdiwafy.keyvault.common.service.vault.SessionMetadataReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.SessionReadRepository
import com.mahdiwafy.keyvault.common.service.vault.SessionReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.impl.FingerprintRepositoryImpl
import com.mahdiwafy.keyvault.common.service.vault.impl.KeyRepositoryImpl
import com.mahdiwafy.keyvault.common.service.vault.impl.SessionMetadataRepositoryImpl
import com.mahdiwafy.keyvault.common.service.vault.impl.SessionRepositoryImpl
import com.mahdiwafy.keyvault.common.usecase.AuthConfirmMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.AuthGenerateMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.RewrapMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyDecryptUseCase
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyEncryptUseCase
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByYubiKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.DisableBiometric
import com.mahdiwafy.keyvault.common.usecase.DisableYubiKeyUnlock
import com.mahdiwafy.keyvault.common.usecase.EnableBiometric
import com.mahdiwafy.keyvault.common.usecase.DisableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.EnableWeakBiometric
import com.mahdiwafy.keyvault.common.usecase.EnableYubiKeyUnlock
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterHashUseCase
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterSaltUseCase
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRemainingDuration
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.GetBiometricTimeout
import com.mahdiwafy.keyvault.common.usecase.GetBiometricTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.GetMasterKdf
import com.mahdiwafy.keyvault.common.usecase.GetUnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterReboot
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterScreenOff
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterTimeout
import com.mahdiwafy.keyvault.common.usecase.GetVaultLockAfterTimeoutVariants
import com.mahdiwafy.keyvault.common.usecase.GetVaultPersist
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.MeasureMasterKdfUseCase
import com.mahdiwafy.keyvault.common.usecase.PutBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.PutBiometricTimeout
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterReboot
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterScreenOff
import com.mahdiwafy.keyvault.common.usecase.PutVaultLockAfterTimeout
import com.mahdiwafy.keyvault.common.usecase.PutVaultPersist
import com.mahdiwafy.keyvault.common.usecase.PutVaultSession
import com.mahdiwafy.keyvault.common.usecase.impl.AuthConfirmMasterKeyUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.AuthGenerateMasterKeyUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.MasterKeyWrapping
import com.mahdiwafy.keyvault.common.usecase.impl.RewrapMasterKeyUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.BiometricKeyDecryptUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.BiometricKeyEncryptUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ClearVaultSessionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ConfirmAccessByYubiKeyUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.DisableBiometricImpl
import com.mahdiwafy.keyvault.common.usecase.impl.DisableYubiKeyUnlockImpl
import com.mahdiwafy.keyvault.common.usecase.impl.EnableBiometricImpl
import com.mahdiwafy.keyvault.common.usecase.impl.DisableWeakBiometricImpl
import com.mahdiwafy.keyvault.common.usecase.impl.EnableWeakBiometricImpl
import com.mahdiwafy.keyvault.common.usecase.impl.EnableYubiKeyUnlockImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GenerateMasterHashUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GenerateMasterKeyUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GenerateMasterSaltUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBiometricRemainingDurationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBiometricRequireConfirmationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBiometricTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetBiometricTimeoutVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetMasterKdfImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetUnlockAvailabilityImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultLockAfterRebootImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultLockAfterScreenOffImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultLockAfterTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultLockAfterTimeoutVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultPersistImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetVaultSessionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.MeasureMasterKdfUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBiometricRequireConfirmationImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutBiometricTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutVaultLockAfterRebootImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutVaultLockAfterScreenOffImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutVaultLockAfterTimeoutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutVaultPersistImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutVaultSessionImpl
import kotlinx.coroutines.GlobalScope
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

internal class ApplicationAuthenticationModule {
    val module = module {
        single<AuthConfirmMasterKeyUseCaseImpl>() bind AuthConfirmMasterKeyUseCase::class

        single<AuthGenerateMasterKeyUseCaseImpl>() bind AuthGenerateMasterKeyUseCase::class

        single<RewrapMasterKeyUseCaseImpl>() bind RewrapMasterKeyUseCase::class

        single<MasterKeyWrapping>()

        single<GetUnlockAvailabilityImpl>() bind GetUnlockAvailability::class

        single<GetMasterKdfImpl>() bind GetMasterKdf::class

        single<MeasureMasterKdfUseCaseImpl>() bind MeasureMasterKdfUseCase::class

        single<BiometricKeyDecryptUseCaseImpl>() bind BiometricKeyDecryptUseCase::class

        single<BiometricKeyEncryptUseCaseImpl>() bind BiometricKeyEncryptUseCase::class

        single<GetBiometricRemainingDurationImpl>() bind GetBiometricRemainingDuration::class

        single<DisableBiometricImpl>() bind DisableBiometric::class

        single<EnableBiometricImpl>() bind EnableBiometric::class

        single<EnableWeakBiometricImpl>() bind EnableWeakBiometric::class

        single<DisableWeakBiometricImpl>() bind DisableWeakBiometric::class

        single<DisableYubiKeyUnlockImpl>() bind DisableYubiKeyUnlock::class

        single<EnableYubiKeyUnlockImpl>() bind EnableYubiKeyUnlock::class

        single<com.mahdiwafy.keyvault.common.usecase.impl.Fido2UnlockService>()

        single<com.mahdiwafy.keyvault.common.usecase.impl.PinUnlockService>()

        single<GenerateMasterHashUseCaseImpl>() bind GenerateMasterHashUseCase::class

        single<GenerateMasterKeyUseCaseImpl>() bind GenerateMasterKeyUseCase::class

        single<GenerateMasterSaltUseCaseImpl>() bind GenerateMasterSaltUseCase::class

        single<ConfirmAccessByYubiKeyUseCaseImpl>() bind ConfirmAccessByYubiKeyUseCase::class

        single<GetVaultLockAfterTimeoutImpl>() bind GetVaultLockAfterTimeout::class

        single<GetVaultLockAfterTimeoutVariantsImpl>() bind GetVaultLockAfterTimeoutVariants::class

        single<GetBiometricTimeoutImpl>() bind GetBiometricTimeout::class

        single<GetBiometricTimeoutVariantsImpl>() bind GetBiometricTimeoutVariants::class

        single<PutBiometricTimeoutImpl>() bind PutBiometricTimeout::class

        single<GetBiometricRequireConfirmationImpl>() bind GetBiometricRequireConfirmation::class

        single<PutBiometricRequireConfirmationImpl>() bind PutBiometricRequireConfirmation::class

        single<VaultSessionLocker> {
            VaultSessionLocker(
                getVaultLockAfterTimeout = get(),
                clearVaultSession = get(),
                scope = GlobalScope,
            )
        }

        single<VaultSessionPersister>()

        single<PutVaultSessionImpl>() bind PutVaultSession::class

        single<ClearVaultSessionImpl>() bind ClearVaultSession::class

        single<GetVaultLockAfterScreenOffImpl>() bind GetVaultLockAfterScreenOff::class

        single<GetVaultLockAfterRebootImpl>() bind GetVaultLockAfterReboot::class

        single<PutVaultLockAfterRebootImpl>() bind PutVaultLockAfterReboot::class

        single<PutVaultLockAfterScreenOffImpl>() bind PutVaultLockAfterScreenOff::class

        single<PutVaultLockAfterTimeoutImpl>() bind PutVaultLockAfterTimeout::class

        single {
            GetVaultSessionImpl(
                sessionFactory = get(),
                sessionReadWriteRepository = get(),
                keyReadWriteRepository = get(),
            )
        } bind GetVaultSession::class

        single<GetVaultPersistImpl>() bind GetVaultPersist::class

        single<PutVaultPersistImpl>() bind PutVaultPersist::class

        single<NotificationFingerprintRepository> {
            NotificationFingerprintRepositoryImpl(
                store = get<KeyValueStoreFactory>().get(Files.NOTIFICATIONS),
                json = get(),
            )
        }

        single {
            FingerprintRepositoryImpl(
                store = get<KeyValueStoreFactory>().get(Files.FINGERPRINT),
                json = get(),
                base64Service = get(),
            )
        }

        factory<FingerprintReadRepository> {
            get<FingerprintRepositoryImpl>()
        }

        factory<FingerprintReadWriteRepository> {
            get<FingerprintRepositoryImpl>()
        }

        single {
            KeyRepositoryImpl(
                store = get<KeyValueStoreFactory>().get(Files.KEY),
                json = get(),
                base64Service = get(),
            )
        }

        single<SessionRepositoryImpl>()

        factory<SessionReadRepository> {
            get<SessionRepositoryImpl>()
        }

        factory<SessionReadWriteRepository> {
            get<SessionRepositoryImpl>()
        }

        single {
            SessionMetadataRepositoryImpl(
                store = get<KeyValueStoreFactory>().get(Files.SESSION_METADATA),
            )
        }

        factory<SessionMetadataReadRepository> {
            get<SessionMetadataRepositoryImpl>()
        }

        factory<SessionMetadataReadWriteRepository> {
            get<SessionMetadataRepositoryImpl>()
        }

        single<SshAgentPublicKeyRepository> {
            SshAgentPublicKeyRepositoryImpl(
                exposedDatabaseManager = get(),
                cryptoGenerator = get(),
                base64Service = get(),
                dispatcher = databaseDispatcher(),
            )
        }

        single<GpgPublicKeyRepository> {
            GpgPublicKeyRepositoryImpl(
                exposedDatabaseManager = get(),
                dispatcher = databaseDispatcher(),
            )
        }
    }
}
