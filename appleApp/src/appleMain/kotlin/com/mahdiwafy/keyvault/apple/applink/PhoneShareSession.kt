package com.mahdiwafy.keyvault.apple.applink

import com.mahdiwafy.keyvault.apple.core.CoreContext
import com.mahdiwafy.keyvault.apple.core.DetailSession
import com.mahdiwafy.keyvault.apple.core.KeyVaultCancellable
import com.mahdiwafy.keyvault.apple.core.collectOnMain
import com.mahdiwafy.keyvault.apple.core.sessionKoin
import com.mahdiwafy.keyvault.common.service.browser.PhoneReview
import com.mahdiwafy.keyvault.common.service.browser.PhoneShare
import com.mahdiwafy.keyvault.common.service.browser.PhoneShareState
import com.mahdiwafy.keyvault.common.service.browser.phoneShare
import com.mahdiwafy.keyvault.feature.home.vault.screen.showAccessDialog
import com.mahdiwafy.keyvault.feature.navigation.NavigationIntent
import org.koin.core.scope.Scope

class PhoneShareLogin(
    val id: String,
    val title: String,
    val accountId: String,
    val account: String,
    val matches: Boolean,
    val suggested: Boolean,
)

class PhoneShareSnapshot internal constructor(
    state: PhoneShareState,
    val request: Int,
) {
    val stage = state.stage.name
    val seconds = state.seconds
    val digits = state.digits.orEmpty()
    val origin = state.review?.origin.orEmpty()
    val url = state.review?.url
    val username = state.review?.username == true
    val password = state.review?.password == true
    val grantMinutes = state.review?.grantMinutes ?: 0
    val canExtend = state.review?.canExtend == true
    val logins = state.review?.logins.orEmpty().mapIndexed { index, login ->
        PhoneShareLogin(
            id = index.toString(),
            title = login.title,
            accountId = login.accountId,
            account = login.account,
            matches = login.matches,
            suggested = login.suggested,
        )
    }
}

/** Only the review currently shown can be answered. */
class PhoneShareSession internal constructor(
    private val context: CoreContext,
    private val interceptor: (Scope) -> (NavigationIntent) -> Boolean,
) {
    private class Actions(
        val owner: PhoneShare,
        val state: PhoneShareState,
        val request: Int,
    )

    private val session = DetailSession<PhoneShareSnapshot, Actions>()

    fun observe(
        onChange: (PhoneShareSnapshot) -> Unit,
        onClose: () -> Unit,
    ): KeyVaultCancellable = session.observe(onChange, onClose) { publish, finish ->
        context.launchSessionObserver(onLocked = finish) { vault ->
            val owner = vault.sessionKoin.phoneShare(this)
            var request = 0
            var review: PhoneReview? = null
            owner.state.collectOnMain { state ->
                if (review !== state.review) {
                    review = state.review
                    request++
                }
                publish(PhoneShareSnapshot(state, request), Actions(owner, state, request))
                state.unlock?.showAccessDialog { interceptor(vault.sessionKoin)(it) }
            }
        }
    }

    fun scan(value: String) = session.withActions { it.owner.scan(value) }

    fun confirm() = session.withActions { it.state.confirm?.invoke() }

    fun decide(
        request: Int,
        login: String?,
        selection: List<String>,
    ) = session.withActions { actions ->
        val review = actions.state.review ?: return@withActions
        if (actions.request != request) return@withActions
        val selected = login?.toIntOrNull()?.let(review.logins::getOrNull)
        val items = selection.map { review.logins[it.toInt()] }
        review.decide(selected, items)
    }

    fun end() = session.withActions { it.owner.end() }

    fun close() = session.close()
}
