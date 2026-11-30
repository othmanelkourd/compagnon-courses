package com.compagnon.courses.core.testing

import com.compagnon.courses.core.observability.Analytics
import com.compagnon.courses.core.observability.AnalyticsSink

/** Records what would reach Firebase Analytics. */
class RecordingAnalyticsSink : AnalyticsSink {
    val screens = mutableListOf<String>()
    val events = mutableListOf<Pair<String, Map<String, String>>>()
    val collection = mutableListOf<Boolean>()
    var resets = 0
        private set

    val eventNames: List<String> get() = events.map { it.first }

    override fun setCollectionEnabled(enabled: Boolean) {
        collection += enabled
    }

    override fun resetData() {
        resets++
    }

    override fun logScreen(name: String) {
        screens += name
    }

    override fun logEvent(name: String, params: Map<String, String>) {
        events += name to params
    }
}

/** [Analytics] over a [RecordingAnalyticsSink], with collection already allowed (consent given). */
fun consentedAnalytics(sink: RecordingAnalyticsSink = RecordingAnalyticsSink()): Analytics =
    Analytics(sink).also { it.setCollectionEnabled(true) }
