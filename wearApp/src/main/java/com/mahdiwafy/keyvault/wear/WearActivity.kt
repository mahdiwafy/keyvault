package com.mahdiwafy.keyvault.wear

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.lifecycleScope
import androidx.wear.compose.material3.MaterialTheme
import com.mahdiwafy.keyvault.android.BaseApp
import com.mahdiwafy.keyvault.copy.PermissionServiceAndroid
import com.mahdiwafy.keyvault.platform.LocalWindowId
import com.mahdiwafy.keyvault.platform.WindowId
import com.mahdiwafy.keyvault.ui.AccessibilityDataProtectionEffect
import com.mahdiwafy.keyvault.ui.surface.LocalSurfaceColor
import com.mahdiwafy.keyvault.wear.locale.WearLocalizedActivity
import com.mahdiwafy.keyvault.wear.ui.WearKeyVaultTheme
import kotlin.getValue
import org.koin.compose.KoinIsolatedContext

class WearActivity : WearLocalizedActivity() {
    private val windowId = WindowId.create()

    private val permissionService: PermissionServiceAndroid by lazy { koin.get() }

    override fun onResume() {
        super.onResume()
        permissionService.refresh()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray,
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        permissionService.refresh()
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
                            .background(containerColor)
                            .semantics {
                                // Allows to use testTag() for UiAutomator's resource-id.
                                // It can be enabled high in the compose hierarchy,
                                // so that it's enabled for the whole subtree
                                testTagsAsResourceId = true
                            },
                    ) {
                        CompositionLocalProvider(
                            LocalWindowId provides windowId,
                            LocalSurfaceColor provides containerColor,
                        ) {
                            WearNavigationHost(
                                onBackPressedDispatcher = onBackPressedDispatcher,
                                scope = lifecycleScope,
                            ) {
                                WearRoot()
                            }
                        }
                    }
                }
            }
        }
    }
}
