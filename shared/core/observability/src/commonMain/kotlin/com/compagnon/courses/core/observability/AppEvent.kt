package com.compagnon.courses.core.observability

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/**
 * The events reported to usage statistics. Parameters are ranges and enums only: an event never carries the
 * household (size, diet, products avoided), a product or anything typed by the user.
 */
sealed class AppEvent(val name: String, val params: Map<String, String> = emptyMap()) {

    /** A new question session (not a resumed one). */
    data object SessionStarted : AppEvent("session_started")

    /** The list of a session was written. */
    data class SessionCompleted(val answered: Int, val itemsAdded: Int, val duration: Duration) : AppEvent(
        "session_completed",
        mapOf(
            "answered" to countRange(answered),
            "items_added" to countRange(itemsAdded),
            "duration" to durationRange(duration),
        ),
    )

    /** « Abandonner » or « Recommencer ». */
    data class SessionAbandoned(val answered: Int) : AppEvent(
        "session_abandoned",
        mapOf("answered" to countRange(answered)),
    )

    /** « Mon foyer » saved to its end, on the first launch or from the home screen. */
    data class OnboardingCompleted(val firstRun: Boolean) : AppEvent(
        "onboarding_completed",
        mapOf("mode" to if (firstRun) "first_run" else "edit"),
    )

    /** « Plus tard » on the first launch. */
    data object OnboardingPostponed : AppEvent("onboarding_postponed")

    /** « Courses terminées »: the list is closed. */
    data class ListCompleted(val items: Int, val checked: Int) : AppEvent(
        "list_completed",
        mapOf("items" to countRange(items), "checked" to countRange(checked)),
    )

    /** An item added by hand on the list screen. */
    data class ListItemAdded(val source: ItemSource) : AppEvent(
        "list_item_added",
        mapOf("source" to source.value),
    )

    enum class ItemSource(val value: String) { CATALOG("catalog"), FREE_TEXT("free_text") }

    companion object {
        /** Every parameter name an event may carry (checked by the tests). */
        val PARAMETER_NAMES: Set<String> =
            setOf("answered", "items_added", "duration", "mode", "items", "checked", "source")

        fun countRange(count: Int): String = when {
            count <= 0 -> "0"
            count <= 5 -> "1-5"
            count <= 10 -> "6-10"
            count <= 20 -> "11-20"
            else -> "21+"
        }

        fun durationRange(duration: Duration): String = when {
            duration < 1.minutes -> "0-1m"
            duration < 2.minutes -> "1-2m"
            duration < 5.minutes -> "2-5m"
            duration < 10.minutes -> "5-10m"
            else -> "10m+"
        }
    }
}
