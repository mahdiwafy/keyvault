package com.mahdiwafy.keyvault.feature.justdeleteme.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.justdeleteme.JustDeleteMeServiceInfo
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryViewState
import com.mahdiwafy.keyvault.feature.servicedirectory.produceServiceDirectoryViewState

@Composable
fun produceJustDeleteMeServiceViewState(
    args: JustDeleteMeServiceViewDialogRoute.Args,
): Loadable<ServiceDirectoryViewState<JustDeleteMeServiceInfo>> = produceServiceDirectoryViewState(
    key = "justdeleteme_service_view",
    model = args.justDeleteMe,
)
