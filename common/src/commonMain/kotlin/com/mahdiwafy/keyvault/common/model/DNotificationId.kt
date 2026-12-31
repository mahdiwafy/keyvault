package com.mahdiwafy.keyvault.common.model

enum class DNotificationId(
    val value: Int,
) {
    AUTO(value = 0),
    WATCHTOWER(value = 1),
    KEYVAULT_DEVICES(value = 2),
    APP_UPDATE(value = 3),
}
