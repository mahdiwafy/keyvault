package com.mahdiwafy.keyvault.common.service.notification

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DNotificationChannel
import com.mahdiwafy.keyvault.common.model.DNotificationKey
import com.mahdiwafy.keyvault.common.model.DNotificationFingerprint

/**
 * @author Wafy
 */
interface NotificationFingerprintRepository {
    fun put(
        key: DNotificationKey,
        data: DNotificationFingerprint,
    ): IO<Unit>

    fun getByChannel(
        channel: DNotificationChannel,
    ): IO<List<DNotificationKey>>

    fun delete(
        key: DNotificationKey,
    ): IO<Unit>

    /**
     * Removes outdated notifications
     * entries.
     */
    fun cleanUp(): IO<Unit>
}
