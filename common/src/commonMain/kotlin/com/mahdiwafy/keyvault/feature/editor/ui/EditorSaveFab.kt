package com.mahdiwafy.keyvault.feature.editor.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.rememberUpdatedState
import com.mahdiwafy.keyvault.feature.editor.EditorState
import com.mahdiwafy.keyvault.feature.editor.keyboard.editorSaveShortcut
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.editor_review
import com.mahdiwafy.keyvault.res.editor_save_again
import com.mahdiwafy.keyvault.res.editor_save_as_new
import com.mahdiwafy.keyvault.res.save
import com.mahdiwafy.keyvault.ui.DefaultFab
import com.mahdiwafy.keyvault.ui.FabScope
import com.mahdiwafy.keyvault.ui.FabState
import com.mahdiwafy.keyvault.ui.shortcut.ShortcutTooltip
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun rememberSaveFabState(
    onSave: (() -> Unit)?,
    visible: Boolean = onSave != null,
): State<FabState?> = rememberUpdatedState(
    if (visible) FabState(onClick = onSave, model = null) else null,
)

@Composable
internal fun FabScope.EditorSaveFab(editor: EditorState? = null) {
    val review = editor?.review != null
    val label = when {
        review -> Res.string.editor_review
        editor?.deleted != null -> Res.string.editor_save_as_new
        editor?.saveFeedback == EditorState.SaveFeedback.SaveAgain -> Res.string.editor_save_again
        else -> Res.string.save
    }
    ShortcutTooltip(editorSaveShortcut) {
        DefaultFab(
            icon = {
                Icon(
                    imageVector = if (review) Icons.Outlined.RateReview else Icons.Outlined.Save,
                    contentDescription = null,
                )
            },
            text = {
                Text(stringResource(label))
            },
        )
    }
}
