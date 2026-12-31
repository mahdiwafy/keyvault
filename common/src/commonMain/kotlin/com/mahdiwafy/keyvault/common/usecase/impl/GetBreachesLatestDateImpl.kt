package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.service.hibp.breaches.all.BreachesLocalDataSource
import com.mahdiwafy.keyvault.common.usecase.GetBreachesLatestDate
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

class GetBreachesLatestDateImpl(
    private val breachesLocalDataSource: BreachesLocalDataSource,
) : GetBreachesLatestDate {
    override fun invoke(): Flow<LocalDate?> = breachesLocalDataSource
        .getLatestDate()
}
