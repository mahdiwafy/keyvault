package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

/**
 * Emits the largest attachment, in bytes, that the setting to keep
 * every attachment offline makes a copy of.
 */
interface GetAttachmentsOfflineMaxSize : () -> Flow<Long>
