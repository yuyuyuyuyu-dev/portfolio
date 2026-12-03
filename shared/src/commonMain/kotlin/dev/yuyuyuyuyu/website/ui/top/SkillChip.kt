package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily

@Composable
fun SkillChip(label: String) {
    val shape = RoundedCornerShape(size = 6.dp)
    Text(
        text = label,
        modifier =
            Modifier
                .background(color = GruvboxLight.surfaceSunken, shape = shape)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .padding(horizontal = 12.dp, vertical = 6.dp),
        fontFamily = LocalCodeFontFamily.current,
        fontSize = 13.sp,
        color = GruvboxLight.textSecondary,
    )
}
