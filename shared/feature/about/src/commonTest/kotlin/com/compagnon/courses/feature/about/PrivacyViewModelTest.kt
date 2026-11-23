package com.compagnon.courses.feature.about

import com.compagnon.courses.core.data.PrivacySettingsRepository
import com.compagnon.courses.core.data.UsageConsent
import com.compagnon.courses.core.database.createDatabase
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
        val viewModel = PrivacyViewModel(settings)

        assertEquals(PrivacyUiState(askConsent = true), viewModel.state.first { it.askConsent })
    }

    @Test
    fun acceptingTurnsTheSwitchOnAndHidesTheCard() = runTest {
        val viewModel = PrivacyViewModel(settings)
        viewModel.state.first { it.askConsent }

        viewModel.setUsageStatistics(true)

        assertEquals(PrivacyUiState(usageStatistics = true), viewModel.state.value)
        assertEquals(UsageConsent.GRANTED, settings.observeUsageConsent().first { it != UsageConsent.UNKNOWN })
    }

    @Test
    fun refusingIsRememberedAndCanBeChangedLater() = runTest {
        PrivacyViewModel(settings).setUsageStatistics(false)
        assertEquals(UsageConsent.DENIED, settings.observeUsageConsent().first { it != UsageConsent.UNKNOWN })

        val later = PrivacyViewModel(settings)
        assertEquals(PrivacyUiState(), later.state.first { !it.askConsent })
        later.setUsageStatistics(true)
        assertEquals(UsageConsent.GRANTED, settings.observeUsageConsent().first { it == UsageConsent.GRANTED })
    }
}
