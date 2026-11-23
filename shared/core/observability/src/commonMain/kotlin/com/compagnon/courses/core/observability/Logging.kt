package com.compagnon.courses.core.observability

import co.touchlab.kermit.Logger
import co.touchlab.kermit.Severity
import co.touchlab.kermit.platformLogWriter

/**
 * Configures Kermit for the whole app, once at launch, before anything logs: the platform log (Logcat, OSLog), plus
 * [crashReporter] unless it is [CrashReporter.NoOp]. Debug builds log everything, release builds from Info.
 */
fun configureLogging(crashReporter: CrashReporter, debug: Boolean) {
    val writers = buildList {
        add(platformLogWriter())
        if (crashReporter != CrashReporter.NoOp) add(CrashReporterLogWriter(crashReporter))
    }
    Logger.setLogWriters(writers)
    Logger.setMinSeverity(if (debug) Severity.Verbose else Severity.Info)
}
