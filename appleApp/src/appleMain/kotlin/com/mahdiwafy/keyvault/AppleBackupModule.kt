package com.mahdiwafy.keyvault

import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.backup.AppleFolderBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.BackupLocalObjectStoreFactoryTag
import com.mahdiwafy.keyvault.common.service.backup.BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.GoogleDriveBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.SelectableBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.S3BackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.backup.WebDavBackupObjectStoreFactory
import com.mahdiwafy.keyvault.common.service.vault.SessionReadRepository
import com.mahdiwafy.keyvault.di.resolve
import kotlinx.coroutines.flow.first
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Storage is global; vault data and persisted permissions remain session-scoped. */
internal class AppleBackupModule {
    val module = module {
        single<BackupObjectStoreFactory>(qualifier = named(BackupLocalObjectStoreFactoryTag)) {
            val sessions: SessionReadRepository = get()
            AppleFolderBackupObjectStoreFactory(temporaryDirProvider = get()) { expected, updated ->
                val session = sessions.get().first() as? MasterSession.Key
                session?.session?.resolve { get<BackupConfigRepository>() }
                    ?.refreshLocalAccess(expected, updated)?.bind()
            }
        }
        single<BackupObjectStoreFactory> {
            SelectableBackupObjectStoreFactory(
                localFactory = get(qualifier = named(BackupLocalObjectStoreFactoryTag)),
                webDavFactory = WebDavBackupObjectStoreFactory(
                    webDavClientFactory = get(),
                ),
                s3Factory = get<S3BackupObjectStoreFactory>(),
                googleDriveFactory = get<GoogleDriveBackupObjectStoreFactory>(),
            )
        }
    }
}
