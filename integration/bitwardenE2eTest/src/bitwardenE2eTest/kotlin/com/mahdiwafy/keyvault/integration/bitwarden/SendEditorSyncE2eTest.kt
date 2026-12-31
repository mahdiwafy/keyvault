package com.mahdiwafy.keyvault.integration.bitwarden

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.editor.EditorDraftStore
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenSendRepositoryImpl
import com.mahdiwafy.keyvault.feature.home.vault.add.AddStateTestScope
import com.mahdiwafy.keyvault.feature.home.vault.add.editorDatabase
import com.mahdiwafy.keyvault.feature.home.vault.add.withEditorWindow
import com.mahdiwafy.keyvault.feature.send.add.SendAddRoute
import com.mahdiwafy.keyvault.feature.send.add.SendForm
import com.mahdiwafy.keyvault.feature.send.add.SendOwnershipData
import com.mahdiwafy.keyvault.feature.send.add.openSendDraft
import com.mahdiwafy.keyvault.provider.bitwarden.upload.FailingEncryptedFilePendingUploadService
import com.mahdiwafy.keyvault.provider.bitwarden.upload.impl.PendingUploadCoordinatorImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.AddSendImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.GetSendsImpl
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Clock

class SendEditorSyncE2eTest {
    @Test
    fun `rapid save keeps peer notes and the original password protected recipient link`() = runE2eTest {
        val account = accounts.register()
        val send =
            createTextSend(account, keyvaultLogin(account).login.accessToken, "Initial", password = "open sesame")
        KeyVaultSyncEngine.create(this, keyvaultLogin(account)).use { local ->
            KeyVaultSyncEngine.create(this, keyvaultLogin(account)).use { peer ->
                local.sync()
                peer.sync()
                waitPastServerWrite()
                editTextSend(local) {
                    val repository = peer.sendRepository()
                    val current = repository.get().first().single()
                    repository.put(current.copy(notes = "Peer notes", revisionDate = Clock.System.now())).bind()
                    peer.sync()
                    local.sync()
                }
                local.sync()
            }
        }
        KeyVaultSyncEngine.create(this, keyvaultLogin(account)).use { fresh ->
            fresh.sync()
            val saved = fresh.sendRepository().get().first().single()
            assertEquals(send.id, saved.service.remote?.id)
            assertEquals(send.accessId, saved.accessId)
            assertEquals("Peer notes", saved.notes)
            assertEquals("Edited", saved.text?.text)
            assertNotNull(saved.password)
        }
        val access = sends.accessToken(send.accessId, send.passwordHashB64)
        val encrypted = sends.access(access).getValue("text").jsonObject.string("text")
        assertEquals("Edited", accounts.decrypt(send.key, encrypted).decodeToString())
    }

    private fun KeyVaultSyncEngine.sendRepository() = BitwardenSendRepositoryImpl(db, Dispatchers.Default)

    private suspend fun VaultwardenFixture.editTextSend(
        local: KeyVaultSyncEngine,
        sync: suspend () -> Unit,
    ) = withEditorWindow { window ->
        val db = local.db
        val getSends = GetSendsImpl(NoopLogRepository, local.sendRepository(), window)
        val item = getSends().first().single()
        val screen = AddStateTestScope(window)
        val args = SendAddRoute.Args(item.type, initialValue = item)
        val draft = assertNotNull(screen.openSendDraft(args, EditorDraftStore(db)))
        val form = SendForm(screen, args, MutableStateFlow(SendOwnershipData(item.accountId)), draft)
        val editor = form.editor(getSends)
        editor.state.first { it.canSave }
        form.text.onChange("Edited")
        sync()
        form.note.sink.first { it.text == "Peer notes" }
        assertNull(editor.state.value.review)
        val writer = AddSendImpl(
            editorDatabase(db),
            cryptoGenerator,
            base64Service,
            PendingUploadCoordinatorImpl(FailingEncryptedFilePendingUploadService),
        )
        val saved = CompletableDeferred<Unit>()
        editor.submit(
            lease = { {} },
            capture = { Unit },
            write = { input, version, _ ->
                val request = input.request(item.type, version).copy(draftLease = draft.lease.token)
                writer(mapOf(item.id to request)).bind()
            },
            onSaved = { _, _ -> saved.complete(Unit) },
        )
        saved.await()
    }
}
