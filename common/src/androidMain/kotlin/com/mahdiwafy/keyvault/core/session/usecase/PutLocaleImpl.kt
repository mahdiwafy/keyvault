package com.mahdiwafy.keyvault.core.session.usecase

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.service.settings.SettingsReadWriteRepository
import com.mahdiwafy.keyvault.common.usecase.PutLocale
import kotlinx.coroutines.Dispatchers

class PutLocaleAndroid(
    private val settingsReadWriteRepository: SettingsReadWriteRepository,
) : PutLocale {

    override fun invoke(locale: String?): IO<Unit> = ioEffect(Dispatchers.Main) {
        val locales = if (locale != null) {
            LocaleListCompat.forLanguageTags(locale)
        } else {
            LocaleListCompat.create()
        }
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
