package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily

@Composable
fun SegmentedToggle(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    unselectedBackground: Color = Color.Transparent,
) {
    val shape = RoundedCornerShape(size = 8.dp)
    Row(
        modifier =
            modifier
                .clip(shape)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .background(unselectedBackground)
                .selectableGroup(),
    ) {
        labels.forEachIndexed { index, label ->
            val isSelected = index == selectedIndex
            Box(
                modifier =
                    Modifier
                        .heightIn(min = 44.dp)
                        .background(if (isSelected) GruvboxLight.text else Color.Transparent)
                        .semantics { selected = isSelected }
                        .clickableWithHandCursor(role = Role.Tab, onClick = { onSelect(index) })
                        .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontFamily = LocalCodeFontFamily.current,
                    fontSize = 13.sp,
                    color = if (isSelected) GruvboxLight.surface else GruvboxLight.textSecondary,
                )
            }
        }
    }
}
