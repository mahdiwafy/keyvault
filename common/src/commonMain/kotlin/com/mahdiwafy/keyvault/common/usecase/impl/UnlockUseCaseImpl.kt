package com.mahdiwafy.keyvault.common.usecase.impl

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.exception.MasterPasswordChangedException
import com.mahdiwafy.keyvault.common.exception.PasswordMismatchException
import com.mahdiwafy.keyvault.common.exception.YubiKeyUnlockDecryptException
import com.mahdiwafy.keyvault.common.exception.crypto.BiometricKeyDecryptException
import com.mahdiwafy.keyvault.common.exception.crypto.BiometricKeyEncryptException
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.dispatchOn
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.handleErrorTap
import com.mahdiwafy.keyvault.common.io.handleErrorWith
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioRaise
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.AuthResult
import com.mahdiwafy.keyvault.common.model.BiometricAuthException
import com.mahdiwafy.keyvault.common.model.BiometricBindingException
import com.mahdiwafy.keyvault.common.model.BiometricPurpose
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.DKey
import com.mahdiwafy.keyvault.common.model.Fingerprint
import com.mahdiwafy.keyvault.common.model.FingerprintBiometric
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.FingerprintPin
import com.mahdiwafy.keyvault.common.model.FingerprintWeakBiometric
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPassword
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.model.YUBIKEY_UNLOCK_HKDF_INFO
import com.mahdiwafy.keyvault.common.service.biometrics.BiometricKeyRepository
import com.mahdiwafy.keyvault.common.service.crypto.CipherEncryptor
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.crypto.SymmetricCryptoKey2
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreUnavailableException
import com.mahdiwafy.keyvault.common.service.logging.LogLevel
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.SessionMetadataReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.VaultDatabaseSessionAccess
import com.mahdiwafy.keyvault.common.service.vault.VaultSession
import com.mahdiwafy.keyvault.common.service.vault.VaultSessionFactory
import com.mahdiwafy.keyvault.common.usecase.AuthConfirmMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.AuthGenerateMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyDecryptUseCase
import com.mahdiwafy.keyvault.common.usecase.BiometricKeyEncryptUseCase
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.DesktopAutoUnlock
import com.mahdiwafy.keyvault.common.usecase.DisableBiometric
import com.mahdiwafy.keyvault.common.usecase.GenerateMasterHashUseCase
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRemainingDuration
import com.mahdiwafy.keyvault.common.usecase.GetBiometricRequireConfirmation
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.PutVaultSession
import com.mahdiwafy.keyvault.common.usecase.RewrapMasterKeyUseCase
import com.mahdiwafy.keyvault.common.usecase.UnlockUseCase
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import com.mahdiwafy.keyvault.common.util.catch
import com.mahdiwafy.keyvault.common.util.flow.measureTimeTillFirstEvent
import com.mahdiwafy.keyvault.common.util.memoize
import com.mahdiwafy.keyvault.common.util.useAndClear
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsTap
import com.mahdiwafy.keyvault.platform.LeBiometricCipher
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultAuthorityKeys
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultAuthorityResealer
import com.mahdiwafy.keyvault.provider.keyvault.KeyVaultAuthorityReseals
import com.mahdiwafy.keyvault.provider.nativeaccount.keys.NativeAccountRewrapper
import com.mahdiwafy.keyvault.util.fido2.FIDO2_INPUT_LENGTH
import com.mahdiwafy.keyvault.util.foundation.constantTimeEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combineTransform
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

// Creating, unlocking and changing the password of the vault share the fingerprint flow.
@Suppress("TooManyFunctions")
class UnlockUseCaseImpl(
    private val sessionFactory: VaultSessionFactory,
    private val vaultDatabaseSessionAccess: VaultDatabaseSessionAccess,
    private val biometricStatusUseCase: BiometricStatusUseCase,
    private val biometricKeyRepository: BiometricKeyRepository,
    private val getVaultSession: GetVaultSession,
    private val putVaultSession: PutVaultSession,
    private val disableBiometric: DisableBiometric,
    private val logRepository: LogRepository,
    private val keyReadWriteRepository: FingerprintReadWriteRepository,
    private val sessionMetadataReadWriteRepository: SessionMetadataReadWriteRepository,
    private val getBiometricRequireConfirmation: GetBiometricRequireConfirmation,
    private val getBiometricRemainingDuration: GetBiometricRemainingDuration,
    private val biometricKeyEncryptUseCase: BiometricKeyEncryptUseCase,
    private val decryptBiometricKeyUseCase: BiometricKeyDecryptUseCase,
    private val authConfirmMasterKeyUseCase: AuthConfirmMasterKeyUseCase,
    private val generateMasterHashUseCase: GenerateMasterHashUseCase,
    private val authGenerateMasterKeyUseCase: AuthGenerateMasterKeyUseCase,
    private val rewrapMasterKeyUseCase: RewrapMasterKeyUseCase,
    private val cryptoGenerator: CryptoGenerator,
    private val cipherEncryptor: CipherEncryptor,
    private val yubiKeyUnlockAvailability: YubiKeyUnlockAvailability,
    private val fido2UnlockAvailability: com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability,
    private val fido2UnlockService: Fido2UnlockService,
    private val base64Service: com.mahdiwafy.keyvault.common.service.text.Base64Service,
    private val pinUnlockService: PinUnlockService = PinUnlockService(
        fingerprints = keyReadWriteRepository,
        getVaultSession = getVaultSession,
        crypto = cryptoGenerator,
        cipher = cipherEncryptor,
        base64 = base64Service,
    ),
    private val desktopAutoUnlock: DesktopAutoUnlock? = null,
    /** Re-seals the authority keys of linked devices as the master password changes. */
    private val authorityResealer: KeyVaultAuthorityResealer = KeyVaultAuthorityResealer(
        keys = KeyVaultAuthorityKeys(
            cryptoGenerator = cryptoGenerator,
            cipherEncryptor = cipherEncryptor,
        ),
    ),
    /** Waits before retrying to open an unavailable fingerprint store. */
    private val delayForRetry: suspend (Duration) -> Unit = { delay(it) },
    /** Wraps the native accounts' signing seeds again as the master password changes. */
    private val nativeAccountRewrapper: NativeAccountRewrapper = NativeAccountRewrapper(),
    private val scope: CoroutineScope = GlobalScope,
) : UnlockUseCase {
    companion object {
        private const val TAG = "UnlockFlow"

        private val FINGERPRINT_RETRY_DELAY = 1.seconds
        private val FINGERPRINT_RETRY_DELAY_MAX = 30.seconds

        /** 1 s, 2 s, 4 s, 8 s, … capped at 30 s. */
        private fun getFingerprintRetryDelay(attempt: Long): Duration =
            (FINGERPRINT_RETRY_DELAY * 2.0.pow(attempt.toDouble()))
                .coerceAtMost(FINGERPRINT_RETRY_DELAY_MAX)
    }

    /**
     * Runs the changes of the master password one at a time:
     * each one replaces the fingerprint.
     */
    private val changeMasterPasswordMutex = nativePasswordMutex
    private val nativeChange = NativePasswordChange(keyReadWriteRepository, nativeAccountRewrapper, ::logWarning)

    private val creatingFrom = MutableStateFlow<MasterSession.Empty?>(null)

    private val sharedFlow = combineTransform(
        getFingerprintFlow()
            .measureTimeTillFirstEvent { d, _ ->
                val msg = "Fetching the vault info took $d"
                logRepository.post(TAG, msg, level = LogLevel.INFO)
            },
        getBiometricStatusFlow()
            .measureTimeTillFirstEvent { d, _ ->
                val msg = "Fetching the biometric status took $d"
                logRepository.post(TAG, msg, level = LogLevel.INFO)
            },
        getVaultSession(),
        creatingFrom,
    ) { persistableUserTokens, biometric, session, _ ->
        // Read the guard directly: the fingerprint update can reach combine before
        // its creation-start update. Preserve the existing setup screen until both
        // writes are observed, or a subsequent lock replaces the starting session.
        val startingSession = creatingFrom.value
        if (startingSession != null) {
            if (session === startingSession ||
                session is MasterSession.Key && persistableUserTokens == null
            ) return@combineTransform
            creatingFrom.compareAndSet(startingSession, null)
        }
        val state = when {
            persistableUserTokens == null && session is MasterSession.Empty ->
                createCreateVaultState(
                    biometric = biometric.forCreate,
                    session = session,
                )

            persistableUserTokens == null && session is MasterSession.Key -> {
                // FIXME: If you get stuck in this state,
                //  then you can consider it a critical error that
                //  is not recoverable.
                VaultState.Loading
            }

            persistableUserTokens != null && session is MasterSession.Empty ->
                createUnlockVaultState(
                    tokens = persistableUserTokens,
                    biometric = biometric.forUnlock,
                    lockInfo = session.lockInfo,
                )

            persistableUserTokens != null && session is MasterSession.Key -> {
                // The vault is open, so the master key is at hand: restore the
                // platform key behind the saved biometric binding if it is gone.
                // Doing it here, rather than inside the unlock action, covers a
                // restored persisted session and avoids re-emitting the Unlock
                // state while the unlock action is still running.
                rearmBiometricIfNeeded(
                    persistableUserTokens,
                    biometric.forCreate,
                    session.masterKey,
                ).bind()
                createMainVaultState(
                    tokens = persistableUserTokens,
                    masterKey = session.masterKey,
                    session = session.session,
                )
            }

            else -> error("Unreachable statement")
        }
        emit(state)
    }
        .distinctUntilChanged()
        .measureTimeTillFirstEvent(
            predicate = { it !is VaultState.Loading },
        ) { d, _ ->
            val msg = "Initializing the app took $d"
            logRepository.post(TAG, msg, level = LogLevel.INFO)
        }
        .shareIn(scope, SharingStarted.WhileSubscribed(10000L), replay = 1)


    override fun invoke() = sharedFlow

    /**
     * The persisted fingerprint. A store that cannot be opened must not read as
     * "no vault": that would show the Create screen and let the user overwrite the
     * real vault. Retries opening it instead; until then no vault state is emitted
     * and the app keeps showing Loading.
     */
    private fun getFingerprintFlow(): Flow<Fingerprint?> = keyReadWriteRepository.get()
        .retryWhen { cause, attempt ->
            if (cause !is KeyValueStoreUnavailableException) {
                return@retryWhen false
            }
            val msg = "The vault info is unavailable, retry #${attempt + 1}: ${cause.cause}"
            logRepository.post(TAG, msg, level = LogLevel.WARNING)
            delayForRetry(getFingerprintRetryDelay(attempt))
            true
        }

    private class ComplexBiometricStatus(
        val forUnlock: BiometricStatus,
        val forCreate: BiometricStatus,
    )

    private fun getBiometricStatusFlow() = biometricStatusUseCase()
        .flatMapLatest { biometric ->
            val forUnlockFlow = when (biometric) {
                is BiometricStatus.Available ->
                    getBiometricRemainingDuration()
                        .map { it.isPositive() }
                        .take(1) // We don't want the option to suddenly disappear
                        .map { valid ->
                            biometric.takeIf { valid } ?: BiometricStatus.Unavailable
                        }

                is BiometricStatus.Unavailable -> flowOf(biometric)
            }
            forUnlockFlow
                .map { forUnlock ->
                    ComplexBiometricStatus(
                        forUnlock = forUnlock,
                        forCreate = biometric,
                    )
                }
        }

    private suspend fun createCreateVaultState(
        biometric: BiometricStatus,
        session: MasterSession.Empty,
    ): VaultState {
        // A failed or cancelled creation must release the guard so the persisted
        // fingerprint determines whether the user can retry setup or unlock.
        @Suppress("TooGenericExceptionCaught")
        fun IO<Unit>.withCreationGuard(): IO<Unit> = ioEffect {
            check(creatingFrom.compareAndSet(null, session)) { "Vault creation is already in progress" }
            try {
                bind()
            } catch (e: Throwable) {
                creatingFrom.compareAndSet(session, null)
                throw e
            }
        }

        return VaultState.Create(
            createWithMasterPassword = VaultState.Create.WithPassword(
                getCreateIo = { password, kdf ->
                    authGenerateMasterKeyUseCase(kdf)(MasterPassword.of(password))
                        .flatMap { result ->
                            create(
                                result = result,
                                biometricTokens = null,
                            )
                        }
                        .flatTap {
                            writeLastPasswordUseTimestamp()
                        }
                        .withCreationGuard()
                        .dispatchOn(Dispatchers.Default)
                },
            ),
            createWithMasterPasswordAndBiometric = if (biometric is BiometricStatus.Available) {
                val getCipherForEncryption = biometric
                    .createCipher
                    .partially1(BiometricPurpose.Encrypt)
                    .let { block ->
                        // lambda
                        suspend { Either.catch(block) }
                    }
                    // Save the cipher for further use by
                    // the code in the block. This allows us to not
                    // return the cipher from the action.
                    .memoize()
                val requireConfirmation = getBiometricRequireConfirmation()
                    .first()
                VaultState.Create.WithBiometric(
                    getCipher = getCipherForEncryption,
                    getCreateIo = { password, kdf ->
                        authGenerateMasterKeyUseCase(kdf)(MasterPassword.of(password))
                            .flatMap { result ->
                                val masterKey = result.key
                                val cipherIo = ioEffect {
                                    getCipherForEncryption()
                                        .getOrElse { e ->
                                            throw e
                                        }
                                }
                                biometricKeyEncryptUseCase(cipherIo, masterKey)
                                    .handleErrorWith { e ->
                                        val newException = BiometricKeyEncryptException(e)
                                        ioRaise(newException)
                                    }
                                    .effectMap { encryptedMasterKey ->
                                        val cipher = getCipherForEncryption()
                                            .getOrElse { e ->
                                                throw e
                                            }
                                        create(
                                            result = result,
                                            biometricTokens = FingerprintBiometric(
                                                iv = cipher.iv,
                                                encryptedMasterKey = encryptedMasterKey,
                                            ),
                                        )
                                    }
                                    .flatten()
                            }
                            .flatTap {
                                writeLastPasswordUseTimestamp()
                            }
                            .withCreationGuard()
                            .dispatchOn(Dispatchers.Default)
                    },
                    requireConfirmation = requireConfirmation,
                )
            } else {
                null
            },
        )
    }

    private suspend fun disableWeakBiometricProtector() {
        keyReadWriteRepository
            .update { latest -> latest?.copy(weakBiometric = null) }
            .crashlyticsTap()
            .attempt()
            .bind()
        biometricKeyRepository.deleteWeak()
            .crashlyticsTap()
            .attempt()
            .bind()
    }

    /**
     * One more failed weak-biometric prompt. At the limit the protector
     * is deleted, so face unlock stays off until re-enrolled after a
     * master password unlock. Cancelled prompts never reach here.
     */
    private suspend fun recordWeakBiometricFailure(protector: FingerprintWeakBiometric) {
        var exhausted = false
        keyReadWriteRepository
            .update { latest ->
                val current = latest?.weakBiometric
                when {
                    latest == null || current == null ||
                        current.wrappedMasterKey !=
                        protector.wrappedMasterKey -> latest

                    current.failedAttempts + 1 >=
                        FingerprintWeakBiometric.MAX_FAILED_ATTEMPTS -> {
                        exhausted = true
                        latest.copy(weakBiometric = null)
                    }

                    else -> latest.copy(
                        weakBiometric = current.copy(
                            failedAttempts = current.failedAttempts + 1,
                        ),
                    )
                }
            }
            .crashlyticsTap()
            .attempt()
            .bind()
        if (exhausted) {
            biometricKeyRepository.deleteWeak()
                .crashlyticsTap()
                .attempt()
                .bind()
        }
    }

    private suspend fun createUnlockVaultState(
        tokens: Fingerprint,
        biometric: BiometricStatus,
        lockInfo: MasterSession.Empty.LockInfo?,
    ): VaultState {
        val availableBiometric = (biometric as? BiometricStatus.Available)
            ?.takeIf { it.strongAvailable && hasBiometricKey(tokens) }
        // Weak (Class 2) biometric, e.g. face unlock: opt-in protector.
        // Its prompt also accepts the fingerprint, so when enrolled it
        // becomes the biometric option; master password/PIN stay as
        // fallback either way.
        val weakProtector = tokens.weakBiometric?.takeIf {
            runCatching { it.validate(base64Service) }.isSuccess
        }
        val weakAvailable = (biometric as? BiometricStatus.Available)?.weakAvailable == true
        val useWeakBiometric = weakProtector != null && weakAvailable
        // Use this lock's fingerprint and verified biometrics, even if settings aren't being observed.
        val methods = unlockMethods(
            tokens = tokens,
            biometricSupported = availableBiometric != null || useWeakBiometric,
            yubiKey = yubiKeyUnlockAvailability,
            fido2 = fido2UnlockAvailability,
        )
        val yubiKey = tokens.yubiKey?.takeIf { methods.yubiKey.available }
        val pin = tokens.pin?.takeIf {
            runCatching { it.validate(base64Service) }.isSuccess
        }
        val fido2 = tokens.fido2?.takeIf { methods.fido2.available }
        return VaultState.Unlock(
            autoPrompt = desktopAutoUnlock?.prompt(methods, yubiKey?.slot)
                ?: VaultState.Unlock.AutoPrompt.Biometric,
            unlockWithMasterPassword = VaultState.Unlock.WithPassword(
                kdf = tokens.master.kdf,
                getCreateIo = { password ->
                    confirmLatestMasterKey(password)
                        // Try to unlock the vault using generated
                        // master key.
                        .map { it.key }
                        .flatMap(::unlock)
                        .flatTap {
                            writeLastPasswordUseTimestamp()
                        }
                        .dispatchOn(Dispatchers.Default)
                },
            ),
            unlockWithBiometric = if (availableBiometric != null || useWeakBiometric) {
                // Weak unlock has no CryptoObject cipher; the prompt is
                // a simple BIOMETRIC_WEAK verification and decryption
                // uses the stored wrapping key (PIN protector pattern).
                val getCipherForDecryption = if (useWeakBiometric) {
                    suspend {
                        Either.Left<Throwable>(
                            IllegalStateException("Weak biometric unlock has no cipher."),
                        )
                    }
                } else {
                    requireNotNull(availableBiometric).createCipher
                        .partially1(
                            BiometricPurpose.Decrypt(
                                DKey(requireNotNull(tokens.biometric).iv),
                            ),
                        )
                        // Handle key invalidation
                        .createCipherOrDisableBiometrics()
                        .let { block ->
                            suspend { Either.catch(block) }
                        }
                        .memoize()
                }
                val requireConfirmation = getBiometricRequireConfirmation()
                    .first()
                VaultState.Unlock.WithBiometric(
                    getCipher = getCipherForDecryption,
                    getCreateIo = {
                        val decryptIo = if (useWeakBiometric) {
                            ioEffect {
                                val protector = requireNotNull(weakProtector)
                                val wrappingKey = base64Service.decode(
                                    protector.wrappingKeyBase64,
                                )
                                val derived = cryptoGenerator.hkdf(
                                    seed = wrappingKey,
                                    salt = base64Service.decode(protector.hkdfSaltBase64),
                                    info = FingerprintWeakBiometric.HKDF_INFO
                                        .encodeToByteArray(),
                                    length = 64,
                                )
                                wrappingKey.fill(0)
                                try {
                                    cipherEncryptor.decode2(
                                        protector.wrappedMasterKey,
                                        SymmetricCryptoKey2(derived),
                                    ).data
                                } finally {
                                    derived.fill(0)
                                }
                            }
                        } else {
                            val cipherIo = ioEffect {
                                getCipherForDecryption()
                                    .getOrElse { e ->
                                        throw e
                                    }
                            }
                            decryptBiometricKeyUseCase(
                                cipherIo,
                                requireNotNull(tokens.biometric).encryptedMasterKey,
                            )
                        }
                        decryptIo
                            .map { masterKeyBytes ->
                                MasterKey(
                                    version = tokens.version,
                                    byteArray = masterKeyBytes,
                                )
                            }
                            .flatTap {
                                if (useWeakBiometric &&
                                    requireNotNull(weakProtector).failedAttempts > 0
                                ) {
                                    keyReadWriteRepository.update { latest ->
                                        val current = latest?.weakBiometric
                                        if (latest == null || current == null ||
                                            current.wrappedMasterKey !=
                                            weakProtector.wrappedMasterKey
                                        ) {
                                            latest
                                        } else {
                                            latest.copy(
                                                weakBiometric = current.copy(failedAttempts = 0),
                                            )
                                        }
                                    }.attempt()
                                } else {
                                    ioEffect { }
                                }
                            }
                            .handleErrorWith { e ->
                                val newException = BiometricKeyDecryptException(e)
                                ioRaise(newException)
                            }
                            // Try to unlock the vault using decrypted
                            // master key.
                            .flatMap(::unlock)
                            .dispatchOn(Dispatchers.Default)
                    },
                    getFailureIo = { exception ->
                        ioRaise<Unit>(exception)
                            .handleErrorTap(
                                predicate = {
                                    exception.code == BiometricAuthException.ERROR_KEY_INVALIDATED
                                },
                            ) {
                                if (useWeakBiometric) {
                                    disableWeakBiometricProtector()
                                } else {
                                    // The saved binding can never succeed again, so remove
                                    // the biometric unlock without failing the caller.
                                    disableBiometric()
                                        .crashlyticsTap()
                                        .attempt()
                                        .bind()
                                }
                            }
                            .handleErrorTap(
                                predicate = {
                                    useWeakBiometric &&
                                        exception.code != BiometricAuthException.ERROR_KEY_INVALIDATED
                                },
                            ) {
                                recordWeakBiometricFailure(requireNotNull(weakProtector))
                            }
                    },
                    requireConfirmation = requireConfirmation,
                    weak = useWeakBiometric,
                )
            } else {
                null
            },
            unlockWithYubiKey = yubiKey?.let { protector ->
                VaultState.Unlock.WithYubiKey(
                    slot = protector.slot,
                    challenge = protector.challenge,
                    getCreateIo = { response ->
                        decryptYubiKeyMasterKey(
                            tokens = tokens,
                            response = response,
                        )
                            .flatMap(::unlock)
                            .dispatchOn(Dispatchers.Default)
                    },
                )
            },
            unlockWithFido2 = fido2?.let { protector ->
                VaultState.Unlock.WithFido2(
                    getRequest = {
                        com.mahdiwafy.keyvault.util.fido2.Fido2Operation.Derive(
                            base64Service.decode(protector.credentialId),
                            base64Service.decode(protector.salt),
                            cryptoGenerator.seed(FIDO2_INPUT_LENGTH),
                        )
                    },
                    getCreateIo = { secret ->
                        ioEffect { fido2UnlockService.decrypt(tokens, secret) }
                            .flatMap(::unlock)
                            .dispatchOn(Dispatchers.Default)
                    },
                )
            },
            unlockWithPin = pin?.let { protector ->
                VaultState.Unlock.WithPin(
                    remainingAttempts =
                        FingerprintPin.MAX_FAILED_ATTEMPTS - protector.failedAttempts,
                    getCreateIo = { enteredPin ->
                        pinUnlockService.unlock(enteredPin)
                            .flatMap(::unlock)
                            .dispatchOn(Dispatchers.Default)
                    },
                )
            },
            lockInfo = lockInfo?.run {
                VaultState.Unlock.LockInfo(
                    type = type,
                    timestamp = timestamp,
                    reason = reason,
                )
            },
        )
    }

    /**
     * Confirms the [password] against the latest fingerprint, not the one the
     * unlock screen was created with: another process may have changed the
     * password since. A wrapped vault keeps its master key on a change, so the
     * outdated fingerprint would still accept the old password.
     */
    private fun confirmLatestMasterKey(
        password: String,
    ): IO<AuthResult> = ioEffect {
        val latestTokens = keyReadWriteRepository.get().first()
            ?: throw MasterPasswordChangedException()
        authConfirmMasterKeyUseCase(latestTokens.master)(MasterPassword.of(password))
            .bind()
    }

    private fun decryptYubiKeyMasterKey(
        tokens: Fingerprint,
        response: ByteArray,
    ): IO<MasterKey> = ioEffect {
        val protector = requireNotNull(tokens.yubiKey)
        val wrappingKey = cryptoGenerator.hkdf(
            seed = response,
            salt = protector.hkdfSalt,
            info = YUBIKEY_UNLOCK_HKDF_INFO.encodeToByteArray(),
            length = 64,
        )
        val plainBytes = cipherEncryptor.decode2(
            cipher = protector.encryptedMasterKey,
            symmetricCryptoKey = SymmetricCryptoKey2(wrappingKey),
        ).data
        MasterKey(
            version = tokens.version,
            byteArray = plainBytes,
        )
    }.handleErrorWith { e ->
        ioRaise(YubiKeyUnlockDecryptException(e))
    }

    private suspend fun createMainVaultState(
        tokens: Fingerprint,
        masterKey: MasterKey,
        session: VaultSession,
    ): VaultState {
        val databaseManager = vaultDatabaseSessionAccess.get(session) ?: return VaultState.Loading
        // Includes biometric unlock and a restored session.
        changeMasterPasswordMutex.withLock { nativeChange.recover(databaseManager) }
        val changePassword = VaultState.Main.ChangePassword(
            key = tokens.master,
            kdf = tokens.master.kdf,
            withMasterPassword = VaultState.Main.ChangePassword.WithPassword(
                getCreateIo = { currentPassword, change ->
                    changeMasterPassword(
                        databaseManager = databaseManager,
                        tokens = tokens,
                        masterKey = masterKey,
                        currentPassword = currentPassword,
                        change = change,
                    )
                },
            ),
        )
        return VaultState.Main(
            masterKey = masterKey,
            changePassword = changePassword,
            session = session,
        )
    }

    /**
     * Applies the [change] to the vault that [currentPassword] opens: a new master
     * password or a new key derivation.
     *
     * The master key of the open vault is wrapped under the new password or key
     * derivation, see [FingerprintPassword.Wrapped]. The master key stays the same, so
     * the database, the session and the biometric, YubiKey and FIDO2 unlock stay as
     * they are. A vault of the derived format moves to the wrapped one this way.
     *
     * The changes run one at a time. A change that starts from an outdated fingerprint
     * [tokens] fails with [MasterPasswordChangedException]: its current password belongs
     * to another fingerprint.
     *
     * @param masterKey the master key of the open vault.
     * @param change a new password keeps the current key derivation, or moves a legacy
     *   or unknown one to [MasterKdf.Argon2id.DEFAULT]. A new key derivation keeps the
     *   current password.
     */
    private fun changeMasterPassword(
        databaseManager: VaultDatabaseManager,
        tokens: Fingerprint,
        masterKey: MasterKey,
        currentPassword: String,
        change: VaultState.Main.ChangePassword.Change,
    ): IO<VaultState.Main.ChangePassword.Report> = ioEffect {
        changeMasterPasswordMutex.withLock {
            // Another change could have replaced the fingerprint
            // while this one was waiting for its turn.
            val latestTokens = keyReadWriteRepository.get().first()
            if (latestTokens?.master != tokens.master) {
                throw MasterPasswordChangedException()
            }

            val (newPassword, newKdf) = when (change) {
                is VaultState.Main.ChangePassword.Change.Password ->
                    change.newPassword to (tokens.master.kdf as? MasterKdf.Argon2id ?: MasterKdf.Argon2id.DEFAULT)

                is VaultState.Main.ChangePassword.Change.Kdf ->
                    currentPassword to change.kdf
            }
            verifyPassword(
                master = tokens.master,
                masterKey = masterKey,
                password = currentPassword,
            )
            nativeChange.resolveBeforeChange(databaseManager, tokens.master)
            val newMaster = MasterPassword.of(newPassword).let { password ->
                password.byteArray.useAndClear {
                    rewrapMasterKeyUseCase(masterKey, password, newKdf).bind()
                }
            }
            // The key derivations are slow: re-seal the authority keys, and wrap
            // the native accounts' seeds again, in memory first. They use their own
            // key derivation, so a new key derivation of the vault alone leaves them
            // as they are.
            val passwordChanged = change is VaultState.Main.ChangePassword.Change.Password
            val prepared = if (passwordChanged) {
                authorityResealer.prepare(databaseManager, currentPassword, newPassword)
            } else {
                null
            }
            val nativePrepared = if (passwordChanged) {
                nativeAccountRewrapper.prepare(databaseManager, currentPassword, newPassword)
            } else {
                null
            }
            val (notResealed, notRewrapped) = withContext(NonCancellable) {
                val count = nativeChange.replace(databaseManager, tokens.master, newMaster, nativePrepared)
                if (passwordChanged) {
                    // The PIN wraps the same master key under a much
                    // weaker secret; a password change (often a response
                    // to compromise) must retire it. It can be set again
                    // from settings. A key-derivation-only change keeps it.
                    keyReadWriteRepository
                        .update { latest -> latest?.copy(pin = null, weakBiometric = null) }
                        .bind()
                }
                commitReseals(databaseManager, prepared) to count
            }
            writeLastPasswordUseTimestamp().bind()
            VaultState.Main.ChangePassword.Report(
                authoritiesNotResealed = notResealed,
                nativeAccountsNotRewrapped = notRewrapped.stale,
                nativeCleanupPending = notRewrapped.cleanupPending,
            )
        }
    }
        .handleErrorTap {
            it.printStackTrace()
        }
        .dispatchOn(Dispatchers.Default)

    /**
     * Writes the [prepared] re-seals of the authority keys, and returns how many
     * linked device groups stay sealed under another password.
     */
    private suspend fun commitReseals(
        databaseManager: VaultDatabaseManager,
        prepared: KeyVaultAuthorityReseals?,
    ): Int {
        if (prepared == null) return 0
        val skipped = authorityResealer.commit(databaseManager, prepared.reseals) { e ->
            logWarning("Failed to write the re-sealed authority key of a linked device: ${e.message}")
        }
        val notResealed = prepared.stale.size + skipped.size
        if (notResealed > 0) {
            logWarning(
                "The authority keys of $notResealed linked device groups stay sealed " +
                    "under another password: ${prepared.stale.size} did not open, ${skipped.size} changed.",
            )
        }
        return notResealed
    }

    private fun logWarning(message: String) {
        logRepository.post(TAG, message, level = LogLevel.WARNING)
    }

    /**
     * Verifies that the [password] opens the [master], and that the [master]
     * holds the [masterKey] of the open vault.
     *
     * @throws PasswordMismatchException if the password is wrong.
     */
    private suspend fun verifyPassword(
        master: FingerprintPassword,
        masterKey: MasterKey,
        password: String,
    ) {
        val masterPassword = MasterPassword.of(password)
        masterPassword.byteArray.useAndClear {
            when (master) {
                // Only the hash stage runs: the derived format checks the
                // password with the hash, not with the master key.
                is FingerprintPassword.Derived -> generateMasterHashUseCase
                    .verifyPassword(master, masterPassword)
                    .bind()

                is FingerprintPassword.Wrapped -> authConfirmMasterKeyUseCase(master)(masterPassword)
                    .bind()
                    .key.byteArray
                    .useAndClear { key ->
                        // The fingerprint must wrap the key of the open database.
                        if (!key.constantTimeEquals(masterKey.byteArray)) {
                            throw MasterPasswordChangedException()
                        }
                    }
            }
        }
    }

    /**
     * `true` if there is a saved biometric binding and the platform
     * still holds the key that protects it.
     */
    private val hasBiometricKey: suspend (Fingerprint) -> Boolean = { tokens ->
        if (tokens.biometric == null) {
            false
        } else {
            // If the check itself fails, keep the option and let the
            // unlock attempt report the actual problem.
            biometricKeyRepository.exists()
                .attempt()
                .bind()
                .getOrElse { true }
        }
    }

    /**
     * Re-creates the platform key behind the saved biometric binding
     * when the platform has lost it: Linux keeps the key in memory only
     * and drops it when the app exits. Runs whenever the vault is open,
     * so the master key is already available and no prompt is needed.
     * Never fails.
     */
    private fun rearmBiometricIfNeeded(
        tokens: Fingerprint,
        biometric: BiometricStatus,
        masterKey: MasterKey,
    ): IO<Unit> = ioEffect {
        if (tokens.biometric == null || biometric !is BiometricStatus.Available) {
            return@ioEffect
        }
        val rearmed = rearmBiometricBinding(
            tokens = tokens,
            masterKey = masterKey,
            biometric = biometric,
            biometricKeyRepository = biometricKeyRepository,
            keyReadWriteRepository = keyReadWriteRepository,
            biometricKeyEncryptUseCase = biometricKeyEncryptUseCase,
        )
        if (rearmed) {
            logRepository.post(TAG, "Re-created the biometric unlock key.", level = LogLevel.INFO)
        }
    }
        .crashlyticsTap()
        .attempt()
        .map { }

    private fun (suspend () -> LeBiometricCipher).createCipherOrDisableBiometrics(
        weak: Boolean = false,
    ) = this
        .let { createCipher ->
            // Lambda.
            suspend {
                try {
                    createCipher()
                } catch (e: BiometricBindingException) {
                    // The binding is already unusable, so remove that
                    // biometric unlock without failing the caller. A weak
                    // key invalidation must not remove the strong one.
                    if (weak) {
                        disableWeakBiometricProtector()
                    } else {
                        disableBiometric()
                            .crashlyticsTap()
                            .attempt()
                            .bind()
                    }
                    throw e
                }
            }
        }

    /**
     * Save the current vault tokens to the persistent
     * storage.
     */
    private fun create(
        result: AuthResult,
        biometricTokens: FingerprintBiometric? = null,
    ): IO<Unit> {
        val token = Fingerprint(
            master = result.token,
            biometric = biometricTokens,
        )
        return keyReadWriteRepository.put(token)
            .flatMap {
                unlock(
                    masterKey = result.key,
                )
            }
    }

    private fun unlock(
        masterKey: MasterKey,
    ): IO<Unit> = ioEffect {
        val session = sessionFactory.createAuthenticated(masterKey)
        putVaultSession(
            MasterSession.Key(
                masterKey = masterKey,
                session = session,
                origin = MasterSession.Key.Authenticated,
                createdAt = Clock.System.now(),
            ),
        ).bind()
    }

    private fun writeLastPasswordUseTimestamp(): IO<Unit> = sessionMetadataReadWriteRepository
        .setLastPasswordUseTimestamp(instant = Clock.System.now())
}
