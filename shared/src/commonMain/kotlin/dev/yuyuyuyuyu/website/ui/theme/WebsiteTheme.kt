package dev.yuyuyuyuyu.website.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import website.shared.generated.resources.Res
import website.shared.generated.resources.mplus_1_code
import website.shared.generated.resources.noto_sans_jp

private val textColor = GruvboxLight.text

val LocalCodeFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Monospace }

@Composable
fun WebsiteTheme(content: @Composable () -> Unit) {
    val codeFontFamily =
        FontFamily(
            Font(resource = Res.font.mplus_1_code, weight = FontWeight.Normal),
            Font(resource = Res.font.mplus_1_code, weight = FontWeight.SemiBold),
        )
    val bodyFontFamily =
        FontFamily(
            Font(resource = Res.font.noto_sans_jp, weight = FontWeight.Normal),
            Font(resource = Res.font.noto_sans_jp, weight = FontWeight.Medium),
            Font(resource = Res.font.noto_sans_jp, weight = FontWeight.Bold),
        )
    val defaultTypography = Typography()

    CompositionLocalProvider(LocalCodeFontFamily provides codeFontFamily) {
        MaterialTheme(
            colorScheme =
                lightColorScheme(
                    primary = GruvboxLight.blue,
                    onPrimary = GruvboxLight.surface,
                    secondary = GruvboxLight.orange,
                    background = GruvboxLight.pageBackground,
                    onBackground = GruvboxLight.text,
                    surface = GruvboxLight.surface,
                    onSurface = GruvboxLight.text,
                    onSurfaceVariant = GruvboxLight.textSecondary,
                    outline = GruvboxLight.border,
                ),
            typography =
                Typography(
                    displayLarge = defaultTypography.displayLarge.withFont(bodyFontFamily),
                    displayMedium = defaultTypography.displayMedium.withFont(bodyFontFamily),
                    displaySmall = defaultTypography.displaySmall.withFont(bodyFontFamily),
                    headlineLarge = defaultTypography.headlineLarge.withFont(bodyFontFamily),
                    headlineMedium = defaultTypography.headlineMedium.withFont(bodyFontFamily),
                    headlineSmall = defaultTypography.headlineSmall.withFont(bodyFontFamily),
                    titleLarge = defaultTypography.titleLarge.withFont(bodyFontFamily),
                    titleMedium = defaultTypography.titleMedium.withFont(bodyFontFamily),
                    titleSmall = defaultTypography.titleSmall.withFont(bodyFontFamily),
                    bodyLarge = defaultTypography.bodyLarge.withFont(bodyFontFamily),
                    bodyMedium = defaultTypography.bodyMedium.withFont(bodyFontFamily),
                    bodySmall = defaultTypography.bodySmall.withFont(bodyFontFamily),
                    labelLarge = defaultTypography.labelLarge.withFont(bodyFontFamily),
                    labelMedium = defaultTypography.labelMedium.withFont(bodyFontFamily),
                    labelSmall = defaultTypography.labelSmall.withFont(bodyFontFamily),
                ),
            content = content,
        )
    }
}

private fun TextStyle.withFont(fontFamily: FontFamily): TextStyle = copy(fontFamily = fontFamily, color = textColor)
