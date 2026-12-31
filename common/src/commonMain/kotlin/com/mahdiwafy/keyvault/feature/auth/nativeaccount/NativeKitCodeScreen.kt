package com.mahdiwafy.keyvault.feature.auth.nativeaccount

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.auth.keyvault.CopyCodeButton
import com.mahdiwafy.keyvault.feature.dialog.Dialog
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.native_recovery_code_discard
import com.mahdiwafy.keyvault.res.native_recovery_code_saved
import com.mahdiwafy.keyvault.res.native_recovery_code_text
import com.mahdiwafy.keyvault.res.native_recovery_code_title
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.monoFontFamily
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NativeKitCodeScreen(
    paper: CharArray,
    transmitter: RouteResultTransmitter<NativeKitCodeResult>,
) {
    val state = produceNativeKitCodeState(
        transmitter = transmitter,
    )
    NativeKitCodeDialog(paper, state)
}

@Composable
internal fun NativeKitCodeDialog(
    paper: CharArray,
    state: NativeKitCodeState,
) {
    Dialog(
        icon = icon(Icons.Outlined.Key),
        title = {
            Text(stringResource(Res.string.native_recovery_code_title))
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.horizontalPadding),
            ) {
                Text(
                    text = stringResource(Res.string.native_recovery_code_text),
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = paper.concatToString(),
                    fontFamily = monoFontFamily,
                    style = MaterialTheme.typography.titleMedium,
                )
                state.onCopy?.let { copy ->
                    Spacer(Modifier.height(8.dp))
                    CopyCodeButton(onCopy = { copy(paper.concatToString()) })
                }
            }
        },
        actions = {
            val updatedOnDiscard by rememberUpdatedState(state.onDiscard)
            val updatedOnSaved by rememberUpdatedState(state.onSaved)
            TextButton(
                enabled = state.onDiscard != null,
                onClick = {
                    updatedOnDiscard?.invoke()
                },
            ) {
                Text(stringResource(Res.string.native_recovery_code_discard))
            }
            TextButton(
                enabled = state.onSaved != null,
                onClick = {
                    updatedOnSaved?.invoke()
                },
            ) {
                Text(stringResource(Res.string.native_recovery_code_saved))
            }
        },
    )
}
