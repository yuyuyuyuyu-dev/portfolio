package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.language.LocalSiteLanguage
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.ui.components.LinkButton
import dev.yuyuyuyuyu.website.ui.components.LinkButtonStyle
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.hero_contact
import website.shared.generated.resources.hero_name
import website.shared.generated.resources.hero_role
import website.shared.generated.resources.hero_see_works
import website.shared.generated.resources.ic_arrow_forward
import website.shared.generated.resources.ic_open_in_new

private val twoColumnMinWidth = 880.dp

@Composable
fun HeroSection(
    onOpenGallery: () -> Unit,
    onScrollToContact: () -> Unit,
) {
    val cardSide =
        if (LocalSiteLanguage.current == SiteLanguage.Japanese) BusinessCardSide.Front else BusinessCardSide.Back
    PageColumn(verticalPadding = PaddingValues(top = 72.dp, bottom = 64.dp)) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= twoColumnMinWidth) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Profile(
                        onOpenGallery = onOpenGallery,
                        onScrollToContact = onScrollToContact,
                        modifier = Modifier.weight(weight = 1f),
                    )
                    BusinessCard(side = cardSide, modifier = Modifier.weight(weight = 1f).widthIn(max = 600.dp))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(48.dp)) {
                    Profile(onOpenGallery = onOpenGallery, onScrollToContact = onScrollToContact)
                    BusinessCard(side = cardSide)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Profile(
    onOpenGallery: () -> Unit,
    onScrollToContact: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text(
            text = "// Developer Tools Engineer",
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 14.sp,
            color = GruvboxLight.textMuted,
        )
        Text(
            text = stringResource(Res.string.hero_name),
            modifier = Modifier.semantics { heading() },
            fontFamily = LocalCodeFontFamily.current,
            fontWeight = FontWeight.SemiBold,
            fontSize = 56.sp,
            lineHeight = 62.sp,
        )
        Text(
            text = stringResource(Res.string.hero_role),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = GruvboxLight.textSecondary,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Kotlin", "Compose Multiplatform for Web", "Android").forEach { skill -> SkillChip(label = skill) }
        }
        FlowRow(
            modifier = Modifier.padding(top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            LinkButton(
                label = stringResource(Res.string.hero_see_works),
                style = LinkButtonStyle.Filled,
                onClick = onOpenGallery,
                trailingIcon = Res.drawable.ic_arrow_forward,
            )
            LinkButton(
                label = stringResource(Res.string.hero_contact),
                style = LinkButtonStyle.Outlined,
                onClick = onScrollToContact,
            )
            LinkButton(
                label = "dotfiles",
                style = LinkButtonStyle.DashedMonospace,
                onClick = { uriHandler.openUri("https://github.com/yuyuyuyuyu-dev/dotfiles") },
                trailingIcon = Res.drawable.ic_open_in_new,
            )
        }
    }
}
