package com.vedic.clock.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.calc.AstronomicalEngine
import com.vedic.clock.calc.Panchang
import com.vedic.clock.calc.PanchangState
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.BackgroundNavy
import com.vedic.clock.ui.theme.GlassBorder
import com.vedic.clock.ui.theme.GlassOverlay
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.ui.theme.TextWhite
import java.util.Locale

private const val SYNODIC_MONTH_DAYS = 29.530588853
private const val SOLAR_YEAR_DAYS = 365.2425

private enum class ConverterMode { DATE_TO_INFO, OFFSET_TO_DATE }

private data class CustomResult(
    val dateLabel: String,
    val jd: Double,
    val panchang: PanchangState,
    val daysFromNow: Double // positive = that date is in the future, negative = in the past
)

/**
 * CustomConverterCard
 * ====================
 * Lets the person do their own date/Tithi conversions, instead of only
 * the 4 pre-loaded historical dates:
 *  - "Date → Info" mode: type any calendar date (with a BCE/CE toggle)
 *    and see its full Panchang plus how many days/years/Tithis separate
 *    it from today.
 *  - "Offset → Date" mode: type "N days/years ago/from now" and see which
 *    calendar date that lands on, plus that date's Panchang.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomConverterCard(currentJd: Double, modifier: Modifier = Modifier) {
    var mode by remember { mutableStateOf(ConverterMode.DATE_TO_INFO) }

    // Mode 1 inputs
    var yearText by remember { mutableStateOf("2000") }
    var isBce by remember { mutableStateOf(false) }
    var monthText by remember { mutableStateOf("1") }
    var dayText by remember { mutableStateOf("1") }

    // Mode 2 inputs
    var amountText by remember { mutableStateOf("100") }
    var unitIsYears by remember { mutableStateOf(true) }
    var directionIsPast by remember { mutableStateOf(true) }

    var result by remember { mutableStateOf<CustomResult?>(null) }
    var errorText by remember { mutableStateOf<String?>(null) }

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
            text = "Your Own Conversion",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = "Enter any date to see its Panchang, or enter an offset to find the matching date.",
            color = TextMuted,
            fontSize = 12.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = mode == ConverterMode.DATE_TO_INFO,
                onClick = { mode = ConverterMode.DATE_TO_INFO; result = null; errorText = null },
                label = { Text("Enter a Date") }
            )
            FilterChip(
                selected = mode == ConverterMode.OFFSET_TO_DATE,
                onClick = { mode = ConverterMode.OFFSET_TO_DATE; result = null; errorText = null },
                label = { Text("Years/Days Ago") }
            )
        }

        if (mode == ConverterMode.DATE_TO_INFO) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Year") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = customFieldColors()
                )
                Spacer(modifier = Modifier.width(4.dp))
                FilterChip(
                    selected = isBce,
                    onClick = { isBce = !isBce },
                    label = { Text(if (isBce) "BCE" else "CE") }
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = monthText,
                    onValueChange = { monthText = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("Month (1-12)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = customFieldColors()
                )
                OutlinedTextField(
                    value = dayText,
                    onValueChange = { dayText = it.filter { ch -> ch.isDigit() }.take(2) },
                    label = { Text("Day (1-31)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = customFieldColors()
                )
            }

            Button(
                onClick = {
                    errorText = null
                    val year = yearText.toIntOrNull()
                    val month = monthText.toIntOrNull()
                    val day = dayText.toIntOrNull()
                    if (year == null || month == null || day == null || month !in 1..12 || day !in 1..31) {
                        errorText = "Enter a valid year, month (1-12), and day (1-31)."
                        result = null
                        return@Button
                    }
                    val astronomicalYear = if (isBce) -(year - 1) else year
                    val jd = AstronomicalEngine.julianDayFromCalendar(astronomicalYear, month, day.toDouble())
                    val label = "$month/$day/${yearText}${if (isBce) " BCE" else " CE"}"
                    result = CustomResult(
                        dateLabel = label,
                        jd = jd,
                        panchang = Panchang.calculate(jd),
                        daysFromNow = jd - currentJd
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = BackgroundNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Calculate", fontWeight = FontWeight.Bold, color = BackgroundNavy)
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Amount") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    colors = customFieldColors()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = unitIsYears,
                    onClick = { unitIsYears = true },
                    label = { Text("Years") }
                )
                FilterChip(
                    selected = !unitIsYears,
                    onClick = { unitIsYears = false },
                    label = { Text("Days") }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = directionIsPast,
                    onClick = { directionIsPast = true },
                    label = { Text("Ago (past)") }
                )
                FilterChip(
                    selected = !directionIsPast,
                    onClick = { directionIsPast = false },
                    label = { Text("From now (future)") }
                )
            }

            Button(
                onClick = {
                    errorText = null
                    val amount = amountText.toDoubleOrNull()
                    if (amount == null || amount < 0.0) {
                        errorText = "Enter a valid non-negative amount."
                        result = null
                        return@Button
                    }
                    val offsetDays = if (unitIsYears) amount * SOLAR_YEAR_DAYS else amount
                    val targetJd = if (directionIsPast) currentJd - offsetDays else currentJd + offsetDays
                    val calDate = AstronomicalEngine.calendarDateFromJulianDay(targetJd)
                    val label = "${calDate.month}/${calDate.day.toInt()}/${AstronomicalEngine.formatAstronomicalYear(calDate.year)}"
                    result = CustomResult(
                        dateLabel = label,
                        jd = targetJd,
                        panchang = Panchang.calculate(targetJd),
                        daysFromNow = targetJd - currentJd
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold, contentColor = BackgroundNavy),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Find Date", fontWeight = FontWeight.Bold, color = BackgroundNavy)
            }
        }

        errorText?.let { err ->
            Text(text = err, color = AccentCyan, fontSize = 12.sp)
        }

        result?.let { r ->
            Spacer(modifier = Modifier.height(2.dp))
            CustomResultDisplay(r)
        }
    }
}

@Composable
private fun CustomResultDisplay(result: CustomResult) {
    val absDays = kotlin.math.abs(result.daysFromNow)
    val absYears = absDays / SOLAR_YEAR_DAYS
    val absTithis = absDays / (SYNODIC_MONTH_DAYS / 30.0)
    val tense = if (result.daysFromNow >= 0) "from now" else "ago"

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Result: ${result.dateLabel}",
            color = TextWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )
        ResultRow("Days $tense", String.format(Locale.US, "%,.0f", absDays))
        ResultRow("Years $tense", String.format(Locale.US, "%,.1f", absYears))
        ResultRow("Tithis $tense", String.format(Locale.US, "%,.0f", absTithis))
        ResultRow("Tithi", "${result.panchang.tithi.name} (${result.panchang.tithi.paksha.displayName} Paksha)")
        ResultRow("Nakshatra", "${result.panchang.nakshatraInfo.nakshatra.name} · Pada ${result.panchang.nakshatraInfo.pada}")
        ResultRow("Maas", result.panchang.maas + if (result.panchang.isAdhikMaas) " (Adhik)" else "")
        ResultRow("Moon Phase", "${result.panchang.moonPhase.phaseName.displayName} (${String.format(Locale.US, "%.0f", result.panchang.moonPhase.illuminationPercent)}%)")
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AccentCyan, fontSize = 12.sp, modifier = Modifier.padding(end = 8.dp))
        Text(text = value, color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
private fun customFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextWhite,
    unfocusedTextColor = TextWhite,
    focusedBorderColor = AccentCyan,
    unfocusedBorderColor = GlassBorder,
    focusedLabelColor = AccentCyan,
    unfocusedLabelColor = TextMuted,
    cursorColor = PrimaryGold
)
