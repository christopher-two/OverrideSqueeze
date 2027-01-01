package org.override.squeeze.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.override.squeeze.R
import org.override.squeeze.core.ui.components.FeatureCard
import org.override.squeeze.core.ui.components.ShapeBadge
import org.override.squeeze.core.ui.theme.AppDimensions

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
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
                WorkspaceHero(uiState = uiState)
            }
            item {
                FeaturedOptimizeCard(
                    onClick = { onIntent(HomeIntent.OptimizeClicked) },
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SecondaryActionCard(
                        title = stringResource(R.string.home_result_title),
                        description = stringResource(R.string.home_result_description),
                        actionLabel = stringResource(R.string.home_result_action),
                        icon = Icons.Default.Assessment,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = { onIntent(HomeIntent.ResultClicked) },
                        modifier = Modifier.weight(1f),
                    )
                    SecondaryActionCard(
                        title = stringResource(R.string.home_settings_title),
                        description = stringResource(R.string.home_settings_description),
                        actionLabel = stringResource(R.string.home_settings_action),
                        icon = Icons.Default.Settings,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = { onIntent(HomeIntent.SettingsClicked) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item {
                            FeatureCard(
                                title = stringResource(R.string.home_pipeline_quality_title),
                                description = stringResource(R.string.home_pipeline_quality_description),
                                icon = Icons.Default.CheckCircle,
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                shape = MaterialShapes.Cookie9Sided.toShape(),
                                modifier = Modifier
                                    .width(252.dp)
                                    .heightIn(min = 196.dp),
                            )
                        }
                        item {
                            FeatureCard(
                                title = stringResource(R.string.home_pipeline_speed_title),
                                description = stringResource(R.string.home_pipeline_speed_description),
                                icon = Icons.Default.Speed,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                shape = MaterialShapes.Clover4Leaf.toShape(),
                                modifier = Modifier
                                    .width(252.dp)
                                    .heightIn(min = 196.dp),
                            )
                        }
                        item {
                            FeatureCard(
                                title = stringResource(R.string.home_pipeline_originals_title),
                                description = stringResource(R.string.home_pipeline_originals_description),
                                icon = Icons.Default.Lock,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                shape = MaterialShapes.SoftBurst.toShape(),
                                modifier = Modifier
                                    .width(252.dp)
                                    .heightIn(min = 196.dp),
                            )
                        }
                    }
                }
            }
        }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun WorkspaceHero(uiState: HomeUiState) {
    val recovered = if (uiState.spaceRecoveredMb == 0 && uiState.filesOptimized > 0) {
        stringResource(R.string.space_under_one_mb)
    } else {
        stringResource(R.string.home_recovered_value, uiState.spaceRecoveredMb)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLargeIncreased)
            .background(MaterialTheme.colorScheme.primary),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 42.dp, y = (-36).dp)
                .size(164.dp)
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.10f)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 20.dp, y = 26.dp)
                .size(92.dp)
                .clip(MaterialShapes.SoftBurst.toShape())
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.07f)),
        )
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ShapeBadge(
                    icon = Icons.Default.AutoAwesome,
                    containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.14f),
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = MaterialShapes.Cookie9Sided.toShape(),
                    badgeSize = 44.dp,
                    iconSize = 22.dp,
                )
                Text(
                    text = stringResource(R.string.home_workspace_health),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = recovered,
                    style = MaterialTheme.typography.displaySmallEmphasized,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
                Text(
                    text = stringResource(R.string.home_recovered),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                HeroStatPill(
                    label = stringResource(R.string.home_runs),
                    value = uiState.totalRuns.toString(),
                    modifier = Modifier.weight(1f),
                )
                HeroStatPill(
                    label = stringResource(R.string.home_files),
                    value = uiState.filesOptimized.toString(),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.largeIncreased,
        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f),
        contentColor = MaterialTheme.colorScheme.onPrimary,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLargeEmphasized,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FeaturedOptimizeCard(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(22.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ShapeBadge(
                icon = Icons.Default.AutoAwesome,
                containerColor = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.14f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                shape = MaterialShapes.Clover4Leaf.toShape(),
                badgeSize = 56.dp,
                iconSize = 28.dp,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_optimize_title),
                    style = MaterialTheme.typography.titleLargeEmphasized,
                )
                Text(
                    text = stringResource(R.string.home_optimize_description),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.78f),
                )
                Text(
                    text = stringResource(R.string.home_optimize_action),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SecondaryActionCard(
    title: String,
    description: String,
    actionLabel: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier.heightIn(min = 188.dp),
        shape = MaterialTheme.shapes.extraLargeIncreased,
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor,
        ),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ShapeBadge(
                    icon = icon,
                    containerColor = contentColor.copy(alpha = 0.14f),
                    contentColor = contentColor,
                    shape = MaterialShapes.Cookie12Sided.toShape(),
                    badgeSize = 44.dp,
                    iconSize = 22.dp,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMediumEmphasized,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor.copy(alpha = 0.76f),
            )
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLargeEmphasized,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}
