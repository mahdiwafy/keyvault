package com.mahdiwafy.keyvault.desktop.nativebundle

import com.mahdiwafy.keyvault.jna.ensureDesktopLibAvailable
import com.mahdiwafy.keyvault.jna.windowsErrorReportsExcludeHeap
import com.mahdiwafy.keyvault.common.model.MasterKdfVersion
import com.mahdiwafy.keyvault.common.model.MasterKey
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.database.DatabaseDispatcher
import com.mahdiwafy.keyvault.common.service.vault.VaultSessionFactory
import com.mahdiwafy.keyvault.common.usecase.ClearDataHookRegistry
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.copy.DataDirectory
import com.mahdiwafy.keyvault.createDesktopKoinApplication
import com.mahdiwafy.keyvault.desktop.instance.DesktopInstance
import com.mahdiwafy.keyvault.desktop.instance.verifyPackagedInstanceService
import com.mahdiwafy.keyvault.desktop.startup.installedDesktopLoginTarget
import com.mahdiwafy.keyvault.di.resolve
import com.mahdiwafy.keyvault.nativebundle.NativeBundleProbe
import com.mahdiwafy.keyvault.nativebundle.nativeProbe
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.platform.util.isRelease
import com.mahdiwafy.keyvault.util.fido2.NativeFido2Client
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLogin
import com.mahdiwafy.keyvault.util.launchatlogin.LaunchAtLoginTarget
import com.mahdiwafy.keyvault.util.io.LocalPath
import com.mahdiwafy.keyvault.util.webrtc.WebRtcRuntime
import com.mahdiwafy.keyvault.util.windowspasskeys.WindowsPasskeys
import com.mahdiwafy.keyvault.windowsWerNoHeapRequested
import okhttp3.OkHttpClient
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import kotlin.system.exitProcess
import kotlinx.coroutines.CoroutineDispatcher
import org.koin.core.qualifier.named

internal const val NATIVE_PACKAGED_SMOKE_ARGUMENT = "--native-packaged-smoke"
private const val RESULT_PATH_ENV = "KEYVAULT_NATIVE_SMOKE_RESULT_PATH"
private const val RESULT_NONCE_ENV = "KEYVAULT_NATIVE_SMOKE_NONCE"
private const val HELPER_TIMEOUT_SECONDS = 5L

/** Runs before normal bootstrap, using only packaged resources and isolated temporary data. */
// This process boundary reports every smoke failure, including native linkage errors, before exiting.
@Suppress("TooGenericExceptionCaught")
internal fun runNativePackagedSmoke() {
    try {
        rejectDevelopmentLibraries()
        if (CurrentPlatform is Platform.Desktop.Windows && (isRelease || windowsWerNoHeapRequested)) {
            nativeProbe("windowsWerNoHeap") {
                check(windowsErrorReportsExcludeHeap()) { "WER heap exclusion is missing" }
            }
        }
        val resources = Path.of(checkNotNull(System.getProperty("compose.application.resources.dir")))
        val directory = Files.createTempDirectory("keyvault-native-smoke-").toRealPath()
        try {
            NativeBundleProbe.run(LocalPath(directory.toString()))
        } finally {
            directory.toFile().deleteRecursively()
        }
        // WebRTC is not a dependency of common, which Wear OS shares.
        nativeProbe("webrtc") { WebRtcRuntime.ensureAvailable() }
        // Read-only bridge probe: never change the test machine's startup registration.
        nativeProbe("launchAtLogin") {
            val launcher = Path.of(checkNotNull(System.getProperty("jpackage.app-path")))
            check(Files.isRegularFile(launcher) && Files.isExecutable(launcher)) {
                "The packaged startup entry point is unavailable"
            }
            val target = checkNotNull(installedDesktopLoginTarget(reason = ""))
            if (target is LaunchAtLoginTarget.FlatpakBackground) {
                // The first Flatpak status in a process sends a real portal request, so only
                // load the library: this query has no side effects outside macOS.
                LaunchAtLogin.launchedAtLogin()
            } else {
                LaunchAtLogin(target).status()
            }
        }
        nativeProbe("instance") { verifyPackagedInstanceService() }
        nativeProbe("windowsPasskeys") { WindowsPasskeys.status() }
        // On Linux this also resolves libudev from the Flatpak runtime.
        nativeProbe("fido2") { NativeFido2Client().ensureLoaded() }
        nativeProbe("desktopBridge") { ensureDesktopLibAvailable() }
        nativeProbe("agentIpc") { verifyPackagedAgentIpc() }
        nativeProbe("sshHelper") { verifyHelper(resources, "keyvault-ssh-agent") }
        nativeProbe("gpgHelper") { verifyHelper(resources, "keyvault-gpg-agent") }
        nativeProbe("koin") { verifyPackagedKoinGraph() }
        nativeProbe("sshHelperIpc") { verifyPackagedSshHelperIpc() }
        val tls = nativeProbe("tls") { verifyPackagedDesktopTls() }
        val success = "native packaged smoke passed: crypto=PASS io=PASS age=PASS zxcvbn=PASS webrtc=PASS " +
            "instance=PASS launchAtLogin=PASS windowsPasskeys=PASS fido2=PASS desktopBridge=PASS agentIpc=PASS " +
            "sshHelper=PASS " +
            "gpgHelper=PASS koin=PASS sshHelperIpc=PASS tls=PASS tlsRuntime=$tls"
        publishResult(success)
        println(success)
    } catch (error: Throwable) {
        System.err.println("native packaged smoke failed: ${error.javaClass.simpleName}: ${error.message}")
        exitProcess(1)
    }
}

private fun rejectDevelopmentLibraries() {
    listOf(
        "Crypto", "Io", "Age", "Zxcvbn", "Webrtc", "Instance", "LaunchAtLogin", "WindowsPasskeys", "Fido2", "AgentIpc",
    ).forEach { module ->
        val property = "keyvault.native$module.libraryPath"
        check(System.getProperty(property).isNullOrBlank()) {
            "Packaged smoke rejects the development override $property"
        }
    }
}

private fun verifyHelper(resources: Path, name: String) {
    val suffix = if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) ".exe" else ""
    val binary = resources.resolve(name + suffix)
    check(Files.isRegularFile(binary)) { "Missing packaged helper $name" }
    val process = ProcessBuilder(binary.toString(), "--version").redirectErrorStream(true).start()
    try {
        check(process.waitFor(HELPER_TIMEOUT_SECONDS, TimeUnit.SECONDS)) { "Packaged helper $name timed out" }
        check(process.exitValue() == 0) { "Packaged helper $name exited ${process.exitValue()}" }
        val output = process.inputStream.bufferedReader().use { it.readText() }
        check(output.startsWith("$name ")) { "Unexpected packaged helper identity: $name" }
    } finally {
        if (process.isAlive) process.destroyForcibly()
    }
}

/** Assembles the shrunk application graph and one vault scope without touching user data. */
private fun verifyPackagedKoinGraph() {
    val application = createDesktopKoinApplication()
    try {
        val koin = application.koin
        if (isPortable) {
            val directories = koin.get<DataDirectory>()
            val launcher = Path.of(checkNotNull(System.getProperty("jpackage.app-path")))
            val root = checkNotNull(directories.portableRoot)
            check(root == launcher.parent.resolve("data"))
            check(koin.get<ClearDataHookRegistry>().values.isEmpty())
            // Only exercise the lock in a freshly unpacked image, never a user profile.
            if (Files.notExists(root)) {
                checkNotNull(DesktopInstance.acquireIfUnowned()).stop()
            }
        }
        koin.get<CryptoGenerator>()
        koin.get<CoroutineDispatcher>(named<DatabaseDispatcher>())
        val session = koin.get<VaultSessionFactory>()
            .create(MasterKey(MasterKdfVersion.V1, ByteArray(32)))
        try {
            checkNotNull(session.resolve { get<WindowCoroutineScope>() })
        } finally {
            session.close()
        }
        check(!session.active.value) { "Vault scope did not retire on close" }
    } finally {
        application.close()
    }
}

private fun verifyPackagedDesktopTls(): String {
    val jdkFeature = Runtime.version().feature()
    val providerName = SSLContext.getDefault().provider.name
    val socketFactory = OkHttpClient.Builder().build().sslSocketFactory
    (socketFactory.createSocket() as SSLSocket).use { socket ->
        check("TLSv1.3" in socket.enabledProtocols)
    }
    return "OkHttp/$providerName/JDK$jdkFeature"
}

private fun publishResult(success: String) {
    val resultPath = System.getenv(RESULT_PATH_ENV)?.takeIf(String::isNotBlank) ?: return
    val nonce = checkNotNull(System.getenv(RESULT_NONCE_ENV)?.takeIf(String::isNotBlank)) {
        "$RESULT_NONCE_ENV is required when publishing smoke evidence"
    }
    Files.writeString(
        Path.of(resultPath),
        "$nonce\n$success\n",
        StandardCharsets.UTF_8,
        StandardOpenOption.CREATE_NEW,
        StandardOpenOption.WRITE,
    )
}
