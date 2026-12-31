package com.mahdiwafy.keyvault.common.model

/**
 * @author Wafy
 */
sealed interface LinkInfoExecute : LinkInfo {
    data class Allow(
        val command: String,
    ) : LinkInfoExecute

    data object Deny : LinkInfoExecute
}
