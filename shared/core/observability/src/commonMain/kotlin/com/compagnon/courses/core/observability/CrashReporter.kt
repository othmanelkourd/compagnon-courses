package com.compagnon.courses.core.observability

/**
 * Crash reports (Crashlytics in the apps). Crashes are captured by the platform SDK on its own; this interface adds
 * what the shared code knows: the recent logs as breadcrumbs, and the errors it caught (non-fatal).
 *
 * Never pass personal data: no household, diet, product name or text typed by the user.
 */
interface CrashReporter {
    /** A breadcrumb, sent with the next report. */
    fun log(message: String)

    /** An error caught by the app, reported without crashing. */
    fun recordNonFatal(throwable: Throwable)

    /** Context attached to every report (catalog projection, app state). */
    fun setCustomKey(key: String, value: String)

    /** No reports: tests, and apps built without Firebase configuration. */
    object NoOp : CrashReporter {
        override fun log(message: String) = Unit

        override fun recordNonFatal(throwable: Throwable) = Unit

        override fun setCustomKey(key: String, value: String) = Unit
    }
}
