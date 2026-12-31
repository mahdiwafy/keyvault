package com.mahdiwafy.keyvault.detekt

import dev.detekt.api.RuleSet
import dev.detekt.api.RuleSetId
import dev.detekt.api.RuleSetProvider

class KeyVaultRuleSetProvider : RuleSetProvider {
    override val ruleSetId: RuleSetId = RuleSetId("keyvault")

    override fun instance(): RuleSet = RuleSet(
        ruleSetId,
        listOf(
            ::AndroidIncompatibleListOperation,
            ::ComposeFreeSource,
            ::MutablePersistedFlowTypeSafety,
            ::MutablePersistedFlowDuplicateKey,
            ::NativeIdentifierName,
            ::UnsafeTextFieldInitialValue,
        ),
    )
}
