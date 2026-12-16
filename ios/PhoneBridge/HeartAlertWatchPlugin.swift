import Capacitor
import Foundation

@objc(HeartAlertWatchPlugin)
public class HeartAlertWatchPlugin: CAPPlugin, CAPBridgedPlugin {
    public let identifier = "HeartAlertWatchPlugin"
    public let jsName = "HeartAlertWatch"
    public let pluginMethods: [CAPPluginMethod] = [
        CAPPluginMethod(name: "start", returnType: CAPPluginReturnPromise),
        CAPPluginMethod(name: "stop", returnType: CAPPluginReturnPromise)
    ]
    private var observer: NSObjectProtocol?

    override public func load() {
        HeartAlertWatchReceiver.shared.activate()
        observer = NotificationCenter.default.addObserver(
            forName: .heartAlertWatchMeasurement, object: nil, queue: .main
        ) { [weak self] notification in
            guard let data = notification.userInfo else { return }
            self?.notifyListeners("heartRate", data: data)
        }
    }

    @objc func start(_ call: CAPPluginCall) { call.resolve() }

    @objc func stop(_ call: CAPPluginCall) {
        call.resolve()
    }

    deinit {
        if let observer { NotificationCenter.default.removeObserver(observer) }
    }
}
