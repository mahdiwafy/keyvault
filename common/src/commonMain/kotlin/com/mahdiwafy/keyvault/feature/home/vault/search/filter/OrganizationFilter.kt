package com.mahdiwafy.keyvault.feature.home.vault.search.filter

import com.mahdiwafy.keyvault.feature.home.vault.model.VaultItem2
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize

@LeParcelize
data class OrganizationFilter(
    override val id: String?,
) : Filter, PureFilter {
    override fun invoke(
        list: List<Any>,
        getter: (Any) -> VaultItem2.Item,
    ): (VaultItem2.Item) -> Boolean = ::internalFilter

    private fun internalFilter(item: VaultItem2.Item) = id == item.source.organizationId
}
