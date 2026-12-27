package org.w0rd3r.movauncher.feature.settings

import android.app.Application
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
class SupportSectionTest {
    @get:Rule val compose = createComposeRule()

    private val res = RuntimeEnvironment.getApplication().resources
    private val opened = mutableListOf<String>()

    private fun show() {
        compose.setContent { SupportSection(onOpen = { opened += it }) }
        compose.waitForIdle()
    }

    @Test fun theSectionShowsItsTitleTextAndAllThreeButtons() {
        show()

        compose.onNodeWithText(res.getString(R.string.settings_support_title)).assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.settings_support_text)).assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.settings_support_github)).assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.settings_support_history)).assertIsDisplayed()
        compose.onNodeWithText(res.getString(R.string.settings_support_report)).assertIsDisplayed()
    }

    @Test fun eachButtonOpensItsOwnPage() {
        show()

        compose.onNodeWithText(res.getString(R.string.settings_support_github)).performClick()
        compose.onNodeWithText(res.getString(R.string.settings_support_history)).performClick()
        compose.onNodeWithText(res.getString(R.string.settings_support_report)).performClick()

        assertThat(opened).containsExactly(SOURCE_URL, HISTORY_URL, REPORT_URL).inOrder()
        assertThat(SOURCE_URL).isEqualTo("https://github.com/W0rd3r566/Movauncher")
        assertThat(HISTORY_URL).isEqualTo("https://github.com/W0rd3r566/Movauncher/commits/codex/movauncher-studio/")
        assertThat(REPORT_URL).isEqualTo("https://github.com/W0rd3r566/Movauncher/issues/new")
    }
}
