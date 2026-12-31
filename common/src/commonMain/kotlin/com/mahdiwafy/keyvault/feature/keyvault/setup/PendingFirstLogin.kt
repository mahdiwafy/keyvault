package com.mahdiwafy.keyvault.feature.keyvault.setup

import com.mahdiwafy.keyvault.feature.auth.bitwarden.BitwardenLoginRoute

/**
 * Holds the Bitwarden/Vaultwarden sign-in entered on the first-run login form
 * until the local vault exists and the main screen can open the login flow.
 * The local vault is created transparently with the same master password,
 * so the user only ever sees one sign-in form.
 */
object PendingFirstLogin {
    private var args: BitwardenLoginRoute.Args? = null

    fun stash(args: BitwardenLoginRoute.Args) {
        this.args = args
    }

    fun consume(): BitwardenLoginRoute.Args? {
        val current = args
        args = null
        return current
    }

    fun clear() {
        args = null
    }
}
