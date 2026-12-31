package com.mahdiwafy.keyvault.wear.feature.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.wear.compose.material3.Text
import androidx.wear.compose.material3.CircularProgressIndicator
import androidx.wear.compose.material3.CircularProgressIndicatorDefaults
import androidx.wear.compose.material3.Icon
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.RouteForResult
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.addaccount_method_phone_title
import com.mahdiwafy.keyvault.res.retry
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.wear.ui.DefaultEdgeButton
import com.mahdiwafy.keyvault.wear.ui.WearListLabel
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldLoader
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import org.jetbrains.compose.resources.stringResource

data class WearPhoneLoginRoute(
    val accountType: AccountType,
) : RouteForResult<Unit> {
    @Composable
    override fun Content(
        transmitter: RouteResultTransmitter<Unit>,
    ) {
        WearPhoneLoginScreen(
            accountType = accountType,
            transmitter = transmitter,
        )
    }
}

@Composable
private fun WearPhoneLoginScreen(
    accountType: AccountType,
    transmitter: RouteResultTransmitter<Unit>,
) {
    val state = wearPhoneLoginScreenState(
        accountType = accountType,
        transmitter = transmitter,
    )

    WearScaffoldScreen(
        title = stringResource(Res.string.addaccount_method_phone_title),
        overlay = {
            WearScaffoldLoader(
                modifier = Modifier,
                visible = state.showProgress,
            )
        },
        floatingActionState = run {
            val onAction = state.onActionClick
            val state = if (onAction != null) {
                FabState(
                    onClick = state.onActionClick,
                    model = null,
                )
            } else {
                null
            }
            rememberUpdatedState(state)
        },
        floatingActionButton = {
            DefaultEdgeButton(
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.PhoneAndroid,
                        contentDescription = null,
                    )
                },
                text = {
                    state.actionText?.let { actionText ->
                        Text(text = textResource(actionText))
                    }
                },
            )
        },
    ) { transformationSpec ->
        item("status") {
            WearListLabel(
                modifier = Modifier
                    .transformedHeight(this, transformationSpec),
                text = textResource(state.statusText),
                transformation = SurfaceTransformation(transformationSpec),
            )
        }
    }
}
