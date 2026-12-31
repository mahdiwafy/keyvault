package com.mahdiwafy.keyvault.feature.androidipc

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegisteredApp
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.util.UniqueKeyBuilder
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.connected_crypto_apps_revoke_message
import com.mahdiwafy.keyvault.res.connected_crypto_apps_revoke_title
import com.mahdiwafy.keyvault.res.connected_crypto_apps_unknown
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlin.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun produceConnectedCryptoAppsState(): Loadable<ConnectedCryptoAppsState> =
    with(currentKoinScope()) {
        produceConnectedCryptoAppsState(
            registrations = get(),
            dateFormatter = get(),
            confirmationRouteFactory = get(),
        )
    }

@Composable
fun produceConnectedCryptoAppsState(
    registrations: AndroidIpcRegistrationService,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<ConnectedCryptoAppsState> = produceScreenState(
    key = "connected_apps",
    initial = Loadable.Loading,
    args = arrayOf(
        registrations,
        dateFormatter,
        confirmationRouteFactory,
    ),
) {
    connectedCryptoAppsStateProducer(
        registrations = registrations,
        dateFormatter = dateFormatter,
        confirmationRouteFactory = confirmationRouteFactory,
    )
}

suspend fun RememberStateFlowScope.connectedCryptoAppsStateProducer(
    registrations: AndroidIpcRegistrationService,
    dateFormatter: DateFormatter,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Flow<Loadable<ConnectedCryptoAppsState>> {
    suspend fun promptRevoke(app: AndroidIpcRegisteredApp) {
        val title = translate(
            Res.string.connected_crypto_apps_revoke_title,
            app.appLabel,
        )
        val message = translate(
            Res.string.connected_crypto_apps_revoke_message,
        )

        val intent = createConfirmationDialogIntent(
            confirmationRouteFactory = confirmationRouteFactory,
            icon = icon(Icons.Outlined.Delete),
            title = title,
            message = message,
        ) {
            registrations.revoke(app.packageName)
                .launchIn(appScope)
        }
        navigate(intent)
    }

    return registrations.registrations().map { apps ->
        val keyBuilder = UniqueKeyBuilder()
        val stateApps = apps.map { app ->
            val registeredAt = app.registeredAtEpochMilliseconds
                .asDisplayInstant(dateFormatter) {
                    translate(Res.string.connected_crypto_apps_unknown)
                }
            val lastUsedAt = app.lastUsedAtEpochMilliseconds
                .asDisplayInstant(dateFormatter) {
                    translate(Res.string.connected_crypto_apps_unknown)
                }
            ConnectedCryptoAppsState.App(
                key = keyBuilder.build(app.packageName),
                packageName = app.packageName,
                label = app.appLabel,
                signer = app.certificateDigests.joinToString(),
                registeredAt = registeredAt,
                lastUsedAt = lastUsedAt,
                installed = app.installed,
                signerMismatch = app.signerMismatch,
                onRevoke = onClick {
                    promptRevoke(app)
                },
            )
        }.mapListShape()
        ConnectedCryptoAppsState(
            apps = stateApps,
        ).let { state ->
            Loadable.Ok(state)
        }
    }
}

private suspend fun Long.asDisplayInstant(
    dateFormatter: DateFormatter,
    unknown: suspend () -> String,
): String = runCatching {
    Instant.fromEpochMilliseconds(this)
        .let(dateFormatter::formatDateTime)
}.getOrElse {
    unknown()
}
