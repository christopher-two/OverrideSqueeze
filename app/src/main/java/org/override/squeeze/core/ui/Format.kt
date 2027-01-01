package org.override.squeeze.core.ui

fun formatBytes(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576f)
    bytes >= 1_024 -> "%.0f KB".format(bytes / 1_024f)
    else -> "$bytes B"
}
