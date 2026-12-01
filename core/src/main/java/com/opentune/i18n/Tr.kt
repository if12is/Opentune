package com.opentune.i18n

import android.content.Context
import android.content.res.Resources
import android.util.Log
import org.json.JSONObject
import java.util.Locale

/**
 * The app's words in the chosen language.
 *
 * Every text is looked up by its English wording, so the English in the code is both the
 * key and what shows when a language has no translation for it. Translations live in
 * `assets/i18n/<tag>.json`, one object per language mapping English to the translation.
 * A text with values in it is written with numbered places, `"{0} songs"`, and filled
 * by [f], so a language can put the number wherever its grammar wants it.
 *
 * Screens translate as they draw (the app's own `Text` and `Icon` call [t]), so changing
 * the language takes effect on the next frame drawn; nothing holds on to an old wording.
 */
object Tr {
    /** The languages there are translations for, by the tag their file is named after. */
    val TAGS = listOf(
        "ar", "bn", "cs", "de", "el", "es", "fa", "fr", "gu", "hi", "hu", "id", "it", "ja", "kn", "ko", "ml", "mr", "ms",
        "nl", "pa", "pl", "pt", "ro", "ru", "sv", "ta", "te", "th", "tr", "uk", "ur", "vi", "zh-CN", "zh-TW",
    )

    @Volatile private var table: Map<String, String> = emptyMap()
    @Volatile var language: String = "en"
        private set
    private var context: Context? = null

    /**
     * Uses [tag] from now on ("" for the phone's own language). Reads its file once;
     * a language without one, or English, shows the English wording.
     */
    fun use(context: Context, tag: String) {
        this.context = context.applicationContext
        val resolved = resolve(tag.ifBlank { systemTag() })
        if (resolved == language && (resolved == "en" || table.isNotEmpty())) return
        joined.clear(); isolated.clear()
        table = if (resolved == "en") emptyMap() else load(context, resolved)
        language = resolved
    }

    /** [english] in the current language. */
    fun t(english: String): String {
        val t = table
        if (t.isEmpty()) return english
        t[english]?.let { return it }
        if (english.length < 24 || ' ' !in english) return english
        // A sentence the code joins from two keyed halves ("... around you. " + "Only a rounded ...").
        joined[english]?.let { return it }
        val found = join(t, english, 3) ?: english
        if (joined.size > 4096) joined.clear()
        joined[english] = found
        return found
    }

    private val isolated = java.util.concurrent.ConcurrentHashMap<String, String>()

    /**
     * [t], and in a right-to-left language the Latin runs of text that was not translated (a duration
     * or version built in code, "1.2M subscribers") kept left to right; see [isolateLatin].
     */
    fun display(english: String): String {
        val t = t(english)
        if (language !in RTL_TAGS || t.length < 3 || ' ' !in t || LRM in t) return t
        isolated[t]?.let { return it }
        val out = isolateLatin(t)
        if (isolated.size > 4096) isolated.clear()
        isolated[t] = out
        return out
    }

    private val joined = java.util.concurrent.ConcurrentHashMap<String, String>()

    private fun join(t: Map<String, String>, text: String, depth: Int): String? {
        if (depth == 0) return null
        var cut = text.indexOf(' ') + 1
        while (cut in 1 until text.length) {
            val left = text.substring(0, cut)
            val right = text.substring(cut)
            val l = t[left]
            val r = t[right]
            if (l != null && r != null) return l + r
            if (l != null) join(t, right, depth - 1)?.let { return l + it }
            if (r != null && left.any { it in '\u0600'..'\u06FF' }) return left + r
            cut = text.indexOf(' ', cut) + 1
            if (cut == 0) break
        }
        return null
    }

    /** [template] in the current language, with `{0}`, `{1}`… replaced by [args] in order. */
    fun f(template: String, vararg args: Any?): String = fill(t(template), args)

    /**
     * [template] filled but left in English, for text that is kept and read by code (a lookup's
     * report) and translated only when shown, so what it says never depends on the language it was written in.
     */
    fun en(template: String, vararg args: Any?): String = fill(template, args)

    /** Text built from already translated pieces, with its Latin runs kept left to right in a right-to-left language. */
    fun isolate(text: String): String = if (language in RTL_TAGS && text.length >= 3 && ' ' in text) isolateLatin(text) else text

    internal fun fill(text: String, args: Array<out Any?>): String {
        if (args.isEmpty() || '{' !in text) return text
        val out = StringBuilder(text.length + 16)
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (c == '{') {
                val close = text.indexOf('}', i + 1)
                val index = if (close > i + 1) text.substring(i + 1, close).toIntOrNull() else null
                if (index != null && index in args.indices) {
                    out.append(args[index]); i = close + 1; continue
                }
            }
            out.append(c); i++
        }
        return out.toString()
    }

    /** The file [tag] would be read from: the tag itself, its language alone, or English. */
    internal fun resolve(tag: String): String {
        val locale = Locale.forLanguageTag(tag.replace('_', '-'))
        val lang = when (locale.language) { "in" -> "id"; "iw" -> "he"; else -> locale.language }
        if (lang.isBlank() || lang == "en") return "en"
        if (lang == "zh") {
            val traditional = locale.script == "Hant" || locale.country in setOf("TW", "HK", "MO") ||
                tag.equals("zh-TW", true)
            return if (traditional) "zh-TW" else "zh-CN"
        }
        return if (lang in TAGS) lang else "en"
    }

    private fun systemTag(): String = Resources.getSystem().configuration.locales[0].toLanguageTag()

    private fun load(context: Context, tag: String): Map<String, String> = runCatching {
        val text = context.assets.open("i18n/$tag.json").bufferedReader().use { it.readText() }
        val json = JSONObject(text)
        HashMap<String, String>(json.length() * 2).apply {
            val rtl = tag in RTL_TAGS
            json.keys().forEach { key ->
                json.optString(key).takeIf { it.isNotEmpty() }?.let { put(key, if (rtl) isolateLatin(it) else it) }
            }
        }
    }.onFailure { Log.w("Tr", "No translations for $tag", it) }.getOrDefault(emptyMap())

    private val RTL_TAGS = setOf("ar", "fa", "ur")

    private const val LRM = '\u200E'
    private const val LATIN_TOKEN = "[A-Za-z0-9{}](?:[A-Za-z0-9{}.,:%+\\-'/&]*[A-Za-z0-9{}%])?"
    /** A step number at the start of a line ("1. "), which would otherwise show as ".1" in right-to-left text. */
    private val LIST_NUMBER = Regex("^\\d{1,2}[.)](?= )")
    private val LATIN_RUN = Regex("$LATIN_TOKEN(?: $LATIN_TOKEN)+")

    /**
     * Keeps "5 dB" or "Spotify Connect" reading left to right inside right-to-left text: the space
     * between a number and Latin letters otherwise lets the bidi algorithm swap them ("dB 5").
     * A left-to-right mark on each side makes the run its own direction.
     */
    internal fun isolateLatin(text: String): String = LIST_NUMBER.replace(
        LATIN_RUN.replace(text) { m -> if (m.value.any { it in 'A'..'Z' || it in 'a'..'z' }) "$LRM${m.value}$LRM" else m.value },
    ) { m -> "$LRM${m.value}$LRM" }

    /** For tests: translations given directly. */
    internal fun useTable(tag: String, entries: Map<String, String>) { joined.clear(); isolated.clear(); table = entries; language = tag }
}
