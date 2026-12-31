package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.MasterKdf
import kotlin.time.Duration

/**
 * Derives a master key once with the given key derivation, as
 * an unlock does, and returns how long it took.
 */
interface MeasureMasterKdfUseCase : (MasterKdf.Argon2id) -> IO<Duration>
