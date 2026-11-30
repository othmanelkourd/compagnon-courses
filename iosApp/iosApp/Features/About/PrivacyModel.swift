import Observation
import Shared

/// SwiftUI-facing wrapper around the shared `PrivacyViewModel`: the consent to usage statistics, asked once on
/// « Accueil » and changed in « À propos ».
///
/// Creating the model has no side effect: the Kotlin ViewModel is resolved from Koin on first use. Nothing is asked
/// before the stored answer is read (`askConsent` starts false).
///
/// The ViewModel belongs to `owner`: deinit clears it, which runs `onCleared()` and cancels its `viewModelScope`.
@MainActor
@Observable
final class PrivacyModel {
    private(set) var state = PrivacyUiState(askConsent: false, usageStatistics: false, statisticsAvailable: false)

    @ObservationIgnored private let owner = ViewModelOwner()
    @ObservationIgnored private var viewModel: PrivacyViewModel?

    /// Mirrors the ViewModel state until the calling task is cancelled. Run it from `.task { await model.observe() }`.
    func observe() async {
        for await newState in resolveViewModel().state {
            state = newState
        }
    }

    /// The « Statistiques d'usage » switch of « À propos » (`$model.usageStatistics`).
    var usageStatistics: Bool {
        get { state.usageStatistics }
        set { setUsageStatistics(newValue) }
    }

    /// « Accepter » / « Refuser » on the home card, or the switch of « À propos ».
    func setUsageStatistics(_ enabled: Bool) {
        resolveViewModel().setUsageStatistics(enabled: enabled)
    }

    private func resolveViewModel() -> PrivacyViewModel {
        if let viewModel {
            return viewModel
        }
        let created = PrivacyViewModelProvider().create(owner: owner)
        viewModel = created
        return created
    }

    isolated deinit {
        owner.clear()
    }
}
