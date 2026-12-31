package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentDirProvider
import com.mahdiwafy.keyvault.common.service.attachment.offline.OfflineAttachmentDirProviderApple
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionHost
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionStreams
import com.mahdiwafy.keyvault.common.service.browser.UnsupportedBrowserExtension
import com.mahdiwafy.keyvault.common.service.notification.NotificationRepository
import com.mahdiwafy.keyvault.common.service.notification.impl.NotificationRepositoryApple
import com.mahdiwafy.keyvault.common.service.permission.PermissionService
import com.mahdiwafy.keyvault.copy.PermissionServiceApple
import com.mahdiwafy.keyvault.provider.bitwarden.upload.EncryptedFilePendingUploadService
import com.mahdiwafy.keyvault.provider.bitwarden.upload.EncryptedFilePendingUploadServiceApple
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProvider
import com.mahdiwafy.keyvault.provider.bitwarden.upload.PendingUploadDirProviderApple
import com.mahdiwafy.keyvault.util.networkcost.AppleNetworkCostMonitor
import com.mahdiwafy.keyvault.util.networkcost.NetworkCostMonitor
import org.koin.dsl.binds
import org.koin.dsl.module

/** Platform services with one Apple implementation, shared by the iOS and macOS roots. */
class ApplePlatformServicesModule {
    val module = module {
        includes(AppleTemporaryStorageModule().module)
        single<PendingUploadDirProvider> {
            PendingUploadDirProviderApple(directories = get())
        }
        single<OfflineAttachmentDirProvider> {
            OfflineAttachmentDirProviderApple(directories = get())
        }
        single<EncryptedFilePendingUploadService> {
            EncryptedFilePendingUploadServiceApple(
                dirProvider = get(),
                fileService = get(),
                fileEncryptionCodec = get(),
                stagingSpoolFactory = get(),
            )
        }
        single<NotificationRepository> {
            NotificationRepositoryApple()
        }
        single<NetworkCostMonitor> {
            AppleNetworkCostMonitor()
        }
        single<PermissionService> {
            PermissionServiceApple(
                windowCoroutineScope = get(),
            )
        }
        // Only the desktop app serves browser extensions.
        single { UnsupportedBrowserExtension } binds arrayOf(
            BrowserExtensionService::class,
            BrowserExtensionHost::class,
            BrowserExtensionStreams::class,
        )
    }
}
