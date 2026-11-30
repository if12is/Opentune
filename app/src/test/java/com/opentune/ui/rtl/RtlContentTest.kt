package com.opentune.ui.rtl

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.asImage
import coil3.test.FakeImageLoaderEngine
import com.opentune.data.Collection
import com.opentune.data.ExploreFeed
import com.opentune.data.history.DailyMixes
import com.opentune.data.library.LibraryCache
import com.opentune.data.model.ArtistPage
import com.opentune.data.model.HomeShelf
import com.opentune.data.model.MoodGenre
import com.opentune.data.model.ShelfItem
import com.opentune.data.podcasts.PodcastEpisode
import com.opentune.data.podcasts.PodcastShow
import com.opentune.ui.browse.ArtistPageView
import com.opentune.ui.browse.CollectionScreen
import com.opentune.ui.explore.ExploreBoard
import com.opentune.ui.home.HomeShelfView
import com.opentune.ui.home.MixesShelf
import com.opentune.ui.home.StreakPills
import com.opentune.ui.podcasts.EpisodeRow
import com.opentune.ui.podcasts.ShowRow
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Pages with data in them, in Arabic: shelves, artist and album pages, Explore, podcasts. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h1800dp-xhdpi", application = android.app.Application::class)
class RtlContentTest : RtlHarness() {
    private val colors = listOf(0xFFE0457B, 0xFF3A7BD5, 0xFF2BB673, 0xFFF2A93B, 0xFF8E44AD, 0xFF16A085)

    @Before fun covers() {
        compose.activity  // make sure the activity exists for the loader
        val engine = FakeImageLoaderEngine.Builder().apply {
            colors.forEachIndexed { i, c -> intercept({ it is String && it.endsWith("/c$i") }, android.graphics.drawable.ColorDrawable(c.toInt()).asImage()) }
        }.build()
        SingletonImageLoader.setUnsafe(ImageLoader.Builder(compose.activity).components { add(engine) }.build())
    }

    private fun cover(i: Int) = "https://img/c${i % colors.size}"
    private val names = listOf("أغنية الصباح", "Morning Song", "تملي معاك", "سلّمي لي عليه", "قهوتك يا فيروز", "ليالي الأنس", "حبيبي يا نور العين", "Blue Hour")
    private val artists = listOf("فيروز", "Fairuz", "عمرو دياب", "أم كلثوم", "ماجدة الرومي", "وردة", "محمد منير", "Nancy Ajram")
    private fun items(n: Int, song: Boolean = false) = (0 until n).map {
        ShelfItem(names[it % names.size], if (song) artists[it % artists.size] else "ألبوم • ${2000 + it}", cover(it), if (song) "v$it" else null, if (song) null else "MPRE$it")
    }

    @Test fun homeShelves() {
        val mixes = listOf(
            DailyMixes.Mix("a", "مزيج اليوم ١", "فيروز، عمرو دياب، أم كلثوم", (0 until 8).map { com.opentune.data.model.Song("s$it", names[it], artists[it], cover(it)) }),
            DailyMixes.Mix("b", "Late night mix", "أغانيك بعد منتصف الليل", (0 until 8).map { com.opentune.data.model.Song("t$it", names[it], artists[it], cover(it + 2)) }),
        )
        show {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                StreakPills(listOf(
                    com.opentune.data.history.Streaks.Badge.DayStreak(12),
                    com.opentune.data.history.Streaks.Badge.ArtistHours("فيروز", 25),
                    com.opentune.data.history.Streaks.Badge.NewArtists(4),
                ))
                HomeShelfView(HomeShelf("اختيارات سريعة", items(8, song = true), "بناءً على ما تسمعه"), {})
                HomeShelfView(HomeShelf("ألبومات لك", items(6), "جديد من فنانيك"), {})
                MixesShelf(mixes, actions)
            }
        }
        save("home-shelves")
    }

    @Test fun artistPage() {
        val page = ArtistPage(
            songs = (0 until 5).map { com.opentune.data.model.Song("v$it", names[it], artists[it], cover(it), "3:4$it") },
            moreSongsBrowseId = "VLPLmore",
            sections = listOf(HomeShelf("الألبومات", items(5)), HomeShelf("أغانٍ منفردة", items(5)), HomeShelf("فنانون مشابهون", items(5))),
            thumbnailUrl = cover(1), name = "فيروز",
            description = "فيروز مغنية لبنانية، تُعدّ من أشهر الأصوات في العالم العربي. بدأت مسيرتها في الأربعينيات وغنّت للأخوين رحباني.",
            subscriberCountText = "1.2M subscribers", monthlyListenerCount = "3.4M monthly listeners",
        )
        show { ArtistPageView("UC1", page, PaddingValues(), actions, {}, {}, {}) }
        save("artist-page")
    }

    private fun collection(id: String, name: String, shotName: String) {
        LibraryCache.init(context)
        LibraryCache.save(Collection(id, name, "فيروز • 2019 • ${songs.size} أغنية", cover(0), (0 until 8).map { com.opentune.data.model.Song("v$it", names[it], artists[it], cover(it), "3:4$it") }), LibraryCache.owner())
        show { CollectionScreen(id, PaddingValues(), actions, {}) }
        save(shotName)
    }

    @Test fun albumPage() = collection("MPREb_album1", "ألبوم الصباح", "album-page")
    @Test fun playlistPage() = collection("VLPLplaylist1", "قائمة المفضلة", "playlist-page")

    @Test fun exploreBoard() {
        val canvas = ExploreFeed.Canvas(
            artists = listOf("فيروز", "عمرو دياب", "أم كلثوم", "Fairuz", "وردة").mapIndexed { i, n -> ExploreFeed.Artist("UC$i", n, cover(i)) },
            tiles = ExploreFeed.weave(listOf(
                listOf("هادئ", "رياضة", "تركيز", "حفلة", "نوم").map { ExploreFeed.Tile.Mood(MoodGenre(it, "FEmusic_moods", it), ExploreFeed.Kind.MOOD) },
                names.take(4).map { ExploreFeed.Tile.Item(ShelfItem(it, "ألبوم • 2025", cover(2), null, "MPRE$it"), "ألبومات جديدة", ExploreFeed.Kind.NEW) },
                listOf("الأفضل عالميًا", "رائج في مصر").map { ExploreFeed.Tile.Item(ShelfItem(it, "قائمة", cover(3), null, "VL$it"), "الرائج", ExploreFeed.Kind.CHART) },
            )),
        )
        show { ExploreBoard(canvas, PaddingValues(), null, {}, {}, {}) }
        save("explore-board")
    }

    @Test fun podcastRows() {
        show {
            Column(Modifier.fillMaxSize()) {
                ShowRow(PodcastShow("MPSP1", "بودكاست فنجان", "عبدالرحمن أبو مالح", cover(1))) {}
                listOf(
                    PodcastEpisode("a1", "كيف تبني عادات صغيرة تدوم طويلًا", "بودكاست فنجان", "MPSP2", cover(2), published = "منذ 11 ساعة", durationText = "1 hr 8 min", description = "حلقة عن العادات الصغيرة وكيف تغيّر حياتنا."),
                    PodcastEpisode("a2", "Using Your Nervous System", "Huberman Lab", "MPSP3", cover(3), published = "Sep 25, 2025", durationText = "38 min"),
                ).forEach { EpisodeRow(it, actions, showShow = true, onOpenShow = {}) {} }
            }
        }
        save("podcast-rows")
    }
}
