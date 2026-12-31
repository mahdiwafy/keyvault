package com.mahdiwafy.keyvault.feature.servicedirectory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** @param key follows the same rules as the key of [produceScreenState]. */
@Composable
internal fun <Model> produceServiceDirectoryViewState(
    key: String,
    model: Model,
): Loadable<ServiceDirectoryViewState<Model>> = produceScreenState(
    key = key,
    initial = Loadable.Loading,
) {
    serviceDirectoryViewStateProducer(
        model = model,
    )
}

internal fun <Model> RememberStateFlowScope.serviceDirectoryViewStateProducer(
    model: Model,
): Flow<Loadable<ServiceDirectoryViewState<Model>>> {
    val state = ServiceDirectoryViewState(
        model = model,
        onClose = {
            navigatePopSelf()
        },
    )
    return flowOf(Loadable.Ok(state))
}
