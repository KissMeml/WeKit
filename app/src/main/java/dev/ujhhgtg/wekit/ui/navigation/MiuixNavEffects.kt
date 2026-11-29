package dev.ujhhgtg.wekit.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import dev.ujhhgtg.wekit.ui.utils.rememberDeviceCornerRadius
import dev.ujhhgtg.wekit.ui.utils.theme.PageTransitionAnimation
import dev.ujhhgtg.wekit.ui.utils.theme.ThemeSettings
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Shared NavDisplay effects for WeKit's MiUIX settings UIs; the page color follows [MiuixTheme]. */
@Composable
fun rememberMiuixNavEffects(): NavDisplayEffects {
    val cornerRadius = rememberDeviceCornerRadius(defaultRadius = 32.dp)
    val backdropColor = MiuixTheme.colorScheme.surface
    val roundAllCorners = ThemeSettings.pageTransitionAnimation == PageTransitionAnimation.AOSP
    return remember(cornerRadius, backdropColor, roundAllCorners) {
        NavDisplayEffects(
            enableCornerClip = true,
            cornerClipRadius = cornerRadius,
            cornerClipMode = if (roundAllCorners) NavCornerClipMode.All else NavCornerClipMode.Leading,
            dimAmount = 0.5f,
            backdropColor = backdropColor,
            blockInputDuringTransition = false,
        )
    }
}
