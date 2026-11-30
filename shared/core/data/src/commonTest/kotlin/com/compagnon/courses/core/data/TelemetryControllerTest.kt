package com.compagnon.courses.core.data

import com.compagnon.courses.core.observability.Analytics
import com.compagnon.courses.core.testing.RecordingAnalyticsSink
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class TelemetryControllerTest {

    @Test
    fun usageStatisticsFollowTheStoredConsent() = runTest {
        val data = TestData(StandardTestDispatcher(testScheduler))
        val privacy = PrivacySettingsRepository(data.database, data.clock, data.context)
        val sink = RecordingAnalyticsSink()
        val analytics = Analytics(sink)

        TelemetryController(privacy, analytics, backgroundScope).start()
        runCurrent()
        assertFalse(analytics.isCollectionEnabled)

        privacy.setUsageConsent(granted = true)
        runCurrent()
        assertTrue(analytics.isCollectionEnabled)

        privacy.setUsageConsent(granted = false)
        runCurrent()
        assertFalse(analytics.isCollectionEnabled)
        assertEquals(listOf(false, true, false), sink.collection)
        assertEquals(1, sink.resets)
    }

    @Test
    fun withoutFirebaseNothingIsObserved() = runTest {
        val data = TestData(StandardTestDispatcher(testScheduler))
        val privacy = PrivacySettingsRepository(data.database, data.clock, data.context)

        TelemetryController(privacy, Analytics.NONE, backgroundScope).start()
        privacy.setUsageConsent(granted = true)
        runCurrent()

        assertFalse(Analytics.NONE.isCollectionEnabled)
    }
}
