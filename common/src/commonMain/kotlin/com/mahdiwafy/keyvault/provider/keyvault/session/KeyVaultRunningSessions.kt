package com.mahdiwafy.keyvault.provider.keyvault.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

/**
 * The sessions of a session manager that run, and whether they [close for good][closing]: a
 * session that registers after that is closed before it runs, so it says nothing to its peer.
 */
internal class KeyVaultRunningSessions {
    private val running = MutableStateFlow<Set<KeyVaultPeerSession>>(emptySet())

    private val closingSink = MutableStateFlow(false)

    /** `true` once [closeAll] was called: no connection is made or taken after it. */
    val closing: StateFlow<Boolean> = closingSink.asStateFlow()

    /** The sessions that run now. */
    val sessions: Set<KeyVaultPeerSession> get() = running.value

    /** Runs [block] with [session] listed; closes the session first if the sessions close already. */
    suspend fun <T> register(session: KeyVaultPeerSession, block: suspend () -> T): T {
        running.update { it + session }
        try {
            // Read after it is listed, as closeAll reads the list after it sets closing: one
            // of the two closes it.
            if (closing.value) session.close()
            return block()
        } finally {
            running.update { it - session }
        }
    }

    /**
     * Ends every running session, telling each peer, and waits until they are gone; any that
     * registers later is closed at once.
     */
    suspend fun closeAll() {
        closingSink.value = true
        val sessions = running.value
        sessions.forEach { it.close() }
        awaitGone(sessions)
    }

    /** Waits until none of the sessions with [peerId] that run now runs; a later one does not count. */
    suspend fun awaitEnded(peerId: String) {
        awaitGone(running.value.filterTo(mutableSetOf()) { it.peerId == peerId })
    }

    private suspend fun awaitGone(sessions: Set<KeyVaultPeerSession>) {
        running.first { current -> sessions.none { it in current } }
    }
}
