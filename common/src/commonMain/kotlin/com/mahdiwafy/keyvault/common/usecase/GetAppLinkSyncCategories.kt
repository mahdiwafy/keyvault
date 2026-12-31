package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DAppLinkSyncCategory
import kotlinx.coroutines.flow.Flow

/** Returns whether this device syncs each category of records with its linked apps. */
interface GetAppLinkSyncCategories : () -> Flow<Map<DAppLinkSyncCategory, Boolean>>
