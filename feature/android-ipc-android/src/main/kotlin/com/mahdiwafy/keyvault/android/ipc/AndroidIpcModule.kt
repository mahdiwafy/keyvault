package com.mahdiwafy.keyvault.android.ipc

import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.androidipc.AndroidIpcRegistrationService
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import org.koin.dsl.module

class AndroidIpcModule {
    val module = module {
        single {
            AndroidIpcRegistrationRepository(
                store = get<KeyValueStoreFactory>().get(Files.ANDROID_IPC),
                json = get(),
                context = get(),
            )
        }
        single<AndroidIpcRegistrationService> {
            get<AndroidIpcRegistrationRepository>()
        }
    }
}
