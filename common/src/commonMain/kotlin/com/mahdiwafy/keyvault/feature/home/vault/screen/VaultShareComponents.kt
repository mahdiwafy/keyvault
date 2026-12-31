package com.mahdiwafy.keyvault.feature.home.vault.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.LocalContentColor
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
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingCodeCountdown
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStage
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStagePhase
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingVerificationPanel
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.SasButtons
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.KeyVaultLoadingIndicator
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.StatusCard
import com.mahdiwafy.keyvault.ui.icons.ShapedIcon
import com.mahdiwafy.keyvault.ui.icons.ShapedIconSize
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.okContainer
import com.mahdiwafy.keyvault.ui.theme.onOkContainer
import com.mahdiwafy.keyvault.ui.theme.onWarningContainer
import com.mahdiwafy.keyvault.ui.theme.warningContainer
import com.mahdiwafy.keyvault.ui.wizard.WizardBottomBar
import com.mahdiwafy.keyvault.ui.wizard.WizardScaffold
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.seconds

// The sharing screens build on the pieces of the wizards, the pairing
// screens and the passkey sign-in: a step is a header, grouped rows and
// notes, with its action at the bottom.

/**
 * The digits to type on the computer, laid out as in the pairing: the
 * question, the digits left to right, then the way out and the way on.
 * Until the other side accepted the code, only the way out shows.
 */
@Composable
internal fun ShareVerification(
    title: StringResource,
    prompt: String,
    digits: String,
    seconds: Int = 0,
    confirm: (() -> Unit)?,
    cancel: () -> Unit,
) {
    WizardScaffold(
        title = stringResource(title),
        step = digits,
        navigationIcon = { NavigationIcon() },
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            PairingStage(PairingStagePhase.VERIFY)
        }
        PairingVerificationPanel(
            prompt = prompt,
            digits = digits,
            animate = false,
            details = {
                ShareCountdown(seconds)
                Text(
                    text = stringResource(Res.string.vault_share_password_safety_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = LocalContentColor.current.combineAlpha(MediumEmphasisAlpha),
                    textAlign = TextAlign.Center,
                )
            },
        ) {
            SasButtons(
                rejectText = if (confirm != null) Res.string.vault_share_cancel_button else Res.string.cancel,
                onReject = cancel,
                approveText = Res.string.vault_share_confirm_button,
                onApprove = confirm,
            )
        }
    }
}

/** The time left, as the pairing shows the time left of its code. Nothing once it is unknown. */
@Composable
internal fun ShareCountdown(
    seconds: Int,
    modifier: Modifier = Modifier,
) {
    if (seconds <= 0) return
    Box(modifier = modifier) {
        PairingCodeCountdown(
            remaining = seconds.seconds,
            label = Res.string.vault_share_time_remaining,
        )
    }
}

/** The title and the detail of a step, as a wizard header shows them. */
@Composable
internal fun ShareHeader(
    title: String,
    text: String?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.textHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            modifier = Modifier.semantics {
                heading()
                liveRegion = LiveRegionMode.Polite
            },
            style = MaterialTheme.typography.headlineSmall,
        )
        if (text != null) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A side note of a step, as the export notes. */
@Composable
internal fun ShareNote(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign? = null,
) {
    Text(
        text = text,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.textHorizontalPadding),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
    )
}

@Composable
internal fun ShareWarning(
    message: StringResource,
    vararg args: Any,
) {
    ShareWarning(stringResource(message, *args))
}

@Composable
internal fun ShareWarning(message: String) {
    FlatSimpleNote(type = SimpleNote.Type.WARNING, text = message)
}

/** A step that waits: the loading indicator of the status cards. */
@Composable
internal fun ShareLoading(
    title: String,
    text: String? = null,
) {
    StatusCard(
        icon = {
            KeyVaultLoadingIndicator(
                modifier = Modifier.size(ShapedIconSize),
                contained = true,
            )
        },
        title = title,
        text = text,
    )
}

internal enum class ShareOutcome { NEUTRAL, RECEIVED, UNCERTAIN, FAILED }

/** How a session ended, as the passkey sign-in tells its result. */
@Composable
internal fun ShareResult(
    title: StringResource,
    headline: StringResource,
    detail: StringResource? = null,
    outcome: ShareOutcome = ShareOutcome.NEUTRAL,
) {
    val controller = LocalNavigationController.current
    WizardScaffold(
        title = stringResource(title),
        step = outcome,
        navigationIcon = { NavigationIcon() },
        bottomBar = { WizardBottomBar(stringResource(Res.string.done), { controller.queue(NavigationIntent.Pop) }) },
    ) {
        StatusCard(
            icon = { ShareOutcomeIcon(it) },
            title = stringResource(headline),
            text = detail?.let { res -> stringResource(res) },
        )
    }
}

@Composable
internal fun ShareOutcomeIcon(outcome: ShareOutcome) {
    val colors = MaterialTheme.colorScheme
    val (icon, container, content) = when (outcome) {
        ShareOutcome.NEUTRAL -> Triple(Icons.Outlined.Info, colors.secondaryContainer, colors.onSecondaryContainer)

        ShareOutcome.RECEIVED -> Triple(Icons.Outlined.Check, colors.okContainer, colors.onOkContainer)

        ShareOutcome.UNCERTAIN -> Triple(
            Icons.Outlined.WarningAmber,
            colors.warningContainer,
            colors.onWarningContainer,
        )

        ShareOutcome.FAILED -> Triple(Icons.Outlined.ErrorOutline, colors.errorContainer, colors.onErrorContainer)
    }
    ShapedIcon(icon = icon, containerColor = container, contentColor = content)
}
