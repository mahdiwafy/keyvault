package com.mahdiwafy.keyvault.provider.nativeaccount.keys

import com.mahdiwafy.keyvault.platform.LeContext

actual fun nativeApprovalStore(context: LeContext): NativeApprovalStore = NativeApprovalStore.None
