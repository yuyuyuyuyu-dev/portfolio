package dev.yuyuyuyuyu.website.ui.top

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.yuyuyuyuyu.website.ui.components.AdaptiveGrid
import dev.yuyuyuyuyu.website.ui.components.PageColumn
import dev.yuyuyuyuyu.website.ui.components.SectionHeading
import dev.yuyuyuyuyu.website.ui.components.opensUrl
import dev.yuyuyuyuyu.website.ui.theme.GruvboxLight
import dev.yuyuyuyuyu.website.ui.theme.LocalCodeFontFamily
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import website.shared.generated.resources.Res
import website.shared.generated.resources.contact_email
import website.shared.generated.resources.contact_title
import website.shared.generated.resources.ic_code
import website.shared.generated.resources.ic_mail
import website.shared.generated.resources.ic_open_in_new
import website.shared.generated.resources.ic_x

private data class ContactMethod(
    val serviceName: String,
    val handle: String,
    val url: String,
    val icon: DrawableResource,
    val leavesSite: Boolean,
)

@Composable
fun ContactSection() {
    val contactMethods =
        listOf(
            ContactMethod(
                serviceName = stringResource(Res.string.contact_email),
                handle = "yu.kobayashi@yuyuyuyuyu.dev",
                url = "mailto:yu.kobayashi@yuyuyuyuyu.dev",
                icon = Res.drawable.ic_mail,
                leavesSite = false,
            ),
            ContactMethod(
                serviceName = "GitHub",
                handle = "yuyuyuyuyu-dev",
                url = "https://github.com/yuyuyuyuyu-dev",
                icon = Res.drawable.ic_code,
                leavesSite = true,
            ),
            ContactMethod(
                serviceName = "X",
                handle = "@yuyuyuyuyu_dev",
                url = "https://x.com/yuyuyuyuyu_dev",
                icon = Res.drawable.ic_x,
                leavesSite = true,
            ),
        )
    PageColumn(verticalPadding = PaddingValues(vertical = 64.dp), spacing = 32.dp) {
        SectionHeading(eyebrow = "// contact", title = stringResource(Res.string.contact_title))
        AdaptiveGrid(items = contactMethods, minCellWidth = 300.dp, spacing = 16.dp) { contactMethod, cellModifier ->
            ContactCard(contactMethod = contactMethod, modifier = cellModifier)
        }
    }
}

@Composable
private fun ContactCard(
    contactMethod: ContactMethod,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(size = 10.dp)
    Row(
        modifier =
            modifier
                .clip(shape)
                .background(color = GruvboxLight.surface)
                .border(width = 1.dp, color = GruvboxLight.border, shape = shape)
                .opensUrl(url = contactMethod.url)
                .padding(all = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(44.dp)
                    .background(color = GruvboxLight.inlineCodeBackground, shape = RoundedCornerShape(size = 8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(contactMethod.icon),
                contentDescription = null,
                modifier = Modifier.size(22.dp),
                tint = GruvboxLight.blue,
            )
        }
        Column(modifier = Modifier.weight(weight = 1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = contactMethod.serviceName, fontSize = 13.sp, color = GruvboxLight.textMuted)
            Text(text = contactMethod.handle, fontFamily = LocalCodeFontFamily.current, fontSize = 14.sp)
        }
        if (contactMethod.leavesSite) {
            Icon(
                painter = painterResource(Res.drawable.ic_open_in_new),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = GruvboxLight.textMuted,
            )
        }
    }
}
