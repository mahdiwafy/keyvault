@file:JvmName("GeneratorStateUtils")

package com.mahdiwafy.keyvault.feature.watchtower.alerts

import kotlin.jvm.JvmName

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.DWatchtowerAlert
import com.mahdiwafy.keyvault.common.model.DWatchtowerAlertType
import com.mahdiwafy.keyvault.common.model.GroupableShapeItem
import com.mahdiwafy.keyvault.common.model.ShapeState
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItem2
import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItemIcon
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.ui.FlatItemAction
import com.mahdiwafy.keyvault.ui.Selection
import kotlinx.collections.immutable.ImmutableList

@Immutable
data class WatchtowerNewAlertsState(
    val selection: Selection?,
    val options: ImmutableList<FlatItemAction>,
    val items: ImmutableList<Item>,
    val onMarkAllRead: () -> Unit,
) {
    sealed interface Item {
        val id: String

        @Immutable
        data class Alert(
            override val id: String,
            val item: VaultItem2.Item,
            val cipher: DSecret,
            val type: DWatchtowerAlertType,
            val alert: DWatchtowerAlert,
            val date: String,
            val read: Boolean,
        ) : Item, GroupableShapeItem<Alert> {
            override fun withShape(shape: Int): Alert {
                val cipherItem = item.copy(
                    shapeState = shape,
                )
                return copy(item = cipherItem)
            }
        }

        @Immutable
        data class Section(
            override val id: String,
            val text: TextHolder? = null,
            val caps: Boolean = true,
        ) : Item
    }
}
