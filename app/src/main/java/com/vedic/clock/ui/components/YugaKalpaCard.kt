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
import com.vedic.clock.calc.YugaKalpa
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite
import java.util.Locale

@Composable
fun YugaKalpaCard(currentJd: Double, modifier: Modifier = Modifier) {
    val state = remember(currentJd) { YugaKalpa.calculate(currentJd) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassOverlay)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Yugas & Kalpa",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = "Traditional (Puranic) cosmological time cycles — cultural/religious reference, not a scientific claim.",
            color = TextMuted,
            fontSize = 11.sp
        )

        Text(
            text = "Durations",
            color = AccentCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        StatRow("Satya Yuga", formatYearsLong(YugaKalpa.SATYA_YUGA_YEARS))
        StatRow("Treta Yuga", formatYearsLong(YugaKalpa.TRETA_YUGA_YEARS))
        StatRow("Dvapara Yuga", formatYearsLong(YugaKalpa.DVAPARA_YUGA_YEARS))
        StatRow("Kali Yuga", formatYearsLong(YugaKalpa.KALI_YUGA_YEARS))
        StatRow("Mahayuga (all 4)", formatYearsLong(YugaKalpa.MAHAYUGA_YEARS))
        StatRow("Manvantara (71 Mahayugas)", formatYearsLong(YugaKalpa.MANVANTARA_YEARS))
        StatRow("Kalpa (14 Manvantaras)", formatYearsLong(YugaKalpa.KALPA_YEARS))

        Text(
            text = "Current position",
            color = AccentCyan,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Text(
            text = "${YugaKalpa.CURRENT_KALPA_NAME} Kalpa · ${YugaKalpa.CURRENT_MANVANTARA_NAME} Manvantara (7th) · Mahayuga 28 · Kali Yuga",
            color = TextWhite,
            fontSize = 12.sp
        )

        StatRow("Elapsed in this Kali Yuga", formatYearsDouble(state.yearsElapsedInKaliYuga))
        StatRow("Remaining until this Yuga ends", formatYearsDouble(state.yearsRemainingInKaliYuga))
        StatRow("Elapsed in this Kalpa", formatYearsDouble(state.yearsElapsedInCurrentKalpa))
        StatRow("Remaining until this Kalpa ends", formatYearsDouble(state.yearsRemainingInCurrentKalpa))
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(end = 8.dp))
        Text(text = value, color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

private fun formatYearsLong(years: Long): String = "${String.format(Locale.US, "%,d", years)} yrs"

private fun formatYearsDouble(years: Double): String = "${String.format(Locale.US, "%,.0f", years)} yrs"
