import Foundation
import Observation
import KeyVaultShared

@MainActor
@Observable
final class VaultActionsModel {
    private let core: KeyVaultCore
    private let notifications: NotificationsModel

    init(core: KeyVaultCore, notifications: NotificationsModel) {
        self.core = core
        self.notifications = notifications
    }

    /// The core used by this app’s independently owned list sessions.
    var keyvaultCore: KeyVaultCore { core }

    func makePasswordHistorySession(itemId: String) -> ListSession<PasswordHistorySnapshot> {
        core.vault.makePasswordHistorySession(itemId: itemId)
    }

    func addFolder(accountId: String, name: String) async throws {
        try await core.vault.addFolder(accountId: accountId, name: name)
    }

    /// One-shot copy of a vault item's field ("username" / "password" / "otp")
    /// to the clipboard, via the shared `ClipboardService`.
    func copyCipherField(secretId: String, accountId: String, field: String) {
        notifications.perform {
            try await self.core.vault.quickCopyCipherField(secretId: secretId, accountId: accountId, field: field)
        }
    }

    func generateAndCopyPassword() {
        notifications.perform { try await self.core.vault.generateAndCopyPassword() }
    }
}
