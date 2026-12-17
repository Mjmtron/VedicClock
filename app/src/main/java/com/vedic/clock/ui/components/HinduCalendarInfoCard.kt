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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.calc.HinduYearState
import com.vedic.clock.calc.PanchangState
import com.vedic.clock.data.HinduMonths
import com.vedic.clock.data.SamvatsaraNames
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite

/**
 * Shows every Hindu month name (current one highlighted) with an Adhik
 * Maas explainer, plus the current Hindu-calendar "year name" info:
 * the 60-year Samvatsara cycle name, Vikram Samvat, and Shaka Samvat —
 * along with the full 60-name cycle for reference.
 */
@Composable
fun HinduCalendarInfoCard(
    panchang: PanchangState,
    hinduYear: HinduYearState,
    modifier: Modifier = Modifier
) {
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
            text = "Hindu Months",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        MonthsGrid(currentMonth = panchang.maas)

        Text(
            text = if (panchang.isAdhikMaas) {
                "This month is Adhik Maas — an intercalary 13th lunar month, inserted roughly every 2-3 years so the luni-solar calendar stays aligned with the solar year."
            } else {
                "Adhik Maas is an extra ('leap') lunar month inserted roughly every 2-3 years, whenever a lunar month doesn't contain a solar sign transition (Sankranti). The current month is not Adhik."
            },
            color = if (panchang.isAdhikMaas) PrimaryGold else TextMuted,
            fontSize = 12.sp
        )

        Text(
            text = "Hindu Year",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )

        YearStatRow("Samvatsara (current year name)", hinduYear.samvatsaraName)
        YearStatRow("Vikram Samvat", hinduYear.vikramSamvat.toString())
        YearStatRow("Shaka Samvat", hinduYear.shakaSamvat.toString())

        Text(
            text = "All 60 Samvatsara names (60-year cycle, current in bold gold above):",
            color = TextMuted,
            fontSize = 11.sp
        )
        Text(
            text = SamvatsaraNames.names.joinToString(separator = ", "),
            color = TextMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun MonthsGrid(currentMonth: String) {
    // Simple 3-per-row text wrapping via nested Rows (avoids depending on
    // FlowRow's experimental/stable status across Compose Foundation
    // versions).
    HinduMonths.namesInYearOrder.chunked(3).forEach { rowMonths ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            rowMonths.forEach { month ->
                val isCurrent = month == currentMonth
                Text(
                    text = month,
                    color = if (isCurrent) PrimaryGold else TextMuted,
                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f)
                )
            }
            // pad the row if it has fewer than 3 items, so alignment stays consistent
            repeat(3 - rowMonths.size) {
                Text(text = "", modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun YearStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AccentCyan, fontSize = 12.sp, modifier = Modifier.padding(end = 8.dp))
        Text(text = value, color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}
