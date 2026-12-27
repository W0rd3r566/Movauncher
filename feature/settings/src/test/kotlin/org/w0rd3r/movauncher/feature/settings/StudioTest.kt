package org.w0rd3r.movauncher.feature.settings

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.w0rd3r.movauncher.model.LauncherSettings
import org.w0rd3r.movauncher.model.StudioLook

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class StudioTest {
    @get:Rule val compose = createComposeRule()

    @Test fun previewDoesNotWriteUntilApplied() {
        val record = RecordedActions()
        compose.setContent { StudioEntry(LauncherSettings(), record.actions) }
        compose.onNodeWithTag("studio-open").performClick()
        compose.onNodeWithTag("look-1").performScrollTo().performClick()
        compose.runOnIdle { assertThat(record.calls).isEmpty() }
        compose.onNodeWithTag("studio-apply").performClick()
        compose.runOnIdle {
            assertThat(record.calls.single().first).isEqualTo("applyStudioLook")
            assertThat(record.calls.single().second.single()).isEqualTo(StudioLook.presets[1])
        }
    }
}
