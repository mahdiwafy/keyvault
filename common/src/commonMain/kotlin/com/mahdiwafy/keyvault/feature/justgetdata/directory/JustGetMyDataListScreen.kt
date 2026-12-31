package com.mahdiwafy.keyvault.feature.justgetdata.directory

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mahdiwafy.keyvault.URL_JUST_GET_MY_DATA
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.justgetmydata.JustGetMyDataServiceInfo
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.justgetdata.AhDifficulty
import com.mahdiwafy.keyvault.feature.navigation.navigationNextEntryOrNull
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryFaviconIcon
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryItem
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryListScaffold
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryListState
import com.mahdiwafy.keyvault.feature.twopane.LocalHasDetailPane
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.justgetmydata_empty_label
import com.mahdiwafy.keyvault.res.justgetmydata_search_placeholder
import com.mahdiwafy.keyvault.res.justgetmydata_title
import com.mahdiwafy.keyvault.ui.theme.selectedContainer
import org.jetbrains.compose.resources.stringResource

@Composable
fun JustGetMyDataListScreen(
) {
    val loadableState = produceJustGetMyDataListState()
    JustGetMyDataListScreen(
        loadableState = loadableState,
    )
}

@Composable
fun JustGetMyDataListScreen(
    loadableState: Loadable<ServiceDirectoryListState<JustGetMyDataServiceInfo>>,
) {
    ServiceDirectoryListScaffold(
        loadableState = loadableState,
        title = stringResource(Res.string.justgetmydata_title),
        url = URL_JUST_GET_MY_DATA,
        searchPlaceholder = stringResource(Res.string.justgetmydata_search_placeholder),
        errorText = "Failed to load just-get-my-data list!",
        noItems = {
            NoItemsPlaceholder()
        },
        contentItem = { modifier, item ->
            JustGetMyDataItem(
                modifier = modifier,
                item = item,
            )
        },
    )
}

@Composable
private fun NoItemsPlaceholder() {
    EmptySearchView(
        text = {
            Text(
                text = stringResource(Res.string.justgetmydata_empty_label),
            )
        },
    )
}

@Composable
private fun JustGetMyDataItem(
    modifier: Modifier,
    item: ServiceDirectoryItem.Content<JustGetMyDataServiceInfo>,
) {
    val backgroundColor = run {
        if (LocalHasDetailPane.current) {
            val nextEntry = navigationNextEntryOrNull()
            val nextRoute = nextEntry?.route as? JustGetMyDataViewFullRoute

            val selected = nextRoute?.args?.model?.name == item.name.text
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
        trailing = {
            AhDifficulty(
                modifier = Modifier,
                model = item.data,
            )
        },
        onClick = item.onClick,
    )
}
