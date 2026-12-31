package com.mahdiwafy.keyvault.core.session

import com.mahdiwafy.keyvault.common.usecase.GetLocale
import com.mahdiwafy.keyvault.common.usecase.PutLocale
import com.mahdiwafy.keyvault.core.session.usecase.GetLocaleAndroid
import com.mahdiwafy.keyvault.core.session.usecase.PutLocaleAndroid
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

class AndroidLocaleModule {
    val module = module {
        single<GetLocaleAndroid>() bind GetLocale::class
        single<PutLocaleAndroid>() bind PutLocale::class
    }
}
