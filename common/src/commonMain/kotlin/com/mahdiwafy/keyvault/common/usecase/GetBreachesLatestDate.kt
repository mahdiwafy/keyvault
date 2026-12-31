package com.mahdiwafy.keyvault.common.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface GetBreachesLatestDate : () -> Flow<LocalDate?>
