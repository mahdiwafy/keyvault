import SwiftUI

/// Isolated host for the privacy tests; never opens the user's vault or registers app workers.
@main
struct PrivacyTestHost: App {
    var body: some Scene {
        WindowGroup { Color.clear.frame(width: 100, height: 100) }
    }
}
