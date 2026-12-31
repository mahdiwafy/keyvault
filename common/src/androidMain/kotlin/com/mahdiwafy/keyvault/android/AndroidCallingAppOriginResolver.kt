package com.mahdiwafy.keyvault.android

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.credentials.provider.CallingAppInfo
import com.mahdiwafy.keyvault.android.util.AndroidPackageSigningCertificates
import com.mahdiwafy.keyvault.android.util.toAndroidPackageSigningCertificates
import com.mahdiwafy.keyvault.common.exception.credential.CallingAppNotPrivilegedException
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.model.AddPrivilegedAppRequest
import com.mahdiwafy.keyvault.common.model.DPrivilegedApp
import com.mahdiwafy.keyvault.common.service.crypto.CryptoGenerator
import com.mahdiwafy.keyvault.common.service.gpmprivapps.PrivilegedAppsService
import com.mahdiwafy.keyvault.common.util.toColonHex
import com.mahdiwafy.keyvault.util.webauthn.PasskeyBase64
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

/**
 * The certificates [CallingAppInfo.getOrigin] matches a privileged app by: all signers
 * of a multi-signer app, otherwise the original one. The current one differs after
 * a key rotation, or with a hybrid signature on Android 17+.
 */
internal val AndroidPackageSigningCertificates.privilegedAppCertificates: List<ByteArray>
    get() = if (hasMultipleSigners) current else history.take(1)

internal class AndroidCallingAppOriginResolver(
    private val cryptoService: CryptoGenerator,
    private val privilegedAppsService: PrivilegedAppsService,
) {
    @RequiresApi(Build.VERSION_CODES.P)
    fun privilegedRequest(
        appInfo: CallingAppInfo,
    ): AddPrivilegedAppRequest {
        val certFingerprints = appInfo.signingInfo
            .toAndroidPackageSigningCertificates()
            .privilegedAppCertificates
            .map { cert -> cryptoService.hashSha256(cert).toColonHex() }
        return AddPrivilegedAppRequest(
            packageName = appInfo.packageName,
            certFingerprintsSha256 = certFingerprints,
        )
    }

    @RequiresApi(Build.VERSION_CODES.P)
    suspend fun origin(
        appInfo: CallingAppInfo,
        privilegedApps: List<DPrivilegedApp>,
    ): String {
        val origin = kotlin.runCatching {
            getPrivilegedOrigin(
                appInfo = appInfo,
                privilegedApps = privilegedApps,
            )
        }
            .getOrElse { e ->
                if (!appInfo.isOriginPopulated()) {
                    throw e
                }
                throw CallingAppNotPrivilegedException()
            }
            ?: getAppOrigin(appInfo)
        return origin
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private fun getAppOrigin(
        appInfo: CallingAppInfo,
    ): String {
        val signatureBytes = appInfo.signingInfo.apkContentsSigners[0].toByteArray()

        val certFactory = CertificateFactory.getInstance("X509")
        val cert = signatureBytes
            .inputStream()
            .use {
                certFactory.generateCertificate(it) as X509Certificate
            }

        val certHash = cryptoService.hashSha256(cert.encoded)
        val certB64 = PasskeyBase64.encodeToString(certHash)
        return "android:apk-key-hash:$certB64"
    }

    private suspend fun getPrivilegedOrigin(
        appInfo: CallingAppInfo,
        privilegedApps: List<DPrivilegedApp>,
    ): String? {
        val privilegedAllowlist = privilegedAppsService.stringify(privilegedApps)
            .bind()
        return appInfo.getOrigin(privilegedAllowlist)
    }
}
