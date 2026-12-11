package com.opentune.ui.player

import com.opentune.ui.theme.AppShapes

import android.media.AudioManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import com.opentune.ui.theme.Icon
import androidx.compose.material3.MaterialTheme
import com.opentune.ui.theme.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalContext
import com.opentune.ui.theme.isArabicUi
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.opentune.data.NerdStats
import com.opentune.data.settings.AppSettings
import com.opentune.playback.AudioFormatInfo
import com.opentune.playback.BitPerfectUsb
import com.opentune.ui.components.FloatingCard
import com.opentune.ui.components.SheetButton
import com.opentune.ui.components.SheetTone
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.res.vectorResource
import com.opentune.ui.theme.AppIcons

/**
 * Every stage the sound passes through, from the stream to the speaker, as
 * BitChord lays it out: track info, decoder, resampler, DSP and output, each
 * a node on one rail with what the player reports about it. A light runs down
 * the rail, goes once and a half round each node's ring, and moves on.
 */
@Composable
fun SignalPathDialog(format: AudioFormatInfo?, onDismiss: () -> Unit, song: com.opentune.data.model.Song? = null) {
    // The format cards unless the pipeline was chosen in Settings, or asked for from the cards.
    val chosen = AppSettings.ui.collectAsState().value.signalPathStyle
    var pipeline by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    if (chosen == com.opentune.data.settings.SignalPathStyle.DETAILS && !pipeline) {
        FormatDetailsDialog(song, format, onDismiss, onPipeline = { pipeline = true })
        return
    }
    val context = LocalContext.current
    val am = remember { context.getSystemService(AudioManager::class.java) }
    val eq by AppSettings.equalizer.collectAsState()
    val sound by AppSettings.sound.collectAsState()
    val pb by AppSettings.playback.collectAsState()
    val source by NerdStats.playbackSource.collectAsState()
    val addons by com.opentune.data.addons.AddonStore.addons.collectAsState()
    // The names the playing source may be badged for: only AerTune itself, proven by its origin.
    val officialNames = remember(addons) { addons.filter { com.opentune.ui.components.isOfficialAddon(it.base) }.map { it.manifest.name }.toSet() }
    val lossless by NerdStats.externalSource.collectAsState()
    val gain by NerdStats.loudnessGainDb.collectAsState()
    val speakerHold by NerdStats.loudnessOffOnSpeaker.collectAsState()
    val pipe by NerdStats.pipeline.collectAsState()
    val device = rememberOutputDeviceName()
    val route = rememberOutputRoute()
    val bitPerfect by BitPerfectUsb.status.collectAsState()
    val mixerRate = am?.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull()
    val volume = am?.getStreamVolume(AudioManager.STREAM_MUSIC)
    val maxVolume = am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

    val codec = format?.codec
    val isLossless = isHighestQuality(source, format)
    val bits = format?.bitDepth ?: source?.bits
    val rate = format?.sampleRateHz ?: source?.sampleRate
    val channels = format?.channels
    val measured by com.opentune.playback.MeasuredBitrate.kbps.collectAsState()
    val kbps = com.opentune.playback.bestKbps(format, measured, source?.kbps)
    val pcmKbps = if (isLossless && bits != null && rate != null && channels != null) bits.toLong() * rate * channels / 1000 else null
    val trackRate = pipe.outputSampleRateHz ?: rate
    val resampled = trackRate != null && mixerRate != null && trackRate != mixerRate

    val tr = com.opentune.i18n.Tr
    val dspStages = buildList {
        if (eq.enabled) add("Equalizer")
        if (sound.bassBoost > 0) add("Bass boost")
        if (pb.spatialAudio) add("Stereo widening")
        if (sound.space != com.opentune.data.settings.Space3DSpeed.OFF) add("3D sound")
        else if (sound.eightD != com.opentune.data.settings.EightD.OFF) add("8D")
        if (pb.clarity) add("Clarity")
        if (eq.balance != 0f) add("Balance")
    }.map(tr::t)
    val pcmFormat = if (pb.floatOutput) "Float32" else tr.t("16-bit PCM")

    val stages = listOf(
        Stage(
            ImageVector.vectorResource(AppIcons.Description), "Track info",
            emptyList(),
            content = {
                TrackInfo(
                    source = source?.provider?.let { tr.t(it).removePrefix("YouTube \u00B7 ") } ?: tr.t("Waiting for the stream"),
                    specs = listOfNotNull(
                        codec,
                        if (isLossless) bits?.let { "\u200E$it-bit\u200E" } else null,
                        rate?.let(::khz),
                        kbps?.takeIf { it > 0 }?.let { tr.f("{0} kbps", it) },
                        channels?.let(::channelLabel),
                    ),
                    pcmKbps = pcmKbps,
                    picked = source?.selectionDetail,
                    officialNames = officialNames,
                )
            },
        ),
        Stage(
            ImageVector.vectorResource(AppIcons.Memory), "Decoder",
            listOfNotNull(
                "Decoder Name" to (pipe.decoderName ?: tr.t(if (pipe.offload) "Hardware offload" else "Starting…")),
                pipe.decoderOutput?.let { "Format" to it },
            ),
        ),
        Stage(
            ImageVector.vectorResource(AppIcons.Tune), "Resampler",
            listOf(
                "I/O Rate" to (if (trackRate != null) tr.f("{0} \u2192 {1}", khz(trackRate), khz(mixerRate ?: trackRate)) else tr.t("Unknown")),
                "Type" to tr.t(if (resampled) "Android mixer resampler" else "None"),
                "Cutoff" to "\u2014",
                "Quality" to tr.t(if (resampled) "Resampled" else "Passthrough"),
            ),
        ),
        Stage(
            ImageVector.vectorResource(AppIcons.GraphicEq), "DSP",
            listOfNotNull(
                "PCM Format" to pcmFormat,
                "Effects" to (if (dspStages.isEmpty()) tr.t("Bypassed") else dspStages.joinToString(if (isArabicUi) "\u060C " else ", ")),
                "Tempo" to (if (sound.speed == 1f && sound.pitch == 1f) "1.00x" else tr.f("{0}x speed, {1}x pitch", String.format(Locale.ROOT, "%.2f", sound.speed), String.format(Locale.ROOT, "%.2f", sound.pitch))),
                "Loudness" to when {
                    !pb.loudnessNormalization -> tr.t("Off")
                    lossless != null -> tr.t("Not measured for this master")
                    speakerHold && (gain ?: 0f) > 0.05f -> tr.f("{0} dB, phone speaker", String.format(Locale.ROOT, "%+.1f", gain))
                    speakerHold -> tr.t("Full level on the phone speaker")
                    gain == null -> tr.t("Measuring")
                    else -> tr.f("{0} dB", String.format(Locale.ROOT, "%+.1f", gain))
                },
                "Dither" to tr.t(if (pb.floatOutput) "Bypassed (float)" else "TPDF, noise shaped"),
                "System effects" to tr.t(if (pb.systemEffects) "Open" else "Closed"),
                pipe.bufferMs?.let { ms -> "Buffer" to (pipe.bufferFrames?.let { tr.f("{0} ms ({1} frames)", ms, it) } ?: tr.f("{0} ms", ms)) },
            ),
        ),
        Stage(
            if (route == OutputRoute.PHONE) ImageVector.vectorResource(AppIcons.Speaker) else route.icon,
            "Output",
            listOfNotNull(
                "Device" to tr.t(device),
                "AudioTrack" to listOfNotNull(pipe.outputEncoding?.let(tr::t) ?: pcmFormat, trackRate?.let(::khz)).joinToString(" / "),
                mixerRate?.let { "System" to tr.f("AudioFlinger mixer, {0}", khz(it)) },
                when (val bp = bitPerfect) {
                    is BitPerfectUsb.Status.Active -> "Bit-perfect" to tr.f("{0}, {1} {2}-bit", bp.device, khz(bp.sampleRate), bp.bits)
                    is BitPerfectUsb.Status.NoMatch -> "Bit-perfect" to tr.f("DAC lacks {0}", khz(bp.sampleRate))
                    BitPerfectUsb.Status.NoDac -> "Bit-perfect" to tr.t("Waiting for a USB DAC")
                    BitPerfectUsb.Status.Unsupported -> "Bit-perfect" to tr.t("Needs Android 14")
                    BitPerfectUsb.Status.Off -> null
                },
                if (volume != null && maxVolume != null) "Volume" to tr.f("{0} of {1}", volume, maxVolume) else null,
            ),
        ),
    )

    FloatingCard(
        onDismiss = onDismiss,
        title = "Audio Pipeline",
        expandable = true,
        fullFraction = 1f,
        fitContent = false,
        actions = { SheetButton("Done", onClick = onDismiss, modifier = Modifier.weight(1f), tone = SheetTone.Primary, closes = true) },
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            Text(
                "Live signal path, decoder to output",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 14.dp),
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Timeline(stages)
        }
    }
}

/** One node on the pipeline: an icon, its name, and what the player says about it. */
private data class Stage(
    val icon: ImageVector,
    val title: String,
    val rows: List<Pair<String, String>>,
    /** Drawn in place of [rows], for a stage laid out its own way. */
    val content: (@Composable () -> Unit)? = null,
)

/**
 * Track info, laid out to scan: the source large, the format as small chips,
 * then what each source answered when the stream was picked, one row each with
 * a status pill for how it went and its reason underneath.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun TrackInfo(source: String, specs: List<String>, pcmKbps: Long?, picked: String?, officialNames: Set<String> = emptySet()) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
        // One badge per surface, at the highest identity mention: the title
        // when AerTune is the playing source, else its line in the answers.
        val titleOfficial = source in officialNames
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(source, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = colors.onSurface)
            if (titleOfficial) com.opentune.ui.components.OfficialBadge(Modifier.padding(start = 8.dp))
        }
        if (specs.isNotEmpty()) {
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
            ) {
                specs.forEach { spec ->
                    Text(
                        spec,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurface,
                        modifier = Modifier
                            .clip(AppShapes.extraSmall)
                            .background(colors.onSurface.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
        if (pcmKbps != null) {
            Text(com.opentune.i18n.Tr.f("{0} kbps of PCM once decoded", pcmKbps), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
        }
        val answers = picked?.let(::sourceAnswers).orEmpty()
        val badgeAnswer = if (titleOfficial) -1 else answers.indexOfFirst { it.who != null && it.who in officialNames }
        if (answers.isNotEmpty()) {
            Text(
                "HOW IT WAS CHOSEN",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .background(colors.onSurface.copy(alpha = 0.05f))
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.4f), androidx.compose.foundation.shape.RoundedCornerShape(16.dp)),
            ) {
                answers.forEachIndexed { i, a ->
                    if (i > 0) HorizontalDivider(Modifier.padding(horizontal = 14.dp), color = colors.outlineVariant.copy(alpha = 0.35f))
                    SourceRow(a, badge = i == badgeAnswer)
                }
            }
        }
    }
}

/** One source: its name with a pill for how it went, and the reason under it, wrapping as far as it needs. */
@Composable
private fun SourceRow(a: SourceAnswer, badge: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val tone = when (a.outcome) {
        SourceAnswer.Outcome.CHOSEN -> Color(0xFF4ADE80)
        SourceAnswer.Outcome.TROUBLE -> Color(0xFFFBBF24)
        SourceAnswer.Outcome.NONE -> colors.onSurface.copy(alpha = 0.7f)
    }
    val status = when (a.outcome) {
        SourceAnswer.Outcome.CHOSEN -> "Used"
        SourceAnswer.Outcome.TROUBLE -> "Problem"
        SourceAnswer.Outcome.NONE -> "No match"
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    a.who?.let(SourceReport::name) ?: a.reason(),
                    Modifier.weight(1f, fill = false),
                    style = if (a.who != null) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall,
                    fontWeight = if (a.who != null) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (a.who != null) colors.onSurface else colors.onSurfaceVariant,
                )
                if (badge) com.opentune.ui.components.OfficialBadge(Modifier.padding(start = 8.dp))
            }
            Row(
                Modifier
                    .padding(start = 8.dp)
                    .clip(CircleShape)
                    .background(tone.copy(alpha = 0.16f))
                    .padding(horizontal = 9.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(tone))
                Text(status, Modifier.padding(start = 5.dp), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = tone, maxLines = 1)
            }
        }
        if (a.who != null) Text(a.reason(), style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
    }
}

private fun khz(hz: Int): String = com.opentune.i18n.Tr.f("{0} kHz", String.format(Locale.ROOT, "%.1f", hz / 1000.0).removeSuffix(".0"))

private fun channelLabel(n: Int) = when (n) {
    1 -> "Mono"
    2 -> "Stereo"
    else -> com.opentune.i18n.Tr.f("{0} (Surround)", n)
}

private val RAIL_WIDTH = 44.dp
private val NODE_SIZE = 32.dp

/** The node's centre down from the top of its row. */
private val NODE_CENTER = 30.dp

/** How fast the light travels along the rail and round the rings. */
private const val BEAM_DP_PER_S = 260f

/** A rest between runs, with the rail dark. */
private const val BEAM_REST_MS = 700L

/** The share of the last turn the light takes to fade out over. */
private const val BEAM_FADE = 0.35f

/**
 * The nodes down one rail. The rail, the rings' glow and the light are all
 * drawn here, over the rows, from a clock read only while drawing, so a frame
 * of the animation redraws without recomposing the page.
 */
@Composable
private fun Timeline(stages: List<Stage>) {
    val still = AppSettings.ui.collectAsState().value.reduceAnimation
    val clock = remember { mutableLongStateOf(-1L) }
    if (!still) LaunchedEffect(Unit) {
        val start = withFrameMillis { it }
        while (true) withFrameMillis { clock.longValue = it - start }
    }
    val nodeY = remember { mutableStateMapOf<Int, Float>() }
    // The box's own live coordinates, to place each node relative to it.
    val box = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val ink = MaterialTheme.colorScheme.onSurface
    val rail = MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        Modifier
            .fillMaxWidth()
            .onPlaced { box[0] = it }
            .drawWithContent {
                val centres = stages.indices.map { nodeY[it] ?: return@drawWithContent drawContent() }
                val cx = if (layoutDirection == androidx.compose.ui.unit.LayoutDirection.Rtl) size.width - RAIL_WIDTH.toPx() / 2f else RAIL_WIDTH.toPx() / 2f
                val r = NODE_SIZE.toPx() / 2f
                // The rail, stopping at each ring.
                for (i in 0 until centres.lastIndex) {
                    drawLine(rail.copy(alpha = 0.26f), Offset(cx, centres[i] + r), Offset(cx, centres[i + 1] - r), 2.dp.toPx())
                }
                drawContent()
                val t = clock.longValue
                val path = BeamPath(centres, cx, r, lead = 26.dp.toPx())
                val head = if (t < 0) -1f else {
                    val runMs = (path.length / (BEAM_DP_PER_S * density) * 1000f).toLong().coerceAtLeast(1L)
                    val inRun = t % (runMs + BEAM_REST_MS)
                    if (inRun > runMs) -1f else inRun / runMs.toFloat() * path.length
                }
                // Each ring glows while the light is on it and fades as it leaves.
                val falloff = 30.dp.toPx()
                centres.forEachIndexed { i, cy ->
                    val (from, to) = path.orbit(i)
                    val off = when {
                        head < 0f -> Float.MAX_VALUE
                        head < from -> from - head
                        head > to -> head - to
                        else -> 0f
                    }
                    val act = (1f - off / falloff).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
                    drawRing(ink, Offset(cx, cy), r, act)
                }
                if (head >= 0f) drawBeam(path, head, ink, fade = path.remaining(head).let { left -> (left / BEAM_FADE).coerceIn(0f, 1f) })
            },
    ) {
        Column {
            stages.forEachIndexed { i, stage ->
                StageRow(stage, last = i == stages.lastIndex, reportNodeY = { node ->
                    val parent = box[0]
                    if (parent != null && parent.isAttached && node.isAttached) {
                        nodeY[i] = parent.localPositionOf(node, Offset(node.size.width / 2f, node.size.height / 2f)).y
                    }
                })
            }
        }
    }
}

/**
 * The light's route: down the rail into each ring at its top, one and a half
 * turns round it, out at the bottom, and on to the next. At the last ring it
 * goes once round and ends there, back at the top, rather than running on
 * down past the last step. Distances are in px.
 */
private class BeamPath(private val centres: List<Float>, private val cx: Float, private val r: Float, lead: Float) {
    /** Turns round ring [i], in half turns: three to pass through, two to end on. */
    private fun halfTurns(i: Int) = if (i == centres.lastIndex) 2 else 3
    private fun orbitLen(i: Int) = halfTurns(i) * PI.toFloat() * r
    /** Where each ring's orbit starts along the route. */
    private val orbitStart = FloatArray(centres.size)
    private val startY = (centres.first() - r - lead).coerceAtLeast(0f)
    val length: Float

    init {
        var d = 0f
        var y = startY
        centres.forEachIndexed { i, cy ->
            d += (cy - r) - y
            orbitStart[i] = d
            d += orbitLen(i)
            y = cy + r
        }
        length = d
    }

    fun orbit(i: Int) = orbitStart[i] to orbitStart[i] + orbitLen(i)

    /** How much of the last turn is left, 1 until the light reaches the last ring and 0 at the very end. */
    fun remaining(d: Float): Float {
        val s = orbitStart.last()
        return if (d <= s) 1f else (1f - (d - s) / orbitLen(centres.lastIndex)).coerceIn(0f, 1f)
    }

    fun at(d: Float): Offset {
        centres.forEachIndexed { i, cy ->
            val s = orbitStart[i]
            if (d < s) return Offset(cx, (cy - r) - (s - d))
            if (d <= s + orbitLen(i) || i == centres.lastIndex) {
                // From the top, clockwise on screen.
                val a = (-PI / 2 + (d - s).coerceAtMost(orbitLen(i)) / orbitLen(i) * halfTurns(i) * PI).toFloat()
                return Offset(cx + r * cos(a), cy + r * sin(a))
            }
        }
        return Offset(cx, centres.last() - r)
    }
}

/** A dark node with its ring: a faint outline at rest, a bright one with a halo when lit by [act]. */
private fun DrawScope.drawRing(ink: Color, c: Offset, r: Float, act: Float) {
    if (act > 0f) {
        drawCircle(
            Brush.radialGradient(listOf(ink.copy(alpha = 0.30f * act), ink.copy(alpha = 0f)), center = c, radius = r + 10.dp.toPx()),
            radius = r + 10.dp.toPx(), center = c, blendMode = BlendMode.Plus,
        )
        drawCircle(ink.copy(alpha = 0.22f * act), r + 1.2.dp.toPx(), c, style = Stroke(2.dp.toPx()))
    }
    drawCircle(ink.copy(alpha = 0.35f + 0.6f * act), r, c, style = Stroke(1.2.dp.toPx()))
}

/**
 * The light: a bright head with a tail that follows the route back, round a
 * ring as well as down the rail. [fade] takes it out over the end of its last
 * turn, so it ends on the last ring instead of stopping dead.
 */
private fun DrawScope.drawBeam(path: BeamPath, head: Float, ink: Color, fade: Float = 1f) {
    if (fade <= 0f) return
    val tail = 40.dp.toPx()
    val steps = 22
    for (k in steps downTo 0) {
        val d = head - tail * k / steps
        if (d < 0f) continue
        val f = 1f - k / steps.toFloat()
        val p = path.at(d)
        drawCircle(ink.copy(alpha = 0.10f * f * f * fade), 5.dp.toPx(), p, blendMode = BlendMode.Plus)
        drawCircle(ink.copy(alpha = 0.95f * f * f * fade), 1.3.dp.toPx(), p)
    }
    val h = path.at(head)
    drawCircle(Brush.radialGradient(listOf(ink.copy(alpha = 0.55f * fade), ink.copy(alpha = 0f)), center = h, radius = 8.dp.toPx()), 8.dp.toPx(), h, blendMode = BlendMode.Plus)
    drawCircle(Color.White.copy(alpha = fade), 2.dp.toPx(), h)
}

@Composable
private fun StageRow(stage: Stage, last: Boolean, reportNodeY: (LayoutCoordinates) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column {
        Row(Modifier.fillMaxWidth()) {
            Box(Modifier.width(RAIL_WIDTH)) {
                Box(
                    Modifier
                        .padding(top = NODE_CENTER - NODE_SIZE / 2)
                        .align(Alignment.TopCenter)
                        .onGloballyPositioned { reportNodeY(it) }
                        .size(NODE_SIZE)
                        .clip(CircleShape)
                        .background(Color(0xFF131315)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(stage.icon, null, tint = colors.onSurface.copy(alpha = 0.9f), modifier = Modifier.size(17.dp))
                }
            }
            Column(Modifier.padding(start = 10.dp, top = 20.dp, bottom = 16.dp)) {
                Text(
                    com.opentune.i18n.Tr.t(stage.title).uppercase(Locale.ROOT),
                    style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.sp),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                stage.content?.invoke()
                stage.rows.forEach { (label, value) ->
                    // Label, colon and value as one run of text, each in its own language: the label and its
                    // colon are translated together, and the value's Latin figures are kept left to right.
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = colors.onSurface)) { append(com.opentune.i18n.Tr.t(label) + (if (isArabicUi) "\u200F: " else ": ")) }
                            withStyle(SpanStyle(color = colors.onSurface.copy(alpha = 0.92f))) { append(com.opentune.i18n.Tr.isolate(value)) }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
        }
        if (!last) HorizontalDivider(Modifier.padding(start = RAIL_WIDTH + 10.dp), color = colors.outlineVariant.copy(alpha = 0.5f))
    }
}

/** Reports the selected media format; output mixer precision is shown separately. */
internal fun signalQuality(format: AudioFormatInfo?, source: NerdStats.Source?, measured: Int? = null): String {
    val codec = format?.codec
    val bits = format?.bitDepth ?: source?.bits
    val rate = format?.sampleRateHz ?: source?.sampleRate
    val kbps = com.opentune.playback.bestKbps(format, measured, source?.kbps)
    return listOfNotNull(
        codec,
        bits?.let { "$it-bit" },
        rate?.let { com.opentune.i18n.Tr.f("{0} Hz", it) },
        format?.channels?.let { if (it == 2) "stereo" else com.opentune.i18n.Tr.f("{0} ch", it) },
        kbps?.let { com.opentune.i18n.Tr.f("{0} kbps", it) },
        if (codec?.contains("FLAC", true) == true) "lossless" else null,
        if (codec != null && kbps == null) "bitrate not reported" else null,
    ).joinToString(" · ").ifEmpty { "Waiting for the actual stream format" }
}
