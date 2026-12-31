package com.mahdiwafy.keyvault.desktop.ui

import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals

class CliAgentIntegrationTest {
    @Test
    fun `Store settings and MCP keep the bundled path without a CLI alias`() {
        val family = "14896MahdiWafy.KeyVaultApp_ytzb51mpgqjgj"
        val bundled = Path.of("WindowsApps/KeyVault/app/resources/keyvault.exe")
        assertEquals(bundled.toAbsolutePath(), externalCliPath(bundled, true, family, null, "unused"))
    }

    @Test
    fun `sideloaded MSIX uses the package family alias across updates`() {
        val localAppData = Path.of("Local App Data").toAbsolutePath()
        val family = "MahdiWafy.KeyVault_abcd123456789"
        val expected = localAppData.resolve("Microsoft/WindowsApps/$family/keyvault.exe")
        for (version in listOf("3.10.0.0", "3.11.0.0")) {
            val bundled = Path.of("WindowsApps/${family}_$version/app/resources/keyvault.exe")
            assertEquals(expected, externalCliPath(bundled, false, family, localAppData.toString(), "unused"))
        }
    }

    @Test
    fun `MSIX finds the per-user alias when LocalAppData is absent`() {
        val family = "MahdiWafy.KeyVault_abcd123456789"
        val home = Path.of("User Home").toAbsolutePath()
        val expected = home.resolve("AppData/Local/Microsoft/WindowsApps/$family/keyvault.exe")
        val bundled = Path.of("WindowsApps/KeyVault/app/resources/keyvault.exe")
        assertEquals(expected, externalCliPath(bundled, false, family, null, home.toString()))
    }

    @Test
    fun `unpackaged installs keep the bundled CLI path`() {
        val bundled = Path.of("app/resources/keyvault")
        assertEquals(bundled.toAbsolutePath(), externalCliPath(bundled, false, null, null, "unused"))
    }

    @Test
    fun `MCP connects to the configured agent socket`() {
        val socket = Path.of("/tmp/keyvault-501/cli.sock")

        assertEquals(
            listOf("mcp", "--socket", socket.toAbsolutePath().toString()),
            environmentMcpArguments("keyvault", flatpak = false, socketPath = socket),
        )
    }

    @Test
    fun `Flatpak forwards the subcommand and socket argument after the application id`() {
        val command = "/app/bin/keyvault"
        val socket = Path.of("/run/user/1000/app/com.mahdiwafy.keyvault/cli.sock")
        val prefix = listOf("run", "--command=$command", "com.mahdiwafy.keyvault", "mcp")

        assertEquals(prefix, environmentMcpArguments(command, flatpak = true, socketPath = null))
        assertEquals(
            prefix + listOf("--socket", socket.toAbsolutePath().toString()),
            environmentMcpArguments(command, flatpak = true, socketPath = socket),
        )
    }
}
