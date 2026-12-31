package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import kotlin.time.Instant

/**
 * Removes the SSH agent, GPG agent and CLI agent request log
 * entries created before the given instant.
 */
interface RemoveAgentHistoryOlderThan : (Instant) -> IO<Unit>
