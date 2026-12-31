package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.model.DPrivilegedApp
import com.mahdiwafy.keyvault.common.service.gpmprivapps.AppPrivilegedAppRepository
import com.mahdiwafy.keyvault.common.service.gpmprivapps.UserPrivilegedAppRepository
import com.mahdiwafy.keyvault.common.usecase.GetPrivilegedApps
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn

/**
 * @author Wafy
 */
class GetPrivilegedAppsImpl(
    private val appPrivilegedAppRepository: AppPrivilegedAppRepository,
    private val userPrivilegedAppRepository: UserPrivilegedAppRepository,
    private val dispatcher: CoroutineContext = Dispatchers.Default,
) : GetPrivilegedApps {
    private val sharedFlow = combine(
        appPrivilegedAppRepository.get(),
        userPrivilegedAppRepository.get(),
    )  { appList, userList ->
        appList + userList
    }
        .map { list ->
            list
                .sorted()
        }
        .flowOn(dispatcher)
        .shareIn(
            scope = GlobalScope,
            started = SharingStarted.WhileSubscribed(5000L),
            replay = 1,
        )

    override fun invoke(): Flow<List<DPrivilegedApp>> = sharedFlow
}
