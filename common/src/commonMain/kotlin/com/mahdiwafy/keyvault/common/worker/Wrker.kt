package com.mahdiwafy.keyvault.common.worker

import com.mahdiwafy.keyvault.platform.lifecycle.LeLifecycleState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

interface Wrker {
    fun start(
        scope: CoroutineScope,
        flow: Flow<LeLifecycleState>,
    )
}
