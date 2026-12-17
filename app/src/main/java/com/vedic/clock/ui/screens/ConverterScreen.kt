package com.vedic.clock.ui.screens

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.calc.AstronomicalEngine
import com.vedic.clock.data.HistoricalDates
import com.vedic.clock.ui.components.CustomConverterCard
import com.vedic.clock.ui.components.HistoricalConverterCard
import com.vedic.clock.ui.components.YugaKalpaCard
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite

@Composable
fun ConverterScreen() {
    val currentJd = AstronomicalEngine.nowJd()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Historical Tithi Converter",
                color = TextWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
        }

        item {
            CustomConverterCard(currentJd = currentJd)
        }

        item {
            Text(
                text = "Converts legendary/traditional dates to elapsed days, years, and Tithis from today.",
                color = TextMuted,
                fontSize = 13.sp
            )
        }
        items(HistoricalDates.all) { date ->
            HistoricalConverterCard(historicalDate = date, currentJd = currentJd)
        }

        item {
            YugaKalpaCard(currentJd = currentJd)
        }
    }
}
