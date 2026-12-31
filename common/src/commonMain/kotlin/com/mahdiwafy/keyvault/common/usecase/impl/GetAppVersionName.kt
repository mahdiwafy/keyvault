package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.build.BuildKonfig
import com.mahdiwafy.keyvault.common.usecase.GetAppVersionName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class GetAppVersionNameImpl : GetAppVersionName {
    override fun invoke(): Flow<String> = flowOf(BuildKonfig.versionName)
}
