package com.mahdiwafy.keyvault.android.autofillkeyboard

import android.view.Window
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mahdiwafy.keyvault.ui.AccessibilityDataProtectionEffect
import com.mahdiwafy.keyvault.ui.theme.GlobalExpressive
import com.mahdiwafy.keyvault.ui.theme.KeyVaultTheme
import com.mahdiwafy.keyvault.ui.theme.LocalExpressive
import com.mahdiwafy.keyvault.ui.theme.LocalSystemUiWindow
import org.koin.compose.KoinIsolatedContext
import org.koin.core.KoinApplication

/**
 * The keyboard's content, themed as the app's activities are. The
 * navigation bar's buttons of the [window] follow the theme.
 */
@Composable
internal fun AutofillKeyboardHost(
    koinApplication: KoinApplication,
    controller: AutofillKeyboardController,
    window: Window?,
) {
    AccessibilityDataProtectionEffect()
    KoinIsolatedContext(koinApplication) {
        CompositionLocalProvider(
            LocalSystemUiWindow provides window,
        ) {
            KeyVaultTheme {
                CompositionLocalProvider(
                    LocalExpressive provides GlobalExpressive.current,
                ) {
                    // A tone above the containers that many apps use for
                    // their background, so the panel stands apart from them.
                    Surface(
                        modifier = Modifier
                            .semantics {
                                // UiAutomator sees the panel's test tags as
                                // resource ids, as in the app's activities.
                                testTagsAsResourceId = true
                            },
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        val snapshot by controller.snapshot.collectAsStateWithLifecycle()
                        AutofillKeyboardScreen(
                            state = snapshot.state,
                            visuals = snapshot.visuals,
                            fieldPreviews = snapshot.fieldPreviews,
                            onKey = controller::onKey,
                        )
                    }
                }
            }
        }
    }
}
