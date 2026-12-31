package com.mahdiwafy.keyvault.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.model.AllowScreenshots
import com.mahdiwafy.keyvault.common.model.DSyncStatus
import com.mahdiwafy.keyvault.common.usecase.GetAllowScreenshots
import com.mahdiwafy.keyvault.common.usecase.GetNavLabel
import com.mahdiwafy.keyvault.common.usecase.GetSyncStatus
import com.mahdiwafy.keyvault.common.usecase.PutAllowScreenshots
import com.mahdiwafy.keyvault.feature.home.navigation.HomeNavigationItem
import com.mahdiwafy.keyvault.feature.navigation.NavigationComposeHarness
import com.mahdiwafy.keyvault.feature.navigation.NavigationRouter
import com.mahdiwafy.keyvault.feature.navigation.Route
import com.mahdiwafy.keyvault.feature.navigation.keyboard.LocalShortcutHintsVisible
import com.mahdiwafy.keyvault.ui.focusedOrNull
import com.mahdiwafy.keyvault.ui.wizard.WizardPreview
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import org.koin.dsl.module

// Shared by the scene tests of the home screen.

/** The bindings [HomeScreenContent] needs. The navigation shows its labels. */
internal fun homeTestModule(
    allowScreenshots: AllowScreenshots = AllowScreenshots.FULL,
) = module {
    single<GetNavLabel> {
        object : GetNavLabel {
            private val flow = MutableStateFlow(true)

            override fun invoke(): StateFlow<Boolean> = flow
        }
    }
    single<GetSyncStatus> {
        object : GetSyncStatus {
            override fun invoke(): Flow<DSyncStatus> = flowOf(DSyncStatus())
        }
    }
    single<GetAllowScreenshots> {
        object : GetAllowScreenshots {
            override fun invoke(): Flow<AllowScreenshots> = flowOf(allowScreenshots)
        }
    }
    single<PutAllowScreenshots> {
        object : PutAllowScreenshots {
            override fun invoke(value: AllowScreenshots): IO<Unit> = ioUnit()
        }
    }
}

/**
 * The real home content, with its own router like [HomeScreen]. Like
 * a desktop main window, it shows the hints of the shortcuts while
 * [shortcutHintsVisible], if set.
 */
internal class HomeHostRoute(
    private val routes: ImmutableList<HomeNavigationItem>,
    private val shortcutHintsVisible: State<Boolean>? = null,
) : Route {
    @Composable
    override fun Content() {
        WizardPreview {
            val initial = routes.first()
            CompositionLocalProvider(
                LocalShortcutHintsVisible provides (shortcutHintsVisible ?: LocalShortcutHintsVisible.current),
            ) {
                NavigationRouter(
                    id = "home",
                    initial = initial.route,
                    initialStackId = initial.stackId,
                ) { backStack ->
                    HomeScreenContent(
                        backStack = backStack,
                        routes = routes,
                    )
                }
            }
        }
    }
}

internal fun NavigationComposeHarness.focusedEditableText(): String? = scene
    .focusedOrNull()
    ?.getOrNull(SemanticsProperties.EditableText)
    ?.text
