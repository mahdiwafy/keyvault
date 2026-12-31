package com.mahdiwafy.keyvault.di

import com.mahdiwafy.keyvault.common.service.crypto.GpgKeyGeneratorUnsupported
import com.mahdiwafy.keyvault.common.service.placeholder.PlaceholderFactoryRegistry
import com.mahdiwafy.keyvault.common.service.placeholder.impl.CipherPlaceholder
import com.mahdiwafy.keyvault.common.service.placeholder.impl.CommentPlaceholder
import com.mahdiwafy.keyvault.common.service.placeholder.impl.CustomPlaceholder
import com.mahdiwafy.keyvault.common.service.placeholder.impl.DateTimePlaceholder
import com.mahdiwafy.keyvault.common.service.placeholder.impl.EnvironmentPlaceholder
import com.mahdiwafy.keyvault.common.service.placeholder.impl.TextReplaceRegexPlaceholder
import com.mahdiwafy.keyvault.common.service.placeholder.impl.TextTransformPlaceholder
import com.mahdiwafy.keyvault.common.service.placeholder.impl.UrlPlaceholder
import com.mahdiwafy.keyvault.common.service.relays.di.EmailRelayModule
import com.mahdiwafy.keyvault.common.service.wordlist.WordlistService
import com.mahdiwafy.keyvault.common.service.wordlist.impl.WordlistServiceImpl
import com.mahdiwafy.keyvault.common.usecase.ConfirmAccessByPasswordUseCase
import com.mahdiwafy.keyvault.common.usecase.GetAutofillPasswordsEnabled
import com.mahdiwafy.keyvault.common.usecase.GetCheckPwnedPasswords
import com.mahdiwafy.keyvault.common.usecase.GetPassword
import com.mahdiwafy.keyvault.common.usecase.GetPasswordStrength
import com.mahdiwafy.keyvault.common.usecase.PutAutofillPasswordsEnabled
import com.mahdiwafy.keyvault.common.usecase.PutCheckPwnedPasswords
import com.mahdiwafy.keyvault.common.usecase.ReadWordlistFromFile
import com.mahdiwafy.keyvault.common.usecase.ReadWordlistFromUrl
import com.mahdiwafy.keyvault.common.usecase.impl.ConfirmAccessByPasswordUseCaseImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetAutofillPasswordsEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetCheckPwnedPasswordsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPasswordImpl
import com.mahdiwafy.keyvault.common.usecase.impl.GetPasswordStrengthImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutAutofillPasswordsEnabledImpl
import com.mahdiwafy.keyvault.common.usecase.impl.PutCheckPwnedPasswordsImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ReadWordlistFromFileImpl
import com.mahdiwafy.keyvault.common.usecase.impl.ReadWordlistFromUrlImpl
import com.mahdiwafy.keyvault.feature.generator.PasswordGeneratorConfigReader
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.plugin.module.dsl.single

internal class ApplicationGeneratorsModule {
    val module = module {
        includes(EmailRelayModule().module)
        single<ConfirmAccessByPasswordUseCaseImpl>() bind ConfirmAccessByPasswordUseCase::class

        single<GetPassword> {
            GetPasswordImpl(
                cryptoGenerator = get(),
                keyPairGenerator = get(),
                gpgKeyGenerator = getOrNull() ?: GpgKeyGeneratorUnsupported,
                getPassphrase = get(),
                getPinCode = get(),
            )
        }

        single<PasswordGeneratorConfigReader>()

        single<GetCheckPwnedPasswordsImpl>() bind GetCheckPwnedPasswords::class

        single<GetAutofillPasswordsEnabledImpl>() bind GetAutofillPasswordsEnabled::class

        single<PutCheckPwnedPasswordsImpl>() bind PutCheckPwnedPasswords::class

        single<PutAutofillPasswordsEnabledImpl>() bind PutAutofillPasswordsEnabled::class

        single<ReadWordlistFromFileImpl>() bind ReadWordlistFromFile::class

        single<ReadWordlistFromUrl> {
            ReadWordlistFromUrlImpl(
                httpClient = get(named("curl")),
            )
        }

        single<CipherPlaceholder.Factory>()

        single<CommentPlaceholder.Factory>()

        single<CustomPlaceholder.Factory>()

        single<DateTimePlaceholder.Factory>()

        single<EnvironmentPlaceholder.Factory>()

        single<TextReplaceRegexPlaceholder.Factory>()

        single<TextTransformPlaceholder.Factory>()

        single<UrlPlaceholder.Factory>()

        single<PlaceholderFactoryRegistry> {
            PlaceholderFactoryRegistry(
                listOf(
                    get<CipherPlaceholder.Factory>(),
                    get<CommentPlaceholder.Factory>(),
                    get<CustomPlaceholder.Factory>(),
                    get<DateTimePlaceholder.Factory>(),
                    get<EnvironmentPlaceholder.Factory>(),
                    get<TextReplaceRegexPlaceholder.Factory>(),
                    get<TextTransformPlaceholder.Factory>(),
                    get<UrlPlaceholder.Factory>(),
                ),
            )
        }

        single<WordlistServiceImpl>() bind WordlistService::class

        single<GetPasswordStrengthImpl>() bind GetPasswordStrength::class
    }
}
