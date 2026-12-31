package com.mahdiwafy.keyvault.common.usecase.impl

import com.mahdiwafy.keyvault.common.usecase.GetAppBuildType
import com.mahdiwafy.keyvault.common.usecase.GetAppVersion
import com.mahdiwafy.keyvault.common.usecase.GetAppVersionCode
import com.mahdiwafy.keyvault.common.usecase.GetAppVersionName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class GetAppVersionImpl(
    private val getAppBuildType: GetAppBuildType,
    private val getAppVersionCode: GetAppVersionCode,
    private val getAppVersionName: GetAppVersionName,
) : GetAppVersion {
    override fun invoke(): Flow<String> = combine(
        getAppBuildType(),
        getAppVersionCode(),
        getAppVersionName(),
    ) { buildType, versionCode, versionName ->
        "$versionName-$versionCode.$buildType"
    }
}
