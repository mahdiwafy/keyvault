package com.mahdiwafy.keyvault.feature.gpgkey.expiration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyExpirationChange
import com.mahdiwafy.keyvault.feature.dialog.Dialog
import com.mahdiwafy.keyvault.feature.dialog.initialChoice
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.search.filter.component.FilterChipItemComposable
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.FlatItemLayout
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.focus.focusOnDialogOpen
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GpgKeyExpirationScreen(
    args: GpgKeyExpirationRoute.Args,
    transmitter: RouteResultTransmitter<GpgKeyExpirationChange>,
) {
    val state = gpgKeyExpirationState(
        args = args,
        transmitter = transmitter,
    )
    Dialog(
        title = {
            Text(stringResource(Res.string.gpg_key_expiry_dialog_title))
        },
        content = {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    modifier = Modifier.padding(horizontal = Dimens.horizontalPadding),
                    text = stringResource(Res.string.gpg_key_expiry_dialog_message),
                )
                Spacer(modifier = Modifier.height(16.dp))
                FlowRow(
                    modifier = Modifier.padding(horizontal = Dimens.horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val initialKey = remember(state.presets.isEmpty()) {
                        state.presets.initialChoice({ it.selected }, { it.onClick != null })?.key
                    }
                    state.presets.forEach { preset ->
                        key(preset.key) {
                            FilterChipItemComposable(
                                modifier = Modifier.focusOnDialogOpen(preset.key == initialKey),
                                checked = preset.selected,
                                leading = null,
                                title = preset.title,
                                text = preset.text,
                                onClick = preset.onClick,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.components.forEach { component ->
                        key(component.key) {
                            GpgKeyExpirationComponent(component)
                        }
                    }
                }
                state.validationError?.let { error ->
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        modifier = Modifier.padding(horizontal = Dimens.horizontalPadding),
                        text = error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
        actions = {
            val updatedOnDeny = rememberUpdatedState(state.onDeny)
            val updatedOnConfirm = rememberUpdatedState(state.onConfirm)
            TextButton(
                enabled = state.onDeny != null,
                onClick = {
                    updatedOnDeny.value?.invoke()
                },
            ) {
                Text(stringResource(Res.string.cancel))
            }
            TextButton(
                enabled = state.onConfirm != null,
                onClick = {
                    updatedOnConfirm.value?.invoke()
                },
            ) {
                Text(stringResource(Res.string.ok))
            }
        },
    )
}

@Composable
private fun GpgKeyExpirationComponent(
    component: GpgKeyExpirationState.Component,
) {
    FlatItemLayout(
        leading = {
            Checkbox(
                checked = component.selected,
                onCheckedChange = null,
            )
        },
        content = {
            Column {
                Text(
                    text = component.title,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = component.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = LocalContentColor.current.combineAlpha(MediumEmphasisAlpha),
                )
            }
        },
        onClick = component.onToggle,
    )
}
