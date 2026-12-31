package com.mahdiwafy.keyvault.feature.auth.nativeaccount.verify

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.fold
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatSurfaceExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.ItemGroup
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.fingerprint
import com.mahdiwafy.keyvault.res.generic_list_separator
import com.mahdiwafy.keyvault.res.native_fingerprint_text
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.MediumEmphasisAlpha
import com.mahdiwafy.keyvault.ui.ScaffoldColumn
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.monoFontFamily
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.stringResource

/** Maximum number of groups per row. */
private const val GROUPS_PER_ROW = 3

private val DigitsMaxWidth = 360.dp

private val DigitsGap = 20.dp

@Composable
internal fun NativeAccountVerifyScreen(accountId: String) {
    val loadableState = produceNativeAccountVerifyScreenState(
        accountId = accountId,
    )
    NativeAccountVerifyContent(
        loadableState = loadableState,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NativeAccountVerifyContent(loadableState: Loadable<NativeAccountVerifyState>) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.fingerprint),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        loadableState.fold(
            ifLoading = {
                SkeletonItem()
            },
            ifOk = { value ->
                NativeAccountVerifyBody(
                    state = value,
                )
            },
        )
    }
}

@Composable
private fun NativeAccountVerifyBody(state: NativeAccountVerifyState) {
    FlatSurfaceExpressive(
        elevation = 1.dp,
    ) {
        NativeFingerprintDigits(state.groups)
    }
    Spacer(Modifier.height(16.dp))
    Text(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.textHorizontalPadding),
        text = stringResource(Res.string.native_fingerprint_text),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
        color = LocalContentColor.current
            .combineAlpha(MediumEmphasisAlpha),
    )
    Spacer(Modifier.height(16.dp))
    ItemGroup {
        state.actions.forEach { action ->
            item {
                NativeFingerprintAction(
                    action = action,
                )
            }
        }
    }
}

/** Keep each group intact and in reading order, including with large text and RTL layouts. */
@Composable
private fun NativeFingerprintDigits(groups: List<String>) {
    val separator = stringResource(Res.string.generic_list_separator)
    val description = remember(groups, separator) {
        groups.joinToString(separator = separator) { it.toList().joinToString(separator = " ") }
    }
    val style = MaterialTheme.typography.headlineSmall.copy(fontFamily = monoFontFamily)
    val measurer = rememberTextMeasurer()
    val widest = remember(groups, style, measurer) {
        groups.maxOfOrNull { measurer.measure(it, style).size.width } ?: 0
    }
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.contentPadding, vertical = 24.dp)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        val rowWidth = min(maxWidth, DigitsMaxWidth)
        val groupWidth = with(LocalDensity.current) { widest.toDp() }
        val perRow = (GROUPS_PER_ROW downTo 2).firstOrNull { count ->
            groupWidth * count + DigitsGap * (count - 1) <= rowWidth
        } ?: 1
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier.widthIn(max = DigitsMaxWidth),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                groups.chunked(perRow).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(DigitsGap)) {
                        row.forEach { group ->
                            Text(
                                text = group,
                                style = style,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeFingerprintAction(action: FlatItemAction) {
    FlatItemSimpleExpressive(
        elevation = 1.dp,
        leading = {
            val leading = action.leading
            val icon = action.icon
            when {
                leading != null -> leading()
                icon != null -> Icon(icon, null)
            }
        },
        title = {
            Text(
                text = textResource(action.title),
            )
        },
        text = action.text?.let { text ->
            {
                Text(
                    text = textResource(text),
                )
            }
        },
        onClick = action.onClick,
    )
}
