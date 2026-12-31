package com.mahdiwafy.keyvault.apple.onboarding

import com.mahdiwafy.keyvault.common.io.launchIn
import com.mahdiwafy.keyvault.common.usecase.GetOnboardingLastVisitInstant
import com.mahdiwafy.keyvault.common.usecase.PutOnboardingLastVisitInstant
import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.time.Clock

/**
 * Mirrors the Compose `OnboardingBanner` / `OnboardingScreen` pair: the banner is shown while the stored
 * last-visit instant is `null`, and visiting / dismissing it stamps the current instant so it never shows again.
 *
 * The feature content is static localized text, so Swift renders it from the shared string catalog; only the
 * "has onboarded" flag and the mark-as-done action cross here.
 */
internal class OnboardingController(
    private val ctx: CoreContext,
) {
    private val getInstant: GetOnboardingLastVisitInstant by lazy { ctx.koin.get() }
    private val putInstant: PutOnboardingLastVisitInstant by lazy { ctx.koin.get() }

    fun observeOnboarding(
        onChange: (Boolean) -> Unit,
    ): KeyVaultCancellable {
        val job = ctx.scope.launch {
            getInstant()
                .map { it != null }
                .collect { hasOnboarded ->
                    onChange(hasOnboarded)
                }
        }
        return KeyVaultCancellable(job)
    }

    /** Mirrors the Compose `OnboardingScreen` `LaunchedEffect`. */
    fun markOnboarded() {
        putInstant(Clock.System.now()).launchIn(ctx.scope)
    }
}
