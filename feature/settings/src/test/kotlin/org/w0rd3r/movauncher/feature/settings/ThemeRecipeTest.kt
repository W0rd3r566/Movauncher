package org.w0rd3r.movauncher.feature.settings

import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.w0rd3r.movauncher.model.LauncherSettings
import org.w0rd3r.movauncher.ui.MovaStyle

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ThemeRecipeTest {
    private val theme = ThemeRecipe(LauncherSettings(), MovaStyle())
    @Test fun roundTrip() {
        val changed = theme.parse("""{"version":1,"motion":2,"scale":0.8,"drawerScale":1.3,"oled":true,"strength":30}""")
        assertThat(changed.style).isEqualTo(MovaStyle(motion=2, oled=true, strength=30))
        assertThat(changed.s).isEqualTo(theme.s.copy(iconScale=.8f, drawerIconScale=1.3f))
        assertThat(theme.parse(changed.json().toString())).isEqualTo(changed)
        assertThat(theme.prompt()).doesNotContain("homeProfileId")
    }
    @Test fun rejectPartialInvalidConfig() {
        for (bad in listOf("{}", """{"motion":2}""", """{"version":2,"motion":1}""",
            """{"version":1,"motion":1,"motion":2}""", """{"version":1,"scene":1.5}""",
            """{"version":1,"scale":0.79}""", """{"version":1,"oled":"true"}""",
            """{"version":1,"oled":true,"homeProfileId":2}""", """{"version":1,"strength":101}""",
            """{"version":1,"labels":false}{}""", " ".repeat(8193)+theme.json())) {
            assertThat(runCatching { theme.parse(bad) }.isFailure).isTrue()
        }
    }
}
