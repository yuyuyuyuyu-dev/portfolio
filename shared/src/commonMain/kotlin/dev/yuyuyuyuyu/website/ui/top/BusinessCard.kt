package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.yuyuyuyuyu.website.ui.components.SegmentedToggle
import dev.yuyuyuyuyu.website.ui.components.dashedBorder
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.card_back
import website.shared.generated.resources.card_front

private const val CARD_WIDTH_MM = 91f
private const val CARD_HEIGHT_MM = 55f
private const val SAFE_AREA_INSET_MM = 3f
private const val EDITOR_PADDING_MM = 2.5f
private const val EDITOR_PADDING_START_MM = 1f
private const val CODE_FONT_SIZE_MM = 2.25f
private const val CODE_LINE_HEIGHT_RATIO = 1.4f
private const val LINE_NUMBER_COLUMN_WIDTH_MM = 4.23f
private const val LINE_NUMBER_GAP_MM = 1.06f
private const val CODE_START_GAP_MM = 1.59f
private const val QR_PANEL_MARGIN_MM = 4.5f
private const val QR_PANEL_WIDTH_MM = 20f
private const val QR_PANEL_CORNER_MM = 1.59f
private const val QR_ITEM_GAP_MM = 3f
private const val QR_LABEL_SIZE_MM = 1.59f
private const val QR_LABEL_GAP_MM = 0.79f
private const val QR_BOX_SIZE_MM = 16f
private const val QR_BOX_CORNER_MM = 0.79f
private const val QR_BOX_PADDING_MM = 1.5f
private const val QR_PLACEHOLDER_TEXT_SIZE_MM = 1.82f

enum class BusinessCardSide(
    val personName: String,
    val roleTitle: String,
) {
    Front(personName = "小林 勇", roleTitle = "デベロッパーツールエンジニア"),
    Back(personName = "Yu Kobayashi", roleTitle = "Developer Tools Engineer"),
}

@Composable
fun BusinessCardWithSideToggle(modifier: Modifier = Modifier) {
    var side by remember { mutableStateOf(BusinessCardSide.Front) }
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        BusinessCard(side = side)
        SegmentedToggle(
            labels = listOf(stringResource(Res.string.card_front), stringResource(Res.string.card_back)),
            selectedIndex = side.ordinal,
            onSelect = { index -> side = BusinessCardSide.entries[index] },
            unselectedBackground = GruvboxLight.surface,
        )
    }
}

@Composable
fun BusinessCard(
    side: BusinessCardSide,
    modifier: Modifier = Modifier,
) {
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
                .border(width = 1.dp, color = GruvboxLight.cardEdge, shape = cardShape),
    ) {
        val millimetre = maxWidth / CARD_WIDTH_MM
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(all = millimetre * SAFE_AREA_INSET_MM)
                    .padding(
                        start = millimetre * EDITOR_PADDING_START_MM,
                        top = millimetre * EDITOR_PADDING_MM,
                        end = millimetre * EDITOR_PADDING_MM,
                        bottom = millimetre * EDITOR_PADDING_MM,
                    ),
            contentAlignment = Alignment.CenterStart,
        ) {
            CodeEditor(side = side, millimetre = millimetre)
        }
        QrPanel(
            millimetre = millimetre,
            modifier =
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(vertical = millimetre * QR_PANEL_MARGIN_MM)
                    .padding(end = millimetre * QR_PANEL_MARGIN_MM)
                    .width(millimetre * QR_PANEL_WIDTH_MM)
                    .fillMaxHeight(),
        )
    }
}

@Composable
private fun CodeEditor(
    side: BusinessCardSide,
    millimetre: Dp,
) {
    val fontSize = with(LocalDensity.current) { (millimetre * CODE_FONT_SIZE_MM).toSp() }
    val lineHeight = fontSize * CODE_LINE_HEIGHT_RATIO
    val codeLines = engineerCodeLines(side = side)
    Row {
        Column(
            modifier =
                Modifier
                    .width(millimetre * LINE_NUMBER_COLUMN_WIDTH_MM)
                    .drawBehind {
                        drawLine(
                            color = GruvboxLight.border,
                            start = Offset(x = size.width, y = 0f),
                            end = Offset(x = size.width, y = size.height),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }.padding(end = millimetre * LINE_NUMBER_GAP_MM),
        ) {
            codeLines.indices.forEach { index ->
                Text(
                    text = "${index + 1}",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End,
                    fontFamily = LocalCodeFontFamily.current,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    color = GruvboxLight.lineNumber,
                    softWrap = false,
                )
            }
        }
        Column(modifier = Modifier.padding(start = millimetre * CODE_START_GAP_MM)) {
            codeLines.forEach { line ->
                Text(
                    text = line,
                    fontFamily = LocalCodeFontFamily.current,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    color = GruvboxLight.text,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun QrPanel(
    millimetre: Dp,
    modifier: Modifier = Modifier,
) {
    val panelShape = RoundedCornerShape(size = millimetre * QR_PANEL_CORNER_MM)
    Column(
        modifier =
            modifier
                .background(color = GruvboxLight.glassFill, shape = panelShape)
                .border(width = 1.dp, color = GruvboxLight.glassEdge, shape = panelShape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                space = millimetre * QR_ITEM_GAP_MM,
                alignment = Alignment.CenterVertically,
            ),
    ) {
        QrItem(label = "GitHub", millimetre = millimetre)
        QrItem(label = "X", millimetre = millimetre)
    }
}

@Composable
private fun QrItem(
    label: String,
    millimetre: Dp,
) {
    val density = LocalDensity.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(millimetre * QR_LABEL_GAP_MM),
    ) {
        Text(
            text = label,
            fontSize = with(density) { (millimetre * QR_LABEL_SIZE_MM).toSp() },
            fontWeight = FontWeight.Bold,
            color = GruvboxLight.nearBlack,
            softWrap = false,
        )
        Box(
            modifier =
                Modifier
                    .size(millimetre * QR_BOX_SIZE_MM)
                    .background(color = Color.White, shape = RoundedCornerShape(size = millimetre * QR_BOX_CORNER_MM))
                    .padding(all = millimetre * QR_BOX_PADDING_MM)
                    .dashedBorder(color = GruvboxLight.borderStrong, cornerRadius = 0.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "QR",
                fontFamily = LocalCodeFontFamily.current,
                fontSize = with(density) { (millimetre * QR_PLACEHOLDER_TEXT_SIZE_MM).toSp() },
                color = GruvboxLight.textMuted,
            )
        }
    }
}
