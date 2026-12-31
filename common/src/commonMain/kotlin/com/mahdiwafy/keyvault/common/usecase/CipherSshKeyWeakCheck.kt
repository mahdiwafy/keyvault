package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.model.DSecret

interface CipherSshKeyWeakCheck : (DSecret) -> Boolean
