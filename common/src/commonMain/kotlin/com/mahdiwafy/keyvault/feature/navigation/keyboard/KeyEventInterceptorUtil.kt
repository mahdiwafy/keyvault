package com.mahdiwafy.keyvault.feature.navigation.keyboard

import com.mahdiwafy.keyvault.feature.navigation.util.interceptEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow

fun KeyEventInterceptorHost.interceptKeyEvent(
    scope: CoroutineScope,
    interceptorFlow: Flow<((KeyPress) -> Boolean)?>,
) = interceptEvent(
    scope,
    interceptorFlow = interceptorFlow,
) { callbackProvider ->
    interceptKeyEvent { keyPress ->
        val cb = callbackProvider()
            ?: return@interceptKeyEvent false
        cb.invoke(keyPress)
    }
}
