package com.mahdiwafy.keyvault.feature.tfa.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaServiceInfo
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryViewState
import com.mahdiwafy.keyvault.feature.servicedirectory.produceServiceDirectoryViewState

@Composable
fun produceTwoFaServiceViewState(
    args: TwoFaServiceViewDialogRoute.Args,
): Loadable<ServiceDirectoryViewState<TwoFaServiceInfo>> = produceServiceDirectoryViewState(
    key = "tfa_service_view",
    model = args.model,
)
