package org.override.squeeze.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.Button
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.flow.first
import org.koin.core.context.GlobalContext
import org.override.squeeze.MainActivity
import org.override.squeeze.R
import org.override.squeeze.feature.optimize.domain.usecase.ObserveOptimizationSummary

class OverrideSqueezeWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val summary = runCatching {
            GlobalContext.get().get<ObserveOptimizationSummary>()().first()
        }.getOrNull()
        provideContent {
            WidgetContent(
                appName = context.getString(R.string.app_name),
                recoveredValue = context.getString(
                    R.string.widget_recovered_value,
                    summary?.lastResult?.spaceRecoveredMb ?: 0,
                ),
                recoveredLabel = context.getString(R.string.widget_recovered),
                openLabel = context.getString(R.string.widget_open),
            )
        }
    }
}

@Composable
private fun WidgetContent(
    appName: String,
    recoveredValue: String,
    recoveredLabel: String,
    openLabel: String,
) {
    val background = ColorProvider(android.graphics.Color.rgb(0, 107, 90))
    val onBackground = ColorProvider(android.graphics.Color.WHITE)
    val subtle = ColorProvider(android.graphics.Color.rgb(215, 247, 236))
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(background)
            .padding(16.dp)
            .cornerRadius(24.dp),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.Start,
    ) {
        Text(
            text = appName,
            style = TextStyle(
                color = subtle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
            text = recoveredValue,
            style = TextStyle(
                color = onBackground,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(
            text = recoveredLabel,
            style = TextStyle(color = subtle, fontSize = 12.sp),
        )
        Spacer(GlanceModifier.height(10.dp))
        Button(
            text = openLabel,
            onClick = actionStartActivity<MainActivity>(),
        )
    }
}

class OverrideSqueezeWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = OverrideSqueezeWidget()
}
