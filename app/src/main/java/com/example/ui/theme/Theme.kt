package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.browser.ChromeThemeParser
import com.example.data.local.ChromeThemeEntity
import com.example.data.preferences.DarkModeOption

@Immutable
data class ChromePalette(
    val frame: Color,
    val toolbar: Color,
    val tabText: Color,
    val ntpBackground: Color,
    val ntpText: Color,
    val accent: Color,
    val omniboxBg: Color,
    val omniboxText: Color,
    val wallpaperResId: Int?,
    val isDark: Boolean,
    val isIncognito: Boolean
)

private val DefaultChromePalette = ChromePalette(
    frame = WaveDeepSlate,
    toolbar = WaveNavySurface,
    tabText = ObsidianText,
    ntpBackground = WaveDeepSlate,
    ntpText = ObsidianText,
    accent = WaveCyan,
    omniboxBg = WaveSlateContainer,
    omniboxText = Color.White,
    wallpaperResId = R.drawable.img_ntp_ocean_wave_1797650985731,
    isDark = true,
    isIncognito = false
)

val LocalChromePalette = staticCompositionLocalOf { DefaultChromePalette }

val NetWaveShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

fun resolveWallpaperDrawable(resName: String?): Int? = when (resName) {
    "img_ntp_ocean_wave_1797650985731" -> R.drawable.img_ntp_ocean_wave_1797650985731
    "img_ntp_night_aurora_1797650987969" -> R.drawable.img_ntp_night_aurora_1797650987969
    "img_ntp_warm_dune_1797650987390" -> R.drawable.img_ntp_warm_dune_1797650987390
    "img_ntp_emerald_canopy_1797651000501" -> R.drawable.img_ntp_emerald_canopy_1797651000501
    "img_ntp_summer_1797785016957" -> R.drawable.img_ntp_summer_1797785016957
    "img_ntp_fall_1797785016742" -> R.drawable.img_ntp_fall_1797785016742
    "img_ntp_winter_1797785017546" -> R.drawable.img_ntp_winter_1797785017546
    "img_ntp_spring_1797785017299" -> R.drawable.img_ntp_spring_1797785017299
    "img_ntp_romance_1798205933768" -> R.drawable.img_ntp_romance_1798205933768
    "img_ntp_sky_1798205948085" -> R.drawable.img_ntp_sky_1798205948085
    else -> null
}

@Composable
fun NetWaveTheme(
    darkModeOption: DarkModeOption = DarkModeOption.SYSTEM,
    nightModeEnabled: Boolean = false,
    activeChromeTheme: ChromeThemeEntity? = null,
    isIncognito: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when {
        isIncognito -> true
        nightModeEnabled -> true
        darkModeOption == DarkModeOption.DARK -> true
        darkModeOption == DarkModeOption.LIGHT -> false
        else -> activeChromeTheme?.isDark ?: systemDark
    }

    val chromePalette = when {
        isIncognito -> ChromePalette(
            frame = IncognitoFrame,
            toolbar = IncognitoToolbar,
            tabText = IncognitoText,
            ntpBackground = IncognitoFrame,
            ntpText = IncognitoText,
            accent = IncognitoAccent,
            omniboxBg = IncognitoOmnibox,
            omniboxText = Color.White,
            wallpaperResId = null,
            isDark = true,
            isIncognito = true
        )

        activeChromeTheme != null && !(nightModeEnabled && !activeChromeTheme.isDark) -> ChromePalette(
            frame = Color(activeChromeTheme.frameColor),
            toolbar = Color(activeChromeTheme.toolbarColor),
            tabText = Color(activeChromeTheme.tabTextColor),
            ntpBackground = Color(activeChromeTheme.ntpBackgroundColor),
            ntpText = Color(activeChromeTheme.ntpTextColor),
            accent = Color(activeChromeTheme.accentColor),
            omniboxBg = Color(activeChromeTheme.omniboxBgColor),
            omniboxText = Color(activeChromeTheme.omniboxTextColor),
            wallpaperResId = resolveWallpaperDrawable(activeChromeTheme.wallpaperResName),
            isDark = activeChromeTheme.isDark,
            isIncognito = false
        )

        effectiveDark -> ChromePalette(
            frame = ObsidianBg,
            toolbar = ObsidianSurface,
            tabText = ObsidianText,
            ntpBackground = ObsidianBg,
            ntpText = ObsidianText,
            accent = if (activeChromeTheme != null) Color(activeChromeTheme.accentColor) else WaveCyan,
            omniboxBg = ObsidianContainer,
            omniboxText = ObsidianText,
            wallpaperResId = if (activeChromeTheme != null && nightModeEnabled) {
                R.drawable.img_ntp_night_aurora_1797650987969
            } else {
                resolveWallpaperDrawable(activeChromeTheme?.wallpaperResName)
            },
            isDark = true,
            isIncognito = false
        )

        else -> ChromePalette(
            frame = CrispLightBg,
            toolbar = CrispLightSurface,
            tabText = CrispInk,
            ntpBackground = CrispLightBg,
            ntpText = CrispInk,
            accent = WaveOcean,
            omniboxBg = CrispLightContainer,
            omniboxText = CrispInk,
            wallpaperResId = null,
            isDark = false,
            isIncognito = false
        )
    }

    val accentOnColor = if (ChromeThemeParser.isColorDark(
            ((chromePalette.accent.alpha * 255).toLong() shl 24) or
                ((chromePalette.accent.red * 255).toLong() shl 16) or
                ((chromePalette.accent.green * 255).toLong() shl 8) or
                (chromePalette.accent.blue * 255).toLong()
        )
    ) Color.White else Color(0xFF090D16)

    val colorScheme = if (effectiveDark) {
        darkColorScheme(
            primary = chromePalette.accent,
            onPrimary = accentOnColor,
            primaryContainer = chromePalette.omniboxBg,
            onPrimaryContainer = chromePalette.omniboxText,
            secondary = if (isIncognito) IncognitoAccent else WaveIndigo,
            background = chromePalette.frame,
            onBackground = chromePalette.ntpText,
            surface = chromePalette.toolbar,
            onSurface = chromePalette.tabText,
            surfaceVariant = chromePalette.omniboxBg,
            onSurfaceVariant = ObsidianMuted,
            error = DangerRed
        )
    } else {
        lightColorScheme(
            primary = chromePalette.accent,
            onPrimary = accentOnColor,
            primaryContainer = chromePalette.omniboxBg,
            onPrimaryContainer = chromePalette.omniboxText,
            secondary = WaveIndigo,
            background = chromePalette.frame,
            onBackground = chromePalette.ntpText,
            surface = chromePalette.toolbar,
            onSurface = chromePalette.tabText,
            surfaceVariant = chromePalette.omniboxBg,
            onSurfaceVariant = CrispMuted,
            error = DangerRed
        )
    }

    CompositionLocalProvider(LocalChromePalette provides chromePalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NetWaveTypography,
            shapes = NetWaveShapes,
            content = content
        )
    }
}

object NetWaveThemeTokens {
    val chrome: ChromePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalChromePalette.current
}
