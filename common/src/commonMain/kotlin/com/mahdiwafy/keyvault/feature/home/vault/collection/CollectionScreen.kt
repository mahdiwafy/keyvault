package com.mahdiwafy.keyvault.feature.home.vault.collection

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.dialog.Dialog
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.KeyVaultLoadingIndicator
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource

@Composable
fun CollectionScreen(
    args: CollectionRoute.Args,
) {
    val state = collectionScreenState(
        args = args,
    )
    Dialog(
        title = {
            Text("Collection info")
        },
        content = {
            state.content.fold(
                ifLoading = {
                    KeyVaultLoadingIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        contained = true,
                    )
                },
                ifOk = { contentOrNull ->
                    if (contentOrNull != null) {
                        CollectionScreenContent(
                            content = contentOrNull,
                        )
                    }
                },
            )
        },
        actions = {
            val updatedOnClose by rememberUpdatedState(state.onClose)
            TextButton(
                enabled = state.onClose != null,
                onClick = {
                    updatedOnClose?.invoke()
                },
            ) {
                Text(stringResource(Res.string.close))
            }
        },
    )
}

@Composable
fun CollectionScreenContent(
    content: CollectionState.Content,
) {
    Column(
        modifier = Modifier
            .padding(horizontal = Dimens.horizontalPadding),
    ) {
        ExpandedIfNotEmpty(
            valueOrNull = Unit.takeIf { content.config.readOnly },
        ) {
            Text(
                modifier = Modifier
                    .padding(vertical = 2.dp),
                text = "Read only",
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
            )
        }
        ExpandedIfNotEmpty(
            valueOrNull = Unit.takeIf { content.config.hidePasswords },
        ) {
            Text(
                modifier = Modifier
                    .padding(vertical = 2.dp),
                text = "Hide passwords",
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
            )
        }
    }
}
