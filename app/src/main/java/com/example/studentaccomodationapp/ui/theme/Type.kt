package com.example.studentaccomodationapp.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.studentaccomodationapp.R

val hostGroteskFont = FontFamily(Font(R.font.hostgrotesk))
val neueMontreal = FontFamily(Font(R.font.neuemontreal))
val neueMontrealMedium = FontFamily(Font(R.font.neuemontrealmedium))

val Typography = Typography(
    //Logo and large text
    displayLarge = TextStyle(
        fontFamily = neueMontrealMedium,
        fontWeight = FontWeight.Normal,
        fontSize = 40.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp
    ),
    //Helper text, slogan, description
    displaySmall = TextStyle(
        fontFamily = neueMontreal,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    // For house titles
    titleLarge = TextStyle(
        fontFamily = neueMontrealMedium,
        fontSize = 22.sp,
    ),
    // For house subtitles e.g. Description, Location and so on
    titleMedium = TextStyle(
        fontFamily = neueMontrealMedium,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
    ),
    // For the actual description and location
    titleSmall = TextStyle(
        fontFamily = neueMontreal,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp
    ),
    // For input form labels and buttons
    labelLarge = TextStyle(
        fontFamily = neueMontreal,
        fontSize = 16.sp,
    ),
    // For placeholders and other text
    labelMedium = TextStyle(
        fontFamily = neueMontreal,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = hostGroteskFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    labelSmall = TextStyle(
        fontFamily = hostGroteskFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)