package com.mahdiwafy.keyvault.feature.home.settings

import com.mahdiwafy.keyvault.common.service.flavor.FlavorConfig
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.browser_extension_autofill_windows_text
import com.mahdiwafy.keyvault.res.browser_extension_title
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsCatalogTest {
    @Test
    fun portableDesktopOffersSecretScansWithoutHostIntegrations() {
        val ids = settingsCatalog(
            config = FlavorConfig(isFreeAsBeer = true),
            platform = Platform.Desktop.Windows,
            release = true,
            portable = true,
        ).map { it.id }
        assertFalse("autofill" in ids)
        assertTrue(ids.containsAll(listOf("security", "behavior", "watchtower", "automatic_backups", "developer")))
        assertTrue(portableSettingAvailable(Setting.PLAINTEXT_SSH_KEY_SCAN))
        assertTrue(portableSettingAvailable(Setting.PLAINTEXT_DOTENV_SCAN))
        val hidden = listOf(
            Setting.SSH_SETTINGS, Setting.GPG_SETTINGS, Setting.CLI_SETTINGS, Setting.ENVIRONMENTS,
            Setting.AGENT_HISTORY_RETENTION, Setting.CONNECTED_APPS,
            Setting.SSH_AGENT_SETUP, Setting.GPG_AGENT, Setting.CLI, Setting.ENVIRONMENTS_MCP,
            Setting.BROWSER_EXTENSION_CONNECTORS, Setting.CREDENTIAL_PROVIDER, Setting.BIOMETRIC,
            Setting.LAUNCH_AT_LOGIN, Setting.START_IN_BACKGROUND, Setting.CLOSE_TO_TRAY, Setting.VAULT_PERSIST,
        )
        assertTrue(hidden.none(::portableSettingAvailable))
        assertTrue(portableSettingAvailable(Setting.YUBIKEY_UNLOCK))
        assertTrue(portableSettingAvailable(Setting.VAULT_LOCK_AFTER_TIMEOUT))
    }

    @Test
    fun `settings list has no subscription section on Android`() {
        val phone = Platform.Mobile.Android(isChromebook = false, isWatch = false, sdk = 35)
        for (config in listOf(FlavorConfig(isFreeAsBeer = true), FlavorConfig(isFreeAsBeer = false))) {
            val ids = settingsCatalog(config, platform = phone, release = true).map { it.id }
            assertFalse("subscription" in ids)
            assertTrue("app_link" in ids)
        }
    }

    @Test
    fun `native iOS groups the routes in a fixed order`() {
        val items = settingsCatalog(
            config = FlavorConfig(isFreeAsBeer = false),
            platform = Platform.Mobile.Ios.Native,
            release = true,
            includeDeveloper = false,
            includeAutomaticBackups = true,
        )
        assertEquals(
            listOf(
                "section.protection", "autofill", "security", "watchtower",
                "section.data", "automatic_backups", "app_link",
                "section.app", "display", "behavior",
                "section.about", "about",
            ),
            items.map { it.id },
        )
    }

    @Test
    fun `release watches hide unavailable features and debug overrides remain available`() {
        val platform = Platform.Mobile.Android(isChromebook = false, isWatch = true, sdk = 35)
        fun ids(release: Boolean) = settingsCatalog(
            config = FlavorConfig(isFreeAsBeer = true),
            platform = platform,
            release = release,
        ).map { it.id }

        val releaseIds = ids(true)
        assertFalse("autofill" in releaseIds)
        assertFalse("automatic_backups" in releaseIds)
        assertFalse("debug" in releaseIds)
        val debugIds = ids(false)
        assertTrue(debugIds.containsAll(listOf("autofill", "automatic_backups", "debug", "notifications")))
        // A watch never links its app.
        assertFalse("app_link" in releaseIds)
        assertFalse("app_link" in debugIds)
        // A watch keeps its behavior options under Appearance.
        assertFalse("behavior" in releaseIds)
        assertFalse("behavior" in debugIds)
    }

    @Test
    fun `release Windows offers autofill settings for its browser extension and passkey provider`() {
        val items = settingsCatalog(
            config = FlavorConfig(isFreeAsBeer = true),
            platform = Platform.Desktop.Windows,
            release = true,
        )
        val autofill = items.filterIsInstance<SettingsCatalogItem.Action>()
            .single { it.destination == SettingsDestination.AUTOFILL }
        assertEquals(Res.string.browser_extension_autofill_windows_text, autofill.text)
    }

    @Test
    fun `release desktop apps offer autofill settings for the browser extension`() {
        val platforms = listOf(
            Platform.Desktop.Linux(isFlatpak = false),
            Platform.Desktop.Linux(isFlatpak = true),
            Platform.Desktop.MacOS.Jvm(majorVersion = 26),
        )
        platforms.forEach { platform ->
            val autofill = settingsCatalog(
                config = FlavorConfig(isFreeAsBeer = true),
                platform = platform,
                release = true,
            ).filterIsInstance<SettingsCatalogItem.Action>()
                .single { it.destination == SettingsDestination.AUTOFILL }
            assertEquals(Res.string.browser_extension_title, autofill.text)
        }
        // An unknown desktop has no browser extension.
        val other = settingsCatalog(
            config = FlavorConfig(isFreeAsBeer = true),
            platform = Platform.Desktop.Other,
            release = true,
        )
        assertFalse(other.any { it.id == "autofill" })
    }

    @Test
    fun `desktop list has no subscription route`() {
        val platforms = listOf(
            Platform.Desktop.Linux(isFlatpak = false),
            Platform.Desktop.Windows,
            Platform.Desktop.MacOS.Jvm(majorVersion = 26),
        )
        platforms.forEach { platform ->
            for (free in listOf(false, true)) {
                val ids = settingsCatalog(
                    config = FlavorConfig(isFreeAsBeer = free),
                    platform = platform,
                    release = true,
                ).map { it.id }
                assertFalse("subscription" in ids)
                }
        }
    }

    @Test
    fun `host capability overrides only remove their own routes`() {
        val items = settingsCatalog(
            config = FlavorConfig(isFreeAsBeer = false),
            platform = Platform.Desktop.MacOS.Native(majorVersion = 26),
            release = true,
            includeAutofill = false,
            includeWatchtower = false,
            includeDeveloper = false,
            includeAutomaticBackups = false,
            includeAppLink = false,
            includeBehavior = false,
        )
        // A group whose routes are all removed loses its section too.
        assertEquals(
            listOf(
                "section.protection", "security",
                "section.app", "display",
                "section.about", "about",
            ),
            items.map { it.id },
        )
    }
}
