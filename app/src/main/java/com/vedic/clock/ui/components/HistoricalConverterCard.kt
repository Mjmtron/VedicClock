package com.vedic.clock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.calc.AstronomicalEngine
import com.vedic.clock.calc.Panchang
import com.vedic.clock.data.HistoricalDate
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite
import java.util.Locale

private const val SYNODIC_MONTH_DAYS = 29.530588853

@Composable
fun HistoricalConverterCard(
    historicalDate: HistoricalDate,
    currentJd: Double,
    modifier: Modifier = Modifier
) {
    val eventJd = remember(historicalDate) {
        AstronomicalEngine.julianDayFromCalendar(historicalDate.astronomicalYear, 1, 1.0)
    }

    val totalDaysElapsed = currentJd - eventJd
    val yearsAgo = totalDaysElapsed / 365.2425
    val totalTithisElapsed = totalDaysElapsed / (SYNODIC_MONTH_DAYS / 30.0)
    val tithiAtEvent = Panchang.calculateTithi(eventJd)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassOverlay)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "${historicalDate.title} (${historicalDate.sanskritTitle})",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )
        Text(
            text = "Traditional date: ~${historicalDate.bceYear} BCE",
            color = TextMuted,
            fontSize = 12.sp
        )
        Text(
            text = historicalDate.note,
            color = TextMuted,
            fontSize = 12.sp
        )

        StatRow("Years ago", "${String.format(Locale.US, "%,.0f", yearsAgo)} years")
        StatRow("Days elapsed", String.format(Locale.US, "%,.0f", totalDaysElapsed))
        StatRow("Total Tithis elapsed", String.format(Locale.US, "%,.0f", totalTithisElapsed))
        StatRow("Original Tithi", "${tithiAtEvent.name} (${tithiAtEvent.paksha.displayName})")

        Text(
            text = "Note: this uses a nominal Jan-1 anchor for the traditional \"N BCE\" year and a low-precision astronomical model — treat all figures as approximate, consistent with the legendary/traditional nature of these dates.",
            color = TextMuted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AccentCyan, fontSize = 13.sp)
        Text(text = value, color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

