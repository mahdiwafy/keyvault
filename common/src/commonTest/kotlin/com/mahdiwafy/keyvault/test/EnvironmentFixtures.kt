package com.mahdiwafy.keyvault.keyvault.test

import com.mahdiwafy.keyvault.feature.environments.EnvironmentDefinition
import com.mahdiwafy.keyvault.feature.environments.EnvironmentFormat
import com.mahdiwafy.keyvault.feature.environments.EnvironmentPayload

/** A newly written environment, as KeyVault stores one. */
fun environmentPayload(definition: EnvironmentDefinition) = EnvironmentPayload.Decoded(
    definition = definition,
    document = EnvironmentFormat.encode(definition),
    lossless = true,
)
