package com.mahdiwafy.keyvault.feature.localizationcontributors.directory

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import arrow.core.partially1
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.service.localizationcontributors.LocalizationContributor
import com.mahdiwafy.keyvault.common.service.localizationcontributors.LocalizationContributorsService
import com.mahdiwafy.keyvault.common.util.UniqueKeyBuilder
import com.mahdiwafy.keyvault.feature.crashlytics.crashlyticsAttempt
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.produceScreenState
import com.mahdiwafy.keyvault.feature.search.keyboard.searchQueryShortcuts
import com.mahdiwafy.keyvault.feature.search.search.indexed
import com.mahdiwafy.keyvault.feature.search.search.mapSearch
import com.mahdiwafy.keyvault.feature.search.search.mapShape
import com.mahdiwafy.keyvault.feature.search.search.searchFilter
import com.mahdiwafy.keyvault.feature.search.search.searchQueryHandle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.map
import org.koin.compose.currentKoinScope

private class LocalizationContributorListUiException(
    msg: String,
    cause: Throwable,
) : RuntimeException(msg, cause)

@Composable
fun produceLocalizationContributorsListState(
) = with(currentKoinScope()) {
    produceLocalizationContributorsListState(
        localizationContributorsService = get(),
    )
}

@Composable
fun produceLocalizationContributorsListState(
    localizationContributorsService: LocalizationContributorsService,
): Loadable<LocalizationContributorsListState> = produceScreenState(
    key = "localization_contributors_list",
    initial = Loadable.Loading,
    args = arrayOf(),
) {
    localizationContributorsListStateProducer(
        localizationContributorsService = localizationContributorsService,
    )
}

suspend fun RememberStateFlowScope.localizationContributorsListStateProducer(
    localizationContributorsService: LocalizationContributorsService,
): Flow<Loadable<LocalizationContributorsListState>> {
    val queryHandle = searchQueryHandle("query")
    searchQueryShortcuts(queryHandle)
    val queryFlow = searchFilter(queryHandle)

    fun onClick(model: LocalizationContributor) {
        val url = "https://crowdin.com/profile/${model.user.username}"
        val intent = NavigationIntent.NavigateToBrowser(url)
        navigate(intent)
    }

    fun List<LocalizationContributor>.toItems(): List<LocalizationContributorsListState.Item> {
        val keyBuilder = UniqueKeyBuilder()
        return this
            .mapIndexed { index, contributor ->
                val score = contributor.translated
                LocalizationContributorsListState.Item(
                    key = keyBuilder.build(contributor.user.username),
                    name = AnnotatedString(contributor.user.fullName),
                    score = score,
                    index = index,
                    data = contributor,
                    onClick = ::onClick
                        .partially1(contributor),
                )
            }
    }

    val itemsFlow = localizationContributorsService.get()
        .asFlow()
        .map { apps ->
            apps
                .toItems()
                .indexed { it.name.text }
        }
        .mapSearch(
            handle = queryHandle,
        ) { item, result ->
            // Replace the origin text with the one with
            // search decor applied to it.
            item.copy(name = result.highlightedText)
        }
        .mapShape()
    val contentFlow = itemsFlow
        .crashlyticsAttempt { e ->
            val msg = "Failed to get the contributors list!"
            LocalizationContributorListUiException(
                msg = msg,
                cause = e,
            )
        }
    return contentFlow
        .map { content ->
            val state = LocalizationContributorsListState(
                filter = queryFlow,
                content = content,
            )
            Loadable.Ok(state)
        }
}
