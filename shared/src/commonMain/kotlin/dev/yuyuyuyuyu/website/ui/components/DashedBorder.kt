package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.dashedBorder(
    color: Color,
    cornerRadius: Dp,
    dashLength: Dp = 4.dp,
): Modifier =
    drawBehind {
        val strokeWidth = 1.dp.toPx()
        drawRoundRect(
            color = color,
            cornerRadius = CornerRadius(x = cornerRadius.toPx(), y = cornerRadius.toPx()),
            style =
                Stroke(
                    width = strokeWidth,
                    pathEffect =
                        PathEffect.dashPathEffect(
                            intervals = floatArrayOf(dashLength.toPx(), dashLength.toPx()),
                        ),
                ),
        )
    }

fun Modifier.dashedTopBorder(
    color: Color,
    dashLength: Dp = 4.dp,
): Modifier =
    drawBehind {
        drawLine(
            color = color,
            start = Offset.Zero,
            end = Offset(x = size.width, y = 0f),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(intervals = floatArrayOf(dashLength.toPx(), dashLength.toPx())),
        )
    }
