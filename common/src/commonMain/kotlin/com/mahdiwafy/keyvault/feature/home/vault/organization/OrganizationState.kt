package com.mahdiwafy.keyvault.feature.home.vault.organization

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.common.model.Loadable

/**
 * @author Wafy
 */
@Immutable
data class OrganizationState(
    val content: Loadable<Content?> = Loadable.Loading,
    val onClose: (() -> Unit)? = null,
) {
    @Immutable
    data class Content(
        val title: String,
        val config: Config,
    ) {
        @Immutable
        data class Config(
            val selfHost: Boolean,
        )
    }
}
