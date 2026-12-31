package com.mahdiwafy.keyvault.desktop.services.notification

import com.mahdiwafy.keyvault.autotype.postNotification
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.DNotification
import com.mahdiwafy.keyvault.common.model.DNotificationKey
import com.mahdiwafy.keyvault.common.service.notification.NotificationRepository
import com.mahdiwafy.keyvault.platform.LeContext

class NotificationRepositoryNative(
    private val context: LeContext,
) : NotificationRepository {

    override fun post(notification: DNotification): IO<DNotificationKey?> = ioEffect {
        val title = notification.title
        val text = notification.text.orEmpty()

        val id = postNotification(
            id = notification.id.value,
            title = title,
            text = text,
        ) ?: return@ioEffect null
        return@ioEffect DNotificationKey(
            id = id,
            tag = null,
        )
    }

    override fun delete(
        key: DNotificationKey,
    ): IO<Unit> = ioEffect {
        // Not supported
    }
}
