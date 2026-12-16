import SwiftUI
import HealthKit
import WatchConnectivity

@main
struct HeartAlertWatchApp: App {
    var body: some Scene {
        WindowGroup { HeartRateView() }
    }
}

struct HeartRateView: View {
    @StateObject private var monitor = WatchHeartRateMonitor()
    var body: some View {
        VStack(spacing: 12) {
            Text("HEART ALERT").font(.headline)
            Text(monitor.bpm.map { "\($0)" } ?? "—")
                .font(.system(size: 48, weight: .bold, design: .rounded))
            Text("BPM").font(.caption)
            Text(monitor.status).font(.footnote).multilineTextAlignment(.center)
            Button(monitor.running ? "Detener" : "Iniciar entrenamiento") {
                monitor.running ? monitor.stop() : monitor.start()
            }
        }.padding()
    }
}

final class WatchHeartRateMonitor: NSObject, ObservableObject, HKWorkoutSessionDelegate, HKLiveWorkoutBuilderDelegate, WCSessionDelegate {
    @Published private(set) var bpm: Int?
    @Published private(set) var status = "Preparado"
    @Published private(set) var running = false
    private let healthStore = HKHealthStore()
    private var workout: HKWorkoutSession?
    private var builder: HKLiveWorkoutBuilder?

    override init() {
        super.init()
        if WCSession.isSupported() {
            WCSession.default.delegate = self
            WCSession.default.activate()
        }
    }

    func start() {
        guard HKHealthStore.isHealthDataAvailable(),
              let heartRate = HKObjectType.quantityType(forIdentifier: .heartRate) else {
            status = "HealthKit no está disponible"
            return
        }
        healthStore.requestAuthorization(toShare: [], read: [heartRate]) { [weak self] granted, error in
            DispatchQueue.main.async {
                guard let self else { return }
                guard granted, error == nil else {
                    self.status = "Permiso de frecuencia cardíaca denegado"
                    return
                }
                self.beginWorkout()
            }
        }
    }

    private func beginWorkout() {
        let config = HKWorkoutConfiguration()
        config.activityType = .soccer
        config.locationType = .indoor
        do {
            let session = try HKWorkoutSession(healthStore: healthStore, configuration: config)
            let liveBuilder = session.associatedWorkoutBuilder()
            liveBuilder.dataSource = HKLiveWorkoutDataSource(healthStore: healthStore, workoutConfiguration: config)
            session.delegate = self
            liveBuilder.delegate = self
            workout = session
            builder = liveBuilder
            let now = Date()
            session.startActivity(with: now)
            liveBuilder.beginCollection(withStart: now) { [weak self] success, error in
                DispatchQueue.main.async {
                    self?.running = success && error == nil
                    self?.status = self?.running == true ? "Entrenamiento activo · enviando al iPhone" : "No se pudo iniciar HealthKit"
                }
            }
        } catch {
            status = "Error al iniciar HealthKit: \(error.localizedDescription)"
        }
    }

    func stop() {
        workout?.stopActivity(with: Date())
        builder?.endCollection(withEnd: Date()) { [weak self] _, _ in
            self?.builder?.finishWorkout { _, _ in }
        }
        workout?.end()
        workout = nil
        builder = nil
        running = false
        status = "Entrenamiento detenido"
    }

    func workoutBuilder(_ workoutBuilder: HKLiveWorkoutBuilder, didCollectDataOf collectedTypes: Set<HKSampleType>) {
        guard let type = HKObjectType.quantityType(forIdentifier: .heartRate),
              collectedTypes.contains(type),
              let quantity = workoutBuilder.statistics(for: type)?.mostRecentQuantity() else { return }
        let value = Int(quantity.doubleValue(for: HKUnit.count().unitDivided(by: .minute())).rounded())
        guard (25...240).contains(value) else { return }
        DispatchQueue.main.async { self.bpm = value }
        let payload: [String: Any] = [
            "bpm": value,
            "timestamp": ISO8601DateFormatter().string(from: Date()),
            "source": "APPLE_WATCH",
            "deviceName": "Apple Watch",
            "manufacturer": "Apple"
        ]
        guard let data = try? JSONSerialization.data(withJSONObject: payload) else { return }
        if WCSession.default.isReachable {
            WCSession.default.sendMessageData(data, replyHandler: nil) { _ in
                WCSession.default.transferUserInfo(["heartRateJSON": data])
            }
        } else {
            WCSession.default.transferUserInfo(["heartRateJSON": data])
        }
    }

    func workoutSession(_ workoutSession: HKWorkoutSession, didChangeTo toState: HKWorkoutSessionState, from fromState: HKWorkoutSessionState, date: Date) {}
    func workoutSession(_ workoutSession: HKWorkoutSession, didFailWithError error: Error) {
        DispatchQueue.main.async { self.status = error.localizedDescription; self.running = false }
    }
    func workoutBuilderDidCollectEvent(_ workoutBuilder: HKLiveWorkoutBuilder) {}
    func workoutBuilder(_ workoutBuilder: HKLiveWorkoutBuilder, didCollectDataOf collectedTypes: Set<HKSampleType>) { }
    func session(_ session: WCSession, activationDidCompleteWith activationState: WCSessionActivationState, error: Error?) {}
}
