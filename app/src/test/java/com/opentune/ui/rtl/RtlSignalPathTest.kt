package com.opentune.ui.rtl

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.opentune.data.NerdStats
import com.opentune.data.settings.AppSettings
import com.opentune.data.settings.SignalPathStyle
import com.opentune.playback.AudioFormatInfo
import com.opentune.ui.player.FormatDetailsDialog
import com.opentune.ui.player.SignalPathDialog
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** The signal path dialog and the format cards, in Arabic and (as a control) English, with fake player data. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h1500dp-xhdpi", application = android.app.Application::class)
class RtlSignalPathTest : RtlHarness() {
    private val failing = listOf(
        "Internet Archive (FLAC): no matching recording",
        "Musopen Classical (FLAC): no matching recording",
        "NetEase (FLAC): searching catalogue: HTTP 502",
        "Monochrome (FLAC): searching catalogue: HTTP 403 · access refused",
        "FLAC: no verified matching stream available",
    ).joinToString("\n")

    private val lossless = listOf(
        "Internet Archive (FLAC): no matching recording",
        "NetEase (FLAC): rate limited; asked again in 12 s",
        "Monochrome (FLAC): verified FLAC",
        "JioSaavn: lookup timed out",
        "Verified FLAC available; the track info above shows the source currently playing",
    ).joinToString("\n")

    private fun timeline() = AppSettings.updateUi { it.copy(signalPathStyle = SignalPathStyle.TIMELINE, reduceAnimation = true) }

    private fun youtube() {
        NerdStats.onPlaybackSource(NerdStats.Source("YouTube · cached stream or resolving", bits = null, sampleRate = 48_000, kbps = 129, mediaId = "y",
            selectionDetail = failing))
        NerdStats.onPipeline { it.copy(decoderName = "c2.android.opus.decoder", decoderOutput = "Float32", outputSampleRateHz = 48_000, outputEncoding = "Float32", bufferMs = 500, bufferFrames = 24_000) }
    }

    private fun flac() {
        NerdStats.onPlaybackSource(NerdStats.Source("Monochrome (FLAC)", bits = 24, sampleRate = 96_000, kbps = 3200, mediaId = "x", selectionDetail = lossless))
        NerdStats.onPipeline { it.copy(decoderName = "c2.android.flac.decoder", decoderOutput = "24-bit PCM", outputSampleRateHz = 96_000, outputEncoding = "Float32", bufferMs = 120, bufferFrames = 5760) }
    }

    private fun dialog(name: String, arabic: Boolean = true, format: AudioFormatInfo?) {
        timeline()
        show(arabic) { Box(Modifier.fillMaxSize()); SignalPathDialog(format, {}, songs[0]) }
        save(name, dialog = true, settle = 2_000)
    }

    @Test fun losslessArabic() { flac(); dialog("signalpath-ar-lossless", format = AudioFormatInfo("FLAC", 3200, 96_000, 2, bitDepth = 24)) }
    @Test fun failingArabic() { youtube(); dialog("signalpath-ar-failing", format = AudioFormatInfo("OPUS", 129, 48_000, 2)) }
    @Test fun youtubeArabic() {
        NerdStats.onPlaybackSource(NerdStats.Source("YouTube · cached stream or resolving", sampleRate = 48_000, kbps = 129, mediaId = "y"))
        NerdStats.onPipeline { it.copy(decoderName = "c2.android.opus.decoder", outputSampleRateHz = 48_000, bufferMs = 500, bufferFrames = 24_000) }
        dialog("signalpath-ar-youtube", format = AudioFormatInfo("OPUS", 129, 48_000, 2))
    }
    @Test fun failingEnglish() { youtube(); dialog("signalpath-en-failing", arabic = false, format = AudioFormatInfo("OPUS", 129, 48_000, 2)) }
    @Test fun losslessEnglish() { flac(); dialog("signalpath-en-lossless", arabic = false, format = AudioFormatInfo("FLAC", 3200, 96_000, 2, bitDepth = 24)) }

    @Test fun formatDetailsArabic() {
        flac()
        AppSettings.updateUi { it.copy(signalPathStyle = SignalPathStyle.DETAILS) }
        show { Box(Modifier.fillMaxSize()); FormatDetailsDialog(songs[0], AudioFormatInfo("FLAC", 3200, 96_000, 2, bitDepth = 24), {}, {}) }
        save("formatdetails-ar", dialog = true, settle = 2_000)
    }
    @Test fun formatDetailsEnglish() {
        flac()
        show(arabic = false) { Box(Modifier.fillMaxSize()); FormatDetailsDialog(songs[1], AudioFormatInfo("FLAC", 3200, 96_000, 2, bitDepth = 24), {}, {}) }
        save("formatdetails-en", dialog = true, settle = 2_000)
    }
}
