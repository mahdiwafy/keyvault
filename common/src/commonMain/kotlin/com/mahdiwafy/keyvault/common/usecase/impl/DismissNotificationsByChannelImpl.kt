package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.combineSeq
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.model.DNotificationChannel
import com.mahdiwafy.keyvault.common.service.notification.NotificationFingerprintRepository
import com.mahdiwafy.keyvault.common.service.notification.NotificationRepository
import com.mahdiwafy.keyvault.common.usecase.DismissNotificationsByChannel

class DismissNotificationsByChannelImpl(
    private val notificationRepository: NotificationRepository,
    private val notificationFingerprintRepository: NotificationFingerprintRepository,
) : DismissNotificationsByChannel {
    override fun invoke(
        channel: DNotificationChannel,
    ): IO<Unit> = notificationFingerprintRepository
        .getByChannel(channel)
        .flatMap { keys ->
            keys
                .map { key ->
                    notificationRepository.delete(key)
                        .flatMap {
                            notificationFingerprintRepository
                                .delete(key)
                        }
                }
                .combineSeq()
                // Hide the result.
                .effectMap { }
        }
}
