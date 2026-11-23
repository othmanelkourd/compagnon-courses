package com.compagnon.courses.feature.about

import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import kotlin.experimental.ExperimentalObjCRefinement
import kotlin.native.HiddenFromObjC

/**
 * Koin definitions of « À propos ». Requires `dataModule(...)` (PrivacySettingsRepository).
 *
 * `koinViewModel<PrivacyViewModel>()` on Android, `PrivacyViewModelProvider` on iOS. Hidden from Swift.
 */
@OptIn(ExperimentalObjCRefinement::class)
@HiddenFromObjC
val aboutFeatureModule: Module = module {
    viewModel { PrivacyViewModel(settings = get()) }
}
