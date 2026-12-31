package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineNetwork
import kotlinx.coroutines.flow.Flow

/**
 * Emits the networks over which the setting to keep every attachment
 * offline downloads its copies.
 */
interface GetAttachmentsOfflineNetwork : () -> Flow<AttachmentsOfflineNetwork>
