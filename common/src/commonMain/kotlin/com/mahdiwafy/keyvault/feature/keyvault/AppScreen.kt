package com.mahdiwafy.keyvault.feature.keyvault

import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.usecase.UnlockUseCase
import com.mahdiwafy.keyvault.di.VaultSessionContent
import com.mahdiwafy.keyvault.feature.keyvault.main.MainRoute
import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute
import com.mahdiwafy.keyvault.feature.keyvault.setup.PendingFirstLogin
import com.mahdiwafy.keyvault.feature.keyvault.setup.SetupRoute
import com.mahdiwafy.keyvault.feature.keyvault.unlock.UnlockRoute
import com.mahdiwafy.keyvault.feature.loading.LoadingScreen
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationHost
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationStore
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.platform.leIme
import com.mahdiwafy.keyvault.platform.leNavigationBars
import com.mahdiwafy.keyvault.platform.lifecycle.LocalLifecycleStateFlow
import com.mahdiwafy.keyvault.platform.lifecycle.flowWithLifecycle
import com.mahdiwafy.keyvault.ui.ToastMessageHost
import com.mahdiwafy.keyvault.ui.theme.Dimen
import kotlin.time.Instant
import org.koin.compose.koinInject

val LocalAuthScreen = staticCompositionLocalOf {
    AuthScreen(
        reason = null,
    )
}

data class AuthScreen(
    val reason: TextHolder?,
    val style: Style = Style.FULL_SCREEN,
    val onCancel: (() -> Unit)? = null,
    val expiresAt: Instant? = null,
) {
    enum class Style {
        FULL_SCREEN,
        DIALOG,
    }
}

@Composable
fun AppScreen() {
    ManualAppScreen { vaultState ->
        val updatedNavStore by rememberUpdatedState(LocalNavigationStore.current)
        val updatedNavHost by rememberUpdatedState(LocalNavigationHost.current)

        val vaultStateClassIsMain = vaultState is VaultState.Main
        remember(vaultStateClassIsMain) {
            if (vaultStateClassIsMain) {
                return@remember
            }

            updatedNavHost.saveRouters(
                store = updatedNavStore,
            )
        }

        when (vaultState) {
            is VaultState.Create -> ManualAppScreenOnCreate(vaultState)
            is VaultState.Unlock -> ManualAppScreenOnUnlock(vaultState)
            is VaultState.Loading -> ManualAppScreenOnLoading(vaultState)
            is VaultState.Main -> ManualAppScreenOnMain(vaultState)
        }
    }
}

//
// Internals
//

@Composable
fun ManualAppScreenOnCreate(
    state: VaultState.Create,
) {
    val route = remember(state) {
        SetupRoute(
            createVaultWithMasterPassword = state.createWithMasterPassword,
            createVaultWithMasterPasswordAndBiometric = state.createWithMasterPasswordAndBiometric,
        )
    }
    NavigationNode(
        id = "setup",
        route = route,
    )
}

@Composable
fun ManualAppScreenOnUnlock(
    state: VaultState.Unlock,
) {
    val route = remember(state) {
        UnlockRoute(
            unlockVaultByMasterPassword = state.unlockWithMasterPassword,
            unlockVaultByBiometric = state.unlockWithBiometric,
            unlockVaultByYubiKey = state.unlockWithYubiKey,
            unlockVaultByFido2 = state.unlockWithFido2,
            autoPrompt = state.autoPrompt,
            lockInfo = state.lockInfo,
        )
    }
    NavigationNode(
        id = "unlock",
        route = route,
    )
}

@Composable
fun ManualAppScreenOnLoading(
    state: VaultState.Loading,
) = ManualAppScreenOnLoading()

@Composable
fun ManualAppScreenOnLoading() {
    LoadingScreen()
}

@Composable
fun ManualAppScreenOnMain(
    state: VaultState.Main,
) {
    // First-run sign-in: the local vault was just created from the
    // Bitwarden/Vaultwarden form, so continue straight into login.
    val controller = LocalNavigationController.current
    LaunchedEffect(state.session.id) {
        val pending = PendingFirstLogin.consume()
        if (pending != null) {
            val route = registerRouteResultReceiver(BitwardenLoginRoute(pending)) {
                controller.queue(NavigationIntent.Pop)
            }
            controller.queue(NavigationIntent.NavigateToRoute(route))
        }
    }
    // Provide the active vault dependencies to all of the
    // sub screens of this composable.
    VaultSessionContent(state.session) {
        NavigationNode(
            id = "main",
            route = MainRoute,
        )
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ManualAppScreen(
    toastHost: @Composable BoxScope.() -> Unit = {
        val insets = WindowInsets.leNavigationBars
            .union(WindowInsets.leIme)
            .asPaddingValues()
        ToastMessageHost(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(insets)
                .widthIn(max = 300.dp),
        )
    },
    content: @Composable BoxScope.(VaultState) -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize(),
    ) {
        var appState by remember {
            mutableStateOf<VaultState>(VaultState.Loading)
        }

        val appViewModel = koinInject<UnlockUseCase>()
        val lifecycleFlow = LocalLifecycleStateFlow
        LaunchedEffect(appViewModel, lifecycleFlow) {
            appViewModel()
                .flowWithLifecycle(lifecycleFlow)
                .collect { state ->
                    if (state != appState) {
                        appState = state
                    }
                }
        }

        val transition = updateTransition(appState)
        transition.Crossfade(
            modifier = Modifier,
            animationSpec = tween(),
            contentKey = { it::class },
        ) { state ->
            content(state)
        }

        toastHost()
    }
}
