package com.compagnon.courses.feature.about

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.compagnon.courses.core.data.PrivacySettingsRepository
import com.compagnon.courses.core.data.UsageConsent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/**
 * The privacy choices.
 *
 * @property askConsent show the home card « Aider à améliorer Ocimio ? » (not answered yet).
 * @property usageStatistics the « Statistiques d'usage » switch of « À propos »: on only once accepted.
 */
data class PrivacyUiState(
    val askConsent: Boolean = false,
    val usageStatistics: Boolean = false,
)

/**
 * Consent to usage statistics: asked once on the home screen (« Accepter » and « Refuser » weigh the same), changed
 * at any time in « À propos ». Nothing is asked before the stored answer is read.
 *
 * Failures are logged and leave the last state; this ViewModel never throws (hence the generic catches).
 */
@Suppress("TooGenericExceptionCaught")
class PrivacyViewModel(private val settings: PrivacySettingsRepository) : ViewModel() {

    private val _state = MutableStateFlow(PrivacyUiState())
    val state: StateFlow<PrivacyUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                settings.observeUsageConsent().collect { consent ->
                    _state.value = PrivacyUiState(
                        askConsent = consent == UsageConsent.UNKNOWN,
                        usageStatistics = consent == UsageConsent.GRANTED,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.e(e) { "Privacy settings could not be read" }
            }
        }
    }

    /** « Accepter » / « Refuser » on the home card, or the switch of « À propos ». */
    fun setUsageStatistics(enabled: Boolean) {
        _state.value = PrivacyUiState(askConsent = false, usageStatistics = enabled)
        viewModelScope.launch {
            try {
                settings.setUsageConsent(granted = enabled)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                log.e(e) { "Usage statistics choice could not be saved" }
            }
        }
    }

    private companion object {
        val log = Logger.withTag("PrivacyViewModel")
    }
}
