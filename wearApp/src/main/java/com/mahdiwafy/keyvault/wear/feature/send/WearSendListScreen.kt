package com.mahdiwafy.keyvault.wear.feature.send

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationEntry
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.send.SendRoute
import com.mahdiwafy.keyvault.feature.send.view.SendViewRouteFactory
import com.mahdiwafy.keyvault.ui.CollectedEffect
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItemAvatar
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import com.mahdiwafy.keyvault.wear.ui.skeletonItems
import kotlin.collections.orEmpty
import org.koin.compose.currentKoinScope

@Composable
fun WearSendListScreen(
    args: SendRoute.Args = SendRoute.Args(),
) {
    val state = wearSendListScreenState(
        args = args,
    )

    val routeFactory = with(currentKoinScope()) {
        get<SendViewRouteFactory>()
    }
    val xd by rememberUpdatedState(LocalNavigationEntry.current.id)
    val controller by rememberUpdatedState(LocalNavigationController.current)
    CollectedEffect(state.sideEffects.showBiometricPromptFlow) {
        val route = routeFactory.create(
            sendId = it.id,
            accountId = it.accountId,
        )
        val intent = NavigationIntent.Composite(
            listOf(
                NavigationIntent.PopById(xd),
                NavigationIntent.NavigateToRoute(route),
            ),
        )
        controller.queue(intent)
//        bs.push(route)
    }

    WearScaffoldScreen(
        title = args.appBar?.title,
    ) { transformationSpec ->
        when (state.content) {
            is WearSendListState.Content.Skeleton -> {
                // Show a bunch of skeleton items, so it makes an impression of a
                // fully loaded screen.
                skeletonItems(
                    transformationSpec = transformationSpec,
                    count = 6,
                )
            }

            else -> {
                val list = (state.content as? WearSendListState.Content.Items)?.list.orEmpty()
                items(
                    items = list,
                    key = { model -> model.id },
                ) { model ->
                    WearSendListItem(
                        modifier = Modifier
                            .fillMaxWidth()
                            .transformedHeight(this, transformationSpec),
                        item = model,
                        transformation = SurfaceTransformation(transformationSpec),
                    )
                }
            }
        }
    }
}
