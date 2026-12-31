package com.mahdiwafy.keyvault.feature.license

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.license.model.License
import com.mahdiwafy.keyvault.feature.EmptySearchView
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemLayoutExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.itemGroup
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.FlatItemTextContent
import com.mahdiwafy.keyvault.ui.FlatTextFieldBadge
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.infoContainer
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LicenseScreen() {
    val loadableState = produceLicenseState()

    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.settings_open_source_licenses_header_title),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        when (loadableState) {
            is Loadable.Ok -> {
                val list = loadableState.value.content.items
                if (list.isEmpty()) {
                    item("empty") {
                        NoItemsPlaceholder()
                    }
                }

                itemGroup(list) { item ->
                    LicenseItem(
                        item = item,
                    )
                }
            }

            is Loadable.Loading -> {
                skeletonItems()
            }
        }
    }
}

@Composable
fun NoItemsPlaceholder(
    modifier: Modifier = Modifier,
) {
    EmptySearchView(
        modifier = modifier,
    )
}

fun licenseDependency(item: License): String =
    "${item.groupId}:${item.artifactId}:${item.version}"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LicenseItem(
    modifier: Modifier = Modifier,
    item: License,
) {
    val model = item.toLicenseItemModel()
    val navigationController by rememberUpdatedState(LocalNavigationController.current)
    val scmUrl by rememberUpdatedState(model.scmUrl)
    FlatItemLayoutExpressive(
        modifier = modifier,
        content = {
            FlatItemTextContent(
                title = {
                    Text(
                        text = model.name
                            ?: stringResource(Res.string.empty_value),
                        color = LocalContentColor.current
                            .let { color ->
                                // If the name doesn't exist, then show it with
                                // a different accent.
                                if (model.name != null) {
                                    color
                                } else {
                                    color.combineAlpha(DisabledEmphasisAlpha)
                                }
                            },
                    )
                },
            )
            Text(
                text = model.dependency,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                fontFamily = FontFamily.Monospace,
                style = MaterialTheme.typography.labelSmall,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
            )
            if (model.licenseNames.isNotEmpty()) {
                Spacer(
                    modifier = Modifier
                        .height(8.dp),
                )
            }
            FlowRow(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                model.licenseNames.forEach { licenseName ->
                    FlatTextFieldBadge(
                        backgroundColor = MaterialTheme.colorScheme.infoContainer,
                        text = licenseName,
                    )
                }
            }
        },
        trailing = if (scmUrl != null) {
            // composable
            {
                ChevronIcon()
            }
        } else {
            null
        },
        enabled = true,
        onClick = if (scmUrl != null) {
            // lambda
            {
                val url = scmUrl
                if (url != null) {
                    val intent = NavigationIntent.NavigateToBrowser(
                        url = url,
                    )
                    navigationController.queue(intent)
                }
            }
        } else {
            null
        },
    )
}
