package com.mahdiwafy.keyvault.common.service.backup

import com.mahdiwafy.keyvault.common.model.Password
import com.mahdiwafy.keyvault.common.service.archive.readAgeArchive
import com.mahdiwafy.keyvault.common.service.archive.writeAgeArchive
import com.mahdiwafy.keyvault.crypto.PrivateTemporaryDirProvider
import com.mahdiwafy.keyvault.util.age.AgePassword
import com.mahdiwafy.keyvault.util.age.AgeSecret
import com.mahdiwafy.keyvault.util.io.SourceTooLargeException
import com.mahdiwafy.keyvault.util.io.limitedTo
import com.mahdiwafy.keyvault.util.io.toSource
import com.mahdiwafy.keyvault.util.zip.ZipConfig
import com.mahdiwafy.keyvault.util.zip.ZipEntry
import com.mahdiwafy.keyvault.util.zip.ZipReader
import com.mahdiwafy.keyvault.util.zip.ZipReaderEntry
import com.mahdiwafy.keyvault.util.zip.ZipService
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.io.Source
import kotlinx.io.readString
import okio.utf8Size

/** Per expanded JSON entry, including indexes, manifests and the upgrade journal. */
internal const val BACKUP_METADATA_MAX_BYTES = 64L * 1024L * 1024L

internal val BackupObjectKey.isAge: Boolean get() = value.endsWith(AGE_SUFFIX)

/** The password as an age secret; runs scrypt on every use. */
internal fun Password?.toAgeSecret(): AgeSecret? = this?.value?.takeIf { it.isNotEmpty() }?.let(::AgePassword)

/**
 * Opens [source], the object at [key], as a ZIP with [password] or, for an
 * `.age` key, as an age-encrypted ZIP with [ageSecret], spooling its ciphertext
 * into the directory of [temporaryDirProvider]. Takes ownership of [source].
 */
internal suspend fun openBackupArchive(
    key: BackupObjectKey,
    source: Source,
    password: Password?,
    temporaryDirProvider: PrivateTemporaryDirProvider,
    ageSecret: AgeSecret? = password.toAgeSecret(),
    maxEntryBytes: Long = Long.MAX_VALUE,
): ZipReader {
    if (!key.isAge) {
        return ZipReader(source, password?.value, maxEntries = Int.MAX_VALUE, maxEntryBytes = maxEntryBytes)
    }
    val context = currentCoroutineContext()
    return readAgeArchive(
        source = source,
        secret = ageSecret,
        temporaryDirProvider = temporaryDirProvider,
        maxEntryBytes = maxEntryBytes,
    ) { context.ensureActive() }
}

/**
 * Writes [entries] to [key] as a ZIP with [password] or, for an `.age` key, as
 * an age-encrypted ZIP with [ageSecret].
 */
@Suppress("LongParameterList")
internal suspend fun BackupObjectStore.writeBackupArchive(
    zipService: ZipService,
    key: BackupObjectKey,
    mode: BackupWriteMode,
    password: Password?,
    entries: List<ZipEntry>,
    ageSecret: AgeSecret? = password.toAgeSecret(),
): BackupObjectInfo = write(key = key, mode = mode) { sink ->
    if (key.isAge) {
        writeAgeArchive(sink, requireNotNull(ageSecret), entries)
    } else {
        zipService.zip(outputStream = sink, config = zipConfig(password), entries = entries)
    }
}.requireAtomicCleanupComplete()

/** The archive options an object of this repository is written with. */
private fun zipConfig(
    password: Password?,
): ZipConfig = ZipConfig(
    encryption = password?.value
        ?.takeIf { it.isNotEmpty() }
        ?.let(ZipConfig::Encryption),
)

/** Limit only metadata, since the same archive can also carry a streamed vault. */
internal fun ZipReaderEntry.readMetadataText(maxBytes: Long): String = source.limitedTo(maxBytes).readString()

/** Reject oversized metadata before publishing an object that we cannot read back. */
internal fun metadataEntry(
    name: String,
    text: String,
    maxBytes: Long,
): ZipEntry {
    if (text.utf8Size() > maxBytes) {
        throw SourceTooLargeException(maxBytes)
    }
    return textEntry(name, text)
}

/** An entry holding an already materialised text payload. */
internal fun textEntry(
    name: String,
    text: String,
): ZipEntry = ZipEntry(
    name = name,
    data = ZipEntry.Data.In { text.toSource() },
)
