package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.build.BuildKonfig
import com.mahdiwafy.keyvault.common.usecase.GetAppBuildRef
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetAppBuildRefImpl : GetAppBuildRef {

    override fun invoke(): Flow<String> = flowOf(BuildKonfig.buildRef)
}
