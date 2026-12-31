package com.mahdiwafy.keyvault.feature.home.vault.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.KeyVaultLoadingIndicator
import com.mahdiwafy.keyvault.ui.icons.ShapedIconSize
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.wizard.WizardScaffold
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/** A null step shows the wizard spinner alone. */
@Composable
internal fun <T : Any> ShareStatusPage(
    title: StringResource,
    step: T?,
    bottomBar: @Composable () -> Unit,
    content: @Composable ColumnScope.(T) -> Unit,
) {
    WizardScaffold(
        listVerticalArrangement = Arrangement.Center,
        title = stringResource(title),
        step = step,
        navigationIcon = { NavigationIcon() },
        bottomBar = bottomBar,
        content = content,
    )
}

@Composable
internal fun ShareOutcomeStatus(
    title: StringResource,
    outcome: ShareOutcome,
    detail: String? = null,
    content: @Composable () -> Unit = {},
) = ShareStatus(title, detail, icon = { ShareOutcomeIcon(outcome) }, content = content)

@Composable
internal fun ShareStatus(
    title: StringResource,
    detail: String? = null,
    icon: @Composable () -> Unit = { KeyVaultLoadingIndicator(modifier = Modifier.size(ShapedIconSize)) },
    content: @Composable () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens.textHorizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        icon()
        Text(
            text = stringResource(title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
        )
        if (detail != null) {
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        }
        content()
    }
}
