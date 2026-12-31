package com.mahdiwafy.keyvault.feature.auth.nativeaccount.people

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mahdiwafy.keyvault.common.model.Loadable
import com.mahdiwafy.keyvault.common.model.getOrNull
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatDropdownSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.FlatItemSimpleExpressive
import com.mahdiwafy.keyvault.feature.home.vault.component.Section
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDeviceBadge
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesInfoSection
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesList
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesPairCard
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultDevicesState
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.KeyVaultStatusDot
import com.mahdiwafy.keyvault.feature.keyvaultsync.devices.color
import com.mahdiwafy.keyvault.feature.navigation.NavigationIcon
import com.mahdiwafy.keyvault.res.Res
import com.mahdiwafy.keyvault.res.account_shared_vault
import com.mahdiwafy.keyvault.res.native_device_cut_title
import com.mahdiwafy.keyvault.res.native_pair_invite_title
import com.mahdiwafy.keyvault.res.native_pair_invited_title
import com.mahdiwafy.keyvault.res.native_people_how_cut_text
import com.mahdiwafy.keyvault.res.native_people_how_remove_text
import com.mahdiwafy.keyvault.res.native_people_how_remove_title
import com.mahdiwafy.keyvault.res.native_people_invite_text
import com.mahdiwafy.keyvault.res.native_people_removed_section_title
import com.mahdiwafy.keyvault.res.native_people_title
import com.mahdiwafy.keyvault.ui.FlatSimpleNote
import com.mahdiwafy.keyvault.ui.ScaffoldLazyColumn
import com.mahdiwafy.keyvault.ui.skeleton.SkeletonItem
import com.mahdiwafy.keyvault.ui.theme.Dimens
import com.mahdiwafy.keyvault.ui.time.SharedRelativeTimeClock
import com.mahdiwafy.keyvault.ui.toolbar.LargeToolbar
import com.mahdiwafy.keyvault.ui.toolbar.util.ToolbarBehavior
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun NativeAccountPeopleScreen(accountId: String) {
    val loadableState = produceNativeAccountPeopleScreenState(
        accountId = accountId,
    )
    SharedRelativeTimeClock {
        NativeAccountPeopleContent(loadableState)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun NativeAccountPeopleContent(loadableState: Loadable<NativeAccountPeopleState>) {
    val scrollBehavior = ToolbarBehavior.behavior()
    ScaffoldLazyColumn(
        modifier = Modifier
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        expressive = true,
        topAppBarScrollBehavior = scrollBehavior,
        topBar = {
            LargeToolbar(
                title = {
                    Text(
                        text = stringResource(Res.string.native_people_title),
                    )
                },
                navigationIcon = {
                    NavigationIcon()
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        val state = loadableState.getOrNull()
        if (state == null) {
            items(2) { SkeletonItem() }
        } else {
            nativeAccountPeopleBody(state)
        }
    }
}

private fun LazyListScope.nativeAccountPeopleBody(state: NativeAccountPeopleState) {
    item("header") {
        Column {
            NativeAccountPeopleTop(state)
            state.notes.forEach { note ->
                FlatSimpleNote(note = note)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
    nativePeopleBlocks(state.people, active = true)
    val onInvite = state.onInvite
    if (state.hasGuests && onInvite != null) {
        item("invite") {
            Column {
                Section(divider = false)
                NativePeopleInviteItem(onClick = onInvite.takeUnless { state.busy })
            }
        }
    }
    if (state.removed.isNotEmpty()) {
        item("removed") {
            Section(text = stringResource(Res.string.native_people_removed_section_title))
        }
        nativePeopleBlocks(state.removed, active = false)
    }
    item("info") { KeyVaultDevicesInfoSection(notes = nativePeopleInfo) }
}

/** Alone: how to invite a person, where this device can. Otherwise how many of the guests' devices are connected. */
@Composable
private fun NativeAccountPeopleTop(state: NativeAccountPeopleState) {
    if (state.hasGuests) {
        state.header?.let { NativePeopleHeader(it) }
    } else if (state.onInvite != null) {
        NativePeopleInviteCard(
            onClick = state.onInvite.takeUnless { state.busy },
        )
    }
}

@Composable
private fun NativePeopleHeader(header: KeyVaultDevicesState.Header) {
    val title = header.upToDateText ?: return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.textHorizontalPadding)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        KeyVaultStatusDot(color = header.health.color())
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

/**
 * Invites a person: this device shows the code, and the person's device reads it as an account
 * they were invited to. Not shown where this device cannot invite one.
 */
@Composable
private fun NativePeopleInviteCard(onClick: (() -> Unit)?) {
    KeyVaultDevicesPairCard(
        modifier = Modifier.padding(horizontal = Dimens.horizontalPadding),
        icon = Icons.Outlined.PersonAdd,
        title = stringResource(Res.string.native_pair_invite_title),
        text = stringResource(
            Res.string.native_people_invite_text,
            // An invited person joins as a guest of a shared vault.
            stringResource(Res.string.account_shared_vault),
            stringResource(Res.string.native_pair_invited_title),
        ),
        onClick = onClick,
    )
    Spacer(Modifier.height(8.dp))
}

/** A block for each person: their row first, then their devices, as one group. */
private fun LazyListScope.nativePeopleBlocks(
    people: List<NativeAccountPeopleState.Person>,
    active: Boolean,
) {
    itemsIndexed(people, key = { _, person -> person.id }) { index, person ->
        Column {
            if (index > 0) Section(divider = false)
            KeyVaultDevicesList(
                devices = person.devices,
                leading = {
                    NativePersonItem(person = person, active = active)
                },
            )
        }
    }
}

/** A person: their avatar, name and badge, what they may read, and the host's menu of them. */
@Composable
private fun NativePersonItem(
    person: NativeAccountPeopleState.Person,
    active: Boolean,
) {
    FlatDropdownSimpleExpressive(
        elevation = 1.dp,
        leading = {
            NativePersonAvatarIcon(
                initials = person.initials,
                accentSeed = person.accentSeed,
                active = active,
            )
        },
        title = {
            NativePersonTitle(
                person = person,
            )
        },
        text = person.text?.let { text ->
            // composable
            {
                Text(
                    text = text,
                )
            }
        },
        trailing = if (person.dropdown.isNotEmpty()) {
            { Icon(Icons.Filled.MoreVert, contentDescription = null) }
        } else {
            null
        },
        dropdown = person.dropdown,
        // A person with nothing to do still reads as one; a removed person does not.
        enabled = active,
    )
}

@Composable
private fun NativePersonTitle(person: NativeAccountPeopleState.Person) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier
                .semantics { heading() },
            text = person.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
        val badge = person.badge
        if (badge != null) {
            KeyVaultDeviceBadge(
                text = badge,
            )
        }
    }
}

/** Invites a person: asks for their name, then shows a code. Off without [onClick]. */
@Composable
private fun NativePeopleInviteItem(onClick: (() -> Unit)?) {
    FlatItemSimpleExpressive(
        elevation = 1.dp,
        leading = {
            Icon(
                imageVector = Icons.Outlined.PersonAdd,
                contentDescription = null,
            )
        },
        title = {
            Text(
                text = stringResource(Res.string.native_pair_invite_title),
            )
        },
        onClick = onClick,
    )
}

/** How taking access back works, a title and a text each. */
private val nativePeopleInfo: List<Pair<StringResource, StringResource>>
    get() = listOf(
        Res.string.native_people_how_remove_title to Res.string.native_people_how_remove_text,
        Res.string.native_device_cut_title to Res.string.native_people_how_cut_text,
    )
