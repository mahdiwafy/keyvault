package com.mahdiwafy.keyvault.common.service.sshagent.bookmarks.impl

import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.io.path.createTempDirectory
import kotlin.io.path.writeText
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SshConfigIncludeTest {
    private val home: Path = Path.of("/home/me").toAbsolutePath()
    private val file: Path = home.resolve(".ssh").resolve("keyvault").resolve("config")

    private fun includes(text: String) = sshConfigIncludes(
        text = text,
        file = file,
        userHome = home,
    )

    @Test
    fun `finds the block of the setup`() {
        val text = """
            # >>> KeyVault ssh-bookmarks >>>
            Include "~/.ssh/keyvault/config"
            # <<< KeyVault ssh-bookmarks <<<
            Host *
              IdentityAgent "/tmp/agent.sock"
        """.trimIndent()
        assertTrue(includes(text))
    }

    @Test
    fun `finds an absolute path and a path relative to the ssh directory`() {
        assertTrue(includes("Include $file\n"))
        assertTrue(includes("Include keyvault/config\n"))
    }

    @Test
    fun `finds an equals sign and any case of the keyword`() {
        assertTrue(includes("  INCLUDE=~/.ssh/keyvault/config\n"))
        assertTrue(includes("include = ~/.ssh/keyvault/config\n"))
    }

    @Test
    fun `finds a quoted path with spaces`() {
        val home = Path.of("/home/my name").toAbsolutePath()
        val text = """Include "~/.ssh/keyvault/config"""" + "\n"
        assertTrue(
            sshConfigIncludes(
                text = text,
                file = home.resolve(".ssh").resolve("keyvault").resolve("config"),
                userHome = home,
            ),
        )
        assertTrue(includes("Include '~/.ssh/keyvault/config'\n"))
        assertTrue(includes("Include ~/.ssh/other/../keyvault/config\n"))
    }

    @Test
    fun `finds one of several arguments`() {
        assertTrue(includes("Include ~/.ssh/config.d/* ~/.ssh/keyvault/config\n"))
    }

    @Test
    fun `finds a pattern`() {
        assertTrue(includes("Include ~/.ssh/*/config\n"))
        assertTrue(includes("Include ~/.ssh/keyguar?/conf*\n"))
    }

    @Test
    fun `ignores comments and invalid lines`() {
        assertFalse(includes(""))
        assertFalse(includes("# Include ~/.ssh/keyvault/config\n"))
        assertFalse(includes("Include ~/.ssh/other # ~/.ssh/keyvault/config\n"))
        // OpenSSH rejects an unterminated quote.
        assertFalse(includes("Include \"~/.ssh/keyvault/config\n"))
    }

    @Test
    fun `ignores other files`() {
        assertFalse(includes("Include ~/.ssh/keyvault/config.bak\n"))
        assertFalse(includes("Include ~/.ssh/config.d/*\n"))
        assertFalse(includes("Include ~/*/config\n"))
        // A pattern matches a leading dot only literally.
        assertFalse(includes("Include ~/*/keyvault/config\n"))
        assertFalse(includes("IdentityFile ~/.ssh/keyvault/config\n"))
        assertFalse(includes("Includes ~/.ssh/keyvault/config\n"))
    }

    @Test
    fun `ignores an include that applies to some hosts`() {
        val text = """
            Host work
              User me
            Include "~/.ssh/keyvault/config"
        """.trimIndent()
        assertFalse(includes(text))
        assertFalse(includes("Match all\nInclude ~/.ssh/keyvault/config\n"))
        assertFalse(includes("  host=* \nInclude ~/.ssh/keyvault/config\n"))
    }

    @Test
    fun `follows nested includes`() {
        val home = createTempDirectory("ssh-config-include")
        try {
            val ssh = home.resolve(".ssh").createDirectories()
            val file = ssh.resolve("keyvault").resolve("config")
            fun includes(text: String) = sshConfigIncludes(text, file, home)

            ssh.resolve("config.d").createDirectories()
            ssh.resolve("config.d").resolve("00-keyvault")
                .writeText("Include ~/.ssh/keyvault/config\n")
            assertTrue(includes("Include ~/.ssh/config.d/*\n"))
            assertTrue(includes("Include config.d/00-keyvault\n"))

            ssh.resolve("config.d").resolve("00-keyvault")
                .writeText("Host work\n  Include ~/.ssh/keyvault/config\n")
            assertFalse(includes("Include ~/.ssh/config.d/*\n"))

            // A loop ends.
            ssh.resolve("config").writeText("Include ~/.ssh/config\n")
            assertFalse(includes("Include ~/.ssh/config\n"))
        } finally {
            home.toFile().deleteRecursively()
        }
    }
}
