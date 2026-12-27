package org.w0rd3r.movauncher.feature.settings

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "en")
class FeedbackRowsTest {
    @get:Rule val compose = createComposeRule()

    private val res = RuntimeEnvironment.getApplication().resources
    private val opened = mutableListOf<String>()

    private fun show() {
        // In a Column as in the Feedback section: the rows are slot content, not a layout of their own.
        compose.setContent { Column { FeedbackRows(onOpen = { opened += it }) } }
        compose.waitForIdle()
    }

    @Test fun allThreeChannelsAreListedWithTheirDescriptions() {
        show()

        compose.onNodeWithText(res.getString(R.string.settings_feedback_discussions)).assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.settings_feedback_releases)).assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.settings_feedback_source)).assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.settings_feedback_source_desc)).assertIsDisplayed()
    }

    @Test fun eachRowOpensItsOwnPage() {
        show()

        compose.onNodeWithText(res.getString(R.string.settings_feedback_discussions)).performClick()
        compose.onNodeWithText(res.getString(R.string.settings_feedback_releases)).performClick()
        compose.onNodeWithText(res.getString(R.string.settings_feedback_source)).performClick()

        assertThat(opened).containsExactly(DISCUSSIONS_URL, CHANGELOG_URL, REPO_URL).inOrder()
        assertThat(DISCUSSIONS_URL).isEqualTo("https://github.com/W0rd3r566/Movauncher/issues")
        assertThat(CHANGELOG_URL).isEqualTo("https://github.com/W0rd3r566/Movauncher/releases")
        assertThat(REPO_URL).isEqualTo("https://github.com/W0rd3r566/Movauncher")
    }
}
