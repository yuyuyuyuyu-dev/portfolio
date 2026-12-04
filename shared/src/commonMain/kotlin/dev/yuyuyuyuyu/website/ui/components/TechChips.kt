package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.data.Tech
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechChips(
    techs: List<Tech>,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        techs.forEach { tech -> TechChip(label = tech.label) }
    }
}

@Composable
fun TechChip(label: String) {
    val shape = RoundedCornerShape(size = 4.dp)
    Text(
        text = label,
        modifier =
            Modifier
                .background(color = GruvboxLight.surfaceSunken, shape = shape)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .padding(horizontal = 8.dp, vertical = 3.dp),
        fontFamily = LocalCodeFontFamily.current,
        fontSize = 12.sp,
        color = GruvboxLight.textSecondary,
    )
}
