package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.model.AttachmentsOfflineAll
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineAll
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflineMaxSize
import com.mahdiwafy.keyvault.common.usecase.GetAttachmentsOfflinePolicy
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

class GetAttachmentsOfflinePolicyImpl(
    getAttachmentsOfflineAll: GetAttachmentsOfflineAll,
    getAttachmentsOfflineMaxSize: GetAttachmentsOfflineMaxSize,
) : GetAttachmentsOfflinePolicy {
    // A plain cold flow, as the settings it reads.
    private val flow = combine(
        getAttachmentsOfflineAll(),
        getAttachmentsOfflineMaxSize(),
        ::AttachmentsOfflineAll,
    ).distinctUntilChanged()

    override fun invoke() = flow
}
