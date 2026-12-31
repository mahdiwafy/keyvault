package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.feature.favicon.GravatarUrl

interface GetGravatarUrl : (String) -> IO<GravatarUrl>
