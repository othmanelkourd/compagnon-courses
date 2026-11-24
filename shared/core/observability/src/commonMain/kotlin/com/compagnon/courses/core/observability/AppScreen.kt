package com.compagnon.courses.core.observability

/** The screens reported to usage statistics (`screen_view`). */
enum class AppScreen(val screenName: String) {
    HOME("home"),
    QUESTIONNAIRE("questionnaire"),
    LIST("list"),
    ABOUT("about"),
    LICENSES("licenses"),

    // « Mon foyer », first launch and edit, one screen per step.
    ONBOARDING_WELCOME("onboarding_welcome"),
    ONBOARDING_OVERVIEW("onboarding_overview"),
    ONBOARDING_HOUSEHOLD("onboarding_household"),
    ONBOARDING_DIET("onboarding_diet"),
    ONBOARDING_AVOID("onboarding_avoid"),
    ONBOARDING_ESSENTIALS("onboarding_essentials"),
    ONBOARDING_RECURRING("onboarding_recurring"),
    ONBOARDING_RHYTHM("onboarding_rhythm"),
    ONBOARDING_RECAP("onboarding_recap"),
}
