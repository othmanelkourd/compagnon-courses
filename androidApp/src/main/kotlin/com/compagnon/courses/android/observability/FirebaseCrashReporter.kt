package com.compagnon.courses.android.observability

import com.compagnon.courses.core.observability.CrashReporter
import com.google.firebase.crashlytics.FirebaseCrashlytics

/** [CrashReporter] on Firebase Crashlytics (collection off in debug builds, see AndroidManifest.xml). */
internal class FirebaseCrashReporter(private val crashlytics: FirebaseCrashlytics) : CrashReporter {

    override fun log(message: String) = crashlytics.log(message)

    override fun recordNonFatal(throwable: Throwable) = crashlytics.recordException(throwable)

    override fun setCustomKey(key: String, value: String) = crashlytics.setCustomKey(key, value)
}
