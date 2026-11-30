package com.opentune.ui.rtl

import android.graphics.Bitmap
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.opentune.data.library.LibraryStore
import com.opentune.data.settings.AppSettings
import com.opentune.data.settings.ArabicFont
import com.opentune.data.settings.ThemeMode
import com.opentune.i18n.Tr
import com.opentune.ui.settings.SettingsScreen
import com.opentune.ui.theme.FontSettingsSheet
import com.opentune.ui.theme.OpenTuneTheme
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Arabic and right-to-left layouts drawn to build/screenshots/rtl, each Arabic font in turn,
 * with the English left-to-right page as the control.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi", application = android.app.Application::class)
class ArabicRtlScreenshotTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val context get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    @Before fun setUp() {
        AppSettings.init(context)
        LibraryStore.init(context)
    }

    @After fun tearDown() { Tr.use(context, "en") }

    private fun show(arabic: Boolean, font: ArabicFont = ArabicFont.IBM_PLEX_SANS_ARABIC, content: @androidx.compose.runtime.Composable () -> Unit) {
        Tr.use(context, if (arabic) "ar" else "en")
        AppSettings.updateTheme { it.copy(mode = ThemeMode.DARK, dynamicColor = false, arabicFont = font) }
        compose.setContent {
            val direction = if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                OpenTuneTheme(AppSettings.theme.value) {
                    Surface(color = MaterialTheme.colorScheme.background) { content() }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun save(name: String) {
        compose.mainClock.advanceTimeBy(800)
        compose.waitForIdle()
        val view = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bitmap))
        File("build/screenshots/rtl/$name.png").apply { parentFile!!.mkdirs() }.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun settingsHomeEnglishControl() {
        show(arabic = false) { SettingsScreen(PaddingValues(), onBack = {}, onOpenEqualizer = {}, onOpenReplay = {}) }
        save("settings-home-en-ltr")
    }

    @Test fun settingsHomeArabic() {
        show(arabic = true) { SettingsScreen(PaddingValues(), onBack = {}, onOpenEqualizer = {}, onOpenReplay = {}) }
        assertEquals("ar", Tr.language)
        save("settings-home-ar-rtl")
    }

    @Test fun settingsAboutArabic() {
        show(arabic = true) { SettingsScreen(PaddingValues(), onBack = {}, onOpenEqualizer = {}, onOpenReplay = {}) }
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(Tr.t("About")))
        compose.onNodeWithText(Tr.t("About")).performClick()
        compose.mainClock.advanceTimeBy(600)
        compose.waitForIdle()
        save("settings-about-ar-rtl")
    }

    @Test fun fontSheetEachArabicFont() {
        ArabicFont.entries.forEach { font ->
            compose.activityRule.scenario.recreate()
            show(arabic = true, font = font) { FontSettingsSheet(onDismiss = {}) }
            save("font-sheet-ar-${font.name.lowercase()}")
        }
    }

    @Test fun fontSheetEnglishControl() {
        show(arabic = false) { FontSettingsSheet(onDismiss = {}) }
        save("font-sheet-en-ltr")
    }
}
