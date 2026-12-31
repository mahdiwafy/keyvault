package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.flatTap
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.model.DNotification
import com.mahdiwafy.keyvault.common.model.DNotificationFingerprint
import com.mahdiwafy.keyvault.common.service.notification.NotificationFingerprintRepository
import com.mahdiwafy.keyvault.common.service.notification.NotificationRepository
import com.mahdiwafy.keyvault.common.usecase.ShowNotification

class ShowNotificationImpl(
    private val notificationRepository: NotificationRepository,
    private val notificationFingerprintRepository: NotificationFingerprintRepository,
) : ShowNotification {
    override fun invoke(notification: DNotification): IO<Unit> = notificationRepository
        .post(notification)
        // Save the info about notification into the
        // internal storage. This way we can reliably
        // cancel/update existing notifications.
        .flatMap { notificationKey ->
            if (notificationKey == null) {
                return@flatMap ioUnit()
            }

            val data = DNotificationFingerprint(
                channel = notification.channel,
            )
            notificationFingerprintRepository.put(
                key = notificationKey,
                data = data,
            )
        }
        .flatTap {
            notificationFingerprintRepository
                .cleanUp()
        }
}
