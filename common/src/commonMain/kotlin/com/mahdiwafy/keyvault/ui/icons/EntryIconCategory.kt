package com.mahdiwafy.keyvault.ui.icons

import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import com.mahdiwafy.keyvault.res.*
import org.jetbrains.compose.resources.StringResource

/** Presentation order only. KeePass IDs stay in their original order, with Key reserved for Automatic. */
enum class EntryIconCategory(
    val label: StringResource,
    val icons: List<VaultEntryIcon>,
) {
    Accounts(
        Res.string.entry_icon_category_accounts,
        listOf(
            VaultEntryIcon.UserKey, VaultEntryIcon.Identity, VaultEntryIcon.PaperReady, VaultEntryIcon.MultiKeys,
            VaultEntryIcon.PaperLocked, VaultEntryIcon.LockOpen, VaultEntryIcon.Certificate, VaultEntryIcon.TerminalEncrypted,
        ),
    ),
    Internet(
        Res.string.entry_icon_category_internet,
        listOf(
            VaultEntryIcon.World, VaultEntryIcon.WorldStar, VaultEntryIcon.Wiki, VaultEntryIcon.UserCommunication,
            VaultEntryIcon.Email, VaultEntryIcon.EmailBox, VaultEntryIcon.EmailSearch, VaultEntryIcon.IRCommunication,
            VaultEntryIcon.WorldSocket, VaultEntryIcon.NetworkServer,
        ),
    ),
    Devices(
        Res.string.entry_icon_category_devices,
        listOf(
            VaultEntryIcon.WorldComputer, VaultEntryIcon.Monitor, VaultEntryIcon.Screen, VaultEntryIcon.BlackBerry,
            VaultEntryIcon.Digicam, VaultEntryIcon.Scanner, VaultEntryIcon.Printer, VaultEntryIcon.Drive,
            VaultEntryIcon.Disk, VaultEntryIcon.CDRom, VaultEntryIcon.Memory, VaultEntryIcon.DriveWindows,
            VaultEntryIcon.Apple, VaultEntryIcon.Tux, VaultEntryIcon.Console, VaultEntryIcon.ProgramIcons,
            VaultEntryIcon.Settings, VaultEntryIcon.Configuration, VaultEntryIcon.Tool, VaultEntryIcon.Parts,
        ),
    ),
    Files(
        Res.string.entry_icon_category_files,
        listOf(
            VaultEntryIcon.Folder, VaultEntryIcon.FolderOpen, VaultEntryIcon.MarkedDirectory, VaultEntryIcon.FolderPackage,
            VaultEntryIcon.Archive, VaultEntryIcon.Package, VaultEntryIcon.TrashBin, VaultEntryIcon.Notepad,
            VaultEntryIcon.Note, VaultEntryIcon.PaperNew, VaultEntryIcon.ClipboardReady, VaultEntryIcon.List,
            VaultEntryIcon.Book, VaultEntryIcon.Pen, VaultEntryIcon.Feather, VaultEntryIcon.Thumbnail,
        ),
    ),
    Other(
        Res.string.entry_icon_category_other,
        listOf(
            VaultEntryIcon.Home, VaultEntryIcon.HomeBanking, VaultEntryIcon.Money, VaultEntryIcon.Star,
            VaultEntryIcon.PaperFlag, VaultEntryIcon.Checked, VaultEntryIcon.Info, VaultEntryIcon.PaperQ,
            VaultEntryIcon.Warning, VaultEntryIcon.Energy, VaultEntryIcon.EnergyCareful, VaultEntryIcon.Clock,
            VaultEntryIcon.Expired, VaultEntryIcon.Run,
        ),
    ),
}
