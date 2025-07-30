package com.codemon.sulrail.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.codemon.sulrail.R

val WantedSans = FontFamily(
    Font(R.font.wanted_sans_regular, FontWeight.Normal),
    Font(R.font.wanted_sans_medium, FontWeight.Medium),
    Font(R.font.wanted_sans_semibold, FontWeight.SemiBold),
    Font(R.font.wanted_sans_bold, FontWeight.Bold),
    Font(R.font.wanted_sans_extrabold, FontWeight.ExtraBold),
    Font(R.font.wanted_sans_black, FontWeight.Black),
    Font(R.font.wanted_sans_extrablack, FontWeight.W900)
)

val Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp
    ),
    // App Bar - Bold 24px
    headlineMedium = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    ),
    // SubTitle - Bold 18px
    titleLarge = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp
    ),
    titleMedium = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    ),
    // Content - 14px
    bodyLarge = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp
    ),
    // Content - 12px
    bodyMedium = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp
    ),
    // Content - 10px
    bodySmall = TextStyle(
        fontFamily = WantedSans,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp
    )
)