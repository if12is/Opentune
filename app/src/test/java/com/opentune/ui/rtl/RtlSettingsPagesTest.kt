package com.opentune.ui.rtl

import androidx.compose.foundation.layout.PaddingValues
import com.opentune.ui.settings.SettingsScreen
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h3600dp-xhdpi", application = android.app.Application::class)
class RtlSettingsPagesTest : RtlHarness() {
    private fun page(key: String) {
        show { SettingsScreen(PaddingValues(), onBack = {}, onOpenEqualizer = {}, onOpenReplay = {}, startPage = key) }
        save("settings-$key")
    }
    @Test fun account() = page("account")
    @Test fun audio() = page("audio")
    @Test fun playback() = page("playback")
    @Test fun lyrics() = page("lyrics")
    @Test fun look() = page("look")
    @Test fun player() = page("player")
    @Test fun motion() = page("motion")
    @Test fun library() = page("library")
    @Test fun data() = page("data")
    @Test fun history() = page("history")
    @Test fun updates() = page("updates")
    @Test fun about() = page("about")
}
