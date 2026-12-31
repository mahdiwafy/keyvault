package com.mahdiwafy.keyvault.feature.filter.util

import com.mahdiwafy.keyvault.common.model.DCipherFilter
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.ui.FlatItemAction

context(stateScope: RememberStateFlowScope)
actual fun CipherFilterUtil.addShortcutActionOrNull(
    filter: DCipherFilter,
): FlatItemAction? = null
