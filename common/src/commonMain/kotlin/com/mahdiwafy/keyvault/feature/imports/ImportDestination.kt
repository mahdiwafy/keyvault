package com.mahdiwafy.keyvault.feature.imports

import com.mahdiwafy.keyvault.common.io.runCatchingUnlessCancelled
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.ToastMessage
import com.mahdiwafy.keyvault.common.usecase.CommitImportPlan
import com.mahdiwafy.keyvault.common.usecase.ImportCommitStage
import com.mahdiwafy.keyvault.feature.confirmation.organization.OrganizationConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.organization.OrganizationConfirmationRoute
import com.mahdiwafy.keyvault.feature.confirmation.organization.OrganizationConfirmationRoute.Args
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.translate
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.collection
import kotlinx.coroutines.launch

/** Pick before claiming the source so cancelling keeps the review and its selections intact. */
internal fun RememberStateFlowScope.chooseImportDestination(
    commit: CommitImportPlan,
    accountId: AccountId,
    createsItems: Boolean,
    onSelected: (String?) -> Unit,
) {
    screenScope.launch {
        val choices = runCatchingUnlessCancelled {
            if (createsItems) commit.destinations(setOf(accountId.id))[accountId.id] else null
        }.getOrElse { error ->
            // The review still owns its source and the user can confirm again.
            message(
                ToastMessage(
                    type = ToastMessage.Type.ERROR,
                    title = translate(error.commitErrorTitle(ImportCommitStage.Destination)),
                ),
            )
            return@launch
        }
        if (choices == null || choices.size <= 1) {
            // Pin the only destination too. A permission change must never redirect the import.
            onSelected(choices?.singleOrNull()?.id)
            return@launch
        }
        val args = Args(
            decor = Args.Decor(title = translate(Res.string.collection)),
            accountId = accountId.id,
            organizationId = choices.first().organizationId,
            flags = Args.RO_ACCOUNT or Args.HIDE_ORGANIZATION or Args.HIDE_FOLDER,
        )
        val route = registerRouteResultReceiver(OrganizationConfirmationRoute(args)) { result ->
            if (result is OrganizationConfirmationResult.Confirm && result.accountId == accountId.id) {
                result.collectionsIds.singleOrNull()?.let(onSelected)
            }
        }
        navigate(NavigationIntent.NavigateToRoute(route))
    }
}
