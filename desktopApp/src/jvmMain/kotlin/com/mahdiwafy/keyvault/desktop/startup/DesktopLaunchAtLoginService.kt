package com.mahdiwafy.keyvault.desktop.startup

import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginRegistration
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginService
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginStatus
import com.mahdiwafy.keyvault.common.service.startup.impl.LaunchAtLoginServiceImpl
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.presentation.startup.DesktopLaunchReason
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.pref_item_launch_at_login_reason
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLogin
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLoginTarget
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLoginStatus as NativeLaunchAtLoginStatus
import java.nio.file.Files
import java.nio.file.Path
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.jetbrains.compose.resources.getString

internal fun NativeLaunchAtLoginStatus.toLaunchAtLoginStatus() = LaunchAtLoginStatus.valueOf(name)

private class NativeDesktopLoginRegistration(private val registration: LaunchAtLogin) : LaunchAtLoginRegistration {
    override suspend fun status() = linkageAsException { registration.status().toLaunchAtLoginStatus() }
    override suspend fun setEnabled(enabled: Boolean) =
        linkageAsException { registration.setEnabled(enabled).toLaunchAtLoginStatus() }
    override suspend fun openSettings() = linkageAsException { registration.openSettings() }
}

internal class DesktopLaunchAtLoginService(
    logRepository: LogRepository,
    createRegistration: suspend () -> LaunchAtLoginRegistration? = ::createDesktopLoginRegistration,
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : LaunchAtLoginService by LaunchAtLoginServiceImpl(
    createRegistration = { linkageAsException { createRegistration() } },
    logRepository = logRepository,
    dispatcher = dispatcher,
)

/** A missing or incompatible bundled library is reported as an error in the settings row. */
private inline fun <T> linkageAsException(block: () -> T): T = try {
    block()
} catch (error: LinkageError) {
    throw IllegalStateException(error)
}

private suspend fun createDesktopLoginRegistration(): LaunchAtLoginRegistration? {
    // Only installed apps may repair or register a startup entry.
    if (isPortable || System.getProperty("compose.application.resources.dir").isNullOrBlank()) return null
    val target = installedDesktopLoginTarget(reason = getString(Res.string.pref_item_launch_at_login_reason))
    return target?.let { NativeDesktopLoginRegistration(LaunchAtLogin(it)) }
}

/** This installation's entry point; the Flatpak permission prompt shows [reason]. */
internal fun installedDesktopLoginTarget(reason: String): LaunchAtLoginTarget? {
    val launcher = System.getProperty("jpackage.app-path")?.takeIf(String::isNotBlank)
        ?.let(Path::of)?.takeIf { Files.isRegularFile(it) && Files.isExecutable(it) }
    val appImage = System.getenv("APPIMAGE")?.takeIf(String::isNotBlank)
        ?.let(Path::of)?.takeIf { it.isAbsolute && Files.isRegularFile(it) && Files.isExecutable(it) }
    return desktopLoginTarget(
        osName = System.getProperty("os.name"),
        launcher = launcher?.toAbsolutePath()?.normalize()?.toString(),
        appImage = appImage?.toString(),
        isAppImageMount = !System.getenv("APPDIR").isNullOrBlank(),
        flatpakId = System.getenv("FLATPAK_ID"),
        reason = reason,
    )
}

/** Resolves package entry points without guessing from the JVM's executable or temporary mounts. */
internal fun desktopLoginTarget(
    osName: String,
    launcher: String?,
    appImage: String?,
    isAppImageMount: Boolean,
    flatpakId: String?,
    reason: String,
): LaunchAtLoginTarget? {
    val arguments = listOf(DesktopLaunchReason.LOGIN_ARGUMENT)
    return when {
        osName.startsWith("Mac", ignoreCase = true) ->
            launcher?.let { LaunchAtLoginTarget.MacOSMainApp }
        // A packaged (MSIX) process uses the manifest's startup task instead of a shortcut.
        osName.startsWith("Windows", ignoreCase = true) -> launcher?.let {
            LaunchAtLoginTarget.WindowsStartup(
                id = "com.mahdiwafy.keyvault",
                name = "KeyVault",
                executable = it,
                taskId = "KeyVaultStartup",
                arguments = arguments,
            )
        }
        osName.startsWith("Linux", ignoreCase = true) -> when {
            !flatpakId.isNullOrBlank() -> LaunchAtLoginTarget.FlatpakBackground(
                command = listOf("KeyVault") + arguments,
                reason = reason,
            )
            // A temporary AppImage mount must never become the registered executable.
            isAppImageMount && appImage == null -> null
            else -> (appImage ?: launcher)?.let {
                LaunchAtLoginTarget.XdgAutostart("com.mahdiwafy.keyvault", "KeyVault", it, arguments)
            }
        }
        else -> null
    }
}
