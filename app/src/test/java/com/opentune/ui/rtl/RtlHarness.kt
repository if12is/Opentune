package com.opentune.ui.rtl

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.opentune.data.library.LibraryStore
import com.opentune.data.history.History
import com.opentune.data.model.Song
import com.opentune.data.settings.AppSettings
import com.opentune.data.settings.ArabicFont
import com.opentune.data.settings.ThemeMode
import com.opentune.i18n.Tr
import com.opentune.ui.browse.SongActions
import com.opentune.ui.theme.OpenTuneTheme
import java.io.File
import org.junit.After
import org.junit.Before
import org.junit.Rule

/** Shared Arabic / RTL screenshot helpers: a tall canvas, the Arabic locale, fake Arabic data. */
abstract class RtlHarness {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    protected val context get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    @Before fun harnessSetUp() {
        AppSettings.init(context)
        LibraryStore.init(context)
        // Robolectric can't run Haze's blur; the reduced-blur wash lays out the same.
        AppSettings.updateUi { it.copy(reduceBlur = true) }
    }

    /** Songs liked, a playlist and some plays, so list screens have something to draw. */
    protected fun seed(): String {
        History.init(context)
        songs.forEachIndexed { i, s -> repeat(4 - i) { History.record(s, 200_000L) } }
        songs.forEach { LibraryStore.setLiked(it, true) }
        val id = LibraryStore.createPlaylist("قائمة الصباح", songs[0])
        LibraryStore.addAllToPlaylist(id, songs.drop(1))
        return id
    }

    @After fun harnessTearDown() { Tr.use(context, "en"); java.util.Locale.setDefault(java.util.Locale.US) }

    protected val songs = listOf(
        Song("a", "أغنية الصباح", "فيروز", null, "3:42"),
        Song("b", "Morning Song", "Fairuz", null, "4:05"),
        Song("c", "تملي معاك", "عمرو دياب", null, "4:31"),
        Song("d", "سلّمي لي عليه ـًـ", "أم كلثوم", null, "5:12"),
    )
    protected val actions = SongActions(null, false, { _, _, _, _ -> }, {}, {})

    protected fun show(arabic: Boolean = true, font: ArabicFont = ArabicFont.IBM_PLEX_SANS_ARABIC, content: @Composable () -> Unit) {
        Tr.use(context, if (arabic) "ar" else "en")
        java.util.Locale.setDefault(if (arabic) java.util.Locale.forLanguageTag("ar-u-nu-latn") else java.util.Locale.US)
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

    protected fun save(name: String, dialog: Boolean = false, settle: Long = 1_500) {
        compose.mainClock.advanceTimeBy(settle)
        compose.waitForIdle()
        val back = compose.activity.window.decorView
        val bitmap = Bitmap.createBitmap(back.width, back.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        back.draw(canvas)
        if (dialog) org.robolectric.shadows.ShadowDialog.getLatestDialog()?.window?.decorView?.draw(canvas)
        // Trim the empty bottom of tall canvases so each PNG is only as long as the page.
        val bg = bitmap.getPixel(2, bitmap.height - 2)
        var last = bitmap.height - 1
        val row = IntArray(bitmap.width)
        while (last > 400) {
            bitmap.getPixels(row, 0, bitmap.width, 0, last, bitmap.width, 1)
            if (row.any { it != bg }) break
            last--
        }
        val out = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, minOf(bitmap.height, last + 40))
        File("build/screenshots/rtl/$name.png").apply { parentFile!!.mkdirs() }.outputStream().use { out.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
