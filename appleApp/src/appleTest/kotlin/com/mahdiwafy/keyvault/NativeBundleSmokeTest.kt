package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.nativebundle.NativeBundleProbe
import com.mahdiwafy.keyvault.nativebundle.nativeProbe
import com.mahdiwafy.keyvault.util.io.LocalPath
import com.mahdiwafy.keyvault.util.webrtc.WebRtcRuntime
import com.mahdiwafy.keyvault.util.zip.ZipConfig
import com.mahdiwafy.keyvault.util.zip.ZipEntry
import com.mahdiwafy.keyvault.util.zip.ZipReader
import com.mahdiwafy.keyvault.util.zip.createZipService
import kotlinx.coroutines.test.runTest
import kotlinx.io.Buffer
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.files.SystemTemporaryDirectory
import kotlinx.io.readByteArray
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.Uuid

@OptIn(kotlin.uuid.ExperimentalUuidApi::class)
class NativeBundleSmokeTest {
    @Test
    fun linksAndExecutesAllAppleNativeLibraries() = runTest {
        val directory = Path(SystemTemporaryDirectory, "keyvault-native-smoke-${Uuid.random()}")
        SystemFileSystem.createDirectories(directory)
        try {
            NativeBundleProbe.run(LocalPath(directory.toString()))
            // Also keeps keyvault_webrtc_abi_version in the linked binary.
            nativeProbe("webrtc") { WebRtcRuntime.ensureAvailable() }
            nativeProbe("zip") {
                val payload = "native zip probe".encodeToByteArray()
                val archive = Buffer()
                createZipService().zip(
                    outputStream = archive,
                    config = ZipConfig(),
                    entries = listOf(ZipEntry("probe.txt", ZipEntry.Data.Out { it.write(payload) })),
                )
                ZipReader(archive).use { reader ->
                    val entry = assertNotNull(reader.nextEntry())
                    assertEquals("probe.txt", entry.name)
                    assertContentEquals(payload, entry.source.readByteArray())
                    assertNull(reader.nextEntry())
                }
            }
        } finally {
            SystemFileSystem.delete(directory)
        }
    }
}
