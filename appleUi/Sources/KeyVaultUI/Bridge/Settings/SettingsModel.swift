import Foundation
import Observation
import KeyVaultShared

@MainActor
@Observable
final class SettingsModel: SnapshotObserving {
    private let core: KeyVaultCore

    init(core: KeyVaultCore) {
        self.core = core
    }

    private(set) var settings: SettingsListSnapshot = SettingsListSnapshot.companion.empty
    private(set) var searchIndex: SettingsSearchIndex?
    private(set) var searchLoadFailed = false




    /// Refresh localization and device capabilities on each visit to Settings.
    func loadSettings() async {
        searchLoadFailed = false
        let localization = AppLocalization.shared
        do {
            let snapshot = try await core.settings.loadSettingsList()
            guard !Task.isCancelled else { return }
            settings = snapshot
            let index = try await core.settings.loadSettingsSearch(
                categories: snapshot.items,
                biometricTitle: AppleBiometry.current.unlockTitle(bundle: localization.bundle),
                localeIdentifier: localization.locale.identifier
            )
            guard !Task.isCancelled else { return }
            searchIndex = index
        } catch {
            guard !Task.isCancelled else { return }
            searchIndex = nil
            searchLoadFailed = true
        }
    }
}
