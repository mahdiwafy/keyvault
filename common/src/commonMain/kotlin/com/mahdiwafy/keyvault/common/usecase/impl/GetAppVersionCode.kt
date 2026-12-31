package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.build.BuildKonfig
import com.mahdiwafy.keyvault.common.usecase.GetAppVersionCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetAppVersionCodeImpl : GetAppVersionCode {
    override fun invoke(): Flow<Int> = flowOf(BuildKonfig.versionCode)
}
