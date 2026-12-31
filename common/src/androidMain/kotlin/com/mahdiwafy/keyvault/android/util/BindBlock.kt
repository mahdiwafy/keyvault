package com.mahdiwafy.keyvault.android.util

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Runs [block] whenever this owner's lifecycle is at least [minimumLifecycleState],
 * cancelling the previous run and starting a new one each time the owner re-enters
 * that state, and cancelling it when the owner drops below.
 *
 * In-repo replacement for the upstream `bindin` library (`com.artemchep.bindin.bindBlock`).
 *
 * @return an unbind function that removes the observer and cancels the running block.
 */
fun LifecycleOwner.bindBlock(
    minimumLifecycleState: Lifecycle.State = Lifecycle.State.STARTED,
    block: suspend CoroutineScope.() -> Unit,
): () -> Unit {
    var wasActive = false
    var job: Job? = null
    val observer = LifecycleEventObserver { source, _ ->
        val isActive = source.lifecycle.currentState >= minimumLifecycleState
        if (isActive && !wasActive) {
            job?.cancel()
            job = lifecycleScope.launch { block() }
        } else if (!isActive) {
            job?.cancel()
            job = null
        }
        wasActive = isActive
    }
    val unbind: () -> Unit = {
        lifecycle.removeObserver(observer)
        job?.cancel()
        job = null
        wasActive = false
    }
    lifecycle.addObserver(observer)
    return unbind
}
