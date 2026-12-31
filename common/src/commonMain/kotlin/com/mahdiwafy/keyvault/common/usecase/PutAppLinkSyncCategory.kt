package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DAppLinkSyncCategory

/**
 * Turns the sync of a category of records with the linked apps on or off, on this device
 * only. Records that do not sync stay on this device; once the sync is on again, the
 * newest edit of each record wins.
 */
interface PutAppLinkSyncCategory : (DAppLinkSyncCategory, Boolean) -> IO<Unit>
