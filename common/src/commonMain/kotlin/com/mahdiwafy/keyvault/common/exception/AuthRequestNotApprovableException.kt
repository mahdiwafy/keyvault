package com.mahdiwafy.keyvault.common.exception

import com.mahdiwafy.keyvault.common.model.DAuthRequest
import com.mahdiwafy.keyvault.feature.localization.TextHolder
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.auth_request_changed_note
import com.mahdiwafy.keyvault.res.auth_request_closed_note
import com.mahdiwafy.keyvault.res.auth_request_expired_note
import com.mahdiwafy.keyvault.res.auth_request_superseded_note
import org.jetbrains.compose.resources.StringResource

/**
 * The server state of an access request no longer allows approving
 * the request the user was shown.
 */
class AuthRequestNotApprovableException(
    val status: DAuthRequest.Status,
) : IllegalStateException("The access request can not be approved: $status."), Readable {
    override val title: TextHolder
        get() = TextHolder.Res(status.noteRes ?: Res.string.auth_request_changed_note)
}

/** Why a request of this status can not be answered; `null` while it can. */
val DAuthRequest.Status.noteRes: StringResource?
    get() = when (this) {
        DAuthRequest.Status.PENDING -> null
        DAuthRequest.Status.EXPIRED -> Res.string.auth_request_expired_note
        // The key of the request is not the one the user saw.
        DAuthRequest.Status.CHANGED -> Res.string.auth_request_changed_note
        DAuthRequest.Status.SUPERSEDED -> Res.string.auth_request_superseded_note
        DAuthRequest.Status.CLOSED -> Res.string.auth_request_closed_note
    }
