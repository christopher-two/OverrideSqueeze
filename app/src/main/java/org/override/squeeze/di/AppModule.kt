package org.override.squeeze.di

import org.koin.core.module.Module

val appModules: List<Module> = listOf(
    coreDataModule,
    settingsModule,
    optimizeModule,
    presentationModule,
)
