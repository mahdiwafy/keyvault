import SwiftUI
import KeyVaultShared

struct DebugSettingsView: View {
    let item: SettingsItemSnapshot

    var body: some View {
        EmptyView()
            .navigationTitle(item.title)
    }
}
