package com.mahdiwafy.keyvault.feature.send.add

import com.mahdiwafy.keyvault.feature.editor.OwnershipState
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelable
import com.mahdiwafy.keyvault.platform.parcelize.LeParcelize

// Android restores the original Parcelable class by name from saved screen state.
typealias SendOwnershipData = SendAddOwnershipData

@kotlinx.serialization.Serializable
@LeParcelize
data class SendAddOwnershipData(override val accountId: String?) :
    LeParcelable,
    OwnershipState
