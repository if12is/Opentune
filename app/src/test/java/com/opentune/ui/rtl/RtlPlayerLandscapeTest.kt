package com.opentune.ui.rtl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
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

/** The full player on its side. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w891dp-h411dp-land-xhdpi", application = android.app.Application::class)
class RtlPlayerLandscapeTest : RtlHarness() {
    @Before fun art() {
        SingletonImageLoader.setUnsafe(
            ImageLoader.Builder(context).components { add(FakeImageLoaderEngine.Builder().default(android.graphics.drawable.BitmapDrawable(context.resources, coverArt()).asImage()).build()) }
                .coroutineContext(Dispatchers.Unconfined).build(),
        )
    }

    private val song = Song("x", "أغنية الصباح", "فيروز", "https://covers.invalid/a.jpg", "3:42", albumName = "ألبوم الصباح")
    private val lines = listOf("في منتصف الليل أستيقظ", "More than fun, you're the sanctuary", "يا حبيبي تعال ننسى الدنيا", "وأنا معك دائمًا", "نسّم علينا الهوا")
    private val synced = LyricsState.Found(Lyrics.Synced(lines.mapIndexed { i, t -> LyricLine(i * 20_000L, i * 20_000L + 19_000, t, emptyList(), false) }, "test"))

    private fun shoot(name: String, lyrics: Boolean, arabic: Boolean = true) {
        val state = PlayerUiState(
            song = song, isPlaying = true, isSounding = true, isBuffering = false, hasNext = true, shuffle = false, repeatMode = Player.REPEAT_MODE_OFF,
            durationMs = 222_000, lyrics = synced, queue = songs, currentIndex = 0, upNext = listOf(1, 2, 3),
            sound = SoundSettings(), theme = ThemeSettings(), ui = InterfaceSettings(liquidGlass = false, reduceAnimation = true),
        )
        show(arabic) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
                PlayerLayout(state, position = { 29_000 }, buffered = { 80_000 }, actions = PlayerActions({}, {}, {}, {}, {}, {}, {}, {}, {}), initialLyrics = lyrics)
            }
        }
        compose.mainClock.advanceTimeBy(2_000)
        save(name, settle = 1_000)
    }

    @Test fun cover() = shoot("player-landscape-cover", false)
    @Test fun lyrics() = shoot("player-landscape-lyrics", true)
    @Test fun coverEnglishControl() = shoot("player-landscape-cover-en-ltr", false, arabic = false)
}
