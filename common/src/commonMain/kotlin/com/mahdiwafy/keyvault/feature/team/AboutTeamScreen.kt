package com.mahdiwafy.keyvault.feature.team

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.LargeSection
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.search.search.mapListShape
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import kotlinx.collections.immutable.toPersistentList
import org.jetbrains.compose.resources.stringResource

private data class SocialNetworkItem(
    val title: String,
    val username: String,
    val shapeState: Int = ShapeState.ALL,
    val leading: @Composable RowScope.() -> Unit,
    val onClick: () -> Unit,
) : GroupableShapeItem<SocialNetworkItem> {
    override fun withShape(shape: Int) = copy(shapeState = shape)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutTeamScreen() {
    val navController by rememberUpdatedState(LocalNavigationController.current)
    val content = rememberAboutTeamContent()
    val socialNetworks = rememberAboutTeamSocialNetworks()
    val socialNetworkItems = socialNetworks
        .map { socialNetwork ->
            SocialNetworkItem(
                title = socialNetwork.title,
                username = socialNetwork.username,
                leading = {
                    AboutTeamSocialNetworkAvatar(socialNetwork)
                },
                onClick = {
                    val intent = NavigationIntent.NavigateToBrowser(socialNetwork.url)
                    navController.queue(intent)
                },
            )
        }
        .mapListShape()
        .toPersistentList()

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
                        text = stringResource(Res.string.team_header_title),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        item("profile") {
            LargeSection(
                text = content.name,
                trailing = {
                    Text(
                        text = content.flag,
                    )
                },
            )
        }
        item("about") {
            Text(
                modifier = Modifier
                    .padding(horizontal = Dimens.textHorizontalPadding),
                text = content.about,
            )
        }
        item("social.section") {
            Section(
                text = stringResource(Res.string.team_follow_me_section),
            )
        }
        items(
            items = socialNetworkItems,
            key = { item -> "social.${item.title}" },
        ) { item ->
            FlatItemSimpleExpressive(
                leading = item.leading,
                shapeState = item.shapeState,
                trailing = {
                    ChevronIcon()
                },
                title = {
                    Text(item.title)
                },
                onClick = item.onClick,
            )
        }
        item("thanks.spacer") {
            Spacer(
                modifier = Modifier
                    .height(16.dp),
            )
        }
        item("thanks") {
            Text(
                modifier = Modifier
                    .padding(horizontal = Dimens.textHorizontalPadding),
                text = content.thanks,
                style = MaterialTheme.typography.bodyMedium,
                color = LocalContentColor.current
                    .combineAlpha(MediumEmphasisAlpha),
            )
        }
    }
}
