package com.mahdiwafy.keyvault.feature.passkeys.directory

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mahdiwafy.keyvault.URL_PASSKEYS
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.passkey.PassKeyServiceInfo
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.navigation.navigationNextEntryOrNull
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryFaviconIcon
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryItem
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryListScaffold
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryListState
import com.mahdiwafy.keyvault.feature.twopane.LocalHasDetailPane
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.passkeys_directory_search_placeholder
import com.mahdiwafy.keyvault.res.passkeys_directory_title
import com.mahdiwafy.keyvault.ui.theme.selectedContainer
import org.jetbrains.compose.resources.stringResource

@Composable
fun PasskeysListScreen(
) {
    val loadableState = producePasskeysListState()
    PasskeysListScreen(
        loadableState = loadableState,
    )
}

@Composable
fun PasskeysListScreen(
    loadableState: Loadable<ServiceDirectoryListState<PassKeyServiceInfo>>,
) {
    ServiceDirectoryListScaffold(
        loadableState = loadableState,
        title = stringResource(Res.string.passkeys_directory_title),
        url = URL_PASSKEYS,
        searchPlaceholder = stringResource(Res.string.passkeys_directory_search_placeholder),
        errorText = "Failed to load app list!",
        noItems = {
            EmptySearchView()
        },
        contentItem = { modifier, item ->
            PasskeysServiceItem(
                modifier = modifier,
                item = item,
            )
        },
    )
}

@Composable
private fun PasskeysServiceItem(
    modifier: Modifier,
    item: ServiceDirectoryItem.Content<PassKeyServiceInfo>,
) {
    val backgroundColor = run {
        if (LocalHasDetailPane.current) {
            val nextEntry = navigationNextEntryOrNull()
            val nextRoute = nextEntry?.route as? PasskeysServiceViewFullRoute

            val selected = nextRoute?.args?.model?.id == item.data.id
            if (selected) {
                return@run MaterialTheme.colorScheme.selectedContainer
            }
        }

        Color.Unspecified
    }
    FlatItemSimpleExpressive(
        modifier = modifier,
        backgroundColor = backgroundColor,
        shapeState = item.shapeState,
        leading = {
            ServiceDirectoryFaviconIcon(item.favicon)
        },
        title = {
            Text(item.name)
        },
        onClick = item.onClick,
    )
}
