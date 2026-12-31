package com.mahdiwafy.keyvault.android

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Parcelable
import android.service.autofill.Dataset
import android.view.autofill.AutofillManager
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import arrow.core.flatMap
import arrow.core.toOption
import com.mahdiwafy.keyvault.android.autofill.AutofillStructure2
import com.mahdiwafy.keyvault.android.autofill.AutofillViews
import com.mahdiwafy.keyvault.android.autofill.DatasetBuilder
import com.mahdiwafy.keyvault.android.autofill.launchAutofillPostFill
import com.mahdiwafy.keyvault.android.autofill.loadAutofillFields
import com.mahdiwafy.keyvault.android.clipboard.KeyVaultClipboardService
import com.mahdiwafy.keyvault.android.util.getParcelableCompat
import com.mahdiwafy.keyvault.common.io.effectMap
import com.mahdiwafy.keyvault.common.io.flatMap
import com.mahdiwafy.keyvault.common.io.flatten
import com.mahdiwafy.keyvault.common.io.handleErrorWith
import com.mahdiwafy.keyvault.common.io.io
import com.mahdiwafy.keyvault.common.io.ioUnit
import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.io.runCatchingNonFatal
import com.mahdiwafy.keyvault.common.io.toIO
import com.mahdiwafy.keyvault.common.model.AddCipherOpenedHistoryRequest
import com.mahdiwafy.keyvault.common.model.AddUriCipherRequest
import com.mahdiwafy.keyvault.common.model.AutofillHint
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.MasterSession
import com.mahdiwafy.keyvault.common.model.TotpToken
import com.mahdiwafy.keyvault.common.usecase.GetAutofillCopyTotp
import com.mahdiwafy.keyvault.common.usecase.GetCiphers
import com.mahdiwafy.keyvault.common.usecase.GetVaultSession
import com.mahdiwafy.keyvault.common.usecase.WindowCoroutineScope
import com.mahdiwafy.keyvault.di.KeyVaultKoinOwner
import com.mahdiwafy.keyvault.di.keyvaultKoin
import com.mahdiwafy.keyvault.di.resolve
import com.mahdiwafy.keyvault.platform.recordException
import com.mahdiwafy.keyvault.platform.recordLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.parcelize.Parcelize

class AutofillFakeAuthActivity : AppCompatActivity(), KeyVaultKoinOwner {
    companion object {
        private const val KEY_ARGS = "argsv2"

        fun getIntent(
            context: Context,
            dataset: Dataset,
            cipher: DSecret,
            forceAddUri: Boolean,
            structure: AutofillStructure2? = null,
        ): Intent = Intent(context, AutofillFakeAuthActivity::class.java).apply {
            val args = Args(dataset, cipher, forceAddUri, structure)
            putExtra(KEY_ARGS, args)
            setExtrasClassLoader(Args::class.java.getClassLoader())
        }
    }

    @Parcelize
    data class Args(
        val dataset: Dataset,
        val accountId: String,
        val cipherId: String,
        val cipherName: String,
        val cipherTotpRaw: String?,
        /** Also save the URI when automatic saving is off. */
        val forceAddUri: Boolean,
        val structure: AutofillStructure2? = null,
    ) : Parcelable {
        constructor(
            dataset: Dataset,
            cipher: DSecret,
            forceAddUri: Boolean,
            structure: AutofillStructure2?,
        ) : this(
            dataset = dataset,
            accountId = cipher.accountId,
            cipherId = cipher.id,
            cipherName = cipher.name,
            cipherTotpRaw = cipher.login?.totp?.token?.raw,
            forceAddUri = forceAddUri,
            structure = structure,
        )
    }

    override val koin get() = this.keyvaultKoin()

    private val args by lazy {
        val extras = intent.extras
        extras?.classLoader = Args::class.java.getClassLoader()
        extras?.getParcelableCompat<Args>(KEY_ARGS)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        recordLog("Opened autofill fake auth activity")

        val args = args
        if (args == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }

        lifecycleScope.launch {
            val result = runCatchingNonFatal {
                withContext(Dispatchers.Default) {
                    resolveDataset(args)
                }
            }.getOrElse { e ->
                recordException(e)
                null
            }
            if (result != null) {
                onAutofillCompleted(args)

                val intent = Intent().apply {
                    putExtra(AutofillManager.EXTRA_AUTHENTICATION_RESULT, result)
                }
                setResult(RESULT_OK, intent)
            } else {
                setResult(RESULT_CANCELED)
            }
            finish()
        }
    }

    private suspend fun resolveDataset(args: Args): Dataset? {
        val structure = args.structure
            ?.takeIf { it.items.any { item -> item.hint == AutofillHint.APP_OTP } }
        return if (structure == null) {
            args.dataset
        } else {
            // This activity runs after verification. Generate OTP fields here,
            // since values captured before the prompt may have expired.
            val getVaultSession = koin.get<GetVaultSession>()
            val session = getVaultSession().first() as? MasterSession.Key
            val getCiphers = session?.session?.resolve { get<GetCiphers>() }
            val fields = getCiphers?.let {
                loadAutofillFields(
                    accountId = args.accountId,
                    cipherId = args.cipherId,
                    hints = structure.items.map { item -> item.hint }.toSet(),
                    getCiphers = it,
                    getTotpCode = koin.get(),
                )
            }
            fields?.let {
                DatasetBuilder.create(
                    menuPresentation = AutofillViews.buildPopupEntry(
                        context = this,
                        title = args.cipherName,
                    ),
                    fields = DatasetBuilder.fields(structure.items, it),
                    provideInlinePresentation = { null },
                )
                    .setId(args.cipherId)
                    .build()
            }
        }
    }
}

internal fun <T> T.onAutofillCompleted(args: AutofillFakeAuthActivity.Args) where T : Context, T : KeyVaultKoinOwner {
    if (args.structure?.items?.none { it.hint == AutofillHint.APP_OTP } == true) {
        launchCopyTotpService(args)
    }
    launchAutofillPostFill(
        scope = koin.get<WindowCoroutineScope>(),
        getVaultSession = koin.get(),
        historyRequest = AddCipherOpenedHistoryRequest(
            accountId = args.accountId,
            cipherId = args.cipherId,
        ),
        uriRequest = AddUriCipherRequest(
            cipherId = args.cipherId,
            applicationId = args.structure?.applicationId,
            webDomain = args.structure?.webDomain,
            webScheme = args.structure?.webScheme,
            webView = args.structure?.webView,
        ),
        forceAddUri = args.forceAddUri,
    )
}

private fun <T> T.launchCopyTotpService(args: AutofillFakeAuthActivity.Args) where T : Context, T : KeyVaultKoinOwner {
    koin.get<GetVaultSession>()()
        .toIO()
        .effectMap { session ->
            val a = session as? MasterSession.Key
                ?: return@effectMap io(false)

            val getAutofillCopyTotp = a.session.resolve { get<GetAutofillCopyTotp>() }
                ?: return@effectMap io(false)
            getAutofillCopyTotp()
                .toIO()
        }
        .flatten()
        .flatMap { autoCopy ->
            args.cipherTotpRaw
                .toOption()
                .toEither {
                    val msg = "TOTP URI is missing from the autofill arguments."
                    NullPointerException(msg)
                }
                .flatMap { url ->
                    TotpToken.parse(url)
                }
                .toIO()
                .effectMap(Dispatchers.Main) {
                    val intent = KeyVaultClipboardService.getIntent(
                        this,
                        cipherName = args.cipherName,
                        totpToken = it,
                        autoCopy = autoCopy,
                    )
                    startForegroundService(intent)
                }
        }
        .handleErrorWith {
            ioUnit()
        }
        .launchIn(koin.get<WindowCoroutineScope>())
}
