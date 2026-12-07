package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp

@Composable
fun <T> AdaptiveGrid(
    items: List<T>,
    minCellWidth: Dp,
    spacing: Dp,
    modifier: Modifier = Modifier,
    cell: @Composable (item: T, modifier: Modifier) -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columnCount =
            ((maxWidth + spacing) / (minCellWidth + spacing))
                .toInt()
                .coerceIn(minimumValue = 1, maximumValue = items.size.coerceAtLeast(minimumValue = 1))
        Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
            items.chunked(size = columnCount).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    rowItems.forEach { item ->
                        cell(item, Modifier.weight(weight = 1f).fillMaxHeight())
                    }
                    repeat(times = columnCount - rowItems.size) {
                        Spacer(modifier = Modifier.weight(weight = 1f))
                    }
                }
            }
        }
    }
}
