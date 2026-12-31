package com.mahdiwafy.keyvault.feature.keyvault.setup

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.autofill.contentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.common.model.VaultState
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.biometric.BiometricPromptEffect
import com.mahdiwafy.keyvault.feature.home.vault.component.CheckboxItem
import com.mahdiwafy.keyvault.feature.keyvault.unlock.unlockScreenActionPadding
import com.mahdiwafy.keyvault.feature.keyvault.unlock.unlockScreenTitlePadding
import com.mahdiwafy.keyvault.feature.masterkdf.MasterKdfForm
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.AutofillButton
import com.mahdiwafy.keyvault.ui.EmailFlatTextField
import com.mahdiwafy.keyvault.ui.ExpandedIfNotEmpty
import com.mahdiwafy.keyvault.ui.FlatItemLayout
import com.mahdiwafy.keyvault.ui.KeyVaultLoadingIndicator
import com.mahdiwafy.keyvault.ui.LeMOdelBottomSheet
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.OtherScaffold
import com.mahdiwafy.keyvault.ui.PasswordFlatTextField
import com.mahdiwafy.keyvault.ui.UrlFlatTextField
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonButton
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonCheckbox
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonText
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonTextField
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.icons.KeyVaultLogo
import org.jetbrains.compose.resources.stringResource

@Composable
fun SetupScreen(
    /**
     * Creates a vault with the key derived from a
     * given password.
     */
    createVaultWithMasterPassword: VaultState.Create.WithPassword,
    createVaultWithMasterPasswordAndBiometric: VaultState.Create.WithBiometric?,
) {
    val loadableState = setupScreenState(
        createVaultWithMasterPassword = createVaultWithMasterPassword,
        createVaultWithMasterPasswordAndBiometric = createVaultWithMasterPasswordAndBiometric,
    )
    loadableState.fold(
        ifLoading = {
            SetupScreenSkeleton()
        },
        ifOk = { state ->
            SetupScreen(state)
        },
    )
}

@Composable
private fun SetupScreenSkeleton() {
    OtherScaffold {
        SetupScreenCreateVaultTitle()
        Spacer(Modifier.height(unlockScreenTitlePadding))
        SkeletonTextField(
            modifier = Modifier
                .fillMaxWidth(),
        )
        Spacer(Modifier.height(unlockScreenActionPadding))
        FlatItemLayout(
            paddingValues = PaddingValues(0.dp),
            leading = {
                SkeletonCheckbox(
                    clickable = false,
                )
            },
            content = {
                SkeletonText(
                    modifier = Modifier
                        .fillMaxWidth(0.4f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            enabled = true,
        )
        Spacer(Modifier.height(unlockScreenActionPadding))
        FlatItemLayout(
            paddingValues = PaddingValues(0.dp),
            leading = {
                SkeletonCheckbox(
                    clickable = false,
                )
            },
            content = {
                SkeletonText(
                    modifier = Modifier
                        .fillMaxWidth(0.3f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            enabled = true,
        )
        Spacer(Modifier.height(unlockScreenActionPadding))
        SkeletonButton(
            modifier = Modifier
                .fillMaxWidth(),
        )
    }
}

@Composable
fun SetupScreen(
    setupState: SetupState,
) {
    BiometricPromptEffect(setupState.sideEffects.showBiometricPromptFlow)

    OtherScaffold(
        actions = {
            OptionsButton(actions = setupState.actions)
        },
    ) {
        SetupContent(
            setupState = setupState,
        )
    }
    SetupKdfSheet(
        setupState = setupState,
    )
}

@Composable
private fun SetupKdfSheet(
    setupState: SetupState,
) {
    val updatedOnKdfExpandedChange by rememberUpdatedState(setupState.onKdfExpandedChange)
    LeMOdelBottomSheet(
        visible = setupState.kdfExpanded,
        onDismissRequest = {
            updatedOnKdfExpandedChange(false)
        },
    ) { contentPadding ->
        val verticalScrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .verticalScroll(verticalScrollState)
                .padding(contentPadding),
        ) {
            Text(
                modifier = Modifier
                    .padding(
                        horizontal = Dimens.horizontalPadding,
                        vertical = 8.dp,
                    ),
                text = stringResource(Res.string.advanced_options),
                style = MaterialTheme.typography.titleLarge,
            )
            MasterKdfForm(
                modifier = Modifier
                    .padding(bottom = Dimens.verticalPadding),
                state = setupState.kdf,
            )
        }
    }
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun ColumnScope.SetupContent(
    setupState: SetupState,
) {
    val focusRequester = remember { FocusRequester() }
    // Auto focus the text field
    // on launch.
    LaunchedEffect(focusRequester) {
        focusRequester.requestFocus()
    }

    SetupScreenCreateVaultTitle()
    Spacer(Modifier.height(unlockScreenTitlePadding))
    val keyboardOnGo: (KeyboardActionScope.() -> Unit)? =
        if (setupState.onCreateVault != null) {
            // lambda
            {
                setupState.onCreateVault.invoke()
            }
        } else {
            null
        }
    // Server chooser: official Bitwarden cloud or a self-hosted
    // Vaultwarden server.
    CheckboxItem(
        shapeState = ShapeState.START,
        padding = PaddingValues(0.dp),
        title = {
            Text(
                text = stringResource(Res.string.setup_server_bitwarden),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        checked = !setupState.selfHosted,
        onCheckedChange = { checked ->
            if (checked) setupState.onSelfHostedChange(false)
        },
    )
    Spacer(Modifier.height(3.dp))
    CheckboxItem(
        shapeState = ShapeState.END,
        padding = PaddingValues(0.dp),
        title = {
            Text(
                text = stringResource(Res.string.setup_server_self_hosted),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        checked = setupState.selfHosted,
        onCheckedChange = { checked ->
            if (checked) setupState.onSelfHostedChange(true)
        },
    )
    Spacer(Modifier.height(16.dp))
    EmailFlatTextField(
        modifier = Modifier
            .focusRequester(focusRequester),
        fieldModifier = Modifier
            .contentType(ContentType.EmailAddress),
        shapeState = ShapeState.START,
        value = setupState.email,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
        ),
    )
    if (setupState.selfHosted) {
        Spacer(Modifier.height(3.dp))
        UrlFlatTextField(
            shapeState = ShapeState.CENTER,
            label = stringResource(Res.string.addaccount_base_env_server_url_label),
            value = setupState.serverUrl,
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Next,
            ),
        )
    }
    Spacer(Modifier.height(3.dp))
    PasswordFlatTextField(
        fieldModifier = Modifier
            .contentType(ContentType.Password),
        shapeState = ShapeState.END,
        testTag = "field:password",
        label = stringResource(Res.string.setup_field_app_password_label),
        value = setupState.password,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Go,
        ),
        keyboardActions = KeyboardActions(
            onGo = keyboardOnGo,
        ),
        clearButton = false, // Minimize used space
        leading = null, // Do not display default icon
        trailing = {
            AutofillButton(
                key = "password",
                password = true,
                onValueChange = setupState.password.onSetText,
            )
        },
    )
    if (setupState.biometric != null) {
        Spacer(Modifier.height(3.dp))

        CheckboxItem(
            shapeState = ShapeState.END,
            padding = PaddingValues(0.dp),
            title = {
                Text(
                    text = stringResource(Res.string.setup_checkbox_biometric_auth),
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            checked = setupState.biometric.checked,
            onCheckedChange = setupState.biometric.onChange,
        )
    }
    Spacer(Modifier.height(24.dp))
    val onCreateButtonClick by rememberUpdatedState(setupState.onCreateVault)
    Button(
        modifier = Modifier
            .testTag("btn:go")
            .fillMaxWidth(),
        shapes = ButtonDefaults.shapes(),
        enabled = setupState.onCreateVault != null,
        onClick = {
            onCreateButtonClick?.invoke()
        },
    ) {
        Crossfade(
            modifier = Modifier
                .size(ButtonDefaults.IconSize),
            targetState = setupState.isLoading,
        ) { isLoading ->
            if (isLoading) {
                KeyVaultLoadingIndicator()
            } else {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                )
            }
        }
        Spacer(
            modifier = Modifier
                .width(ButtonDefaults.IconSpacing),
        )
        Text(
            text = stringResource(Res.string.setup_button_create_vault),
        )
    }
    ExpandedIfNotEmpty(
        valueOrNull = setupState.kdfError,
    ) { error ->
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            text = error,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
        )
    }
}

@Composable
fun ColumnScope.SetupScreenCreateVaultTitle() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier
                .padding(top = 2.dp) // balance the icon
                .size(18.dp),
            imageVector = Icons.Outlined.KeyVaultLogo,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(
            modifier = Modifier
                .width(8.dp),
        )
        Text(
            textAlign = TextAlign.Center,
            text = remember {
                keyvaultSpan()
            },
            style = MaterialTheme.typography.titleLarge,
        )
    }
    Spacer(Modifier.height(unlockScreenTitlePadding))
    Text(
        modifier = Modifier
            .fillMaxWidth(),
        text = stringResource(Res.string.setup_header_text),
        style = MaterialTheme.typography.bodyLarge,
    )
}

fun keyvaultSpan() =
    buildAnnotatedString {
        withStyle(
            style = SpanStyle(
                fontWeight = FontWeight.Bold,
            ),
        ) {
            append("Key")
        }
        append("Vault")
    }
