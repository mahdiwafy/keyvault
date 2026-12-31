package com.mahdiwafy.keyvault.core.session.usecase

import com.mahdiwafy.keyvault.common.NotificationsWorker
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManager
import com.mahdiwafy.keyvault.common.service.database.vault.VaultDatabaseManagerImpl
import com.mahdiwafy.keyvault.common.service.export.ExportManager
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.usecase.GetSuggestions
import com.mahdiwafy.keyvault.common.usecase.QueueSyncAll
import com.mahdiwafy.keyvault.common.usecase.QueueSyncById
import com.mahdiwafy.keyvault.common.usecase.impl.GetSuggestionsImpl
import com.mahdiwafy.keyvault.copy.DataDirectory
import com.mahdiwafy.keyvault.copy.ExportManagerImpl
import com.mahdiwafy.keyvault.core.store.DatabaseSqlManagerInFileJvm
import com.mahdiwafy.keyvault.data.Database
import com.mahdiwafy.keyvault.di.VaultSessionScope
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.NotificationsImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.QueueSyncAllImpl
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.QueueSyncByIdImpl
import java.io.File
import org.koin.dsl.module

class PlatformVaultModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<QueueSyncAll> {
                QueueSyncAllImpl(
                    syncAll = get(),
                )
            }
            scoped<QueueSyncById> {
                QueueSyncByIdImpl(
                    syncById = get(),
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
                    showMessage = get(),
                    context = get(),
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
                val dataDirectory: DataDirectory = get()
                val sqlManager = DatabaseSqlManagerInFileJvm<Database>(
                    fileIo = dataDirectory
                        .data()
                        .effectMap {
                            File(it, "database.sqlite")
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
                    getAutofillDefaultMatchDetection = get(),
                    getUrlBlocks = get(),
                    cipherUrlCheck = get(),
                )
            }
        }
    }
}
