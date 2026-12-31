package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.MasterKdfVersion

class UnsupportedMasterKdfVersionException(
    version: MasterKdfVersion,
    type: String,
) : RuntimeException("Unsupported $type KDF version: ${version.raw}")
