package com.mahdiwafy.keyvault.copy

import kotlinx.coroutines.flow.Flow

interface CopyEventsSource {
    val copyEvents: Flow<Unit>
}
