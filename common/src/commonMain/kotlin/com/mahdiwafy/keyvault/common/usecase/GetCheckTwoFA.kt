package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

interface GetCheckTwoFA : () -> Flow<Boolean>
