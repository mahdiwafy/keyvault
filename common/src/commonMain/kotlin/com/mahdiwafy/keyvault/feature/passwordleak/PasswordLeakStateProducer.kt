package com.mahdiwafy.keyvault.feature.passwordleak

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.map
import com.mahdiwafy.keyvault.common.model.CheckPasswordLeakRequest
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.usecase.CheckPasswordLeak
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

@Composable
fun producePasswordLeakState(
    args: PasswordLeakRoute.Args,
) = with(currentKoinScope()) {
    producePasswordLeakState(
        args = args,
        checkPasswordLeak = get(),
    )
}

@Composable
fun producePasswordLeakState(
    args: PasswordLeakRoute.Args,
    checkPasswordLeak: CheckPasswordLeak,
): Loadable<PasswordLeakState> = produceScreenState(
    key = "password_leak",
    initial = Loadable.Loading,
    args = arrayOf(
        checkPasswordLeak,
    ),
) {
    passwordLeakStateProducer(
        args = args,
        checkPasswordLeak = checkPasswordLeak,
    ).map { state -> Loadable.Ok(state) }
}

suspend fun RememberStateFlowScope.passwordLeakStateProducer(
    args: PasswordLeakRoute.Args,
    checkPasswordLeak: CheckPasswordLeak,
): Flow<PasswordLeakState> {
    val request = CheckPasswordLeakRequest(
        password = args.password,
    )
    val content = checkPasswordLeak(request)
        .map { occurrences ->
            PasswordLeakState.Content(
                occurrences = occurrences,
            )
        }
        .attempt()
        .bind()

    val state = PasswordLeakState(
        content = content,
        onClose = {
            navigatePopSelf()
        },
    )
    return flowOf(state)
}
