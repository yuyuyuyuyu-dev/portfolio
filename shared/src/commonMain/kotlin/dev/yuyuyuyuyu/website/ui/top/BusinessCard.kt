package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.HtmlElementView
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import kotlinx.browser.document
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.w3c.dom.HTMLDivElement
import org.w3c.dom.OPEN
import org.w3c.dom.ShadowRootInit
import org.w3c.dom.ShadowRootMode
import website.shared.generated.resources.Res

private const val CARD_WIDTH_MM = 91f
private const val CARD_HEIGHT_MM = 55f
private const val CSS_PIXELS_PER_MM = 96f / 25.4f

enum class BusinessCardSide(
    val markupPath: String,
) {
    Front(markupPath = "files/business-card/front.html"),
    Back(markupPath = "files/business-card/back.html"),
}

@Composable
fun BusinessCard(
    side: BusinessCardSide,
    modifier: Modifier = Modifier,
) {
    val cardMarkup by produceState<String?>(initialValue = null, side) {
        value = loadCardMarkup(side = side)
    }
    val cardShape = RoundedCornerShape(size = 6.dp)
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxWidth()
                .aspectRatio(ratio = CARD_WIDTH_MM / CARD_HEIGHT_MM)
                .shadow(
                    elevation = 16.dp,
                    shape = cardShape,
                    ambientColor = GruvboxLight.text,
                    spotColor = GruvboxLight.text,
                ).background(color = GruvboxLight.surface, shape = cardShape)
                .border(width = 1.dp, color = GruvboxLight.cardEdge, shape = cardShape)
                .clip(shape = cardShape),
    ) {
        val cardScale = maxWidth.value / (CARD_WIDTH_MM * CSS_PIXELS_PER_MM)
        val markup = cardMarkup ?: return@BoxWithConstraints
        key(markup) {
            HtmlElementView(
                factory = { createCardHost(markup = markup) },
                modifier = Modifier.fillMaxSize(),
                update = { cardHost -> cardHost.style.setProperty("--card-scale", cardScale.toString()) },
            )
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
private suspend fun loadCardMarkup(side: BusinessCardSide): String {
    val style = Res.readBytes(path = "files/business-card/style.css").decodeToString()
    val card = Res.readBytes(path = side.markupPath).decodeToString()
    return "<style>$style</style>$card"
}

private fun createCardHost(markup: String): HTMLDivElement {
    val cardHost = document.createElement("div") as HTMLDivElement
    cardHost.className = "business-card"
    val cardContent = document.createElement("div") as HTMLDivElement
    cardContent.innerHTML = markup
    cardHost.attachShadow(ShadowRootInit(mode = ShadowRootMode.OPEN)).appendChild(cardContent)
    return cardHost
}
