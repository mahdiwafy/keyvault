package com.mahdiwafy.keyvault.wear

import androidx.compose.animation.expandIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.AppMode
import com.mahdiwafy.keyvault.LocalAppMode
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.di.VaultSessionContent
import com.mahdiwafy.keyvault.feature.home.HomeLayout
import com.mahdiwafy.keyvault.feature.home.LocalHomeLayout
import com.mahdiwafy.keyvault.feature.keyvault.ManualAppScreen
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.platform.leIme
import com.mahdiwafy.keyvault.platform.leNavigationBars
import com.mahdiwafy.keyvault.ui.ToastMessage
import com.mahdiwafy.keyvault.ui.ToastMessageHost
import com.mahdiwafy.keyvault.wear.feature.WearCreateVaultScreen
import com.mahdiwafy.keyvault.wear.feature.WearLoadingScreen
import com.mahdiwafy.keyvault.wear.feature.WearUnlockVaultScreen
import com.mahdiwafy.keyvault.wear.feature.home.WearHomeRoute
import org.koin.core.scope.Scope

@Composable
fun WearRoot() {
    CompositionLocalProvider(
        LocalAppMode provides AppMode.Main,
        LocalHomeLayout provides HomeLayout.Vertical,
    ) {
        NavigationNode(
            id = "App:Main",
            route = WearAppRoute,
        )
    }
}

private object WearAppRoute : Route {
    @Composable
    override fun Content() {
        WearAppState()
    }
}

@Composable
private fun WearAppState() {
    ManualAppScreen(
        toastHost = {
            WearToastHost()
        },
    ) { state ->
        when (state) {
            is VaultState.Create -> WearCreateVaultScreen(state)
            is VaultState.Unlock -> WearUnlockVaultScreen(state)
            is VaultState.Main -> WearMainAppScreen(state)

            VaultState.Loading -> WearLoadingScreen()
        }
    }
}

@Composable
private fun WearMainAppScreen(
    state: VaultState.Main,
) {
    // Provide the session Scope to all the
    // sub screens of this composable.
    VaultSessionContent(state.session) {
        NavigationRouter(
            id = "home",
            initial = WearHomeRoute,
        ) { backStack ->
            NavigationNode(
                entries = backStack,
            )
        }
    }
}

@Composable
private fun BoxScope.WearToastHost() {
    val insets = WindowInsets.leNavigationBars
        .union(WindowInsets.leIme)
        .asPaddingValues()
    ToastMessageHost(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(insets)
            .widthIn(max = 300.dp),
        itemEnterTransition = fadeIn() +
                slideIn(initialOffset = { IntOffset(0, it.height) }) +
                expandIn(initialSize = { IntSize(it.width, 0) }),
        itemExitTransition = fadeOut() +
                slideOut(targetOffset = { IntOffset(0, it.height) }) +
                shrinkOut(targetSize = { IntSize(it.width, 0) }),
        item = { modifier, msg ->
            ToastMessage(
                modifier = modifier,
                contentPadding = PaddingValues(
                    start = 24.dp,
                    end = 24.dp,
                    bottom = 16.dp,
                ),
                model = msg,
            )
        },
        content = { modifier, items ->
            Column(
                modifier = modifier
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items.forEach { item ->
                    key(item.drawable.key) {
                        item.drawable.Content()
                    }
                }
            }
        },
    )
}
