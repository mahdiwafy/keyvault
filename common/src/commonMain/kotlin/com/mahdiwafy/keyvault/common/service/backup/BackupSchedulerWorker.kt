package com.mahdiwafy.keyvault.common.service.backup

import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.service.session.BackupConfigSessionAccess
import com.mahdiwafy.keyvault.common.service.vault.SessionReadRepository
import com.mahdiwafy.keyvault.common.worker.Wrker
import com.mahdiwafy.keyvault.platform.lifecycle.LeLifecycleState
import com.mahdiwafy.keyvault.platform.lifecycle.onState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn

/**
 * Active-app lifecycle worker that observes schedule state
 * and triggers [BackupRunService.runAutomatic].
 */
@OptIn(FlowPreview::class)
class BackupSchedulerWorker(
    private val sessionReadRepository: SessionReadRepository,
    private val getBackupConfigRepository: BackupConfigSessionAccess,
    private val runAutomatic: suspend () -> Unit,
) : Wrker {
    constructor(
        sessionReadRepository: SessionReadRepository,
        backupRunService: BackupRunService,
        getBackupConfigRepository: BackupConfigSessionAccess,
    ) : this(
        sessionReadRepository = sessionReadRepository,
        getBackupConfigRepository = getBackupConfigRepository,
        runAutomatic = {
            backupRunService.runAutomatic()
        },
    )

    override fun start(
        scope: CoroutineScope,
        flow: Flow<LeLifecycleState>,
    ) {
        flow
            .onState(LeLifecycleState.STARTED) {
                automaticBackupScheduleStateFlow(
                    sessionReadRepository = sessionReadRepository,
                    getBackupConfigRepository = getBackupConfigRepository,
                )
                    .debounce(AutomaticBackupPolicy.DEBOUNCE_DELAY_MS)
                    .filter { it.shouldRun }
                    .collect {
                        runAutomatic()
                    }
            }
            .launchIn(scope)
    }
}
