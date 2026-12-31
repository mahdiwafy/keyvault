package com.mahdiwafy.keyvault.feature.environments.mounts

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.LinkOff
import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AgentStatus
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMount
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMountStatus
import com.mahdiwafy.keyvault.common.service.cli.agent.CliAgentHost
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentMounts
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentRepository
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentSummary
import com.mahdiwafy.keyvault.common.usecase.CopyText
import com.mahdiwafy.keyvault.feature.confirmation.ConfirmationRouteFactory
import com.mahdiwafy.keyvault.feature.confirmation.createConfirmationDialogIntent
import com.mahdiwafy.keyvault.feature.environments.mount.EnvironmentMountRoute
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRoute
import com.mahdiwafy.keyvault.feature.localization.wrap
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.copy
import com.mahdiwafy.keyvault.res.environments_mount_disable
import com.mahdiwafy.keyvault.res.environments_mount_open_environment
import com.mahdiwafy.keyvault.res.environments_mounts_error_unavailable
import com.mahdiwafy.keyvault.res.error_failed_unknown
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.buildContextItems
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.koin.compose.currentKoinScope

@Composable
fun produceEnvironmentMountsState(
): Loadable<EnvironmentMountsState> = with(currentKoinScope()) {
    produceEnvironmentMountsState(
        environmentRepository = get(),
        environmentMounts = get(),
        cliAgentHost = get(),
        confirmationRouteFactory = get(),
    )
}

@Composable
fun produceEnvironmentMountsState(
    environmentRepository: EnvironmentRepository,
    environmentMounts: EnvironmentMounts,
    cliAgentHost: CliAgentHost,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Loadable<EnvironmentMountsState> = produceScreenState(
    key = "environment_mounts",
    initial = Loadable.Loading,
    args = arrayOf(),
) {
    environmentMountsStateProducer(
        environmentRepository = environmentRepository,
        environmentMounts = environmentMounts,
        cliAgentHost = cliAgentHost,
        confirmationRouteFactory = confirmationRouteFactory,
    )
}

suspend fun RememberStateFlowScope.environmentMountsStateProducer(
    environmentRepository: EnvironmentRepository,
    environmentMounts: EnvironmentMounts,
    cliAgentHost: CliAgentHost,
    confirmationRouteFactory: ConfirmationRouteFactory,
): Flow<Loadable<EnvironmentMountsState>> {
    val agentFailedNote = SimpleNote(
        text = translate(Res.string.environments_mounts_error_unavailable),
        type = SimpleNote.Type.ERROR,
    )
    val disableEnvironmentMount = createDisableEnvironmentMount(
        environmentMounts = environmentMounts,
        confirmationRouteFactory = confirmationRouteFactory,
    )

    val copier = copier()
    return combine(
        environmentRepository.state,
        environmentMounts.state,
        cliAgentHost.status,
    ) { catalog, mountsState, agentStatus ->
        val items = mountsState.mounts
            .filter { it.enabled }
            .map { mount ->
                val environment = catalog.environments
                    .firstOrNull { it.id == mount.environmentId }
                createMountItem(
                    mount = mount,
                    environment = environment,
                    status = mountsState.statuses[mount.id] ?: EnvironmentMountStatus.Pending,
                    copier = copier,
                    onOpen = { navigate(it) },
                    onDisable = disableEnvironmentMount,
                )
            }
            .mapListShape()
            .toPersistentList()
        val agentFailed = items.isNotEmpty() &&
                agentStatus == AgentStatus.Failed
        val notes = if (agentFailed) {
            persistentListOf(agentFailedNote)
        } else {
            persistentListOf()
        }
        val primaryAction = if (catalog.environments.isNotEmpty()) {
            onClick {
                val route = EnvironmentMountRoute()
                val intent = NavigationIntent.NavigateToRoute(route)
                navigate(intent)
            }
        } else {
            null
        }
        val content = EnvironmentMountsState(
            notes = notes,
            items = items,
            primaryAction = primaryAction,
        )
        Loadable.Ok(content)
    }
}

private fun createMountItem(
    mount: EnvironmentMount,
    environment: EnvironmentSummary?,
    status: EnvironmentMountStatus,
    copier: CopyText,
    onOpen: (NavigationIntent) -> Unit,
    onDisable: (EnvironmentMount) -> Unit,
): EnvironmentMountsState.Item {
    val dropdown = createEnvironmentMountDropdown(
        mount = mount,
        copier = copier,
        onOpen = environment?.let {
            // lambda
            {
                val route = VaultViewRoute(
                    itemId = environment.id,
                    accountId = environment.accountId,
                )
                val intent = NavigationIntent.NavigateToRoute(route)
                onOpen(intent)
            }
        },
        onDisable = onDisable,
    )
    return EnvironmentMountsState.Item(
        key = mount.id,
        path = mount.path,
        environmentName = environment?.name,
        status = status,
        dropdown = dropdown,
    )
}

/**
 * Returns a callback that asks to confirm, then disables a local
 * `.env` file. A failure is reported with a toast.
 */
internal suspend fun RememberStateFlowScope.createDisableEnvironmentMount(
    environmentMounts: EnvironmentMounts,
    confirmationRouteFactory: ConfirmationRouteFactory,
): (EnvironmentMount) -> Unit {
    val disableTitle = translate(Res.string.environments_mount_disable)
    val errorText = translate(Res.string.error_failed_unknown)
    return { mount ->
        val intent = createConfirmationDialogIntent(
            confirmationRouteFactory = confirmationRouteFactory,
            icon = icon(Icons.Outlined.LinkOff),
            title = disableTitle,
            message = mount.path,
        ) {
            action {
                try {
                    environmentMounts.disable(mount.id)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    val msg = ToastMessage(
                        type = ToastMessage.Type.ERROR,
                        title = errorText,
                    )
                    message(msg)
                }
            }
        }
        navigate(intent)
    }
}

/**
 * The actions of a local `.env` file: copy its path, open its
 * environment unless [onOpen] is `null`, and disable it.
 */
internal fun createEnvironmentMountDropdown(
    mount: EnvironmentMount,
    copier: CopyText,
    onOpen: (() -> Unit)?,
    onDisable: (EnvironmentMount) -> Unit,
) = buildContextItems {
    section {
        this += copier.FlatItemAction(
            title = Res.string.copy.wrap(),
            value = mount.path,
        )
        if (onOpen != null) {
            this += FlatItemAction(
                id = "environment.mount.${mount.id}.open",
                icon = Icons.Outlined.Code,
                title = Res.string.environments_mount_open_environment.wrap(),
                onClick = onOpen,
            )
        }
    }
    section {
        this += FlatItemAction(
            id = "environment.mount.${mount.id}.disable",
            icon = Icons.Outlined.LinkOff,
            title = Res.string.environments_mount_disable.wrap(),
            danger = true,
            onClick = {
                onDisable(mount)
            },
        )
    }
}
