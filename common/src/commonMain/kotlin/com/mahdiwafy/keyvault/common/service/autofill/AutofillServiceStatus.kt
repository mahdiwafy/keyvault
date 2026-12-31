package com.mahdiwafy.keyvault.common.service.autofill

import com.mahdiwafy.keyvault.platform.LeActivity

sealed interface AutofillServiceStatus {
    data class Enabled(
        val onDisable: (() -> Unit)?,
    ) : AutofillServiceStatus

    data class Disabled(
        val onEnable: ((LeActivity) -> Unit)?,
    ) : AutofillServiceStatus
}
