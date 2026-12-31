package com.mahdiwafy.keyvault.common.model

data class CheckUsernameLeakRequest(
    val accountId: AccountId,
    val username: String,
)
