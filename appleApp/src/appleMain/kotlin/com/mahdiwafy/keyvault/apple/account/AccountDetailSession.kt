package com.mahdiwafy.keyvault.apple.account

import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.GoogleDriveSettingsSnapshot
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.RemoteSettingsSheets
import com.mahdiwafy.keyvault.apple.core.S3SettingsSnapshot
import com.mahdiwafy.keyvault.apple.core.WebDavSettingsSnapshot
import com.mahdiwafy.keyvault.apple.model.invokeAction
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import kotlinx.coroutines.CoroutineScope
import org.koin.core.scope.Scope

/** One presentation's account producer and actions. Methods and callbacks are main-confined. */
class AccountDetailSession internal constructor(
    val settingsSheets: RemoteSettingsSheets? = null,
    private val subscribe: (
        publish: (AccountDetailSnapshot, Map<String, () -> Unit>) -> Unit,
        owner: AccountDetailSession,
    ) -> KeyVaultCancellable,
) {
    private val session = DetailSession<AccountDetailSnapshot, Map<String, () -> Unit>>(
        onDispose = { settingsSheets?.cancel() },
    )
    private var webDav: (WebDavSettingsSnapshot?) -> Unit = {}
    private var s3: (S3SettingsSnapshot?) -> Unit = {}
    private var drive: (GoogleDriveSettingsSnapshot?) -> Unit = {}

    fun observe(
        onWebDavChange: (WebDavSettingsSnapshot?) -> Unit = {},
        onS3Change: (S3SettingsSnapshot?) -> Unit = {},
        onGoogleDriveChange: (GoogleDriveSettingsSnapshot?) -> Unit = {},
        onChange: (AccountDetailSnapshot) -> Unit,
    ): KeyVaultCancellable {
        webDav = session.gated(onWebDavChange)
        s3 = session.gated(onS3Change)
        drive = session.gated(onGoogleDriveChange)
        return session.observe(onChange) { publish -> subscribe(publish, this) }
    }

    internal fun interceptor(
        scope: CoroutineScope,
        koin: Scope,
        next: (NavigationIntent) -> Boolean,
    ): (NavigationIntent) -> Boolean = { intent ->
        settingsSheets?.intercept(intent, scope, koin, webDav, s3, drive) == true || next(intent)
    }

    fun invokeAction(id: String) = session.withActions { it.invokeAction(id) }

    fun close() = session.close()
}
