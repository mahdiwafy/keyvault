package com.mahdiwafy.keyvault.feature.auth.keyvault

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingDoneActions
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStepContent
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ScaffoldColumn
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonText
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior

/**
 * The pairing screen: the pairing in the way the user picked, then that the devices
 * are linked.
 *
 * @param addAnotherTitle pairs with one more device, once the devices are linked.
 * @param onDone closes the screen once the devices are linked.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun KeyVaultPairContent(
    loadableState: Loadable<KeyVaultPairState>,
    title: String,
    premiumNote: String,
    addAnotherTitle: String,
    onDone: () -> Unit,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = title,
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        loadableState.fold(
            ifLoading = {
                SkeletonText(
                    modifier = Modifier
                        .padding(horizontal = Dimens.textHorizontalPadding)
                        .fillMaxWidth(fraction = 0.6f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            ifOk = { state ->
                PairingStepContent(
                    step = state.step,
                    idle = {
                        if (state.premiumRequired) {
                            FlatSimpleNote(
                                type = SimpleNote.Type.WARNING,
                                text = premiumNote,
                            )
                        }
                    },
                    doneActions = {
                        PairingDoneActions(
                            secondaryTitle = addAnotherTitle,
                            onSecondary = state.onAddAnother,
                            onDone = onDone,
                        )
                    },
                )
                Spacer(Modifier.height(24.dp))
                KeyVaultPairingAsCaption(
                    text = state.pairingAsText,
                )
            },
        )
    }
}

/**
 * Who this device pairs as. The name and the relay belong to this device, so the
 * linked devices screen sets them, not each pairing.
 */
@Composable
private fun KeyVaultPairingAsCaption(
    text: String,
) {
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.textHorizontalPadding),
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = LocalContentColor.current
            .combineAlpha(MediumEmphasisAlpha),
        textAlign = TextAlign.Center,
    )
}
