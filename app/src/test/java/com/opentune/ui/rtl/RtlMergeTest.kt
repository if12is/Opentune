package com.opentune.ui.rtl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.opentune.data.reco.ListenerPortrait
import com.opentune.data.reco.ListenerPortrait.Trait
import com.opentune.data.settings.AppSettings
import com.opentune.data.settings.materialLookApplied
import com.opentune.playback.ShuffleMode
import com.opentune.ui.components.WhatsNew
import com.opentune.ui.components.WhatsNewSheet
import com.opentune.ui.library.ListeningProfileBody
import com.opentune.ui.player.GlassToggle
import com.opentune.ui.player.LyricsTextSheet
import com.opentune.ui.player.ModesPill
import com.opentune.ui.player.PlayerControls
import com.opentune.ui.player.SeekBar
import com.opentune.ui.settings.FloatingLyricsDialog
import com.opentune.ui.theme.AppIcons
import com.opentune.ui.theme.AppLanguage
import com.opentune.ui.theme.PlayerTheme
import com.opentune.ui.welcome.LanguageStep
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** What the upstream 1.2.0 merge brought in, in Arabic RTL and, as a control, English LTR. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h1500dp-xhdpi", application = android.app.Application::class)
class RtlMergeTest : RtlHarness() {
    private val hours = listOf(9, 6, 3, 1, 0, 0, 1, 4, 6, 5, 4, 3, 5, 4, 3, 4, 6, 8, 10, 12, 14, 18, 22, 16)

    private fun portrait() = ListenerPortrait(
        ListenerPortrait.Listening(
            plays = 640, listenedMs = 61L * 3_600_000, activeDays = 71, songs = 412, artists = 96, newArtists = 23,
            firstListenShare = 0.31, finishShare = 0.74, skipShare = 0.18, repeatShare = 0.38, topArtistShare = 0.41,
            topArtists = listOf(ListenerPortrait.ArtistPlays("فيروز", 88), ListenerPortrait.ArtistPlays("Big Thief", 61), ListenerPortrait.ArtistPlays("أم كلثوم", 44)),
            byPart = listOf(0.12, 0.14, 0.18, 0.56), byHour = hours, weekendShare = 0.33,
            sessions = 84, averageSessionMs = 41 * 60_000L, averageSessionSongs = 11.0,
        ),
        listOf(Trait.EVENING, Trait.FINISHER, Trait.ON_REPEAT, Trait.MINOR_KEYS),
        ListenerPortrait.Sound(energy = 0.36, bpm = 112.0, minorShare = 0.64),
        ListenerPortrait.Engine(
            learned = 640, moved = 0.27,
            shifts = listOf(ListenerPortrait.Shift("Songs that flow from this session", 0.7, 1.31), ListenerPortrait.Shift("Songs you skipped before", -2.2, -2.71)),
            discovery = 0.24, newArtistRate = 0.44, knownArtistRate = 0.76, smoothness = 1.87, songsRead = 1_284, soundReady = true,
            artistsKnown = 312, liked = 205,
            session = ListenerPortrait.Session(songs = 14, through = 11, skipped = 2, autoplaySkipStreak = 0, discovery = 0.22),
        ),
    )

    @Test fun profileArabic() { show { ListeningProfileBody(portrait(), PaddingValues(), still = true, onBack = {}) }; save("merge-profile-ar") }
    @Test fun profileEnglish() { show(arabic = false) { ListeningProfileBody(portrait(), PaddingValues(), still = true, onBack = {}) }; save("merge-profile-en") }

    @Test fun languageStepArabic() {
        show { LanguageStep(AppLanguage.SYSTEM, java.util.Locale.forLanguageTag("ar"), rememberLazyGridState(), true) {} }
        save("merge-language-ar")
    }
    @Test fun languageStepEnglish() {
        show(arabic = false) { LanguageStep(AppLanguage.SYSTEM, java.util.Locale.US, rememberLazyGridState(), true) {} }
        save("merge-language-en")
    }

    private fun playerBottom(arabic: Boolean, expressive: Boolean, name: String) {
        AppSettings.init(context)
        AppSettings.updateAll { materialLookApplied(it, expressive) }
        val themeSettings = AppSettings.theme.value
        try {
            compose.mainClock.autoAdvance = false
            show(arabic) {
                PlayerTheme(seed = Color(0xFF3F7FBF), settings = themeSettings) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp)) {
                        SeekBar({ 83_000L }, { 120_000L }, 214_000L, onSeek = {}, wavy = true, playing = true)
                        Spacer(Modifier.height(8.dp))
                        PlayerControls(true, false, true, {}, {}, {})
                        Spacer(Modifier.height(18.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            GlassToggle(ImageVector.vectorResource(AppIcons.Lyrics), "Lyrics", true, {})
                            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { ModesPill(ShuffleMode.ON, false, 0, {}, {}) }
                            GlassToggle(ImageVector.vectorResource(AppIcons.FormatListBulleted), "Queue", false, {})
                        }
                        Spacer(Modifier.height(24.dp))
                        SeekBar({ 83_000L }, { 120_000L }, 214_000L, onSeek = {}, visualizer = true, playing = true)
                    }
                }
            }
            save(name)
        } finally {
            AppSettings.updateAll { materialLookApplied(it, false) }
        }
    }
    @Test fun expressivePlayerArabic() = playerBottom(true, true, "merge-player-expressive-ar")
    @Test fun expressivePlayerEnglish() = playerBottom(false, true, "merge-player-expressive-en")
    @Test fun wavePlayerArabic() = playerBottom(true, false, "merge-player-waves-ar")

    @Test fun lyricsTextArabic() {
        show { Box(Modifier.fillMaxSize()); LyricsTextSheet(listOf("يا مسافر وحدك", "Take me home tonight", "خذني معك", "وأنا هنا أنتظر"), true, {}) }
        save("merge-lyrics-text-ar", dialog = true)
    }
    @Test fun floatingLyricsArabic() {
        show { Box(Modifier.fillMaxSize()); FloatingLyricsDialog {} }
        save("merge-floating-lyrics-ar", dialog = true)
    }
    @Test fun whatsNewArabic() {
        val notes = listOf("1.2.0" to listOf(
            WhatsNew.Note(AppIcons.Mic, "Call the room", "Join a room's call and just talk."),
            WhatsNew.Note(AppIcons.Waves, "A beam for lossless", "When a song plays lossless, a glowing beam runs round the quality pill."),
        ))
        show { Box(Modifier.fillMaxSize()); WhatsNewSheet(notes, "1.2.0") {} }
        save("merge-whats-new-ar", dialog = true)
    }
}
