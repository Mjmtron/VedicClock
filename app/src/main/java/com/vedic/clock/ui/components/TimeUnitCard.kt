package com.vedic.clock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite

/**
 * Glassmorphic card for one Vedic time unit: name, ring, index count, and
 * the wall-clock time at which the current unit began.
 */
@Composable
fun TimeUnitCard(
    unitName: String,
    sanskritSubtitle: String,
    progress: Float,
    indexInParent: Int,
    unitStartLabel: String,
    ringColor: Color = PrimaryGold,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassOverlay)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = unitName,
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        Text(
            text = sanskritSubtitle,
            color = TextMuted,
            fontSize = 12.sp
        )

        VedicTimeRing(
            label = unitName,
            progress = progress,
            ringColor = ringColor,
            modifier = Modifier.size(110.dp)
        )

        Text(
            text = "#$indexInParent this cycle",
            color = AccentCyan,
            fontSize = 12.sp
        )
        Text(
            text = "started $unitStartLabel",
            color = TextMuted,
            fontSize = 11.sp
        )
    }
}

