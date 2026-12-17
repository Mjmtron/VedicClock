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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.calc.PanchangState
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite
import kotlin.math.roundToInt

@Composable
fun PanchangCard(panchang: PanchangState, modifier: Modifier = Modifier) {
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
            text = "Today's Panchangam",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        PanchangRow("Tithi", "${panchang.tithi.name} (${panchang.tithi.numberInPaksha}/15, ${panchang.tithi.paksha.displayName} Paksha)")
        PanchangRow("Nakshatra", "${panchang.nakshatraInfo.nakshatra.name} · Pada ${panchang.nakshatraInfo.pada}")
        PanchangRow("Maas", panchang.maas + if (panchang.isAdhikMaas) " (Adhik)" else "")
        PanchangRow("Paksha", panchang.tithi.paksha.displayName)

        if (panchang.isAdhikMaas) {
            Text(
                text = "⚠ This lunar month is flagged as Adhik Maas (intercalary).",
                color = PrimaryGold,
                fontSize = 12.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "Moon Phase", color = TextMuted, fontSize = 13.sp)
                Text(
                    text = panchang.moonPhase.phaseName.displayName,
                    color = AccentCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "Illumination", color = TextMuted, fontSize = 13.sp)
                Text(
                    text = "${panchang.moonPhase.illuminationPercent.roundToInt()}%",
                    color = PrimaryGold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun PanchangRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextMuted, fontSize = 14.sp)
        Text(text = value, color = TextWhite, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}
