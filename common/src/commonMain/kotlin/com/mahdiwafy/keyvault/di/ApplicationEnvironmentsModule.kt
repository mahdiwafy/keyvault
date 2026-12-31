package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.environment.EnvironmentAccess
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentAccessImpl
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentBrokerHandler
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentDirectoryAccess
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMcp
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMcpBrokerHandler
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMcpHost
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMcpImpl
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMountBrokerHandler
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMounts
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMountsHost
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMountsImpl
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentRepository
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentRepositoryImpl
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentSessionAccess
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentSessionDependencies
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentSessionTracker
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentVault
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import org.koin.core.scope.Scope
import org.koin.dsl.binds
import org.koin.dsl.module
import org.koin.dsl.onClose

private class EnvironmentApplicationScope {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
}

class ApplicationEnvironmentsModule {
    val module = module {
        single { EnvironmentApplicationScope() } onClose { it?.scope?.cancel() }
        single<EnvironmentSessionAccess> {
            EnvironmentSessionAccess { key ->
                key.session.resolve {
                    EnvironmentSessionDependencies(
                        getCiphers = get(),
                        getProfiles = get(),
                        getCollections = get(),
                        addCipher = get(),
                        trashCipher = get(),
                        scope = requireNotNull(getSource<VaultScopeSource>()).coroutineScope,
                    )
                }
            }
        }
        single { EnvironmentVault(getVaultSession = get(), sessionAccess = get()) }
        single {
            val settings = get<SettingsReadRepository>()
            EnvironmentAccessImpl(
                vault = get(), getVaultSession = get(), cryptoGenerator = get(),
                scope = get<EnvironmentApplicationScope>().scope,
                mcpApprovalCacheConfig = settings.getEnvironmentsMcpApprovalCacheConfig(),
                approvalTimeout = { settings.getEnvironmentsMcpApprovalTimeout().first() },
            )
        } binds arrayOf(EnvironmentAccess::class)
        single {
            EnvironmentMountsImpl(
                vault = get(), access = get(), cryptoGenerator = get(), storeFactory = get(), json = get(),
                scope = get<EnvironmentApplicationScope>().scope,
            )
        } binds arrayOf(EnvironmentMounts::class, EnvironmentMountsHost::class)
        single {
            EnvironmentMcpImpl(
                access = get(), storeFactory = get(), json = get(),
                scope = get<EnvironmentApplicationScope>().scope,
            )
        } binds arrayOf(EnvironmentMcp::class, EnvironmentMcpHost::class)
        single {
            EnvironmentSessionTracker(
                getVaultSession = get(), sessionAccess = get(), access = get(), mounts = get(),
                scope = get<EnvironmentApplicationScope>().scope,
            )
        }
        single {
            EnvironmentRepositoryImpl(vault = get(), access = get(), mounts = get(), tracker = get())
        } binds arrayOf(EnvironmentRepository::class)
    }
}

/** The handler of the private environment requests of one agent connection. */
internal fun Scope.environmentBrokerHandler(
    directoryAccess: EnvironmentDirectoryAccess,
) = EnvironmentBrokerHandler(
    mcp = EnvironmentMcpBrokerHandler(
        vault = get(), repository = get(), access = get(), mounts = get(), mcp = get(),
    ),
    mounts = EnvironmentMountBrokerHandler(
        vault = get(), repository = get(), access = get(), mounts = get(), directoryAccess = directoryAccess,
    ),
)
