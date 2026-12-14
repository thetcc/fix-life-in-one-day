package com.lifereset.oneday.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// 温和纸感 / 手账日记配色系统
object PaperColors {
    val IvoryBackground = Color(0xFFFAF6F0)      // 温润米白纸张底色
    val PaperCard = Color(0xFFFFFDF9)            // 柔白手账卡片
    val ParchmentSurface = Color(0xFFF2ECE1)     // 羊皮纸次级底色
    val PaperBorder = Color(0xFFE5DDD0)          // 柔和纸张描边
    val InkCharcoal = Color(0xFF2C2825)          // 暖炭黑墨水主字色
    val InkSepia = Color(0xFF6E655E)             // 棕褐次级文字
    val ForestSage = Color(0xFF3B6E52)           // 鼠尾草绿（愿景 / 每日杠杆 / 成长）
    val ForestSageSoft = Color(0xFFE9F2EC)       // 鼠尾草绿浅底
    val Terracotta = Color(0xFFB85042)           // 陶土红（反愿景警示 / 破戒觉察）
    val TerracottaSoft = Color(0xFFFBECE9)       // 陶土红浅底
    val OchreGold = Color(0xFFC48334)            // 暖赭石金（Boss 战 / XP / 校准）
    val OchreGoldSoft = Color(0xFFFBF3E4)        // 暖赭石浅底
}

private val WarmPaperColorScheme = lightColorScheme(
    primary = PaperColors.ForestSage,
    onPrimary = Color.White,
    primaryContainer = PaperColors.ForestSageSoft,
    onPrimaryContainer = PaperColors.ForestSage,
    secondary = PaperColors.OchreGold,
    onSecondary = Color.White,
    secondaryContainer = PaperColors.OchreGoldSoft,
    onSecondaryContainer = PaperColors.InkCharcoal,
    tertiary = PaperColors.Terracotta,
    onTertiary = Color.White,
    tertiaryContainer = PaperColors.TerracottaSoft,
    onTertiaryContainer = PaperColors.Terracotta,
    background = PaperColors.IvoryBackground,
    onBackground = PaperColors.InkCharcoal,
    surface = PaperColors.PaperCard,
    onSurface = PaperColors.InkCharcoal,
    surfaceVariant = PaperColors.ParchmentSurface,
    onSurfaceVariant = PaperColors.InkSepia,
    outline = PaperColors.PaperBorder
)

private val JournalTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        color = PaperColors.InkCharcoal
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        color = PaperColors.InkCharcoal
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        color = PaperColors.InkCharcoal
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp,
        color = PaperColors.InkCharcoal
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = PaperColors.InkSepia
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = PaperColors.InkSepia
    )
)

@Composable
fun LifeResetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmPaperColorScheme,
        typography = JournalTypography,
        content = content
    )
}
