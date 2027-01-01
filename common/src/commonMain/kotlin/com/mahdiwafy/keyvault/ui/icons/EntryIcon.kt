package com.mahdiwafy.keyvault.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsRun
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.automirrored.outlined.ManageSearch
import androidx.compose.material.icons.automirrored.outlined.Note
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Album
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DesktopMac
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.EnhancedEncryption
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.FolderSpecial
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.MarkunreadMailbox
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Monitor
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Scanner
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Window
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.core.store.bitwarden.VaultEntryIcon
import com.mahdiwafy.keyvault.res.*
import compose.icons.FeatherIcons
import compose.icons.feathericons.Feather
import org.jetbrains.compose.resources.StringResource

/** The default VaultEntryIcon.Key means automatic icon selection in KeyVault. */
class EntryIcon(
    val label: StringResource,
    val symbol: String,
    val vector: () -> ImageVector,
)

fun VaultEntryIcon.presentation(): EntryIcon = entryIcons.getValue(this)

// Keep the two renderers and their accessible label together. Resolve vectors only on demand.
private val entryIcons = VaultEntryIcon.entries.associateWith { icon ->
    when (icon) {
        VaultEntryIcon.Key -> EntryIcon(Res.string.entry_icon_automatic, "wand.and.stars") { Icons.Outlined.AutoAwesome }
        VaultEntryIcon.World -> EntryIcon(Res.string.entry_icon_world, "globe") { Icons.Outlined.Language }
        VaultEntryIcon.Warning ->
            VaultEntryIcon(Res.string.entry_icon_warning, "exclamationmark.triangle") { Icons.Outlined.Warning }
        VaultEntryIcon.NetworkServer ->
            VaultEntryIcon(Res.string.entry_icon_network_server, "server.rack") { Icons.Outlined.Dns }
        VaultEntryIcon.MarkedDirectory ->
            VaultEntryIcon(Res.string.entry_icon_marked_directory, "folder.badge.plus") { Icons.Outlined.FolderSpecial }
        VaultEntryIcon.UserCommunication ->
            VaultEntryIcon(Res.string.entry_icon_user_communication, "bubble.left.and.bubble.right") { Icons.Outlined.Forum }
        VaultEntryIcon.Parts -> EntryIcon(Res.string.entry_icon_parts, "puzzlepiece") { Icons.Outlined.Extension }
        VaultEntryIcon.Notepad -> EntryIcon(Res.string.entry_icon_notepad, "doc.text") { Icons.Outlined.Description }
        VaultEntryIcon.WorldSocket -> EntryIcon(Res.string.entry_icon_world_socket, "network") { Icons.Outlined.Hub }
        VaultEntryIcon.Identity ->
            VaultEntryIcon(Res.string.entry_icon_identity, "person.text.rectangle") { Icons.Outlined.Badge }
        VaultEntryIcon.PaperReady ->
            VaultEntryIcon(Res.string.entry_icon_paper_ready, "book.closed") { Icons.Outlined.Contacts }
        VaultEntryIcon.Digicam -> EntryIcon(Res.string.entry_icon_digicam, "camera") { Icons.Outlined.PhotoCamera }
        VaultEntryIcon.IRCommunication -> EntryIcon(Res.string.entry_icon_ircommunication, "wifi") { Icons.Outlined.Wifi }
        VaultEntryIcon.MultiKeys -> EntryIcon(Res.string.entry_icon_multi_keys, "key") { Icons.Outlined.VpnKey }
        VaultEntryIcon.Energy -> EntryIcon(Res.string.entry_icon_energy, "bolt") { Icons.Outlined.Bolt }
        VaultEntryIcon.Scanner -> EntryIcon(Res.string.entry_icon_scanner, "scanner") { Icons.Outlined.Scanner }
        VaultEntryIcon.WorldStar -> EntryIcon(Res.string.entry_icon_world_star, "bookmark") { Icons.Outlined.Bookmark }
        VaultEntryIcon.CDRom -> EntryIcon(Res.string.entry_icon_cdrom, "opticaldisc") { Icons.Outlined.Album }
        VaultEntryIcon.Monitor -> EntryIcon(Res.string.entry_icon_monitor, "display") { Icons.Outlined.Monitor }
        VaultEntryIcon.Email -> EntryIcon(Res.string.entry_icon_email, "envelope") { Icons.Outlined.Email }
        VaultEntryIcon.Configuration ->
            VaultEntryIcon(Res.string.entry_icon_configuration, "slider.horizontal.3") { Icons.Outlined.Tune }
        VaultEntryIcon.ClipboardReady ->
            VaultEntryIcon(Res.string.entry_icon_clipboard_ready, "checkmark.rectangle") {
                Icons.Outlined.AssignmentTurnedIn
            }
        VaultEntryIcon.PaperNew ->
            VaultEntryIcon(Res.string.entry_icon_paper_new, "doc.badge.plus") { Icons.AutoMirrored.Outlined.NoteAdd }
        VaultEntryIcon.Screen -> EntryIcon(Res.string.entry_icon_screen, "desktopcomputer") { Icons.Outlined.DesktopMac }
        VaultEntryIcon.EnergyCareful ->
            VaultEntryIcon(Res.string.entry_icon_energy_careful, "bolt.trianglebadge.exclamationmark") {
                Icons.Outlined.ElectricBolt
            }
        VaultEntryIcon.EmailBox ->
            VaultEntryIcon(Res.string.entry_icon_email_box, "tray.full") { Icons.Outlined.MarkunreadMailbox }
        VaultEntryIcon.Disk -> EntryIcon(Res.string.entry_icon_disk, "internaldrive") { Icons.Outlined.Save }
        VaultEntryIcon.Drive -> EntryIcon(Res.string.entry_icon_drive, "externaldrive") { Icons.Outlined.Storage }
        VaultEntryIcon.PaperQ -> EntryIcon(Res.string.entry_icon_paper_q, "questionmark.folder") { Icons.Outlined.Quiz }
        VaultEntryIcon.TerminalEncrypted ->
            VaultEntryIcon(Res.string.entry_icon_terminal_encrypted, "lock.shield") { Icons.Outlined.EnhancedEncryption }
        VaultEntryIcon.Console -> EntryIcon(Res.string.entry_icon_console, "terminal") { Icons.Outlined.Terminal }
        VaultEntryIcon.Printer -> EntryIcon(Res.string.entry_icon_printer, "printer") { Icons.Outlined.Print }
        VaultEntryIcon.ProgramIcons ->
            VaultEntryIcon(Res.string.entry_icon_program_icons, "square.grid.3x3") { Icons.Outlined.Apps }
        VaultEntryIcon.Run ->
            VaultEntryIcon(Res.string.entry_icon_run, "figure.run") { Icons.AutoMirrored.Outlined.DirectionsRun }
        VaultEntryIcon.Settings -> EntryIcon(Res.string.entry_icon_settings, "gearshape") { Icons.Outlined.Settings }
        VaultEntryIcon.WorldComputer ->
            VaultEntryIcon(Res.string.entry_icon_world_computer, "laptopcomputer") { Icons.Outlined.Devices }
        VaultEntryIcon.Archive -> EntryIcon(Res.string.entry_icon_archive, "archivebox") { Icons.Outlined.Archive }
        VaultEntryIcon.HomeBanking ->
            VaultEntryIcon(Res.string.entry_icon_home_banking, "building.columns") { Icons.Outlined.AccountBalance }
        VaultEntryIcon.DriveWindows ->
            VaultEntryIcon(Res.string.entry_icon_drive_windows, "square.split.2x2") { Icons.Outlined.Window }
        VaultEntryIcon.Clock -> EntryIcon(Res.string.entry_icon_clock, "clock") { Icons.Outlined.Schedule }
        VaultEntryIcon.EmailSearch ->
            VaultEntryIcon(Res.string.entry_icon_email_search, "envelope.badge") { Icons.AutoMirrored.Outlined.ManageSearch }
        VaultEntryIcon.PaperFlag -> EntryIcon(Res.string.entry_icon_paper_flag, "flag") { Icons.Outlined.Flag }
        VaultEntryIcon.Memory -> EntryIcon(Res.string.entry_icon_memory, "memorychip") { Icons.Outlined.Memory }
        VaultEntryIcon.TrashBin -> EntryIcon(Res.string.entry_icon_trash_bin, "trash") { Icons.Outlined.Delete }
        VaultEntryIcon.Note -> EntryIcon(Res.string.entry_icon_note, "note.text") { Icons.AutoMirrored.Outlined.Note }
        VaultEntryIcon.Expired -> EntryIcon(Res.string.entry_icon_expired, "hourglass") { Icons.Outlined.HourglassEmpty }
        VaultEntryIcon.Info -> EntryIcon(Res.string.entry_icon_info, "info.circle") { Icons.Outlined.Info }
        VaultEntryIcon.Package -> EntryIcon(Res.string.entry_icon_package, "shippingbox") { Icons.Outlined.Inventory2 }
        VaultEntryIcon.Folder -> EntryIcon(Res.string.entry_icon_folder, "folder") { Icons.Outlined.Folder }
        VaultEntryIcon.FolderOpen ->
            VaultEntryIcon(Res.string.entry_icon_folder_open, "folder.fill") { Icons.Outlined.FolderOpen }
        VaultEntryIcon.FolderPackage ->
            VaultEntryIcon(Res.string.entry_icon_folder_package, "archivebox.fill") { Icons.Outlined.FolderZip }
        VaultEntryIcon.LockOpen -> EntryIcon(Res.string.entry_icon_lock_open, "lock.open") { Icons.Outlined.LockOpen }
        VaultEntryIcon.PaperLocked -> EntryIcon(Res.string.entry_icon_paper_locked, "lock") { Icons.Outlined.Lock }
        VaultEntryIcon.Checked ->
            VaultEntryIcon(Res.string.entry_icon_checked, "checkmark.circle") { Icons.Outlined.CheckCircle }
        VaultEntryIcon.Pen -> EntryIcon(Res.string.entry_icon_pen, "pencil") { Icons.Outlined.Edit }
        VaultEntryIcon.Thumbnail -> EntryIcon(Res.string.entry_icon_thumbnail, "photo") { Icons.Outlined.Image }
        VaultEntryIcon.Book -> EntryIcon(Res.string.entry_icon_book, "books.vertical") { Icons.Outlined.Book }
        VaultEntryIcon.List -> EntryIcon(Res.string.entry_icon_list, "list.bullet") { Icons.AutoMirrored.Outlined.List }
        VaultEntryIcon.UserKey ->
            VaultEntryIcon(Res.string.entry_icon_user_key, "person.badge.key") { Icons.Outlined.ManageAccounts }
        VaultEntryIcon.Tool -> EntryIcon(Res.string.entry_icon_tool, "wrench") { Icons.Outlined.Build }
        VaultEntryIcon.Home -> EntryIcon(Res.string.entry_icon_home, "house") { Icons.Outlined.Home }
        VaultEntryIcon.Star -> EntryIcon(Res.string.entry_icon_star, "star") { Icons.Outlined.Star }
        VaultEntryIcon.Tux -> EntryIcon(Res.string.entry_icon_tux, "pawprint") { Icons.Outlined.Computer }
        VaultEntryIcon.Feather -> EntryIcon(Res.string.entry_icon_feather, "pencil.tip") { FeatherIcons.Feather }
        VaultEntryIcon.Apple -> EntryIcon(Res.string.entry_icon_apple, "apple.logo") { Icons.Outlined.LaptopMac }
        VaultEntryIcon.Wiki -> EntryIcon(Res.string.entry_icon_wiki, "globe.americas") { Icons.Outlined.Public }
        VaultEntryIcon.Money -> EntryIcon(Res.string.entry_icon_money, "dollarsign.circle") { Icons.Outlined.Paid }
        VaultEntryIcon.Certificate ->
            VaultEntryIcon(Res.string.entry_icon_certificate, "seal") { Icons.Outlined.WorkspacePremium }
        VaultEntryIcon.BlackBerry -> EntryIcon(Res.string.entry_icon_black_berry, "iphone") { Icons.Outlined.Smartphone }
    }
}
