package com.mahdiwafy.keyvault.common.service.cli.agent

import com.mahdiwafy.keyvault.build.BuildKonfig
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class CliAgentConfigTest {
    @Test
    fun `macOS development agent stays separate from the production socket`() {
        val socket = cliAgentConfig().defaultAgentSocketPath
        if (BuildKonfig.buildType == "DEV" && CurrentPlatform is Platform.Desktop.MacOS) {
            val home = Path.of(System.getProperty("user.home"))
            val uid = Files.getAttribute(home, "unix:uid") as Number
            assertEquals(Path.of("/tmp/keyvault-${uid.toLong()}/cli.sock"), socket)
            assertNotEquals(home.resolve(".keyvault/cli.sock"), socket)
        } else {
            assertNull(socket)
        }
    }
}
