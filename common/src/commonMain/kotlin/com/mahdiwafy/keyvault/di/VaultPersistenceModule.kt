package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.attachment.offline.AttachmentOfflineRepository
import com.mahdiwafy.keyvault.common.service.attachment.offline.impl.AttachmentOfflineRepositoryImpl
import com.mahdiwafy.keyvault.common.service.filter.repo.CipherFilterRepository
import com.mahdiwafy.keyvault.common.service.filter.repo.impl.CipherFilterRepositoryImpl
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.GpgKeyserverStateRepository
import com.mahdiwafy.keyvault.common.service.gpgkeyserver.impl.GpgKeyserverStateRepositoryImpl
import com.mahdiwafy.keyvault.common.service.gpmprivapps.AppPrivilegedAppRepository
import com.mahdiwafy.keyvault.common.service.gpmprivapps.AppPrivilegedAppRepositoryImpl
import com.mahdiwafy.keyvault.common.service.gpmprivapps.UserPrivilegedAppRepository
import com.mahdiwafy.keyvault.common.service.gpmprivapps.UserPrivilegedAppRepositoryImpl
import com.mahdiwafy.keyvault.common.service.hibp.HibpRepository
import com.mahdiwafy.keyvault.common.service.hibp.impl.HibpRepositoryImpl
import com.mahdiwafy.keyvault.common.service.settings.VaultSettingsReadRepository
import com.mahdiwafy.keyvault.common.service.settings.VaultSettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.service.settings.impl.VaultSettingsRepositoryImpl
import com.mahdiwafy.keyvault.common.service.urlblock.UrlBlockRepository
import com.mahdiwafy.keyvault.common.service.urlblock.UrlBlockRepositoryImpl
import com.mahdiwafy.keyvault.common.service.urloverride.UrlOverrideRepository
import com.mahdiwafy.keyvault.common.service.urloverride.UrlOverrideRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCipherRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenCollectionRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenEquivalentDomainRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenFolderRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenMetaRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenOrganizationRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenProfileRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenSendRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.BitwardenTokenRepositoryImpl
import com.mahdiwafy.keyvault.core.store.bitwarden.ServiceTokenRepositoryImpl
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenCipherRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenCollectionRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenDomainRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenFolderRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenMetaRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenOrganizationRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenProfileRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenSendRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.BitwardenTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.repository.ServiceTokenRepository
import com.mahdiwafy.keyvault.provider.bitwarden.usecase.util.ModifyDatabase
import com.mahdiwafy.keyvault.common.service.editor.EditorDraftStore
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped

internal class VaultPersistenceModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<VaultSettingsRepositoryImpl>()

            scoped<VaultSettingsReadRepository> {
                get<VaultSettingsRepositoryImpl>()
            }

            scoped<VaultSettingsReadWriteRepository> {
                get<VaultSettingsRepositoryImpl>()
            }

            scoped<HibpRepositoryImpl>() bind HibpRepository::class

            scoped<ModifyDatabase>()
            scoped<EditorDraftStore>()

            scoped<GpgKeyserverStateRepository> {
                GpgKeyserverStateRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<AttachmentOfflineRepository> {
                AttachmentOfflineRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<CipherFilterRepository> {
                CipherFilterRepositoryImpl(
                    context = get(),
                    databaseManager = get(),
                    json = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<UrlOverrideRepository> {
                UrlOverrideRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                    recorder = get(),
                )
            }

            scoped<UserPrivilegedAppRepository> {
                UserPrivilegedAppRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                    recorder = get(),
                )
            }

            scoped<AppPrivilegedAppRepository> {
                AppPrivilegedAppRepositoryImpl(
                    privilegedAppsService = get(),
                    json = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<UrlBlockRepository> {
                UrlBlockRepositoryImpl(
                    vaultDatabaseManager = get(),
                    exposedDatabaseManager = get(),
                    dispatcher = databaseDispatcher(),
                    recorder = get(),
                )
            }

            scoped<BitwardenTokenRepository> {
                BitwardenTokenRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<ServiceTokenRepository> {
                ServiceTokenRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenSendRepository> {
                BitwardenSendRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenCipherRepository> {
                BitwardenCipherRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenCollectionRepository> {
                BitwardenCollectionRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenOrganizationRepository> {
                BitwardenOrganizationRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenDomainRepository> {
                BitwardenEquivalentDomainRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenFolderRepository> {
                BitwardenFolderRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenProfileRepository> {
                BitwardenProfileRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }

            scoped<BitwardenMetaRepository> {
                BitwardenMetaRepositoryImpl(
                    databaseManager = get(),
                    dispatcher = databaseDispatcher(),
                )
            }
        }
    }
}
