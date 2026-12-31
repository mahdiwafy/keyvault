package com.mahdiwafy.keyvault.provider.bitwarden.usecase

import com.mahdiwafy.keyvault.common.io.IO
import com.mahdiwafy.keyvault.common.io.bind
import com.mahdiwafy.keyvault.common.io.ioEffect
import com.mahdiwafy.keyvault.common.model.AddPrivilegedAppRequest
import com.mahdiwafy.keyvault.common.model.DPrivilegedApp
import com.mahdiwafy.keyvault.common.service.gpmprivapps.UserPrivilegedAppRepository
import com.mahdiwafy.keyvault.common.usecase.AddPrivilegedApp
import kotlin.time.Clock

/**
 * @author Wafy
 */
class AddPrivilegedAppImpl(
    private val userPrivilegedAppRepository: UserPrivilegedAppRepository,
) : AddPrivilegedApp {
    companion object {
        private const val TAG = "AddPrivilegedApp"
    }

    override fun invoke(
        request: AddPrivilegedAppRequest,
    ): IO<Boolean> = ioEffect {
        val now = Clock.System.now()
        val userApps = userPrivilegedAppRepository.getSnapshot()
            .bind()
        request.missingCertFingerprints(userApps)
            .forEach { certFingerprint ->
                val model = DPrivilegedApp(
                    name = null,
                    packageName = request.packageName,
                    certFingerprintSha256 = certFingerprint,
                    createdDate = now,
                    source = DPrivilegedApp.Source.USER,
                )
                userPrivilegedAppRepository.put(model)
                    .bind()
            }
        true
    }
}
