package com.vedic.clock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.data.Loka
import com.vedic.clock.data.LokaTier
import com.vedic.clock.data.Lokas
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.BackgroundNavy
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite

/**
 * Loka picker showing all 14 traditional Lokas, ordered top (Satyaloka)
 * to bottom (Patala) with Bhuloka/Prithvi — [LokaTier.MIDDLE] — rendered
 * front-and-center between the "Upper Lokas" and "Patalas (Lower
 * Lokas)" section headers, matching the classical cosmology where Earth
 * is the boundary realm between the six heavens above and the seven
 * netherworlds below.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LokaPickerSheet(
    selectedLoka: Loka,
    onLokaSelected: (Loka) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = BackgroundNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Select Loka",
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Text(
                text = "All 14 traditional Lokas, with Prithvi (Bhuloka) centered between the six heavens and the seven Patalas.",
                color = TextMuted,
                fontSize = 13.sp
            )
            Text(
                text = "Only Prithvi (1×) and Swarloka (360×) reflect a real scriptural time ratio — the rest are this app's own illustrative extrapolation.",
                color = TextMuted,
                fontSize = 11.sp
            )

            LazyColumn(
                modifier = Modifier.heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(Lokas.all) { index, loka ->
                    val previousTier = Lokas.all.getOrNull(index - 1)?.tier
                    if (loka.tier != previousTier) {
                        SectionHeader(loka.tier)
                    }
                    LokaRow(
                        loka = loka,
                        isSelected = loka.id == selectedLoka.id,
                        onClick = { onLokaSelected(loka) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(tier: LokaTier) {
    val label = when (tier) {
        LokaTier.UPPER -> "▲ Upper Lokas (faster time)"
        LokaTier.MIDDLE -> "🌍 Bhuloka — Prithvi (center)"
        LokaTier.LOWER -> "▼ Patalas — Lower Lokas (slower time)"
    }
    Text(
        text = label,
        color = AccentCyan,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
    )
}

@Composable
private fun LokaRow(loka: Loka, isSelected: Boolean, onClick: () -> Unit) {
    val isCenter = loka.tier == LokaTier.MIDDLE

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) GlassOverlay else Color.Transparent)
            .border(
                width = if (isCenter) 2.dp else 1.dp,
                color = when {
                    isSelected -> AccentCyan
                    isCenter -> PrimaryGold
                    else -> GlassBorder
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "${loka.displayName} (${loka.sanskritName})",
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = "×${formatMultiplier(loka.multiplier)} speed",
                color = PrimaryGold,
                fontSize = 13.sp
            )
            Text(
                text = loka.description,
                color = TextMuted,
                fontSize = 12.sp
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Selected",
                tint = AccentCyan
            )
        }
    }
}

private fun formatMultiplier(multiplier: Double): String {
    return if (multiplier == multiplier.toLong().toDouble()) {
        multiplier.toLong().toString()
    } else {
        multiplier.toString()
    }
}
