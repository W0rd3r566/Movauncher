package org.w0rd3r.movauncher.feature.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.*
import org.w0rd3r.movauncher.model.LauncherSettings
import org.w0rd3r.movauncher.model.StudioLook
import org.w0rd3r.movauncher.ui.LocalMovaStyle
import org.w0rd3r.movauncher.ui.saveStyle

internal val simpleCategories = setOf(SettingsCategory.APPEARANCE, SettingsCategory.HOME, SettingsCategory.WIDGETS,
    SettingsCategory.ICONS, SettingsCategory.ABOUT)

@Composable
internal fun ModeBar(s: LauncherSettings, actions: SettingsActions, simple: Boolean, change: (Boolean) -> Unit) {
    var show by rememberSaveable { mutableStateOf(false) }
    val feedback = LocalHapticFeedback.current
    val enabled = LocalMovaStyle.current.haptics
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        stringArrayResource(R.array.mova_modes).forEachIndexed { index, label ->
            StudioChoice(label, simple == (index == 0), {
                if (enabled) feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                change(index == 0)
            }, Modifier.weight(1f))
        }
    }
    FilledTonalButton(onClick = { show = true }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(stringResource(R.string.mova_json))
    }
    if (show) key(s.homeProfileId) { RecipeEditor(ThemeRecipe(s, LocalMovaStyle.current), actions) { show = false } }
}

@Composable
internal fun StyleControls() {
    val context = LocalContext.current
    val style = LocalMovaStyle.current
    val feedback = LocalHapticFeedback.current
    var expanded by rememberSaveable { mutableStateOf(false) }
    FilledTonalButton(onClick = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.mova_style))
    }
    androidx.compose.animation.AnimatedVisibility(visible = expanded) {
        Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(R.array.mova_scenes, R.array.mova_motion).forEachIndexed { which, labels ->
                StudioLabel(stringResource(if (which == 0) R.string.mova_day else R.string.mova_speed))
                val selected = if (which == 0) style.scene else style.motion
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    stringArrayResource(labels).toList().chunked(2).forEachIndexed { row, options ->
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            options.forEachIndexed { col, label ->
                                val i = row * 2 + col
                                StudioChoice(label, i == selected, {
                                    if (style.haptics) feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    context.saveStyle(if (which == 0) style.copy(scene = i) else style.copy(motion = i))
                                }, Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            listOf(R.string.mova_tint, R.string.mova_corners).forEachIndexed { i, label ->
                val v = if (i == 0) style.strength else style.radius
                val max = if (i == 0) 100 else 40
                var draft by remember(v) { mutableFloatStateOf(v.toFloat()) }
                StudioLabel(stringResource(label, draft.toInt()))
                Slider(value = draft, valueRange = 0f..max.toFloat(), onValueChange = { draft = it },
                    onValueChangeFinished = {
                        context.saveStyle(if (i == 0) style.copy(strength = draft.toInt()) else style.copy(radius = draft.toInt()))
                    })
            }
            listOf(R.string.mova_oled, R.string.mova_touch).forEachIndexed { i, label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(label), Modifier.weight(1f))
                    Switch(checked = if (i == 0) style.oled else style.haptics, onCheckedChange = {
                        context.saveStyle(if (i == 0) style.copy(oled = it) else style.copy(haptics = it))
                    })
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun RecipeEditor(now: ThemeRecipe, actions: SettingsActions, close: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val prefs = remember(context) { context.getSharedPreferences("mova_modes", 0) }
    val undo = "before_" + now.s.homeProfileId
    var raw by rememberSaveable { mutableStateOf("") }
    var checked by rememberSaveable { mutableStateOf(false) }
    val candidate = remember(checked, raw, now) { if (checked) runCatching { now.parse(raw) }.getOrNull() else null }
    fun input(text: String) {
        checked = text.length > 8192
        raw = if (checked) "" else text
    }
    fun toast(id: Int) = Toast.makeText(context, id, Toast.LENGTH_SHORT).show()
    val scope = rememberCoroutineScope()
    val resolver = context.contentResolver
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching {
                checkNotNull(resolver.openOutputStream(uri, "wt")).bufferedWriter().use { it.write(now.json().toString(2)) }
            } }
            toast(if (result.isSuccess) R.string.mova_saved else R.string.mova_error)
        }
    }
    val read = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching {
                checkNotNull(resolver.openInputStream(uri)).bufferedReader().use { reader ->
                    val buffer = CharArray(8193)
                    var size = 0
                    while (size < buffer.size) {
                        val count = reader.read(buffer, size, buffer.size - size)
                        if (count <= 0) break
                        size += count
                    }
                    String(buffer, 0, size)
                }
            } }
            input(result.getOrDefault(""))
            checked = true
        }
    }
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.mova_json), Modifier.weight(1f), style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = close) { Text(stringResource(android.R.string.cancel)) }
                }
                Text(stringResource(R.string.mova_steps))
                Button(onClick = {
                    clipboard.setText(AnnotatedString(now.prompt()))
                    toast(R.string.mova_copied)
                }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.mova_copy)) }
                OutlinedTextField(value = raw, onValueChange = ::input, label = { Text("JSON") },
                    minLines = 3, maxLines = 6, isError = checked && candidate == null, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { input(clipboard.getText()?.text.orEmpty()) }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(android.R.string.paste))
                    }
                    FilledTonalButton(onClick = { checked = true }, modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.mova_check))
                    }
                }
                if (checked && candidate == null) Text(stringResource(R.string.mova_error), color = MaterialTheme.colorScheme.error)
                if (candidate != null) {
                    val changes = remember(candidate, now) {
                        val a = now.json()
                        val b = candidate.json()
                        b.keys().asSequence().filter { a[it] != b[it] }.joinToString("\n") { "$it   ${a[it]} → ${b[it]}" }
                    }
                    CompositionLocalProvider(LocalMovaStyle provides candidate.style) {
                        HomePreview(StudioLook.current(candidate.s), candidate.s)
                    }
                    Text(changes.ifEmpty { stringResource(R.string.mova_same) })
                    Button(enabled = changes.isNotEmpty(), onClick = {
                        actions.applyAppearance(candidate.s) {
                            context.saveStyle(candidate.style)
                            prefs.edit().putString(undo, now.json().toString()).apply()
                            toast(R.string.mova_saved)
                        }
                        close()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.mova_apply)) }
                }
                Row {
                    TextButton(onClick = { read.launch(arrayOf("*/*")) }) { Text(stringResource(R.string.mova_load)) }
                    TextButton(onClick = { export.launch("Movauncher.mova.json") }) { Text(stringResource(R.string.mova_save)) }
                }
                if (prefs.contains(undo)) TextButton(onClick = {
                    input(prefs.getString(undo, "").orEmpty())
                    checked = true
                }) { Text(stringResource(R.string.mova_undo)) }
            }
        }
    }
}
