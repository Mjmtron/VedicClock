package com.vedic.clock.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Title: 24sp bold, Label: 16sp medium, Value: 18sp bold (gold), Timestamp: 14sp muted
val VedicTitleStyle = TextStyle(
    fontSize = 24.sp,
    fontWeight = FontWeight.Bold,
    color = TextWhite
)

val VedicLabelStyle = TextStyle(
    fontSize = 16.sp,
    fontWeight = FontWeight.Medium,
    color = TextMuted
)

val VedicValueStyle = TextStyle(
    fontSize = 18.sp,
    fontWeight = FontWeight.Bold
)

val VedicTimestampStyle = TextStyle(
    fontSize = 14.sp,
    fontWeight = FontWeight.Normal,
    color = TextMuted
)

val Typography = Typography(
    titleLarge = VedicTitleStyle,
    bodyLarge = TextStyle(fontSize = 16.sp, color = TextWhite),
    bodyMedium = VedicLabelStyle,
    labelLarge = VedicValueStyle
)
