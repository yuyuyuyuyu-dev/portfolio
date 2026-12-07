package dev.yuyuyuyuyu.website.ui.licenses

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mikepenz.aboutlibraries.Libs
import dev.yuyuyuyuyu.website.language.SiteLanguage
import dev.yuyuyuyuyu.website.navigation.Route
import dev.yuyuyuyuyu.website.ui.components.IconTextLink
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.components.SectionHeading
import dev.yuyuyuyuyu.website.ui.components.SitePage
import dev.yuyuyuyuyu.website.ui.components.TechChip
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.ic_arrow_forward
import website.shared.generated.resources.licenses_description
import website.shared.generated.resources.licenses_fonts
import website.shared.generated.resources.licenses_hide_text
import website.shared.generated.resources.licenses_libraries
import website.shared.generated.resources.licenses_show_text
import website.shared.generated.resources.licenses_title

private data class LicensedComponent(
    val name: String,
    val detail: String,
    val licenseNames: List<String>,
    val licenseTexts: List<String>,
)

private data class LicensedComponents(
    val fonts: List<LicensedComponent>,
    val libraries: List<LicensedComponent>,
)

@Composable
fun LicensesScreen(
    onNavigate: (Route) -> Unit,
    onSelectLanguage: (SiteLanguage) -> Unit,
) {
    val licensedComponents by produceState<LicensedComponents?>(initialValue = null) {
        value = loadLicensedComponents()
    }
    SitePage(currentSection = null, onNavigate = onNavigate, onSelectLanguage = onSelectLanguage) {
        PageColumn(verticalPadding = PaddingValues(top = 56.dp, bottom = 80.dp), spacing = 56.dp) {
            SectionHeading(
                eyebrow = "// licenses",
                title = stringResource(Res.string.licenses_title),
                description = stringResource(Res.string.licenses_description),
                titleStyle =
                    TextStyle(
                        fontFamily = LocalCodeFontFamily.current,
                        fontSize = 44.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
            )
            val loadedComponents = licensedComponents ?: return@PageColumn
            LicensedComponentGroup(
                title = stringResource(Res.string.licenses_fonts),
                components = loadedComponents.fonts,
            )
            LicensedComponentGroup(
                title = stringResource(Res.string.licenses_libraries),
                components = loadedComponents.libraries,
            )
        }
    }
}

@OptIn(ExperimentalResourceApi::class)
private suspend fun loadLicensedComponents(): LicensedComponents {
    val fonts =
        listOf(
            fontComponent(name = "M PLUS 1 Code", licenseDirectory = "MPLUS1Code"),
            fontComponent(name = "Noto Sans JP", licenseDirectory = "NotoSansJP"),
        )
    val libraries =
        Libs
            .Builder()
            .withJson(Res.readBytes(path = "files/aboutlibraries.json").decodeToString())
            .build()
            .libraries
            .map { library ->
                LicensedComponent(
                    name = library.name,
                    detail = listOfNotNull(library.uniqueId, library.artifactVersion).joinToString(separator = " · "),
                    licenseNames = library.licenses.map { license -> license.name },
                    licenseTexts = library.licenses.mapNotNull { license -> license.licenseContent },
                )
            }.sortedBy { library -> library.name.lowercase() }
    return LicensedComponents(fonts = fonts, libraries = libraries)
}

@OptIn(ExperimentalResourceApi::class)
private suspend fun fontComponent(
    name: String,
    licenseDirectory: String,
): LicensedComponent {
    val licenseText = Res.readBytes(path = "files/licenses/$licenseDirectory/OFL.txt").decodeToString()
    return LicensedComponent(
        name = name,
        detail = licenseText.lineSequence().first(),
        licenseNames = listOf("SIL Open Font License 1.1"),
        licenseTexts = listOf(licenseText),
    )
}

@Composable
private fun LicensedComponentGroup(
    title: String,
    components: List<LicensedComponent>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                Text(
                    text = title,
                    modifier = Modifier.semantics { heading() },
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = components.size.toString(),
                    modifier = Modifier.padding(bottom = 3.dp),
                    fontFamily = LocalCodeFontFamily.current,
                    fontSize = 13.sp,
                    color = GruvboxLight.textMuted,
                )
            }
            HorizontalDivider(color = GruvboxLight.border)
        }
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            components.forEach { component -> LicensedComponentCard(component = component) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LicensedComponentCard(component: LicensedComponent) {
    var showsLicenseText by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(size = 10.dp)
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(color = GruvboxLight.surface, shape = shape)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = component.name,
            modifier = Modifier.semantics { heading() },
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = component.detail,
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 12.sp,
            color = GruvboxLight.textMuted,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            component.licenseNames.forEach { licenseName -> TechChip(label = licenseName) }
        }
        if (component.licenseTexts.isNotEmpty()) {
            IconTextLink(
                label =
                    stringResource(
                        if (showsLicenseText) Res.string.licenses_hide_text else Res.string.licenses_show_text,
                    ),
                icon = Res.drawable.ic_arrow_forward,
                onClick = { showsLicenseText = !showsLicenseText },
            )
        }
        if (showsLicenseText) {
            component.licenseTexts.forEach { licenseText -> LicenseText(text = licenseText) }
        }
    }
}

@Composable
private fun LicenseText(text: String) {
    Text(
        text = text,
        modifier =
            Modifier
                .fillMaxWidth()
                .background(color = GruvboxLight.surfaceSunken, shape = RoundedCornerShape(size = 8.dp))
                .padding(all = 16.dp),
        fontFamily = LocalCodeFontFamily.current,
        fontSize = 12.sp,
        lineHeight = 19.sp,
        color = GruvboxLight.textSecondary,
    )
}
