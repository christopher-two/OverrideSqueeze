package org.override.squeeze.feature.optimize.presentation

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.override.squeeze.R
import org.override.squeeze.core.ui.theme.AppDimensions
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch
import org.override.squeeze.feature.optimize.domain.model.OptimizedImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptimizeScreen(
    uiState: OptimizeUiState,
    onIntent: (OptimizeIntent) -> Unit,
    onPickImages: () -> Unit,
    onDismissSheet: () -> Unit,
) {
    val inProgressDescription = stringResource(R.string.optimize_in_progress)
    Surface(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(AppDimensions.screenHorizontal),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(Modifier.height(32.dp))
                Text(stringResource(R.string.optimize_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.optimize_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = onPickImages,
                    enabled = !uiState.isOptimizing,
                    modifier = Modifier.size(176.dp),
                    shape = RoundedCornerShape(28.dp),
                    contentPadding = PaddingValues(20.dp),
                ) {
                    if (uiState.isOptimizing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(32.dp)
                                .semantics { contentDescription = inProgressDescription },
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 3.dp,
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(38.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(stringResource(R.string.optimize_pick_action))
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    stringResource(R.string.optimize_pick_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.weight(1f))
                if (uiState.isOptimizing) {
                    Text(inProgressDescription, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (uiState.hasError) {
                    Text(
                        uiState.errorMessage ?: stringResource(R.string.optimize_failed),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
            }
            uiState.latestBatch?.takeIf { uiState.showResultSheet }?.let { batch ->
                ModalBottomSheet(onDismissRequest = onDismissSheet) {
                    OptimizationResultSheet(batch)
                }
            }
        }
    }
}

@Composable
private fun OptimizationResultSheet(batch: ImageOptimizationBatch) {
    val pagerState = rememberPagerState(pageCount = { batch.images.size })
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = AppDimensions.screenHorizontal, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(AppDimensions.item),
    ) {
        item {
            Text(stringResource(R.string.optimize_result_title), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(R.string.optimize_result_subtitle, batch.images.size),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth().height(220.dp),
                pageSpacing = 12.dp,
            ) { page ->
                OptimizedImagePreview(batch.images[page], Modifier.fillMaxWidth())
            }
        }
        item {
            Text(stringResource(R.string.optimize_comparison_title), style = MaterialTheme.typography.titleLarge)
        }
        items(batch.images) { image ->
            ImageComparisonItem(image)
        }
        item {
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ImageComparisonItem(image: OptimizedImage) {
    val saved = image.originalBytes - image.optimizedBytes
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(AppDimensions.content), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(image.originalName, style = MaterialTheme.typography.titleMedium)
            ComparisonRow(
                stringResource(R.string.optimize_before_label),
                formatBytes(image.originalBytes),
            )
            ComparisonRow(
                stringResource(R.string.optimize_after_label),
                formatBytes(image.optimizedBytes),
            )
            ComparisonRow(
                stringResource(R.string.optimize_saved_label),
                formatBytes(saved.coerceAtLeast(0)),
            )
            Text(
                stringResource(R.string.optimize_dimensions_value, image.originalWidth, image.originalHeight),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(stringResource(R.string.optimize_metadata_removed), style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(image.removedMetadata) { metadata ->
                    androidx.compose.material3.AssistChip(onClick = {}, label = { Text(metadata) })
                }
            }
        }
    }
}

@Composable
private fun ComparisonRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun OptimizedImagePreview(image: OptimizedImage, modifier: Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<Bitmap?>(null, image.optimizedUri) {
        value = when (Uri.parse(image.optimizedUri).scheme) {
            "file" -> File(Uri.parse(image.optimizedUri).path.orEmpty()).inputStream().use {
                BitmapFactory.decodeStream(it)
            }
            else -> context.contentResolver.openInputStream(Uri.parse(image.optimizedUri))?.use {
                BitmapFactory.decodeStream(it)
            }
        }
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        bitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = stringResource(R.string.optimize_preview_description, image.originalName),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } ?: CircularProgressIndicator()
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1_048_576 -> "%.1f MB".format(bytes / 1_048_576f)
    bytes >= 1_024 -> "%.0f KB".format(bytes / 1_024f)
    else -> "$bytes B"
}
