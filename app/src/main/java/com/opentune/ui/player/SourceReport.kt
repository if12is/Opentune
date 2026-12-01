package com.opentune.ui.player

import com.opentune.i18n.Tr
import java.util.Locale

/** What one source said about the song: who, what, and how it went. [said] is the English the lookup wrote; see [reason]. */
internal data class SourceAnswer(val who: String?, val said: String, val outcome: Outcome) {
    enum class Outcome { CHOSEN, NONE, TROUBLE }

    /** [said] in the current language, ready to show. */
    fun reason(): String = SourceReport.translate(said)
}

/**
 * The lines of a "picked" report as answers: "Qobuz: no matching recording" is Qobuz saying no.
 * Lookups write their reports in English (so code can read them); what is shown is translated here.
 */
internal object SourceReport {
    /** Whole sentences of the report that no source speaks: they stand on their own, whatever colon they hold. */
    private val STANDALONE = listOf(
        "Offline:", "External sources", "No external source", "Verified FLAC available", "Couldn't switch to it:",
        "The current stream keeps playing", "The selected ",
    )
    private val STAGES = listOf("loading source manifest", "searching catalogue", "resolving audio", "checking audio header")
    private val SPLIT = Regex("""^([^:]{1,40}):\s+(.+)$""")
    private val HTTP = Regex("""^HTTP (\d{3})(?: · (.*))?$""")
    private val RETRY = Regex("""^rate limited; retry in (\d+)s$""")
    private val AGAIN = Regex("""^rate limited; asked again in (\d+) s$""")
    private val TIMEOUT = Regex("""^timed out while (.+) after (\d+) s$""")

    fun answers(detail: String): List<SourceAnswer> = detail.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { line ->
        val standalone = STANDALONE.any { line.startsWith(it) }
        val m = if (standalone) null else SPLIT.find(line)
        val who = m?.groupValues?.get(1)?.let { if (it == "FLAC") "Add-ons" else it }
        val said = if (standalone) line else m?.groupValues?.get(2) ?: line
        SourceAnswer(who, said, outcome(said))
    }

    private fun outcome(said: String): SourceAnswer.Outcome {
        val lower = said.lowercase(Locale.ROOT)
        return when {
            listOf("verified", "selected", "picked", "higher quality", "switched").any { it in lower } && "no verified" !in lower -> SourceAnswer.Outcome.CHOSEN
            listOf("rate limit", "http", "timed out", "time out", "error", "didn't answer", "did not answer", "couldn't", "failed", "unreachable", "refused")
                .any { it in lower } -> SourceAnswer.Outcome.TROUBLE
            else -> SourceAnswer.Outcome.NONE
        }
    }

    /** The name of a source for display: the app's own words (the add-ons' summary) are translated, brand names are kept. */
    fun name(who: String): String = Tr.t(who)

    fun translate(said: String): String {
        val text = translatePart(said)
        return Tr.isolate(text.replaceFirstChar { it.uppercase() })
    }

    private fun translatePart(said: String): String {
        STAGES.firstOrNull { said == it || said.startsWith("$it: ") }?.let { stage ->
            val rest = said.removePrefix(stage).removePrefix(": ")
            return if (rest.isEmpty()) Tr.t(stage) else Tr.t(stage) + ": " + translatePart(rest)
        }
        HTTP.find(said)?.let { m ->
            val extra = m.groupValues[2]
            val suffix = when {
                extra.isEmpty() -> ""
                extra == "access refused" -> Tr.t(" · access refused")
                else -> RETRY.find(extra)?.let { Tr.f(" · rate limited; retry in {0}s", it.groupValues[1]) } ?: (" · " + Tr.t(extra))
            }
            return Tr.f("HTTP {0}", m.groupValues[1]) + suffix
        }
        RETRY.find(said)?.let { return Tr.f("rate limited; retry in {0}s", it.groupValues[1]) }
        AGAIN.find(said)?.let { return Tr.f("rate limited; asked again in {0} s", it.groupValues[1]) }
        TIMEOUT.find(said)?.let { return Tr.f("timed out while {0} after {1} s", Tr.t(it.groupValues[1]), it.groupValues[2]) }
        // "searching catalogue: connection timed out" style lines written without a known stage.
        return Tr.t(said)
    }
}

internal fun sourceAnswers(detail: String): List<SourceAnswer> = SourceReport.answers(detail)
