package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerUnreadAlerts
import com.mahdiwafy.keyvault.common.usecase.GetWatchtowerUnreadCount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/**
 * @author Wafy
 */
class GetWatchtowerUnreadCountImpl(
    private val getWatchtowerUnreadAlerts: GetWatchtowerUnreadAlerts,
    private val getProfiles: GetProfiles,
) : GetWatchtowerUnreadCount {
    private val sharedFlow = combine(
        getProfiles()
            .map { profiles ->
                profiles
                    .associateBy { it.accountId }
            },
        getWatchtowerUnreadAlerts(),
    ) { profiles, unreadAlerts ->
        unreadAlerts
            .count { alert ->
                val profile = profiles[alert.accountId.id]
                profile?.hidden == false
            }
    }

    override fun invoke(): Flow<Int> = sharedFlow

}
