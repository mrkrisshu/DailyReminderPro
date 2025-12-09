package com.dailyreminderpro.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.dailyreminderpro.MainActivity
import androidx.glance.Image
import androidx.glance.ImageProvider
import com.dailyreminderpro.R

/**
 * Glance widget for quick reminder toggle.
 */
class ReminderWidget : GlanceAppWidget() {
    
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(day = androidx.compose.ui.graphics.Color.White, night = androidx.compose.ui.graphics.Color.DarkGray)
                    .clickable(actionStartActivity<MainActivity>())
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        provider = ImageProvider(R.drawable.ic_notification),
                        contentDescription = "Reminder icon",
                        modifier = GlanceModifier.size(32.dp)
                    )
                    
                    Spacer(modifier = GlanceModifier.width(12.dp))
                    
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "Daily Reminder Pro",
                            style = TextStyle(
                                fontWeight = FontWeight.Bold,
                                color = ColorProvider(day = androidx.compose.ui.graphics.Color.Black, night = androidx.compose.ui.graphics.Color.White)
                            )
                        )
                        Text(
                            text = "Tap to open",
                            style = TextStyle(
                                color = ColorProvider(day = androidx.compose.ui.graphics.Color.Gray, night = androidx.compose.ui.graphics.Color.LightGray)
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Widget receiver for broadcast events.
 */
class ReminderWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ReminderWidget()
}
