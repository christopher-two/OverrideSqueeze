package org.override.squeeze.feature.optimize.presentation

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.override.squeeze.R
import org.override.squeeze.core.ui.components.FeatureCard
import org.override.squeeze.core.ui.components.LocalImage
import org.override.squeeze.core.ui.components.ShapeBadge
import org.override.squeeze.core.ui.formatBytes
import org.override.squeeze.core.ui.metadataLabel
import org.override.squeeze.core.ui.theme.AppDimensions
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.OptimizedImage

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OptimizeScreen(
    uiState: OptimizeUiState,
    onIntent: (OptimizeIntent) -> Unit,
    onPickImages: () -> Unit,
    onDismissSheet: () -> Unit,
) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = AppDimensions.screenHorizontal,
                end = AppDimensions.screenHorizontal,
                top = 20.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                CompressHeroCard(
                    isOptimizing = uiState.isOptimizing,
                    onPickImages = onPickImages,
                )
            }
            if (uiState.hasError) {
                item {
                    ErrorCard(
                        message = uiState.errorMessage ?: stringResource(R.string.optimize_failed),
                    )
                }
            }
            uiState.result?.let { result ->
                item {
                    LatestBatchSummaryCard(
                        result = result,
                        onViewResult = { onIntent(OptimizeIntent.ViewResultClicked) },
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            FeatureCard(
                                title = stringResource(R.string.optimize_quality_title),
                                description = stringResource(R.string.optimize_quality_description),
                                icon = Icons.Default.CheckCircle,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                shape = MaterialShapes.Cookie9Sided.toShape(),
                                modifier = Modifier
                                    .width(252.dp)
                                    .heightIn(min = 188.dp),
                            )
                        }
                        item {
                            FeatureCard(
                                title = stringResource(R.string.optimize_speed_title),
                                description = stringResource(R.string.optimize_speed_description),
                                icon = Icons.Default.Speed,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                shape = MaterialShapes.Clover4Leaf.toShape(),
                                modifier = Modifier
                                    .width(252.dp)
                                    .heightIn(min = 188.dp),
                            )
                        }
                        item {
                            FeatureCard(
                                title = stringResource(R.string.optimize_originals_title),
                                description = stringResource(R.string.optimize_originals_description),
                                icon = Icons.Default.Lock,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = MaterialShapes.SoftBurst.toShape(),
                                modifier = Modifier
                                    .width(252.dp)
                                    .heightIn(min = 188.dp),
                            )
                        }
                    }
                }
            }
        }

    uiState.latestBatch?.takeIf { uiState.showResultSheet }?.let { batch ->
        ModalBottomSheet(onDismissRequest = onDismissSheet) {
            OptimizationResultSheet(batch)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CompressHeroCard(
    isOptimizing: Boolean,
    onPickImages: () -> Unit,
) {
    val inProgressDescription = stringResource(R.string.optimize_in_progress)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLargeIncreased)
            .background(MaterialTheme.colorScheme.primary),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 38.dp, y = (-34).dp)
                .size(156.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.10f)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = (-28).dp, y = 36.dp)
                .size(104.dp)
                .clip(MaterialShapes.SoftBurst.toShape())
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.07f)),
        )
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ShapeBadge(
                icon = Icons.Default.AddPhotoAlternate,
                containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = MaterialShapes.Clover4Leaf.toShape(),
                badgeSize = 60.dp,
                iconSize = 30.dp,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(
                        if (isOptimizing) R.string.optimize_in_progress else R.string.optimize_hero_title,
                    ),
                    style = MaterialTheme.typography.headlineMediumEmphasized,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    text = stringResource(R.string.optimize_hero_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                )
            }
            if (isOptimizing) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ContainedLoadingIndicator(
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = inProgressDescription },
                        containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                        indicatorColor = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        text = stringResource(R.string.optimize_pick_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                    )
                }
            } else {
                Button(
                    onClick = onPickImages,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onPrimary,
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 60.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = stringResource(R.string.optimize_pick_action),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        modifier = Modifier.padding(start = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorCard(message: String) {
    Surface(
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Default.Warning, contentDescription = null)
            Text(message, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LatestBatchSummaryCard(
    result: OptimizationResult,
    onViewResult: () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.extraLargeIncreased,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ShapeBadge(
                    icon = Icons.Default.AutoAwesome,
                    containerColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = MaterialShapes.Cookie12Sided.toShape(),
                    badgeSize = 44.dp,
                    iconSize = 22.dp,
                )
                Text(
                    text = stringResource(R.string.optimize_complete_title),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                Text(
                    text = pluralStringResource(R.plurals.optimize_files_optimized, result.filesOptimized, result.filesOptimized),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                Text(
                    text = if (result.spaceRecoveredMb == 0 && result.filesOptimized > 0) {
                        stringResource(R.string.space_under_one_mb) +
                            " " + stringResource(R.string.optimize_saved_label).lowercase()
                    } else {
                        stringResource(R.string.optimize_space_recovered, result.spaceRecoveredMb)
                    },
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
            }
            Button(onClick = onViewResult) {
                Icon(Icons.Default.Assessment, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    text = stringResource(R.string.optimize_view_result_action),
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun OptimizationResultSheet(batch: ImageOptimizationBatch) {
    val pagerState = rememberPagerState(pageCount = { batch.images.size })
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = AppDimensions.screenHorizontal,
            end = AppDimensions.screenHorizontal,
            top = 4.dp,
            bottom = 28.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.optimize_result_title),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                )
                Text(
                    text = pluralStringResource(R.plurals.optimize_result_subtitle, batch.images.size, batch.images.size),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    pageSpacing = 12.dp,
                ) { page ->
                    val image = batch.images[page]
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.extraLargeIncreased)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        LocalImage(
                            uriString = image.optimizedUri,
                            contentDescription = stringResource(
                                R.string.optimize_preview_description,
                                image.originalName,
                            ),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                if (batch.images.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(batch.images.size) { index ->
                            val selected = pagerState.currentPage == index
                            val width by animateDpAsState(
                                targetValue = if (selected) 22.dp else 8.dp,
                                label = "pagerDot",
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .width(width)
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                    ),
                            )
                        }
                    }
                }
            }
        }
        items(batch.images) { image ->
            ImageComparisonItem(image)
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ImageComparisonItem(image: OptimizedImage) {
    val saved = (image.originalBytes - image.optimizedBytes).coerceAtLeast(0)
    val savedPercent = if (image.originalBytes > 0) {
        ((saved * 100) / image.originalBytes).toInt().coerceIn(0, 100)
    } else {
        0
    }
    ElevatedCard(
        shape = MaterialTheme.shapes.extraLargeIncreased,
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = image.originalName,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                ) {
                    Text(
                        text = stringResource(R.string.optimize_saved_percent, savedPercent),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }
            ComparisonRow(
                label = stringResource(R.string.optimize_before_label),
                value = formatBytes(image.originalBytes),
            )
            ComparisonRow(
                label = stringResource(R.string.optimize_after_label),
                value = formatBytes(image.optimizedBytes),
            )
            ComparisonRow(
                label = stringResource(R.string.optimize_saved_label),
                value = formatBytes(saved),
                highlighted = true,
            )
            Text(
                text = stringResource(
                    R.string.optimize_dimensions_value,
                    image.originalWidth,
                    image.originalHeight,
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (image.removedMetadata.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.optimize_metadata_removed),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(image.removedMetadata) { metadata ->
                        AssistChip(onClick = {}, label = { Text(metadataLabel(metadata)) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    value: String,
    highlighted: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = if (highlighted) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )
    }
}
