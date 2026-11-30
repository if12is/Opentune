package com.opentune.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.LayoutDirection

/**
 * Lays [content] out left to right whatever the language's direction: media transport
 * (previous, play, next), seek and volume bars and the like keep their places in Arabic.
 */
@Composable
fun KeepLtr(content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr, content = content)

/** +1 left to right, -1 right to left: the sign for a slide or offset in x that should follow the reading direction. */
@Composable
fun layoutSign(): Float = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f

/** Mirrors a drawn (not vector) directional glyph in right-to-left layouts. */
@Composable
fun Modifier.mirrorInRtl(): Modifier =
    if (LocalLayoutDirection.current == LayoutDirection.Rtl) this.scale(-1f, 1f) else this

/** True while the app's words are in Arabic. */
val isArabicUi: Boolean get() = com.opentune.i18n.Tr.language == "ar"

/**
 * Arabic joins its letters, so it takes no letter spacing, and its marks reach further
 * above and below the line than Latin does, so lines get more room (centred, untrimmed).
 */
fun TextStyle.forArabicUi(): TextStyle {
    if (!isArabicUi) return this
    return copy(
        letterSpacing = 0.sp,
        lineHeight = if (lineHeight.isSp) lineHeight * 1.15f else lineHeight,
        lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
            androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
            androidx.compose.ui.text.style.LineHeightStyle.Trim.None,
        ),
    )
}
