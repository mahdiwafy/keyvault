package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.crypto.FileEncryptionCodec
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyExpirationService
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyGenerator
import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyImportService
import com.mahdiwafy.keyvault.common.service.crypto.GpgOpenPgpService
import com.mahdiwafy.keyvault.common.service.crypto.GpgOpenPgpVerifier
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.execute.ExecuteCommand
import com.mahdiwafy.keyvault.common.service.execute.impl.ExecuteCommandJvm
import com.mahdiwafy.keyvault.common.service.gpgagent.impl.GpgAgentApprovalWindowMemory
import com.mahdiwafy.keyvault.common.service.http.KeyVaultHttpUserAgent
import com.mahdiwafy.keyvault.common.service.http.configureKeyVaultHttpClient
import com.mahdiwafy.keyvault.common.service.http.proxy.KeyVaultNetworkProxyJvm
import com.mahdiwafy.keyvault.common.service.http.proxy.NetworkProxyState
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.licensekey.EcdsaP256LicenseSignatureVerifier
import com.mahdiwafy.keyvault.common.service.licensekey.LicenseSignatureVerifier
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.session.NetworkProxySessionAccess
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentApprovalWindowMemory
import com.mahdiwafy.keyvault.common.service.text.Base32Service
import com.mahdiwafy.keyvault.common.service.text.Base64Service
import com.mahdiwafy.keyvault.common.service.vault.impl.SessionRepositoryImpl
import com.mahdiwafy.keyvault.common.usecase.CheckWebDavConnection
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildDate
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildRef
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalCachePolicy
import com.mahdiwafy.keyvault.common.usecase.GetSshAgentApprovalWindow
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.ListWebDavDirectory
import com.mahdiwafy.keyvault.common.usecase.NumberFormatter
import com.mahdiwafy.keyvault.common.usecase.UpgradeBackupEncryption
import com.mahdiwafy.keyvault.common.usecase.RunBackupNow
import com.mahdiwafy.keyvault.common.usecase.TestBackupLocation
import com.mahdiwafy.keyvault.common.usecase.impl.CheckWebDavConnectionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ListWebDavDirectoryImpl
import com.mahdiwafy.keyvault.common.usecase.impl.UpgradeBackupEncryptionImpl
import com.mahdiwafy.keyvault.common.usecase.impl.RunBackupNowImpl
import com.mahdiwafy.keyvault.common.usecase.impl.TestBackupLocationImpl
import com.mahdiwafy.keyvault.copy.Base32ServiceJvm
import com.mahdiwafy.keyvault.copy.Base64ServiceJvm
import com.mahdiwafy.keyvault.copy.DateFormatterJvm
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppBuildDateImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppBuildRefImpl
import com.mahdiwafy.keyvault.copy.NumberFormatterJvm
import com.mahdiwafy.keyvault.crypto.FileEncryptionCodecJvm
import com.mahdiwafy.keyvault.crypto.NativeGpgKeyExpirationService
import com.mahdiwafy.keyvault.crypto.NativeGpgKeyGenerator
import com.mahdiwafy.keyvault.crypto.NativeGpgKeyImportService
import com.mahdiwafy.keyvault.crypto.NativeGpgOpenPgpService
import com.mahdiwafy.keyvault.crypto.NativeGpgOpenPgpVerifier
import com.mahdiwafy.keyvault.crypto.PrivateTemporaryDirProvider
import com.mahdiwafy.keyvault.crypto.ssl.installPlatformTrustManager
import com.mahdiwafy.keyvault.platform.util.isRelease
import com.mahdiwafy.keyvault.provider.bitwarden.upload.EncryptedFilePendingUploadService
import com.mahdiwafy.keyvault.provider.bitwarden.upload.EncryptedFilePendingUploadServiceJvm
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientFactory
import com.mahdiwafy.keyvault.provider.bitwarden.transport.BitwardenHttpClientFactoryJvm
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlin.time.Duration
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.koin.dsl.onClose

class GlobalModuleJvm {
    val module = module {

        factory<CoroutineDispatcher>(qualifier = named<DatabaseDispatcher>()) {
            Dispatchers.IO
        }
        single<CoroutineScope>(qualifier = named<ApplicationCoroutineScope>()) {
            CoroutineScope(SupervisorJob() + Dispatchers.Default)
        } onClose { scope ->
            scope?.cancel()
        }
        single<SshAgentApprovalWindowMemory> {
            SshAgentApprovalWindowMemory(
                getSshAgentApprovalWindow = get<GetSshAgentApprovalWindow>(),
                getVaultSession = get<GetVaultSession>(),
                scope = get<CoroutineScope>(qualifier = named<ApplicationCoroutineScope>()),
                getSshAgentApprovalCachePolicy = get<GetSshAgentApprovalCachePolicy>(),
            )
        }
        single<GpgAgentApprovalWindowMemory> {
            GpgAgentApprovalWindowMemory(
                getGpgAgentApprovalWindow = get<GetGpgAgentApprovalWindow>(),
                getVaultSession = get<GetVaultSession>(),
                scope = get<CoroutineScope>(qualifier = named<ApplicationCoroutineScope>()),
                getGpgAgentApprovalCachePolicy = get<GetGpgAgentApprovalCachePolicy>(),
            )
        }
        single<LicenseSignatureVerifier> {
            EcdsaP256LicenseSignatureVerifier()
        }
        single<Base64Service> {
            Base64ServiceJvm()
        }
        single<Base32Service> {
            Base32ServiceJvm()
        }
        single<GetAppBuildDate> {
            GetAppBuildDateImpl(
                formatter = get(),
            )
        }
        single<GetAppBuildRef> {
            GetAppBuildRefImpl()
        }
        single<PrivateTemporaryDirProvider> {
            PrivateTemporaryDirProvider.Default
        }
        // Repositories
        single<FileEncryptionCodec> {
            FileEncryptionCodecJvm(cryptoGenerator = get(), stagingSpoolFactory = get())
        }
        single<EncryptedFilePendingUploadService> {
            EncryptedFilePendingUploadServiceJvm(
                dirProvider = get(),
                fileService = get(),
                fileEncryptionCodec = get(),
                stagingSpoolFactory = get(),
            )
        }
        single<ExecuteCommand> {
            ExecuteCommandJvm()
        }
        single<RunBackupNow> {
            RunBackupNowImpl(
                backupRunService = get(),
            )
        }

        single<UpgradeBackupEncryption> {
            UpgradeBackupEncryptionImpl(
                backupRunService = get(),
            )
        }
        single<CheckWebDavConnection> {
            CheckWebDavConnectionImpl(
                clientFactory = get(),
            )
        }
        single<ListWebDavDirectory> {
            ListWebDavDirectoryImpl(
                clientFactory = get(),
            )
        }
        single<TestBackupLocation> {
            TestBackupLocationImpl(
                backupObjectStoreFactory = get(),
            )
        }
        single<DateFormatter> {
            DateFormatterJvm(
                context = get(),
            )
        }
        single<NumberFormatter> {
            NumberFormatterJvm()
        }
        single<GpgKeyGenerator> {
            NativeGpgKeyGenerator
        }
        single<GpgKeyExpirationService> {
            NativeGpgKeyExpirationService
        }
        single<GpgKeyImportService> {
            NativeGpgKeyImportService
        }
        single<GpgOpenPgpService> {
            NativeGpgOpenPgpService(
                stagingSpoolFactory = get(),
                stagingDirectoryProvider = get(),
            )
        }
        single<GpgOpenPgpVerifier> {
            NativeGpgOpenPgpVerifier
        }
        // Only some platforms have a certificate store that apps can use.
        single<NetworkProxyState> {
            NetworkProxyState(
                sessions = get<SessionRepositoryImpl>().get(),
                sessionAccess = get<NetworkProxySessionAccess>(),
                scope = get<CoroutineScope>(qualifier = named<ApplicationCoroutineScope>()),
            )
        }
        single<KeyVaultNetworkProxyJvm> {
            KeyVaultNetworkProxyJvm(
                state = get<NetworkProxyState>(),
                scope = get<CoroutineScope>(qualifier = named<ApplicationCoroutineScope>()),
            )
        }
        single<BitwardenHttpClientFactory> { BitwardenHttpClientFactoryJvm(get(), get(), getOrNull()) }
        single<HttpClient> {
            val json: Json = get()
            val okHttpClient: OkHttpClient = get()
            HttpClient(OkHttp) {
                engine {
                    preconfigured = okHttpClient
                }
                configureKeyVaultHttpClient(
                    json = json,
                    userAgent = KeyVaultHttpUserAgent.Bitwarden,
                )
            }
        }
        single<HttpClient>(qualifier = named("curl")) {
            val json: Json = get()
            val okHttpClient: OkHttpClient = get()
            HttpClient(OkHttp) {
                engine {
                    preconfigured = okHttpClient
                }
                configureKeyVaultHttpClient(
                    json = json,
                    userAgent = KeyVaultHttpUserAgent.Curl,
                )
            }
        }
        single<OkHttpClient> {
            val networkProxy: KeyVaultNetworkProxyJvm = get()
            val timeouts = with(Duration) { 30.seconds }
            OkHttpClient
                .Builder()
                .installPlatformTrustManager()
                .connectTimeout(timeouts)
                .readTimeout(timeouts)
                .writeTimeout(timeouts)
                .apply(networkProxy::install)
                .apply {
                    if (!isRelease) {
                        val logRepository: LogRepository = get()
                        val logger = HttpLoggingInterceptor.Logger { message ->
    //                        logRepository.post(
    //                            qualifier = named("OkHttp"),
    //                            message = message,
    //                        )
                        }
                        val logging = HttpLoggingInterceptor(logger).apply {
                            level = HttpLoggingInterceptor.Level.BODY
                        }
                        // addInterceptor(logging)
                    }
                }
                .build()
        }
    }
}
