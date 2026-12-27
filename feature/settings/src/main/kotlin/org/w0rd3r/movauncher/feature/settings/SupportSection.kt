package org.w0rd3r.movauncher.feature.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.w0rd3r.movauncher.ui.expressive.ExpressiveCard
import org.w0rd3r.movauncher.ui.expressive.ExpressiveSectionTitle
import org.w0rd3r.movauncher.ui.expressive.LocalExpressivePalette

internal const val SOURCE_URL = "https://github.com/W0rd3r566/Movauncher"
internal const val HISTORY_URL = "$SOURCE_URL/commits/codex/movauncher-studio/"
internal const val REPORT_URL = "$SOURCE_URL/issues/new"
internal fun openSupportLink(context: Context, url: String) = openLink(context, url)

@Composable
internal fun SupportSection(onOpen: (String) -> Unit) {
    val p = LocalExpressivePalette.current
    Column(Modifier.fillMaxWidth()) {
        ExpressiveSectionTitle(stringResource(R.string.settings_support_title))
        // The same card as the rows above it, so the section reads as part of the list.
        ExpressiveCard {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_support_text),
                    color = p.dim,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                // A flow row: long labels (de, ru, tr) wrap the second button onto its own line instead of clipping.
                FlowRow(
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    OutlinedButton(
                        onClick = { onOpen(SOURCE_URL) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.text),
                    ) { Text(stringResource(R.string.settings_support_github)) }
                    OutlinedButton(
                        onClick = { onOpen(HISTORY_URL) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.text),
                    ) { Text(stringResource(R.string.settings_support_history)) }
                    OutlinedButton(
                        onClick = { onOpen(REPORT_URL) },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = p.text),
                    ) { Text(stringResource(R.string.settings_support_report)) }
                }
            }
        }
    }
}
