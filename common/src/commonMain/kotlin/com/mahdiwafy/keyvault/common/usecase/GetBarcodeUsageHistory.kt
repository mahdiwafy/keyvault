package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DBarcodeUsageHistory
import kotlinx.coroutines.flow.Flow

interface GetBarcodeUsageHistory : (String) -> Flow<DBarcodeUsageHistory?>
