package org.w0rd3r.movauncher.ui

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import org.w0rd3r.movauncher.designsystem.theme.*

data class MovaStyle(
    val strength: Int = 60,
    val oled: Boolean = false,
    val radius: Int = 26,
    val motion: Int = 1,
    val haptics: Boolean = true,
    val scene: Int = 0,
)

val LocalMovaStyle = compositionLocalOf { MovaStyle() }
private fun Context.store() = getSharedPreferences("mova_style", Context.MODE_PRIVATE)
private fun SharedPreferences.readStyle() = MovaStyle(
    getInt("strength", 60).coerceIn(0,100), getBoolean("oled", false),
    getInt("radius", 26).coerceIn(0, 40), getInt("motion", 1).coerceIn(0, 3),
    getBoolean("haptics", true), getInt("scene", 0).coerceIn(0, 3),
)
fun Context.saveStyle(style: MovaStyle) {
    store().edit().putInt("strength",style.strength).putBoolean("oled", style.oled)
        .putInt("radius",style.radius).putInt("motion",style.motion)
        .putBoolean("haptics",style.haptics).putInt("scene",style.scene).apply()
}
@Composable
fun rememberMovaStyle(): MovaStyle {
    val context = LocalContext.current
    val prefs = remember(context) { context.store() }
    var style by remember(prefs) { mutableStateOf(prefs.readStyle()) }
    DisposableEffect(prefs) {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> style = prefs.readStyle() }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
    }
    return style
}

/** Neutral tonal surfaces. Use Android's wallpaper roles on S+, never amplify a sampled hue. */
fun movaPalette(context: Context, seed: PaletteSeed, dark: Boolean, wallpaper: Boolean, style: MovaStyle): BasePalette {
    val raw = basePalette(seed, dark)
    val system = if (wallpaper && Build.VERSION.SDK_INT >= 31) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else null
    val neutral = basePalette(PaletteSeed.Mono, dark)
    val amount = style.strength / 100f
    val base = if (dark) Color(0xFF131316) else Color(0xFFFAF9FC)
    val slab = if (dark) Color(0xFF222226) else Color(0xFFF0EFF3)
    val bg = if (style.oled && dark) Color.Black else lerp(base,system?.surface ?: raw.background,amount * .15f)
    val card = lerp(slab,system?.surfaceContainer ?: raw.card,amount * .17f)
    val ink = system?.onSurface ?: neutral.text
    val container = lerp(if (dark) Color(0xFF333338) else Color(0xFFE2E2E9),
        system?.primaryContainer ?: raw.container, amount * if (system != null) .85f else .38f)
    val accent = lerp(if (dark) Color(0xFFBFC0C6) else Color(0xFF54565C),
        system?.primary ?: raw.fill,amount)
    val fill = readableAccent(accent, ink, card)
    return raw.copy(background = bg, card = card, text = ink, dim = neutral.dim, faint = neutral.dim,
        fill = fill, onFill = if (contrast(Color.Black,fill) > contrast(Color.White,fill)) Color.Black else Color.White,
        container = container, onContainer = ink, track = neutral.track, offThumb = neutral.offThumb)
}
private fun readableAccent(accent: Color, ink: Color, card: Color): Color {
    for (i in 0..20) {
        val c = lerp(accent, ink, i / 20f)
        if (contrast(c,card) >= 3.1f) return c
    }
    return ink
}
