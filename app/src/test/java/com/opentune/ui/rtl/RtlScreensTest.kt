package com.opentune.ui.rtl

import androidx.compose.foundation.layout.PaddingValues
import com.opentune.data.model.ShelfItem
import com.opentune.ui.browse.ArtistItemsScreen
import com.opentune.ui.browse.ArtistScreen
import com.opentune.ui.browse.CollectionScreen
import com.opentune.ui.explore.ExploreScreen
import com.opentune.ui.explore.MoodScreen
import com.opentune.ui.home.HomeScreen
import com.opentune.ui.home.SpeedDialScreen
import com.opentune.ui.library.*
import com.opentune.ui.podcasts.*
import com.opentune.ui.radio.RadioScreen
import com.opentune.ui.recognize.RecognizeScreen
import com.opentune.ui.search.SearchScreen
import com.opentune.ui.settings.EqualizerScreen
import com.opentune.ui.settings.LinkDeviceScreen
import com.opentune.ui.spotify.ImportScreen
import com.opentune.ui.together.TogetherScreen
import com.opentune.ui.welcome.WelcomeScreen
import com.opentune.ui.wrapped.WrappedScreen
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Whole screens in Arabic RTL with no network: the states they show offline, empty or loading. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h1400dp-xhdpi", application = android.app.Application::class)
class RtlScreensTest : RtlHarness() {
    private val pad = PaddingValues()
    private val nav = LibraryNav({}, {}, {}, {}, {}, {}, {}, {}, {})

    @Test fun home() { show { HomeScreen(pad, actions, {}, {}, onRecognize = {}) }; save("home") }
    @Test fun explore() { show { ExploreScreen(pad, {}, {}, {}) }; save("explore") }
    @Test fun mood() { show { MoodScreen("هادئ", "FEmusic_moods", null, pad, {}, {}) }; save("mood") }
    @Test fun library() { seed(); show { LibraryScreen(pad, actions, nav) }; save("library") }
    @Test fun allPlaylists() { seed(); show { AllPlaylistsScreen(pad, nav, {}) }; save("all-playlists") }
    @Test fun liked() { seed(); show { LikedScreen(pad, actions, {}) }; save("liked") }
    @Test fun downloads() { show { DownloadsScreen(pad, actions, {}) }; save("downloads") }
    @Test fun downloadedList() { show { DownloadedListScreen("x", pad, actions, {}) }; save("downloaded-list") }
    @Test fun localMusic() { show { LocalMusicScreen(pad, actions, {}) }; save("local-music") }
    @Test fun localPlaylist() { val id = seed(); show { LocalPlaylistScreen(id, pad, actions, {}) }; save("local-playlist") }
    @Test fun replay() { seed(); show { ReplayScreen(pad, actions, {}) }; save("replay") }
    @Test fun history() { seed(); show { ListeningHistoryScreen(pad, actions, {}) }; save("history") }
    @Test fun smartPlaylist() { seed(); val id = com.opentune.data.library.LibraryStore.createSmartPlaylist("الأكثر استماعًا", com.opentune.data.library.SmartRules(minPlays = 1)); show { SmartPlaylistScreen(id, pad, actions, {}, {}, {}) }; save("smart-playlist") }
    @Test fun artist() { show { ArtistScreen("UC1", pad, actions, {}, {}, {}) }; save("artist") }
    @Test fun artistItems() { show { ArtistItemsScreen("ألبومات", "UC1", null, pad, {}, {}) }; save("artist-items") }
    @Test fun collection() { show { CollectionScreen("MPRE1", pad, actions, {}) }; save("collection") }
    @Test fun search() { show { SearchScreen(pad, null, false, {}, {}, {}, {}, onRecognize = {}) }; save("search") }
    @Test fun podcasts() { show { PodcastsScreen(pad, actions, {}, {}, {}) }; save("podcasts") }
    @Test fun podcastShow() { show { PodcastShowScreen("MPSP1", pad, actions, {}, {}) }; save("podcast-show") }
    @Test fun audiobooks() { show { AudiobooksScreen(pad, {}, {}) }; save("audiobooks") }
    @Test fun audiobook() { show { AudiobookScreen("x", pad, actions, {}) }; save("audiobook") }
    @Test fun radio() { show { RadioScreen(pad, actions, {}) }; save("radio") }
    @Test fun recognize() { show { RecognizeScreen(pad, {}, {}) }; save("recognize") }
    @Test fun speedDial() { show { SpeedDialScreen(pad, {}, {}) }; save("speed-dial") }
    @Test fun equalizer() { show { EqualizerScreen(pad, {}) }; save("equalizer") }
    @Test fun linkDevice() { show { LinkDeviceScreen(pad, {}, {}, {}, {}) }; save("link-device") }
    @Test fun together() { show { TogetherScreen(pad, null, {}) }; save("together") }
    @Test fun importScreen() { show { ImportScreen(pad, actions, null, {}, {}) }; save("import") }
    @Test fun welcome() { show { WelcomeScreen({}) }; save("welcome-1") }
    @Test fun wrapped() { seed(); show { WrappedScreen(actions, {}) }; save("wrapped") }
}
