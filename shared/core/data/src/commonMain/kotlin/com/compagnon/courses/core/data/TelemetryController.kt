package com.compagnon.courses.core.data

import com.compagnon.courses.core.observability.Analytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/**
 * Keeps usage statistics in line with the stored consent: off until « Accepter », and again after « Refuser » or the
 * switch of « À propos ». Started by the apps at launch, with the [CatalogUpdater]. Crash reports do not depend on it.
 */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
class TelemetryController(
    private val privacy: PrivacySettingsRepository,
    private val analytics: Analytics,
    private val appScope: CoroutineScope,
) {
    private var job: Job? = null

    /** Idempotent. */
    fun start() {
        if (job != null || !analytics.isAvailable) return
        job = appScope.launch {
            privacy.observeUsageConsent().collect { consent ->
                analytics.setCollectionEnabled(consent == UsageConsent.GRANTED)
            }
        }
    }
}
