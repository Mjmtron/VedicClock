package com.vedic.clock.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.clock.calc.HinduYear
import com.vedic.clock.calc.PanchangState
import com.vedic.clock.data.Festivals
import com.vedic.clock.ui.components.CelestialSphere3D
import com.vedic.clock.ui.components.FestivalListCard
import com.vedic.clock.ui.components.HinduCalendarInfoCard
import com.vedic.clock.ui.components.NakshatraWheel
import com.vedic.clock.ui.components.PanchangCard
import com.vedic.clock.ui.components.ParallaxStarfield
import com.vedic.clock.ui.theme.BackgroundNavy
import com.vedic.clock.ui.theme.PrimaryGold
import com.vedic.clock.ui.theme.TextWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(panchang: PanchangState) {
    val hinduYear = remember(panchang.jd) { HinduYear.calculate(panchang.jd) }
    // Tier 1 (tilted wheel) vs Tier 3 (true OpenGL 3D sphere)
    var use3DSphere by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        // Tier 2: parallax starfield sits behind everything on this screen.
        ParallaxStarfield(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Hindu Calendar",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }
            item {
                PanchangCard(panchang = panchang)
            }
            item {
                HinduCalendarInfoCard(panchang = panchang, hinduYear = hinduYear)
            }
            item {
                Text(
                    text = "Nakshatra Chakra",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !use3DSphere,
                        onClick = { use3DSphere = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = PrimaryGold, activeContentColor = BackgroundNavy)
                    ) { Text("Tilt Wheel") }
                    SegmentedButton(
                        selected = use3DSphere,
                        onClick = { use3DSphere = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        colors = SegmentedButtonDefaults.colors(activeContainerColor = PrimaryGold, activeContentColor = BackgroundNavy)
                    ) { Text("3D Sphere") }
                }
            }
            item {
                if (use3DSphere) {
                    // Tier 3: real OpenGL ES 3D celestial sphere
                    CelestialSphere3D(
                        currentNakshatraIndex = panchang.nakshatraInfo.nakshatra.index,
                        moonDegreeInWheel = panchang.moonSiderealLongitude
                    )
                } else {
                    // Tier 1: 2D wheel rendered with perspective tilt + drag
                    NakshatraWheel(
                        currentNakshatraIndex = panchang.nakshatraInfo.nakshatra.index,
                        moonDegreeInWheel = panchang.moonSiderealLongitude
                    )
                }
            }
            item {
                FestivalListCard(festivals = Festivals.all)
            }
        }
    }
}
