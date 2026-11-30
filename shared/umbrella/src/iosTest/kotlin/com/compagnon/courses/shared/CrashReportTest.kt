package com.compagnon.courses.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CrashReportTest {

    @Test
    fun aKotlinExceptionKeepsItsTypeMessageCausesAndStack() {
        val error = IllegalStateException("List not saved", IllegalArgumentException("Bad quantity"))

        val report = crashReportOf(error)

        assertEquals("kotlin.IllegalStateException", report.name)
        assertEquals("List not saved / caused by kotlin.IllegalArgumentException: Bad quantity", report.reason)
        assertTrue(report.stackAddresses.isNotEmpty())
    }
}
