package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow

interface GetAutofillRespectAutofillOff : () -> Flow<Boolean>
