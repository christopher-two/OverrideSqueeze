package org.override.squeeze.core.navigation

data class IncomingImages(
    val uris: List<String>,
    val requestId: Long = System.nanoTime(),
)

enum class InitialDestination {
    Optimize,
    Result,
    Settings,
}
