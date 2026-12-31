package com.mahdiwafy.keyvault.feature.navigation.state

import kotlinx.coroutines.flow.Flow

/**
 * @author Wafy
 */
interface DiskHandle {
    val restoredState: Map<String, Any?>

    fun link(key: String, flow: Flow<Any?>)

    fun unlink(key: String)
}
