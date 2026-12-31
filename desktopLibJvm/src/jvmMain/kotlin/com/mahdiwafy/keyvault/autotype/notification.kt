package com.mahdiwafy.keyvault.autotype

import com.mahdiwafy.keyvault.dbus.notification.postNotificationDbus
import com.mahdiwafy.keyvault.jna.util.asMemory
import com.mahdiwafy.keyvault.jna.withDesktopLib
import com.sun.jna.Platform

public suspend fun postNotification(
    id: Int,
    title: String,
    text: String,
): Int? {
    if (Platform.isLinux()) {
        return postNotificationDbus(
            id = id,
            title = title,
            text = text,
        )
    }

    return withDesktopLib { lib ->
        lib.postNotification(
            id = id,
            title = title
                .asMemory()
                .let(::register),
            text = text
                .asMemory()
                .let(::register),
        ).takeIf { it != 0 }
    }
}
