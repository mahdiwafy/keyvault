package com.mahdiwafy.keyvault.feature.auth.keepass

import com.mahdiwafy.keyvault.common.io.effectTap
import com.mahdiwafy.keyvault.common.model.GoogleDriveLocation
import com.mahdiwafy.keyvault.common.model.WebDavCredentials
import com.mahdiwafy.keyvault.common.model.WebDavLocation
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.auth.common.Validated
import com.mahdiwafy.keyvault.feature.auth.common.util.ValidationPassword
import com.mahdiwafy.keyvault.feature.auth.common.util.validatePassword
import com.mahdiwafy.keyvault.feature.loading.LoadingTask
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddKeePassAccount
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.internal.AddKeePassAccountParams

internal fun createKeePassLoginAction(
    mode: String?,
    dbFile: KeePassLoginState.FileItem.File?,
    keyFile: KeePassLoginState.FileItem.File?,
    webDav: KeePassLoginState.WebDav?,
    s3: KeePassLoginState.S3? = null,
    googleDrive: GoogleDriveLocation.File? = null,
    passwordValidated: Validated<String>,
    passwordNow: (() -> String)? = null,
    onSubmit: (
        mode: String,
        dbFile: KeePassLoginState.FileItem.File,
        keyFile: KeePassLoginState.FileItem.File?,
        webDav: KeePassLoginState.WebDav?,
        s3: KeePassLoginState.S3?,
        googleDrive: GoogleDriveLocation.File?,
        password: String,
    ) -> Unit,
): KeePassLoginState.Action? {
    if (mode == null || dbFile == null || passwordValidated !is Validated.Success) return null
    val password = passwordValidated.model
    return KeePassLoginState.Action(
        onClick = submit@{
            val latest = passwordNow?.invoke() ?: password
            val minimum = if (keyFile != null) 0 else 1
            if (validatePassword(latest, minimum) != ValidationPassword.OK) return@submit
            onSubmit(
                mode,
                dbFile,
                keyFile,
                webDav,
                s3,
                googleDrive,
                latest,
            )
        },
    )
}

internal fun createKeePassLoginState(
    sideEffects: KeePassLoginState.SideEffect,
    dbFileState: kotlinx.coroutines.flow.StateFlow<KeePassLoginState.FileItem>,
    keyFileState: kotlinx.coroutines.flow.StateFlow<KeePassLoginState.FileItem>,
    databaseLocationState: kotlinx.coroutines.flow.StateFlow<KeePassLoginState.DatabaseLocation>,
    password: kotlinx.coroutines.flow.StateFlow<TextFieldModel>,
    actionState: kotlinx.coroutines.flow.StateFlow<KeePassLoginState.Action?>,
    tabsState: kotlinx.coroutines.flow.StateFlow<KeePassLoginState.Tabs>,
    isLoading: Boolean,
): KeePassLoginState = KeePassLoginState(
    sideEffects = sideEffects,
    dbFileState = dbFileState,
    keyFileState = keyFileState,
    databaseLocationState = databaseLocationState,
    tabsState = tabsState,
    password = password,
    actionState = actionState,
    isLoading = isLoading,
)

internal class KeePassLoginSubmission(
    private val locations: KeePassLoginLocations,
    private val actionExecutor: LoadingTask,
    private val addKeepassAccount: AddKeePassAccount,
    private val onSuccess: () -> Unit,
) {
    fun onSubmit(
        mode: String,
        dbFile: KeePassLoginState.FileItem.File,
        keyFile: KeePassLoginState.FileItem.File?,
        webDav: KeePassLoginState.WebDav?,
        s3: KeePassLoginState.S3?,
        googleDrive: GoogleDriveLocation.File?,
        password: String,
    ) {
        // A late action may belong to a different file or even a different operation.
        val selectionChanged = mode != locations.tabSink.value ||
            dbFile != locations.dbFileSink.value || keyFile != locations.keyFileSink.value
        val remoteChanged = webDav != locations.webDavSink.value ||
            s3 != locations.s3Sink.value || googleDrive != locations.googleDriveSink.value
        if (actionExecutor.isExecutingFlow.value || selectionChanged || remoteChanged) return
        val paramsMode = when (mode) {
            MODE_OPEN -> AddKeePassAccountParams.Mode.Open

            MODE_NEW -> AddKeePassAccountParams.Mode.New(
                allowOverwrite = false,
            )

            else -> return
        }
        val params = AddKeePassAccountParams(
            mode = paramsMode,
            dbUri = dbFile.uri,
            dbFileName = dbFile.name.orEmpty(),
            webDav = webDav?.let {
                WebDavLocation.File(
                    url = it.url,
                    credentials = WebDavCredentials.of(
                        username = it.username,
                        password = it.password,
                    ),
                )
            },
            s3 = s3?.toS3Location(),
            googleDrive = googleDrive,
            dbAccessToken = dbFile.accessToken,
            keyUri = keyFile?.uri,
            keyAccessToken = keyFile?.accessToken,
            password = password,
        )
        val io = addKeepassAccount(params)
            .effectTap { onSuccess() }
        actionExecutor.execute(io)
    }
}
