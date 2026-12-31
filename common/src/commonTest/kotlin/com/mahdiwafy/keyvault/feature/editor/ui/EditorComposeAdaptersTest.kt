package com.mahdiwafy.keyvault.feature.editor.ui

import com.mahdiwafy.keyvault.feature.editor.RowActions
import com.mahdiwafy.keyvault.feature.editor.RowType
import com.mahdiwafy.keyvault.feature.editor.buildAddRowActions
import com.mahdiwafy.keyvault.feature.editor.buildEditorActions
import com.mahdiwafy.keyvault.feature.editor.section
import com.mahdiwafy.keyvault.presentation.editor.EditorAction
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.FlatItemAction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class EditorComposeAdaptersTest {
    @Test
    fun rowActionIdentityUsesTheTypeEvenWhenTranslatedTitlesMatch() = runTest {
        val additions = mutableListOf<String>()
        val owner = object : RowActions<String> {
            override fun add(
                type: String,
                arg: String?,
            ) {
                additions += type
            }
        }
        val types = flowOf(listOf(RowType("first", "Label"), RowType("second", "Label")))
        val rows = owner.buildAddRowActions(types, "login.add") { it }.first().single()
        val actions = rows.asContextItems().filterIsInstance<FlatItemAction>()
        assertEquals(listOf("login.add.first", "login.add.second"), actions.map { it.id })
        assertNotNull(actions.last().onClick).invoke()
        assertEquals(listOf("second"), additions)
        assertTrue(owner.buildAddRowActions(flowOf(emptyList()), "login.add") { it }.first().isEmpty())
    }

    @Test
    fun menuSectionsPreserveSelectedAndDestructiveActions() {
        val items = buildEditorActions {
            section { add(EditorAction("choice", "Label", selected = true, onClick = {})) }
            section {}
            section { add(EditorAction("remove", "Label", danger = true, onClick = {})) }
        }.asContextItems()
        assertEquals(3, items.size)
        assertTrue(assertIs<FlatItemAction>(items.first()).selected)
        assertIs<ContextItem.Section>(items[1])
        assertTrue(assertIs<FlatItemAction>(items.last()).danger)
    }
}
