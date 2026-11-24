package com.compagnon.courses.core.observability

/**
 * Where usage statistics go: Firebase Analytics, implemented by each app (androidApp, iosApp). The shared code never
 * calls it directly: [Analytics] checks consent and only passes the names and values of [AppScreen] and [AppEvent].
 */
interface AnalyticsSink {

    /** Turns collection on (consent given) or off. Off is the default until the app says otherwise. */
    fun setCollectionEnabled(enabled: Boolean)

    /** Deletes what was collected on the device and starts a new anonymous id (consent withdrawn). */
    fun resetData()

    fun logScreen(name: String)

    fun logEvent(name: String, params: Map<String, String>)
}
