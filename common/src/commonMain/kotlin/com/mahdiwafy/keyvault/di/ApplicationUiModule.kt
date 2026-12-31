package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardEventBus
import com.mahdiwafy.keyvault.common.service.keyboard.KeyboardShortcutsService
import com.mahdiwafy.keyvault.common.service.keyboard.KeyboardShortcutsServiceHost
import com.mahdiwafy.keyvault.common.service.keyboard.KeyboardShortcutsServiceImpl
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.usecase.MessageHub
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.MessageHubImpl
import com.mahdiwafy.keyvault.common.usecase.impl.WindowCoroutineScopeImpl
import com.mahdiwafy.keyvault.feature.navigation.NavigationRestoreRepository
import com.mahdiwafy.keyvault.feature.navigation.NavigationStackPersistence
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.SupervisorJob
import org.koin.dsl.module
import org.koin.plugin.module.dsl.factory
import org.koin.plugin.module.dsl.single

internal class ApplicationUiModule {
    val module = module {
        single<KeyboardShortcutsServiceImpl>()

        single<KeyboardShortcutsService> {
            get<KeyboardShortcutsServiceImpl>()
        }

        single<KeyboardShortcutsServiceHost> {
            get<KeyboardShortcutsServiceImpl>()
        }

        factory<MessageHub> {
            get<MessageHubImpl>()
        }

        factory<ShowMessage> {
            get<MessageHubImpl>()
        }

        single<MessageHubImpl>()

        single<WindowCoroutineScope> {
            WindowCoroutineScopeImpl(
                scope = GlobalScope,
                showMessage = get(),
            )
        }

        single<ClipboardEventBus>()

        single<NavigationStackPersistence> {
            NavigationStackPersistence(
                store = get<KeyValueStoreFactory>().get(Files.NAV_STACK),
                json = get(),
            )
        }

        single<NavigationRestoreRepository> {
            NavigationRestoreRepository(
                persistence = get(),
                scope = CoroutineScope(SupervisorJob() + Dispatchers.Default),
            )
        }
    }
}
