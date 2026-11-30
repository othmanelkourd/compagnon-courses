package com.compagnon.courses.core.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.compagnon.courses.core.database.CompagnonDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC
import kotlin.time.Clock

/** The answer to « Statistiques d'usage ». Crash reports do not depend on it. */
enum class UsageConsent {
    /** Not asked yet: nothing is collected, the home screen asks. */
    UNKNOWN,
    GRANTED,
    DENIED,
}

/** The user's privacy choices (`app_settings`, a single row), on the device only. */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
class PrivacySettingsRepository(
    private val database: CompagnonDatabase,
    private val clock: Clock = Clock.System,
    private val context: CoroutineContext = Dispatchers.Default,
) {
    private val queries get() = database.appSettingsQueries

    fun observeUsageConsent(): Flow<UsageConsent> = queries.selectSettings().asFlow().mapToOneOrNull(context)
        .map { row ->
            when (row?.analytics_consent) {
                null -> UsageConsent.UNKNOWN
                0L -> UsageConsent.DENIED
                else -> UsageConsent.GRANTED
            }
        }
        .distinctUntilChanged()

    /** Accepts or refuses usage statistics; it can be changed at any time in « À propos ». */
    suspend fun setUsageConsent(granted: Boolean) = withContext(context) {
        queries.setAnalyticsConsent(consent = if (granted) 1L else 0L, updatedAt = clock.now().toEpochMilliseconds())
    }
}
