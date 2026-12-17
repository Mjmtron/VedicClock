package com.vedic.clock.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.background
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.vedic.clock.MainActivity
import com.vedic.clock.calc.AstronomicalEngine
import com.vedic.clock.calc.Panchang
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextWhite

// A translucent near-black scrim behind the content. This is the fix for
// the "text not visible" complaint: the old widget had NO background at
// all, so any muted/gray text disappeared on light wallpapers. A dark
// scrim guarantees every text color below stays readable regardless of
// what's behind the widget, while staying subtle enough to still read as
// "on the home screen" rather than an opaque card.
private val WidgetScrim = Color(0xCC0A0E27) // background_navy @ ~80% alpha

// Replaces the old #888888 TextMuted, which was too low-contrast even on
// its own dark app background, let alone directly on a wallpaper. This is
// lighter and used only against WidgetScrim.
private val WidgetSecondaryText = Color(0xFFC9CDE0)

/**
 * Home-screen widget, built with Jetpack Glance.
 *
 * IMPORTANT — sizing: the widget now declares a small default footprint
 * (2x1 cells) and uses SizeMode.Responsive with two explicit layouts, so
 * it only takes the space it actually needs at small sizes instead of
 * forcing a fixed 3x2 block. See `vedic_clock_widget_info.xml`.
 *
 * IMPORTANT — legibility: a translucent scrim now sits behind the content
 * (see [WidgetScrim]) so text stays readable on any wallpaper. All text
 * colors were re-checked for contrast against that scrim.
 *
 * IMPORTANT — update cadence: widgets can't run a live 100ms ticker the
 * way the in-app screens do; Android throttles/coalesces widget updates
 * system-wide (effectively a ~30 minute minimum even if a shorter
 * `updatePeriodMillis` is requested — see `vedic_clock_widget_info.xml`).
 * So instead of the fast-moving Vedic time rings, this widget shows the
 * daily Panchang (Tithi/Nakshatra/Paksha/Maas/Moon phase), which only
 * changes a handful of times a day anyway, plus a manual "⟳" refresh
 * action and a tap-to-open action that launches the app.
 */
class VedicClockWidget : GlanceAppWidget() {

    override val sizeMode = SizeMode.Responsive(
        setOf(
            DpSize(110.dp, 60.dp),   // Compact: title + tithi/nakshatra only
            DpSize(180.dp, 110.dp)   // Expanded: adds maas + moon phase
        )
    )

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val panchang = Panchang.calculate(AstronomicalEngine.nowJd())
        val openAppIntent = Intent(context, MainActivity::class.java)

        provideContent {
            WidgetContent(
                tithiLabel = "${panchang.tithi.name} (${panchang.tithi.paksha.displayName})",
                nakshatraLabel = panchang.nakshatraInfo.nakshatra.name,
                maasLabel = panchang.maas + if (panchang.isAdhikMaas) " (Adhik)" else "",
                moonPhaseLabel = panchang.moonPhase.phaseName.displayName,
                openAppIntent = openAppIntent
            )
        }
    }
}

@Composable
private fun WidgetContent(
    tithiLabel: String,
    nakshatraLabel: String,
    maasLabel: String,
    moonPhaseLabel: String,
    openAppIntent: Intent
) {
    val size = LocalSize.current
    val isCompact = size.height < 90.dp

    Column(
        modifier = GlanceModifier
            .wrapContentHeight()
            .fillMaxWidth()
            .background(WidgetScrim)
            .cornerRadius(16.dp)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .clickable(actionStartActivity(openAppIntent)),
        horizontalAlignment = Alignment.Start
    ) {
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = "Vedic Clock",
                style = TextStyle(
                    color = ColorProvider(PrimaryGold),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                modifier = GlanceModifier.defaultWeight()
            )
            Text(
                text = "⟳",
                style = TextStyle(
                    color = ColorProvider(AccentCyan),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                modifier = GlanceModifier.clickable(actionRunCallback<RefreshWidgetAction>())
            )
        }

        Spacer(modifier = GlanceModifier.height(4.dp))

        Text(
            text = tithiLabel,
            style = TextStyle(color = ColorProvider(TextWhite), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        )
        Text(
            text = nakshatraLabel,
            style = TextStyle(color = ColorProvider(AccentCyan), fontSize = 11.sp)
        )

        // Only shown once the widget is resized/large enough to fit it —
        // this is what keeps the compact size genuinely compact instead of
        // always reserving room for four lines of text.
        if (!isCompact) {
            Spacer(modifier = GlanceModifier.height(2.dp))
            Text(
                text = maasLabel,
                style = TextStyle(color = ColorProvider(WidgetSecondaryText), fontSize = 10.sp)
            )
            Text(
                text = moonPhaseLabel,
                style = TextStyle(color = ColorProvider(WidgetSecondaryText), fontSize = 10.sp)
            )
        }
    }
}
