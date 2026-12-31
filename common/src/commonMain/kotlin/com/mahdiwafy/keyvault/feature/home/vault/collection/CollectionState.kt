package com.mahdiwafy.keyvault.feature.home.vault.collection

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.common.model.DOrganization
import com.mahdiwafy.keyvault.common.model.Loadable

/**
 * @author Wafy
 */
@Immutable
data class CollectionState(
    val content: Loadable<Content?> = Loadable.Loading,
    val onClose: (() -> Unit)? = null,
) {
    @Immutable
    data class Content(
        val title: String,
        val organization: DOrganization?,
        val config: Config,
    ) {
        @Immutable
        data class Config(
            val readOnly: Boolean,
            val hidePasswords: Boolean,
        )
    }
}
