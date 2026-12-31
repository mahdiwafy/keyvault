package com.mahdiwafy.keyvault.common.service.passkey

import com.mahdiwafy.keyvault.di.VaultSessionScope
import com.mahdiwafy.keyvault.di.resolveOrCancel
import com.mahdiwafy.keyvault.util.windowspasskeys.WindowsPasskeyBridge
import com.mahdiwafy.keyvault.util.windowspasskeys.WindowsPasskeys
import kotlinx.coroutines.GlobalScope
import org.koin.dsl.module
import org.koin.plugin.module.dsl.scoped

class WindowsPasskeyModule {
    val module = module {
        scope<VaultSessionScope> {
            scoped<WindowsPasskeyVault>()
        }
        single {
            WindowsPasskeyVaultAccess { session ->
                session.session.resolveOrCancel { get<WindowsPasskeyVault>() }
            }
        }
        single<WindowsPasskeyBridge> { WindowsPasskeys }
        single {
            WindowsPasskeyService(
                getVaultSession = get(),
                vaultAccess = get(),
                vaultSessionLocker = get(),
                authenticator = get(),
                showMessage = get(),
                bridge = get(),
                scope = GlobalScope,
            )
        }
    }
}
