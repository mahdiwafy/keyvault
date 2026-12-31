package com.mahdiwafy.keyvault.common.service.notification

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DNotification
import com.mahdiwafy.keyvault.common.model.DNotificationKey

/**
 * @author Wafy
 */
interface NotificationRepository {
    fun post(notification: DNotification): IO<DNotificationKey?>

    fun delete(
        key: DNotificationKey,
    ): IO<Unit>
}
