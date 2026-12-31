package com.mahdiwafy.keyvault.common.service.autofill

import kotlinx.coroutines.flow.Flow

interface AutofillService {
    fun status(): Flow<AutofillServiceStatus>
}
