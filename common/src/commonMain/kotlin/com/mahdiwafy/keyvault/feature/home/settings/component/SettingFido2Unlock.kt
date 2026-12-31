package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.vault.FingerprintReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.Fido2UnlockAvailability
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.impl.Fido2UnlockService
import com.mahdiwafy.keyvault.feature.fido2.Fido2PromptEffect
import com.mahdiwafy.keyvault.feature.fido2.Fido2PromptHost
import com.mahdiwafy.keyvault.feature.fido2.asFido2AppException
import com.mahdiwafy.keyvault.feature.home.settings.KgSwitch
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.loading.getErrorReadableMessage
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LocalLeContext
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

@Suppress("TooGenericExceptionCaught") // Display readable enrollment errors at the UI boundary.
fun settingFido2UnlockProvider(koinScope: Scope): SettingComponent {
    if (!koinScope.get<Fido2UnlockAvailability>().isSupported() || CurrentPlatform.hasWatch())
        return flowOf(null)
    val service = koinScope.get<Fido2UnlockService>()
    val showMessage = koinScope.get<ShowMessage>()
    return combine(
        koinScope.get<FingerprintReadWriteRepository>().get(),
        koinScope.get<GetVaultSession>()(),
    ) { tokens, session ->
        if (tokens == null || session !is MasterSession.Key) return@combine null
        SettingIi(
            platformClasses = listOf(Platform.Mobile.Android::class, Platform.Desktop::class)
        ) {
            val host = remember { Fido2PromptHost() }
            val scope = rememberCoroutineScope()
            val context = LocalLeContext
            var busy by remember { mutableStateOf(false) }
            LocalSettingPaneComponents.current.KgSwitch(
                icon = Icons.Outlined.Key,
                title = stringResource(Res.string.fido2_unlock_title),
                text = stringResource(Res.string.fido2_unlock_description),
                checked = tokens.fido2 != null,
                onCheckedChange =
                    if (busy) null
                    else
                        { enabled ->
                            busy = true
                            scope.launch {
                                try {
                                    (if (enabled) service.enroll(host::execute)
                                        else service.disable())
                                        .bind()
                                } catch (error: CancellationException) {
                                    throw error
                                } catch (error: Exception) {
                                    val readable =
                                        getErrorReadableMessage(
                                            error.asFido2AppException(),
                                            TranslatorScope.of(context),
                                        )
                                    showMessage.copy(
                                        ToastMessage(
                                            type = ToastMessage.Type.ERROR,
                                            title = readable.title,
                                            text = readable.text,
                                        )
                                    )
                                } finally {
                                    busy = false
                                }
                            }
                        },
            )
            Fido2PromptEffect(host.events)
        }
    }
}
