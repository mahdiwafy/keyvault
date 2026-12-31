package com.mahdiwafy.keyvault.feature.send.add

import com.mahdiwafy.keyvault.common.service.editor.EditorDraftStore
import com.mahdiwafy.keyvault.common.service.file.FileService
import com.mahdiwafy.keyvault.common.usecase.AddSend
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetCanWrite
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetMarkdown
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetSends
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.send.view.SendViewRouteFactory

class SendEditorDependencies(
    val drafts: EditorDraftStore,
    val getAccounts: GetAccounts,
    val getCanWrite: GetCanWrite,
    val confirmation: ConfirmationRouteFactory,
    val getProfiles: GetProfiles,
    val getCiphers: GetCiphers,
    val getSends: GetSends,
    val getMarkdown: GetMarkdown,
    val dateFormatter: DateFormatter,
    val addSend: AddSend,
    val sendViewRouteFactory: SendViewRouteFactory,
    val fileService: FileService,
)

fun org.koin.core.scope.Scope.sendEditorDependencies() = SendEditorDependencies(
    drafts = get(),
    getAccounts = get(),
    getCanWrite = get(),
    confirmation = get(),
    getProfiles = get(),
    getCiphers = get(),
    getSends = get(),
    getMarkdown = get(),
    dateFormatter = get(),
    addSend = get(),
    sendViewRouteFactory = get(),
    fileService = get(),
)
