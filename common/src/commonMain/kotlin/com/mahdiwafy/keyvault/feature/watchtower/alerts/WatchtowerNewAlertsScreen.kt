package com.mahdiwafy.keyvault.feature.watchtower.alerts

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.DWatchtowerAlertType
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.EmptyView
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.home.vault.component.VaultListItemText
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRoute
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.navigation.navigationNextEntryOrNull
import com.mahdiwafy.keyvault.feature.twopane.LocalHasDetailPane
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.AhLayout
import com.mahdiwafy.keyvault.ui.AvatarBadgeIcon
import com.mahdiwafy.keyvault.ui.AvatarBadgeSurface
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.DefaultSelection
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.icons.IconBox
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItemAvatar
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonSection
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.badgeContainer
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.info
import com.mahdiwafy.keyvault.ui.theme.infoContainer
import com.mahdiwafy.keyvault.ui.theme.onInfoContainer
import com.mahdiwafy.keyvault.ui.theme.onWarningContainer
import com.mahdiwafy.keyvault.ui.theme.selectedContainer
import com.mahdiwafy.keyvault.ui.theme.warning
import com.mahdiwafy.keyvault.ui.theme.warningContainer
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun WatchtowerNewAlerts(
    args: WatchtowerAlertsRoute.Args,
) {
    val loadableState = produceWatchtowerNewAlertsState(
        args = args,
    )
    WatchtowerNewAlertsContent(
        modifier = Modifier,
        loadableState = loadableState,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterialApi::class,
)
@Composable
private fun WatchtowerNewAlertsContent(
    modifier: Modifier,
    loadableState: Loadable<WatchtowerNewAlertsState>,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(stringResource(Res.string.watchtower_alerts_header_title))
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            val selectionOrNull = loadableState.getOrNull()?.selection
            DefaultSelection(
                state = selectionOrNull,
            )
        },
        floatingActionState = run {
            val fabOnClick = loadableState.getOrNull()?.onMarkAllRead
            val fabState = if (fabOnClick != null) {
                FabState(
                    onClick = fabOnClick,
                    model = null,
                )
            } else {
                null
            }
            rememberUpdatedState(newValue = fabState)
        },
        floatingActionButton = {
            DefaultFab(
                icon = {
                    IconBox(main = Icons.Outlined.Check)
                },
                text = {
                    Text(
                        text = stringResource(Res.string.watchtower_mark_all_as_read_title),
                    )
                },
            )
        },
        provideContentUserScrollEnabled = {
            loadableState !is Loadable.Loading
        },
    ) {
        loadableState.fold(
            ifLoading = {
                populateWatchtowerNewAlertsSkeleton()
            },
            ifOk = { state ->
                populateWatchtowerNewAlertsContent(
                    state = state,
                )
            },
        )
    }
}

private fun LazyListScope.populateWatchtowerNewAlertsSkeleton() {
    item("skeleton.section") {
        SkeletonSection()
    }
    skeletonItems(
        avatar = SkeletonItemAvatar.LARGE,
        count = 20,
    )
}

@OptIn(ExperimentalFoundationApi::class)
private fun LazyListScope.populateWatchtowerNewAlertsContent(
    state: WatchtowerNewAlertsState,
) {
    if (state.items.isEmpty()) {
        item("empty") {
            EmptyView()
        }
    }
    items(state.items, key = { it.id }) { item ->
        WatchtowerNewAlertsItem(
            modifier = Modifier
                .animateItem(),
            item = item,
        )
    }
}

@Composable
private fun WatchtowerNewAlertsItem(
    modifier: Modifier,
    item: WatchtowerNewAlertsState.Item,
) = when (item) {
    is WatchtowerNewAlertsState.Item.Alert -> WatchtowerNewAlertsItem(modifier, item)
    is WatchtowerNewAlertsState.Item.Section -> WatchtowerNewAlertsSection(modifier, item)
}

@Composable
private fun WatchtowerNewAlertsItem(
    modifier: Modifier,
    item: WatchtowerNewAlertsState.Item.Alert,
) {
    val backgroundColor = run {
        if (LocalHasDetailPane.current) {
            val nextEntry = navigationNextEntryOrNull()
            val nextRoute = nextEntry?.route as? VaultViewRoute

            val selected = nextRoute?.tag == item.id
            if (selected) {
                return@run MaterialTheme.colorScheme.selectedContainer
            }
        }

        Color.Unspecified
    }
    VaultListItemText(
        modifier = modifier,
        item = item.item,
        leading = { composable ->
            // BadgedBox queries avatar baselines during measurement, which can crash
            // recycled lazy-list nodes in Compose 1.13 (b/549552303).
            Box {
                composable()
                androidx.compose.animation.AnimatedVisibility(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-2).dp)
                        .size(16.dp),
                    visible = !item.read,
                    enter = fadeIn() + scaleIn(),
                    exit = scaleOut() + fadeOut(),
                ) {
                    AvatarBadgeSurface(
                        modifier = Modifier,
                        backgroundColor = MaterialTheme.colorScheme.badgeContainer,
                    ) {
                        AvatarBadgeIcon(
                            imageVector = Icons.Outlined.Info,
                        )
                    }
                }
            }
        },
        content = {
            Row(
                modifier = Modifier
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Ahhhh(
                    modifier = Modifier,
                    type = item.type,
                )
                Spacer(
                    modifier = Modifier
                        .width(8.dp),
                )
                Text(
                    text = item.date,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalContentColor.current
                        .combineAlpha(MediumEmphasisAlpha),
                )
            }
        },
    )
}

@Composable
private fun Ahhhh(
    modifier: Modifier = Modifier,
    type: DWatchtowerAlertType,
) {
    val tintColor = when (type.level) {
        DWatchtowerAlertType.Level.INFO -> MaterialTheme.colorScheme.info
        DWatchtowerAlertType.Level.WARNING -> MaterialTheme.colorScheme.warning
        DWatchtowerAlertType.Level.ERROR -> MaterialTheme.colorScheme.error
    }
    val surfaceColor = when (type.level) {
        DWatchtowerAlertType.Level.INFO -> MaterialTheme.colorScheme.infoContainer
        DWatchtowerAlertType.Level.WARNING -> MaterialTheme.colorScheme.warningContainer
        DWatchtowerAlertType.Level.ERROR -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when (type.level) {
        DWatchtowerAlertType.Level.INFO -> MaterialTheme.colorScheme.onInfoContainer
        DWatchtowerAlertType.Level.WARNING -> MaterialTheme.colorScheme.onWarningContainer
        DWatchtowerAlertType.Level.ERROR -> MaterialTheme.colorScheme.onErrorContainer
    }
    AhLayout(
        modifier = modifier,
        contentColor = contentColor,
        backgroundColor = surfaceColor
            .combineAlpha(DisabledEmphasisAlpha),
    ) {
        val imageVector = when (type.level) {
            DWatchtowerAlertType.Level.INFO -> Icons.Outlined.Info
            DWatchtowerAlertType.Level.WARNING -> Icons.Outlined.Warning
            DWatchtowerAlertType.Level.ERROR -> Icons.Outlined.ErrorOutline
        }
        Icon(
            modifier = Modifier
                .size(14.dp),
            imageVector = imageVector,
            contentDescription = null,
            tint = tintColor,
        )
        Spacer(
            modifier = Modifier
                .width(4.dp),
        )
        Text(
            text = stringResource(type.title),
        )
        Spacer(
            modifier = Modifier
                .width(4.dp),
        )
    }
}

@Composable
fun WatchtowerNewAlertsSection(
    modifier: Modifier = Modifier,
    item: WatchtowerNewAlertsState.Item.Section,
) {
    val text = item.text?.let { textResource(it) }
    Section(
        modifier = modifier,
        text = text,
        caps = item.caps,
    )
}
