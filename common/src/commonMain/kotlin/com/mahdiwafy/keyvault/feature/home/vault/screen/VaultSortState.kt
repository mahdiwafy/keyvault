package com.mahdiwafy.keyvault.feature.home.vault.screen

import com.mahdiwafy.keyvault.feature.home.vault.model.SortItem

data class VaultSortState(
    val items: List<SortItem>,
    val config: ComparatorHolder,
)
