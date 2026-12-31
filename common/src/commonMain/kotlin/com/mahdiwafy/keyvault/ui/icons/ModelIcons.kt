package com.mahdiwafy.keyvault.ui.icons

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material.icons.outlined.PermIdentity
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Star
import androidx.compose.ui.graphics.vector.ImageVector
import com.mahdiwafy.keyvault.common.model.DSecret
import com.mahdiwafy.keyvault.common.model.DSend
import com.mahdiwafy.keyvault.common.model.FilterIcon

fun DSecret.Type.iconImageVector() = when (this) {
    DSecret.Type.Login -> Icons.Outlined.Password
    DSecret.Type.Card -> Icons.Outlined.CreditCard
    DSecret.Type.Identity -> Icons.Outlined.PermIdentity
    DSecret.Type.SecureNote -> Icons.Outlined.KeyVaultNote
    DSecret.Type.SshKey -> Icons.Outlined.KeyVaultSshKey
    DSecret.Type.BankAccount -> Icons.Outlined.AccountBalance
    DSecret.Type.DriversLicense -> Icons.Outlined.DirectionsCar
    DSecret.Type.Passport -> Icons.Outlined.Public
    DSecret.Type.GpgKey -> Icons.Outlined.KeyVaultGpgKey
    DSecret.Type.Environment -> Icons.Outlined.Code
    DSecret.Type.None -> Icons.Stub
}

fun DSend.Type.iconImageVector() = when (this) {
    DSend.Type.Text -> Icons.Outlined.KeyVaultNote
    DSend.Type.File -> Icons.Outlined.KeyVaultAttachment
    DSend.Type.Item -> Icons.Outlined.KeyVaultCipher
    DSend.Type.None -> Icons.Stub
}

// A flat mapping of every icon, not branching logic.
@Suppress("CyclomaticComplexMethod")
fun FilterIcon.imageVector(): ImageVector = when (this) {
    is FilterIcon.CipherType -> type.iconImageVector()
    FilterIcon.Glyph.Favorite -> Icons.Outlined.Star
    FilterIcon.Glyph.Key -> Icons.Outlined.Key
    FilterIcon.Glyph.Password -> Icons.Outlined.Password
    FilterIcon.Glyph.Attachment -> Icons.Outlined.KeyVaultAttachment
    FilterIcon.Glyph.AuthReprompt -> Icons.Outlined.KeyVaultAuthReprompt
    FilterIcon.Glyph.BroadWebsites -> Icons.Outlined.KeyVaultBroadWebsites
    FilterIcon.Glyph.DuplicateWebsites -> Icons.Outlined.KeyVaultDuplicateWebsites
    FilterIcon.Glyph.ExpiringItems -> Icons.Outlined.KeyVaultExpiringItems
    FilterIcon.Glyph.FailedItems -> Icons.Outlined.KeyVaultFailedItems
    FilterIcon.Glyph.IgnoredAlerts -> Icons.Outlined.KeyVaultIgnoredAlerts
    FilterIcon.Glyph.IncompleteItems -> Icons.Outlined.KeyVaultIncompleteItems
    FilterIcon.Glyph.Passkey -> Icons.Outlined.KeyVaultPasskey
    FilterIcon.Glyph.PendingSyncItems -> Icons.Outlined.KeyVaultPendingSyncItems
    FilterIcon.Glyph.PwnedPassword -> Icons.Outlined.KeyVaultPwnedPassword
    FilterIcon.Glyph.PwnedWebsites -> Icons.Outlined.KeyVaultPwnedWebsites
    FilterIcon.Glyph.ReusedPassword -> Icons.Outlined.KeyVaultReusedPassword
    FilterIcon.Glyph.SshKey -> Icons.Outlined.KeyVaultSshKey
    FilterIcon.Glyph.TwoFa -> Icons.Outlined.KeyVaultTwoFa
    FilterIcon.Glyph.UnsecureWebsites -> Icons.Outlined.KeyVaultUnsecureWebsites
    FilterIcon.Glyph.UnusableGpgKey -> Icons.Outlined.KeyVaultUnusableGpgKey
    FilterIcon.Glyph.WeakGpgKey -> Icons.Outlined.KeyVaultWeakGpgKey
}
