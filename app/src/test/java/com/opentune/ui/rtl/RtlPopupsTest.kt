package com.opentune.ui.rtl

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.opentune.data.account.AccountStore
import com.opentune.data.account.SavedAccount
import com.opentune.data.SecretSealer
import com.opentune.ui.browse.ListOrder
import com.opentune.ui.browse.ListSortMenu
import com.opentune.ui.components.AccountMenu
import com.opentune.ui.components.AccountMenuNav
import com.opentune.ui.components.ContextMenu
import com.opentune.ui.components.MenuEntry
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Anchored overlays (account card, sort panel, long-press menu) in Arabic RTL and English LTR, each
 * with its anchor on the left and on the right of the screen. PNGs land in build/screenshots/rtl/popup-*.png.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi", application = android.app.Application::class)
class RtlPopupsTest : RtlHarness() {
    private val nav = AccountMenuNav({}, {}, {})
    private val density = 2f // xhdpi
    private fun dp(v: Float) = v * density
    private val left = Rect(dp(16f), dp(56f), dp(60f), dp(100f))
    private val right = Rect(dp(411f - 60f), dp(56f), dp(411f - 16f), dp(100f))

    @After fun signOutAll() { while (AccountStore.signedIn.value) AccountStore.signOut() }

    private fun accounts(two: Boolean) {
        System.setProperty("https.proxyHost", "127.0.0.1"); System.setProperty("https.proxyPort", "9")
        AccountStore.init(context, object : SecretSealer {
            override fun seal(plain: String) = plain
            override fun open(sealed: String) = sealed
            override fun forget() {}
        })
        while (AccountStore.signedIn.value) AccountStore.signOut()
        if (!two) return
        AccountStore.signIn("SAPISID=a/1; SID=a"); AccountStore.signIn("SAPISID=b/1; SID=b")
        val ids = AccountStore.accounts.value.map { it.id }
        @Suppress("UNCHECKED_CAST")
        val flow = AccountStore::class.java.getDeclaredField("_accounts").apply { isAccessible = true }.get(null) as MutableStateFlow<List<SavedAccount>>
        flow.value = listOf(
            SavedAccount(ids[0], "أحمد عامر", "ahmed.amer@gmail.com", null, false),
            SavedAccount(ids[1], "Sara Haddad", "sara.haddad.longaddress@example.com", null, true),
        )
    }

    /** A stand-in for the avatar button, where the menu is anchored. */
    @androidx.compose.runtime.Composable
    private fun Avatar(at: Rect) {
        Box(Modifier.fillMaxSize().drawBehind { drawCircle(Color(0xFF8A6D3B), at.width / 2f, at.center) })
    }

    private fun account(name: String, arabic: Boolean, anchor: Rect, two: Boolean) {
        accounts(two)
        show(arabic) { Avatar(anchor); AccountMenu(nav, anchor, {}) }
        save("popup-$name", dialog = true, settle = 2_000)
    }

    @Test fun accountArabicLeftSignedIn() = account("01-account-ar-left-2accounts", true, left, true)
    @Test fun accountArabicLeftSignedOut() = account("02-account-ar-left-signedout", true, left, false)
    @Test fun accountArabicRightSignedIn() = account("03-account-ar-right-2accounts", true, right, true)
    @Test fun accountEnglishRightSignedIn() = account("04-account-en-right-2accounts", false, right, true)
    @Test fun accountEnglishRightSignedOut() = account("05-account-en-right-signedout", false, right, false)
    @Test fun accountEnglishLeftSignedIn() = account("06-account-en-left-2accounts", false, left, true)

    private fun sort(name: String, arabic: Boolean, end: Boolean) {
        show(arabic) {
            Box(Modifier.fillMaxSize()) {
                Box(Modifier.align(if (end) Alignment.TopEnd else Alignment.TopStart).offset(y = 56.dp).size(44.dp).background(Color(0xFF8A6D3B), CircleShape)) {
                    ListSortMenu(true, ListOrder.A_TO_Z, true, {}, {})
                }
            }
        }
        save("popup-$name", dialog = true, settle = 2_000)
    }

    // "end" is the reading end: the right in English, the left in Arabic.
    @Test fun sortArabicEnd() = sort("10-sort-ar-end-left", true, true)
    @Test fun sortArabicStart() = sort("11-sort-ar-start-right", true, false)
    @Test fun sortEnglishEnd() = sort("12-sort-en-end-right", false, true)
    @Test fun sortEnglishStart() = sort("13-sort-en-start-left", false, false)

    private fun context(name: String, arabic: Boolean, anchor: Rect) {
        show(arabic) {
            Box(Modifier.fillMaxSize())
            ContextMenu(anchor, {}, listOf(
                MenuEntry("Play next", Icons.AutoMirrored.Rounded.PlaylistPlay, 0) {},
                MenuEntry("Add to queue", Icons.Rounded.Add) {},
            )) { androidx.compose.material3.Text("أغنية الصباح") }
        }
        save("popup-$name", dialog = true, settle = 2_000)
    }

    private val tileLeft = Rect(dp(16f), dp(300f), dp(180f), dp(460f))
    private val tileRight = Rect(dp(411f - 180f), dp(300f), dp(411f - 16f), dp(460f))
    @Test fun contextArabicLeft() = context("20-context-ar-left", true, tileLeft)
    @Test fun contextArabicRight() = context("21-context-ar-right", true, tileRight)
    @Test fun contextEnglishLeft() = context("22-context-en-left", false, tileLeft)
    @Test fun contextEnglishRight() = context("23-context-en-right", false, tileRight)

    /** The Library home (the screen the account button sits on), signed in with two accounts. */
    @Test fun libraryHomeArabic() {
        accounts(true); seed()
        show { com.opentune.ui.library.LibraryScreen(androidx.compose.foundation.layout.PaddingValues(), actions, com.opentune.ui.library.LibraryNav({}, {}, {}, {}, {}, {}, {}, {}, {})) }
        save("popup-30-library-home-ar")
    }
}
