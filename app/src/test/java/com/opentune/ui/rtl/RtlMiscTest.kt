package com.opentune.ui.rtl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.asImage
import coil3.test.FakeImageLoaderEngine
import com.opentune.data.ExploreFeed
import com.opentune.data.UpdateCheck
import com.opentune.data.together.RoomCode
import com.opentune.data.together.Together
import com.opentune.i18n.Tr
import com.opentune.ui.account.DiscordLoginScreen
import com.opentune.ui.account.SignInPage
import com.opentune.ui.settings.UpdateDialog
import com.opentune.ui.settings.UpdateRequiredScreen
import com.opentune.ui.remote.TvRemoteScreen
import com.opentune.ui.welcome.WelcomeScreen
import com.opentune.ui.wrapped.WrappedScreen
import kotlinx.coroutines.Dispatchers
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** First run, sign-in, update, remote, Wrapped: the screens that are not lists. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi", application = android.app.Application::class)
class RtlMiscTest : RtlHarness() {
    private val colors = listOf(0xFFE0457B, 0xFF3A7BD5, 0xFF2BB673, 0xFFF2A93B, 0xFF8E44AD, 0xFF16A085)

    @Before fun covers() {
        val engine = FakeImageLoaderEngine.Builder().apply {
            colors.forEachIndexed { i, c -> intercept({ it is String && it.contains("/c$i") }, android.graphics.drawable.ColorDrawable(c.toInt()).asImage()) }
        }.build()
        SingletonImageLoader.setUnsafe(ImageLoader.Builder(context).components { add(engine) }.coroutineContext(Dispatchers.Unconfined).build())
    }

    @Test fun welcome() {
        val artists = listOf("فيروز", "عمرو دياب", "أم كلثوم", "Fairuz", "وردة", "ماجدة الرومي", "محمد منير", "Nancy Ajram", "كاظم الساهر")
            .mapIndexed { i, n -> ExploreFeed.Artist("UC$i", n, "https://img/c${i % 6}") }
        show { WelcomeScreen({}, loadPopular = { artists }, loadSimilar = { emptyList() }) }
        compose.mainClock.advanceTimeBy(1_500)
        save("welcome-0-language")
        compose.onNodeWithText(Tr.t("Continue")).performClick()
        compose.mainClock.advanceTimeBy(1_500)
        save("welcome-1-artists")
        compose.onNodeWithText("فيروز").performClick()
        compose.mainClock.advanceTimeBy(800)
        save("welcome-1b-picked")
        compose.onNodeWithText(Tr.f("Done · 1 artist")).performClick()
        compose.mainClock.advanceTimeBy(1_500)
        save("welcome-2-look")
        compose.onNodeWithText(Tr.t("Continue")).performClick()
        compose.mainClock.advanceTimeBy(1_500)
        save("welcome-3-signin")
    }

    @Test fun wrappedSlides() {
        seed()
        compose.mainClock.autoAdvance = false
        show { WrappedScreen(actions, {}) }
        compose.mainClock.advanceTimeBy(2_500)
        for (i in 0 until 10) {
            save("wrapped-${"%02d".format(i)}", settle = 300)
            // Forward is the left edge in Arabic.
            compose.onRoot().performTouchInput { click(Offset(width * 0.15f, height * 0.62f)) }
            compose.mainClock.advanceTimeBy(2_600)
        }
    }

    private fun signIn(spotify: Boolean, name: String) {
        show {
            SignInPage(
                service = if (spotify) "Spotify" else "YouTube Music",
                brand = if (spotify) Color(0xFF1DB954) else Color(0xFFFF0000),
                icon = if (spotify) Icons.Rounded.GraphicEq else Icons.Rounded.PlayCircle,
                gives = if (spotify) "Your playlists in Library, each song's Canvas, and suggestions made for you" else "Your playlists, liked songs, history and recommendations",
                loading = true, onBack = {},
                hint = if (spotify) "If Google sign-in won't open here, use your Spotify email or username, or a one-time code by email." else null,
            ) { modifier -> Box(modifier.background(Color(0xFFF4F4F4)), contentAlignment = Alignment.Center) { androidx.compose.material3.Text("Sign-in page", color = Color.Black) } }
        }
        compose.onNodeWithContentDescription(Tr.t("Sign-in help")).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        save(name)
    }

    @Test fun signInSpotify() = signIn(true, "signin-spotify")
    @Test fun signInYouTube() = signIn(false, "signin-youtube")

    @Test fun discord() {
        show { DiscordLoginScreen({}) }
        compose.onNodeWithContentDescription(Tr.t("Sign-in help")).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithText(Tr.t("Use OpenTune's form")).performClick()
        compose.mainClock.advanceTimeBy(1_000)
        save("signin-discord")
    }

    private val release = UpdateCheck.Release("0.5.0", "https://example.invalid", "- مشغّل جديد\n- إصلاحات", null, null)

    @Test fun updateRequired() { show { UpdateRequiredScreen(release, 3) }; save("update-required") }
    @Test fun updateDialog() { show { UpdateDialog(release, {}) }; save("dialog-update", dialog = true, settle = 1_500) }
    @Test fun tvRemote() { show { TvRemoteScreen(PaddingValues(), {}) }; save("tv-remote") }

    @Test fun togetherRoom() {
        val code = RoomCode.parse("K7QX-M2PA-9DTE")!!
        val room = Together.Room(
            code = code, hosting = true, myName = "آسيا", phase = Together.Phase.Live, relays = 6, myId = "a",
            members = listOf(com.opentune.data.together.Member("a", "آسيا", host = true), com.opentune.data.together.Member("b", "Ravi"), com.opentune.data.together.Member("c", "مريم")),
            requests = listOf(com.opentune.data.together.Member("d", "كبير")),
            hostName = "آسيا", open = true,
            track = com.opentune.data.together.Track("4NRXx6U8ABQ", "أغنية الصباح", "فيروز"),
            chat = listOf(
                Together.ChatLine("", "Ravi joined", system = true, at = 1_760_000_000_000),
                Together.ChatLine("Ravi", "this one's a classic", at = 1_760_000_060_000),
                Together.ChatLine("آسيا", "ارفع الصوت", mine = true, at = 1_760_000_120_000),
            ),
        )
        show { com.opentune.ui.together.RoomView(room, onBack = {}) }
        save("together-room")
    }

    @Test fun togetherStart() { show { com.opentune.ui.together.StartRoom(code = null, onBack = {}) }; save("together-start") }
    @Test fun togetherInvite() { show { com.opentune.ui.together.TogetherScreen(PaddingValues(), "K7QXM2PA9DTE", onBack = {}) }; save("together-invite") }
}
