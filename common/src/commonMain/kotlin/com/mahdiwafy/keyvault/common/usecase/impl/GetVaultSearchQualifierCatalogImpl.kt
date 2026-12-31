package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.GetVaultSearchQualifierCatalog
import com.mahdiwafy.keyvault.feature.home.vault.search.query.VaultSearchQualifierCatalog
import com.mahdiwafy.keyvault.feature.home.vault.search.query.buildVaultSearchQualifierCatalog
import com.mahdiwafy.keyvault.feature.home.vault.search.query.localizableVaultSearchQualifierKeys
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.platform.LeContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest

class GetVaultSearchQualifierCatalogImpl(
    private val getLocale: GetLocale,
    private val context: LeContext,
) : GetVaultSearchQualifierCatalog {
    override fun invoke(): Flow<VaultSearchQualifierCatalog> = getLocale()
        .mapLatest {
            val localizedAliasesByCanonicalName =
                buildMap {
                    localizableVaultSearchQualifierKeys.forEach { (canonicalName, resource) ->
                        val localizedAlias = textResource(resource, context).trim()
                        if (localizedAlias.isNotEmpty()) {
                            put(canonicalName, setOf(localizedAlias))
                        }
                    }
                }
            buildVaultSearchQualifierCatalog(localizedAliasesByCanonicalName)
        }
}
