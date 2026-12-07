package dev.yuyuyuyuyu.website.ui.gallery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.data.Work
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.navigation.Route
import dev.yuyuyuyuyu.website.ui.components.AdaptiveGrid
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.components.SectionHeading
import dev.yuyuyuyuyu.website.ui.components.SitePage
import dev.yuyuyuyuyu.website.ui.components.SiteSection
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.gallery_description
import website.shared.generated.resources.gallery_title
import website.shared.generated.resources.gallery_works

@Composable
fun GalleryScreen(
    works: List<Work>,
    onNavigate: (Route) -> Unit,
    onSelectLanguage: (SiteLanguage) -> Unit,
) {
    SitePage(
        currentSection = SiteSection.Gallery,
        onNavigate = onNavigate,
        onSelectLanguage = onSelectLanguage,
    ) {
        PageColumn(verticalPadding = PaddingValues(top = 56.dp, bottom = 80.dp), spacing = 56.dp) {
            SectionHeading(
                eyebrow = "// gallery",
                title = stringResource(Res.string.gallery_title),
                description = stringResource(Res.string.gallery_description),
                titleStyle =
                    TextStyle(
                        fontFamily = LocalCodeFontFamily.current,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
            )
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                WorksHeading(workCount = works.size)
                AdaptiveGrid(items = works, minCellWidth = 340.dp, spacing = 16.dp) { work, cellModifier ->
                    WorkCard(
                        work = work,
                        onOpenWork = { onNavigate(Route.WorkDetail(work = work)) },
                        modifier = cellModifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun WorksHeading(workCount: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
            Text(
                text = stringResource(Res.string.gallery_works),
                modifier = Modifier.semantics { heading() },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = workCount.toString(),
                modifier = Modifier.padding(bottom = 3.dp),
                fontFamily = LocalCodeFontFamily.current,
                fontSize = 13.sp,
                color = GruvboxLight.textMuted,
            )
        }
        HorizontalDivider(color = GruvboxLight.border)
    }
}
