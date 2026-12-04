package dev.yuyuyuyuyu.website.ui.work

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.data.Work
import dev.yuyuyuyuyu.website.ui.components.IconTextLink
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import kotlinx.browser.window
import kotlinx.coroutines.await
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.MissingResourceException
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.w3c.fetch.Response
import website.shared.generated.resources.Res
import website.shared.generated.resources.detail_read_on_github
import website.shared.generated.resources.detail_readme_load_failed
import website.shared.generated.resources.detail_readme_unavailable
import website.shared.generated.resources.ic_file
import website.shared.generated.resources.ic_open_in_new
import website.shared.generated.resources.read_original
import website.shared.generated.resources.translation_badge
import website.shared.generated.resources.translation_note

private sealed interface ReadmeLoading {
    data object InProgress : ReadmeLoading

    data object NotTranslated : ReadmeLoading

    data object LoadFailed : ReadmeLoading

    data class Loaded(
        val markdown: String,
    ) : ReadmeLoading
}

@Composable
fun ReadmePanel(
    work: Work,
    showsTranslation: Boolean,
    onScrollToHeading: (headingTop: Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val readme by produceState<ReadmeLoading>(initialValue = ReadmeLoading.InProgress, work, showsTranslation) {
        value =
            if (showsTranslation) {
                loadBundledTranslation(workName = work.name)
            } else {
                fetchReadme(url = work.readmeUrl)
            }
    }
    val shape = RoundedCornerShape(size = 10.dp)
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(shape)
                .background(color = GruvboxLight.surface)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape),
    ) {
        ReadmeFileBar(showsTranslation = showsTranslation)
        if (showsTranslation) {
            TranslationNote(work = work, modifier = Modifier.padding(start = 32.dp, top = 20.dp, end = 32.dp))
        }
        Column(modifier = Modifier.padding(all = 32.dp)) {
            when (val loading = readme) {
                ReadmeLoading.InProgress -> {}

                ReadmeLoading.NotTranslated -> {
                    ReadmeUnavailable(work = work, message = Res.string.detail_readme_unavailable)
                }

                ReadmeLoading.LoadFailed -> {
                    ReadmeUnavailable(work = work, message = Res.string.detail_readme_load_failed)
                }

                is ReadmeLoading.Loaded -> {
                    ReadmeMarkdown(markdown = loading.markdown, work = work, onScrollToHeading = onScrollToHeading)
                }
            }
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
private suspend fun loadBundledTranslation(workName: String): ReadmeLoading =
    try {
        ReadmeLoading.Loaded(markdown = Res.readBytes(path = "files/readmes/ja/$workName.md").decodeToString())
    } catch (_: MissingResourceException) {
        ReadmeLoading.NotTranslated
    }

@OptIn(ExperimentalWasmJsInterop::class)
private suspend fun fetchReadme(url: String): ReadmeLoading {
    val markdown =
        runCatching {
            val response = window.fetch(input = url).await<Response>()
            if (response.ok) response.text().await<JsString>().toString() else null
        }.getOrNull()
    return markdown?.let { ReadmeLoading.Loaded(markdown = it) } ?: ReadmeLoading.LoadFailed
}

@Composable
private fun ReadmeFileBar(showsTranslation: Boolean) {
    Column {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(GruvboxLight.surfaceSunken)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(Res.drawable.ic_file),
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = GruvboxLight.textSecondary,
            )
            Text(
                text = "README.md",
                fontFamily = LocalCodeFontFamily.current,
                fontSize = 13.sp,
                color = GruvboxLight.textSecondary,
            )
            if (showsTranslation) {
                Text(
                    text = stringResource(Res.string.translation_badge),
                    modifier =
                        Modifier
                            .border(
                                width = 1.dp,
                                color = GruvboxLight.borderStrong,
                                shape = RoundedCornerShape(percent = 50),
                            ).padding(horizontal = 8.dp, vertical = 1.dp),
                    fontFamily = LocalCodeFontFamily.current,
                    fontSize = 12.sp,
                    color = GruvboxLight.textSecondary,
                )
            }
        }
        HorizontalDivider(color = GruvboxLight.border)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TranslationNote(
    work: Work,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val shape = RoundedCornerShape(size = 8.dp)
    FlowRow(
        modifier =
            modifier
                .fillMaxWidth()
                .background(color = GruvboxLight.surfaceSunken, shape = shape)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.translation_note),
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = GruvboxLight.textSecondary,
        )
        IconTextLink(
            label = stringResource(Res.string.read_original),
            icon = Res.drawable.ic_open_in_new,
            onClick = { uriHandler.openUri("${work.repositoryUrl}#readme") },
        )
    }
}

@Composable
private fun ReadmeUnavailable(
    work: Work,
    message: StringResource,
) {
    val uriHandler = LocalUriHandler.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(message),
            fontSize = 15.sp,
            color = GruvboxLight.textSecondary,
        )
        IconTextLink(
            label = stringResource(Res.string.detail_read_on_github),
            icon = Res.drawable.ic_open_in_new,
            onClick = { uriHandler.openUri("${work.repositoryUrl}#readme") },
        )
    }
}
