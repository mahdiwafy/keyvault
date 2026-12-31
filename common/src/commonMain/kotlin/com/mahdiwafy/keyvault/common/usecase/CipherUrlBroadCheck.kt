package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.DSecretBroadUrlGroup
import com.mahdiwafy.keyvault.common.model.EquivalentDomainsBuilder

interface CipherUrlBroadCheck :
        (List<DSecret>, DSecret.Uri.MatchType, EquivalentDomainsBuilder) -> IO<List<DSecretBroadUrlGroup>>
