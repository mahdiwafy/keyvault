package com.mahdiwafy.keyvault.feature.nativeaccount

import com.mahdiwafy.keyvault.feature.nativeaccount.account.AccountState
import com.mahdiwafy.keyvault.feature.nativeaccount.account.KeyState
import com.mahdiwafy.keyvault.feature.nativeaccount.chain.HeaderVerdicts
import com.mahdiwafy.keyvault.feature.nativeaccount.item.Fields
import com.mahdiwafy.keyvault.feature.nativeaccount.model.Holdings

/**
 * What a device answers, worked out from nothing but what it holds: the state of the account,
 * its keys, the verdict on each header, and the items. Two devices that hold the same give
 * the same answers.
 *
 * A caller may keep these answers while what they read does not change: the statements, the
 * headers and the kept `deviceAdd` statements of the [Holdings]. Payloads and erasing do not
 * change them.
 */
class DeviceAnswers(
    val state: AccountState,
    val keys: KeyState,
    val headers: HeaderVerdicts,
    val fields: Fields,
) {
    companion object {
        /** The answers of a device that holds [holdings]. */
        fun of(holdings: Holdings): DeviceAnswers {
            val state = AccountState.of(holdings)
            val keys = KeyState.of(holdings, state)
            val headers = HeaderVerdicts.of(holdings, state, keys)
            val fields = Fields.of(holdings, headers, state.purged)
            return DeviceAnswers(state, keys, headers, fields)
        }
    }
}
