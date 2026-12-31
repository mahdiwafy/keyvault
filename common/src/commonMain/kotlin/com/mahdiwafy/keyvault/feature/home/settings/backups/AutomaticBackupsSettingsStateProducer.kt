package com.mahdiwafy.keyvault.feature.home.settings.backups

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.backup.BackupConfig
import com.mahdiwafy.keyvault.common.service.backup.BackupConfigRepository
import com.mahdiwafy.keyvault.common.service.backup.canUpgradeEncryption
import com.mahdiwafy.keyvault.common.service.backup.sanitized
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.UpgradeBackupEncryption
import com.mahdiwafy.keyvault.common.usecase.RunBackupNow
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.organization.OrganizationConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.organization.OrganizationConfirmationRoute
import com.mahdiwafy.keyvault.feature.imports.ImportRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.compose.currentKoinScope

@Composable
fun produceAutomaticBackupsSettingsScreenState(): Loadable<AutomaticBackupsSettingsState> =
    with(currentKoinScope()) {
        produceAutomaticBackupsSettingsScreenState(
            backupConfigRepository = get(),
            runBackupNow = get(),
            upgradeBackupEncryption = get(),
            getAccounts = get(),
        )
    }

@Composable
fun produceAutomaticBackupsSettingsScreenState(
    backupConfigRepository: BackupConfigRepository,
    runBackupNow: RunBackupNow,
    upgradeBackupEncryption: UpgradeBackupEncryption,
    getAccounts: GetAccounts,
): Loadable<AutomaticBackupsSettingsState> = produceScreenState(
    key = "settings_automatic_backups",
    initial = Loadable.Loading,
    args = arrayOf(
        backupConfigRepository,
        runBackupNow,
        upgradeBackupEncryption,
        getAccounts,
    ),
) {
    automaticBackupsSettingsStateProducer(
        backupConfigRepository = backupConfigRepository,
        runBackupNow = runBackupNow,
        upgradeBackupEncryption = upgradeBackupEncryption,
        getAccounts = getAccounts,
    )
}

suspend fun RememberStateFlowScope.automaticBackupsSettingsStateProducer(
    backupConfigRepository: BackupConfigRepository,
    runBackupNow: RunBackupNow,
    upgradeBackupEncryption: UpgradeBackupEncryption,
    getAccounts: GetAccounts,
): Flow<Loadable<AutomaticBackupsSettingsState>> {
    suspend fun confirmUpgradeEncryption() {
        val route = registerRouteResultReceiver(
            route = ConfirmationRoute(
                args = ConfirmationRoute.Args(
                    title = translate(Res.string.pref_item_automatic_backups_upgrade_title),
                    message = translate(Res.string.pref_item_automatic_backups_upgrade_message),
                ),
            ),
        ) { result ->
            if (result is ConfirmationResult.Confirm) {
                upgradeBackupEncryption().launchIn(appScope)
            }
        }
        navigate(NavigationIntent.NavigateToRoute(route))
    }

    suspend fun confirmDisable() {
        val route = registerRouteResultReceiver(
            route = ConfirmationRoute(
                args = ConfirmationRoute.Args(
                    title = translate(Res.string.pref_item_automatic_backups_disable_title),
                    message = translate(Res.string.pref_item_automatic_backups_disable_message),
                ),
            ),
        ) { result ->
            if (result is ConfirmationResult.Confirm) {
                backupConfigRepository
                    .setConfig(BackupConfig())
                    .launchIn(appScope)
            }
        }
        navigate(NavigationIntent.NavigateToRoute(route))
    }

    fun navigateToImport(accountId: String) {
        val route = ImportRoute(
            args = ImportRoute.Args(
                accountId = AccountId(accountId),
                configuredBackup = true,
            ),
        )
        navigate(NavigationIntent.NavigateToRoute(route))
    }

    suspend fun importFromBackup() {
        val accounts = getAccounts().first()
        accounts.singleOrNull()?.let { account ->
            navigateToImport(account.accountId())
            return
        }
        // A backup holds every account, but an import writes into one.
        val route = registerRouteResultReceiver(
            route = OrganizationConfirmationRoute(
                args = OrganizationConfirmationRoute.Args(
                    decor = OrganizationConfirmationRoute.Args.Decor(
                        title = translate(Res.string.pref_item_automatic_backups_import_account_title),
                        icon = Icons.Outlined.SystemUpdateAlt,
                    ),
                    flags = OrganizationConfirmationRoute.Args.HIDE_ORGANIZATION or
                        OrganizationConfirmationRoute.Args.HIDE_COLLECTION or
                        OrganizationConfirmationRoute.Args.HIDE_FOLDER,
                ),
            ),
        ) { result ->
            if (result is OrganizationConfirmationResult.Confirm) {
                navigateToImport(result.accountId)
            }
        }
        navigate(NavigationIntent.NavigateToRoute(route))
    }

    // Created once so status ticks during a run do not change callback identity.
    val onSetupClick = {
        navigate(NavigationIntent.NavigateToRoute(AutomaticBackupsSetupRoute))
    }
    val onRetentionChange: (Int) -> Unit = { maxSnapshots ->
        backupConfigRepository.setRetention(maxSnapshots).launchIn(appScope)
    }
    val onRunNow: () -> Unit = {
        runBackupNow()
            .launchIn(appScope)
    }
    val onImport = onClick(::importFromBackup)
    val onUpgradeEncryption = onClick(::confirmUpgradeEncryption)
    val onDisableClick = onClick(::confirmDisable)
    return combine(
        backupConfigRepository.getConfig(),
        backupConfigRepository.getStatus(),
    ) { config, status ->
        val settings = config.sanitized()
        // Portable settings changes wait for the active run to finish.
        val canEdit = !isPortable || status.currentRun == null
        AutomaticBackupsSettingsState(
            config = settings,
            needsSetup = isPortable && settings.enabled && !settings.isEnrolled,
            status = status,
            onSetupClick = onSetupClick,
            onRetentionChange = onRetentionChange.takeIf { canEdit },
            onRunNow = onRunNow,
            onImport = onImport,
            canUpgradeEncryption = status.canUpgradeEncryption(config),
            onUpgradeEncryption = onUpgradeEncryption.takeIf { status.currentRun == null },
            onDisableClick = onDisableClick.takeIf { canEdit },
        )
    }
        .map { state ->
            Loadable.Ok(state)
        }
        .stateIn(screenScope)
}
