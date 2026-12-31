package com.mahdiwafy.keyvault.buildplugins.cargo

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class RemapPathPrefixEnvironmentTest {
    @Test
    fun `keeps a path with whitespace whole`() {
        val repository = File("/work/my keyvault").absoluteFile
        val cargoHome = File("/home/builder/Build Tools/cargo").absoluteFile
        assertEquals(
            listOf(
                "--remap-path-prefix=${repository.path}=/keyvault",
                "--remap-path-prefix=${cargoHome.path}=/cargo",
            ),
            remapPathPrefixEnvironment(listOf(repository to "/keyvault", cargoHome to "/cargo"))
                .getValue("CARGO_ENCODED_RUSTFLAGS")
                .split('\u001f'),
        )
    }
}
