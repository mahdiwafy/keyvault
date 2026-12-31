package com.mahdiwafy.keyvault.feature.tfa.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaServiceInfo
import com.mahdiwafy.keyvault.feature.navigation.DialogRoute

data class TwoFaServiceViewDialogRoute(
    val args: Args,
) : DialogRoute {
    data class Args(
        val model: TwoFaServiceInfo,
    )

    @Composable
    override fun Content() {
        TwoFaServiceViewDialogScreen(
            args = args,
        )
    }
}
