package dev.yuyuyuyuyu.website.ui.work

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily

@Composable
fun ReadmeMarkdown(markdown: String) {
    val codeFontFamily = LocalCodeFontFamily.current
    val bodyText =
        MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 29.sp, color = GruvboxLight.text)
    val heading = bodyText.copy(fontWeight = FontWeight.Bold)
    Markdown(
        content = markdown,
        modifier = Modifier.fillMaxWidth(),
        colors =
            markdownColor(
                text = GruvboxLight.text,
                codeBackground = GruvboxLight.surfaceSunken,
                inlineCodeBackground = GruvboxLight.inlineCodeBackground,
                dividerColor = GruvboxLight.border,
            ),
        typography =
            markdownTypography(
                h1 =
                    TextStyle(
                        fontFamily = codeFontFamily,
                        fontSize = 32.sp,
                        lineHeight = 42.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                h2 = heading.copy(fontSize = 24.sp, lineHeight = 34.sp),
                h3 = heading.copy(fontSize = 19.sp, lineHeight = 27.sp),
                h4 = heading,
                h5 = heading,
                h6 = heading,
                text = bodyText,
                paragraph = bodyText,
                ordered = bodyText,
                bullet = bodyText,
                list = bodyText,
                code =
                    TextStyle(
                        fontFamily = codeFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = GruvboxLight.text,
                    ),
                inlineCode = bodyText.copy(fontFamily = codeFontFamily, fontSize = 0.875.em),
                textLink = TextLinkStyles(style = SpanStyle(color = GruvboxLight.blue)),
            ),
    )
}
