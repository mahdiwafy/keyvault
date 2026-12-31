package com.mahdiwafy.keyvault.feature.home.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import arrow.core.getOrElse
import com.mahdiwafy.keyvault.URL_CROWDIN
import com.mahdiwafy.keyvault.common.io.attempt
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.service.localizationcontributors.LocalizationContributor
import com.mahdiwafy.keyvault.common.service.localizationcontributors.LocalizationContributorsService
import com.mahdiwafy.keyvault.feature.home.settings.KgAction
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.localizationcontributors.directory.LocalizationContributorCrown
import com.mahdiwafy.keyvault.feature.localizationcontributors.directory.LocalizationContributorsListRoute
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.util.hasWatch
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.Avatar
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.icons.ChevronIcon
import com.mahdiwafy.keyvault.ui.icons.KeyVaultWebsite
import com.mahdiwafy.keyvault.ui.icons.UserIcon
import com.mahdiwafy.keyvault.ui.shimmer.shimmer
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import kotlinx.coroutines.flow.flowOf
import org.jetbrains.compose.resources.stringResource
import org.koin.core.scope.Scope

private const val CONTRIBUTORS_TOP_SIZE = 3

fun settingLocalizationProvider(
    koinScope: Scope,
): SettingComponent = settingLocalizationProvider(
    localizationContributorsService = koinScope.get(),
)

fun settingLocalizationProvider(
    localizationContributorsService: LocalizationContributorsService,
): SettingComponent = kotlin.run {
    if (CurrentPlatform.hasWatch()) {
        return@run flowOf(null)
    }

    val item = SettingIi(
        search = SettingIi.Search(
            group = "about",
            tokens = listOf(
                "localization",
                "language",
                "translate",
                "crowdin",
            ),
        ),
    ) {
        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        SettingLocalization(
            onClick = {
                val intent = NavigationIntent.NavigateToBrowser(
                    url = URL_CROWDIN,
                )
                navigationController.queue(intent)
            },
            footer = {
                SettingLocalizationTopContributors(
                    modifier = Modifier
                        .padding(
                            vertical = 4.dp,
                        ),
                    localizationContributorsService = localizationContributorsService,
                )
            },
        )
    }
    flowOf(item)
}

@Composable
private fun SettingLocalizationTopContributors(
    modifier: Modifier = Modifier,
    localizationContributorsService: LocalizationContributorsService,
) {
    // Show top localization contributors
    val topLocalizationContributorsState = remember {
        mutableStateOf<List<LocalizationContributor>?>(null)
    }
    LaunchedEffect(topLocalizationContributorsState) {
        val contributorsResult = localizationContributorsService.get()
            .attempt()
            .bind()
        topLocalizationContributorsState.value = contributorsResult
            .getOrElse { emptyList() }
            .take(CONTRIBUTORS_TOP_SIZE)
    }
    Row(
        modifier = modifier
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(
            modifier = Modifier
                .width(36.dp),
        )

        val list = topLocalizationContributorsState.value
        if (list == null) {
            repeat(CONTRIBUTORS_TOP_SIZE) {
                val backgroundColor = LocalContentColor.current
                    .combineAlpha(DisabledEmphasisAlpha)
                Avatar {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(3.dp)
                            .clip(CircleShape)
                            .shimmer()
                            .background(backgroundColor),
                    )
                }
            }
        } else {
            list.forEachIndexed { index, contributor ->
                BadgedBox(
                    badge = {
                        if (index <= 2) LocalizationContributorCrown(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape),
                            index = index,
                        )
                    },
                ) {
                    Avatar {
                        UserIcon(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp)
                                .clip(CircleShape),
                            pictureUrl = contributor.user.avatarUrl,
                        )
                    }
                }
            }
        }

        val navigationController by rememberUpdatedState(LocalNavigationController.current)
        TextButton(
            onClick = {
                val intent = NavigationIntent.NavigateToRoute(LocalizationContributorsListRoute)
                navigationController.queue(intent)
            },
        ) {
            Text(
                text = stringResource(Res.string.pref_item_crowdin_view_all_contributors_title),
            )
        }

        Spacer(
            modifier = Modifier
                .width(16.dp),
        )
    }
}

@Composable
private fun SettingLocalization(
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    onClick: (() -> Unit)?,
) {
    LocalSettingPaneComponents.current.KgAction(
        icon = Icons.Outlined.Translate,
        subIcon = Icons.Outlined.KeyVaultWebsite,
        title = stringResource(Res.string.pref_item_crowdin_title),
        trailing = {
            ChevronIcon()
        },
        footer = footer,
        onClick = onClick,
    )
}
