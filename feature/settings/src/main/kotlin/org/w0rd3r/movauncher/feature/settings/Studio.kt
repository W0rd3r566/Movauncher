package org.w0rd3r.movauncher.feature.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.w0rd3r.movauncher.designsystem.theme.basePalette
import org.w0rd3r.movauncher.designsystem.theme.currentBasePalette
import org.w0rd3r.movauncher.model.IconShape
import org.w0rd3r.movauncher.model.LauncherSettings
import org.w0rd3r.movauncher.model.StudioLook
import org.w0rd3r.movauncher.ui.LauncherIcons
import org.w0rd3r.movauncher.ui.expressive.paletteSeed
import kotlin.math.roundToInt

private val LookSaver = listSaver<StudioLook, Any>(
    save = { listOf(it.colour, it.shape.id, it.scale, it.labels, it.dock) },
    restore = { StudioLook(it[0] as String, IconShape.fromId(it[1] as String), it[2] as Float, it[3] as Boolean, it[4] as Float) },
)

@Composable
internal fun StudioEntry(s: LauncherSettings, actions: SettingsActions) {
    var open by rememberSaveable { mutableStateOf(false) }
    val p = currentBasePalette()
    Surface(
        onClick = { open = true }, color = p.container, contentColor = p.onContainer,
        shape = RoundedCornerShape(32.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("studio-open"),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.studio_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.studio_desc), style = MaterialTheme.typography.bodyMedium)
            }
            Box(Modifier.padding(start = 12.dp).size(52.dp).background(p.fill, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
                Icon(painterResource(LauncherIcons.Edit), null, tint = p.onFill)
            }
        }
    }
    if (open) {
        Dialog(onDismissRequest = { open = false }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            StudioEditor(s, onDismiss = { open = false }) {
                actions.applyStudioLook(it)
                open = false
            }
        }
    }
}

@Composable
private fun StudioEditor(s: LauncherSettings, onDismiss: () -> Unit, onApply: (StudioLook) -> Unit) {
    val original = StudioLook.current(s)
    var draft by rememberSaveable(stateSaver = LookSaver) { mutableStateOf(original) }
    val dark = currentBasePalette().dark
    val names = stringArrayResource(R.array.studio_names)
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().widthIn(max = 640.dp).padding(horizontal = 16.dp)) {
            SettingsPageHeader(stringResource(R.string.studio_title), onDismiss)
            BoxWithConstraints(Modifier.weight(1f)) {
                val pinned = maxHeight >= 420.dp
                Column {
                    if (pinned) HomePreview(draft, s)
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!pinned) HomePreview(draft, s)
                        StudioLabel(stringResource(R.string.studio_presets))
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            StudioLook.presets.forEachIndexed { index, look ->
                                StudioChoice(names[index], draft == look, { draft = look }, Modifier.testTag("look-$index"))
                            }
                        }
                        StudioLabel(stringResource(R.string.settings_base_colour))
                        Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup()) {
                            LauncherSettings.BASE_COLOURS.forEach { key ->
                                val name = stringResource(baseColourName(key))
                                val ink = basePalette(paletteSeed(key, s.chameleonLastArgb), dark)
                                val selected = draft.colour == key
                                val corner by animateDpAsState(if (selected) 12.dp else 22.dp, label = "swatch")
                                Box(Modifier.size(52.dp).clip(RoundedCornerShape(24.dp))
                                    .selectable(selected, role = Role.RadioButton) { draft = draft.copy(colour = key) }
                                    .semantics { contentDescription = name }, contentAlignment = Alignment.Center) {
                                    Box(Modifier.size(42.dp).background(ink.fill, RoundedCornerShape(corner)), contentAlignment = Alignment.Center) {
                                        if (selected) Icon(painterResource(LauncherIcons.Check), null, tint = ink.onFill)
                                    }
                                }
                            }
                        }
                        Text(stringResource(baseColourName(draft.colour)), style = MaterialTheme.typography.bodyMedium)
                        StudioLabel(stringResource(R.string.settings_icon_shape))
                        Row(Modifier.horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconShape.entries.forEach { shape ->
                                StudioChoice(stringResource(iconShapeNameRes(shape)), draft.shape == shape, { draft = draft.copy(shape = shape) })
                            }
                        }
                        Text(stringResource(R.string.settings_icon_shape_desc), style = MaterialTheme.typography.bodySmall)
                        StudioSlider(stringResource(R.string.settings_icon_size), draft.scale, .8f..1.3f) { draft = draft.copy(scale = it) }
                        StudioSlider(stringResource(R.string.settings_dock_bg), draft.dock, 0f..1f) { draft = draft.copy(dock = it) }
                        SwitchRow(stringResource(R.string.settings_show_labels), draft.labels) { draft = draft.copy(labels = it) }
                        TextButton(onClick = { draft = original }, enabled = draft != original) { Text(stringResource(R.string.studio_reset)) }
                    }
                }
            }
            Button(onClick = { onApply(draft) }, enabled = draft != original,
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).heightIn(min = 56.dp).testTag("studio-apply")) {
                Text(stringResource(R.string.studio_apply))
            }
        }
    }
}

@Composable
internal fun StudioLabel(label: String) {
    Text(label, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
internal fun StudioChoice(name: String, selected: Boolean, choose: () -> Unit, modifier: Modifier = Modifier) {
    val p = currentBasePalette()
    val edge by animateDpAsState(if (selected) 28.dp else 14.dp, spring(), label = "choice")
    Row(modifier.clip(RoundedCornerShape(edge)).background(if (selected) p.fill else p.card)
        .selectable(selected, role = Role.RadioButton, onClick = choose).heightIn(min = 48.dp)
        .padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        if (selected) Icon(painterResource(LauncherIcons.Check), null, Modifier.size(20.dp).padding(end = 4.dp), tint = p.onFill)
        Text(name, color = if (selected) p.onFill else p.text, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StudioSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, change: (Float) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { StudioLabel(label) }
        Text("${(100 * value).roundToInt()}%")
    }
    val slider = remember(range) { SliderState(value, 0, range) }
    slider.value = value
    Slider(state = slider, onValueChange = { change((it * 100).roundToInt() / 100f) },
        modifier = Modifier.semantics { contentDescription = label })
}

@Composable
internal fun HomePreview(look: StudioLook, s: LauncherSettings) {
    val dark = currentBasePalette().dark
    val palette = org.w0rd3r.movauncher.ui.movaPalette(androidx.compose.ui.platform.LocalContext.current,
        paletteSeed(look.colour, s.chameleonLastArgb), dark, look.colour == LauncherSettings.BASE_COLOUR_CHAMELEON,
        org.w0rd3r.movauncher.ui.LocalMovaStyle.current)
    val backdrop by animateColorAsState(palette.container, label = "wallpaper")
    val iconSize by animateDpAsState((32 * look.scale).dp, label = "icons")
    val radius = org.w0rd3r.movauncher.ui.LocalMovaStyle.current.radius
    val description = stringResource(R.string.studio_preview)
    val symbols = listOf(LauncherIcons.Call, LauncherIcons.Message, LauncherIcons.Search, LauncherIcons.Apps)
    Column(Modifier.fillMaxWidth().background(backdrop, RoundedCornerShape(radius.dp))
        .semantics { contentDescription = description }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(if (s.dockEnabled) 2 else 1) { row ->
            val count = (if (row == 0) s.homeColumns else s.dockColumns).coerceIn(2, 10)
            val band = if (row == 1) Modifier.background(androidx.compose.ui.graphics.Color(0xFF000000).copy(alpha = look.dock), RoundedCornerShape(28.dp)) else Modifier
            Row(Modifier.fillMaxWidth().then(band).padding(vertical = 8.dp)) {
                repeat(count) { i ->
                    val filled = (i + row) % 2 == 0
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(iconSize), contentAlignment = Alignment.Center) {
                            Canvas(Modifier.matchParentSize()) {
                                drawPath(iconShapeOutline(look.shape, size.minDimension).asComposePath(), if (filled) palette.fill else palette.card)
                            }
                            Icon(painterResource(symbols[(i + 2 * row) % symbols.size]), null, Modifier.fillMaxSize(.53f),
                                tint = if (filled) palette.onFill else palette.text)
                        }
                        if (row == 0 && look.labels) {
                            Spacer(Modifier.padding(top = 5.dp).size(23.dp, 3.dp).background(palette.onContainer.copy(alpha = .55f), RoundedCornerShape(50)))
                        }
                    }
                }
            }
        }
    }
}
