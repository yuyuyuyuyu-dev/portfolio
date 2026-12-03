package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun LinkButton(
    label: String,
    style: LinkButtonStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingIcon: DrawableResource? = null,
) {
    val shape = RoundedCornerShape(size = 8.dp)
    val contentColor = if (style == LinkButtonStyle.Filled) GruvboxLight.surface else GruvboxLight.text
    val outlined =
        when (style) {
            LinkButtonStyle.Filled -> {
                Modifier.background(color = GruvboxLight.blue, shape = shape)
            }

            LinkButtonStyle.Outlined -> {
                Modifier.border(width = 1.dp, color = GruvboxLight.borderStrong, shape = shape)
            }

            LinkButtonStyle.DashedMonospace -> {
                Modifier.dashedBorder(color = GruvboxLight.borderStrong, cornerRadius = 8.dp)
            }
        }
    Row(
        modifier =
            modifier
                .heightIn(min = 48.dp)
                .clip(shape)
                .then(outlined)
                .clickableWithHandCursor(onClick = onClick)
                .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontFamily = if (style == LinkButtonStyle.DashedMonospace) LocalCodeFontFamily.current else null,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = contentColor,
        )
        if (trailingIcon != null) {
            Icon(
                painter = painterResource(trailingIcon),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = contentColor,
            )
        }
    }
}

@Composable
fun IconTextLink(
    label: String,
    icon: DrawableResource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isEmphasized: Boolean = true,
) {
    val color = if (isEmphasized) GruvboxLight.blue else GruvboxLight.textSecondary
    val fontWeight = if (isEmphasized) FontWeight.Bold else FontWeight.Normal
    Row(
        modifier =
            modifier
                .heightIn(min = 44.dp)
                .clickableWithHandCursor(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, fontSize = 14.sp, fontWeight = fontWeight, color = color)
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = color,
        )
    }
}
