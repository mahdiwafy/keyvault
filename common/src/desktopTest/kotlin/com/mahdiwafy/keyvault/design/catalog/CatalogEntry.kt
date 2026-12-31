package com.mahdiwafy.keyvault.design.catalog

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.ui.ProvideScaffoldLocalValues
import com.mahdiwafy.keyvault.ui.screenMaxWidth
import com.mahdiwafy.keyvault.ui.theme.Dimens

/** A sample of one component, drawn by `./gradlew :common:renderDesign --args="<id>"`. */
internal class CatalogEntry(
    val id: String,
    val group: String,
    val useWhen: String,
    val content: @Composable () -> Unit,
)

/** Every sample. `.agents/skills/design-screen/references/components.md` lists them too. */
internal val catalogEntries: List<CatalogEntry> =
    foundationEntries + listEntries + formEntries + feedbackEntries + screenEntries + templateEntries

/** Stacks samples with the gutters and the width that `ScaffoldColumn` sets. */
@Composable
internal fun CatalogPage(content: @Composable ColumnScope.() -> Unit) {
    ProvideScaffoldLocalValues(expressive = true) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .widthIn(max = screenMaxWidth)
                .padding(vertical = Dimens.verticalPadding),
            content = content,
        )
    }
}
