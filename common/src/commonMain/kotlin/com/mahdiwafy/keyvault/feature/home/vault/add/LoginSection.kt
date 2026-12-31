package com.mahdiwafy.keyvault.feature.home.vault.add

import com.mahdiwafy.keyvault.common.model.DProfile
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.UsernameVariation2
import com.mahdiwafy.keyvault.common.service.googleauthenticator.OtpMigrationService
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.common.usecase.GetGravatarUrl
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldHandle
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.editor.fieldStateIn
import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.translate
import com.mahdiwafy.keyvault.res.*
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.map

internal suspend fun RememberStateFlowScope.produceLoginSection(
    form: VaultForm,
    args: AddRoute.Args,
    profileFlow: Flow<DProfile?>,
    copyText: CopyText,
    getGravatarUrl: GetGravatarUrl,
    otpMigrationService: OtpMigrationService,
    confirmationRouteFactory: ConfirmationRouteFactory,
): List<EditorItem> {
    val username = form.controls[VaultScalars.username]
    val password = form.controls[VaultScalars.password]
    val totp = form.controls[VaultScalars.totp]

    val passwordState = password.fieldStateIn(screenScope) { it.model() }
    val totpState = totpState(totp, copyText, otpMigrationService, confirmationRouteFactory)
    return listOfNotNull(
        EditorItem.Username(id = username.id, state = usernameState(username, profileFlow, getGravatarUrl)),
        loginSuggestion(args, username) { it.login?.username },
        EditorItem.Password(id = password.id, state = passwordState),
        loginSuggestion(args, password, concealed = true) { it.login?.password },
        EditorItem.Totp(id = VaultScalars.totp.controlId, state = totpState),
        loginSuggestion(args, totp, concealed = true) { it.login?.totpRaw },
    )
}

private suspend fun RememberStateFlowScope.loginSuggestion(
    args: AddRoute.Args,
    handle: TextFieldHandle,
    concealed: Boolean = false,
    read: (DSecret) -> String?,
) = mergeSuggestionItem(
    prefix = "login",
    key = handle.id.substringAfter('.'),
    args = args,
    getSuggestion = read,
    selectedFlow = handle.sink.map { it.text },
    concealed = concealed,
    onClick = handle::setText,
)

private suspend fun RememberStateFlowScope.usernameState(
    username: TextFieldHandle,
    profileFlow: Flow<DProfile?>,
    getGravatarUrl: GetGravatarUrl,
): StateFlow<EditorItem.Username.State> {
    val suggestions = profileFlow.map { profile ->
        profile?.email?.let { persistentListOf(it) } ?: persistentListOf()
    }
    return username.fieldStateIn(screenScope, suggestions) { field, options ->
        EditorItem.Username.State(
            value = field.model(autocompleteOptions = options ?: persistentListOf()),
            type = if (options == null) {
                UsernameVariation2.default
            } else {
                UsernameVariation2.of(getGravatarUrl, field.text)
            },
        )
    }
}

@OptIn(FlowPreview::class)
private suspend fun RememberStateFlowScope.totpState(
    handle: TextFieldHandle,
    copyText: CopyText,
    otpMigrationService: OtpMigrationService,
    confirmationRouteFactory: ConfirmationRouteFactory,
): StateFlow<EditorItem.Totp.State> {
    val unsupported = translate(Res.string.item_totp_unsupported_text)
    val parsed = handle.sink.map { it.text }
        .debounce(80L)
        .map(TotpFieldParse::of)
    return handle.fieldStateIn(screenScope, parsed) { field, parse ->
        EditorItem.Totp.State(
            value = field.model(error = unsupported.takeIf { parse?.isUnsupported(field.text) == true }),
            copyText = copyText,
            onScanned = { uri ->
                onTotpScanned(
                    uri = uri,
                    otpMigrationService = otpMigrationService,
                    confirmationRouteFactory = confirmationRouteFactory,
                    onPicked = handle::setText,
                )
            },
            totpToken = parse?.token,
        )
    }
}
