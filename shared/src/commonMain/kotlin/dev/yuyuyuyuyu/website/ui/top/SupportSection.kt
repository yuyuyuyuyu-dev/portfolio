package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.components.SectionHeading
import dev.yuyuyuyuyu.website.ui.components.clickableWithHandCursor
import dev.yuyuyuyuyu.website.ui.components.opensUrl
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.ic_coffee
import website.shared.generated.resources.ic_heart
import website.shared.generated.resources.support_description
import website.shared.generated.resources.support_title

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportSection() {
    PageColumn(verticalPadding = PaddingValues(top = 64.dp, bottom = 72.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            SectionHeading(
                eyebrow = "// support",
                title = stringResource(Res.string.support_title),
                description = stringResource(Res.string.support_description),
                modifier = Modifier.widthIn(max = 640.dp),
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SupportButton(
                    label = "GitHub Sponsors",
                    icon = Res.drawable.ic_heart,
                    iconTint = GruvboxLight.pink,
                    isEmphasized = true,
                    modifier = Modifier.opensUrl(url = "https://github.com/sponsors/yuyuyuyuyu-dev"),
                )
                SupportButton(
                    label = "Buy Me a Coffee",
                    icon = Res.drawable.ic_coffee,
                    iconTint = GruvboxLight.orange,
                    isEmphasized = false,
                    modifier = Modifier.clickableWithHandCursor(onClick = {}),
                )
            }
        }
    }
}

@Composable
private fun SupportButton(
    label: String,
    icon: DrawableResource,
    iconTint: Color,
    isEmphasized: Boolean,
    modifier: Modifier,
) {
    val shape = RoundedCornerShape(size = 8.dp)
    val background = if (isEmphasized) GruvboxLight.text else GruvboxLight.surface
    val borderColor = if (isEmphasized) GruvboxLight.text else GruvboxLight.borderStrong
    Row(
        modifier =
            Modifier
                .heightIn(min = 52.dp)
                .clip(shape)
                .background(color = background)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .then(modifier)
                .padding(horizontal = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = iconTint,
        )
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = if (isEmphasized) GruvboxLight.surface else GruvboxLight.text,
        )
    }
}
