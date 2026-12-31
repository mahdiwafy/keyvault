package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.AppFont
import kotlinx.coroutines.flow.Flow

interface GetFont : () -> Flow<AppFont?>
