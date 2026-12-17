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
import com.vedic.clock.data.Festival
import com.vedic.clock.data.FestivalDateBasis
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite

@Composable
fun FestivalListCard(festivals: List<Festival>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(GlassOverlay)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Festival Calendar",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        festivals.forEach { festival ->
            FestivalRow(festival)
        }
    }
}

@Composable
private fun FestivalRow(festival: Festival) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${festival.name} (${festival.sanskritName})",
                color = PrimaryGold,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Text(
                text = dateBasisLabel(festival),
                color = AccentCyan,
                fontSize = 11.sp
            )
        }
        Text(
            text = festival.description,
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}

private fun dateBasisLabel(festival: Festival): String = when (festival.basis) {
    FestivalDateBasis.TITHI -> "${festival.paksha} T${festival.tithi} · ${festival.maas}"
    FestivalDateBasis.SOLAR -> "Solar (Sankranti)"
    FestivalDateBasis.ISLAMIC_LUNAR -> "Hijri calendar"
}
