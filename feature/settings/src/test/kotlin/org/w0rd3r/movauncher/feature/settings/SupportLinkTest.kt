package org.w0rd3r.movauncher.feature.settings

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], application = Application::class, qualifiers = "en")
class SupportLinkTest {
        private class Starts(base: Context, val installed: Boolean) : ContextWrapper(base) {
        val started = mutableListOf<Intent>()

        override fun startActivity(intent: Intent) {
            if (intent.`package` != null && !installed) throw ActivityNotFoundException()
            started += intent
        }
    }

    private val base get() = RuntimeEnvironment.getApplication()

    @Test fun withoutTheAppThePlainLinkOpensInstead() {
        val context = Starts(base, installed = false)

        openSupportLink(context, REPORT_URL)

        val intent = context.started.single()
        assertThat(intent.`package`).isNull()
        assertThat(intent.dataString).isEqualTo(REPORT_URL)
    }

    @Test fun theOtherPagesAreAlwaysPlainLinks() {
        val context = Starts(base, installed = true)

        openSupportLink(context, SOURCE_URL)
        openSupportLink(context, HISTORY_URL)

        assertThat(context.started.map { it.`package` }).containsExactly(null, null)
        assertThat(context.started.map { it.dataString }).containsExactly(SOURCE_URL, HISTORY_URL).inOrder()
    }
}
