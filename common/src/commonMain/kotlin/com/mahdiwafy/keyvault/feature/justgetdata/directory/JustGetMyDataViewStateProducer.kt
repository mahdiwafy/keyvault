package com.mahdiwafy.keyvault.feature.justgetdata.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryViewState
import com.mahdiwafy.keyvault.feature.servicedirectory.produceServiceDirectoryViewState

@Composable
fun produceJustGetMyDataViewState(
    args: JustGetMyDataViewDialogRoute.Args,
): Loadable<ServiceDirectoryViewState<JustGetMyDataServiceInfo>> = produceServiceDirectoryViewState(
    key = "justgetmydata_view",
    model = args.model,
)
