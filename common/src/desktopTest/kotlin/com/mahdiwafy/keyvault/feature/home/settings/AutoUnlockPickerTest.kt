@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.mahdiwafy.keyvault.feature.home.settings

import com.mahdiwafy.keyvault.common.model.AutoUnlockMethod
import com.mahdiwafy.keyvault.common.model.AutoUnlockSettings
import com.mahdiwafy.keyvault.common.model.BiometricStatus
import com.mahdiwafy.keyvault.common.model.Fingerprint
import com.mahdiwafy.keyvault.common.model.FingerprintBiometric
import com.mahdiwafy.keyvault.common.model.FingerprintFido2
import com.mahdiwafy.keyvault.common.model.FingerprintPassword
import com.mahdiwafy.keyvault.common.model.MasterKdf
import com.mahdiwafy.keyvault.common.model.MasterPasswordSalt
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.service.settings.impl.SettingsRepositoryImpl
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadRepository
import com.mahdiwafy.keyvault.common.usecase.BiometricStatusUseCase
import com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.GetUnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.YubiKeyUnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.impl.GetUnlockAvailabilityImpl
import com.mahdiwafy.keyvault.feature.home.settings.component.settingAutoUnlockFallbackProvider
import com.mahdiwafy.keyvault.feature.home.settings.component.settingAutoUnlockMethodProvider
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_auto_unlock_fallback_title
import com.mahdiwafy.keyvault.ui.clickText
import com.mahdiwafy.keyvault.ui.withScene
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.koin.core.Koin
import org.koin.core.qualifier.named
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AutoUnlockPickerTest {
    @Test
    fun switchAppearsForTheKeyAndKeepsItsValueAcrossMethodChanges() = runBlocking {
        val settings = SettingsRepositoryImpl(JsonKeyValueStore(), Json, Base64ServiceImpl())
        val koin = Koin()
        koin.loadModules(listOf(module {
            single<SettingsReadWriteRepository> { settings }
            single { LeContext() }
            single<WindowCoroutineScope> {
                object : WindowCoroutineScope {
                    override val coroutineContext = Dispatchers.Unconfined
                }
            }
            single<GetUnlockAvailability> {
                GetUnlockAvailabilityImpl(settings, get(), get(), YubiKeyUnlockAvailability { true }, get(), get())
            }
            single<Fido2UnlockAvailability> { Fido2UnlockAvailability { true } }
            single<BiometricStatusUseCase> {
                object : BiometricStatusUseCase {
                    override fun invoke() = flowOf(BiometricStatus.Available { error("unexpected authentication") })
                }
            }
            single<FingerprintReadRepository> {
                object : FingerprintReadRepository {
                    override fun get() = flowOf(
                        Fingerprint(
                            master = FingerprintPassword.Wrapped(
                                MasterKdf.Pbkdf2Legacy, MasterPasswordSalt(byteArrayOf()), byteArrayOf(),
                            ),
                            biometric = FingerprintBiometric(byteArrayOf(), byteArrayOf()),
                            fido2 = FingerprintFido2("", "", "", ""),
                        ),
                    )
                }
            }
        }))
        try {
            val scope = koin.createScope("test", named<AutoUnlockPickerTest>())
            val picker = settingAutoUnlockMethodProvider(scope)
            val fallback = settingAutoUnlockFallbackProvider(scope)
            suspend fun select(method: AutoUnlockMethod) {
                withPicker(assertNotNull(picker.first())) { components ->
                    val action = components.actions.single { it.id == "settings.autoUnlockMethod.${method.key}" }
                    assertNotNull(action.onClick).invoke()
                }
            }
            assertNull(fallback.first())
            select(AutoUnlockMethod.Fido2)
            val toggle = assertNotNull(fallback.first())
            val title = textResource(Res.string.pref_item_auto_unlock_fallback_title, LeContext())
            withScene(toggle.content) { clickText(title) }
            select(AutoUnlockMethod.None)
            assertNull(fallback.first())
            assertEquals(AutoUnlockSettings(AutoUnlockMethod.None, false), settings.getAutoUnlockSettings().first())
            select(AutoUnlockMethod.Fido2)
            assertNotNull(fallback.first())
            assertEquals(AutoUnlockSettings(AutoUnlockMethod.Fido2, false), settings.getAutoUnlockSettings().first())
        } finally {
            koin.close()
        }
    }
}
