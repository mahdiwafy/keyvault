package com.mahdiwafy.keyvault.core.session.usecase

import android.app.Application
import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import app.cash.sqldelight.db.AfterVersion
import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.mahdiwafy.keyvault.android.autofill.AutofillIndex
import com.mahdiwafy.keyvault.android.downloader.ExportManagerImpl
import com.mahdiwafy.keyvault.common.NotificationsWorker
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.database.DatabaseSqlHelper
import com.mahdiwafy.keyvault.common.service.database.DatabaseSqlManager
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManagerImpl
import com.mahdiwafy.keyvault.common.service.export.ExportManager
import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.usecase.GetSuggestions
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.common.usecase.impl.GetSuggestionsImpl
import com.mahdiwafy.keyvault.copy.AndroidLinkInfoExtractorRegistry
import com.mahdiwafy.keyvault.copy.QueueSyncAllAndroid
import com.mahdiwafy.keyvault.copy.QueueSyncByIdAndroid
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.di.VaultSessionScope
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.NotificationsImpl
import net.zetetic.database.sqlcipher.SQLiteDatabase
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory
import org.koin.dsl.module

class PlatformVaultModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<QueueSyncAll> {
                QueueSyncAllAndroid(
                    context = get<Application>(),
                    tokenRepository = get(),
                )
            }
            scoped<QueueSyncById> {
                QueueSyncByIdAndroid(
                    context = get(),
                    tokenRepository = get(),
                )
            }
            scoped<ExportManager> {
                ExportManagerImpl(
                    windowCoroutineScope = get(),
                    cryptoGenerator = get(),
                    exportVaultDataService = get(),
                    kdbxExportService = get(),
                    dirsService = get(),
                    zipService = get(),
                    dateFormatter = get(),
                    downloadSourceLoader = get(),
                    downloadAttachmentMetadata = get(),
                    vaultSessionLocker = get(),
                    context = get<Application>(),
                )
            }

            scoped<NotificationsWorker> {
                NotificationsImpl(
                    tokenRepository = get(),
                    logRepository = get(),
                    deviceIdUseCase = get(),
                    base64Service = get(),
                    connectivityService = get(),
                    fileWatcherService = get(),
                    json = get(),
                    httpClientProvider = get(),
                    db = get(),
                    queueSyncById = get(),
                    queueSyncAll = get(),
                    authRequestRepository = get(),
                )
            }
            scoped<VaultDatabaseManager> {
                val autofillIndex = get<AutofillIndex>()
                val sqlManager = DatabaseSqlManagerInFileAndroid(
                    context = get<Application>(),
                    fileName = "database_v2",
                    onCreate = { database: Database ->
                        autofillIndex.observeChanges(database)
                    },
                )

                VaultDatabaseManagerImpl(
                    logRepository = get(),
                    json = get(),
                    masterKey = get(),
                    sqlManager = sqlManager,
                )
            }
            scoped<GetSuggestions<Any?>> {
                GetSuggestionsImpl(
                    androidExtractors = get<AndroidLinkInfoExtractorRegistry>().values,
                    getAutofillDefaultMatchDetection = get(),
                    getUrlBlocks = get(),
                    cipherUrlCheck = get(),
                )
            }
        }
    }
}

class DatabaseSqlManagerInFileAndroid<Database>(
    private val context: Context,
    private val fileName: String,
    private val onCreate: (Database) -> IO<Unit>,
) : DatabaseSqlManager<Database> {
    init {
        System.loadLibrary("sqlcipher")
    }

    override fun create(
        masterKey: MasterKey,
        databaseFactory: (SqlDriver) -> Database,
        databaseSchema: SqlSchema<QueryResult.Value<Unit>>,
        vararg callbacks: AfterVersion,
    ): IO<DatabaseSqlHelper<Database>> = ioEffect {
        // Create encrypted database using the provided master key. If the
        // key is incorrect, trying to open the database would lead to a crash.
        val factory = SupportOpenHelperFactory(masterKey.byteArray, null, false)
        val openHelper = factory.create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .callback(DatabaseSqlManagerAndroidCallback(databaseSchema, *callbacks))
                .name(fileName)
                .noBackupDirectory(true)
                .build(),
        )
        // Opening SQLCipher through AndroidSqliteDriver is otherwise deferred until the first
        // query. Session repositories start together, so they can all block dispatcher threads on
        // the driver's synchronized database lazy while one thread performs the expensive open.
        // Open once while creating the shared helper, before those repository flows are released.
        val writableDatabase = openHelper.writableDatabase
        val driver: SqlDriver = AndroidSqliteDriver(writableDatabase)
        val database = databaseFactory(driver)
        onCreate(database)
            .bind()
        Helper(
            driver = driver,
            database = database,
            sqliteOpenHelper = openHelper,
        )
    }

    private class Helper<Database>(
        override val driver: SqlDriver,
        override val database: Database,
        private val sqliteOpenHelper: SupportSQLiteOpenHelper,
    ) : DatabaseSqlHelper<Database> {
        override fun changePassword(newMasterKey: MasterKey): IO<Unit> = ioEffect {
            val cipherDb = sqliteOpenHelper.writableDatabase as SQLiteDatabase
            cipherDb.changePassword(newMasterKey.byteArray)
        }
    }
}

class DatabaseSqlManagerInMemoryAndroid<Database>(
    private val context: Context,
    private val onCreate: (Database) -> IO<Unit>,
) : DatabaseSqlManager<Database> {
    override fun create(
        masterKey: MasterKey,
        databaseFactory: (SqlDriver) -> Database,
        databaseSchema: SqlSchema<QueryResult.Value<Unit>>,
        vararg callbacks: AfterVersion,
    ): IO<DatabaseSqlHelper<Database>> = ioEffect {
        val driver: SqlDriver = AndroidSqliteDriver(
            schema = databaseSchema,
            context = context,
            name = null,
            callback = DatabaseSqlManagerAndroidCallback(databaseSchema, *callbacks),
        )
        val database = databaseFactory(driver)
        onCreate(database)
            .bind()
        Helper(
            driver = driver,
            database = database,
        )
    }

    private class Helper<Database>(
        override val driver: SqlDriver,
        override val database: Database,
    ) : DatabaseSqlHelper<Database> {
        override fun changePassword(newMasterKey: MasterKey): IO<Unit> = ioUnit()
    }
}

private class DatabaseSqlManagerAndroidCallback(
    databaseSchema: SqlSchema<QueryResult.Value<Unit>>,
    vararg callbacks: AfterVersion,
) : AndroidSqliteDriver.Callback(
    databaseSchema,
    *callbacks,
) {
    override fun onConfigure(db: SupportSQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }
}
