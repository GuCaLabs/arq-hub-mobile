package br.com.gucalabs.arqhub.core.presentation.theme

import androidx.compose.ui.graphics.Color

// Brand Colors
val BrandBlue600 = Color(0xFF2563EB)
val BrandBlue700 = Color(0xFF1D4ED8)
val BrandBlue50 = Color(0xFFEFF6FF)

// Gray Palette (Tailwind)
val Gray50 = Color(0xFFF9FAFB)
val Gray100 = Color(0xFFF3F4F6)
val Gray200 = Color(0xFFE5E7EB)
val Gray300 = Color(0xFFD1D5DB)
val Gray400 = Color(0xFF9CA3AF)
val Gray500 = Color(0xFF6B7280)
val Gray700 = Color(0xFF374151)
val Gray800 = Color(0xFF1F2937)
val Gray900 = Color(0xFF111827)
val Gray950 = Color(0xFF030712)

// Status Colors
val Green100 = Color(0xFFDCFCE7)
val Green700 = Color(0xFF15803D)
val Yellow100 = Color(0xFFFEF9C3)
val Yellow700 = Color(0xFFA16207)
val Red100 = Color(0xFFFEE2E2)
val Red700 = Color(0xFFB91C1C)

// Legacy / Utility Colors
val WhiteColor = Color(0xFFFFFFFF)
val BlackColor = Color(0xFF000000)
val BlueColor = Color(0xFF257FFC)

// Legacy mapping for compatibility (Optional, but kept to avoid breaking existing code immediately)
val BackgroundColor = Gray50
val OnBackgroundColor = Gray900
val PrimaryColor = BrandBlue600
val OnPrimaryColor = WhiteColor
val PrimaryContainerColor = BrandBlue50
val SecondaryColor = Color(0xFF5696A6) // Keeping for now as it wasn't in the spec
val OnSecondaryColor = Color(0xFFFFFFFF)
val SecondaryContainerColor = Color(0xFFD4E5F1)
val DisabledColor = Gray400
val DisabledContainerColor = Gray100
val OnDisabledContainerColor = Gray500
val TextMutedColor = Gray500
val LightColor = Gray200
val DangerColor = Red700
val SuccessColor = Green700
val WarningColor = Yellow700
val InfoColor = Gray300
