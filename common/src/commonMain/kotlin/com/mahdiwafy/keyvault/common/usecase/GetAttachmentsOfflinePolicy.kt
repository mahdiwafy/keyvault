package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineAll
import kotlinx.coroutines.flow.Flow

/**
 * Emits the setting that keeps every attachment offline, with
 * its maximum size.
 */
interface GetAttachmentsOfflinePolicy : () -> Flow<AttachmentsOfflineAll>
