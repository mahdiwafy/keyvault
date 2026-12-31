package com.mahdiwafy.keyvault.feature.imports

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.feature.home.vault.component.RadioItem
import com.mahdiwafy.keyvault.feature.home.vault.component.itemGroup
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.theme.Dimens
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

/**
 * The snapshots of an open KeyVault backup, one of them selected.
 */
internal fun LazyListScope.importSnapshotsContent(
    stage: ImportState.Stage.Snapshots,
) {
    item("snapshots.header") {
        Text(
            modifier = Modifier
                .padding(
                    horizontal = Dimens.textHorizontalPadding,
                    vertical = 8.dp,
                ),
            text = stringResource(Res.string.import_backup_snapshots_text),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    itemGroup(
        items = stage.items,
        key = { "snapshots.${it.key}" },
    ) { snapshot ->
        ImportSnapshotItem(
            snapshot = snapshot,
        )
    }
    item("snapshots.cancel") {
        Column {
            Spacer(
                modifier = Modifier
                    .height(8.dp),
            )
            ImportTextButton(
                text = stringResource(Res.string.cancel),
                onClick = stage.onCancel,
            )
        }
    }
}

@Composable
private fun ImportSnapshotItem(
    snapshot: ImportState.Stage.Snapshots.Snapshot,
) {
    val itemsText = pluralStringResource(
        Res.plurals.import_backup_snapshot_items,
        snapshot.itemCount,
        snapshot.itemCount,
    )
    val text = if (snapshot.attachmentCount > 0) {
        val attachmentsText = pluralStringResource(
            Res.plurals.import_backup_snapshot_attachments,
            snapshot.attachmentCount,
            snapshot.attachmentCount,
        )
        "$itemsText · $attachmentsText"
    } else {
        itemsText
    }
    RadioItem(
        title = {
            Text(
                text = snapshot.createdAt,
            )
        },
        text = {
            Text(
                text = text,
            )
        },
        selected = snapshot.selected,
        onClick = snapshot.onClick,
    )
}
