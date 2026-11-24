import FirebaseCrashlytics
import Shared

/// Crash reports in Crashlytics for the shared Kotlin code: its logs (breadcrumbs), its logged errors (non-fatals),
/// and the Kotlin exceptions that crash the app, with their Kotlin stack (symbolicated with the app's dSYM).
///
/// Called from any thread by the Kotlin code: not isolated to the main actor (Crashlytics is thread-safe).
nonisolated final class FirebaseCrashReporter: CrashReporter {
    private let crashlytics = Crashlytics.crashlytics()

    func log(message: String) {
        crashlytics.log(message)
    }

    func recordNonFatal(throwable: KotlinThrowable) {
        let report = CrashReportKt.crashReportOf(throwable: throwable)
        let model = ExceptionModel(name: report.name, reason: report.reason)
        model.stackTrace = report.stackAddresses.map { StackFrame(address: UInt(truncating: $0)) }
        crashlytics.record(exceptionModel: model)
    }

    func setCustomKey(key: String, value: String) {
        crashlytics.setCustomValue(value, forKey: key)
    }
}
