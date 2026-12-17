package com.vedic.clock.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback

/**
 * Lets the person tap the "⟳" glyph on the widget to force an immediate
 * Panchang re-render, instead of waiting for the next system-scheduled
 * (~30 minute minimum) update.
 */
class RefreshWidgetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        VedicClockWidget().update(context, glanceId)
    }
}
