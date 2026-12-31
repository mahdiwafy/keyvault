package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

interface GetCheckPasskeys : () -> Flow<Boolean>
