package org.override.squeeze.feature.settings.domain.model

data class AppSettings(
    val autoOptimize: Boolean = true,
    val includeDownloads: Boolean = false,
)
