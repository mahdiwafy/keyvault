package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.build.BuildKonfig
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetAppBuildTypeImpl : GetAppBuildType {
    override fun invoke(): Flow<String> = flowOf(BuildKonfig.buildType.lowercase())
}
