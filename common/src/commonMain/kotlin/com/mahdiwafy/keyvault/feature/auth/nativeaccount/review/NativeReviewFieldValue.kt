package com.mahdiwafy.keyvault.feature.auth.nativeaccount.review

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.mahdiwafy.keyvault.common.usecase.DateFormatter
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.empty_value
import com.mahdiwafy.keyvault.res.generic_detail_pair
import com.mahdiwafy.keyvault.res.native_conflicts_deleted
import com.mahdiwafy.keyvault.res.native_conflicts_unavailable
import com.mahdiwafy.keyvault.res.native_excluded_unavailable
import com.mahdiwafy.keyvault.res.native_review_no_preview
import com.mahdiwafy.keyvault.ui.theme.monoFontFamily
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NativeReviewFieldValue(
    path: String,
    deleted: Boolean,
    json: String?,
    folders: Map<String, String>,
    dates: DateFormatter,
    copy: Boolean,
) {
    val text = when {
        deleted -> stringResource(Res.string.native_conflicts_deleted)

        json == null && copy -> stringResource(Res.string.native_excluded_unavailable)

        json == null -> stringResource(Res.string.native_conflicts_unavailable)

        else -> {
            val value = remember(json) { Json.parseToJsonElement(json) }
            reviewText(
                path = path,
                value = value,
                folders = folders,
                dates = dates,
                join = { first, second -> stringResource(Res.string.generic_detail_pair, first, second) },
                label = { stringResource(it) },
            )
                ?.ifEmpty { stringResource(Res.string.empty_value) }
                ?: stringResource(Res.string.native_review_no_preview)
        }
    }
    SelectionContainer {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontFamily = if (path == "/login/password" && json != null && !deleted) monoFontFamily else null,
            color = if (deleted || json == null) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}
