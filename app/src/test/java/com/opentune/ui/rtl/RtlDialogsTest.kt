package com.opentune.ui.rtl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import com.opentune.data.history.History
import com.opentune.data.library.LibraryStore
import com.opentune.data.model.Song
import com.opentune.data.together.RoomCode
import com.opentune.ui.cast.AudioOutputSheet
import com.opentune.ui.cast.CastSheet
import com.opentune.ui.components.AccountMenu
import com.opentune.ui.components.AccountMenuNav
import com.opentune.ui.components.ContextMenu
import com.opentune.ui.components.MenuEntry
import com.opentune.ui.components.PrivacySheet
import com.opentune.ui.components.PrivateShareDialog
import com.opentune.ui.components.RingtoneDialog
import com.opentune.ui.components.WhatsNew
import com.opentune.ui.components.WhatsNewSheet
import com.opentune.ui.library.AddSongsSheet
import com.opentune.ui.player.AutomixSheet
import com.opentune.ui.player.LyricsSourceDialog
import com.opentune.ui.player.RemixSheet
import com.opentune.ui.player.SignalPathDialog
import com.opentune.ui.player.SleepTimerDialog
import com.opentune.ui.player.TrackDetailsDialog
import com.opentune.ui.player.FormatDetailsDialog
import com.opentune.ui.settings.*
import com.opentune.ui.share.LyricCardSheet
import com.opentune.ui.share.ReplayShareSheet
import com.opentune.ui.together.InviteSheet
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Sheets and dialogs, in Arabic. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xhdpi", application = android.app.Application::class)
class RtlDialogsTest : RtlHarness() {
    private val song = songs[0]
    private fun dlg(name: String, content: @androidx.compose.runtime.Composable () -> Unit) {
        show { Box(Modifier.fillMaxSize()); content() }
        save("dialog-$name", dialog = true, settle = 2_000)
    }

    @Test fun sleepTimer() = dlg("sleep-timer") { SleepTimerDialog({}) }
    @Test fun remix() = dlg("remix") { RemixSheet({}) }
    @Test fun automix() = dlg("automix") { AutomixSheet({}) }
    @Test fun audioOutput() = dlg("audio-output") { AudioOutputSheet({}, {}, {}) }
    @Test fun cast() = dlg("cast") { CastSheet({}) }
    @Test fun audioAddons() = dlg("audio-addons") { AudioAddonsSheet({}) }
    @Test fun server() = dlg("server") { ServerDialog({}) }
    @Test fun lastFm() = dlg("lastfm") { LastFmDialog({}) }
    @Test fun listenBrainz() = dlg("listenbrainz") { ListenBrainzDialog({}) }
    @Test fun sponsorBlock() = dlg("sponsorblock") { SponsorBlockDialog({}) }
    @Test fun hidden() = dlg("hidden") { HiddenDialog({}) }
    @Test fun followedArtists() = dlg("followed-artists") { FollowedArtistsDialog({}) }
    @Test fun appIcon() = dlg("app-icon") { AppIconDialog({}) }
    @Test fun lyricsSources() = dlg("lyrics-sources") { LyricsSourcesDialog({}) }
    @Test fun headphones() = dlg("headphones") { HeadphonePickerDialog({}) }
    @Test fun ringtone() = dlg("ringtone") { RingtoneDialog(song, {}) }
    @Test fun lyricsSource() = dlg("lyrics-source") { LyricsSourceDialog(song, 222_000, {}) }
    @Test fun trackDetails() = dlg("track-details") { TrackDetailsDialog(song, 222_000, {}) }
    @Test fun formatDetails() = dlg("format-details") { FormatDetailsDialog(song, null, {}, {}) }
    @Test fun signalPath() = dlg("signal-path") { SignalPathDialog(null, {}, song) }
    @Test fun privacy() = dlg("privacy") { PrivacySheet(null, {}, {}) }
    @Test fun privateShare() = dlg("private-share") { PrivateShareDialog({}, {}, {}) }
    @Test fun accountMenu() = dlg("account-menu") { AccountMenu(AccountMenuNav({}, {}, {}), onDismiss = {}) }
    @Test fun invite() = dlg("invite") { InviteSheet(RoomCode.parse("K7QX-M2PA-9DTE")!!, true, {}) }
    @Test fun addSongs() { val id = seed(); dlg("add-songs") { AddSongsSheet(id, {}) } }
    @Test fun whatsNew() = dlg("whats-new") { WhatsNewSheet(WhatsNew.NOTES, WhatsNew.NOTES.first().first, {}) }
    @Test fun lyricCard() = dlg("lyric-card") { LyricCardSheet(song, listOf("في منتصف الليل أستيقظ", "يا حبيبي تعال ننسى الدنيا", "وأنا معك دائمًا"), 0, {}) }
    @Test fun replayShare() {
        seed()
        val replay = History.replay(History.records.value, 0L)
        dlg("replay-share") { ReplayShareSheet(replay, "2026", {}) }
    }
    @Test fun contextMenu() = dlg("context-menu") {
        ContextMenu(Rect(40f, 300f, 700f, 420f), {}, listOf(
            MenuEntry("Play next", Icons.AutoMirrored.Rounded.PlaylistPlay) {},
            MenuEntry("Add to queue", Icons.Rounded.Add) {},
        ).map { it }) { androidx.compose.material3.Text("أغنية الصباح") }
    }

    @Test fun songMenuPage() = dlg("song-menu-page") { com.opentune.ui.components.SongMenuSheet(song, onDismiss = {}, asPage = true) }

    @Test fun comments() {
        fun c(id: String, who: String, text: String, ago: String, likes: String?, replies: String? = null, creator: Boolean = false) =
            com.opentune.data.comments.SongComments.Comment(id, who, null, text, ago, likes, replies, creator, mine = false)
        val page = com.opentune.data.comments.SongComments.Page(listOf(
            c("1", "@ليلى", "أغنية رائعة، أسمعها كل صباح مع القهوة.", "منذ شهرين", "12K", "184"),
            c("2", "@fairuz.fan", "Still the best voice ever.", "1 year ago", "429K", "976", creator = true),
            c("3", "@سامي", "كلمات تلامس القلب.", "منذ 3 أسابيع", "1.6K"),
        ), next = null, createParams = null)
        dlg("comments") {
            com.opentune.ui.player.CommentsSheet(song, onDismiss = {},
                open = { com.opentune.data.comments.SongComments.Thread(it, first = "t", turnedOff = false, fromVideo = true) }, pageOf = { page })
        }
    }

    @Test fun speedDial() {
        com.opentune.data.history.ListenedCollections.init(context)
        names().forEachIndexed { i, n -> com.opentune.data.history.ListenedCollections.played("MPRE$i", n, "ألبوم • فيروز", null) }
        show { com.opentune.ui.home.SpeedDialScreen(androidx.compose.foundation.layout.PaddingValues(), {}, {}) }
        save("speed-dial-data")
    }

    private fun names() = listOf("أغنية الصباح", "تملي معاك", "ليالي الأنس", "Blue Hour", "قهوتك يا فيروز", "وردة")
}
