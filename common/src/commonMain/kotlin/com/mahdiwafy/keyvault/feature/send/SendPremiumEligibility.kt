package com.mahdiwafy.keyvault.feature.send

import com.mahdiwafy.keyvault.common.model.DAccount
import com.mahdiwafy.keyvault.common.model.DProfile
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.requiresPremium

internal fun canUseAccountForSendType(
    account: DAccount,
    profile: DProfile,
    type: DSend.Type,
): Boolean = account.type.capabilities.supportsSends &&
        (!DSend.requiresPremium(type) || profile.premium == true)

internal fun hasEligibleAccountForSendType(
    accounts: List<DAccount>,
    profiles: List<DProfile>,
    type: DSend.Type,
): Boolean = profiles.any { profile ->
    val account = accounts.firstOrNull { it.id.id == profile.accountId }
        ?: return@any false
    canUseAccountForSendType(
        account = account,
        profile = profile,
        type = type,
    )
}
