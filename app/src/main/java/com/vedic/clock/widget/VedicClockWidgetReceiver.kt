package com.vedic.clock.widget

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver

/**
 * System entry point for the widget — registered in AndroidManifest.xml
 * and receives the periodic android.appwidget.action.APPWIDGET_UPDATE
 * broadcasts, delegating actual rendering to [VedicClockWidget].
 */
class VedicClockWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = VedicClockWidget()
}
