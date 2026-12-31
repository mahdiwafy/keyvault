package com.mahdiwafy.keyvault.feature.passkeys.directory

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.passkey.PassKeyServiceInfo
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryViewState
import com.mahdiwafy.keyvault.feature.servicedirectory.produceServiceDirectoryViewState

@Composable
fun producePasskeysServiceViewState(
    args: PasskeysServiceViewDialogRoute.Args,
): Loadable<ServiceDirectoryViewState<PassKeyServiceInfo>> = produceServiceDirectoryViewState(
    key = "passkeys_service_view",
    model = args.model,
)
