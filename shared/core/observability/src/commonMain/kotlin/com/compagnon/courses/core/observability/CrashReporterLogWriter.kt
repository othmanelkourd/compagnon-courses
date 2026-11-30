package com.compagnon.courses.core.observability

import co.touchlab.kermit.LogWriter
import co.touchlab.kermit.Severity

/**
 * Sends the Kermit logs of the shared code to a [CrashReporter]: from [breadcrumbSeverity] as breadcrumbs, and the
 * throwables logged from [nonFatalSeverity] (`log.e(e) { … }`) as non-fatal errors.
 */
class CrashReporterLogWriter(
    private val reporter: CrashReporter,
    private val breadcrumbSeverity: Severity = Severity.Info,
    private val nonFatalSeverity: Severity = Severity.Error,
) : LogWriter() {

    override fun isLoggable(tag: String, severity: Severity): Boolean = severity >= breadcrumbSeverity

    override fun log(severity: Severity, message: String, tag: String, throwable: Throwable?) {
        reporter.log("${severity.name.first()}/$tag: $message")
        if (throwable != null && severity >= nonFatalSeverity) reporter.recordNonFatal(throwable)
    }
}
