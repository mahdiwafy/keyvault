package com.mahdiwafy.keyvault.wear

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.material3.MaterialTheme
import com.mahdiwafy.keyvault.android.BaseApp
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.LocalWindowId
import com.mahdiwafy.keyvault.platform.WindowId
import com.mahdiwafy.keyvault.ui.AccessibilityDataProtectionEffect
import com.mahdiwafy.keyvault.ui.surface.LocalSurfaceColor
import com.mahdiwafy.keyvault.wear.locale.WearLocalizedActivity
import com.mahdiwafy.keyvault.wear.ui.WearKeyVaultTheme
import kotlin.getValue
import org.koin.compose.KoinIsolatedContext

abstract class WearCredentialProviderActivity : WearLocalizedActivity() {
    private val windowId = WindowId.create()

    val translatorScope by lazy {
        val context = LeContext(this)
        TranslatorScope.of(context)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AccessibilityDataProtectionEffect()
            KoinIsolatedContext((application as BaseApp).koinApplication) {
                WearKeyVaultTheme {
                    val containerColor = MaterialTheme.colorScheme.background
                    Box(
                        modifier = Modifier
                            .background(containerColor),
                    ) {
                        CompositionLocalProvider(
                            LocalWindowId provides windowId,
                            LocalSurfaceColor provides containerColor,
                        ) {
                            WearNavigationHost(
                                onBackPressedDispatcher = onBackPressedDispatcher,
                                scope = lifecycleScope,
                            ) {
                                val rootNodeId = remember {
                                    "CredentialProvider:${this@WearCredentialProviderActivity.javaClass.simpleName}"
                                }
                                NavigationNode(
                                    id = rootNodeId,
                                    route = rememberCredentialProviderRoute(),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun rememberCredentialProviderRoute(): Route = remember {
        object : Route {
            @Composable
            override fun Content() {
                this@WearCredentialProviderActivity.Content()
            }
        }
    }

    @Composable
    protected abstract fun Content()
}
