package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.ui.components.AdaptiveGrid
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.components.SectionHeading
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.stack_categories
import website.shared.generated.resources.stack_count
import website.shared.generated.resources.stack_description
import website.shared.generated.resources.stack_frameworks
import website.shared.generated.resources.stack_languages
import website.shared.generated.resources.stack_technologies
import website.shared.generated.resources.stack_title
import website.shared.generated.resources.stack_works

private data class StackTotal(
    val count: Int,
    val label: StringResource,
)

private data class TechUsage(
    val techName: String,
    val workCount: Int,
)

private val stackTotals =
    listOf(
        StackTotal(count = 7, label = Res.string.stack_works),
        StackTotal(count = 14, label = Res.string.stack_technologies),
        StackTotal(count = 5, label = Res.string.stack_categories),
    )

private val languageUsages =
    listOf(
        TechUsage(techName = "Kotlin", workCount = 3),
        TechUsage(techName = "TypeScript", workCount = 2),
        TechUsage(techName = "Bash", workCount = 1),
        TechUsage(techName = "Rust", workCount = 1),
        TechUsage(techName = "Swift", workCount = 1),
    )

private val frameworkUsages =
    listOf(
        TechUsage(techName = "Compose Multiplatform", workCount = 3),
        TechUsage(techName = "Docker", workCount = 1),
        TechUsage(techName = "GitHub Actions", workCount = 1),
        TechUsage(techName = "Gradle", workCount = 1),
        TechUsage(techName = "Jetpack Compose", workCount = 1),
        TechUsage(techName = "Node.js", workCount = 1),
        TechUsage(techName = "React", workCount = 1),
        TechUsage(techName = "SwiftUI", workCount = 1),
        TechUsage(techName = "Tauri", workCount = 1),
    )

@Composable
fun TechStackSection() {
    PageColumn(verticalPadding = PaddingValues(vertical = 64.dp), spacing = 32.dp) {
        SectionHeading(
            eyebrow = "// tech-stack",
            title = stringResource(Res.string.stack_title),
            description = stringResource(Res.string.stack_description),
        )
        AdaptiveGrid(items = stackTotals, minCellWidth = 220.dp, spacing = 16.dp) { total, cellModifier ->
            StackTotalTile(total = total, modifier = cellModifier)
        }
        AdaptiveGrid(
            items =
                listOf(
                    Res.string.stack_languages to languageUsages,
                    Res.string.stack_frameworks to frameworkUsages,
                ),
            minCellWidth = 420.dp,
            spacing = 24.dp,
        ) { (title, usages), cellModifier ->
            UsagePanel(title = stringResource(title), usages = usages, modifier = cellModifier)
        }
    }
}

@Composable
private fun StackTotalTile(
    total: StackTotal,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.panel().padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        Text(
            text = total.count.toString(),
            fontFamily = LocalCodeFontFamily.current,
            fontSize = 44.sp,
            lineHeight = 44.sp,
            fontWeight = FontWeight.SemiBold,
            color = GruvboxLight.blue,
        )
        Text(text = stringResource(total.label), fontSize = 15.sp, color = GruvboxLight.textSecondary)
    }
}

@Composable
private fun UsagePanel(
    title: String,
    usages: List<TechUsage>,
    modifier: Modifier = Modifier,
) {
    val largestWorkCount = usages.maxOf { usage -> usage.workCount }
    Column(
        modifier = modifier.panel().padding(all = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Text(text = title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            usages.forEach { usage ->
                UsageBar(usage = usage, filledFraction = usage.workCount.toFloat() / largestWorkCount)
            }
        }
    }
}

@Composable
private fun UsageBar(
    usage: TechUsage,
    filledFraction: Float,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = usage.techName, fontFamily = LocalCodeFontFamily.current, fontSize = 14.sp)
            Text(
                text = stringResource(Res.string.stack_count, usage.workCount),
                fontFamily = LocalCodeFontFamily.current,
                fontSize = 14.sp,
                color = GruvboxLight.textSecondary,
            )
        }
        val barShape = RoundedCornerShape(size = 4.dp)
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(color = GruvboxLight.inlineCodeBackground, shape = barShape),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth(fraction = filledFraction)
                        .fillMaxHeight()
                        .background(color = GruvboxLight.blue, shape = barShape),
            )
        }
    }
}

private fun Modifier.panel(): Modifier {
    val shape = RoundedCornerShape(size = 10.dp)
    return background(color = GruvboxLight.surface, shape = shape)
        .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
}
