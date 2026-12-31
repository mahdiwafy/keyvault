import Foundation
import KeyVaultShared
import XCTest
@testable import KeyVaultUI

final class KeyVaultDevicesModelTests: XCTestCase {
    @MainActor
    func testScreenKeepsOneSessionAndRoutesActions() async throws {
        var sources: [KeyVaultDevicesSourceProbe] = []
        let model = KeyVaultDevicesModel {
            let source = KeyVaultDevicesSourceProbe()
            sources.append(source)
            return source
        }
        model.start()
        model.start()
        XCTAssertEqual(sources.count, 1)
        let source = try XCTUnwrap(sources.first)
        source.publish(devices(["phone", "mac"]))
        try await settle()
        XCTAssertEqual(source.starts, 1)
        XCTAssertTrue(model.snapshot.loaded)
        XCTAssertEqual(model.snapshot.devices.map(\.id), ["phone", "mac"])
        XCTAssertEqual(model.snapshot.addDeviceTitle, "Link another device")

        model.remove(id: "phone")
        model.leave()
        XCTAssertEqual(source.actions, ["remove:phone", "leave"])

        // Pushing the add-device screen hides this one; returning observes again.
        model.stop()
        XCTAssertEqual(source.closes, 1)
        XCTAssertEqual(source.cancellations, 1)
        XCTAssertFalse(model.snapshot.loaded)
        model.start()
        XCTAssertEqual(sources.count, 2)
        model.stop()
    }

    private func devices(_ ids: [String]) -> KeyVaultDevicesSnapshot {
        let empty = KeyVaultDevicesSnapshot.companion.empty
        let devices = ids.map { id in
            KeyVaultDevicesSnapshot.Device(
                id: id, label: id, platform: "macos", fingerprint: "0000 0000 0000 0000", isThisDevice: id == ids.first,
                addedText: "Added", status: nil, statusText: nil, lastSeenAtMs: nil, lastTransportText: nil,
                canRemove: true)
        }
        return KeyVaultDevicesSnapshot(
            loaded: true, header: empty.header, removed: false, removedByRemoved: false, devices: devices,
            canAddDevice: true, addDeviceTitle: "Link another device",
            canLeave: true, leaveTitle: "Unlink", leaveText: "")
    }

    @MainActor
    private func settle() async throws { try await Task.sleep(for: .milliseconds(20)) }
}

@MainActor
final class KeyVaultDevicesSourceProbe: KeyVaultDevicesSource {
    var publish: (KeyVaultDevicesSnapshot) -> Void = { _ in }
    var starts = 0
    var closes = 0
    var cancellations = 0
    var actions: [String] = []

    func subscribe(onChange: @escaping (KeyVaultDevicesSnapshot) -> Void) -> BridgeObservation {
        starts += 1
        publish = onChange
        return BridgeObservation(cancel: { [weak self] in self?.cancellations += 1 })
    }

    func close() { closes += 1 }
    func remove(id: String) { actions.append("remove:\(id)") }
    func leave() { actions.append("leave") }
}
