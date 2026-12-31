package com.mahdiwafy.keyvault.feature.environments.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.ErrorView
import com.mahdiwafy.keyvault.feature.auth.common.TextFieldModel
import com.mahdiwafy.keyvault.feature.editor.model.EditorOwnership
import com.mahdiwafy.keyvault.feature.editor.ui.EditorOwnershipToolbar
import com.mahdiwafy.keyvault.feature.editor.ui.EditorSaveFab
import com.mahdiwafy.keyvault.feature.editor.ui.rememberSaveFabState
import com.mahdiwafy.keyvault.feature.filepicker.FileDrop
import com.mahdiwafy.keyvault.feature.filepicker.FileDropPlaceholder
import com.mahdiwafy.keyvault.feature.filepicker.fileDropTarget
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.home.vault.component.SectionDivider
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.description
import com.mahdiwafy.keyvault.res.environments_name
import com.mahdiwafy.keyvault.res.environments_variables
import com.mahdiwafy.keyvault.res.error_failed_unknown
import com.mahdiwafy.keyvault.ui.DefaultProgressBar
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.FlatTextField
import com.mahdiwafy.keyvault.ui.OptionsButton
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.focus.FocusRequester2
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonText
import com.mahdiwafy.keyvault.ui.skeleton.skeletonItems
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun EnvironmentEditScreen(
    environmentId: String?,
) {
    val loadableState = produceEnvironmentEditState(
        environmentId = environmentId,
    )
    EnvironmentEditScreen(
        loadableState = loadableState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnvironmentEditScreen(
    loadableState: Loadable<EnvironmentEditState>,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    val state = loadableState.getOrNull()
    val fileDrop = state?.fileDrop
    var fileDragActive by remember(fileDrop != null) {
        mutableStateOf(false)
    }
    ScaffoldLazyColumn(
        modifier = Modifier
            .fileDropTarget(
                onDragActiveChange = { isActive ->
                    fileDragActive = isActive
                },
                onFileDrop = fileDrop?.onFileDrop,
            )
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            EnvironmentEditToolbar(
                state = state,
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionState = rememberSaveFabState(
            onSave = state?.enabledSave,
            visible = state?.onSave != null,
        ),
        floatingActionButton = { EditorSaveFab() },
        overlay = {
            DefaultProgressBar(
                visible = state?.busy == true,
            )
        },
        listVerticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        populateItems(
            loadableState = loadableState,
            fileDrop = fileDrop?.takeIf { fileDragActive },
        )
    }
}

private const val TITLE_SKELETON_WIDTH_FRACTION = 0.4f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnvironmentEditToolbar(
    state: EnvironmentEditState?,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    LargeToolbar(
        title = {
            EnvironmentEditTitle(
                title = state?.title,
            )
        },
        navigationIcon = {
            NavigationIcon()
        },
        actions = {
            OptionsButton(
                actions = state?.actions.orEmpty(),
            )
        },
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun EnvironmentEditTitle(
    title: String?,
) {
    if (title != null) {
        Text(title)
    } else {
        SkeletonText(
            modifier = Modifier
                .fillMaxWidth(TITLE_SKELETON_WIDTH_FRACTION),
        )
    }
}

private fun LazyListScope.populateItems(
    loadableState: Loadable<EnvironmentEditState>,
    fileDrop: FileDrop?,
) {
    if (loadableState !is Loadable.Ok) {
        skeletonItems(
            count = 3,
        )
        return
    }

    val content = loadableState.value.content
    if (content == null) {
        item("error") {
            ErrorView(
                text = {
                    Text(
                        text = stringResource(Res.string.error_failed_unknown),
                    )
                },
            )
        }
        return
    }
    populateContent(
        content = content,
        fileDrop = fileDrop,
    )
}

private fun LazyListScope.populateContent(
    content: EnvironmentEditState.Content,
    fileDrop: FileDrop?,
) {
    item("ownership") {
        EnvironmentOwnershipItem(
            ownership = content.ownership,
        )
    }
    item("ownership.section") {
        SectionDivider()
    }
    if (content.note != null) {
        item("note") {
            FlatSimpleNote(
                note = content.note,
            )
        }
    }
    item("name") {
        EnvironmentNameItem(
            name = content.name,
            requestFocus = content.create,
        )
    }
    item("description") {
        FlatTextField(
            modifier = Modifier
                .padding(horizontal = Dimens.fieldHorizontalPadding),
            label = stringResource(Res.string.description),
            value = content.description,
            shapeState = ShapeState.END,
        )
    }
    item("variables.section") {
        Section(
            text = stringResource(Res.string.environments_variables),
        )
    }
    if (fileDrop != null) {
        item("variables.drop") {
            FileDropPlaceholder(
                text = fileDrop.text,
            )
        }
    }
    content.variables.forEach { variable ->
        item(variable.key) {
            EnvironmentVariableItem(
                variable = variable,
            )
        }
    }
    item("variables.add") {
        EnvironmentAddVariableItem(
            actions = content.addActions,
        )
    }
}

@Composable
private fun EnvironmentOwnershipItem(
    ownership: EditorOwnership,
) {
    EditorOwnershipToolbar(
        account = ownership.account,
        organization = ownership.organization,
        collection = ownership.collection,
        folder = ownership.folder,
        onClick = ownership.onClick,
    )
}

@Composable
private fun EnvironmentNameItem(
    name: TextFieldModel,
    requestFocus: Boolean,
) {
    val focusRequester = remember {
        FocusRequester2()
    }
    if (requestFocus) {
        LaunchedEffect(focusRequester) {
            focusRequester.requestFocus()
        }
    }
    FlatTextField(
        modifier = Modifier
            .padding(horizontal = Dimens.fieldHorizontalPadding),
        focusRequester = focusRequester,
        label = stringResource(Res.string.environments_name),
        value = name,
        shapeState = ShapeState.START,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Next,
        ),
    )
}
