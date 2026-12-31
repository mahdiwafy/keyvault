package com.mahdiwafy.keyvault.feature.tfa.directory

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.mahdiwafy.keyvault.URL_2FA
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.twofa.TwoFaServiceInfo
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.navigation.navigationNextEntryOrNull
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryFaviconIcon
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryItem
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryListScaffold
import com.mahdiwafy.keyvault.feature.servicedirectory.ServiceDirectoryListState
import com.mahdiwafy.keyvault.feature.twopane.LocalHasDetailPane
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.tfa_directory_search_placeholder
import com.mahdiwafy.keyvault.res.tfa_directory_title
import com.mahdiwafy.keyvault.ui.theme.selectedContainer
import org.jetbrains.compose.resources.stringResource

@Composable
fun TwoFaServiceListScreen(
) {
    val loadableState = produceTwoFaServiceListState()
    TwoFaServiceListScreen(
        loadableState = loadableState,
    )
}

@Composable
fun TwoFaServiceListScreen(
    loadableState: Loadable<ServiceDirectoryListState<TwoFaServiceInfo>>,
) {
    ServiceDirectoryListScaffold(
        loadableState = loadableState,
        title = stringResource(Res.string.tfa_directory_title),
        url = URL_2FA,
        searchPlaceholder = stringResource(Res.string.tfa_directory_search_placeholder),
        errorText = "Failed to load app list!",
        noItems = {
            EmptySearchView()
        },
        contentItem = { modifier, item ->
            TwoFaServiceItem(
                modifier = modifier,
                item = item,
            )
        },
    )
}

@Composable
private fun TwoFaServiceItem(
    modifier: Modifier,
    item: ServiceDirectoryItem.Content<TwoFaServiceInfo>,
) {
    val backgroundColor = run {
        if (LocalHasDetailPane.current) {
            val nextEntry = navigationNextEntryOrNull()
            val nextRoute = nextEntry?.route as? TwoFaServiceViewFullRoute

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
        onClick = item.onClick,
    )
}
