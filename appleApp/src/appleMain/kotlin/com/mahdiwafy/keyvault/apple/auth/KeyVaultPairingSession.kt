package com.mahdiwafy.keyvault.apple.auth

import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.newHeadlessStateFlowScope
import com.mahdiwafy.keyvault.apple.core.sessionKoin
import com.mahdiwafy.keyvault.apple.model.toFieldSnapshot
import com.mahdiwafy.keyvault.apple.throttleLatest
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.applink.appLinkPairStateProducer
import com.mahdiwafy.keyvault.feature.auth.keyvault.KeyVaultPairState
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingMode
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStagePhase
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.PairingStep
import com.mahdiwafy.keyvault.feature.p2psync.enroll.EnrollmentRole
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.formatPairingSas
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.toStagePhase
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.textRes
import com.mahdiwafy.keyvault.feature.auth.keyvault.pairing.truncatePairingPeerLabel
import com.mahdiwafy.keyvault.feature.localization.textResource
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import com.mahdiwafy.keyvault.feature.navigation.state.RememberStateFlowScope
import com.mahdiwafy.keyvault.platform.LeContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import org.koin.core.scope.Scope

/**
 * One pairing of two devices, of linked apps, driven by the shared Compose producer: this
 * device [scan]s the code of the other one, or shows its own; which of the two admits the
 * other one is not the user's choice. Main-confined.
 *
 * The wizard completes once the vault locks; once the devices are linked it shows so,
 * until the user closes it or pairs one more device. The device that showed the code
 * types the digits of the other one, with [setDigits]; the one that scanned it confirms
 * them with [approve].
 */
@Suppress("TooManyFunctions") // One Swift-facing action per wizard control.
class KeyVaultPairingSession internal constructor(
    private val ctx: CoreContext,
    private val scan: Boolean,
) {
    internal companion object {
        const val FIELD_CODE = "keyvault.pairing.code"

        const val FIELD_SAS = "keyvault.pairing.sas"
    }

    internal var navigationInterceptorProvider: ((Scope) -> ((NavigationIntent) -> Boolean))? = null

    private val session = DetailSession<KeyVaultPairingSnapshot, KeyVaultPairingActions>()

    fun observe(
        onChange: (KeyVaultPairingSnapshot) -> Unit,
        onClose: () -> Unit,
    ): KeyVaultCancellable = session.observe(onChange, onClose) { publish, complete ->
        val onComplete = session.gated<Unit> { complete() }
        // The enrollment coordinator lives in the vault session scope.
        observePairing(
            name = "app_link_pair",
            publish = publish,
            onComplete = onComplete,
        ) { koin ->
            appLinkPairStateProducer(
                mode = if (scan) PairingMode.SCAN_CODE else PairingMode.SHOW_CODE,
                coordinator = koin.get(),
                getAppLinkThisDevice = koin.get(),
                getPurchased = koin.get(),
                confirmationRouteFactory = koin.get(),
                confirmAccessByPassword = koin.get(),
            )
        }
    }

    fun close() = session.close()

    /** Runs the wizard of the [producer], which gets the vault session scope. */
    private fun observePairing(
        name: String,
        publish: (KeyVaultPairingSnapshot, KeyVaultPairingActions) -> Unit,
        onComplete: (Unit) -> Unit,
        producer: RememberStateFlowScope.(Scope) -> Flow<Loadable<KeyVaultPairState>>,
    ): KeyVaultCancellable = ctx.launchSessionObserver(
        onLocked = { onComplete(Unit) },
    ) { state ->
        val sessionKoin = state.sessionKoin
        val leContext = ctx.koin.get<LeContext>()
        val producerFlow = ctx.koin
            .newHeadlessStateFlowScope(
                name,
                this,
                navigationInterceptorProvider?.invoke(sessionKoin),
            )
            .producer(sessionKoin)
        // Once linked, the wizard shows it and the user closes it, as
        // on the Compose screen; it completes on its own only on lock.
        producerFlow
            .mapNotNull { it.getOrNull() }
            .throttleLatest()
            .map { input ->
                val actions = KeyVaultPairingActions(input)
                buildSnapshot(input, actions.fields, leContext) to actions
            }
            .collectOnMain { (snapshot, actions) -> publish(snapshot, actions) }
    }

    private suspend fun buildSnapshot(
        state: KeyVaultPairState,
        fieldHandlers: MutableMap<String, (String) -> Unit>,
        leContext: LeContext,
    ) = KeyVaultPairingSnapshot(
        loaded = true,
        step = state.step?.toSnapshot(fieldHandlers, leContext),
        stage = state.step.toStagePhase().toStage(),
        pairingAsText = state.pairingAsText,
        premiumRequired = state.premiumRequired,
        canAddAnother = state.onAddAnother != null,
    )

    private suspend fun PairingStep.toSnapshot(
        fieldHandlers: MutableMap<String, (String) -> Unit>,
        leContext: LeContext,
    ): KeyVaultPairingStepSnapshot = when (this) {
        PairingStep.Starting -> KeyVaultPairingStepSnapshot.Starting
        is PairingStep.ShowCode -> KeyVaultPairingStepSnapshot.ShowCode(
            code = code,
            expiresAtMs = expiresAt.toEpochMilliseconds(),
            expired = expired,
            // What went wrong, as the passkey screens say it.
            errorText = message ?: error?.let { textResource(it.textRes, leContext) },
        )

        is PairingStep.Scan -> KeyVaultPairingStepSnapshot.Scan(
            code = code.toFieldSnapshot(fieldHandlers, id = FIELD_CODE),
            canSubmit = onSubmit != null,
        )

        PairingStep.Connecting -> KeyVaultPairingStepSnapshot.Connecting
        is PairingStep.EnterSas -> KeyVaultPairingStepSnapshot.EnterSas(
            peerLabel = truncatePairingPeerLabel(peerLabel),
            digits = digits.toFieldSnapshot(fieldHandlers, id = FIELD_SAS),
            canSubmit = onSubmit != null,
            isJoiner = role == EnrollmentRole.JOINER,
        )

        is PairingStep.Verify -> KeyVaultPairingStepSnapshot.Verify(
            sasFormatted = formatPairingSas(sas),
            peerLabel = truncatePairingPeerLabel(peerLabel),
            canApprove = onApprove != null,
            isJoiner = role == EnrollmentRole.JOINER,
            confirmed = confirmed,
            entered = entered,
        )

        PairingStep.Transferring -> KeyVaultPairingStepSnapshot.Transferring
        is PairingStep.Done -> KeyVaultPairingStepSnapshot.Done(
            peerLabel = peerLabel?.let(::truncatePairingPeerLabel),
        )

        is PairingStep.Failed -> KeyVaultPairingStepSnapshot.Failed(
            errorText = message ?: textResource(error.textRes, leContext),
            canRetry = onRetry != null,
        )
    }

    /** The wizard's callbacks, published atomically with the snapshot built from the same state. */
    private class KeyVaultPairingActions(
        val state: KeyVaultPairState,
    ) {
        val fields = LinkedHashMap<String, (String) -> Unit>()

        val step: PairingStep? get() = state.step
    }

    private fun setField(id: String, text: String) = session.withActions { it.fields[id]?.invoke(text) }

    private inline fun <reified T : PairingStep> withStep(crossinline block: (T) -> Unit) =
        session.withActions { actions -> (actions.step as? T)?.let { block(it) } }

    /** Types the code of the other device. */
    fun setCode(text: String) = setField(FIELD_CODE, text)

    /** Hands over the typed code. */
    fun submitCode() = withStep<PairingStep.Scan> { it.onSubmit?.invoke() }

    /** Hands over a code that the camera or an image produced; a wrong one shows an error instead. */
    fun submitScannedCode(text: String) = withStep<PairingStep.Scan> { it.onCode(text) }

    /** Shows a new code once the shown one can no longer be used. Swift: `doNewCode()`. */
    fun newCode() = withStep<PairingStep.ShowCode> { it.onNewCode?.invoke() }

    /** Copies the shown code, concealed. Swift: `doCopyCode()`. */
    fun copyCode() = withStep<PairingStep.ShowCode> { it.onCopy() }

    /** Types the digits the other device shows; six of them are checked at once. */
    fun setDigits(text: String) = setField(FIELD_SAS, text)

    /** Checks the typed digits. */
    fun submitDigits() = withStep<PairingStep.EnterSas> { it.onSubmit?.invoke() }

    /** The scanner's user saw the same digits on both devices. */
    fun approve() = withStep<PairingStep.Verify> { it.onApprove?.invoke() }

    /** The digits differ, or the user does not want the pairing. */
    fun reject() = session.withActions { actions ->
        when (val step = actions.step) {
            is PairingStep.Verify -> step.onReject()
            is PairingStep.EnterSas -> step.onCancel()
            else -> Unit
        }
    }

    fun retry() = withStep<PairingStep.Failed> { it.onRetry?.invoke() }

    /** Pairs one more device, in the same way, once the devices are linked. */
    fun addAnother() = session.withActions { it.state.onAddAnother?.invoke() }
}

private fun PairingStagePhase.toStage(): KeyVaultPairingSnapshot.Stage = when (this) {
    PairingStagePhase.IDLE -> KeyVaultPairingSnapshot.Stage.IDLE
    PairingStagePhase.STARTING -> KeyVaultPairingSnapshot.Stage.STARTING
    PairingStagePhase.SHOW_CODE -> KeyVaultPairingSnapshot.Stage.SHOW_CODE
    PairingStagePhase.SCAN -> KeyVaultPairingSnapshot.Stage.SCAN
    PairingStagePhase.CONNECTING -> KeyVaultPairingSnapshot.Stage.CONNECTING
    PairingStagePhase.VERIFY -> KeyVaultPairingSnapshot.Stage.VERIFY
    PairingStagePhase.TRANSFERRING -> KeyVaultPairingSnapshot.Stage.TRANSFERRING
    PairingStagePhase.DONE -> KeyVaultPairingSnapshot.Stage.DONE
    PairingStagePhase.FAILED -> KeyVaultPairingSnapshot.Stage.FAILED
}
