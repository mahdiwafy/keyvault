package com.mahdiwafy.keyvault.feature.agent.filter

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.agent_filters_title
import com.mahdiwafy.keyvault.res.items_n
import com.mahdiwafy.keyvault.res.protocol_gpg
import com.mahdiwafy.keyvault.res.protocol_ssh
import com.mahdiwafy.keyvault.ui.advanceTimeBy
import com.mahdiwafy.keyvault.ui.mergedNodes
import com.mahdiwafy.keyvault.ui.mouseClick
import com.mahdiwafy.keyvault.ui.nodeWithText
import com.mahdiwafy.keyvault.ui.nodeWithTextOrNull
import com.mahdiwafy.keyvault.ui.withScene
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class KeyAgentFiltersScreenTest {
    @Test
    fun bothProtocolsShowTheTitleWhileLoadingAndSaveTheCurrentDraft() = runBlocking {
        val count = getString(Res.string.items_n, "2")
        for (protocol in listOf(Res.string.protocol_ssh, Res.string.protocol_gpg)) {
            val title = getString(Res.string.agent_filters_title, getString(protocol))
            val state = mutableStateOf<Loadable<KeyAgentFiltersState>>(Loadable.Loading)
            val actions = mutableListOf<String>()
            withScene(content = { KeyAgentFiltersScreen(protocol, state.value) }) {
                nodeWithText(title)
                assertEquals(0, buttons().size)
                assertNull(nodeWithTextOrNull(count))

                state.value = Loadable.Ok(
                    KeyAgentFiltersState(
                        count = 1,
                        onSave = { actions += "old save" },
                        onReset = { actions += "reset" },
                    ),
                )
                advanceTimeBy(500)
                mouseClick(buttons().first().boundsInRoot.center)
                assertEquals(listOf("reset"), actions)

                state.value = Loadable.Ok(KeyAgentFiltersState(count = 2, onSave = { actions += "save" }))
                advanceTimeBy(500)
                nodeWithText(title)
                nodeWithText(count)
                val (reset, save) = buttons()
                mouseClick(reset.boundsInRoot.center)
                mouseClick(save.boundsInRoot.center)
                assertEquals(listOf("reset", "save"), actions)
            }
        }
    }

    // With no navigation stack or filter rows the only buttons are Reset above Save.
    private fun ImageComposeScene.buttons() = mergedNodes()
        .filter { it.config.getOrNull(SemanticsProperties.Role) == Role.Button }
        .sortedBy { it.boundsInRoot.top }
}
