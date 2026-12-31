package com.mahdiwafy.keyvault.feature.authrequest

import androidx.compose.runtime.Composable
import com.mahdiwafy.keyvault.common.model.AccountId
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.auth_requests_empty_label
import com.mahdiwafy.keyvault.res.auth_requests_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun AuthRequestsScreen(
    accountId: AccountId,
) {
    val state = produceAuthRequestsScreenState(
        accountId = accountId,
    )
    AuthRequestContent(
        title = stringResource(Res.string.auth_requests_title),
        emptyText = stringResource(Res.string.auth_requests_empty_label),
        state = state,
    )
}
