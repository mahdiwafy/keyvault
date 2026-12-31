package com.mahdiwafy.keyvault.apple.core

import com.mahdiwafy.keyvault.apple.account.AccountsController
import com.mahdiwafy.keyvault.apple.add.AddItemController
import com.mahdiwafy.keyvault.apple.auth.AuthController
import com.mahdiwafy.keyvault.apple.auth.AuthPromptHost
import com.mahdiwafy.keyvault.apple.auth.MessagesController
import com.mahdiwafy.keyvault.apple.authrequest.AuthRequestsController
import com.mahdiwafy.keyvault.apple.billing.SubscriptionsController
import com.mahdiwafy.keyvault.apple.cli.CliAgentController
import com.mahdiwafy.keyvault.apple.dialog.DialogController
import com.mahdiwafy.keyvault.apple.directory.ServiceDirectoryController
import com.mahdiwafy.keyvault.apple.filter.CipherFiltersController
import com.mahdiwafy.keyvault.apple.generator.EmailRelayController
import com.mahdiwafy.keyvault.apple.generator.GeneratorController
import com.mahdiwafy.keyvault.apple.generator.GeneratorHistoryController
import com.mahdiwafy.keyvault.apple.generator.WordlistController
import com.mahdiwafy.keyvault.apple.gpgagent.GpgAgentController
import com.mahdiwafy.keyvault.apple.icon.IconImageBridge
import com.mahdiwafy.keyvault.apple.lists.AutofillController
import com.mahdiwafy.keyvault.apple.lists.PasskeyController
import com.mahdiwafy.keyvault.apple.lists.ReadOnlyListsController
import com.mahdiwafy.keyvault.apple.onboarding.OnboardingController
import com.mahdiwafy.keyvault.apple.send.SendDetailController
import com.mahdiwafy.keyvault.apple.send.SendListController
import com.mahdiwafy.keyvault.apple.settings.AppInformationController
import com.mahdiwafy.keyvault.apple.settings.AppUpdateController
import com.mahdiwafy.keyvault.apple.settings.AppearanceController
import com.mahdiwafy.keyvault.apple.settings.AutofillSettingsController
import com.mahdiwafy.keyvault.apple.settings.BackupsController
import com.mahdiwafy.keyvault.apple.settings.ChangeKdfController
import com.mahdiwafy.keyvault.apple.settings.ChangePasswordController
import com.mahdiwafy.keyvault.apple.settings.DebugSettingsController
import com.mahdiwafy.keyvault.apple.settings.FeedbackController
import com.mahdiwafy.keyvault.apple.settings.LaunchAtLoginController
import com.mahdiwafy.keyvault.apple.settings.NavItemsController
import com.mahdiwafy.keyvault.apple.settings.SecurityController
import com.mahdiwafy.keyvault.apple.settings.StaticDataController
import com.mahdiwafy.keyvault.apple.sshagent.SshAgentController
import com.mahdiwafy.keyvault.apple.vault.CipherDetailController
import com.mahdiwafy.keyvault.apple.vault.CollectionsController
import com.mahdiwafy.keyvault.apple.vault.DownloadsController
import com.mahdiwafy.keyvault.apple.vault.EquivalentDomainsController
import com.mahdiwafy.keyvault.apple.vault.ExportController
import com.mahdiwafy.keyvault.apple.vault.FoldersController
import com.mahdiwafy.keyvault.apple.vault.ImportController
import com.mahdiwafy.keyvault.apple.vault.OrganizationsController
import com.mahdiwafy.keyvault.apple.vault.QuickCopyController
import com.mahdiwafy.keyvault.apple.vault.QuickSearchController
import com.mahdiwafy.keyvault.apple.vault.RecentsController
import com.mahdiwafy.keyvault.apple.watchtower.WatchtowerController
import com.mahdiwafy.keyvault.feature.home.settings.component.formatAppUpdateDelay
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.platform.LeContext
import org.koin.core.scope.Scope

/**
 * The controllers behind [com.mahdiwafy.keyvault.apple.KeyVaultCore], created once per core and
 * shared by its facades. Declaration order matters: the `init` blocks read lazies declared above them.
 */
internal class CoreControllers(runtime: KeyVaultRuntime, initialScenePhase: KeyVaultScenePhase) {
    val context = CoreContext(runtime)

    val authPromptHost = AuthPromptHost(context, com.mahdiwafy.keyvault.util.yubikey.NativeYubiKeyClient())

    val dialogController by lazy { DialogController(context, authPromptHost) }

    val generatorController by lazy { GeneratorController(context) }

    val appLifecycleController = AppLifecycleController(context, initialScenePhase)

    val iconImageBridge by lazy { IconImageBridge(context.koin.get()) }

    val quickCopyController by lazy { QuickCopyController(context) }

    val launchAtLoginController by lazy { LaunchAtLoginController(context) }

    val onboardingController by lazy { OnboardingController(context) }

    val quickSearchController by lazy { QuickSearchController(context) }

    val sshAgentController by lazy { SshAgentController(context) }

    val cliAgentController by lazy { CliAgentController(context) }

    val gpgAgentController by lazy { GpgAgentController(context) }

    val autofillController by lazy { AutofillController(context) }

    val passkeyController by lazy { PasskeyController(context) }

    val fido2PromptHost by lazy { com.mahdiwafy.keyvault.apple.auth.Fido2PromptController(context) }

    val authController by lazy {
        AuthController(context, authPromptHost, fido2PromptHost, appLifecycleController.lifecycleStateFlow)
    }

    val recentsController by lazy { RecentsController(context) }

    val messagesController by lazy { MessagesController(context) }

    val loginRequests = com.mahdiwafy.keyvault.apple.auth.LoginRequests()

    /** A dialog host owned by one form presentation, so form dialogs never outlive or cross forms. */
    fun newFormDialogController() = DialogController(context, authPromptHost).apply {
        openUrl = navigationStackController::openUrl
    }

    /** Form dialogs first; everything else goes to the navigation stack. */
    fun formNavigationInterceptor(dialogs: DialogController, sessionKoin: Scope): (NavigationIntent) -> Boolean {
        val local = dialogs.navigationInterceptor(sessionKoin, formDialogsOnly = true)
        val stack = navigationStackController.interceptor(sessionKoin)
        return { local(it) || stack(it) }
    }

    val cipherDetailController by lazy { CipherDetailController(context, dialogController) }

    val sendListController by lazy { SendListController(context) }

    val sendDetailController by lazy { SendDetailController(context, dialogController) }

    val addItemController by lazy { AddItemController(context) }

    val watchtowerController by lazy { WatchtowerController(context) }

    val serviceDirectoryController by lazy { ServiceDirectoryController(context) }

    val organizationsController by lazy { OrganizationsController(context) }

    val collectionsController by lazy { CollectionsController(context) }

    val foldersController by lazy { FoldersController(context) }

    val equivalentDomainsController by lazy { EquivalentDomainsController(context) }

    val exportController by lazy { ExportController(context) }

    val importController by lazy { ImportController(context) }

    val cipherFiltersController by lazy { CipherFiltersController(context) }

    val downloadsController by lazy { DownloadsController(context) }

    val feedbackController by lazy { FeedbackController(context) }

    // Declared here (after every controller it references) so its property
    // initializer doesn't forward-reference an uninitialized controller.
    val navigationStackController by lazy {
        NavigationStackController(
            context,
            dialogController,
            cipherDetailController,
            watchtowerController,
            serviceDirectoryController,
            organizationsController,
            collectionsController,
            foldersController,
            equivalentDomainsController,
            exportController,
            importController,
            cipherFiltersController,
            downloadsController,
            feedbackController,
            addItemController,
            sendListController,
        )
    }

    init {
        if (context.runtime == KeyVaultRuntime.APP) {
            dialogController.openUrl = navigationStackController::openUrl
            navigationStackController.bitwardenLoginRequestHandler = loginRequests::put
            // Late-bind the producers' interceptor to the stack so their full-screen
            // routes push instead of being dropped. Done here to break the
            // controller <-> stack reference cycle.
            val provider: (Scope) -> ((NavigationIntent) -> Boolean) = { sessionKoin ->
                navigationStackController.interceptor(sessionKoin)
            }
            quickCopyController.navigationInterceptorProvider = provider
            cipherDetailController.navigationInterceptorProvider = provider
            watchtowerController.navigationInterceptorProvider = provider
            generatorController.navigationInterceptorProvider = { sessionKoin ->
                val stackInterceptor = provider(sessionKoin)
                val interceptor: (NavigationIntent) -> Boolean = { intent ->
                    addItemController.interceptDateTimePicker(intent) || stackInterceptor(intent)
                }
                interceptor
            }
            sendDetailController.navigationInterceptorProvider = provider
            sendListController.navigationInterceptorProvider = provider
        }
    }

    val accountsController by lazy { AccountsController(context, dialogController) }

    val authRequestsController by lazy { AuthRequestsController(context, dialogController) }

    init {
        if (context.runtime == KeyVaultRuntime.APP) {
            // Late-bind here (a second init block) because these controllers are declared
            // after the navigation stack.
            val provider: (Scope) -> ((NavigationIntent) -> Boolean) = { sessionKoin ->
                navigationStackController.interceptor(sessionKoin)
            }
            accountsController.navigationInterceptorProvider = provider
            authRequestsController.navigationInterceptorProvider = provider
        }
    }

    val emailRelayController by lazy { EmailRelayController(context) }

    val generatorHistoryController by lazy { GeneratorHistoryController(context, dialogController) }

    val readOnlyListsController by lazy { ReadOnlyListsController(context, dialogController) }

    val appInformationController by lazy { AppInformationController(context) }

    val appUpdateController by lazy {
        val leContext = context.koin.get<LeContext>()
        AppUpdateController(
            getAppUpdate = context.koin.get(),
            getAppUpdateLevel = context.koin.get(),
            putAppUpdateLevel = context.koin.get(),
            getAppUpdateDelay = context.koin.get(),
            getAppUpdateDelayVariants = context.koin.get(),
            putAppUpdateDelay = context.koin.get(),
            scope = context.backgroundScope,
            text = { textResource(it, leContext) },
            formatDelay = { formatAppUpdateDelay(it, leContext) },
        )
    }

    val staticDataController by lazy { StaticDataController(context) }

    val wordlistController by lazy { WordlistController(context) }

    val securityController by lazy { SecurityController(context) }

    val autofillSettingsController by lazy {
        val leContext = context.koin.get<LeContext>()
        AutofillSettingsController(
            getAutofillCopyTotp = context.koin.get(),
            putAutofillCopyTotp = context.koin.get(),
            getAutofillSaveRequest = context.koin.get(),
            putAutofillSaveRequest = context.koin.get(),
            getAutofillSaveUri = context.koin.get(),
            putAutofillSaveUri = context.koin.get(),
            getAutofillDefaultMatchDetection = context.koin.get(),
            putAutofillDefaultMatchDetection = context.koin.get(),
            scope = context.backgroundScope,
            text = { textResource(it, leContext) },
        )
    }

    val subscriptionsController by lazy { SubscriptionsController(context) }

    val changePasswordController by lazy { ChangePasswordController(context) }

    val changeKdfController by lazy { ChangeKdfController(context) }

    val debugSettingsController by lazy {
        DebugSettingsController(
            getDebugPremium = context.koin.get(),
            putDebugPremium = context.koin.get(),
            scope = context.scope,
        )
    }

    val appearanceController by lazy { AppearanceController(context) }

    val navItemsController by lazy { NavItemsController(context, dialogController) }

    val backupsController by lazy {
        BackupsController(
            ctx = context,
            navigationInterceptor = navigationStackController::interceptor,
        )
    }
}
