package com.mahdiwafy.keyvault.feature.confirmation.tags

import com.mahdiwafy.keyvault.feature.tags.TagsFieldModel

data class TagsConfirmationState(
    val tags: TagsFieldModel = TagsFieldModel.empty,
    val onDeny: (() -> Unit)? = null,
    val onConfirm: (() -> Unit)? = null,
)
