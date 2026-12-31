package com.mahdiwafy.keyvault.feature.secretscan

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.secretscan.SecretScanKind
import com.mahdiwafy.keyvault.feature.navigation.Route

/**
 * Finds plaintext files of the [kind] on disk and imports them into the
 * vault. Opened only where a
 * [com.mahdiwafy.keyvault.common.service.secretscan.PlaintextSecretScanner]
 * is bound.
 */
data class SecretScanRoute(
    val kind: SecretScanKind,
) : Route {
    @Composable
    override fun Content() {
        SecretScanScreen(
            kind = kind,
        )
    }
}
