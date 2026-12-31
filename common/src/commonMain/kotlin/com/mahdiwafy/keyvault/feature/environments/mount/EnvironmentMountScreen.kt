package com.mahdiwafy.keyvault.feature.environments.mount

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.agent.help.AgentSetupCodeBlock
import com.mahdiwafy.keyvault.feature.dialog.Dialog
import com.mahdiwafy.keyvault.feature.filepicker.FilePickerEffect
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.cancel
import com.mahdiwafy.keyvault.res.choose_folder
import com.mahdiwafy.keyvault.res.cipher_type_environment
import com.mahdiwafy.keyvault.res.environments_flatpak_note
import com.mahdiwafy.keyvault.res.environments_mount_create
import com.mahdiwafy.keyvault.res.environments_mount_path
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.FlatTextField
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.focus.focusOnDialogOpen
import com.mahdiwafy.keyvault.ui.icons.icon
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource

@Composable
fun EnvironmentMountScreen(
    environmentId: String?,
) {
    val loadableState = produceEnvironmentMountState(
        environmentId = environmentId,
    )
    loadableState.getOrNull()?.let { state ->
        FilePickerEffect(
            flow = state.filePickerIntentFlow,
        )
    }
    EnvironmentMountScreen(
        loadableState = loadableState,
    )
}

@Composable
private fun EnvironmentMountScreen(
    loadableState: Loadable<EnvironmentMountState>,
) {
    val updatedNavigationController by rememberUpdatedState(LocalNavigationController.current)
    val state = loadableState.getOrNull()
    Dialog(
        icon = icon(Icons.Outlined.Description),
        title = {
            Text(stringResource(Res.string.environments_mount_create))
        },
        content = {
            if (state != null) {
                EnvironmentMountContent(
                    state = state,
                )
            }
        },
        actions = {
            TextButton(
                onClick = {
                    updatedNavigationController.queue(NavigationIntent.Pop)
                },
            ) {
                Text(stringResource(Res.string.cancel))
            }
            TextButton(
                enabled = state?.onCreate != null,
                onClick = {
                    state?.onCreate?.invoke()
                },
            ) {
                Text(stringResource(Res.string.environments_mount_create))
            }
        },
    )
}

@Composable
private fun EnvironmentMountContent(
    state: EnvironmentMountState,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        val environment = state.environment
        if (environment != null) {
            EnvironmentMountEnvironmentItem(
                environment = environment,
            )
            Spacer(
                modifier = Modifier
                    .height(8.dp),
            )
        }
        EnvironmentMountPathField(
            state = state,
        )
        val flatpakCommand = state.flatpakCommand
        if (flatpakCommand != null) {
            Spacer(
                modifier = Modifier
                    .height(16.dp),
            )
            EnvironmentMountFlatpakHelp(
                command = flatpakCommand,
            )
        }
        val error = state.error
        if (error != null) {
            Spacer(
                modifier = Modifier
                    .height(8.dp),
            )
            FlatSimpleNote(
                type = SimpleNote.Type.ERROR,
                text = error,
            )
        }
    }
}

@Composable
private fun EnvironmentMountEnvironmentItem(
    environment: EnvironmentMountState.Environment,
) {
    FlatDropdownSimpleExpressive(
        leading = icon<RowScope>(Icons.Outlined.Code),
        title = {
            Text(
                text = environment.name,
            )
        },
        text = {
            Text(
                text = stringResource(Res.string.cipher_type_environment),
            )
        },
        dropdown = environment.dropdown,
    )
}

@Composable
private fun EnvironmentMountPathField(
    state: EnvironmentMountState,
) {
    FlatTextField(
        modifier = Modifier
            .padding(horizontal = Dimens.horizontalPadding),
        label = stringResource(Res.string.environments_mount_path),
        value = state.path,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = FontFamily.Monospace,
        ),
        fieldModifier = Modifier.focusOnDialogOpen(state.path.onChange != null),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { state.onCreate?.invoke() }),
        singleLine = true,
        trailing = state.onChooseFolder?.let { onChooseFolder ->
            // composable
            {
                IconButton(
                    onClick = onChooseFolder,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FolderOpen,
                        contentDescription = stringResource(Res.string.choose_folder),
                    )
                }
            }
        },
    )
}

@Composable
private fun EnvironmentMountFlatpakHelp(
    command: String,
) {
    Text(
        modifier = Modifier
            .padding(horizontal = Dimens.horizontalPadding),
        text = stringResource(Res.string.environments_flatpak_note),
        style = MaterialTheme.typography.bodyMedium,
        color = LocalContentColor.current
            .combineAlpha(MediumEmphasisAlpha),
    )
    AgentSetupCodeBlock(
        text = command,
    )
}
