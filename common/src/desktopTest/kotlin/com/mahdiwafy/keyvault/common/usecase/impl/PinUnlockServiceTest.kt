package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.exception.PinUnlockException
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.Fingerprint
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.FingerprintPin
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.model.MasterPasswordHash
import com.mahdiwafy.keyvault.common.model.MasterPasswordSalt
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.service.vault.testVaultSession
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.copy.Base64ServiceJvm
import com.mahdiwafy.keyvault.crypto.CipherEncryptorImpl
import com.mahdiwafy.keyvault.crypto.CryptoGeneratorJvm
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest

class PinUnlockServiceTest {
    @Test
    fun setPinRoundTripsAndDoesNotStorePin() = runTest {
        val fixture = Fixture()
        fixture.service.setPin("135790").bind()
        val tokens = assertNotNull(fixture.tokens.value)
        val protector = assertNotNull(tokens.pin)
        assertEquals(fixture.original.master, tokens.master)
        assertEquals(0, protector.failedAttempts)
        // The PIN itself appears nowhere in the stored protector.
        assertEquals(false, protector.toString().contains("135790"))
        assertContentEquals(
            fixture.key.byteArray,
            fixture.service.unlock("135790").bind().byteArray,
        )
    }

    @Test
    fun wrongPinsCountDownAndLockoutRemovesPin() = runTest {
        val fixture = Fixture()
        fixture.service.setPin("2468").bind()
        repeat(FingerprintPin.MAX_FAILED_ATTEMPTS - 1) { attempt ->
            val error = assertFailsWith<PinUnlockException> {
                fixture.service.unlock("9999").bind()
            }
            assertEquals(
                FingerprintPin.MAX_FAILED_ATTEMPTS - attempt - 1,
                error.remainingAttempts,
            )
            assertEquals(
                attempt + 1,
                fixture.tokens.value!!.pin!!.failedAttempts,
            )
        }
        val lockout = assertFailsWith<PinUnlockException> {
            fixture.service.unlock("9999").bind()
        }
        assertEquals(0, lockout.remainingAttempts)
        // Protector deleted: even the correct PIN no longer unlocks,
        // the master password is required and the PIN must be re-set.
        assertNull(fixture.tokens.value!!.pin)
        assertFailsWith<IllegalArgumentException> {
            fixture.service.unlock("2468").bind()
        }
    }

    @Test
    fun correctPinResetsFailedAttempts() = runTest {
        val fixture = Fixture()
        fixture.service.setPin("1122").bind()
        assertFailsWith<PinUnlockException> { fixture.service.unlock("3344").bind() }
        assertEquals(1, fixture.tokens.value!!.pin!!.failedAttempts)
        fixture.service.unlock("1122").bind()
        assertEquals(0, fixture.tokens.value!!.pin!!.failedAttempts)
    }

    @Test
    fun disableAndInvalidPins() = runTest {
        val fixture = Fixture()
        assertFailsWith<IllegalArgumentException> { fixture.service.setPin("123").bind() }
        assertFailsWith<IllegalArgumentException> { fixture.service.setPin("123456789").bind() }
        assertFailsWith<IllegalArgumentException> { fixture.service.setPin("12a4").bind() }
        assertNull(fixture.tokens.value!!.pin)
        fixture.service.setPin("4321").bind()
        assertNotNull(fixture.tokens.value!!.pin)
        fixture.service.disable().bind()
        assertNull(fixture.tokens.value!!.pin)
        assertEquals(fixture.original.master, fixture.tokens.value!!.master)
    }

    @Test
    fun setPinRequiresLiveSession() = runTest {
        val fixture = Fixture()
        fixture.sessions.value = MasterSession.Empty()
        assertFailsWith<IllegalArgumentException> { fixture.service.setPin("1234").bind() }
        assertNull(fixture.tokens.value!!.pin)
    }

    private class Fixture {
        val key = MasterKey(MasterKdfVersion.V1, ByteArray(32) { 3 })
        val original =
            Fingerprint(
                FingerprintPassword.Derived(
                    MasterKdf.Argon2id.V1,
                    MasterPasswordHash(MasterKdf.Argon2id.V1, byteArrayOf(1)),
                    MasterPasswordSalt(byteArrayOf(2)),
                ),
                biometric = null,
                yubiKey = null,
            )
        val tokens = MutableStateFlow<Fingerprint?>(original)
        val sessions =
            MutableStateFlow<MasterSession>(
                MasterSession.Key(
                    key,
                    testVaultSession(),
                    MasterSession.Key.Authenticated,
                    Clock.System.now(),
                )
            )
        private val crypto = CryptoGeneratorJvm()
        private val base64 = Base64ServiceJvm()
        val service =
            PinUnlockService(
                object : FingerprintReadWriteRepository {
                    override fun update(transform: (Fingerprint?) -> Fingerprint?) = ioEffect {
                        tokens.value = transform(tokens.value)
                    }

                    override fun get() = tokens

                    override fun put(key: Fingerprint?) = ioEffect { tokens.value = key }
                },
                object : GetVaultSession {
                    override val valueOrNull
                        get() = sessions.value

                    override fun invoke() = sessions
                },
                crypto,
                CipherEncryptorImpl(crypto, base64),
                base64,
            )
    }
}
