package com.mahdiwafy.keyvault

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.ComposeDialog
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.DialogWindowScope
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import coil3.SingletonImageLoader
import com.mahdiwafy.keyvault.jna.disableLinuxProcessDumps
import com.mahdiwafy.keyvault.jna.excludeWindowsHeapFromErrorReports
import com.mahdiwafy.keyvault.feature.p2pwebrtc.WebRtcTransportFactory
import com.mahdiwafy.keyvault.platform.isPortable
import com.mahdiwafy.keyvault.provider.keyvault.transport.KeyVaultTransportFactory
import com.mahdiwafy.keyvault.common.AppWorker
import com.mahdiwafy.keyvault.common.di.ImageLoadingModule
import com.mahdiwafy.keyvault.common.di.setFromKoin
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.service.Files
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardEventBus
import com.mahdiwafy.keyvault.common.service.clipboard.ClipboardService
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentManager
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalCenter
import com.mahdiwafy.keyvault.common.service.agent.AgentApprovalSamples
import com.mahdiwafy.keyvault.common.service.browser.BrowserExtensionService
import com.mahdiwafy.keyvault.common.service.browser.BrowserPasskeyPickers
import com.mahdiwafy.keyvault.common.service.cli.CliService
import com.mahdiwafy.keyvault.common.service.cli.agent.CliAgentHost
import com.mahdiwafy.keyvault.common.service.cli.agent.CliAgentManager
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentAccess
import com.mahdiwafy.keyvault.common.service.environment.EnvironmentRepository
import com.mahdiwafy.keyvault.desktop.ui.AgentApprovalWindow
import com.mahdiwafy.keyvault.desktop.ui.BrowserExtensionIntegration
import com.mahdiwafy.keyvault.desktop.ui.BrowserPasskeyPickerHost
import com.mahdiwafy.keyvault.desktop.ui.BrowserSaveLoginHost
import com.mahdiwafy.keyvault.desktop.ui.CliAgentIntegration
import com.mahdiwafy.keyvault.di.ApplicationCoroutineScope
import kotlinx.coroutines.CoroutineScope
import com.mahdiwafy.keyvault.common.service.gpgagent.GpgAgentStatusService
import com.mahdiwafy.keyvault.common.service.keyboard.KeyboardShortcutsService
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.GlobalShortcutAction
import com.mahdiwafy.keyvault.common.model.LockReason
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.UI_SCALE_MAX
import com.mahdiwafy.keyvault.common.model.UI_SCALE_MIN
import com.mahdiwafy.keyvault.common.service.startup.LaunchAtLoginService
import com.mahdiwafy.keyvault.desktop.startup.DesktopLaunchAtLoginService
import com.mahdiwafy.keyvault.desktop.startup.macosLoginActivation
import com.mahdiwafy.keyvault.desktop.startup.withDesktopForegroundServices
import com.mahdiwafy.keyvault.desktop.startup.rememberDesktopStartupWindow
import com.mahdiwafy.keyvault.desktop.startup.DesktopStartupWindowHost
import com.mahdiwafy.keyvault.desktop.tray.rememberTrayGlyph
import com.mahdiwafy.keyvault.desktop.tray.rememberWindowsTrayIcon
import com.mahdiwafy.keyvault.dbus.tray.observeStatusNotifierHost
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.service.shortcut.GlobalShortcutController
import com.mahdiwafy.keyvault.common.service.shortcut.DesktopGlobalShortcutController
import com.mahdiwafy.keyvault.common.usecase.GetGlobalShortcuts
import com.mahdiwafy.keyvault.common.usecase.GetLaunchAtLogin
import com.mahdiwafy.keyvault.common.usecase.OpenLaunchAtLoginSettings
import com.mahdiwafy.keyvault.common.usecase.PutGlobalShortcut
import com.mahdiwafy.keyvault.common.usecase.PutLaunchAtLogin
import com.mahdiwafy.keyvault.common.usecase.impl.GetLaunchAtLoginImpl
import com.mahdiwafy.keyvault.common.usecase.impl.OpenLaunchAtLoginSettingsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutGlobalShortcutImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutLaunchAtLoginImpl
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.common.service.keychain.KeychainRepository
import com.mahdiwafy.keyvault.common.service.keyvalue.KeyValueStoreFactory
import com.mahdiwafy.keyvault.common.service.logging.LogRepository
import com.mahdiwafy.keyvault.common.service.notification.NotificationRepository
import com.mahdiwafy.keyvault.common.service.passkey.WindowsPasskeyService
import com.mahdiwafy.keyvault.common.service.quicksearch.QuickSearchWindowManager
import com.mahdiwafy.keyvault.common.service.session.VaultPowerLockService
import com.mahdiwafy.keyvault.common.service.shortcut.DesktopLibGlobalHotKeyRegistrar
import com.mahdiwafy.keyvault.common.service.session.VaultSessionLocker
import com.mahdiwafy.keyvault.common.service.session.VaultSessionPersister
import com.mahdiwafy.keyvault.common.service.sshagent.DesktopSshAgentSocketPathProvider
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentManager
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentSocketPathProvider
import com.mahdiwafy.keyvault.common.service.sshagent.SshAgentStatusService
import com.mahdiwafy.keyvault.common.service.agent.superviseAgent
import com.mahdiwafy.keyvault.desktop.ui.showAgentFailure
import com.mahdiwafy.keyvault.common.usecase.ClearVaultSession
import com.mahdiwafy.keyvault.common.usecase.GetCloseToTray
import com.mahdiwafy.keyvault.common.usecase.GetStartInBackground
import com.mahdiwafy.keyvault.presentation.startup.DesktopLaunchReason
import com.mahdiwafy.keyvault.common.usecase.GetGpgAgent
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.GetMinimizeOnCopy
import com.mahdiwafy.keyvault.common.usecase.GetSshAgent
import com.mahdiwafy.keyvault.common.usecase.GetUiScale
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.PutVaultSession
import com.mahdiwafy.keyvault.common.usecase.ShowMessage
import com.mahdiwafy.keyvault.common.worker.WorkerRegistry
import com.mahdiwafy.keyvault.common.worker.Wrker
import com.mahdiwafy.keyvault.core.session.PlatformApplicationModule
import com.mahdiwafy.keyvault.core.session.usecase.PlatformVaultModule
import com.mahdiwafy.keyvault.desktop.WindowStateManager
import com.mahdiwafy.keyvault.desktop.instance.DesktopInstance
import com.mahdiwafy.keyvault.desktop.passkey.WINDOWS_PASSKEY_PROVIDER_ARGUMENT
import com.mahdiwafy.keyvault.desktop.passkey.WindowsPasskeyActivationExitEffect
import com.mahdiwafy.keyvault.desktop.instance.instanceFailureDetails
import com.mahdiwafy.keyvault.desktop.instance.showInstanceFailure
import com.mahdiwafy.keyvault.desktop.nativebundle.NATIVE_PACKAGED_SMOKE_ARGUMENT
import com.mahdiwafy.keyvault.desktop.nativebundle.runNativePackagedSmoke
import com.mahdiwafy.keyvault.desktop.navigation.DesktopNavigationBackHandler
import com.mahdiwafy.keyvault.desktop.services.autotype.AutotypeResult
import com.mahdiwafy.keyvault.desktop.services.autotype.AutotypeService
import com.mahdiwafy.keyvault.desktop.services.autotype.AutotypeServiceNative
import com.mahdiwafy.keyvault.desktop.services.autotype.QuickSearchAutotypeController
import com.mahdiwafy.keyvault.desktop.services.keychain.KeychainRepositoryNative
import com.mahdiwafy.keyvault.desktop.services.notification.NotificationRepositoryNative
import com.mahdiwafy.keyvault.desktop.ui.QuickSearchWindow
import com.mahdiwafy.keyvault.desktop.ui.WindowsPasskeyRequestHost
import com.mahdiwafy.keyvault.desktop.util.AppReopenedListenerEffect
import com.mahdiwafy.keyvault.desktop.util.awaitVisible
import com.mahdiwafy.keyvault.desktop.util.handleNavigationIntent
import com.mahdiwafy.keyvault.desktop.util.requestAppForeground
import com.mahdiwafy.keyvault.desktop.util.requestFocusWithRetry
import com.mahdiwafy.keyvault.di.GlobalModuleCommon
import com.mahdiwafy.keyvault.di.VaultModuleCommon
import com.mahdiwafy.keyvault.feature.keyvault.AppRoute
import com.mahdiwafy.keyvault.feature.navigation.NavigationController
import com.mahdiwafy.keyvault.feature.navigation.NavigationHost
import com.mahdiwafy.keyvault.feature.navigation.NavigationModule
import com.mahdiwafy.keyvault.feature.navigation.NavigationNode
import com.mahdiwafy.keyvault.feature.navigation.keyboard.ProvideShortcutHints
import com.mahdiwafy.keyvault.feature.navigation.keyboard.ShortcutHints
import com.mahdiwafy.keyvault.feature.navigation.keyboard.toKeyPress
import com.mahdiwafy.keyvault.feature.navigation.state.TranslatorScope
import com.mahdiwafy.keyvault.feature.navigation.requestExit
import com.mahdiwafy.keyvault.platform.CurrentPlatform
import com.mahdiwafy.keyvault.platform.LeContext
import com.mahdiwafy.keyvault.platform.LocalWindowId
import com.mahdiwafy.keyvault.platform.Platform
import com.mahdiwafy.keyvault.platform.WindowId
import com.mahdiwafy.keyvault.platform.lifecycle.LaunchLifecycleProviderEffect
import com.mahdiwafy.keyvault.platform.lifecycle.LeLifecycleState
import com.mahdiwafy.keyvault.platform.lifecycle.LePlatformLifecycleProvider
import com.mahdiwafy.keyvault.platform.util.isAotTrainingRun
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.ui.LocalComposeWindow
import com.mahdiwafy.keyvault.ui.WindowScreenshotProtectionEffect
import com.mahdiwafy.keyvault.ui.surface.LocalBackgroundManager
import com.mahdiwafy.keyvault.ui.surface.LocalSurfaceColor
import com.mahdiwafy.keyvault.ui.theme.GlobalExpressive
import com.mahdiwafy.keyvault.ui.theme.KeyVaultTheme
import com.mahdiwafy.keyvault.ui.theme.LocalExpressive
import com.mahdiwafy.keyvault.ui.theme.combineAlpha
import com.mahdiwafy.keyvault.util.foundation.crypto.ensurePlatformCryptoReady
import com.mahdiwafy.keyvault.util.windowspasskeys.WindowsPasskeys
import dev.nucleusframework.tray.Tray
import dev.nucleusframework.tray.menu.ComposableTrayMenuScope
import dev.nucleusframework.tray.menu.Key
import dev.nucleusframework.tray.menu.KeyShortcut
import java.util.Locale
import kotlin.system.exitProcess
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.runInterruptible
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinIsolatedContext
import org.koin.compose.koinInject
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

internal val windowsWerNoHeapRequested: Boolean
    get() = java.lang.Boolean.getBoolean("keyvault.windows.excludeHeapFromErrorReports")

fun main(args: Array<String>) {
    if (windowsWerNoHeapRequested && CurrentPlatform is Platform.Desktop.Windows) {
        excludeWindowsHeapFromErrorReports()
    }
    // Opt-in because XDG portals can reject file dialogs from a non-dumpable JVM.
    if (java.lang.Boolean.getBoolean("keyvault.linux.disableProcessDumps") &&
        CurrentPlatform is Platform.Desktop.Linux
    ) {
        disableLinuxProcessDumps()
    }
    if (NATIVE_PACKAGED_SMOKE_ARGUMENT in args) {
        runNativePackagedSmoke()
        return
    }
    val launchReason = if (isPortable) DesktopLaunchReason.USER else DesktopLaunchReason.fromArguments(
        arguments = args.toList(),
        passkeyActivation = WINDOWS_PASSKEY_PROVIDER_ARGUMENT in args,
        loginActivation = macosLoginActivation(),
    )
    val instance = try {
        if (launchReason == DesktopLaunchReason.PASSKEY) {
            // An owner that kept running cannot answer Windows; show it instead of failing silently.
            DesktopInstance.acquireWithoutActivation() ?: DesktopInstance.acquire()
        } else if (!launchReason.activatesExistingInstance) {
            DesktopInstance.acquireIfUnowned()
        } else {
            DesktopInstance.acquire()
        }
    } catch (e: Exception) {
        showInstanceFailure(e)
        exitProcess(1)
    }
        ?: return
    try {
        // COM registration must precede vault initialization, including a headless OS activation,
        // and any other use of COM: the first native call sets the process's COM security.
        // A failed start is retried once the passkey service runs.
        if (!isPortable) {
            runCatching { WindowsPasskeys.start() }
            Runtime.getRuntime().addShutdownHook(
                Thread({ runCatching { WindowsPasskeys.stop() } }, "KeyVault passkey shutdown"),
            )
        }
        runKeyVaultApplication(instance, launchReason = launchReason)
    } finally {
        // Compose exits the JVM directly. Do not release ownership while GlobalScope workers
        // can still access shared state; the OS reclaims the locks at process termination.
        instance.stop()
    }
}

internal fun createDesktopKoinApplication(): org.koin.core.KoinApplication {
    val images = ImageLoadingModule()
    return koinApplication {
        allowOverride(false)
        modules(
            GlobalModuleCommon().module,
            VaultModuleCommon().module,
            PlatformVaultModule().module,
            PlatformApplicationModule().module,
            NavigationModule().module,
            images.module,
            DesktopApplicationModule().module,
        )
    }
}

private class DesktopApplicationModule {
    val module = module {
        single { WindowStateManager(get<KeyValueStoreFactory>().get(Files.WINDOW_STATE), get()) }
        single { QuickSearchWindowManager() }
        single { DesktopLaunchAtLoginService(get()) } bind LaunchAtLoginService::class
        // Desktop only.
        single<GetLaunchAtLoginImpl>() bind GetLaunchAtLogin::class
        single<PutLaunchAtLoginImpl>() bind PutLaunchAtLogin::class
        single<OpenLaunchAtLoginSettingsImpl>() bind OpenLaunchAtLoginSettings::class
        single {
            val repository = get<SettingsReadWriteRepository>()
            DesktopGlobalShortcutController(
                configurations = get<GetGlobalShortcuts>()(),
                persist = { action, config -> repository.setGlobalShortcut(action, config).invoke() },
                registrar = DesktopLibGlobalHotKeyRegistrar(name = "Global shortcuts"),
            )
        } bind GlobalShortcutController::class
        single<PutGlobalShortcutImpl>() bind PutGlobalShortcut::class
        // Linked devices sync over WebRTC, falling back to the relay.
        single<KeyVaultTransportFactory> { KeyVaultTransportFactory.preferring(WebRtcTransportFactory()) }
        single<KeychainRepository> { KeychainRepositoryNative() }
        single<AutotypeService> { AutotypeServiceNative(get()) }
        single<NotificationRepository> { NotificationRepositoryNative(get()) }
        // The agents and their approval prompts outlive any window.
        single<SshAgentManager>()
        single<DesktopSshAgentSocketPathProvider>() bind SshAgentSocketPathProvider::class
        single<GpgAgentManager>()
        single { CliAgentManager(get(), get(), get<CliAgentHost>()) }
        // Sample prompts for Settings › Development.
        single<AgentApprovalSamples>()
        single {
            AgentApprovalCenter(
                ssh = get<SshAgentManager>().approvals,
                gpg = get<GpgAgentManager>().approvals,
                environments = get<EnvironmentAccess>(),
                cli = get<CliService>(),
                browser = get<BrowserExtensionService>(),
                passkeys = get<WindowsPasskeyService>(),
                samples = get<AgentApprovalSamples>(),
                scope = get<CoroutineScope>(qualifier = named<ApplicationCoroutineScope>()),
            )
        }
    }
}

@OptIn(ExperimentalTime::class)
private fun runKeyVaultApplication(desktopInstance: DesktopInstance, launchReason: DesktopLaunchReason) {
    val passkeyActivation = launchReason == DesktopLaunchReason.PASSKEY
    ensurePlatformCryptoReady()

    // Allow the app to use system default proxies:
    // https://docs.oracle.com/javase/8/docs/technotes/guides/net/proxies.html
    System.setProperty("java.net.useSystemProxies", "true")

    val koinApplication = createDesktopKoinApplication()
    val koin = koinApplication.koin
    val windowsPasskeys = koin.get<WindowsPasskeyService>()
    if (!isPortable) windowsPasskeys.start()

    // Construct the image loader singleton to match what
    // we have set in the application's DI.
    SingletonImageLoader.setFromKoin(koin)

    val processLifecycleProvider = LePlatformLifecycleProvider(
        scope = GlobalScope,
        cryptoGenerator = koin.get(),
    )

    val logRepository by lazy { koin.get<LogRepository>() }
    val cryptoGenerator by lazy { koin.get<CryptoGenerator>() }
    val getVaultSession by lazy { koin.get<GetVaultSession>() }
    val putVaultSession by lazy { koin.get<PutVaultSession>() }

    // locale
    val systemLocale = Locale.getDefault()
    val getLocale by lazy { koin.get<GetLocale>() }
    getLocale()
        .onEach { locale ->
            val newLocale = when (locale) {
                null -> systemLocale
                else -> {
                    val parts = locale.split("-")
                    when {
                        parts.size == 2 -> {
                            val language = parts[0]
                            val country = parts[1]
                            Locale(language, country)
                        }

                        else -> Locale(locale)
                    }
                }
            }
            Locale.setDefault(newLocale)
        }
        .launchIn(GlobalScope)

    // persist
    val vaultSessionPersister by lazy { koin.get<VaultSessionPersister>() }
    GlobalScope.launch {
        vaultSessionPersister.run()
    }

    val appWorker by lazy { koin.get<AppWorker>(qualifier = named(AppWorker.Feature.SYNC)) }
    val processLifecycleFlow = MutableStateFlow(LeLifecycleState.RESUMED)
    GlobalScope.launch {
        appWorker.launch(this, processLifecycleFlow)
    }

    val workers = koin.get<WorkerRegistry>().values
    GlobalScope.launch {
        workers.forEach {
            it.start(this, processLifecycleFlow)
        }
    }

    // timeout
    val vaultSessionLocker: VaultSessionLocker = koin.get()
    if (launchReason.locksWithoutWindow) {
        // A persisted session can be restored by background activation without any resumed window.
        // A normal launch arms the timer once its main window is released, so a slow cold
        // start cannot trip an immediate timeout before that window appears.
        GlobalScope.launch {
            getVaultSession().first()
            vaultSessionLocker.start()
        }
    }
    val launchAtLoginService: LaunchAtLoginService = koin.get()
    processLifecycleProvider.lifecycleStateFlow
        .withDesktopForegroundServices(vaultSessionLocker::keepAlive, launchAtLoginService::refreshIfObserved)
        .launchIn(GlobalScope)
    // Repairs this install's startup entry if it launches a missing executable, and
    // gives Flatpak its one portal re-check. Failures only show in the settings row.
    // The AppCDS training run of a release build must not point a real entry at the build output.
    if (!isAotTrainingRun && !isPortable) {
        GlobalScope.launch(Dispatchers.IO) {
            launchAtLoginService.repairStale()
        }
    }

    // Linux trays show StatusNotifier icons only while a host is registered.
    // Null until the first D-Bus read; one connection serves the whole process.
    val trayHost: StateFlow<Boolean?> = if (CurrentPlatform is Platform.Desktop.Linux) {
        observeStatusNotifierHost()
            .stateIn(GlobalScope, SharingStarted.Eagerly, null)
    } else {
        MutableStateFlow(true)
    }
    GlobalScope.launch {
        val available = trayHost.filterNotNull().first()
        logRepository.post(
            tag = "Tray",
            message = if (available) "Tray host available" else "Tray host absent",
            level = com.mahdiwafy.keyvault.common.service.logging.LogLevel.INFO,
        )
    }

    val getStartInBackground: GetStartInBackground = koin.get()
    val getCloseToTray: GetCloseToTray = koin.get()
    val getSshAgent: GetSshAgent = koin.get()
    val sshAgentStatusService: SshAgentStatusService = koin.get()
    val getGpgAgent: GetGpgAgent = koin.get()
    val gpgAgentStatusService: GpgAgentStatusService = koin.get()

    val translatorScope by lazy {
        val context = LeContext()
        TranslatorScope.of(context)
    }

    val windowStateManager by lazy { koin.get<WindowStateManager>() }
    application(exitProcessOnExit = true) {
        if (isAotTrainingRun) {
            LaunchedEffect(Unit) {
                // Let the first screen compose, so the
                // AppCDS archive includes its classes.
                delay(10.seconds)
                exitApplication()
            }
        }
        KoinIsolatedContext(koinApplication) {
            val getCloseToTrayState = remember { getCloseToTray() }.collectAsState(false)
            val startupWindow = rememberDesktopStartupWindow(
                reason = launchReason,
                startInBackground = remember { getStartInBackground() },
                closeToTray = getCloseToTrayState.value,
                trayHost = trayHost,
                requestForeground = { windowStateManager.requestForeground() },
            )
            if (!isPortable) {
                WindowsPasskeyRequestHost(
                    service = windowsPasskeys,
                    processLifecycleProvider = processLifecycleProvider,
                )
            }
            val onWindowOpen = remember(startupWindow) {
                // lambda
                {
                    startupWindow.open()
                    // If the window is minimized then clicking
                    // the tray should also bring the window back
                    // to the front.
                    windowStateManager.requestForeground()
                }
            }

            // The reopen listener must exist even when no main window has ever been created.
            AppReopenedListenerEffect(onAppReopened = onWindowOpen)
            LaunchedEffect(desktopInstance) {
                try {
                    desktopInstance.activations.collect { onWindowOpen() }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logRepository.post(
                        tag = "InstanceService",
                        message = instanceFailureDetails(e),
                        level = com.mahdiwafy.keyvault.common.service.logging.LogLevel.ERROR,
                    )
                    onWindowOpen()
                    // Apply visibility before presenting recovery failure. Keep ownership
                    // until normal JVM exit, including when the user chooses to finish edits.
                    withFrameNanos { }
                    if (showInstanceFailure(e, running = true)) {
                        exitApplication()
                    }
                }
            }

            val quickSearchWindowManager = koinInject<QuickSearchWindowManager>()
            val autotypeScope = rememberCoroutineScope()
            val autotypeController = remember(quickSearchWindowManager, autotypeScope) {
                if (CurrentPlatform is Platform.Desktop.Windows || CurrentPlatform is Platform.Desktop.MacOS) {
                    QuickSearchAutotypeController(
                        service = koin.get<AutotypeService>(),
                        getVaultSession = getVaultSession,
                        scope = autotypeScope,
                        onFailure = { result ->
                            val resource = when (result) {
                                AutotypeResult.PermissionRequired -> Res.string.error_quick_search_autotype_permission
                                AutotypeResult.Unavailable -> Res.string.error_quick_search_autotype_unavailable
                                AutotypeResult.InvalidText -> Res.string.error_quick_search_autotype_invalid_text
                                AutotypeResult.Busy -> Res.string.error_quick_search_autotype_busy
                                AutotypeResult.KeysHeld -> Res.string.error_quick_search_autotype_keys_held
                                else -> Res.string.error_quick_search_autotype_failed
                            }
                            quickSearchWindowManager.requestOpen()
                            withFrameNanos { }
                            koin.get<ShowMessage>().copy(
                                ToastMessage(
                                    type = ToastMessage.Type.ERROR,
                                    title = translatorScope.translate(resource),
                                ),
                            )
                        },
                    )
                } else null
            }
            val clearVaultSession = koinInject<ClearVaultSession>()
            val onLockVault = remember(clearVaultSession) {
                // lambda
                {
                    GlobalScope.launch {
                        // A tray menu opened before an automatic lock must not replace
                        // its reason, which decides whether biometrics prompt at once.
                        if (getVaultSession().first() !is MasterSession.Key) return@launch
                        val reason = TextHolder.Res(Res.string.lock_reason_manually)
                        clearVaultSession(LockReason.LOCK, reason)
                            .bind()
                    }
                    Unit
                }
            }
            val globalShortcutController = koinInject<DesktopGlobalShortcutController>()
            LaunchedEffect(globalShortcutController) {
                globalShortcutController.run()
            }
            LaunchedEffect(
                globalShortcutController,
                quickSearchWindowManager,
                autotypeController,
                onLockVault,
            ) {
                // Handle presses off the UI thread, like the native callbacks did.
                withContext(Dispatchers.IO) {
                    globalShortcutController.presses.collect { action ->
                        when (action) {
                            GlobalShortcutAction.QuickSearch -> {
                                autotypeController?.captureTarget()
                                quickSearchWindowManager.requestOpen()
                            }

                            GlobalShortcutAction.LockVault -> onLockVault()
                        }
                    }
                }
            }

            val showMessage = koinInject<ShowMessage>()
            LaunchedEffect(koin) {
                withContext(Dispatchers.Default) {
                    VaultPowerLockService(
                        getVaultLockAfterScreenOff = koin.get(),
                        sessionRepository = koin.get(),
                        clearVaultSession = clearVaultSession,
                        showMessage = showMessage,
                    ).run()
                }
            }

            if (!isPortable) {
                // SSH Agent: Start the SSH agent if the binary is available.
                // The binary is bundled in the app resources during distribution.
                // This is placed after the single-instance check so that a
                // second app instance never touches the shared SSH socket.
                val sshAgentManager = remember { koin.get<SshAgentManager>() }
                LaunchedEffect(sshAgentManager) {
                    superviseAgent(
                        enabled = getSshAgent(),
                        available = sshAgentManager.defaultBinaryPath != null,
                        status = sshAgentStatusService::set,
                        onFailure = { failure ->
                            showAgentFailure(failure, Res.string.protocol_ssh, translatorScope, showMessage)
                        },
                        start = { scope ->
                            sshAgentManager.start(scope = scope)
                        },
                        join = { process ->
                            val exitCode = runInterruptible(Dispatchers.IO) { process.waitFor() }
                            "SSH agent process exited unexpectedly: $exitCode"
                        },
                        stop = { sshAgentManager.stop() },
                    )
                }
                val gpgAgentManager = remember { koin.get<GpgAgentManager>() }
                LaunchedEffect(gpgAgentManager) {
                    superviseAgent(
                        enabled = getGpgAgent(),
                        available = gpgAgentManager.defaultBinaryPath != null,
                        status = gpgAgentStatusService::set,
                        onFailure = { failure ->
                            showAgentFailure(failure, Res.string.protocol_gpg, translatorScope, showMessage)
                        },
                        start = { scope ->
                            val gpgAgentSocketPath = gpgAgentManager.resolveGpgAgentSocketPathOrNull()
                            val gpgAgentArguments = gpgAgentManager.resolveHelperArguments()
                            gpgAgentManager.start(
                                scope = scope,
                                agentSocketPath = gpgAgentSocketPath,
                                extraArguments = gpgAgentArguments,
                            )
                        },
                        join = { process ->
                            val exitCode = runInterruptible(Dispatchers.IO) { process.waitFor() }
                            "GPG agent process exited unexpectedly: $exitCode"
                        },
                        stop = { gpgAgentManager.stop() },
                    )
                }
                CliAgentIntegration()
                BrowserExtensionIntegration()
                // One window shows the prompts of every agent, one at a time.
                AgentApprovalWindow(
                    processLifecycleProvider = processLifecycleProvider,
                    center = remember { koin.get<AgentApprovalCenter>() },
                    environmentRepository = remember { koin.get<EnvironmentRepository>() },
                    environmentAccess = remember { koin.get<EnvironmentAccess>() },
                    cli = remember { koin.get<CliService>() },
                    browser = remember { koin.get<BrowserExtensionService>() },
                    passkeys = windowsPasskeys,
                    logRepository = logRepository,
                )
                // A window for each login that a browser extension asks to save.
                BrowserSaveLoginHost(
                    service = remember { koin.get<BrowserExtensionService>() },
                    processLifecycleProvider = processLifecycleProvider,
                )
                // A vault window for each passkey request of a browser extension.
                BrowserPasskeyPickerHost(
                    pickers = remember { koin.get<BrowserPasskeyPickers>() },
                    processLifecycleProvider = processLifecycleProvider,
                )
            }

            val quickSearchWindowState = quickSearchWindowManager.stateFlow
                .collectAsState()
            QuickSearchWindow(
                processLifecycleProvider = processLifecycleProvider,
                windowState = quickSearchWindowState.value,
                onDismissRequest = quickSearchWindowManager::dismiss,
                onAutotype = autotypeController?.let { it::start },
            )

            // This uses the native tray backend, not AWT's XEmbed-only capability probe.
            // Keep the tray while a Linux host comes and goes: the library registers it
            // again with a new watcher, and shows an XEmbed icon while there is no host.
            // Recreating it would change its Id, which the host keeps the user's choices by.
            // A background start without a host shows the main window instead.
            val navigationHost = remember { NavigationHost() }
            val showTray = getCloseToTrayState.value || launchReason.keepsProcessAlive
            val trayHostState = trayHost.collectAsState()
            if (showTray) {
                KeyVaultSystemTray(
                    getVaultSession = getVaultSession,
                    onWindowOpen = onWindowOpen,
                    onLockVault = onLockVault,
                    onQuit = {
                        var exiting = false
                        navigationHost.requestExit {
                            exiting = true
                            exitApplication()
                        }
                        if (!exiting) onWindowOpen()
                    },
                )
            }
            if (passkeyActivation) {
                // Without a window or the tray, nothing would ever end this process.
                WindowsPasskeyActivationExitEffect(
                    service = windowsPasskeys,
                    getVaultSession = getVaultSession,
                    inTray = getCloseToTrayState.value,
                    onRetired = desktopInstance::stop,
                )
            }
            // Once opened, retain the main window when closing to the tray so its
            // navigation state survives subsequent passkey requests and reopenings.
            // Without a tray host, closing quits, as with the setting off: no icon would
            // show that the app still runs.
            val closeToTray = getCloseToTrayState.value && trayHostState.value != false
            DesktopStartupWindowHost(startupWindow, closeToTray, ::exitApplication) { visible, onClose ->
                KeyVaultMainWindow(
                    navigationHost = navigationHost,
                    processLifecycleProvider = processLifecycleProvider,
                    stateManager = windowStateManager,
                    visible = visible,
                    onCloseRequest = onClose,
                    closeToTray = closeToTray,
                )
            }
        }
    }
}

@Composable
private fun ApplicationScope.KeyVaultSystemTray(
    getVaultSession: GetVaultSession,
    onWindowOpen: () -> Unit,
    onLockVault: () -> Unit,
    onQuit: () -> Unit,
) {
    val showKeyVaultLabel = stringResource(Res.string.show_keyvault)
    val lockVaultLabel = stringResource(Res.string.vault_action_lock_vault_title)
    val quitLabel = stringResource(Res.string.quit_keyvault)
    val vaultUnlockedState = remember(getVaultSession) {
        getVaultSession()
            .map { it is MasterSession.Key }
            .distinctUntilChanged()
    }.collectAsState(false)
    val menuContent: @Composable ComposableTrayMenuScope.() -> Unit = {
        Item(
            label = showKeyVaultLabel,
        ) { onWindowOpen() }
        Item(
            label = lockVaultLabel,
            isEnabled = vaultUnlockedState.value,
        ) { onLockVault() }
        Divider()
        Item(
            label = quitLabel,
            // A hint only: macOS menus show the app's quit shortcut.
            shortcut = if (CurrentPlatform is Platform.Desktop.MacOS) {
                KeyShortcut(Key.Q, meta = true)
            } else {
                null
            },
        ) { onQuit() }
    }
    // Windows shows the colored app icon, the others a monochrome glyph.
    if (CurrentPlatform is Platform.Desktop.Windows) {
        Tray(
            icon = rememberWindowsTrayIcon(),
            tooltip = "KeyVault",
            primaryAction = onWindowOpen,
            menuContent = menuContent,
        )
    } else {
        Tray(
            icon = rememberTrayGlyph(),
            tooltip = "KeyVault",
            primaryAction = onWindowOpen,
            menuContent = menuContent,
        )
    }
}

@Composable
private fun ApplicationScope.KeyVaultMainWindow(
    navigationHost: NavigationHost,
    processLifecycleProvider: LePlatformLifecycleProvider,
    stateManager: WindowStateManager,
    visible: Boolean,
    onCloseRequest: () -> Unit,
    closeToTray: Boolean,
) {
    KeyVaultMainWindow(
        processLifecycleProvider = processLifecycleProvider,
        stateManager = stateManager,
        visible = visible,
        onCloseRequest = {
            if (closeToTray) onCloseRequest() else navigationHost.requestExit(onCloseRequest)
        },
    ) {
        window.toFront()

        KeyVaultTheme {
            KeyVaultWindowScaffold(navigationHost = navigationHost) {
                Content()
            }
        }
    }
}

@Composable
private fun ApplicationScope.KeyVaultMainWindow(
    processLifecycleProvider: LePlatformLifecycleProvider,
    stateManager: WindowStateManager,
    visible: Boolean,
    onCloseRequest: () -> Unit,
    content: @Composable FrameWindowScope.() -> Unit,
) {
    val state = stateManager.rememberWindowState()
    val windowIdState = remember { mutableStateOf<WindowId?>(null) }
    val keyboardShortcutsService = koinInject<KeyboardShortcutsService>()
    val shortcutHintsScope = rememberCoroutineScope()
    val shortcutHints = remember(shortcutHintsScope) {
        ShortcutHints(shortcutHintsScope)
    }
    Window(
        onCloseRequest = onCloseRequest,
        icon = painterResource(Res.drawable.ic_keyvault),
        state = state,
        visible = visible,
        title = if (isPortable) stringResource(Res.string.portable_window_title) else "KeyVault",
        // Before the content, so a focused text field can not hide the modifier.
        onPreviewKeyEvent = { event ->
            shortcutHints.onKeyEvent(event)
            false
        },
        onKeyEvent = { event ->
            val windowId = windowIdState.value
            val keyPress = event.toKeyPress()
            windowId != null && keyPress != null && keyboardShortcutsService.handle(windowId, keyPress)
        },
    ) {
        // CMP desktop starts in Keyboard mode: restored or deep-linked pages must not take focus before input.
        val inputModeManager = LocalInputModeManager.current
        DisposableEffect(inputModeManager) {
            inputModeManager.requestInputMode(InputMode.Touch)
            onDispose { }
        }
        val windowId = WindowId(window.windowHandle)
        // The window-level key callback is declared before the native window is available.
        DisposableEffect(window, windowId) {
            windowIdState.value = windowId
            onDispose {
                windowIdState.value = null
            }
        }
        LaunchedEffect(stateManager, window) {
            stateManager.foregroundRequests.collect {
                state.isMinimized = false

                requestAppForeground()
                if (window.awaitVisible(tag = "MainWindow")) {
                    window.requestFocusWithRetry(
                        tag = "MainWindow",
                        bringToFront = true,
                    )
                }
            }
        }
        ProvideShortcutHints(shortcutHints) {
            KeyVaultWindowEssentials(
                windowId = windowId,
                processLifecycleProvider = processLifecycleProvider,
                onMinimizeRequest = {
                    state.isMinimized = true
                },
                content = content,
            )
        }
    }
}

@Composable
internal fun FrameWindowScope.KeyVaultWindowEssentials(
    windowId: WindowId,
    processLifecycleProvider: LePlatformLifecycleProvider,
    onMinimizeRequest: () -> Unit,
    content: @Composable FrameWindowScope.() -> Unit,
) {
    KeyVaultWindowEssentialsProvider(
        window = window,
        windowId = windowId,
        processLifecycleProvider = processLifecycleProvider,
        onMinimizeRequest = onMinimizeRequest,
    ) {
        content()
    }
}

@Composable
internal fun DialogWindowScope.KeyVaultWindowEssentials(
    processLifecycleProvider: LePlatformLifecycleProvider,
    onMinimizeRequest: () -> Unit,
    content: @Composable DialogWindowScope.() -> Unit,
) {
    KeyVaultWindowEssentialsProvider(
        window = window,
        windowId = WindowId(window.windowHandle),
        processLifecycleProvider = processLifecycleProvider,
        onMinimizeRequest = onMinimizeRequest,
    ) {
        content()
    }
}

@Composable
private fun KeyVaultWindowEssentialsProvider(
    window: java.awt.Window,
    windowId: WindowId,
    processLifecycleProvider: LePlatformLifecycleProvider,
    onMinimizeRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    val clipboardEventBus = koinInject<ClipboardEventBus>()
    val getMinimizeOnCopy = koinInject<GetMinimizeOnCopy>()

    val updatedWindowId by rememberUpdatedState(windowId)
    val updatedMinimizeRequest by rememberUpdatedState(onMinimizeRequest)
    LaunchedEffect(
        clipboardEventBus,
        getMinimizeOnCopy,
    ) {
        clipboardEventBus.copyEvents
            .filter { event ->
                event.windowId == updatedWindowId
            }
            .onEach {
                val shouldMinimize = getMinimizeOnCopy()
                    .first()
                if (shouldMinimize) {
                    updatedMinimizeRequest()
                }
            }
            .launchIn(this)
    }

    // Allow overriding the UI scale via a JVM property, e.g. for Wayland compositors
    // (like Hyprland with force_zero_scale=true) where XWayland reports scale 1.
    val densityOverride = remember {
        System.getProperty("keyvault.uiScale")
            ?.toFloatOrNull()
            ?.let { Density(it) }
    }
    // The user-selected interface scale multiplies the base density,
    // so 1x always matches the system (or the JVM property override).
    val getUiScale = koinInject<GetUiScale>()
    val uiScale by remember(getUiScale) {
        getUiScale()
    }.collectAsState(1f)
    val baseDensity = densityOverride ?: LocalDensity.current
    val density = remember(baseDensity, uiScale) {
        val scale = uiScale.coerceIn(UI_SCALE_MIN, UI_SCALE_MAX)
        if (scale != 1f) {
            Density(
                density = baseDensity.density * scale,
                fontScale = baseDensity.fontScale,
            )
        } else {
            densityOverride
        }
    }
    val providers = buildList {
        add(LocalComposeWindow provides window)
        add(LocalWindowId provides windowId)
        if (density != null) {
            add(LocalDensity provides density)
        }
    }.toTypedArray()
    CompositionLocalProvider(*providers) {
        WindowScreenshotProtectionEffect()

        LaunchLifecycleProviderEffect(
            processLifecycleProvider = processLifecycleProvider,
        )

        content()
    }
}

@Composable
internal fun ApplicationScope.KeyVaultWindowScaffold(
    navigationHost: NavigationHost,
    onRootPop: () -> Unit = ::exitApplication,
    content: @Composable () -> Unit,
) {
    DesktopNavigationBackHandler(navigationHost)
    val containerColor = LocalBackgroundManager.current.colorHighest
    val containerColorAnimatedState = animateColorAsState(containerColor)
    val contentColor = contentColorFor(containerColor)
    Surface(
        modifier = Modifier,
        color = containerColorAnimatedState.value,
        contentColor = contentColor,
    ) {
        CompositionLocalProvider(
            LocalSurfaceColor provides containerColor,
        ) {
            Navigation(
                exitApplication = { navigationHost.requestExit(::exitApplication) },
                popRoot = { navigationHost.requestExit(onRootPop) },
                host = navigationHost,
            ) {
                content()
            }
        }
    }
}

@Composable
internal fun ApplicationScope.KeyVaultPopupScaffold(
    content: @Composable () -> Unit,
) {
    // An opaque window would show its own background around the
    // surface, so there the surface fills the whole window. The
    // border stays, to mark the window's edge without a shadow.
    val transparent = (LocalComposeWindow.current as? ComposeDialog)?.isTransparent == true
    val containerColor = LocalBackgroundManager.current.colorHighest
    val containerColorAnimatedState = animateColorAsState(containerColor)
    val contentColor = contentColorFor(containerColor)
    Surface(
        modifier = if (transparent) Modifier.padding(16.dp) else Modifier,
        shape = if (transparent) RoundedCornerShape(16.dp) else RectangleShape,
        color = containerColorAnimatedState.value,
        border = BorderStroke(
            width = 1.dp,
            color = contentColor
                .combineAlpha(0.12f)
                .compositeOver(containerColorAnimatedState.value),
        ),
        shadowElevation = if (transparent) 8.dp else 0.dp,
        contentColor = contentColor,
    ) {
        CompositionLocalProvider(
            LocalSurfaceColor provides containerColor,
            LocalExpressive provides GlobalExpressive.current,
        ) {
            Navigation(
                exitApplication = ::exitApplication,
            ) {
                content()
            }
        }
    }
}

@Composable
private fun Content() {
    CompositionLocalProvider(
        LocalAppMode provides AppMode.Main,
    ) {
        NavigationNode(
            id = "App:Main",
            route = AppRoute,
        )
    }
}

@Composable
private fun Navigation(
    exitApplication: () -> Unit,
    popRoot: () -> Unit = exitApplication,
    host: NavigationHost = remember { NavigationHost() },
    block: @Composable () -> Unit,
) = NavigationHost(
    host = host,
) {
    val showMessage = koinInject<ShowMessage>()
    val logRepository = koinInject<LogRepository>()
    val translatorScope = remember {
        val context = LeContext()
        TranslatorScope.of(context)
    }
    NavigationController(
        scope = GlobalScope,
        canPop = flowOf(false),
        handle = { intent ->
            handleNavigationIntent(
                exitApplication = exitApplication,
                intent = intent,
                popRoot = popRoot,
                showMessage = showMessage,
                translatorScope = translatorScope,
                logRepository = logRepository,
                scope = GlobalScope,
            )
        },
    ) {
        block()
    }
}
