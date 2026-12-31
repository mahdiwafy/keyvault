import KeyVaultShared

@MainActor
protocol KeyVaultDevicesSource: AnyObject {
    func subscribe(onChange: @escaping (KeyVaultDevicesSnapshot) -> Void) -> BridgeObservation
    func close()
    func remove(id: String)
    func leave()
}

extension KeyVaultDevicesSession: KeyVaultDevicesSource {
    func subscribe(onChange: @escaping (KeyVaultDevicesSnapshot) -> Void) -> BridgeObservation {
        BridgeObservation(observe(onChange: onChange))
    }
}
