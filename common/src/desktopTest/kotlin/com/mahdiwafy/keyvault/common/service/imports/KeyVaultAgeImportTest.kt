package com.mahdiwafy.keyvault.common.service.imports

import com.mahdiwafy.keyvault.common.model.Password
import com.mahdiwafy.keyvault.common.service.imports.impl.ImportArchivePasswordException
import com.mahdiwafy.keyvault.common.service.imports.impl.readArchive
import com.mahdiwafy.keyvault.util.age.AgePassword
import com.mahdiwafy.keyvault.util.age.AgeZipWriter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import kotlinx.io.Buffer
import kotlinx.io.readByteArray
import kotlinx.io.readString
import kotlinx.io.writeString

class KeyVaultAgeImportTest {
    private suspend fun archive(): BytesImportInput {
        val output = Buffer()
        AgeZipWriter(output, AgePassword("secret")).use { writer ->
            writer.entry("vault.json") {
                it.writeString(
                    """{"encrypted":false,"items":[
                        {"id":"item","type":1,"name":"Example","login":{"username":"alice"},
                         "attachments":[{"id":"attachment","fileName":"file.txt","size":16}]}
                    ]}""",
                )
            }
            writer.entry("attachments/attachment/file.txt") { it.writeString("attachment bytes") }
            writer.finish()
        }
        return BytesImportInput(output.readByteArray(), "export.zip.age")
    }

    @Test
    fun `an age encrypted export restores attachments into a native account`() = runTest {
        importTestService().open(ImportFormatId.KeyVaultZip, archive(), Password("secret"))
            .assertNativeFiles("file.txt" to "attachment bytes")
    }

    @Test
    fun parsesVaultAndExtractsSelectedAttachments() = runTest {
        val input = archive()
        val service = importTestService()
        val session = service.open(ImportFormatId.KeyVaultZip, input, Password("secret"))
        val result = assertIs<ImportResult.Success>(session.parse(null, IMPORT_TEST_NOW))
        assertEquals("Example", result.plan.items.single().request.title)
        val files = session.extract(setOf("attachments/attachment/file.txt"), object : ImportAttachmentSink<String> {
            override suspend fun write(ref: String, source: kotlinx.io.Source): String = source.readString()
        })
        assertEquals(mapOf("attachments/attachment/file.txt" to "attachment bytes"), files)
        assertFailsWith<ImportArchivePasswordException> {
            input.readArchive(
                password = Password("wrong"),
                ageTemporaryDirProvider = importTestTemporaryDirProvider(),
            ) { true }
        }
    }
}
