package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.crypto.FileEncryptionCodec
import com.mahdiwafy.keyvault.common.service.crypto.GpgOpenPgpService
import com.mahdiwafy.keyvault.crypto.NativeFileEncryptionCodec
import com.mahdiwafy.keyvault.crypto.NativeGpgOpenPgpService
import org.koin.dsl.module

/** Native platform services whose staging implementation remains inside common. */
class NativeCryptoServicesModule {
    val module = module {
        single<FileEncryptionCodec> {
            NativeFileEncryptionCodec(
                cryptoGenerator = get(),
                stagingSpoolFactory = get(),
            )
        }
        single<GpgOpenPgpService> {
            NativeGpgOpenPgpService(
                stagingSpoolFactory = get(),
                stagingDirectoryProvider = get(),
            )
        }
    }
}
