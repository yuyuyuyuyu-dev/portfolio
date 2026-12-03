package dev.yuyuyuyuyu.website.ui.work

import com.mikepenz.markdown.utils.resolveImageAlt
import com.mikepenz.markdown.utils.resolveImageLink
import org.intellij.markdown.MarkdownElementTypes
import org.intellij.markdown.MarkdownTokenTypes
import org.intellij.markdown.ast.ASTNode
import org.intellij.markdown.ast.findChildOfType
import org.intellij.markdown.ast.getTextInNode

data class ReadmeImage(
    val source: String,
    val description: String?,
    val width: Int?,
    val height: Int?,
    val linkTarget: String?,
)

private val htmlTagPattern = Regex(pattern = "<[^>]+>")
private val htmlAttributePattern =
    Regex(pattern = """([A-Za-z_:][-A-Za-z0-9_:.]*)\s*=\s*(?:"([^"]*)"|'([^']*)')""")
private val separatorTokenTypes = setOf(MarkdownTokenTypes.EOL, MarkdownTokenTypes.WHITE_SPACE)
private val acceptedHtmlTagNames = setOf("a", "/a", "img", "br", "p", "/p", "picture", "/picture", "source")

fun imagesInReadmeParagraph(
    content: String,
    paragraph: ASTNode,
): List<ReadmeImage>? {
    val collector = HtmlImageCollector()
    val imagesOfChildren =
        paragraph.children
            .filterNot { child -> child.type in separatorTokenTypes }
            .map { child -> imagesInParagraphChild(content = content, child = child, collector = collector) }
    return if (imagesOfChildren.any { images -> images == null }) {
        null
    } else {
        imagesOfChildren.filterNotNull().flatten().ifEmpty { null }
    }
}

fun imagesInReadmeHtmlBlock(
    content: String,
    htmlBlock: ASTNode,
): List<ReadmeImage> {
    val collector = HtmlImageCollector()
    htmlTagPattern
        .findAll(input = htmlBlock.getTextInNode(content))
        .forEach { tag -> collector.accept(tag = tag.value) }
    return collector.takeImages()
}

private fun imagesInParagraphChild(
    content: String,
    child: ASTNode,
    collector: HtmlImageCollector,
): List<ReadmeImage>? =
    when (child.type) {
        MarkdownElementTypes.IMAGE -> {
            listOfNotNull(markdownImage(content = content, imageNode = child, linkTarget = null))
        }

        MarkdownElementTypes.INLINE_LINK -> {
            linkedImageNode(inlineLink = child)?.let { linkedImage ->
                val linkTarget =
                    child.findChildOfType(MarkdownElementTypes.LINK_DESTINATION)?.getTextInNode(content)?.toString()
                listOfNotNull(markdownImage(content = content, imageNode = linkedImage, linkTarget = linkTarget))
            }
        }

        MarkdownTokenTypes.HTML_TAG -> {
            if (collector.accept(tag = child.getTextInNode(content).toString())) collector.takeImages() else null
        }

        else -> {
            null
        }
    }

private fun linkedImageNode(inlineLink: ASTNode): ASTNode? =
    inlineLink
        .findChildOfType(MarkdownElementTypes.LINK_TEXT)
        ?.children
        ?.filterNot { child -> child.type == MarkdownTokenTypes.LBRACKET || child.type == MarkdownTokenTypes.RBRACKET }
        ?.singleOrNull()
        ?.takeIf { child -> child.type == MarkdownElementTypes.IMAGE }

private fun markdownImage(
    content: String,
    imageNode: ASTNode,
    linkTarget: String?,
): ReadmeImage? {
    val source = imageNode.resolveImageLink(content = content, referenceLinkHandler = null) ?: return null
    return ReadmeImage(
        source = source,
        description = imageNode.resolveImageAlt(content = content),
        width = null,
        height = null,
        linkTarget = linkTarget,
    )
}

private class HtmlImageCollector {
    private var linkTarget: String? = null
    private val images = mutableListOf<ReadmeImage>()

    fun accept(tag: String): Boolean {
        val tagName =
            tag
                .removePrefix("<")
                .takeWhile { character -> character.isLetterOrDigit() || character == '/' }
                .lowercase()
        val attributes =
            htmlAttributePattern.findAll(input = tag).associate { attribute ->
                val (name, doubleQuotedValue, singleQuotedValue) = attribute.destructured
                name.lowercase() to decodeHtmlEntities(text = doubleQuotedValue.ifEmpty { singleQuotedValue })
            }
        when (tagName) {
            "a" -> {
                linkTarget = attributes["href"]
            }

            "/a" -> {
                linkTarget = null
            }

            "img" -> {
                attributes["src"]?.let { source ->
                    images +=
                        ReadmeImage(
                            source = source,
                            description = attributes["alt"],
                            width = attributes["width"]?.toIntOrNull(),
                            height = attributes["height"]?.toIntOrNull(),
                            linkTarget = linkTarget,
                        )
                }
            }
        }
        return tagName in acceptedHtmlTagNames
    }

    fun takeImages(): List<ReadmeImage> = images.toList().also { images.clear() }
}

private fun decodeHtmlEntities(text: String): String =
    text
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&amp;", "&")
