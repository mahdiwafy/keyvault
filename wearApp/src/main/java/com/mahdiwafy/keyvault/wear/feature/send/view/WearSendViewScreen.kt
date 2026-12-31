package com.mahdiwafy.keyvault.wear.feature.send.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.LocalContentColor
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.feature.home.vault.screen.toVaultViewHeaderState
import com.mahdiwafy.keyvault.feature.send.view.SendViewState
import com.mahdiwafy.keyvault.feature.send.view.sendViewScreenState
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.items_empty_label
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.OptionallyKeepScreenOnEffect
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.wear.feature.vault.component.WearVaultViewItem
import com.mahdiwafy.keyvault.wear.ui.WearListEmpty
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import com.mahdiwafy.keyvault.wear.ui.WearViewHeader
import com.mahdiwafy.keyvault.wear.ui.wearViewLoadingSkeletonItems
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearSendViewScreen(
    sendId: String,
    accountId: String,
) {
    OptionallyKeepScreenOnEffect()

    val state = sendViewScreenState(
        contentColor = LocalContentColor.current,
        disabledContentColor = LocalContentColor.current
            .combineAlpha(MediumEmphasisAlpha),
        sendId = sendId,
        accountId = accountId,
    )
    WearSendViewScaffold(
        state = state,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun WearSendViewScaffold(
    state: SendViewState,
) {
    WearScaffoldScreen(
        header = { transformationSpec ->
            WearSendViewHeader(
                modifier = Modifier
                    .transformedHeight(this, transformationSpec),
                state = state,
                transformation = SurfaceTransformation(transformationSpec),
            )
        },
    ) { transformationSpec ->
        when (val content = state.content) {
            is SendViewState.Content.Loading -> {
                wearViewLoadingSkeletonItems(
                    transformationSpec = transformationSpec,
                )
            }

            is SendViewState.Content.Cipher -> {
                val list = content.items
                if (list.isEmpty()) {
                    item("header.empty") {
                        WearListEmpty(
                            modifier = Modifier
                                .transformedHeight(this, transformationSpec),
                            text = stringResource(Res.string.items_empty_label),
                            transformation = SurfaceTransformation(transformationSpec),
                        )
                    }
                }
                items(
                    items = list,
                    key = { model -> model.id },
                ) { model ->
                    WearVaultViewItem(
                        modifier = Modifier
                            .transformedHeight(this, transformationSpec),
                        item = model,
                        transformation = SurfaceTransformation(transformationSpec),
                    )
                }
            }

            else -> {
                // Do nothing.
            }
        }
    }
}

@Composable
fun WearSendViewHeader(
    modifier: Modifier = Modifier,
    state: SendViewState,
    transformation: SurfaceTransformation? = null,
) {
    val header = state.toVaultViewHeaderState()
    WearViewHeader(
        modifier = modifier,
        isLoading = header.isLoading,
        icon = header.icon,
        name = header.name,
        accentLight = header.accentLight,
        accentDark = header.accentDark,
        hasRemoteService = header.hasRemoteService,
        transformation = transformation,
    )
}
