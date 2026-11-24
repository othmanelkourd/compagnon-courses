package com.compagnon.courses.core.observability

import kotlin.concurrent.Volatile

/**
 * Usage statistics, sent only with the user's consent ([setCollectionEnabled], driven by the privacy settings).
 * Until then, and after a refusal, screens and events are dropped here, before reaching Firebase.
 *
 * Only typed screens ([AppScreen]) and events ([AppEvent]) go out: names, enums and ranges, never the household,
 * its diet, product names or anything typed by the user.
 *
 * @param sink Firebase Analytics, or null when the app is built without Firebase (nothing to consent to).
 */
class Analytics(private val sink: AnalyticsSink?) {

    /** False without Firebase: the app does not ask for consent. */
    val isAvailable: Boolean get() = sink != null

    @Volatile
    var isCollectionEnabled: Boolean = false
        private set

    fun setCollectionEnabled(enabled: Boolean) {
        val wasEnabled = isCollectionEnabled
        isCollectionEnabled = enabled
        sink?.setCollectionEnabled(enabled)
        if (wasEnabled && !enabled) sink?.resetData()
    }

    fun logScreen(screen: AppScreen) {
        if (isCollectionEnabled) sink?.logScreen(screen.screenName)
    }

    fun logEvent(event: AppEvent) {
        if (isCollectionEnabled) sink?.logEvent(event.name, event.params)
    }

    companion object {
        /** No Firebase: nothing is ever sent (tests, builds without configuration). */
        val NONE: Analytics = Analytics(sink = null)
    }
}
