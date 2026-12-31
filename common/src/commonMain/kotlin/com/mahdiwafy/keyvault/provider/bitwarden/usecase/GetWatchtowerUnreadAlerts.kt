package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DWatchtowerAlert
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerAlerts
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerUnreadAlerts
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetWatchtowerUnreadAlertsImpl(
    private val getWatchtowerAlerts: GetWatchtowerAlerts,
) : GetWatchtowerUnreadAlerts {
    private val sharedFlow = getWatchtowerAlerts()
        .map { alerts ->
            alerts
                .filter { !it.read }
        }

    override fun invoke(): Flow<List<DWatchtowerAlert>> = sharedFlow
}
