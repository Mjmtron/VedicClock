package com.vedic.clock.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.calc.VedicTimeState
import com.vedic.clock.data.Loka
import com.vedic.clock.ui.components.LokaPickerSheet
import com.vedic.clock.ui.components.TimeUnitCard
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.BackgroundNavy
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite
import com.vedic.clock.viewmodel.VedicClockEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeScreen(
    vedicTimeState: VedicTimeState,
    selectedLoka: Loka,
    event: VedicClockEvent?,
    onLokaSelected: (Loka) -> Unit,
    onEventConsumed: () -> Unit
) {
    var showLokaSheet by remember { mutableStateOf(false) }
    var snackbarText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(event) {
        if (event is VedicClockEvent.LokaChanged) {
            snackbarText = "Loka changed to ${event.loka.displayName} — clock speed ×${formatMultiplier(event.loka.multiplier)}"
            onEventConsumed()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Vedic Clock",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
                Text(
                    text = "वेदिक समय",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            }
            Button(
                onClick = { showLokaSheet = true },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = BackgroundNavy)
            ) {
                Icon(imageVector = Icons.Default.Public, contentDescription = null, modifier = Modifier.padding(end = 6.dp))
                Text(text = selectedLoka.displayName, fontWeight = FontWeight.Bold, color = BackgroundNavy)
            }
        }

        Text(
            text = "Current time: ${formatWallClock()}",
            color = AccentCyan,
            fontSize = 13.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
        )

        snackbarText?.let { text ->
            Snackbar(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                containerColor = AccentCyan,
                contentColor = BackgroundNavy
            ) {
                Text(text)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(unitCards(vedicTimeState)) { card ->
                TimeUnitCard(
                    unitName = card.unitName,
                    sanskritSubtitle = card.sanskritSubtitle,
                    progress = card.progress,
                    indexInParent = card.index,
                    unitStartLabel = card.unitStartLabel,
                    ringColor = card.ringColor
                )
            }
        }
    }

    if (showLokaSheet) {
        LokaPickerSheet(
            selectedLoka = selectedLoka,
            onLokaSelected = {
                onLokaSelected(it)
                showLokaSheet = false
            },
            onDismiss = { showLokaSheet = false }
        )
    }
}

private data class UnitCardData(
    val unitName: String,
    val sanskritSubtitle: String,
    val progress: Float,
    val index: Int,
    val unitStartLabel: String,
    val ringColor: androidx.compose.ui.graphics.Color
)

private fun unitCards(state: VedicTimeState): List<UnitCardData> = listOf(
    UnitCardData("Nimesha", "smallest unit · ~0.213s", state.nimesha.progress, state.nimesha.index, msLabel(state.nimesha.unitStartMs), PrimaryGold),
    UnitCardData("Kashtha", "15 Nimesha", state.kashtha.progress, state.kashtha.index, msLabel(state.kashtha.unitStartMs), AccentCyan),
    UnitCardData("Kala", "30 Kashtha", state.kala.progress, state.kala.index, msLabel(state.kala.unitStartMs), PrimaryGold),
    UnitCardData("Muhurta", "48 minutes", state.muhurta.progress, state.muhurta.index, msLabel(state.muhurta.unitStartMs), AccentCyan),
    UnitCardData("Prahara", "3 hours", state.prahara.progress, state.prahara.index, msLabel(state.prahara.unitStartMs), PrimaryGold),
    UnitCardData("Ahoratra", "full day (24h)", state.ahoratra.progress, state.ahoratra.index, msLabel(state.ahoratra.unitStartMs), AccentCyan)
)

private fun msLabel(msSinceMidnight: Long): String {
    val hours = (msSinceMidnight / 3_600_000) % 24
    val minutes = (msSinceMidnight / 60_000) % 60
    val seconds = (msSinceMidnight / 1000) % 60
    return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

private fun formatWallClock(): String {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.US)
    sdf.timeZone = TimeZone.getDefault()
    return sdf.format(Date())
}

private fun formatMultiplier(multiplier: Double): String =
    if (multiplier == multiplier.toLong().toDouble()) multiplier.toLong().toString() else multiplier.toString()
