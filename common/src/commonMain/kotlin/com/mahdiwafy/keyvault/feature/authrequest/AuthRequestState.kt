package com.mahdiwafy.keyvault.feature.authrequest

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.common.model.Loadable
import kotlinx.collections.immutable.ImmutableList

/**
 * The state of the access request screens: the pending requests
 * of an account and the details of one request.
 */
@Immutable
data class AuthRequestState(
    val items: Loadable<ImmutableList<AuthRequestItem>> = Loadable.Loading,
    /** Whether a reload asked by [onReload] is running. */
    val reloading: Boolean = false,
    /** Loads the requests from the server again. */
    val onReload: (() -> Unit)? = null,
)
