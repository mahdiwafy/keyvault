package com.mahdiwafy.keyvault.feature.send.add

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBox
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.firstOrNull
import com.mahdiwafy.keyvault.common.model.requiresPremium
import com.mahdiwafy.keyvault.common.usecase.GetAccounts
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetProfiles
import com.mahdiwafy.keyvault.feature.confirmation.organization.OrganizationConfirmationResult
import com.mahdiwafy.keyvault.feature.confirmation.organization.OrganizationConfirmationRoute
import com.mahdiwafy.keyvault.feature.editor.OwnershipHandle
import com.mahdiwafy.keyvault.feature.editor.accountFlow
import com.mahdiwafy.keyvault.feature.editor.model.EditorOwnership
import com.mahdiwafy.keyvault.feature.editor.ownershipHandle
import com.mahdiwafy.keyvault.feature.home.settings.accounts.model.AccountType
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.registerRouteResultReceiver
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.feature.navigation.state.onClick
import com.mahdiwafy.keyvault.feature.send.canUseAccountForSendType
import com.mahdiwafy.keyvault.res.*
import com.mahdiwafy.keyvault.ui.SimpleNote
import com.mahdiwafy.keyvault.ui.icons.icon
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

internal suspend fun RememberStateFlowScope.produceOwnershipFlow(
    args: SendAddRoute.Args,
    getAccounts: GetAccounts,
    getProfiles: GetProfiles,
    getCiphers: GetCiphers,
): Pair<OwnershipHandle<SendOwnershipData>, Flow<SendAddState.Ownership>> {
    val readOnly = args.ownershipRo
    val requiresPremium = DSend.requiresPremium(args.type)
    val ownershipHandle = ownershipHandle(
        key = "new_send",
        profilesFlow = combine(
            getAccounts(),
            getProfiles(),
        ) { accounts, profiles ->
            profiles
                .filter { profile ->
                    val account = accounts.firstOrNull(AccountId(profile.accountId))
                        ?: return@filter false
                    canUseAccountForSendType(
                        account = account,
                        profile = profile,
                        type = args.type,
                    )
                }
        },
        ciphersFlow = getCiphers(),
        initialValue = args.initialValue
            ?.let { value ->
                SendOwnershipData(
                    accountId = value.accountId,
                )
            },
        factory = { accountId ->
            SendOwnershipData(
                accountId = accountId,
            )
        },
    )

    val accountFlow = ownershipHandle.accountFlow(readOnly = readOnly)
    return ownershipHandle to combine(
        accountFlow,
    ) { (account) ->
        val flagsPremium =
            OrganizationConfirmationRoute.Args.PREMIUM_ACCOUNT.takeIf { requiresPremium } ?: 0
        val flags = if (readOnly) {
            OrganizationConfirmationRoute.Args.RO_ACCOUNT
        } else {
            0
        } or
            OrganizationConfirmationRoute.Args.HIDE_ORGANIZATION or
            OrganizationConfirmationRoute.Args.HIDE_COLLECTION or
            OrganizationConfirmationRoute.Args.HIDE_FOLDER or
            flagsPremium
        val data = SendAddState.Ownership.Data(
            accountId = account.value,
        )
        val ui = EditorOwnership(
            account = account.element,
            onClick = if (!readOnly) {
                // lambda
                onClick {
                    val route = registerRouteResultReceiver(
                        route = OrganizationConfirmationRoute(
                            args = OrganizationConfirmationRoute.Args(
                                decor = OrganizationConfirmationRoute.Args.Decor(
                                    title = translate(Res.string.save_to),
                                    icon = Icons.Outlined.AccountBox,
                                    note = if (requiresPremium) {
                                        SimpleNote(
                                            text = translate(Res.string.bitwarden_premium_required),
                                            type = SimpleNote.Type.INFO,
                                        )
                                    } else {
                                        null
                                    },
                                ),
                                flags = flags,
                                accountId = account.value,
                                accountType = AccountType.BITWARDEN,
                            ),
                        ),
                    ) { result ->
                        if (result is OrganizationConfirmationResult.Confirm) {
                            val newState = SendOwnershipData(
                                accountId = result.accountId,
                            )
                            ownershipHandle.stateSink.value = newState
                        }
                    }
                    val intent = NavigationIntent.NavigateToRoute(route)
                    navigate(intent)
                }
            } else {
                null
            },
        )
        SendAddState.Ownership(
            data = data,
            ui = ui,
        )
    }
}
