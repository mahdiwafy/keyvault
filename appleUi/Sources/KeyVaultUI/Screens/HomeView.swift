import SwiftUI
import KeyVaultShared

struct HomeView: View {
    @Environment(VaultActionsModel.self) private var vaultActionsModel

    var body: some View {
        VaultListScreen(core: vaultActionsModel.keyvaultCore)
    }
}
