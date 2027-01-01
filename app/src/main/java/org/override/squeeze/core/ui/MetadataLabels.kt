package org.override.squeeze.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.override.squeeze.R
import org.override.squeeze.feature.optimize.domain.model.ImageMetadata

@Composable
fun metadataLabel(key: String): String = when (key) {
    ImageMetadata.GPS, "GPS" -> stringResource(R.string.metadata_gps)
    ImageMetadata.CAMERA, "Camera details" -> stringResource(R.string.metadata_camera)
    ImageMetadata.CAPTURE_DATE, "Capture date" -> stringResource(R.string.metadata_capture_date)
    ImageMetadata.EXIF, "EXIF" -> stringResource(R.string.metadata_exif)
    else -> key
}
