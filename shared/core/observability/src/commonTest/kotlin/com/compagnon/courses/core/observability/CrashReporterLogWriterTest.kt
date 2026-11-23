package com.compagnon.courses.core.observability

import co.touchlab.kermit.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CrashReporterLogWriterTest {

    private class RecordingReporter : CrashReporter {
        val breadcrumbs = mutableListOf<String>()
        val nonFatals = mutableListOf<Throwable>()

        override fun log(message: String) {
            breadcrumbs += message
        }

        override fun recordNonFatal(throwable: Throwable) {
            nonFatals += throwable
        }

        override fun setCustomKey(key: String, value: String) = Unit
    }

    private val reporter = RecordingReporter()
    private val writer = CrashReporterLogWriter(reporter)

    @Test
    fun debugLogsAreNotSent() {
        assertFalse(writer.isLoggable("Tag", Severity.Debug))
        assertTrue(writer.isLoggable("Tag", Severity.Info))
    }

    @Test
    fun aLogBecomesABreadcrumbWithItsSeverityAndTag() {
        writer.log(Severity.Info, "Bundled catalog installed", "CatalogRepository", null)

        assertEquals(listOf("I/CatalogRepository: Bundled catalog installed"), reporter.breadcrumbs)
        assertTrue(reporter.nonFatals.isEmpty())
    }

    @Test
    fun anErrorWithAThrowableIsReportedAsNonFatal() {
        val error = IllegalStateException("disk full")

        writer.log(Severity.Error, "The household could not be saved", "OnboardingViewModel", error)

        assertEquals(listOf<Throwable>(error), reporter.nonFatals)
        assertEquals(1, reporter.breadcrumbs.size)
    }

    @Test
    fun aWarningWithAThrowableStaysABreadcrumb() {
        writer.log(Severity.Warn, "Search failed", "ShoppingListViewModel", IllegalStateException("closed"))

        assertTrue(reporter.nonFatals.isEmpty())
        assertEquals(1, reporter.breadcrumbs.size)
    }
}
