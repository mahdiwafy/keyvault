package com.mahdiwafy.keyvault.android.downloader.journal.database

import android.content.Context
import android.database.SQLException
import androidx.sqlite.db.SupportSQLiteOpenHelper
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.retry
import com.mahdiwafy.keyvault.common.io.shared
import com.mahdiwafy.keyvault.common.service.database.InstantToLongAdapter
import com.mahdiwafy.keyvault.common.usecase.DeviceEncryptionKeyUseCase
import com.mahdiwafy.keyvault.datadownload.DatabaseDownload
import com.mahdiwafy.keyvault.datadownload.DownloadInfo
import kotlinx.coroutines.Dispatchers
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

/**
 * Opens the download journal. The file is encrypted with the device key,
 * so it opens while the vault is locked.
 *
 * Versions 1 and 2 of the file were created by Room; the schema migrates
 * them in place.
 */
class DownloadDatabaseManager(
    private val applicationContext: Context,
    private val name: String,
    deviceEncryptionKeyUseCase: DeviceEncryptionKeyUseCase,
) {
    init {
        System.loadLibrary("sqlcipher")
    }

    private val dbIo = deviceEncryptionKeyUseCase()
        .effectMap(Dispatchers.IO) { deviceKey ->
            val factory = SupportOpenHelperFactory(deviceKey, null, false)
            val openHelper = factory.create(
                // Keep the file in the default databases directory,
                // where Room created it.
                SupportSQLiteOpenHelper.Configuration.builder(applicationContext)
                    .callback(AndroidSqliteDriver.Callback(DatabaseDownload.Schema))
                    .name(name)
                    .build(),
            )
            // Open the database now, so that if we have any
            // major problems, it fails immediately.
            val writableDatabase = openHelper.writableDatabase
            val driver = AndroidSqliteDriver(writableDatabase)
            DatabaseDownload(
                driver = driver,
                downloadInfoAdapter = DownloadInfo.Adapter(
                    createdDateAdapter = InstantToLongAdapter,
                    revisionDateAdapter = InstantToLongAdapter,
                ),
            )
        }
        .retry { e, attempt ->
            // TODO: Would be nice to log this exception.
            val fatalException = e is IllegalStateException ||
                    e is SQLException
            if (fatalException && attempt == 0) {
                applicationContext.deleteDatabase(name)
                return@retry true
            }

            false
        }
        .shared("DownloadDatabaseManager")

    fun get(): IO<DatabaseDownload> = dbIo
}
