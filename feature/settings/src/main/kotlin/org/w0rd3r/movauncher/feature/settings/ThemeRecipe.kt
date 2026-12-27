package org.w0rd3r.movauncher.feature.settings

import android.util.JsonReader
import android.util.JsonToken
import java.io.StringReader
import org.json.JSONObject
import org.w0rd3r.movauncher.model.*
import org.w0rd3r.movauncher.ui.MovaStyle

/** Closed, flat and versioned. No arbitrary preference keys, intents, paths or executable content. */
internal data class ThemeRecipe(val s: LauncherSettings, val style: MovaStyle) {
    fun json() = JSONObject().apply {
        put("version", 1)
        put("color", s.baseColour)
        put("shape", s.iconShape.id)
        put("scale", s.iconScale.toString().toDouble())
        put("labels", s.showHomeLabels)
        put("dockOpacity", s.dockBackgroundOpacity.toString().toDouble())
        put("dockLabels", s.showDockLabels)
        put("drawerColumns", s.drawerColumns)
        put("drawerLabels", s.showDrawerLabels)
        put("drawerOpacity", s.drawerBackgroundOpacity.toString().toDouble())
        put("drawerScale", s.drawerIconScale.toString().toDouble())
        put("blur", s.blurBehindDrawer)
        put("themedIcons", s.useThemedIcons)
        put("pageDots", s.showPageIndicator)
        put("font", s.fontFamily)
        put("strength", style.strength)
        put("oled", style.oled)
        put("radius", style.radius)
        put("motion", style.motion)
        put("haptics", style.haptics)
        put("scene", style.scene)
    }

    fun prompt() = """Ты дизайнер Movauncher. Спроси, какой стиль я хочу, если я его ещё не описал. Верни только один плоский JSON без Markdown. Сохрани version=1, меняй лишь нужные поля. Текущая конфигурация:
${json()}
color: ${LauncherSettings.BASE_COLOURS.joinToString()} (chameleon = цвета обоев Android)
shape: ${IconShape.entries.joinToString { it.id }}
font: ${LauncherSettings.FONTS.joinToString()} (default = Google Sans)
scale и drawerScale 0.8..1.3, dockOpacity и drawerOpacity 0..1. drawerColumns целое 3..7.
strength целое 0..100 (для спокойной темы 35..60), radius целое 0..40.
motion целое 0 выключено, 1 плавно, 2 пружины, 3 быстро. scene целое 0 система, 1 светлая, 2 тёмная, 3 день 7–19 и ночь. Остальные поля true/false. Не добавляй других ключей."""

    fun parse(input: String): ThemeRecipe {
        require(input.length in 2..8192)
        val raw = input.trim().removePrefix("```json").removePrefix("```").removeSuffix("```").trim()
        val seen = mutableSetOf<String>()
        var candidate = this
        JsonReader(StringReader(raw)).use { r ->
            fun number(lo: Float, hi: Float): Float {
                require(r.peek() == JsonToken.NUMBER)
                return r.nextDouble().also { require(it.isFinite() && it >= lo.toString().toDouble() && it <= hi.toString().toDouble()) }.toFloat()
            }
            fun integer(lo: Int, hi: Int): Int {
                require(r.peek() == JsonToken.NUMBER)
                return r.nextInt().also { require(it in lo..hi) }
            }
            fun flag(): Boolean { require(r.peek() == JsonToken.BOOLEAN); return r.nextBoolean() }
            fun choice(names: List<String>): String {
                require(r.peek() == JsonToken.STRING)
                return r.nextString().also { require(it in names) }
            }
            r.beginObject()
            while (r.hasNext()) {
                val key = r.nextName()
                require(seen.add(key))
                val (a, b) = candidate
                candidate = when (key) {
                    "version" -> { integer(1,1); candidate }
                    "color" -> candidate.copy(s = a.copy(baseColour = choice(LauncherSettings.BASE_COLOURS.toList())))
                    "shape" -> candidate.copy(s = a.copy(iconShape = IconShape.fromId(choice(IconShape.entries.map { it.id }))))
                    "font" -> candidate.copy(s = a.copy(fontFamily = choice(LauncherSettings.FONTS)))
                    "scale" -> candidate.copy(s = a.copy(iconScale = number(.8f,1.3f)))
                    "drawerScale" -> candidate.copy(s = a.copy(drawerIconScale = number(.8f,1.3f)))
                    "labels" -> candidate.copy(s = a.copy(showHomeLabels = flag()))
                    "dockLabels" -> candidate.copy(s = a.copy(showDockLabels = flag()))
                    "drawerLabels" -> candidate.copy(s = a.copy(showDrawerLabels = flag()))
                    "pageDots" -> candidate.copy(s = a.copy(showPageIndicator = flag()))
                    "themedIcons" -> candidate.copy(s = a.copy(useThemedIcons = flag()))
                    "blur" -> candidate.copy(s = a.copy(blurBehindDrawer = flag()))
                    "dockOpacity" -> candidate.copy(s = a.copy(dockBackgroundOpacity = number(0f,1f)))
                    "drawerOpacity" -> candidate.copy(s = a.copy(drawerBackgroundOpacity = number(0f,1f)))
                    "drawerColumns" -> candidate.copy(s = a.copy(drawerColumns = integer(3,7)))
                    "motion" -> candidate.copy(style = b.copy(motion = integer(0,3)))
                    "strength" -> candidate.copy(style = b.copy(strength = integer(0,100)))
                    "radius" -> candidate.copy(style = b.copy(radius = integer(0,40)))
                    "scene" -> candidate.copy(style = b.copy(scene = integer(0,3)))
                    "oled" -> candidate.copy(style = b.copy(oled = flag()))
                    "haptics" -> candidate.copy(style = b.copy(haptics = flag()))
                    else -> error("Unsupported field")
                }
            }
            r.endObject()
            require(r.peek() == JsonToken.END_DOCUMENT && "version" in seen && seen.size > 1)
        }
        return candidate
    }
}
