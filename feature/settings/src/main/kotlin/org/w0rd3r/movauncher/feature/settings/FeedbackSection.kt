package org.w0rd3r.movauncher.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.w0rd3r.movauncher.ui.expressive.ExpressiveActionRow

internal const val DISCUSSIONS_URL = "https://github.com/W0rd3r566/Movauncher/issues"
internal const val CHANGELOG_URL = "https://github.com/W0rd3r566/Movauncher/releases"
internal const val REPO_URL = "https://github.com/W0rd3r566/Movauncher"

@Composable
internal fun FeedbackRows(onOpen: (String) -> Unit) {
    SettingRow("FB1") {
        ExpressiveActionRow(
            label = stringResource(R.string.settings_feedback_discussions),
            description = stringResource(R.string.settings_feedback_discussions_desc),
            trailingIcon = R.drawable.brand_github,
        ) { onOpen(DISCUSSIONS_URL) }
    }
    SettingRow("FB2") {
        ExpressiveActionRow(
            label = stringResource(R.string.settings_feedback_releases),
            description = stringResource(R.string.settings_feedback_releases_desc),
            trailingIcon = R.drawable.brand_github,
        ) { onOpen(CHANGELOG_URL) }
    }
    SettingRow("FB3") {
        ExpressiveActionRow(
            label = stringResource(R.string.settings_feedback_source),
            description = stringResource(R.string.settings_feedback_source_desc),
            trailingIcon = R.drawable.brand_github,
        ) { onOpen(REPO_URL) }
    }
}
