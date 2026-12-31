package com.mahdiwafy.keyvault.apple.auth

import com.mahdiwafy.keyvault.common.model.MasterKdf

// The macOS AutoFill extension has no tight memory limit.
internal actual fun platformAutofillKdfAllows(): ((MasterKdf) -> Boolean)? = null
