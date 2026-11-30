package com.compagnon.courses.core.data

import app.cash.turbine.test
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PrivacySettingsRepositoryTest {

    @Test
    fun usageConsentIsUnknownUntilAnsweredThenFollowsTheAnswer() = runTest {
        val data = TestData(StandardTestDispatcher(testScheduler))
        val privacy = PrivacySettingsRepository(data.database, data.clock, data.context)

        privacy.observeUsageConsent().test {
            assertEquals(UsageConsent.UNKNOWN, awaitItem())
            privacy.setUsageConsent(granted = true)
            assertEquals(UsageConsent.GRANTED, awaitItem())
            privacy.setUsageConsent(granted = false)
            assertEquals(UsageConsent.DENIED, awaitItem())
        }
        val row = data.database.appSettingsQueries.selectSettings().executeAsOne()
        assertEquals(data.clock.now().toEpochMilliseconds(), row.consent_updated_at)
    }

    @Test
    fun answeringTheSameTwiceEmitsOnce() = runTest {
        val data = TestData(StandardTestDispatcher(testScheduler))
        val privacy = PrivacySettingsRepository(data.database, data.clock, data.context)

        privacy.observeUsageConsent().test {
            assertEquals(UsageConsent.UNKNOWN, awaitItem())
            privacy.setUsageConsent(granted = false)
            assertEquals(UsageConsent.DENIED, awaitItem())
            privacy.setUsageConsent(granted = false)
            expectNoEvents()
        }
    }
}
