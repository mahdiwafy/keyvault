package com.mahdiwafy.keyvault.common.service.agent

import com.mahdiwafy.keyvault.common.model.DSecret

/** Checks item state only; protocol-specific key validation is handled separately. */
fun DSecret.isEligibleForAgent(): Boolean = !deleted && !archived
