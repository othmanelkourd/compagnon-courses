import FirebaseCore
import FirebaseCrashlytics
import Foundation
import Shared

/// Firebase for the app, when it is configured (`GoogleService-Info.plist` in the bundle: downloaded from the
/// Firebase console, never committed). Without it (CI, clones of the public repository) the app runs without
/// Firebase and sends nothing.
enum Telemetry {

    /// Crash reports and, in Release builds, the usage statistics sink (sent only with the user's consent).
    struct Services {
        let crashReporter: CrashReporter
        let analyticsSink: AnalyticsSink?
    }

    static func start() -> Services {
        guard Bundle.main.path(forResource: "GoogleService-Info", ofType: "plist") != nil else {
            return Services(crashReporter: CrashReporterNoOp.shared, analyticsSink: nil)
        }
        FirebaseApp.configure()
        #if DEBUG
            // Debug builds send nothing, like on Android.
            Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(false)
            return Services(crashReporter: CrashReporterNoOp.shared, analyticsSink: nil)
        #else
            Crashlytics.crashlytics().setCrashlyticsCollectionEnabled(true)
            return Services(crashReporter: FirebaseCrashReporter(), analyticsSink: FirebaseAnalyticsSink())
        #endif
    }
}
