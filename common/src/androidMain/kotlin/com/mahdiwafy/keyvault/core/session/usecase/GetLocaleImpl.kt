package com.mahdiwafy.keyvault.core.session.usecase

import androidx.appcompat.app.AppCompatDelegate
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadRepository
import com.mahdiwafy.keyvault.common.usecase.GetLocale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class GetLocaleAndroid(
    settingsReadRepository: SettingsReadRepository,
) : GetLocale {

    override fun invoke(): Flow<String?> = flow<String?> {
        val localeList = AppCompatDelegate.getApplicationLocales()
        val l = (0 until localeList.size())
            .map { localeList[it] }
            .firstOrNull()
            ?.language
        emit(l)
    }
        .flowOn(Dispatchers.Main)
}
