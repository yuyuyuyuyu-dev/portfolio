package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.language.LocalSiteLanguage
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.navigation.Route
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.nav_gallery
import website.shared.generated.resources.nav_top

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SiteHeader(
    currentSection: SiteSection?,
    onNavigate: (Route) -> Unit,
    onSelectLanguage: (SiteLanguage) -> Unit,
) {
    val currentLanguage = LocalSiteLanguage.current
    Column(modifier = Modifier.background(GruvboxLight.surface)) {
        PageColumn(verticalPadding = PaddingValues(vertical = 12.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                SiteLogo(onClick = { onNavigate(Route.Top) })
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        NavigationItem(
                            label = stringResource(Res.string.nav_top),
                            isCurrent = currentSection == SiteSection.Top,
                            onClick = { onNavigate(Route.Top) },
                        )
                        NavigationItem(
                            label = stringResource(Res.string.nav_gallery),
                            isCurrent = currentSection == SiteSection.Gallery,
                            onClick = { onNavigate(Route.Gallery) },
                        )
                    }
                    SegmentedToggle(
                        labels = SiteLanguage.entries.map { language -> language.label },
                        selectedIndex = currentLanguage.ordinal,
                        onSelect = { index ->
                            val selectedLanguage = SiteLanguage.entries[index]
                            if (selectedLanguage != currentLanguage) onSelectLanguage(selectedLanguage)
                        },
                    )
                }
            }
        }
        HorizontalDivider(color = GruvboxLight.border)
    }
}

@Composable
private fun SiteLogo(onClick: () -> Unit) {
    Box(
        modifier =
            Modifier
                .heightIn(min = 44.dp)
                .clickableWithHandCursor(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text =
                buildAnnotatedString {
                    append("yuyuyuyuyu")
                    withStyle(SpanStyle(color = GruvboxLight.orange)) { append(".dev") }
                },
            fontFamily = LocalCodeFontFamily.current,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            color = GruvboxLight.text,
        )
    }
}

@Composable
private fun NavigationItem(
    label: String,
    isCurrent: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier =
            Modifier
                .heightIn(min = 44.dp)
                .drawBehind {
                    if (isCurrent) {
                        val underlineHeight = 3.dp.toPx()
                        drawLine(
                            color = GruvboxLight.orange,
                            start = Offset(x = 0f, y = size.height - underlineHeight / 2),
                            end = Offset(x = size.width, y = size.height - underlineHeight / 2),
                            strokeWidth = underlineHeight,
                        )
                    }
                }.clickableWithHandCursor(onClick = onClick)
                .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
            color = if (isCurrent) GruvboxLight.text else GruvboxLight.textSecondary,
        )
    }
}
