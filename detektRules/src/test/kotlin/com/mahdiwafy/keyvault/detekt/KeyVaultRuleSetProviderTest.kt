package com.mahdiwafy.keyvault.detekt

import dev.detekt.api.Rule
import dev.detekt.api.RuleSetProvider
import org.junit.jupiter.api.Test
import java.io.File
import java.lang.reflect.Modifier
import java.util.ServiceLoader
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class KeyVaultRuleSetProviderTest {
    @Test
    fun `registers the keyvault rule set through ServiceLoader`() {
        val provider = ServiceLoader.load(
            RuleSetProvider::class.java,
            KeyVaultRuleSetProvider::class.java.classLoader,
        ).firstOrNull { it is KeyVaultRuleSetProvider }

        assertNotNull(provider, "KeyVaultRuleSetProvider is not registered in META-INF/services")
        assertEquals("keyvault", provider.ruleSetId.value)
    }

    @Test
    fun `provides every KeyVault rule`() {
        val ruleSet = KeyVaultRuleSetProvider().instance()

        val rules = ruleSet.rules.keys.map { it.value }
        assertEquals(
            compiledRules().map { it.simpleName }.sorted(),
            rules.sorted(),
            "A rule that is not in the rule set never runs, whatever the config says.",
        )
    }

    /** Every rule class that is compiled next to the provider. */
    private fun compiledRules(): List<Class<*>> {
        val provider = KeyVaultRuleSetProvider::class.java
        val root = File(provider.protectionDomain.codeSource.location.toURI())
        return root.walkTopDown()
            .filter { it.extension == "class" }
            .map { file ->
                val name = file.relativeTo(root).invariantSeparatorsPath
                    .removeSuffix(".class")
                    .replace('/', '.')
                Class.forName(name, false, provider.classLoader)
            }
            .filter { Rule::class.java.isAssignableFrom(it) && !Modifier.isAbstract(it.modifiers) }
            .toList()
    }
}
