package com.opentune.ui.rtl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.media3.common.Player
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.asImage
import coil3.test.FakeImageLoaderEngine
import com.opentune.data.lyrics.LyricLine
import com.opentune.data.lyrics.Lyrics
import com.opentune.data.model.Song
import com.opentune.data.settings.InterfaceSettings
import com.opentune.data.settings.SoundSettings
import com.opentune.data.settings.ThemeSettings
import com.opentune.ui.LyricsState
import com.opentune.ui.player.PlayerActions
import com.opentune.ui.player.PlayerLayout
import com.opentune.ui.player.PlayerUiState
import com.opentune.ui.player.coverArt
import kotlinx.coroutines.Dispatchers
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The full player, upright: cover, lyrics, queue. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi", application = android.app.Application::class)
class RtlPlayerTest : RtlHarness() {
    @Before fun art() {
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context).components { add(FakeImageLoaderEngine.Builder().default(android.graphics.drawable.BitmapDrawable(context.resources, coverArt()).asImage()).build()) }
                .coroutineContext(Dispatchers.Unconfined).build(),
        )
    }

    private val song = Song("x", "أغنية الصباح", "فيروز", "https://covers.invalid/a.jpg", "3:42", albumName = "ألبوم الصباح")
    private val lines = listOf("في منتصف الليل أستيقظ", "More than fun, you're the sanctuary", "يا حبيبي تعال ننسى الدنيا", "وأنا معك دائمًا", "نسّم علينا الهوا")
    private val synced = LyricsState.Found(Lyrics.Synced(lines.mapIndexed { i, t -> LyricLine(i * 20_000L, i * 20_000L + 19_000, t, emptyList(), false) }, "test"))

    private fun state(lyrics: LyricsState = synced) = PlayerUiState(
        song = song, isPlaying = true, isSounding = true, isBuffering = false, hasNext = true, shuffle = false, repeatMode = Player.REPEAT_MODE_OFF,
        durationMs = 222_000, lyrics = lyrics, queue = songs, currentIndex = 0, upNext = listOf(1, 2, 3),
        sound = SoundSettings(), theme = ThemeSettings(), ui = InterfaceSettings(liquidGlass = false, reduceAnimation = true), source = "قائمة الصباح",
    )

    private fun styled(name: String, ui: InterfaceSettings) {
        val st = state().copy(ui = ui)
        show {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                PlayerLayout(st, position = { 29_000 }, buffered = { 80_000 }, actions = PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}))
            }
        }
        compose.mainClock.advanceTimeBy(2_000)
        save(name, settle = 1_000)
    }

    @Test fun playerStyles() {
        com.opentune.data.settings.PlayerStyle.entries.forEach { p ->
            compose.activityRule.scenario.recreate()
            styled("player-style-${p.name.lowercase()}", InterfaceSettings(liquidGlass = false, reduceAnimation = true, playerStyle = p))
        }
    }

    @Test fun controlStyles() {
        com.opentune.data.settings.ControlStyle.entries.forEach { c ->
            compose.activityRule.scenario.recreate()
            styled("player-controls-${c.name.lowercase()}", InterfaceSettings(liquidGlass = false, reduceAnimation = true, controlStyle = c))
        }
    }

    private fun layout(name: String, lyrics: LyricsState = synced, initialLyrics: Boolean = false, queue: Boolean = false, arabic: Boolean = true) {
        show(arabic) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                PlayerLayout(state(lyrics), position = { 29_000 }, buffered = { 80_000 }, actions = PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}), initialLyrics = initialLyrics)
            }
        }
        compose.mainClock.advanceTimeBy(2_000)
        if (queue) {
            compose.onNodeWithContentDescription(com.opentune.i18n.Tr.t("Queue")).performClick()
            compose.mainClock.advanceTimeBy(1_500)
        }
        save(name, settle = 1_000)
    }

    @Test fun cover() = layout("player-cover")
    @Test fun coverEnglishControl() = layout("player-cover-en-ltr", arabic = false)
    @Test fun lyrics() = layout("player-lyrics", initialLyrics = true)
    @Test fun lyricsNotFound() = layout("player-lyrics-notfound", LyricsState.NotFound, initialLyrics = true)
    @Test fun lyricsLoading() = layout("player-lyrics-loading", LyricsState.Loading, initialLyrics = true)
    @Test fun queue() = layout("player-queue", queue = true)
}
