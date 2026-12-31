package com.mahdiwafy.keyvault.provider.bitwarden.api.builder

import kotlin.jvm.JvmInline

import com.mahdiwafy.keyvault.provider.bitwarden.ServerEnv

/**
 * @author Wafy
 */
@JvmInline
value class ServerEnvNotifications @Deprecated("Use the [ServerEnv.notifications] property instead.") constructor(
    private val url: String,
) {
    val hub get() = url + "hub"
}

@Suppress("DEPRECATION")
val ServerEnv.notifications
    get() = ServerEnvNotifications(url = buildNotificationsUrl())
