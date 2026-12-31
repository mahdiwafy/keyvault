package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.serialization.createApplicationJson
import kotlinx.serialization.json.Json
import org.koin.dsl.module

internal class ApplicationSerializationModule {
    val module = module {
        single<Json> { createApplicationJson() }
    }
}
