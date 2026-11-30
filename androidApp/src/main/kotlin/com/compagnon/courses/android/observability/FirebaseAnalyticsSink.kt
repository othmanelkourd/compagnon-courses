package com.compagnon.courses.android.observability

import androidx.core.os.bundleOf
import com.compagnon.courses.core.observability.AnalyticsSink
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.FirebaseAnalytics.ConsentStatus
import com.google.firebase.analytics.FirebaseAnalytics.ConsentType

/**
 * Usage statistics in Firebase Analytics. Collection starts off (AndroidManifest.xml) and only follows the user's
 * consent; advertising consent is always denied.
 */
internal class FirebaseAnalyticsSink(private val analytics: FirebaseAnalytics) : AnalyticsSink {

    override fun setCollectionEnabled(enabled: Boolean) {
        analytics.setAnalyticsCollectionEnabled(enabled)
        analytics.setConsent(
            mapOf(
                ConsentType.ANALYTICS_STORAGE to if (enabled) ConsentStatus.GRANTED else ConsentStatus.DENIED,
                ConsentType.AD_STORAGE to ConsentStatus.DENIED,
                ConsentType.AD_USER_DATA to ConsentStatus.DENIED,
                ConsentType.AD_PERSONALIZATION to ConsentStatus.DENIED,
            ),
        )
    }

    override fun resetData() {
        analytics.resetAnalyticsData()
    }

    override fun logScreen(name: String) {
        analytics.logEvent(
            FirebaseAnalytics.Event.SCREEN_VIEW,
            bundleOf(FirebaseAnalytics.Param.SCREEN_NAME to name, FirebaseAnalytics.Param.SCREEN_CLASS to name),
        )
    }

    override fun logEvent(name: String, params: Map<String, String>) {
        analytics.logEvent(name, bundleOf(*params.toList().toTypedArray()))
    }
}
