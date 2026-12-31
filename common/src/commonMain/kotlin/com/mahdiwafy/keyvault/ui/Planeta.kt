package com.mahdiwafy.keyvault.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.ui.theme.isDark
import com.mahdiwafy.keyvault.util.planeta.Planeta
import com.mahdiwafy.keyvault.util.planeta.PlanetaOptions
import com.mahdiwafy.keyvault.util.planeta.PlanetaTheme

@Composable
fun FingerprintPlaneta(
    modifier: Modifier = Modifier,
    fingerprint: String,
) {
    val theme = if (MaterialTheme.colorScheme.isDark) {
        PlanetaTheme.Dark
    } else PlanetaTheme.Light
    Planeta(
        fingerprint = fingerprint,
        modifier = modifier,
        options = PlanetaOptions(
            theme = theme,
        ),
    )
}
