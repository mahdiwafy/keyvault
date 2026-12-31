package com.mahdiwafy.keyvault.feature.navigation

import com.mahdiwafy.keyvault.feature.auth.certificate.AccountClientCertificateRoute
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.feature.attachments.AttachmentsRoute
import com.mahdiwafy.keyvault.feature.cliagent.history.CliAgentHistoryRoute
import com.mahdiwafy.keyvault.feature.applink.AppLinkConnectionRoute
import com.mahdiwafy.keyvault.feature.applink.AppLinkPairRoute
import com.mahdiwafy.keyvault.feature.applink.AppLinkRoute
import com.mahdiwafy.keyvault.feature.duplicates.DuplicatesRoute
import com.mahdiwafy.keyvault.feature.authrequest.AuthRequestRoute
import com.mahdiwafy.keyvault.feature.authrequest.AuthRequestsRoute
import com.mahdiwafy.keyvault.feature.equivalentdomains.EquivalentDomainsRoute
import com.mahdiwafy.keyvault.feature.export.ExportRoute
import com.mahdiwafy.keyvault.feature.feedback.FeedbackRoute
import com.mahdiwafy.keyvault.feature.filter.CipherFiltersRoute
import com.mahdiwafy.keyvault.feature.generator.GeneratorRoute
import com.mahdiwafy.keyvault.feature.generator.emailrelay.EmailRelayListRoute
import com.mahdiwafy.keyvault.feature.generator.history.GeneratorHistoryRoute
import com.mahdiwafy.keyvault.feature.generator.wordlist.list.WordlistListRoute
import com.mahdiwafy.keyvault.feature.generator.wordlist.view.WordlistViewRoute
import com.mahdiwafy.keyvault.feature.home.vault.VaultRoute
import com.mahdiwafy.keyvault.feature.home.vault.collections.CollectionsRoute
import com.mahdiwafy.keyvault.feature.home.vault.folders.FoldersRoute
import com.mahdiwafy.keyvault.feature.home.vault.folders.toFoldersRouteArgs
import com.mahdiwafy.keyvault.feature.home.vault.organizations.OrganizationsRoute
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultListRoute
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewPasswordHistoryRoute
import com.mahdiwafy.keyvault.feature.sshagent.history.SshAgentHistoryRoute
import com.mahdiwafy.keyvault.feature.home.vault.screen.VaultViewRoute
import com.mahdiwafy.keyvault.feature.home.settings.subscriptions.SubscriptionsSettingsRoute
import com.mahdiwafy.keyvault.feature.home.vault.search.sort.Sort
import com.mahdiwafy.keyvault.feature.imports.ImportRoute
import com.mahdiwafy.keyvault.feature.justdeleteme.directory.JustDeleteMeServicesRoute
import com.mahdiwafy.keyvault.feature.justgetdata.directory.JustGetMyDataServicesRoute
import com.mahdiwafy.keyvault.feature.passkeys.directory.PasskeysServicesRoute
import com.mahdiwafy.keyvault.feature.environments.edit.EnvironmentEditRoute
import com.mahdiwafy.keyvault.feature.home.settings.environments.EnvironmentsRoute
import com.mahdiwafy.keyvault.feature.gpgagent.tools.GpgToolsRoute
import com.mahdiwafy.keyvault.feature.home.settings.SettingsRoute
import com.mahdiwafy.keyvault.feature.send.SendRoute
import com.mahdiwafy.keyvault.feature.send.search.SendSort
import com.mahdiwafy.keyvault.feature.send.view.SendViewRoute
import com.mahdiwafy.keyvault.feature.tfa.directory.TwoFaServicesRoute
import com.mahdiwafy.keyvault.feature.watchtower.WatchtowerRoute
import com.mahdiwafy.keyvault.feature.watchtower.alerts.WatchtowerAlertsRoute

/** Reconstructs a [Route] from its data-only [RouteDescriptor]. */
fun RouteDescriptor.toRoute(): Route? = when (this) {
    RouteDescriptor.Environments -> EnvironmentsRoute
    is RouteDescriptor.AccountClientCertificate -> AccountClientCertificateRoute(accountId)
    is RouteDescriptor.EnvironmentEdit -> EnvironmentEditRoute(environmentId)
    is RouteDescriptor.VaultCipherView ->
        VaultViewRoute(itemId = itemId, accountId = accountId)

    is RouteDescriptor.VaultList -> {
        val args = VaultRoute.Args(
            appBar = title?.let { VaultRoute.Args.AppBar(title = it) },
            filter = filter,
            sort = sortId?.let { Sort.valueOf(it) },
            main = main,
            searchBy = runCatching { VaultRoute.Args.SearchBy.valueOf(searchBy) }
                .getOrDefault(VaultRoute.Args.SearchBy.ALL),
            trash = trash,
            archive = archive,
            preselect = preselect,
            canAddSecrets = canAddSecrets,
        )
        if (stacked) VaultListRoute(args) else VaultRoute(args)
    }

    is RouteDescriptor.SendView ->
        SendViewRoute(sendId = sendId, accountId = accountId)

    is RouteDescriptor.PasswordHistory ->
        VaultViewPasswordHistoryRoute(itemId = itemId)

    is RouteDescriptor.SshAgentHistory ->
        SshAgentHistoryRoute(cipherId = cipherId)

    is RouteDescriptor.CliAgentHistory ->
        CliAgentHistoryRoute(client = client, cipherId = cipherId)

    is RouteDescriptor.WordlistView ->
        WordlistViewRoute(WordlistViewRoute.Args(wordlistId = wordlistId))

    is RouteDescriptor.Organizations ->
        OrganizationsRoute(OrganizationsRoute.Args(accountId = AccountId(accountId)))

    is RouteDescriptor.Collections ->
        CollectionsRoute(
            CollectionsRoute.Args(accountId = AccountId(accountId), organizationId = organizationId),
        )

    is RouteDescriptor.EquivalentDomains ->
        EquivalentDomainsRoute(EquivalentDomainsRoute.Args(accountId = AccountId(accountId)))

    is RouteDescriptor.AuthRequests -> AuthRequestsRoute(accountId = AccountId(accountId))

    is RouteDescriptor.AuthRequest ->
        AuthRequestRoute(accountId = AccountId(accountId), requestId = requestId)

    is RouteDescriptor.Folders ->
        FoldersRoute(toFoldersRouteArgs())

    is RouteDescriptor.Duplicates ->
        DuplicatesRoute(DuplicatesRoute.Args(filter = filter))

    is RouteDescriptor.Export ->
        ExportRoute(ExportRoute.Args(title = title, filter = filter))

    is RouteDescriptor.Import ->
        ImportRoute(
            ImportRoute.Args(
                accountId = AccountId(accountId),
                configuredBackup = configuredBackup,
            ),
        )

    is RouteDescriptor.SendList -> {
        val args = SendRoute.Args(
            appBar = title?.let { SendRoute.Args.AppBar(title = it) },
            filter = filter,
            sort = sortId?.let { SendSort.valueOf(it) },
            main = main,
            searchBy = runCatching { SendRoute.Args.SearchBy.valueOf(searchBy) }
                .getOrDefault(SendRoute.Args.SearchBy.ALL),
            trash = trash,
            preselect = preselect,
            canAddSecrets = canAddSecrets,
        )
        SendRoute(args)
    }

    is RouteDescriptor.Generator ->
        GeneratorRoute(
            GeneratorRoute.Args(
                context = GeneratorRoute.Args.Context(uris = uris.toTypedArray()),
                username = username,
                password = password,
                sshKey = sshKey,
                gpgKey = gpgKey,
                storageKey = storageKey,
            ),
        )

    is RouteDescriptor.Watchtower ->
        WatchtowerRoute(WatchtowerRoute.Args(filter = filter))

    RouteDescriptor.GpgTools -> GpgToolsRoute
    RouteDescriptor.Settings -> SettingsRoute
    RouteDescriptor.Downloads -> AttachmentsRoute()
    is RouteDescriptor.WatchtowerAlerts -> WatchtowerAlertsRoute(WatchtowerAlertsRoute.Args(filter = filter))
    RouteDescriptor.CipherFilters -> CipherFiltersRoute
    RouteDescriptor.GeneratorHistory -> GeneratorHistoryRoute
    RouteDescriptor.EmailRelayList -> EmailRelayListRoute
    RouteDescriptor.WordlistList -> WordlistListRoute
    RouteDescriptor.Feedback -> FeedbackRoute
    RouteDescriptor.Subscriptions -> SubscriptionsSettingsRoute
    RouteDescriptor.TwoFaServices -> TwoFaServicesRoute
    RouteDescriptor.PasskeysServices -> PasskeysServicesRoute
    RouteDescriptor.JustGetMyDataServices -> JustGetMyDataServicesRoute
    RouteDescriptor.JustDeleteMeServices -> JustDeleteMeServicesRoute

    is RouteDescriptor.CipherFilterView -> null

    RouteDescriptor.AppLink -> AppLinkRoute
    is RouteDescriptor.AppLinkPair -> AppLinkPairRoute(scan = scan)
    RouteDescriptor.AppLinkConnection -> AppLinkConnectionRoute

    // The descriptor intentionally carries no password, so the route can not
    // be reconstructed from it.
    RouteDescriptor.PasswordMemory -> null
    is RouteDescriptor.Unmapped -> null
}
