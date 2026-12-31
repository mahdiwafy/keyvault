package com.mahdiwafy.keyvault.feature.home.vault.screen

import com.mahdiwafy.keyvault.feature.navigation.Route

interface VaultViewRouteFactory {
    fun create(
        itemId: String,
        accountId: String,
        tag: String? = null,
    ): Route
}

object VaultViewRouteFactoryDefault : VaultViewRouteFactory {
    override fun create(
        itemId: String,
        accountId: String,
        tag: String?,
    ): Route {
        return VaultViewRoute(
            itemId = itemId,
            accountId = accountId,
            tag = tag,
        )
    }
}
