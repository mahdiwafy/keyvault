package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DSecret

/**
 * Merges selected items. 
 *
 * If any input is an environment or carries an environment
 * payload, all inputs must belong to the same account; otherwise throws [IllegalArgumentException].
 */
interface CipherMerge : (List<DSecret>) -> DSecret
