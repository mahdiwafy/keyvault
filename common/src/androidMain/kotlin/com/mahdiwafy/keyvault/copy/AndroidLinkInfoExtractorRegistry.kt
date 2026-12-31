package com.mahdiwafy.keyvault.copy

import com.mahdiwafy.keyvault.common.model.LinkInfoAndroid
import com.mahdiwafy.keyvault.common.model.LinkInfoPlatform
import com.mahdiwafy.keyvault.common.service.extract.LinkInfoExtractor

class AndroidLinkInfoExtractorRegistry(
    val values: List<LinkInfoExtractor<LinkInfoPlatform.Android, LinkInfoAndroid>>,
)
