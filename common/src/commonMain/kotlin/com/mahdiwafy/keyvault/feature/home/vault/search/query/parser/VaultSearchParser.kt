package com.mahdiwafy.keyvault.feature.home.vault.search.query.parser

import com.mahdiwafy.keyvault.feature.home.vault.search.query.model.ParsedQuery

interface VaultSearchParser {
    fun parse(query: String): ParsedQuery
}
