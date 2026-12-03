package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight

private const val INDENT = "    "

@Composable
fun engineerCodeLines(side: BusinessCardSide): List<AnnotatedString> {
    val highlighter = KotlinHighlighter(stringFontFamily = MaterialTheme.typography.bodyMedium.fontFamily)
    return with(highlighter) {
        listOf(
            annotation("@Author") + plain("(") + string("ComposePWA") + plain(")"),
            keyword("data class ") + type("Engineer") + plain("("),
            plain(INDENT) + keyword("val ") + property("name") + plain(" = ") + string(side.personName) + plain(","),
            plain(INDENT) + keyword("val ") + property("role") + plain(" ="),
            plain(INDENT + INDENT) + string(side.roleTitle) + plain(","),
            plain(INDENT) + keyword("val ") + property("skills") + plain(" = ") + keyword("listOf") + plain("("),
            plain(INDENT + INDENT) + string("Kotlin") + plain(","),
            plain(INDENT + INDENT) + string("Compose Multiplatform for Web") + plain(","),
            plain(INDENT + INDENT) + string("Android") + plain(","),
            plain("$INDENT),"),
            plain(INDENT) +
                keyword("val ") +
                property("portfolio") +
                plain(" = ") +
                string("https://yuyuyuyuyu.dev") +
                plain(","),
            plain(INDENT) +
                keyword("val ") +
                property("email") +
                plain(" = ") +
                string("yu.kobayashi@yuyuyuyuyu.dev") +
                plain(","),
            plain(")"),
        )
    }
}

private class KotlinHighlighter(
    stringFontFamily: FontFamily?,
) {
    private val annotationStyle = SpanStyle(color = GruvboxLight.purple, fontWeight = FontWeight.SemiBold)
    private val keywordStyle = SpanStyle(color = GruvboxLight.orange, fontWeight = FontWeight.SemiBold)
    private val stringStyle = SpanStyle(color = GruvboxLight.green, fontFamily = stringFontFamily)

    fun plain(text: String): AnnotatedString = AnnotatedString(text)

    fun annotation(text: String): AnnotatedString = styled(text, annotationStyle)

    fun keyword(text: String): AnnotatedString = styled(text, keywordStyle)

    fun type(text: String): AnnotatedString = styled(text, SpanStyle(color = GruvboxLight.aqua))

    fun property(text: String): AnnotatedString = styled(text, SpanStyle(color = GruvboxLight.blue))

    fun string(text: String): AnnotatedString = styled("\"$text\"", stringStyle)

    private fun styled(
        text: String,
        style: SpanStyle,
    ): AnnotatedString = buildAnnotatedString { withStyle(style) { append(text) } }
}
