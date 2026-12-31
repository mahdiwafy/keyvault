package com.mahdiwafy.keyvault.feature.changekdf

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.changepassword.ChangePasswordFab
import com.mahdiwafy.keyvault.feature.changepassword.rememberChangePasswordFabState
import com.mahdiwafy.keyvault.feature.masterkdf.MasterKdfForm
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.PasswordFlatTextField
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonText
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonTextField
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

@Composable
fun ChangeKdfScreen() {
    val loadableState = changeKdfState()
    loadableState.fold(
        ifLoading = {
            ChangeKdfScaffoldSkeleton()
        },
        ifOk = { state ->
            ChangeKdfScreen(
                state = state,
            )
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChangeKdfScaffoldSkeleton() {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            ChangeKdfToolbar(
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        changeKdfContentSkeleton()
    }
}

private fun LazyListScope.changeKdfContentSkeleton() {
    item("password.skeleton") {
        SkeletonTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.horizontalPadding),
        )
    }
    item("password.kdf.spacer.skeleton") {
        Spacer(Modifier.height(16.dp))
    }
    item("kdf.note.skeleton") {
        SkeletonText(
            modifier = Modifier
                .padding(horizontal = Dimens.textHorizontalPadding)
                .fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall,
            emphasis = MediumEmphasisAlpha,
        )
    }
    repeat(MASTER_KDF_FIELD_COUNT) { index ->
        item("kdf.field.$index.skeleton") {
            SkeletonTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.horizontalPadding)
                    .padding(top = 8.dp),
            )
        }
    }
}

private const val MASTER_KDF_FIELD_COUNT = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChangeKdfToolbar(
    scrollBehavior: TopAppBarScrollBehavior,
) {
    LargeToolbar(
        title = {
            Text(
                text = stringResource(Res.string.masterkdf_title),
            )
        },
        navigationIcon = {
            NavigationIcon()
        },
        scrollBehavior = scrollBehavior,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeKdfScreen(
    state: ChangeKdfState,
) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            ChangeKdfToolbar(
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionState = rememberChangePasswordFabState(
            onConfirm = state.onConfirm,
        ),
        floatingActionButton = {
            ChangePasswordFab(
                isLoading = state.isLoading,
                text = stringResource(Res.string.save),
            )
        },
    ) {
        changeKdfContent(
            state = state,
        )
    }
}

private fun LazyListScope.changeKdfContent(
    state: ChangeKdfState,
) {
    item("password") {
        PasswordFlatTextField(
            modifier = Modifier
                .padding(horizontal = Dimens.horizontalPadding),
            value = state.password,
            label = stringResource(Res.string.current_password),
        )
    }
    item("password.kdf.spacer") {
        Spacer(Modifier.height(16.dp))
    }
    item("kdf") {
        MasterKdfForm(
            state = state.kdf,
        )
    }
}
