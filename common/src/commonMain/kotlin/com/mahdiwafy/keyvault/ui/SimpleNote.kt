package com.mahdiwafy.keyvault.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemLayoutExpressive
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.ui.theme.info
import com.mahdiwafy.keyvault.ui.theme.infoContainer
import com.mahdiwafy.keyvault.ui.theme.ok
import com.mahdiwafy.keyvault.ui.theme.okContainer
import com.mahdiwafy.keyvault.ui.theme.onInfoContainer
import com.mahdiwafy.keyvault.ui.theme.onOkContainer
import com.mahdiwafy.keyvault.ui.theme.onWarningContainer
import com.mahdiwafy.keyvault.ui.theme.warning
import com.mahdiwafy.keyvault.ui.theme.warningContainer

@Immutable
data class SimpleNote(
    val text: String,
    val type: Type,
) {
    @Immutable
    enum class Type {
        OK,
        INFO,
        WARNING,
        ERROR,
    }
}

@Composable
fun FlatSimpleNote(
    modifier: Modifier = Modifier,
    note: SimpleNote,
) {
    FlatSimpleNote(
        modifier = modifier,
        type = note.type,
        text = note.text,
    )
}

@Composable
fun FlatSimpleNote(
    modifier: Modifier = Modifier,
    type: SimpleNote.Type,
    title: String? = null,
    text: String? = null,
    leading: (@Composable RowScope.() -> Unit)? = null,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    icon: Boolean = true,
) {
    val tintColor = when (type) {
        SimpleNote.Type.OK -> MaterialTheme.colorScheme.ok
        SimpleNote.Type.INFO -> MaterialTheme.colorScheme.info
        SimpleNote.Type.WARNING -> MaterialTheme.colorScheme.warning
        SimpleNote.Type.ERROR -> MaterialTheme.colorScheme.error
    }
    val surfaceColor = when (type) {
        SimpleNote.Type.OK -> MaterialTheme.colorScheme.okContainer
        SimpleNote.Type.INFO -> MaterialTheme.colorScheme.infoContainer
        SimpleNote.Type.WARNING -> MaterialTheme.colorScheme.warningContainer
        SimpleNote.Type.ERROR -> MaterialTheme.colorScheme.errorContainer
    }
    val contentColor = when (type) {
        SimpleNote.Type.OK -> MaterialTheme.colorScheme.onOkContainer
        SimpleNote.Type.INFO -> MaterialTheme.colorScheme.onInfoContainer
        SimpleNote.Type.WARNING -> MaterialTheme.colorScheme.onWarningContainer
        SimpleNote.Type.ERROR -> MaterialTheme.colorScheme.onErrorContainer
    }
    FlatItemLayoutExpressive(
        modifier = modifier,
        backgroundColor = surfaceColor
            .combineAlpha(DisabledEmphasisAlpha),
        contentColor = contentColor,
        leading = if (icon) {
            // composable
            leading@{
                if (leading != null) {
                    leading.invoke(this)
                    return@leading
                }

                val imageVector = when (type) {
                    SimpleNote.Type.OK -> Icons.Outlined.Check
                    SimpleNote.Type.INFO -> Icons.Outlined.Info
                    SimpleNote.Type.WARNING -> Icons.Outlined.Warning
                    SimpleNote.Type.ERROR -> Icons.Outlined.ErrorOutline
                }
                Icon(
                    imageVector = imageVector,
                    contentDescription = null,
                    tint = tintColor,
                )
            }
        } else {
            null
        },
        content = {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = contentColor,
                )
            }
            if (text != null) {
                val textColor = if (title != null) {
                    LocalContentColor.current
                        .combineAlpha(MediumEmphasisAlpha)
                } else {
                    LocalContentColor.current
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor,
                )
            }
            if (content != null) {
                content()
            }
        },
        trailing = trailing,
        onClick = onClick,
        enabled = enabled,
    )
}
