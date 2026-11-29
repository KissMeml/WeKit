package dev.ujhhgtg.wekit.ui.utils.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import dev.ujhhgtg.wekit.ui.utils.theme.ThemeSettings.effectiveColorSpec
import dev.ujhhgtg.wekit.ui.utils.theme.ThemeSettings.paletteStyle
import top.yukonga.miuix.kmp.theme.ColorSchemeMode
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemeController
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

/**
 * MiUIX theme for the module's own UI, driven by the same [ThemeSettings] seed the
 * Material 3 scheme uses ([SeedResolver.customSeed]: wallpaper accent when 动态壁纸取色 is on,
 * else the chosen seed color) so the two engines agree on the accent.
 *
 * The MiUIX [ThemeController] only derives colors from [ThemeController.keyColor] in its Monet
 * modes; plain Light/Dark modes fall back to the library's stock blue palette. The user's seed is
 * therefore applied through [ColorSchemeMode.MonetLight] / [ColorSchemeMode.MonetDark], with the
 * palette style and color spec WeKit already exposes.
 *
 * [ModuleTheme] stays wrapped around the MiUIX theme on purpose: the Material 3 locals remain
 * available to components that have not been migrated yet (feature config dialogs, the
 * `aboutlibraries` Material 3 list) and to the many `MaterialTheme.colorScheme` reads still in
 * mixed pages. Compose locals are inherited downwards, so nesting is lossless for the MiUIX side.
 *
 * HyperOS layering (tinted page, lighter cards) is kept in light mode by swapping `surface` and
 * `surfaceContainer` of miuix's Monet mapping, which otherwise preserves Material's ordering where
 * `surface` is the lighter of the two in light mode. Dark mode already orders them HyperOS-style.
 *
 * NEVER CALL THIS INSIDE MODULE APP.
 */
@Composable
fun MiuixModuleTheme(
    darkTheme: Boolean = ThemeSettings.themeMode.resolve(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val seed = SeedResolver.customSeed(context, darkTheme)
    val colorSpec = when (effectiveColorSpec) {
        AppColorSpec.SPEC_2021 -> ThemeColorSpec.Spec2021
        AppColorSpec.SPEC_2025 -> ThemeColorSpec.Spec2025
    }
    val paletteStyle = when (val style = paletteStyle) {
        AppPaletteStyle.TONAL_SPOT -> ThemePaletteStyle.TonalSpot
        AppPaletteStyle.NEUTRAL -> ThemePaletteStyle.Neutral
        AppPaletteStyle.VIBRANT -> ThemePaletteStyle.Vibrant
        AppPaletteStyle.EXPRESSIVE -> ThemePaletteStyle.Expressive
        AppPaletteStyle.RAINBOW -> ThemePaletteStyle.Rainbow
        AppPaletteStyle.FRUIT_SALAD -> ThemePaletteStyle.FruitSalad
        AppPaletteStyle.MONOCHROME -> ThemePaletteStyle.Monochrome
        AppPaletteStyle.FIDELITY -> ThemePaletteStyle.Fidelity
        AppPaletteStyle.CONTENT -> ThemePaletteStyle.Content
    }
    val controller = remember(darkTheme, seed, colorSpec, paletteStyle) {
        ThemeController(
            colorSchemeMode = if (darkTheme) ColorSchemeMode.MonetDark else ColorSchemeMode.MonetLight,
            keyColor = Color(seed),
            colorSpec = colorSpec,
            paletteStyle = paletteStyle,
        )
    }
    val monetColors = controller.currentColors()
    val colors = remember(monetColors, darkTheme) {
        if (darkTheme) {
            monetColors
        } else {
            monetColors.copy(surface = monetColors.surfaceContainer, surfaceContainer = monetColors.surface)
        }
    }

    ModuleTheme(darkTheme) {
        MiuixTheme(colors = colors, content = content)
    }
}
