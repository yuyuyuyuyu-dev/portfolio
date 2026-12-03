package dev.yuyuyuyuyu.website.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role

fun Modifier.clickableWithHandCursor(
    role: Role = Role.Button,
    onClick: () -> Unit,
): Modifier =
    pointerHoverIcon(icon = PointerIcon.Hand)
        .clickable(role = role, onClick = onClick)

@Composable
fun Modifier.opensUrl(url: String): Modifier {
    val uriHandler = LocalUriHandler.current
    return clickableWithHandCursor(onClick = { uriHandler.openUri(url) })
}
