package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.navigation.Route
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.footer_licenses

@Composable
fun SitePage(
    currentSection: SiteSection?,
    onNavigate: (Route) -> Unit,
    onSelectLanguage: (SiteLanguage) -> Unit,
    scrollState: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(GruvboxLight.pageBackground)
                .verticalScroll(scrollState),
    ) {
        SiteHeader(
            currentSection = currentSection,
            onNavigate = onNavigate,
            onSelectLanguage = onSelectLanguage,
        )
        Column(modifier = Modifier.fillMaxWidth(), content = content)
        SiteFooter(onOpenLicenses = { onNavigate(Route.Licenses) })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SiteFooter(onOpenLicenses: () -> Unit) {
    Column(modifier = Modifier.background(GruvboxLight.surface)) {
        HorizontalDivider(color = GruvboxLight.border)
        PageColumn(verticalPadding = PaddingValues(vertical = 20.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "© 2026 Yu Kobayashi",
                    fontFamily = LocalCodeFontFamily.current,
                    fontSize = 13.sp,
                    color = GruvboxLight.textMuted,
                )
                Box(
                    modifier = Modifier.heightIn(min = 44.dp).clickableWithHandCursor(onClick = onOpenLicenses),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(Res.string.footer_licenses),
                        fontFamily = LocalCodeFontFamily.current,
                        fontSize = 13.sp,
                        color = GruvboxLight.textSecondary,
                    )
                }
            }
        }
    }
}
