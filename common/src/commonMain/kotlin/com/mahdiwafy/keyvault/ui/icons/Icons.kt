package com.mahdiwafy.keyvault.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.automirrored.outlined.ShortText
import androidx.compose.material.icons.automirrored.outlined.StickyNote2
import androidx.compose.material.icons.filled.Star as FilledStar
import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Attachment
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.CopyAll
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lens
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.PanoramaWideAngle
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.ui.icons.custom.TwoFactorAuthentication
import compose.icons.FeatherIcons
import compose.icons.feathericons.Eye
import compose.icons.feathericons.Globe

val Icons.Outlined.KeyVaultWebsite
    get() = FeatherIcons.Globe

val Icons.Outlined.KeyVaultView
    get() = FeatherIcons.Eye

val Icons.Outlined.KeyVaultTwoFa
    get() = KeyVaultIcons.TwoFactorAuthentication

val Icons.Outlined.KeyVaultYubiKey: ImageVector
    get() = KeyVaultVectors.YubiKey

val Icons.Outlined.KeyVaultPasskey
    get() = Key

val Icons.Outlined.KeyVaultSshKey: ImageVector
    get() = KeyVaultVectors.SshKey

val Icons.Outlined.KeyVaultNote
    get() = Icons.AutoMirrored.Outlined.StickyNote2

val Icons.Outlined.KeyVaultAttachment
    get() = Attachment

val Icons.Outlined.KeyVaultFavourite
    get() = Star

val Icons.Outlined.KeyVaultFavouriteOutline
    get() = StarBorder

val Icons.Outlined.KeyVaultOrganization
    get() = AccountTree

val Icons.Outlined.KeyVaultConflicts: ImageVector
    get() = KeyVaultVectors.Conflicts

val Icons.Outlined.KeyVaultCollection
    get() = CollectionsBookmark

val Icons.Outlined.KeyVaultCipher
    get() = Icons.AutoMirrored.Outlined.List

val Icons.Outlined.KeyVaultLargeType
    get() = Lens

val Icons.Outlined.KeyVaultPremium
    get() = Star

val Icons.Filled.KeyVaultPremium
    get() = Icons.Filled.FilledStar

val Icons.Outlined.KeyVaultWordlist
    get() = Icons.AutoMirrored.Outlined.LibraryBooks

val Icons.Outlined.KeyVaultCipherFilter
    get() = FilterList

val Icons.Outlined.KeyVaultPwnedPassword: ImageVector
    get() = KeyVaultVectors.PwnedPassword

val Icons.Outlined.KeyVaultReusedPassword
    get() = Recycling

val Icons.Outlined.KeyVaultPwnedWebsites
    get() = KeyVaultWebsite

val Icons.Outlined.KeyVaultUnsecureWebsites
    get() = KeyVaultWebsite

val Icons.Outlined.KeyVaultDuplicateWebsites
    get() = KeyVaultWebsite

val Icons.Outlined.KeyVaultBroadWebsites
    get() = PanoramaWideAngle

val Icons.Outlined.KeyVaultDuplicateItems
    get() = CopyAll

val Icons.Outlined.KeyVaultIncompleteItems
    get() = Icons.AutoMirrored.Outlined.ShortText

val Icons.Outlined.KeyVaultExpiringItems
    get() = Timer

val Icons.Outlined.KeyVaultFileSign: ImageVector
    get() = KeyVaultVectors.FileSign

val Icons.Outlined.KeyVaultTrashedItems
    get() = Delete

val Icons.Outlined.KeyVaultFailedItems
    get() = ErrorOutline

val Icons.Outlined.KeyVaultPendingSyncItems
    get() = CloudOff

val Icons.Outlined.KeyVaultAuthReprompt
    get() = Lock

val Icons.Outlined.KeyVaultIgnoredAlerts
    get() = NotificationsOff

val Icons.Outlined.KeyVaultAutoType: ImageVector
    get() = KeyVaultVectors.AutoType

val Icons.Outlined.KeyVaultBrowserChrome: ImageVector
    get() = KeyVaultVectors.BrowserChrome

val Icons.Outlined.KeyVaultBrowserEdge: ImageVector
    get() = KeyVaultVectors.BrowserEdge

val Icons.Outlined.KeyVaultBrowserFirefox: ImageVector
    get() = KeyVaultVectors.BrowserFirefox

val Icons.Outlined.KeyVaultConnectionTest: ImageVector
    get() = KeyVaultVectors.ConnectionTest

val Icons.Outlined.KeyVaultDecrypt: ImageVector
    get() = KeyVaultVectors.Decrypt

val Icons.Outlined.KeyVaultEncrypt: ImageVector
    get() = KeyVaultVectors.Encrypt

val Icons.Outlined.KeyVaultFileVerify: ImageVector
    get() = KeyVaultVectors.FileVerify

val Icons.Outlined.KeyVaultGpgKey: ImageVector
    get() = KeyVaultVectors.GpgKey

val Icons.Outlined.KeyVaultGpgKeySelected: ImageVector
    get() = KeyVaultVectors.GpgKeySelected

val Icons.Outlined.KeyVaultGpgSearch: ImageVector
    get() = KeyVaultVectors.GpgSearch

val Icons.Outlined.KeyVaultGpgVerifyIdentity: ImageVector
    get() = KeyVaultVectors.GpgVerifyIdentity

val Icons.Outlined.KeyVaultScreenshot: ImageVector
    get() = KeyVaultVectors.Screenshot

val Icons.Outlined.KeyVaultStoredKey: ImageVector
    get() = KeyVaultVectors.StoredKey

/** The padlock of the app icon as a monochrome glyph: KeyVault's own mark. */
val Icons.Outlined.KeyVaultLogo: ImageVector
    get() = KeyVaultVectors.Logo

val Icons.Outlined.KeyVaultUnusableGpgKey: ImageVector
    get() = KeyVaultVectors.UnusableGpgKey

val Icons.Outlined.KeyVaultWeakGpgKey: ImageVector
    get() = KeyVaultVectors.WeakGpgKey

val Icons.Stub: ImageVector
    get() {
        if (_stub != null) {
            return _stub!!
        }
        _stub = materialIcon(name = "Stub") {
            materialPath {
                close()
            }
        }
        return _stub!!
    }

private var _stub: ImageVector? = null
