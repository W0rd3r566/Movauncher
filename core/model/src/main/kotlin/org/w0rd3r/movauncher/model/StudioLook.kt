package org.w0rd3r.movauncher.model

/** Only visual values. Applying a look never rearranges a workspace or replaces an icon pack. */
data class StudioLook(
    val colour: String,
    val shape: IconShape,
    val scale: Float,
    val labels: Boolean,
    val dock: Float,
) {
    companion object {
        fun current(s: LauncherSettings) = StudioLook(
            s.baseColour, s.iconShape, s.iconScale, s.showHomeLabels, s.dockBackgroundOpacity,
        )
        val presets = listOf(
            StudioLook(LauncherSettings.BASE_COLOUR_VIOLET, IconShape.SQUIRCLE, 1.05f, true, .32f),
            StudioLook(LauncherSettings.BASE_COLOUR_TEAL, IconShape.CIRCLE, .95f, false, .18f),
            StudioLook(LauncherSettings.BASE_COLOUR_ROSE, IconShape.FLOWER, 1.10f, true, .45f),
            StudioLook(LauncherSettings.BASE_COLOUR_BLACK, IconShape.ROUNDED_SQUARE, .90f, false, 0f),
        )
    }
}
