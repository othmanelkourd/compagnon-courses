package com.compagnon.courses.core.observability

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class AnalyticsTest {

    private class Sink : AnalyticsSink {
        val sent = mutableListOf<String>()
        val collection = mutableListOf<Boolean>()
        var resets = 0

        override fun setCollectionEnabled(enabled: Boolean) {
            collection += enabled
        }

        override fun resetData() {
            resets++
        }

        override fun logScreen(name: String) {
            sent += "screen:$name"
        }

        override fun logEvent(name: String, params: Map<String, String>) {
            sent += name
        }
    }

    @Test
    fun nothingIsSentBeforeConsent() {
        val sink = Sink()
        val analytics = Analytics(sink)

        analytics.logScreen(AppScreen.HOME)
        analytics.logEvent(AppEvent.SessionStarted)

        assertTrue(sink.sent.isEmpty())
        assertFalse(analytics.isCollectionEnabled)
    }

    @Test
    fun consentLetsScreensAndEventsThroughUntilWithdrawn() {
        val sink = Sink()
        val analytics = Analytics(sink)

        analytics.setCollectionEnabled(true)
        analytics.logScreen(AppScreen.LIST)
        analytics.logEvent(AppEvent.OnboardingPostponed)
        analytics.setCollectionEnabled(false)
        analytics.logEvent(AppEvent.SessionStarted)

        assertEquals(listOf("screen:list", "onboarding_postponed"), sink.sent)
        assertEquals(listOf(true, false), sink.collection)
        assertEquals(1, sink.resets)
    }

    @Test
    fun refusingWithoutEverConsentingDeletesNothing() {
        val sink = Sink()

        Analytics(sink).setCollectionEnabled(false)

        assertEquals(0, sink.resets)
    }

    @Test
    fun withoutFirebaseThereIsNothingToConsentTo() {
        assertFalse(Analytics.NONE.isAvailable)
        assertTrue(Analytics(Sink()).isAvailable)
    }

    /** Only names, enums and ranges leave the app: never the household, a product or typed text. */
    @Test
    fun eventsCarryOnlyKnownParametersWithRangeOrEnumValues() {
        val events = listOf(
            AppEvent.SessionStarted,
            AppEvent.SessionCompleted(answered = 12, itemsAdded = 3, duration = 95.seconds),
            AppEvent.SessionAbandoned(answered = 0),
            AppEvent.OnboardingCompleted(firstRun = true),
            AppEvent.OnboardingCompleted(firstRun = false),
            AppEvent.OnboardingPostponed,
            AppEvent.ListCompleted(items = 40, checked = 38),
            AppEvent.ListItemAdded(AppEvent.ItemSource.CATALOG),
            AppEvent.ListItemAdded(AppEvent.ItemSource.FREE_TEXT),
        )
        val allowedValue = Regex("^[a-z0-9_+-]{1,16}$")
        for (event in events) {
            assertTrue(Regex("^[a-z_]{1,40}$").matches(event.name), event.name)
            assertTrue(AppEvent.PARAMETER_NAMES.containsAll(event.params.keys), "${event.name}: ${event.params.keys}")
            event.params.values.forEach { assertTrue(allowedValue.matches(it), "${event.name}: $it") }
        }
        AppScreen.entries.forEach { assertTrue(Regex("^[a-z_]{1,40}$").matches(it.screenName), it.screenName) }
    }

    @Test
    fun countsAndDurationsAreReportedAsRanges() {
        assertEquals(
            listOf("0", "1-5", "1-5", "6-10", "11-20", "21+"),
            listOf(0, 1, 5, 6, 20, 21).map(AppEvent::countRange),
        )
        assertEquals(
            listOf("0-1m", "1-2m", "2-5m", "5-10m", "10m+"),
            listOf(30.seconds, 1.minutes, 3.minutes, 9.minutes, 25.minutes).map(AppEvent::durationRange),
        )
    }
}
