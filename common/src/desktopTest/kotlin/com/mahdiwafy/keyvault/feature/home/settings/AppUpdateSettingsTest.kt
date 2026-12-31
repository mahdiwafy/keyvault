@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package com.mahdiwafy.keyvault.feature.home.settings

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.mahdiwafy.keyvault.common.io.bindBlocking
import com.mahdiwafy.keyvault.common.model.AppUpdateLevel
import com.mahdiwafy.keyvault.common.model.DAppUpdate
import com.mahdiwafy.keyvault.common.service.keyvalue.impl.JsonKeyValueStore
import com.mahdiwafy.keyvault.common.service.settings.impl.SettingsRepositoryImpl
import com.mahdiwafy.keyvault.common.service.text.impl.Base64ServiceImpl
import com.mahdiwafy.keyvault.common.usecase.GetAppUpdate
import com.mahdiwafy.keyvault.common.usecase.GetAppVersion
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppUpdateDelayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppUpdateDelayVariantsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAppUpdateLevelImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAppUpdateDelayImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAppUpdateLevelImpl
import com.mahdiwafy.keyvault.feature.home.settings.component.settingAboutAppProvider
import com.mahdiwafy.keyvault.feature.home.settings.component.settingAppUpdateDelayProvider
import com.mahdiwafy.keyvault.feature.home.settings.component.settingAppUpdateLevelProvider
import com.mahdiwafy.keyvault.feature.home.vault.apple.RecordingNavigationController
import com.mahdiwafy.keyvault.feature.navigation.LocalNavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.ui.advanceTimeBy
import com.mahdiwafy.keyvault.ui.clickText
import com.mahdiwafy.keyvault.ui.mergedNodes
import com.mahdiwafy.keyvault.ui.nodeWithText
import com.mahdiwafy.keyvault.ui.texts
import com.mahdiwafy.keyvault.ui.withScene
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days

class AppUpdateSettingsTest {
    private val settings = SettingsRepositoryImpl(JsonKeyValueStore(), Json, Base64ServiceImpl())

    private val windowCoroutineScope = object : WindowCoroutineScope {
        override val coroutineContext = Dispatchers.Unconfined
    }

    private val url = "https://github.com/mahdiwafy/keyvault/releases/tag/r20261116"

    @Test
    fun `level picker saves the chosen level`() {
        val provider = settingAppUpdateLevelProvider(
            getAppUpdateLevel = GetAppUpdateLevelImpl(settings),
            putAppUpdateLevel = PutAppUpdateLevelImpl(settings),
            windowCoroutineScope = windowCoroutineScope,
        )
        val initial = runBlocking { assertNotNull(provider.first()) }
        assertTrue("update" in initial.search!!.tokens)
        withScene({ initial.content() }) {
            nodeWithText("All releases")
            clickText("Notify about updates")
            advanceTimeBy(1_000L)
            clickText("Major releases")
        }
        assertEquals(AppUpdateLevel.MAJOR, runBlocking { settings.getAppUpdateLevel().first() })

        val updated = runBlocking { assertNotNull(provider.first()) }
        withScene({ updated.content() }) {
            nodeWithText("Major releases")
        }
    }

    @Test
    fun `delay picker shows immediately for no delay and saves the chosen delay`() {
        settings.setAppUpdateDelay(Duration.ZERO).bindBlocking()
        val provider = settingAppUpdateDelayProvider(
            getAppUpdateDelay = GetAppUpdateDelayImpl(settings),
            getAppUpdateDelayVariants = GetAppUpdateDelayVariantsImpl(),
            putAppUpdateDelay = PutAppUpdateDelayImpl(settings),
            windowCoroutineScope = windowCoroutineScope,
            context = LeContext(),
        )
        val initial = runBlocking { assertNotNull(provider.first()) }
        withScene({ initial.content() }) {
            nodeWithText("Immediately")
            clickText("Wait after a release")
            advanceTimeBy(1_000L)
            clickText("3 days")
        }
        assertEquals(3.days, runBlocking { settings.getAppUpdateDelay().first() })
    }

    @Test
    fun `app version row shows no update without one`() {
        val item = appVersionItem(update = null)
        withScene({ item.content() }) {
            nodeWithText("3.7.0")
            val hasUpdate = mergedNodes().any { node ->
                node.texts().any { it.startsWith("Update available") }
            }
            assertTrue(!hasUpdate)
            assertNull(clickActionOrNull("App version"))
        }
    }

    @Test
    fun `app version row opens the link of an update`() {
        val item = appVersionItem(update = DAppUpdate(version = "3.8.2", url = url, eligibleTag = "r20261116"))
        val controller = RecordingNavigationController(CoroutineScope(Dispatchers.Unconfined))
        withScene({
            CompositionLocalProvider(LocalNavigationController provides controller) { item.content() }
        }) {
            nodeWithText("3.7.0")
            nodeWithText("Update available: 3.8.2")
            clickText("App version")
        }
        val intent = assertNotNull(controller.intents.singleOrNull() as? NavigationIntent.NavigateToBrowser)
        assertEquals(url, intent.url)
    }

    @Test
    fun `app version row without a link is not clickable`() {
        val item = appVersionItem(update = DAppUpdate(version = "3.8.2", url = null, eligibleTag = "r20261116"))
        withScene({ item.content() }) {
            nodeWithText("Update available: 3.8.2")
            assertNull(clickActionOrNull("App version"))
        }
    }

    private fun appVersionItem(update: DAppUpdate?) = runBlocking {
        val provider = settingAboutAppProvider(
            getAppVersion = object : GetAppVersion {
                override fun invoke() = flowOf("3.7.0")
            },
            getAppUpdate = object : GetAppUpdate {
                override fun invoke() = flowOf(update)
            },
        )
        assertNotNull(provider.first())
    }
}

/** The click action of the row with the [label], or `null` if the row is not clickable. */
private fun ImageComposeScene.clickActionOrNull(label: String): (() -> Boolean)? =
    nodeWithText(label).config
        // A row without a click handler is a disabled clickable.
        .takeUnless { SemanticsProperties.Disabled in it }
        ?.getOrNull(SemanticsActions.OnClick)
        ?.action
