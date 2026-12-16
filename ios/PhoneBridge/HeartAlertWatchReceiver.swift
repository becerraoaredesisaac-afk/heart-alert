import Foundation
import WatchConnectivity

/// Add this receiver to the iOS Capacitor host target and forward the notification
/// payload to the HEART ALERT Capacitor bridge/plugin.
final class HeartAlertWatchReceiver: NSObject, WCSessionDelegate {
    static let shared = HeartAlertWatchReceiver()
    private override init() { super.init() }

    func activate() {
        guard WCSession.isSupported() else { return }
        WCSession.default.delegate = self
        WCSession.default.activate()
    }

    private func publish(_ data: Data) {
        guard let object = try? JSONSerialization.jsonObject(with: data) as? [String: Any],
              let bpm = object["bpm"] as? Int, (25...240).contains(bpm) else { return }
        DispatchQueue.main.async {
            NotificationCenter.default.post(name: .heartAlertWatchMeasurement, object: nil, userInfo: object)
        }
    }

    func session(_ session: WCSession, didReceiveMessageData messageData: Data) { publish(messageData) }
    func session(_ session: WCSession, didReceiveUserInfo userInfo: [String : Any] = [:]) {
        if let data = userInfo["heartRateJSON"] as? Data { publish(data) }
    }
    func session(_ session: WCSession, activationDidCompleteWith activationState: WCSessionActivationState, error: Error?) {}
    #if os(iOS)
    func sessionDidBecomeInactive(_ session: WCSession) {}
    func sessionDidDeactivate(_ session: WCSession) { session.activate() }
    #endif
}

extension Notification.Name {
    static let heartAlertWatchMeasurement = Notification.Name("HeartAlertWatchMeasurement")
}
