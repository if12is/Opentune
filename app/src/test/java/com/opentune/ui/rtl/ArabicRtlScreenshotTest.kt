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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.opentune.data.library.LibraryStore
import com.opentune.data.settings.AppSettings
import com.opentune.data.settings.ArabicFont
import com.opentune.data.settings.ThemeMode
import com.opentune.i18n.Tr
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.opentune.data.model.Song
import com.opentune.ui.BottomChrome
import com.opentune.ui.components.SongListItem
import com.opentune.ui.player.MiniPlayer
import com.opentune.ui.player.PlayerControls
import com.opentune.ui.player.SeekBar
import com.opentune.ui.player.VolumeBar
import com.opentune.ui.search.SearchSource
import com.opentune.ui.search.SourceBar
import com.opentune.ui.theme.Text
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
        val theme = AppSettings.theme.value
        compose.setContent {
            val direction = if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                OpenTuneTheme(theme) {
                    Surface(color = MaterialTheme.colorScheme.background) { content() }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun save(name: String, dialog: Boolean = false) {
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val view = if (dialog) org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView else compose.activity.window.decorView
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
            save("font-sheet-ar-${font.name.lowercase()}", dialog = true)
        }
    }

    @Test fun fontSheetEnglishControl() {
        show(arabic = false) { FontSettingsSheet(onDismiss = {}) }
        save("font-sheet-en-ltr", dialog = true)
    }

    private val tabs = listOf(
        com.opentune.ui.ChromeTab("Home", Icons.Outlined.Home, Icons.Rounded.Home),
        com.opentune.ui.ChromeTab("Explore", Icons.Outlined.Explore, Icons.Rounded.Explore),
        com.opentune.ui.ChromeTab("Podcasts", Icons.Outlined.Podcasts, Icons.Rounded.Podcasts),
        com.opentune.ui.ChromeTab("Library", Icons.Outlined.LibraryMusic, Icons.Rounded.LibraryMusic),
    )

    /** Dock, mini player, transport, seek and volume bars, song rows and the search source bar. */
    private fun components(arabic: Boolean, font: ArabicFont = ArabicFont.IBM_PLEX_SANS_ARABIC, name: String) {
        val song = Song("a", "أغنية الصباح", "فيروز", null, "3:42")
        val english = Song("b", "Morning Song", "Fairuz", null, "3:42")
        show(arabic, font) {
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Home", style = MaterialTheme.typography.headlineMedium)
                SongListItem(if (arabic) song else english, onClick = {}, onPlayNext = {}, onAddToQueue = {})
                SongListItem(english, onClick = {}, onPlayNext = {}, onAddToQueue = {})
                SourceBar(SearchSource.entries.first(), onSelect = {})
                MiniPlayer(if (arabic) song else english, isPlaying = true, isBuffering = false, hasNext = true, progress = { 0.35f },
                    onTogglePlay = {}, onNext = {}, onPrevious = {}, onClick = {}, modifier = Modifier.fillMaxWidth().height(64.dp))
                PlayerControls(isPlaying = true, isBuffering = false, hasNext = true, onTogglePlay = {}, onNext = {}, onPrevious = {})
                SeekBar({ 83_000L }, { 120_000L }, 222_000L, onSeek = {})
                VolumeBar()
                Spacer(Modifier.weight(1f))
                BottomChrome(inline = false, tabs = tabs, selected = 1, onSelect = {}, onExpand = {}, searchSelected = false, onSearch = {}, mini = null)
            }
        }
        save(name)
    }

    @Test fun componentsEnglishControl() = components(arabic = false, name = "components-en-ltr")

    @Test fun componentsArabic() = components(arabic = true, name = "components-ar-rtl")

    @Test fun componentsArabicReadex() = components(arabic = true, font = ArabicFont.READEX_PRO, name = "components-ar-readex")

    private fun withDialog(name: String) {
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val back = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(back.width, back.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        back.draw(canvas)
        org.robolectric.shadows.ShadowDialog.getLatestDialog().window!!.decorView.draw(canvas)
        File("build/screenshots/rtl/$name.png").apply { parentFile!!.mkdirs() }.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun songMenu(arabic: Boolean, name: String) {
        val song = Song("a", if (arabic) "أغنية الصباح" else "Morning Song", if (arabic) "فيروز" else "Fairuz", null, "3:42")
        show(arabic) {
            Column(Modifier.fillMaxSize().padding(16.dp)) {
                Spacer(Modifier.height(200.dp))
                SongListItem(song, onClick = {}, onPlayNext = {}, onAddToQueue = {})
            }
        }
        compose.onNodeWithText(song.title).performTouchInput { longClick() }
        withDialog(name)
    }

    @Test fun songMenuEnglishControl() = songMenu(false, "song-menu-en-ltr")

    @Test fun songMenuArabic() = songMenu(true, "song-menu-ar-rtl")

    private fun dialogs(arabic: Boolean, name: String) {
        show(arabic) {
            androidx.compose.foundation.layout.Box(Modifier.fillMaxSize())
            com.opentune.ui.components.ChoiceSheet(
                title = "Quality on Wi-Fi",
                options = com.opentune.data.settings.AudioQuality.entries,
                selected = com.opentune.data.settings.AudioQuality.entries.first(),
                label = { "${it.label} · ${it.summary}" },
                onSelect = {},
                onDismiss = {},
            )
        }
        withDialog(name)
    }

    @Test fun choiceSheetEnglishControl() = dialogs(false, "choice-en-ltr")

    @Test fun choiceSheetArabic() = dialogs(true, "choice-ar-rtl")
}
