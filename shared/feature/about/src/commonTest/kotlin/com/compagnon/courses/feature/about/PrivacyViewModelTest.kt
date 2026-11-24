package com.compagnon.courses.feature.about

import com.compagnon.courses.core.data.PrivacySettingsRepository
import com.compagnon.courses.core.data.UsageConsent
import com.compagnon.courses.core.database.createDatabase
import com.compagnon.courses.core.observability.Analytics
import com.compagnon.courses.core.testing.RecordingAnalyticsSink
import com.compagnon.courses.core.testing.TestClock
import com.compagnon.courses.core.testing.createInMemoryDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalCoroutinesApi::class)
class PrivacyViewModelTest {

    private val settings = PrivacySettingsRepository(createDatabase(createInMemoryDriver()), TestClock())
    private val analytics = Analytics(RecordingAnalyticsSink())

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun nothingIsAskedBeforeTheStoredAnswerIsRead() {
        assertFalse(PrivacyUiState().askConsent)
        assertFalse(PrivacyUiState().usageStatistics)
    }

    @Test
    fun theHomeCardAsksUntilAnswered() = runTest {
        val viewModel = PrivacyViewModel(settings, analytics)

        assertEquals(
            PrivacyUiState(askConsent = true, statisticsAvailable = true),
            viewModel.state.first { it.askConsent },
        )
    }

    @Test
    fun acceptingTurnsTheSwitchOnAndHidesTheCard() = runTest {
        val viewModel = PrivacyViewModel(settings, analytics)
        viewModel.state.first { it.askConsent }

        viewModel.setUsageStatistics(true)

        assertEquals(PrivacyUiState(usageStatistics = true, statisticsAvailable = true), viewModel.state.value)
        assertEquals(UsageConsent.GRANTED, settings.observeUsageConsent().first { it != UsageConsent.UNKNOWN })
    }

    @Test
    fun refusingIsRememberedAndCanBeChangedLater() = runTest {
        PrivacyViewModel(settings, analytics).setUsageStatistics(false)
        assertEquals(UsageConsent.DENIED, settings.observeUsageConsent().first { it != UsageConsent.UNKNOWN })

        val later = PrivacyViewModel(settings, analytics)
        assertEquals(PrivacyUiState(statisticsAvailable = true), later.state.first { !it.askConsent })
        later.setUsageStatistics(true)
        assertEquals(UsageConsent.GRANTED, settings.observeUsageConsent().first { it == UsageConsent.GRANTED })
    }

    @Test
    fun withoutFirebaseNothingIsAsked() = runTest {
        val viewModel = PrivacyViewModel(settings, Analytics.NONE)

        viewModel.setUsageStatistics(false)
        PrivacyViewModel(settings, Analytics.NONE).setUsageStatistics(false)

        assertFalse(PrivacyViewModel(settings).state.value.askConsent)
        assertFalse(viewModel.state.value.statisticsAvailable)
    }
}
