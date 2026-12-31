package com.mahdiwafy.keyvault.feature.webdav

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.WebDavCredentials
import com.mahdiwafy.keyvault.common.usecase.ListWebDavDirectory
import com.mahdiwafy.keyvault.feature.navigation.RouteResultTransmitter
import com.mahdiwafy.keyvault.feature.navigation.state.navigatePopSelf
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.remotepicker.RemotePickerEntry
import com.mahdiwafy.keyvault.feature.remotepicker.RemotePickerState
import com.mahdiwafy.keyvault.feature.remotepicker.remotePickerStateFlow
import com.mahdiwafy.keyvault.util.webdav.normalizeWebDavRelativePath
import com.mahdiwafy.keyvault.util.webdav.resolveWebDavResourceUrl
import kotlinx.coroutines.flow.Flow
import org.koin.compose.currentKoinScope

@Composable
fun produceWebDavPickerState(
    route: WebDavPickerRoute,
    transmitter: RouteResultTransmitter<WebDavPickerResult>,
): RemotePickerState = with(currentKoinScope()) {
    produceWebDavPickerState(
        route = route,
        transmitter = transmitter,
        listWebDavDirectory = get(),
    )
}

@Composable
fun produceWebDavPickerState(
    route: WebDavPickerRoute,
    transmitter: RouteResultTransmitter<WebDavPickerResult>,
    listWebDavDirectory: ListWebDavDirectory,
): RemotePickerState = produceScreenState(
    key = "webdav_picker",
    initial = RemotePickerState(
        path = route.args.initialPath,
        breadcrumbs = emptyList(),
        content = Loadable.Loading,
        fileName = null,
        fileNameError = null,
        onConfirm = null,
        onRefresh = {},
    ),
    args = arrayOf(
        route,
        listWebDavDirectory,
    ),
) {
    webDavPickerStateFlow(
        route = route,
        listWebDavDirectory = listWebDavDirectory,
        onComplete = { url ->
            transmitter(WebDavPickerResult(url))
            navigatePopSelf()
        },
    )
}

private fun webDavPickerStateFlow(
    route: WebDavPickerRoute,
    listWebDavDirectory: ListWebDavDirectory,
    onComplete: (String) -> Unit,
): Flow<RemotePickerState> {
    val rootUrl = route.args.rootUrl
    val credentials = WebDavCredentials.of(
        username = route.args.username,
        password = route.args.password,
    )
    return remotePickerStateFlow(
        mode = route.args.mode,
        initialPath = normalizeWebDavRelativePath(route.args.initialPath),
        initialFileName = route.args.initialFileName,
        // Some servers match names case-insensitively.
        ignoreNameCase = true,
        load = { path ->
            listWebDavDirectory(
                ListWebDavDirectory.Request(
                    rootUrl = rootUrl,
                    path = path,
                    credentials = credentials,
                ),
            ).attempt().bind()
                .map { children -> children.map(::webDavPickerEntry) }
        },
        folderResult = { path ->
            resolveWebDavResourceUrl(
                baseUrl = rootUrl,
                path = path,
                collection = true,
            )
        },
        fileResult = { path ->
            resolveWebDavResourceUrl(
                baseUrl = rootUrl,
                path = path,
            )
        },
        onComplete = onComplete,
    )
}

private fun webDavPickerEntry(
    child: ListWebDavDirectory.Child,
) = RemotePickerEntry(
    path = child.path,
    name = child.name,
    isFolder = child.isCollection,
    size = child.size,
)
