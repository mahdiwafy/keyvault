package com.mahdiwafy.keyvault.apple.send

import androidx.compose.ui.graphics.Color
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.CoreControllers
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.newHeadlessStateFlowScope
import com.mahdiwafy.keyvault.apple.core.sessionKoin
import com.mahdiwafy.keyvault.apple.dialog.DialogController
import com.mahdiwafy.keyvault.apple.vault.appleCipherLinkInfoExtractors
import com.mahdiwafy.keyvault.feature.home.vault.screen.content.cipherContentServices
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.send.view.SendViewState
import com.mahdiwafy.keyvault.feature.send.view.sendViewScreenStateProducer
import com.mahdiwafy.keyvault.platform.LeContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.Flow
import org.koin.core.scope.Scope

internal class SendDetailController(
    private val ctx: CoreContext,
    private val dialogController: DialogController,
) {
    /**
     * Defaults to the dialog interceptor for attachment-preview routes; [CoreControllers] late-binds it to the
     * navigation stack's composed interceptor so the "edit" action's `SendAddRoute` reaches the stack, which
     * opens the native edit sheet, instead of being dropped.
     */
    var navigationInterceptorProvider: (Scope) -> ((NavigationIntent) -> Boolean) =
        { sessionKoin -> dialogController.navigationInterceptor(sessionKoin = sessionKoin) }

    fun makeSession(
        itemId: String,
        accountId: String,
    ): SendDetailSession = SendDetailSession { publish, publishTotp ->
        val leContext = ctx.koin.get<LeContext>()
        ctx.launchSessionObserver(
            onLocked = {
                publish(SendDetailSnapshot.empty, SendDetailActions())
                publishTotp(null)
            },
        ) { state ->
            val producerScope = this
            val interceptor = navigationInterceptorProvider(state.sessionKoin)
            val producerFlow = sendViewStateFlow(producerScope, state.sessionKoin, itemId, accountId, interceptor)
            // Share the cold producer between the detail and its separate badge channel.
            val latest = MutableStateFlow<SendViewState?>(null)
            launch { producerFlow.collect { latest.value = it } }
            launch {
                latest.filterNotNull()
                    .sendDetailTotp(state.sessionKoin.get())
                    .collectOnMain(publishTotp)
            }
            latest.filterNotNull()
                .sendDetailSnapshots(leContext)
                .collectOnMain { (snapshot, actions) ->
                    publish(snapshot, actions)
                }
        }
    }

    private suspend fun sendViewStateFlow(
        scope: CoroutineScope,
        sessionKoin: Scope,
        itemId: String,
        accountId: String,
        interceptor: (NavigationIntent) -> Boolean,
    ): Flow<SendViewState> = with(sessionKoin) {
        ctx.koin.newHeadlessStateFlowScope("send_view", scope, interceptor)
            .sendViewScreenStateProducer(
                contentColor = Color.Unspecified,
                disabledContentColor = Color.Unspecified,
                getAccounts = get(),
                getCanWrite = get(),
                getSends = get(),
                getCiphers = get(),
                getCollections = get(),
                getOrganizations = get(),
                getFolders = get(),
                getConcealFields = get(),
                getMarkdown = get(),
                getAppIcons = get(),
                getWebsiteIcons = get(),
                getPasswordStrength = get(),
                retryCipher = get(),
                toolbox = get(),
                downloadManager = get(),
                downloadAttachment = get(),
                tfaService = get(),
                clipboardService = get(),
                getGravatarUrl = get(),
                getEnvSendUrl = get(),
                dateFormatter = get(),
                windowCoroutineScope = get(),
                linkInfoExtractors = ctx.koin.appleCipherLinkInfoExtractors(),
                confirmationRouteFactory = get(),
                itemContentServices = cipherContentServices(),
                sendId = itemId,
                accountId = accountId,
            )
    }
}
