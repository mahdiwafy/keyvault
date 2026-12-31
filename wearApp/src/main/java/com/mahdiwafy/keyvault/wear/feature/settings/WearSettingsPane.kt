package com.mahdiwafy.keyvault.wear.feature.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.wear.compose.foundation.lazy.itemsIndexed
import androidx.wear.compose.material3.SurfaceTransformation
import androidx.wear.compose.material3.lazy.transformedHeight
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getShapeState
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingItemArgs
import com.mahdiwafy.keyvault.feature.home.settings.LocalSettingPaneComponents
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneItem
import com.mahdiwafy.keyvault.feature.home.settings.SettingPaneState
import com.mahdiwafy.keyvault.feature.home.settings.rememberSettingPaneState
import com.mahdiwafy.keyvault.feature.home.vault.component.LocalItemShapeState
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.items_empty_label
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.wear.ui.WEAR_SCAFFOLD_HEADER_KEY
import com.mahdiwafy.keyvault.wear.ui.WearListEmpty
import com.mahdiwafy.keyvault.wear.ui.WearScaffoldScreen
import com.mahdiwafy.keyvault.wear.ui.rememberWearNavigationListScrollState
import org.jetbrains.compose.resources.stringResource

@Composable
fun WearSettingsPaneScaffold(
    title: String,
    items: List<SettingPaneItem>,
) {
    val panelState = rememberSettingPaneState(items)
    WearSettingsPaneScaffold(
        title = title,
        state = panelState.value,
    )
}

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalLayoutApi::class,
)
@Composable
fun WearSettingsPaneScaffold(
    title: String,
    state: SettingPaneState,
) {
    val components = remember {
        WearSettingsComponents()
    }
    val listKeys = remember(state.list) {
        val list = (state.list as? Loadable.Ok)?.value
        if (list.isNullOrEmpty()) {
            emptyList()
        } else {
            buildList(list.size + 1) {
                add(WEAR_SCAFFOLD_HEADER_KEY)
                list.forEach { add(it.compositeKey) }
            }
        }
    }
    val listState = rememberWearNavigationListScrollState(
        listKeys = listKeys,
    )
    CompositionLocalProvider(
        LocalSettingPaneComponents provides components,
    ) {
        WearScaffoldScreen(
            title = title,
            listState = listState,
        ) { transformationSpec ->
            when (val contentState = state.list) {
                is Loadable.Loading -> {
                    item("skeleton") {
                        Box(
                            modifier = Modifier
                                .transformedHeight(this, transformationSpec),
                        ) {
                            SkeletonItem()
                        }
                    }
                }

                is Loadable.Ok -> {
                    val list = contentState.value
                    if (list.isEmpty()) {
                        item("empty") {
                            WearListEmpty(
                                modifier = Modifier
                                    .transformedHeight(this, transformationSpec),
                                text = stringResource(Res.string.items_empty_label),
                                transformation = SurfaceTransformation(transformationSpec),
                            )
                        }
                    }

                    itemsIndexed(
                        items = list,
                        key = { _, model -> model.compositeKey },
                    ) { index, model ->
                        val shapeState = getShapeState(
                            list,
                            index,
                            predicate = { item, _ ->
                                item.groupKey == model.groupKey &&
                                        item.itemKey != "divider"
                            },
                        )
                        CompositionLocalProvider(
                            LocalSettingItemArgs provides model.args,
                            LocalItemShapeState provides shapeState,
                            LocalWearSettingsTransformation provides SurfaceTransformation(transformationSpec),
                        ) {
                            Box(
                                modifier = Modifier
                                    .transformedHeight(this, transformationSpec),
                            ) {
                                model.content?.invoke()
                            }
                        }
                    }
                }
            }
        }
    }
}
