package com.mehery.pushapp_android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = MykaaPink,
    onPrimary = Color.White,
    secondary = MykaaPinkDark,
    onSecondary = Color.White,
    background = Color.White,
    onBackground = MykaaInk,
    surface = Color.White,
    onSurface = MykaaInk,
    surfaceVariant = MykaaBlush,
    outline = MykaaLine,
)

@Composable
fun PushAppAndroidTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content,
    )
}
