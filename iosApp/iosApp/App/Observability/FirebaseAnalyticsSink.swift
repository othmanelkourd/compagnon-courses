import FirebaseAnalytics
import Shared

/// Usage statistics in Firebase Analytics. Collection starts off (Info.plist) and only follows the user's consent;
/// advertising consent is always denied, and no advertising identifier is linked (no AdSupport, no IDFA).
///
/// Called from any thread by the Kotlin code: not isolated to the main actor (Analytics is thread-safe).
nonisolated final class FirebaseAnalyticsSink: AnalyticsSink {

    func setCollectionEnabled(enabled: Bool) {
        Analytics.setAnalyticsCollectionEnabled(enabled)
        Analytics.setConsent([
            .analyticsStorage: enabled ? .granted : .denied,
            .adStorage: .denied,
            .adUserData: .denied,
            .adPersonalization: .denied
        ])
    }

    func resetData() {
        Analytics.resetAnalyticsData()
    }

    func logScreen(name: String) {
        Analytics.logEvent(AnalyticsEventScreenView, parameters: [
            AnalyticsParameterScreenName: name,
            AnalyticsParameterScreenClass: name
        ])
    }

    func logEvent(name: String, params: [String: String]) {
        Analytics.logEvent(name, parameters: params)
    }
}
