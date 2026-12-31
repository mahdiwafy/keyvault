package com.mahdiwafy.keyvault.feature.send.add

import com.mahdiwafy.keyvault.feature.editor.model.EditorItem
import com.mahdiwafy.keyvault.feature.editor.switchItem
import com.mahdiwafy.keyvault.feature.editor.textItem
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope

internal suspend fun RememberStateFlowScope.produceTextSection(form: SendForm): List<EditorItem> = listOf(
    textItem(form.controls, SendFields.text),
    switchItem(SendFields.hidden, form.hidden),
)
