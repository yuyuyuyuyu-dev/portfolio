package dev.yuyuyuyuyu.website.ui.work

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.data.Work
import dev.yuyuyuyuyu.website.ui.components.IconTextLink
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.components.SitePage
import dev.yuyuyuyuyu.website.ui.components.SiteSection
import dev.yuyuyuyuyu.website.ui.components.clickableWithHandCursor
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.detail_back_to_gallery
import website.shared.generated.resources.ic_arrow_back
import website.shared.generated.resources.nav_gallery

private val twoColumnMinWidth = 900.dp

@Composable
fun WorkDetailScreen(
    work: Work,
    onOpenTop: () -> Unit,
    onOpenGallery: () -> Unit,
) {
    val showsTranslation = Locale.current.language == "ja"
    SitePage(
        currentSection = SiteSection.Gallery,
        onOpenTop = onOpenTop,
        onOpenGallery = onOpenGallery,
    ) {
        PageColumn(verticalPadding = PaddingValues(top = 32.dp, bottom = 80.dp), spacing = 24.dp) {
            Breadcrumb(workName = work.name, onOpenGallery = onOpenGallery)
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth >= twoColumnMinWidth) {
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        ReadmePanel(
                            work = work,
                            showsTranslation = showsTranslation,
                            modifier = Modifier.weight(weight = 1f),
                        )
                        WorkSummary(work = work, modifier = Modifier.width(300.dp))
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                        WorkSummary(work = work)
                        ReadmePanel(work = work, showsTranslation = showsTranslation)
                    }
                }
            }
            IconTextLink(
                label = stringResource(Res.string.detail_back_to_gallery),
                icon = Res.drawable.ic_arrow_back,
                onClick = onOpenGallery,
            )
        }
    }
}

@Composable
private fun Breadcrumb(
    workName: String,
    onOpenGallery: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(Res.string.nav_gallery),
            modifier = Modifier.heightIn(min = 44.dp).clickableWithHandCursor(onClick = onOpenGallery),
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 13.sp,
            lineHeight = 44.sp,
            color = GruvboxLight.blue,
        )
        Text(text = "/", fontFamily = LocalCodeFontFamily.current, fontSize = 13.sp, color = GruvboxLight.textMuted)
        Text(text = workName, fontFamily = LocalCodeFontFamily.current, fontSize = 13.sp)
    }
}
