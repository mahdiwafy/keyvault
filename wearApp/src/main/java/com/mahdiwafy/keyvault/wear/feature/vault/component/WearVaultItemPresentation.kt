package com.mahdiwafy.keyvault.wear.feature.vault.component

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.wear.compose.material3.LocalContentColor
import androidx.wear.compose.material3.LocalTextStyle
import androidx.wear.compose.material3.Text
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemPresentation
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.empty_value
import com.mahdiwafy.keyvault.ui.DisabledEmphasisAlpha
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun WearVaultItemPresentationTitle(
    item: VaultItemPresentation,
    style: TextStyle = LocalTextStyle.current,
) {
    val title = item.title
        .takeUnless { it.isEmpty() }
    if (title != null) {
        Text(
            text = title,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = style,
        )
    } else {
        Text(
            text = stringResource(Res.string.empty_value),
            color = LocalContentColor.current
                .combineAlpha(DisabledEmphasisAlpha),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            style = style,
        )
    }
}

internal fun wearVaultItemPresentationText(
    item: VaultItemPresentation,
    maxLines: Int = if (item.source.type == DSecret.Type.SecureNote) 4 else 2,
): (@Composable RowScope.() -> Unit)? = item.text
    ?.takeIf { it.isNotEmpty() }
    ?.let { text ->
        // composable
        {
            Text(
                text = text,
                overflow = TextOverflow.Ellipsis,
                maxLines = maxLines,
            )
        }
    }
