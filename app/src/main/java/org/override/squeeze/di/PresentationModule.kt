package org.override.squeeze.di

import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.override.squeeze.feature.home.presentation.HomeViewModel
import org.override.squeeze.feature.optimize.presentation.OptimizeViewModel
import org.override.squeeze.feature.result.presentation.ResultViewModel
import org.override.squeeze.feature.settings.presentation.SettingsViewModel

val presentationModule = module {
    viewModel { HomeViewModel(get()) }
    viewModel { OptimizeViewModel(get(), get(), get(), get()) }
    viewModel { ResultViewModel(get(), get()) }
    viewModel { SettingsViewModel(get(), get(), get()) }
}
