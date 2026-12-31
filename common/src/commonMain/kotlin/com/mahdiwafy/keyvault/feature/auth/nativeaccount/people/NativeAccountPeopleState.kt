package com.mahdiwafy.keyvault.feature.auth.nativeaccount.people

import androidx.compose.runtime.Immutable
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.ui.ContextItem
import com.mahdiwafy.keyvault.ui.SimpleNote
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/**
 * The people of a native account, for its host, each with their devices in the shapes of the
 * linked devices screen's kit. Empty where this device is not an active device of the host of a
 * shareable account.
 */
@Immutable
data class NativeAccountPeopleState(
    /** How many of the guests' active devices are connected now; `null` where they have none. */
    val header: KeyVaultDevicesState.Header?,
    /** This device's person first, then the active guests by name, then by id. */
    val people: ImmutableList<Person>,
    /** The people removed from the account, by name, then by id: read-only. */
    val removed: ImmutableList<Person>,
    /** Why this device changes nothing: its version of the app is too old. */
    val notes: ImmutableList<SimpleNote>,
    /** Asks for a name, and opens the pairing that invites a person; `null` where it cannot. */
    val onInvite: (() -> Unit)?,
    /** A change is under way: no other starts until it ends. */
    val busy: Boolean,
) {
    /** The account has an active person other than this device's. */
    val hasGuests: Boolean get() = people.size > 1

    @Immutable
    data class Person(
        val id: String,
        val name: String,
        val initials: String,
        /** What the accent of the avatar is drawn from. */
        val accentSeed: String,
        /** For example "You" or "Removed", or that the person's removal waits for a sync; `null` for none. */
        val badge: String?,
        /** What the person may read, a line each; or that they may read nothing. */
        val text: String?,
        /** Rename, manage access and remove the person, as permitted. */
        val dropdown: ImmutableList<ContextItem>,
        /** The active devices first, then the removed ones; each by name, then by id. */
        val devices: ImmutableList<KeyVaultDevicesState.Device>,
    )

    companion object {
        /** Nothing to show: this device does not host the account. */
        val Empty = NativeAccountPeopleState(
            header = null,
            people = persistentListOf(),
            removed = persistentListOf(),
            notes = persistentListOf(),
            onInvite = null,
            busy = false,
        )
    }
}
