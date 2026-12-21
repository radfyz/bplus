package com.example.baromplus

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.Canvas
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import android.app.Activity
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.shape.CircleShape
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ---------- colors ----------
// Dark minimal look: near-black surfaces, charcoal buttons, white text, one pink accent.
private val PageBlack = Color(0xFF000000)     // behind everything
private val HeaderBg = Color(0xFF000000)      // top bars
private val ListBg = Color(0xFF0D0D0D)        // score list
private val ChipBorder = Color(0xFF2A2A2A)    // outline of a score chip
private val ButtonFill = Color(0xFF313131)    // every button: same grey as the Sonnet pill, no outline
private val AccentPink = Color(0xFFD946A0)    // outline of the "add to memory" button and the selected option in settings
private val AccentGreen = Color(0xFF34D399)   // outline of the "average" button
private val AccentSoft = Color(0xFFF08CC8)    // accent text
private val ClearText = Color(0xFFFF8A9B)     // "new sheet" text
private val BarGray = Color(0xFF5A5A5A)       // chart bars
private val SumTextDark = Color(0xFFF5F5F5)
private val TrayBlack = Color(0xFF000000)
private val OverRed = Color(0xFFE11D48)
private val OverRedDark = Color(0xFFFB7185)
private val OverBright = Color(0xFFFB7185)    // "over the cap" / chip being deleted
private val KeysBg = Color(0xFF000000)        // behind every button under the total box
private val TotalBg = Color(0xFF141414)       // the total box
private val Ink = Color(0xFFF5F5F5)           // text on buttons and lists
private val AvgYellow = AccentSoft
private val AvgYellowDark = AccentSoft
private val ButtonRadius = 20.dp
// Buttons are fully rounded (a pill), like the message box of the Claude chat.
private val ButtonShape = RoundedCornerShape(percent = 50)

// Persian letters: the Regular file the user supplied (res/font/vazir_text.ttf).
// To switch back to the older file, change R.font.vazir_text to R.font.vazir_regular.
private val LetterFont = FontFamily(Font(R.font.vazir_text, FontWeight.Normal))
private val NumberFont = FontFamily(Font(R.font.vazir_bold, FontWeight.Bold))

private val AppFont = FontFamily(
    Font(R.font.vazir_text, FontWeight.Normal),
    Font(R.font.vazir_bold, FontWeight.Bold)
)

// Every Material text style (buttons, dialogs, text fields, placeholders) uses Vazir Regular.
private fun appTypography(): androidx.compose.material3.Typography {
    val d = androidx.compose.material3.Typography()
    fun TextStyle.f() = copy(fontFamily = AppFont, fontWeight = FontWeight.Normal)
    return androidx.compose.material3.Typography(
        displayLarge = d.displayLarge.f(), displayMedium = d.displayMedium.f(), displaySmall = d.displaySmall.f(),
        headlineLarge = d.headlineLarge.f(), headlineMedium = d.headlineMedium.f(), headlineSmall = d.headlineSmall.f(),
        titleLarge = d.titleLarge.f(), titleMedium = d.titleMedium.f(), titleSmall = d.titleSmall.f(),
        bodyLarge = d.bodyLarge.f(), bodyMedium = d.bodyMedium.f(), bodySmall = d.bodySmall.f(),
        labelLarge = d.labelLarge.f(), labelMedium = d.labelMedium.f(), labelSmall = d.labelSmall.f()
    )
}

// Letters use Vazir Regular, numbers (digits, decimal point, "+" and the thin space) use Vazir Bold.
private fun isNumberChar(c: Char) =
    c in '0'..'9' || c in '۰'..'۹' || c in '٠'..'٩' || c == '٫' || c == '+' || c == '\u2009'

private fun withBoldNumbers(s: String): AnnotatedString = buildAnnotatedString {
    append(s)
    // everything that is not a number: explicitly the Regular font
    addStyle(SpanStyle(fontFamily = LetterFont, fontWeight = FontWeight.Normal), 0, s.length)
    var i = 0
    while (i < s.length) {
        if (isNumberChar(s[i])) {
            var j = i
            while (j < s.length && isNumberChar(s[j])) j++
            addStyle(SpanStyle(fontFamily = NumberFont, fontWeight = FontWeight.Bold), i, j)
            i = j
        } else i++
    }
}

// Every Text in this file goes through here, so the rule above applies everywhere.
@Composable
private fun Text(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    textAlign: TextAlign? = null,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    androidx.compose.material3.Text(
        text = withBoldNumbers(text),
        modifier = modifier,
        color = color,
        textAlign = textAlign,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        onTextLayout = onTextLayout,
        style = style.copy(
            fontFamily = if (style.fontFamily == null || style.fontFamily == FontFamily.Default) AppFont else style.fontFamily,
            fontWeight = FontWeight.Normal
        )
    )
}

// Every piece of text uses this one size. It is the largest size at which a row of
// five scores still fits the screen width (a row is about 17.8 em wide in Vazir Bold).
private val LocalTextSize = compositionLocalOf { 19f }

// Text-size levels chosen in the settings: 0 = small, 1 = medium, 2 = large.
// "Large" is the original size, so it multiplies by 1.
private fun sizeFactor(level: Int): Float = when (level) { 0 -> 0.8f; 1 -> 0.9f; else -> 1f }

// Level of the small windows (dialogs). They are separate windows, so every dialog
// reads it from here and shrinks its own text with it.
private val LocalDialogLevel = compositionLocalOf { 2 }

// Same as AlertDialog, but everything inside it is drawn at the chosen dialog text size.
@Composable
private fun AppDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    properties: DialogProperties = DialogProperties()
) {
    val factor = sizeFactor(LocalDialogLevel.current)
    val base = LocalTextSize.current
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = { CompositionLocalProvider(LocalTextSize provides base * factor) { confirmButton() } },
        modifier = modifier,
        dismissButton = dismissButton?.let { d -> { CompositionLocalProvider(LocalTextSize provides base * factor) { d() } } },
        title = title?.let { t -> { CompositionLocalProvider(LocalTextSize provides base * factor) { t() } } },
        text = text?.let { t -> { CompositionLocalProvider(LocalTextSize provides base * factor) { t() } } },
        properties = properties
    )
}

// ---------- numbers ----------
// Scores are stored in hundredths (Int): 1.25 -> 125. No floating-point drift.
private const val FA_DIGITS = "۰۱۲۳۴۵۶۷۸۹"
private const val DEFAULT_MAX = 2000 // 20.00
private const val SEP = "\u2009+\u2009"

private fun String.toFa(): String = map {
    when {
        it in '0'..'9' -> FA_DIGITS[it - '0']
        it == '.' -> '٫'
        else -> it
    }
}.joinToString("")

private fun fmtScore(c: Int): String =
    String.format(Locale.US, "%.2f", c / 100.0).toFa()

// Latin digits, no trailing zeros: used for copying.
private fun plainTotal(c: Int): String =
    String.format(Locale.US, "%.2f", c / 100.0).trimEnd('0').trimEnd('.')

private fun fmtTotal(c: Int): String = plainTotal(c).toFa()

// Accepts Persian/Arabic digits and decimal separators.
private fun normalizeNumber(raw: String): String = raw.trim().map { c ->
    when (c) {
        in '۰'..'۹' -> '0' + (c - '۰')
        in '٠'..'٩' -> '0' + (c - '٠')
        '٫', '،', ',' -> '.'
        else -> c
    }
}.joinToString("")

private fun parseCenti(raw: String, maxValue: Double): Int? {
    val v = normalizeNumber(raw).toDoubleOrNull() ?: return null
    if (v <= 0.0 || v > maxValue) return null
    return Math.round(v * 100).toInt().takeIf { it > 0 }
}

// Keys are limited to 9.99 so a row of five scores always fits on one line.
private fun parseKey(raw: String): Int? = parseCenti(raw, 9.99)

// ---------- voice entry ----------
private val SPOKEN_UNITS = mapOf(
    "صفر" to 0, "یک" to 1, "دو" to 2, "سه" to 3, "چهار" to 4, "پنج" to 5, "شش" to 6, "شیش" to 6,
    "هفت" to 7, "هشت" to 8, "نه" to 9, "ده" to 10, "یازده" to 11, "دوازده" to 12, "سیزده" to 13,
    "چهارده" to 14, "پانزده" to 15, "پونزده" to 15, "شانزده" to 16, "شونزده" to 16,
    "هفده" to 17, "هیفده" to 17, "هجده" to 18, "هیجده" to 18, "نوزده" to 19
)
private val SPOKEN_TENS = mapOf(
    "بیست" to 20, "بیس" to 20, "سی" to 30, "چهل" to 40, "پنجاه" to 50, "شصت" to 60, "هفتاد" to 70, "هشتاد" to 80, "نود" to 90, "صد" to 100
)
private val PLAIN_NUMBER = Regex("^\\d+(\\.\\d+)?$")

// "هفده، پانزده و نیم، 18.25" -> [1700, 1550, 1825] (hundredths). Words and digits both work.
// "بیست و پنج" is read as 25 only when 25 still fits under maxPoints; otherwise it is two scores, 20 and 5.
private fun parseSpokenScores(raw: String, maxPoints: Int): List<Int> {
    var t = raw
        .replace('ي', 'ی').replace('ك', 'ک').replace('\u200c', ' ')
        .map { c ->
            when (c) {
                in '۰'..'۹' -> '0' + (c - '۰')
                in '٠'..'٩' -> '0' + (c - '٠')
                else -> c
            }
        }.joinToString("")
    t = t.replace(Regex("(?<=\\d)[/٫,،](?=\\d)"), ".")
    t = t.replace(Regex("[^0-9.\\p{L}]+"), " ")
    val raw0 = t.split(' ').map { it.trim('.') }.filter { it.isNotEmpty() }.flatMap { splitJoinedAnd(it) }
    // tens + unit (words or digits, with or without "و") that is too big for a score is one number:
    // "بیست پنج" / "بیس و پنج" / "20 5" / "بیست 5" -> "25" (read as 0.25 below)
    fun unitOf(x: String): Int? =
        SPOKEN_UNITS[x]?.takeIf { it in 1..9 } ?: x.takeIf { it.length == 1 && it[0].isDigit() }?.toInt()?.takeIf { it in 1..9 }
    fun tensOf(x: String): Int? =
        (SPOKEN_TENS[x] ?: x.takeIf { it.length == 2 && it.all { c -> c.isDigit() } }?.toInt()?.takeIf { it % 10 == 0 })?.takeIf { it in 20..90 }
    val toks = ArrayList<String>()
    run {
        var k = 0
        while (k < raw0.size) {
            val tv = tensOf(raw0[k])
            if (tv != null) {
                val ui = if (raw0.getOrNull(k + 1) == "و") k + 2 else k + 1
                val u = raw0.getOrNull(ui)?.let { unitOf(it) }
                val after = raw0.getOrNull(ui + 1)
                if (u != null && tv + u > maxPoints && tv + u < 100 && after != "صدم" && after != "دهم") {
                    toks.add((tv + u).toString())
                    k = ui + 1
                    continue
                }
            }
            toks.add(raw0[k])
            k++
        }
    }

    val out = ArrayList<Int>()
    var i = 0
    // A fraction ("و نیم", "بیست و پنج صدم") joins the number before it only when a "و" comes right before it.
    fun put(c: Int, start: Int) {
        if (start > 0 && toks[start - 1] == "و" && out.isNotEmpty()) out[out.lastIndex] = out.last() + c else out.add(c)
    }
    // "صدم" = hundredths (25 صدم = 0.25), "دهم" = tenths (5 دهم = 0.5). Returns the score in hundredths, or null.
    fun fracUnit(idx: Int, v: Int): Int? = when (toks.getOrNull(idx)) {
        "صدم" -> v
        "دهم" -> v * 10
        else -> null
    }
    // "یک و هفتاد و پنج" = 1.75: after a whole score, "و <number>" that is too big to be a score
    // (above maxPoints, below 100) is its decimal part. Returns (value, tokens used) or null.
    fun decimalTail(idx: Int): Pair<Int, Int>? {
        if (idx < 2 || toks[idx - 1] != "و" || out.isEmpty() || out.last() % 100 != 0) return null
        val prev = toks[idx - 2]
        if (!(prev in SPOKEN_UNITS || prev in SPOKEN_TENS || prev.all { it.isDigit() })) return null
        val w0 = toks[idx]
        var v: Int
        var used = 1
        if (w0.all { it.isDigit() } && w0.length in 1..2) {
            v = w0.toInt()
        } else if (w0 in SPOKEN_TENS && SPOKEN_TENS.getValue(w0) in 20..90) {
            v = SPOKEN_TENS.getValue(w0)
            val ui = if (idx + 1 < toks.size && toks[idx + 1] == "و") idx + 2 else idx + 1
            val u = if (ui < toks.size) SPOKEN_UNITS[toks[ui]] else null
            if (u != null && u in 1..9) { v += u; used = ui - idx + 1 }
        } else return null
        return if (v > maxPoints && v < 100) Pair(v, used) else null
    }
    while (i < toks.size) {
        val w = toks[i]
        val dec = decimalTail(i)
        if (dec != null) {
            out[out.lastIndex] = out.last() + dec.first
            i += dec.second
            continue
        }
        when {
            PLAIN_NUMBER.matches(w) && w.all { it.isDigit() } && w.length <= 3 && fracUnit(i + 1, w.toInt()) != null -> {
                put(fracUnit(i + 1, w.toInt())!!, i)
                i += 2
            }
            PLAIN_NUMBER.matches(w) -> {
                if (w.length == 2 && w.all { it.isDigit() } && w[0] != '0' && w.toInt() > maxPoints) {
                    out.add(w.toInt()) // the engine wrote "25" for "بیست‌پنج": too big for a score, so 0.25
                } else if (w.all { it.isDigit() } && (w.length > 9 || w.toLong() > maxPoints)) {
                    out.addAll(splitGlued(w, maxPoints)) // "234" heard for "2 3 4"
                } else {
                    val v = w.toDouble()
                    if (v <= 1000.0) out.add(Math.round(v * 100).toInt())
                }
                i++
            }
            w == "ممیز" || w == "اعشار" -> {
                i++
                val digits = StringBuilder()
                while (i < toks.size) {
                    val d = toks[i]
                    if (d.all { it.isDigit() }) {
                        digits.append(d)
                    } else {
                        val u = SPOKEN_UNITS[d]
                        if (u != null && u <= 9) digits.append(u) else break
                    }
                    i++
                }
                if (digits.isNotEmpty() && out.isNotEmpty()) {
                    out[out.lastIndex] = out.last() + Math.round(("0.$digits").toDouble() * 100).toInt()
                }
            }
            // "و نیم" / "و ربع" belong to the number before them; a lone "نیم" / "ربع" is a score of its own
            w == "نیم" || w == "نیمه" || w == "ونیم" -> {
                if ((w == "ونیم" || (i > 0 && toks[i - 1] == "و")) && out.isNotEmpty()) out[out.lastIndex] = out.last() + 50
                else out.add(50)
                i++
            }
            w == "ربع" || w == "وربع" -> {
                if ((w == "وربع" || (i > 0 && toks[i - 1] == "و")) && out.isNotEmpty()) out[out.lastIndex] = out.last() + 25
                else out.add(25)
                i++
            }
            w == "سه" && i + 1 < toks.size && toks[i + 1] == "ربع" -> { // three quarters
                if (i > 0 && toks[i - 1] == "و" && out.isNotEmpty()) out[out.lastIndex] = out.last() + 75
                else out.add(75)
                i += 2
            }
            w in SPOKEN_TENS -> {
                var v = SPOKEN_TENS.getValue(w)
                val start = i
                i++
                var asHundredths = false
                if (v in 20..90 && i < toks.size) {
                    val glued = toks[i] != "و"
                    val ui = if (glued) i else i + 1
                    val u = if (ui < toks.size) SPOKEN_UNITS[toks[ui]] else null
                    if (u != null && u in 1..9) {
                        if (!glued && (v + u <= maxPoints || fracUnit(ui + 1, 1) != null)) {
                            // "بیست و پنج" is one number if it still fits under the cap, or if it is followed by صدم / دهم
                            v += u
                            i = ui + 1
                        } else if (v + u > maxPoints && v + u < 100 && fracUnit(ui + 1, 1) == null) {
                            // too big to be a score: "بیست و پنج" / "بیست پنج" = 25 hundredths = 0.25
                            v += u
                            i = ui + 1
                            asHundredths = true
                        }
                    }
                }
                val f = if (asHundredths) null else fracUnit(i, v)
                if (asHundredths) {
                    out.add(v)
                } else if (f != null) {
                    put(f, start)
                    i++
                } else {
                    out.add(v * 100)
                }
            }
            w in SPOKEN_UNITS -> {
                val v = SPOKEN_UNITS.getValue(w)
                val start = i
                i++
                val f = fracUnit(i, v)
                if (f != null) {
                    put(f, start)
                    i++
                } else {
                    out.add(v * 100)
                }
            }
            else -> i++ // "و" and any other word just separates
        }
    }
    return out.filter { it > 0 }
}

// "هفتادوپنج" -> ["هفتاد", "و", "پنج"]: speech engines sometimes write the "و" glued to the words around it.
private fun splitJoinedAnd(w: String): List<String> {
    if (w.length < 3 || w in SPOKEN_UNITS || w in SPOKEN_TENS) return listOf(w)
    // "هفتادپنج" -> ["هفتاد", "پنج"]: tens and unit written as one word
    for (k in 2 until w.length) {
        if (w.substring(0, k) in SPOKEN_TENS && w.substring(k) in SPOKEN_UNITS && SPOKEN_UNITS.getValue(w.substring(k)) in 1..9)
            return listOf(w.substring(0, k), w.substring(k))
    }
    // "هفتادو": the "و" glued to the end of the word before it
    if (w.last() == 'و' && (w.dropLast(1) in SPOKEN_UNITS || w.dropLast(1) in SPOKEN_TENS)) return listOf(w.dropLast(1), "و")
    // "بیست‌وپنج": the half-space turned into a space, so the "و" arrives glued to the front of "پنج"
    if (w[0] == 'و' && (w.substring(1) in SPOKEN_UNITS || w.substring(1) in SPOKEN_TENS)) return listOf("و", w.substring(1))
    for (k in 1 until w.length - 1) {
        if (w[k] != 'و') continue
        val left = w.substring(0, k)
        val right = w.substring(k + 1)
        if ((left in SPOKEN_UNITS || left in SPOKEN_TENS) &&
            (right in SPOKEN_UNITS || right in SPOKEN_TENS || right == "نیم" || right == "ربع")
        ) return listOf(left, "و", right)
    }
    return listOf(w)
}

// Speech engines often glue spoken numbers together ("2 3 4" -> 234, "17 15" -> 1715).
// Cut such a number back into scores that fit under maxPoints, longest piece first.
private fun splitGlued(digits: String, maxPoints: Int): List<Int> {
    val res = ArrayList<Int>()
    val maxLen = maxPoints.coerceAtLeast(1).toString().length
    var i = 0
    while (i < digits.length) {
        var take = minOf(maxLen, digits.length - i)
        while (take > 1 && (digits[i] == '0' || digits.substring(i, i + take).toInt() > maxPoints)) take--
        res.add(digits.substring(i, i + take).toInt() * 100)
        i += take
    }
    return res
}

// ---------- data ----------
private data class Sheet(val name: String, val entries: List<Int>, val maxQ: Int)

// One saved paper: its total, tagged with the class and exam that were set at the time.
private data class Mem(val school: String, val cls: String, val exam: String, val score: Int)

// What a memory delete removed: the papers with their old positions, plus the exam's date if the whole exam went.
private data class MemUndo(
    val items: List<Pair<Int, Mem>>,
    val examKey: Triple<String, String, String>?,
    val date: String?,
    val label: String
)

private fun groupLabel(g: Pair<String, String>): String =
    listOf(g.first, g.second).filter { it.isNotBlank() }.joinToString(" – ").ifEmpty { "بدون نام" }

// ---- Persian (Jalali) calendar: dates are kept as "1405/09/28" ----
private val JALALI_MONTHS = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
)

private fun isJalaliLeap(y: Int): Boolean = (y % 33) in intArrayOf(1, 5, 9, 13, 17, 22, 26, 30)

private fun jalaliDaysIn(y: Int, m: Int): Int = when {
    m <= 6 -> 31
    m <= 11 -> 30
    isJalaliLeap(y) -> 30
    else -> 29
}

private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val gDM = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + 365 * gy + (gy2 + 3) / 4 - (gy2 + 99) / 100 + (gy2 + 399) / 400 + gd + gDM[gm - 1]
    var jy = -1595 + 33 * (days / 12053)
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm = if (days < 186) 1 + days / 31 else 7 + (days - 186) / 30
    val jd = 1 + if (days < 186) days % 31 else (days - 186) % 30
    return Triple(jy, jm, jd)
}

private fun todayJalali(): Triple<Int, Int, Int> {
    val c = java.util.Calendar.getInstance()
    return gregorianToJalali(
        c.get(java.util.Calendar.YEAR),
        c.get(java.util.Calendar.MONTH) + 1,
        c.get(java.util.Calendar.DAY_OF_MONTH)
    )
}

// "1405/09/28" -> "۲۸ آذر" (no year); empty if there is no valid date.
private fun dayMonthFa(s: String): String {
    val (_, m, d) = parseJalali(s) ?: return ""
    return d.toString().toFa() + " " + JALALI_MONTHS[m - 1]
}

private fun parseJalali(s: String): Triple<Int, Int, Int>? {
    val p = s.split("/").mapNotNull { it.toIntOrNull() }
    if (p.size != 3 || p[1] !in 1..12 || p[2] < 1) return null
    return Triple(p[0], p[1], p[2].coerceAtMost(jalaliDaysIn(p[0], p[1])))
}

// A saved score may be edited to anything from 0 to 1000.
private fun parseScore(raw: String): Int? {
    val v = normalizeNumber(raw).toDoubleOrNull() ?: return null
    if (v < 0.0 || v > 1000.0) return null
    return Math.round(v * 100).toInt()
}

private fun fmtAvg(sum: Int, n: Int): String =
    String.format(Locale.US, "%.2f", sum / 100.0 / n).trimEnd('0').trimEnd('.').toFa()

private fun keysForStep(step: Int): List<Int> = List(12) { step * (it + 1) }

private fun defaultSheetName(n: Int) = "برگه\u0654 ${n.toString().toFa()}"

private fun loadSheets(prefs: SharedPreferences): List<Sheet> {
    val json = prefs.getString("sheets", null)
    if (json != null) {
        try {
            val arr = JSONArray(json)
            val list = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val e = o.getJSONArray("entries")
                Sheet(
                    name = o.getString("name").replace(Regex("^برگه (?=\\S)"), "برگه\u0654 "),
                    entries = (0 until e.length()).map { e.getInt(it) },
                    maxQ = o.getInt("max")
                )
            }
            if (list.isNotEmpty()) return list
        } catch (e: Exception) {
        }
    }
    // First launch after the update: carry over the old single list (it used quarter-points).
    val old = prefs.getString("entries", "").orEmpty()
        .split(",").mapNotNull { it.toIntOrNull() }.map { it * 25 }
    val oldMax = if (prefs.contains("max")) prefs.getInt("max", 80) * 25 else DEFAULT_MAX
    return listOf(Sheet(defaultSheetName(1), old, oldMax))
}

private fun loadKeys(prefs: SharedPreferences): List<Int> {
    val k = prefs.getString("keys", null)?.split(",")?.mapNotNull { it.toIntOrNull() }
    return if (k != null && k.size == 12) k else keysForStep(25)
}

private data class Snap(
    val sheets: List<Sheet>,
    val cur: Int,
    val keys: List<Int>,
    val school: String,
    val cls: String,
    val exam: String,
    val memory: List<Mem>,
    val schools: List<String>,
    val classes: List<Pair<String, String>>,       // (school, name)
    val exams: List<Triple<String, String, String>>, // (school, class, name)
    val examDates: Map<Triple<String, String, String>, String> // (school, class, name) -> "1405/09/28"
)

private fun saveAll(prefs: SharedPreferences, snap: Snap) {
    val arr = JSONArray()
    snap.sheets.forEach { sh ->
        arr.put(
            JSONObject()
                .put("name", sh.name)
                .put("max", sh.maxQ)
                .put("entries", JSONArray(sh.entries))
        )
    }
    val mem = JSONArray()
    snap.memory.forEach { m ->
        mem.put(JSONObject().put("sc", m.school).put("c", m.cls).put("e", m.exam).put("s", m.score))
    }
    val ed = prefs.edit()
        .putString("sheets", arr.toString())
        .putInt("cur", snap.cur)
        .putString("keys", snap.keys.joinToString(","))
        .putString("school", snap.school)
        .putString("class", snap.cls)
        .putString("exam", snap.exam)
        .putString("memory", mem.toString())
        .putString("saved_schools", JSONArray(snap.schools).toString())
        .putString("saved_classes", scopedToJson(snap.classes))
        .putString("saved_exams", examsToJson(snap.exams))
        .putString("exam_dates", datesToJson(snap.examDates))
    ed.remove("cleared") // the restore bar is temporary now, nothing to keep
    ed.apply()
}

private fun datesToJson(m: Map<Triple<String, String, String>, String>): String {
    val arr = JSONArray()
    m.forEach { (k, d) -> arr.put(JSONObject().put("s", k.first).put("c", k.second).put("n", k.third).put("d", d)) }
    return arr.toString()
}

private fun loadExamDates(prefs: SharedPreferences): Map<Triple<String, String, String>, String> {
    val json = prefs.getString("exam_dates", null) ?: return emptyMap()
    return try {
        val arr = JSONArray(json)
        val out = LinkedHashMap<Triple<String, String, String>, String>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val d = o.optString("d")
            if (d.isNotBlank()) out[Triple(o.optString("s"), o.optString("c"), o.optString("n"))] = d
        }
        out
    } catch (e: Exception) {
        emptyMap()
    }
}

private fun loadNames(prefs: SharedPreferences, key: String): List<String> {
    val json = prefs.getString(key, null) ?: return emptyList()
    return try {
        val arr = JSONArray(json)
        (0 until arr.length()).map { arr.getString(it) }.filter { it.isNotBlank() }
    } catch (e: Exception) {
        emptyList()
    }
}

private fun scopedToJson(list: List<Pair<String, String>>): String {
    val arr = JSONArray()
    list.forEach { arr.put(JSONObject().put("s", it.first).put("n", it.second)) }
    return arr.toString()
}

// Saved classes and exams belong to one school. Old data (plain names) goes to the school set now.
private fun loadScopedNames(prefs: SharedPreferences, key: String): List<Pair<String, String>> {
    val json = prefs.getString(key, null) ?: return emptyList()
    val legacy = prefs.getString("school", "").orEmpty()
    return try {
        val arr = JSONArray(json)
        (0 until arr.length()).mapNotNull { i ->
            when (val o = arr.opt(i)) {
                is JSONObject -> o.optString("s") to o.optString("n")
                is String -> legacy to o
                else -> null
            }
        }.filter { it.second.isNotBlank() }.distinct()
    } catch (e: Exception) {
        emptyList()
    }
}

private fun examsToJson(list: List<Triple<String, String, String>>): String {
    val arr = JSONArray()
    list.forEach { arr.put(JSONObject().put("s", it.first).put("c", it.second).put("n", it.third)) }
    return arr.toString()
}

// Saved exams belong to one class of one school. Older data without a class goes to the class set
// now, and every exam that already has saved papers stays with the class it was used for.
private fun loadExams(prefs: SharedPreferences): List<Triple<String, String, String>> {
    val legacySchool = prefs.getString("school", "").orEmpty()
    val legacyClass = prefs.getString("class", "").orEmpty()
    val out = ArrayList<Triple<String, String, String>>()
    val json = prefs.getString("saved_exams", null)
    if (json != null) {
        try {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                when (val o = arr.opt(i)) {
                    is JSONObject -> out.add(
                        Triple(o.optString("s"), if (o.has("c")) o.getString("c") else legacyClass, o.optString("n"))
                    )
                    is String -> out.add(Triple(legacySchool, legacyClass, o))
                    else -> {}
                }
            }
        } catch (e: Exception) {
        }
    }
    loadMemory(prefs).forEach { if (it.exam.isNotBlank()) out.add(Triple(it.school, it.cls, it.exam)) }
    return out.filter { it.third.isNotBlank() }.distinct()
}

// Replace oldV with newV; if newV is already there, just drop oldV.
private fun <T> MutableList<T>.swap(oldV: T, newV: T) {
    val i = indexOf(oldV)
    if (i < 0) return
    if (newV in this) removeAt(i) else this[i] = newV
}

private fun loadMemory(prefs: SharedPreferences): List<Mem> {
    val json = prefs.getString("memory", null) ?: return emptyList()
    val legacySchool = prefs.getString("school", "").orEmpty()
    return try {
        val arr = JSONArray(json)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            // papers saved before schools existed belong to the school that is set now
            val sc = if (o.has("sc")) o.getString("sc") else legacySchool
            Mem(sc, o.optString("c"), o.optString("e"), o.getInt("s"))
        }
    } catch (e: Exception) {
        emptyList()
    }
}

// ---------- vibration ----------
// Talks to the phone's vibration motor directly, so it works on every key
// (the built-in "text handle" haptic is silent on many phones).
@Suppress("DEPRECATION")
private class Buzzer(context: Context) {
    // 0 = low (کم), 1 = medium (متوسط, the original strength), 2 = high (زیاد)
    var level: Int = 1

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    private fun buzz(ms: Long) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            v.vibrate(ms)
        }
    }

    fun tap() = buzz(when (level) { 0 -> 12L; 2 -> 50L; else -> 25L })
    fun strong() = buzz(when (level) { 0 -> 25L; 2 -> 100L; else -> 50L })
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val dark = true
            // the largest size at which a row of scores fits the screen
            val fullSize = ((LocalConfiguration.current.screenWidthDp - 16f) / 17.8f).coerceIn(12f, 30f)
            val settings = remember { getSharedPreferences("barom_plus", Context.MODE_PRIVATE) }
            // text-size levels (0 small, 1 medium, 2 large); changing them redraws everything at once
            var mainLevel by remember { mutableIntStateOf(settings.getInt("text_main", 2).coerceIn(0, 2)) }
            var dialogLevel by remember { mutableIntStateOf(settings.getInt("text_dialog", 2).coerceIn(0, 2)) }
            val textSize = fullSize * sizeFactor(mainLevel)
            MaterialTheme(
                colorScheme = if (dark) darkColorScheme(
                    primary = AccentSoft,
                    onPrimary = Color(0xFF1A1A1A),
                    surface = Color(0xFF141414),
                    surfaceContainerHigh = Color(0xFF1A1A1A),
                    onSurface = Color(0xFFF5F5F5),
                    onSurfaceVariant = Color(0xFFB0B0B0),
                    outline = Color(0xFF555555)
                ) else lightColorScheme(
                    primary = Color(0xFF4338CA),
                    onPrimary = Color.White,
                    surface = Color(0xFFFAFAFF),
                    surfaceContainerHigh = Color(0xFFFAFAFF),
                    onSurface = Color(0xFF1E1B4B),
                    onSurfaceVariant = Color(0xFF50537F),
                    outline = Color(0xFF8A8FC4)
                ),
                typography = appTypography()
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides LayoutDirection.Rtl,
                    LocalTextSize provides textSize,
                    LocalDialogLevel provides dialogLevel
                ) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = PageBlack
                    ) {
                        GradeSumScreen(
                            dark,
                            mainLevel = mainLevel,
                            dialogLevel = dialogLevel,
                            onMainLevel = { mainLevel = it; settings.edit().putInt("text_main", it).apply() },
                            onDialogLevel = { dialogLevel = it; settings.edit().putInt("text_dialog", it).apply() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GradeSumScreen(
    dark: Boolean,
    mainLevel: Int,
    dialogLevel: Int,
    onMainLevel: (Int) -> Unit,
    onDialogLevel: (Int) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val buzzer = remember { Buzzer(context) }
    val prefs = remember { context.getSharedPreferences("barom_plus", Context.MODE_PRIVATE) }

    // Everything below is restored on start and saved on every change.
    val sheets = remember { mutableStateListOf<Sheet>().also { it.addAll(loadSheets(prefs)) } }
    var cur by remember { mutableIntStateOf(prefs.getInt("cur", 0).coerceIn(0, sheets.lastIndex)) }
    val keys = remember { mutableStateListOf<Int>().also { it.addAll(loadKeys(prefs)) } }

    var cleared by remember { mutableStateOf<Pair<Int, List<Int>>?>(null) }
    var showSheets by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var vibLevel by remember { mutableIntStateOf(prefs.getInt("vib_level", 1).coerceIn(0, 2)) }
    buzzer.level = vibLevel
    var school by remember { mutableStateOf(prefs.getString("school", "").orEmpty()) }
    var cls by remember { mutableStateOf(prefs.getString("class", "").orEmpty()) }
    var exam by remember { mutableStateOf(prefs.getString("exam", "").orEmpty()) }
    val memory = remember { mutableStateListOf<Mem>().also { it.addAll(loadMemory(prefs)) } }
    // which paper was last added to memory (so the button can say "show memory")
    // at startup: if the memory already holds papers and the current sheet is empty, the button shows "show memory"
    var memMark by remember {
        mutableStateOf<Pair<Int, List<Int>>?>(
            if (memory.isNotEmpty() && sheets[cur].entries.isEmpty()) cur to emptyList() else null
        )
    }
    var editField by remember { mutableStateOf<Int?>(null) } // 0 school, 1 class, 2 exam
    var showMemory by remember { mutableStateOf(false) }
    var showVoice by remember { mutableStateOf(false) }
    // last thing deleted from the memory, kept for a few seconds so it can be restored
    var memUndo by remember { mutableStateOf<MemUndo?>(null) }
    // true when opened from "show memory": only the score list, no average and no chart
    var memListOnly by remember { mutableStateOf(false) }
    // names added from the edit dialogs, so they can be picked again later
    val schools = remember { mutableStateListOf<String>().also { it.addAll(loadNames(prefs, "saved_schools")) } }
    val classes = remember { mutableStateListOf<Pair<String, String>>().also { it.addAll(loadScopedNames(prefs, "saved_classes")) } }
    val exams = remember { mutableStateListOf<Triple<String, String, String>>().also { it.addAll(loadExams(prefs)) } }
    // optional date of each saved exam, picked from the Persian calendar
    val examDates = remember { mutableStateMapOf<Triple<String, String, String>, String>().also { it.putAll(loadExamDates(prefs)) } }
    // (field, old name) while a saved name is being edited
    var renamingSaved by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var renameIdx by remember { mutableStateOf<Int?>(null) }
    var deleteIdx by remember { mutableStateOf<Int?>(null) }
    var editKey by remember { mutableStateOf<Int?>(null) }
    val listScroll = rememberScrollState()

    LaunchedEffect(Unit) {
        snapshotFlow { Snap(sheets.toList(), cur, keys.toList(), school, cls, exam, memory.toList(), schools.toList(), classes.toList(), exams.toList(), examDates.toMap()) }
            .collect { saveAll(prefs, it) }
    }

    val sheet = sheets[cur]
    val total = sheet.entries.sum()
    val count = sheet.entries.size
    val maxQ = sheet.maxQ
    val over = maxQ > 0 && total > maxQ

    LaunchedEffect(count, cur) { listScroll.animateScrollTo(listScroll.maxValue) }
    // The "restore" bar disappears after a few seconds.
    LaunchedEffect(cleared) {
        if (cleared != null) {
            delay(6000)
            cleared = null
        }
    }
    LaunchedEffect(memUndo) {
        if (memUndo != null) {
            delay(6000)
            memUndo = null
        }
    }

    fun update(f: (Sheet) -> Sheet) {
        sheets[cur] = f(sheets[cur])
    }


    fun clearAll() {
        buzzer.strong()
        if (sheet.entries.isNotEmpty()) {
            cleared = null // no restore bar for "new sheet"
            update { it.copy(entries = emptyList()) }
        }
    }

    // Saved names: schools are shared, classes belong to a school, exams belong to a class of a school.
    fun savedFor(f: Int): List<String> = when (f) {
        0 -> schools.toList()
        1 -> classes.filter { it.first == school }.map { it.second }
        else -> exams.filter { it.first == school && it.second == cls }.map { it.third }
    }

    fun addSaved(f: Int, v: String) {
        if (v.isBlank()) return
        when (f) {
            0 -> if (v !in schools) schools.add(v)
            1 -> (school to v).let { if (it !in classes) classes.add(it) }
            else -> Triple(school, cls, v).let { if (it !in exams) exams.add(it) }
        }
    }

    fun examDateOf(c: String, e: String): String = examDates[Triple(school, c, e)].orEmpty()

    fun setExamDate(name: String, d: String) {
        val k = Triple(school, cls, name)
        if (d.isBlank()) examDates.remove(k) else examDates[k] = d
    }

    // Keep dates attached to an exam when its school / class / name is renamed.
    fun remapDates(f: (Triple<String, String, String>) -> Triple<String, String, String>) {
        val out = LinkedHashMap<Triple<String, String, String>, String>()
        examDates.forEach { (k, v) -> if (f(k) == k) out[k] = v }
        examDates.forEach { (k, v) ->
            val nk = f(k)
            if (nk != k && nk !in out) out[nk] = v
        }
        examDates.clear()
        examDates.putAll(out)
    }

    fun removeSaved(f: Int, v: String) {
        when (f) {
            0 -> schools.remove(v)
            1 -> classes.remove(school to v)
            else -> {
                exams.remove(Triple(school, cls, v))
                examDates.remove(Triple(school, cls, v))
            }
        }
    }

    // The X in the lists: the item is gone at once. If it is the one selected now, it is unselected too.
    fun forgetName(f: Int, v: String) {
        removeSaved(f, v)
        when (f) {
            0 -> if (school == v) { school = ""; cls = ""; exam = ""; memMark = null }
            1 -> if (cls == v) { cls = ""; exam = ""; memMark = null }
            else -> if (exam == v) { exam = ""; memMark = null }
        }
    }

    // An exam whose papers were all deleted from the memory is gone completely:
    // from the exam list, its date, and from the exam button if it is the selected one.
    fun forgetExam(sc: String, c: String, e: String) {
        exams.remove(Triple(sc, c, e))
        examDates.remove(Triple(sc, c, e))
        if (school == sc && cls == c && exam == e) {
            exam = ""
            memMark = null
        }
    }

    // Renaming a saved name also updates everything that uses it.
    fun renameSavedName(f: Int, old: String, new: String) {
        if (new.isBlank() || new == old) return
        when (f) {
            0 -> {
                schools.swap(old, new)
                val c2 = classes.map { if (it.first == old) new to it.second else it }.distinct()
                classes.clear(); classes.addAll(c2)
                val e2 = exams.map { if (it.first == old) Triple(new, it.second, it.third) else it }.distinct()
                exams.clear(); exams.addAll(e2)
                for (i in memory.indices) {
                    if (memory[i].school == old) memory[i] = memory[i].copy(school = new)
                }
                remapDates { if (it.first == old) Triple(new, it.second, it.third) else it }
                if (school == old) school = new
            }
            1 -> {
                classes.swap(school to old, school to new)
                val e2 = exams.map {
                    if (it.first == school && it.second == old) Triple(school, new, it.third) else it
                }.distinct()
                exams.clear(); exams.addAll(e2)
                for (i in memory.indices) {
                    if (memory[i].school == school && memory[i].cls == old) memory[i] = memory[i].copy(cls = new)
                }
                remapDates { if (it.first == school && it.second == old) Triple(school, new, it.third) else it }
                if (cls == old) cls = new
            }
            else -> {
                exams.swap(Triple(school, cls, old), Triple(school, cls, new))
                for (i in memory.indices) {
                    if (memory[i].school == school && memory[i].cls == cls && memory[i].exam == old) {
                        memory[i] = memory[i].copy(exam = new)
                    }
                }
                remapDates { if (it == Triple(school, cls, old)) Triple(school, cls, new) else it }
                if (exam == old) exam = new
            }
        }
    }

    // The total box is gray now (dark gray in dark mode), and the area behind the bottom buttons is black.
    val bottomBg = KeysBg // dark gray (only the total box itself is black)
    val sumBg = TotalBg // the total box is the darkest navy
    val sumText = SumTextDark // light text on the black box
    val overColor = OverBright

    Column(modifier = Modifier.fillMaxSize()) {
        // Header columns line up with the 4 key columns below: school = 3 keys wide,
        // menu button and score counter = 1 key wide (keys: 5dp margins, 5dp gaps).
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().background(HeaderBg)) {
            val keyW = (maxWidth - 25.dp) / 4
            Column {
                // School (tap to add or edit) + menu
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(start = 5.dp, end = 5.dp, top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PillButton(text = school.ifBlank { "نام مدرسه" }, modifier = Modifier.width(keyW * 3 + 10.dp)) { editField = 0 }
                    AppMenuButton(width = keyW, onHelp = { showHelp = true }, onSettings = { showSettings = true })
                }

                // Class (right) + exam + number of entered scores (left, under the menu)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(horizontal = 5.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    PillButton(text = cls.ifBlank { "نام کلاس" }, modifier = Modifier.weight(1f)) { editField = 1 }
                    PillButton(text = exam.ifBlank { "نام آزمون" }, modifier = Modifier.weight(1f)) { editField = 2 }
                    Box(
                        modifier = Modifier
                            .width(keyW)
                            .fillMaxHeight()
                            .clip(ButtonShape)
                            .background(ButtonFill)
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${count.toString().toFa()} مورد",
                            color = Ink,
                            maxLines = 1,
                            softWrap = false,
                            style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        // Score list (+ restore bar after "clear")
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ListBg)
                    .verticalScroll(listScroll)
                    .padding(horizontal = 8.dp, vertical = 14.dp)
            ) {
                if (sheet.entries.isEmpty()) {
                    HelpTips(
                        color = Ink.copy(alpha = 0.7f),
                        sizeSp = LocalTextSize.current,
                        tips = BASIC_TIPS,
                        singleLine = true
                    )
                } else {
                    // Every score sits in its own button-like box. Long-press: it turns red, then is deleted.
                    var redIdx by remember { mutableStateOf<Int?>(null) }
                    LaunchedEffect(redIdx) {
                        val i = redIdx
                        if (i != null) {
                            delay(250)
                            update { sh ->
                                if (i in sh.entries.indices) {
                                    sh.copy(entries = sh.entries.toMutableList().also { it.removeAt(i) })
                                } else sh
                            }
                            redIdx = null
                        }
                    }
                    ScoreChips(
                        entries = sheet.entries,
                        redIdx = redIdx,
                        onLongPressScore = { idx ->
                            if (redIdx == null) {
                                buzzer.strong()
                                redIdx = idx
                            }
                        }
                    )
                }
            }
        }

        // Restore bar: fades after a few seconds (or when you tap a new score)
        val restore = cleared?.takeIf { it.first == cur }?.second
        if (restore != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF262626))
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "همه\u0654 نمره‌ها پاک شد",
                    color = Color.White,
                    style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = {
                    buzzer.tap()
                    update { it.copy(entries = restore + it.entries) }
                    cleared = null
                }) {
                    Text(
                        text = "بازگردانی",
                        color = AccentSoft,
                        style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Restore bar for something deleted from the memory (fades after a few seconds)
        memUndo?.let { u ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF262626))
                    .padding(start = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = u.label,
                    color = Color.White,
                    style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = {
                    buzzer.tap()
                    // put the papers back in their old places, lowest position first
                    u.items.sortedBy { it.first }.forEach { (i, m) -> memory.add(i.coerceAtMost(memory.size), m) }
                    u.examKey?.let { k ->
                        if (k !in exams) exams.add(k)
                        if (!u.date.isNullOrEmpty()) examDates[k] = u.date
                    }
                    memUndo = null
                }) {
                    Text(
                        text = "بازگردانی",
                        color = AccentSoft,
                        style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Live total, remaining-to-cap, cap button. Long-press the total to copy it.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bottomBg)
                .padding(horizontal = 5.dp, vertical = 8.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(ButtonRadius))
                .background(sumBg)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .pointerInput(total) {
                        detectTapGestures(onLongPress = {
                            buzzer.strong()
                            clipboard.setText(AnnotatedString(plainTotal(total)))
                            Toast.makeText(context, "کپی شد", Toast.LENGTH_SHORT).show()
                        })
                    }
            ) {
                Text(
                    text = "جمع بارم = ${fmtTotal(total)}",
                    color = if (over) overColor else sumText,
                    style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                )
                val note: String? = when {
                    maxQ <= 0 -> null
                    over -> "بیشتر از سقفه!"
                    total == maxQ -> "دقیقاً به سقف رسیدی ✓"
                    else -> "${fmtTotal(maxQ - total)} مونده"
                }
                if (note != null) {
                    Text(
                        text = note,
                        color = if (over) overColor else sumText.copy(alpha = 0.75f),
                        style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.65f).sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // Memory: add this total, then the same button shows the memory. Average opens it too.
        Row(
            modifier = Modifier.fillMaxWidth().background(bottomBg).padding(start = 5.dp, end = 5.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // after adding, the sheet is empty and the same button shows the memory
            val added = memory.isNotEmpty() && memMark != null && memMark == (cur to sheet.entries)
            PillButton(
                text = if (added) "نمایش حافظه" else "افزودن به حافظه",
                modifier = Modifier.weight(1.8f),
                background = ButtonFill,
                outline = AccentPink
            ) {
                if (added) {
                    memListOnly = true
                    showMemory = true
                } else if (sheet.entries.isEmpty()) {
                    Toast.makeText(context, "اول نمره وارد کن", Toast.LENGTH_SHORT).show()
                } else {
                    buzzer.tap()
                    memory.add(Mem(school, cls, exam, total))
                    // the total is zero again and all entered scores are cleared
                    cleared = null
                    update { it.copy(entries = emptyList()) }
                    memMark = cur to emptyList()
                }
            }
            VoiceButton { buzzer.tap(); showVoice = true }
            PillButton(text = "میانگین", modifier = Modifier.weight(1f), outline = AccentGreen) {
                memListOnly = false
                showMemory = true
            }
        }

        // Keys: tap = add, long-press = edit
        Column(
            modifier = Modifier.fillMaxWidth().background(KeysBg).padding(start = 5.dp, end = 5.dp, bottom = 5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            for (r in 0 until 3) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    for (c in 0 until 4) {
                        val n = r * 4 + (3 - c)
                        val v = keys[n]
                        val shape = ButtonShape
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f / 0.62f)
                                .clip(shape)
                                .background(ButtonFill)
                                .tapOrLong(
                                    onClick = {
                                        buzzer.tap()
                                        cleared = null // a new score dismisses the restore bar
                                        update { it.copy(entries = it.entries + v) }
                                    },
                                    onLongClick = {
                                        buzzer.strong()
                                        editKey = n
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = fmtScore(v),
                                color = if (c == 0) AccentSoft else Ink,
                                style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Clear (right) + Undo (left)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bottomBg)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val shape = ButtonShape
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(ButtonFill)
                    .clickableNoRipple { clearAll() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "برگه\u0654 جدید",
                    color = ClearText,
                    style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                )
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(ButtonFill)
                    .clickableNoRipple {
                        buzzer.tap()
                        update { it.copy(entries = it.entries.dropLast(1)) }
                    }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "برگشت",
                    color = Ink,
                    style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    // ---------- dialogs ----------
    if (showVoice) {
        VoiceDialog(
            limit = if (sheet.maxQ > 0) sheet.maxQ else DEFAULT_MAX,
            onDismiss = { showVoice = false },
            onConfirm = { list ->
                buzzer.tap()
                cleared = null
                update { it.copy(entries = it.entries + list) }
                showVoice = false
            }
        )
    }
    editField?.let { f ->
        NameDialog(
            title = when (f) { 0 -> "نام مدرسه"; 1 -> "نام کلاس"; else -> "نام آزمون" },
            initial = when (f) { 0 -> school; 1 -> cls; else -> exam },
            limit = if (f == 0) 40 else 20,
            allowBlank = true,
            addLabel = when (f) { 0 -> "افزودن مدرسه"; 1 -> "افزودن کلاس"; else -> "افزودن آزمون" },
            saved = savedFor(f),
            onAdd = { v -> addSaved(f, v) },
            onRemoveSaved = { v -> forgetName(f, v) },
            onEditSaved = { v -> renamingSaved = f to v; editField = null },
            swapButtons = true,
            dateEnabled = f == 2,
            initialDate = if (f == 2) examDateOf(cls, exam) else "",
            onDate = { n, d -> setExamDate(n, d) },
            savedExtra = { n -> if (f == 2) dayMonthFa(examDateOf(cls, n)) else "" },
            addHint = when (f) {
                0 -> "نام مدرسه را وارد کنید..."
                1 -> "نام کلاس را وارد کنید..."
                else -> "نام آزمون را وارد کنید..."
            },
            onDismiss = { editField = null },
            onConfirm = { v ->
                // a name that was typed and confirmed (or picked) is always kept in the saved list
                addSaved(f, v)
                if (f == 0 && v != school) {
                    memMark = null
                    cls = "" // the class belongs to the old school
                    exam = "" // and so does its exam
                }
                if (f == 1 && v != cls) {
                    memMark = null
                    exam = "" // the exam belongs to the old class
                }
                val oldName = when (f) { 0 -> school; 1 -> cls; else -> exam }
                if (v != oldName) {
                    // a different school / class / exam: the entered scores are cleared, the total is zero
                    memMark = null
                    cleared = null
                    update { it.copy(entries = emptyList()) }
                }
                when (f) { 0 -> school = v; 1 -> cls = v; else -> exam = v }
                editField = null
            }
        )
    }

    renamingSaved?.let { (f, old) ->
        NameDialog(
            title = when (f) { 0 -> "ویرایش نام مدرسه"; 1 -> "ویرایش نام کلاس"; else -> "ویرایش نام آزمون" },
            initial = old,
            limit = if (f == 0) 40 else 20,
            swapButtons = true,
            dateEnabled = f == 2,
            initialDate = if (f == 2) examDates[Triple(school, cls, old)].orEmpty() else "",
            onDate = { n, d ->
                // the picked date (or none) replaces the old one, even if the name changes too
                examDates.remove(Triple(school, cls, old))
                setExamDate(n, d)
            },
            onDismiss = { renamingSaved = null; editField = f },
            onConfirm = { v ->
                renameSavedName(f, old, v)
                renamingSaved = null
                editField = f
            }
        )
    }

    if (showMemory) {
        MemoryDialog(
            memory = memory,
            school = school,
            curKey = cls to exam,
            listOnly = memListOnly,
            dateOf = { c, e -> examDates[Triple(school, c, e)].orEmpty() },
            onEdit = { idx, v -> if (idx in memory.indices) memory[idx] = memory[idx].copy(score = v) },
            onDelete = { idx ->
                val m = memory.getOrNull(idx)
                if (m != null) {
                    val key = Triple(m.school, m.cls, m.exam)
                    val date = examDates[key]
                    memory.removeAt(idx)
                    // the last paper of an exam was deleted: the exam is gone too
                    val gone = memory.none { it.school == m.school && it.cls == m.cls && it.exam == m.exam }
                    if (gone) {
                        forgetExam(m.school, m.cls, m.exam)
                    }
                    memUndo = MemUndo(listOf(idx to m), if (gone) key else null, if (gone) date else null, "برگه پاک شد")
                }
            },
            onDeleteGroup = { k ->
                val key = Triple(school, k.first, k.second)
                val date = examDates[key]
                val removed = memory.withIndex()
                    .filter { it.value.school == school && it.value.cls == k.first && it.value.exam == k.second }
                    .map { it.index to it.value }
                memory.removeAll { it.school == school && it.cls == k.first && it.exam == k.second }
                forgetExam(school, k.first, k.second)
                memUndo = MemUndo(removed, key, date, "کل آزمون پاک شد")
            },
            onDismiss = { showMemory = false }
        )
    }

    if (showSheets) {
        SheetsDialog(
            sheets = sheets,
            cur = cur,
            onSelect = { i ->
                cur = i
                showSheets = false
            },
            onAdd = {
                sheets.add(Sheet(defaultSheetName(sheets.size + 1), emptyList(), DEFAULT_MAX))
                cur = sheets.lastIndex
                showSheets = false
            },
            onRename = { i -> showSheets = false; renameIdx = i },
            onDelete = { i -> showSheets = false; deleteIdx = i },
            onDismiss = { showSheets = false }
        )
    }

    renameIdx?.let { i ->
        if (i in sheets.indices) {
            NameDialog(
                title = "اسم برگه\u0654",
                initial = sheets[i].name,
                onDismiss = { renameIdx = null; showSheets = true },
                onConfirm = { name ->
                    sheets[i] = sheets[i].copy(name = name)
                    renameIdx = null
                    showSheets = true
                }
            )
        }
    }

    if (showSettings) {
        val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
        AppDialog(
            onDismissRequest = { showSettings = false },
            title = { Text("تنظیمات", style = body) },
            text = {
                Column {
                    Text("درجه\u0654 لرزش", style = body)
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("کم", "متوسط", "زیاد").forEachIndexed { i, label ->
                            PillButton(
                                text = label,
                                modifier = Modifier.weight(1f),
                                outline = if (vibLevel == i) AccentPink else null
                            ) {
                                vibLevel = i
                                prefs.edit().putInt("vib_level", i).apply()
                                buzzer.level = i
                                buzzer.tap() // a sample of the chosen strength
                            }
                        }
                    }
                    Text("اندازه\u0654 متن صفحه\u0654 اصلی", style = body, modifier = Modifier.padding(top = 20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("کوچک", "متوسط", "بزرگ").forEachIndexed { i, label ->
                            PillButton(
                                text = label,
                                modifier = Modifier.weight(1f),
                                outline = if (mainLevel == i) AccentPink else null
                            ) {
                                onMainLevel(i)
                                buzzer.tap()
                            }
                        }
                    }
                    Text("اندازه\u0654 متن پنجره‌های کوچک", style = body, modifier = Modifier.padding(top = 20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("کوچک", "متوسط", "بزرگ").forEachIndexed { i, label ->
                            PillButton(
                                text = label,
                                modifier = Modifier.weight(1f),
                                outline = if (dialogLevel == i) AccentPink else null
                            ) {
                                onDialogLevel(i)
                                buzzer.tap()
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text("باشه", style = body)
                }
            }
        )
    }

    if (showHelp) {
        AppDialog(
            onDismissRequest = { showHelp = false },
            title = { Text("راهنمای کار با اپ", style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)) },
            text = {
                HelpTips(
                    color = MaterialTheme.colorScheme.onSurface,
                    sizeSp = LocalTextSize.current * 0.8f,
                    tips = BASIC_TIPS + MORE_TIPS,
                    singleLine = false
                )
            },
            confirmButton = {
                TextButton(onClick = { showHelp = false }) {
                    Text("باشه", style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold))
                }
            }
        )
    }

    deleteIdx?.let { i ->
        if (i in sheets.indices) {
            val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
            AppDialog(
                onDismissRequest = { deleteIdx = null; showSheets = true },
                title = { Text("حذف برگه\u0654", style = body) },
                text = { Text("«${sheets[i].name}» با همه‌ی نمره‌هاش حذف بشه؟", style = body) },
                confirmButton = {
                    TextButton(onClick = {
                        sheets.removeAt(i)
                        cur = when {
                            cur > i -> cur - 1
                            else -> cur.coerceAtMost(sheets.lastIndex)
                        }
                        cleared = cleared?.let { c ->
                            when {
                                c.first == i -> null
                                c.first > i -> (c.first - 1) to c.second
                                else -> c
                            }
                        }
                        deleteIdx = null
                        showSheets = true
                    }) { Text("حذف", color = if (dark) OverRedDark else OverRed, style = body) }
                },
                dismissButton = {
                    TextButton(onClick = { deleteIdx = null; showSheets = true }) { Text("لغو", style = body) }
                }
            )
        }
    }

    editKey?.let { n ->
        KeyDialog(
            current = keys[n],
            onDismiss = { editKey = null },
            onSave = { v ->
                keys[n] = v
                editKey = null
            },
            onStep = { step ->
                keysForStep(step).forEachIndexed { idx, v -> keys[idx] = v }
                editKey = null
            }
        )
    }
}

// ---------- help + menu ----------
// Change this to your own address: it is used by the menu item "ارتباط با سازنده".
private const val CONTACT_EMAIL = "radfyz@gmail.com"

// Shown on the empty screen: one line each.
private val BASIC_TIPS = listOf(
    "نمره‌ها رو از دکمه‌های پایین بزن",
    "برای حذف یک نمره، روش نگه دار"
)

// Shown only in the help dialog (menu).
private val MORE_TIPS = listOf(
    "برای ویرایش یک دکمه، روش نگه دار",
    "برای کپی جمع، روی جمع نگه دار"
)

@Composable
private fun HelpTips(color: Color, sizeSp: Float, tips: List<String>, singleLine: Boolean) {
    val style = TextStyle(fontFamily = AppFont, fontSize = sizeSp.sp, lineHeight = (sizeSp * 1.7f).sp, fontWeight = FontWeight.Medium)
    Column {
        tips.forEach { tip ->
            Row(verticalAlignment = Alignment.Top) {
                Text("•", color = color, style = style, modifier = Modifier.padding(end = 8.dp))
                Text(tip, color = color, style = style, softWrap = !singleLine, maxLines = if (singleLine) 1 else Int.MAX_VALUE)
            }
        }
    }
}

@Composable
private fun AppMenuButton(width: androidx.compose.ui.unit.Dp, onHelp: () -> Unit, onSettings: () -> Unit) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val version = remember {
        try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
        } catch (e: Exception) {
            ""
        }
    }
    val shape = ButtonShape
    val itemStyle = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.85f).sp, fontWeight = FontWeight.Medium)
    Box(modifier = Modifier.fillMaxHeight().width(width)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(ButtonFill)
                .clickableNoRipple { open = true }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            // hamburger: three rounded lines
            Canvas(modifier = Modifier.width(24.dp).height(18.dp)) {
                val sw = 2.5.dp.toPx()
                for (k in 0..2) {
                    val y = sw / 2f + (size.height - sw) * k / 2f
                    drawLine(Ink, Offset(sw / 2f, y), Offset(size.width - sw / 2f, y), strokeWidth = sw, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                }
            }
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text("راهنمای کار با اپ", style = itemStyle) },
                onClick = { open = false; onHelp() }
            )
            DropdownMenuItem(
                text = { Text("نسخه\u0654 اپ: $version", style = itemStyle) },
                enabled = false,
                onClick = {}
            )
            DropdownMenuItem(
                text = { Text("ارتباط با سازنده (ایمیل)", style = itemStyle) },
                onClick = {
                    open = false
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$CONTACT_EMAIL")
                        putExtra(Intent.EXTRA_SUBJECT, "بارم پلاس")
                    }
                    try {
                        context.startActivity(intent)
                    } catch (e: ActivityNotFoundException) {
                        Toast.makeText(context, CONTACT_EMAIL, Toast.LENGTH_LONG).show()
                    }
                }
            )
            // bottom row: gear (physical right) opposite the faint author credit (physical left)
            Box(modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 16.dp, bottom = 4.dp)) {
                Text(
                    text = "M. Farzadnia",
                    color = Ink.copy(alpha = 0.4f),
                    textAlign = TextAlign.Left,
                    maxLines = 1,
                    style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.65f).sp, fontWeight = FontWeight.Medium),
                    modifier = Modifier.align(Alignment.CenterEnd)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(40.dp)
                        .height(40.dp)
                        .clickableNoRipple { open = false; onSettings() },
                    contentAlignment = Alignment.Center
                ) {
                    GearIcon(color = Ink.copy(alpha = 0.8f), modifier = Modifier.width(22.dp).height(22.dp))
                }
            }
        }
    }
}

// A gear drawn by hand (8 teeth and a hole), so no icon library is needed.
@Composable
private fun GearIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val outer = size.minDimension / 2f
        val inner = outer * 0.78f
        val n = 8
        val step = (2.0 * PI / n).toFloat()
        val path = Path().apply {
            fillType = PathFillType.EvenOdd
            for (k in 0 until n) {
                val a = k * step
                val pts = listOf(
                    inner to a - step * 0.30f,
                    outer to a - step * 0.17f,
                    outer to a + step * 0.17f,
                    inner to a + step * 0.30f
                )
                pts.forEachIndexed { j, p ->
                    val x = c.x + p.first * cos(p.second)
                    val y = c.y + p.first * sin(p.second)
                    if (k == 0 && j == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            close()
            addOval(Rect(center = c, radius = outer * 0.38f)) // the hole
        }
        drawPath(path, color)
    }
}

// The voice window: the system speech dialog listens (Persian), what it heard shows up here as chips,
// and the scores go into the sheet only when "تأیید و وارد کردن" is pressed.
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VoiceDialog(limit: Int, onDismiss: () -> Unit, onConfirm: (List<Int>) -> Unit) {
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
    val scores = remember { mutableStateListOf<Int>() }
    var listening by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf("") }
    var lastHeard by remember { mutableStateOf("") }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        listening = false
        if (res.resultCode != Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val heard = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS).orEmpty()
        lastHeard = heard.firstOrNull { parseSpokenScores(it, limit / 100).isNotEmpty() } ?: heard.firstOrNull().orEmpty()
        val parsed = heard.asSequence().map { parseSpokenScores(it, limit / 100) }.firstOrNull { it.isNotEmpty() }.orEmpty()
        val ok = parsed.filter { it <= limit }
        scores.addAll(ok)
        note = when {
            parsed.isEmpty() -> "نمره\u200cای نفهمیدم، دوباره بگو"
            ok.size < parsed.size -> "${(parsed.size - ok.size).toString().toFa()} مورد بیشتر از سقف بود و اضافه نشد"
            else -> ""
        }
    }

    fun listen() {
        note = ""
        listening = true
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "fa-IR")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "fa-IR")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
            // keep listening 5 extra seconds after a pause before the list comes up for confirmation
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 5000L + 2000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 5000L + 1500L)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "نمره\u200cها را بگو، مثلاً: هفده، پانزده و نیم، بیست")
        }
        try {
            speechLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            listening = false
            note = "تشخیص گفتار روی این گوشی نصب نیست"
        }
    }

    // the speech dialog opens right away; it can be opened again from the mic button
    LaunchedEffect(Unit) { listen() }

    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text("ورود صوتی نمره\u200cها", style = body) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VoiceButton(active = listening) {
                    if (!listening) listen()
                }
                Text(
                    text = when {
                        listening -> "دارم گوش می\u200cدم… نمره\u200cها رو بگو"
                        note.isNotEmpty() -> note
                        scores.isEmpty() -> "میکروفون رو بزن و نمره\u200cها رو بگو"
                        else -> "نمره\u200cی دیگه داری؟ دوباره میکروفون رو بزن"
                    },
                    textAlign = TextAlign.Center,
                    style = body
                )
                if (lastHeard.isNotEmpty() && !listening) {
                    Text(
                        text = "شنیدم: $lastHeard",
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        color = Color(0xFFB0B0B0),
                        style = body
                    )
                }
                if (scores.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        scores.forEachIndexed { i, c ->
                            Box(
                                modifier = Modifier
                                    .clip(ButtonShape)
                                    .background(ButtonFill)
                                    .clickableNoRipple { scores.removeAt(i) }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text("${fmtScore(c)} ×", style = body)
                            }
                        }
                    }
                    Text("جمع: ${fmtTotal(scores.sum())}", style = body)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (scores.isNotEmpty()) onConfirm(scores.toList()) },
                enabled = scores.isNotEmpty()
            ) { Text("تأیید و وارد کردن", style = body) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", style = body) }
        }
    )
}

// Round white button with a sound wave, like the voice button of the Claude app.
@Composable
private fun VoiceButton(active: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(44.dp)
            .height(44.dp)
            .clip(CircleShape)
            .background(if (active) AccentPink else Color.White)
            .clickableNoRipple(onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.width(18.dp).height(20.dp)) {
            val heights = listOf(0.3f, 0.6f, 1f, 0.6f, 0.3f)
            val sw = 1.6.dp.toPx()
            val gap = (size.width - sw * heights.size) / (heights.size - 1)
            heights.forEachIndexed { k, h ->
                val x = sw / 2f + k * (sw + gap)
                val len = size.height * h
                drawLine(
                    if (active) Color.White else Color(0xFF0A0A0A),
                    Offset(x, (size.height - len) / 2f),
                    Offset(x, (size.height + len) / 2f),
                    strokeWidth = sw,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }
    }
}

@Composable
private fun PillButton(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = ButtonFill,
    outline: Color? = null,
    onClick: () -> Unit
) {
    val shape = ButtonShape
    Box(
        modifier = modifier
            .clip(shape)
            .background(background)
            .then(if (outline != null) Modifier.border(1.5.dp, outline, shape) else Modifier) // only marks the selected option
            .clickableNoRipple(onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScoreChips(
    entries: List<Int>,
    redIdx: Int?,
    onLongPressScore: (Int) -> Unit
) {
    val fontSize = LocalTextSize.current
    val shape = ButtonShape
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        entries.forEachIndexed { i, c ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(shape)
                        .background(if (redIdx == i) OverBright else ButtonFill)
                        .pointerInput(i) {
                            detectTapGestures(onLongPress = { onLongPressScore(i) })
                        }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = fmtScore(c),
                        color = Ink,
                        softWrap = false,
                        maxLines = 1,
                        style = TextStyle(fontFamily = AppFont, fontSize = fontSize.sp, fontWeight = FontWeight.Bold)
                    )
                }
                if (i < entries.lastIndex) {
                    Text(
                        text = "+",
                        color = Ink,
                        modifier = Modifier.padding(start = 4.dp),
                        style = TextStyle(fontFamily = AppFont, fontSize = fontSize.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreRow(
    row: List<Int>,
    startIndex: Int,
    trailing: String,
    fontSize: Float,
    onLongPressScore: (Int) -> Unit
) {
    // Build the row text and remember where each score sits inside it.
    val (text, ranges) = remember(row, trailing) {
        val sb = StringBuilder()
        val rs = ArrayList<IntRange>()
        row.forEachIndexed { i, c ->
            if (i > 0) sb.append(SEP)
            val start = sb.length
            sb.append(fmtScore(c))
            rs.add(start until sb.length)
        }
        sb.append(trailing)
        sb.toString() to rs
    }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        color = Ink,
        softWrap = false,
        maxLines = 1,
        onTextLayout = { layout = it },
        modifier = Modifier.pointerInput(ranges, startIndex) {
            detectTapGestures(onLongPress = { pos ->
                val l = layout ?: return@detectTapGestures
                val off = l.getOffsetForPosition(pos)
                // The score under the finger, or the nearest one if the finger is on a "+".
                val idx = ranges.indices.minByOrNull { i ->
                    val r = ranges[i]
                    if (off in r) 0 else minOf(abs(off - r.first), abs(off - r.last))
                } ?: return@detectTapGestures
                onLongPressScore(startIndex + idx)
            })
        },
        style = TextStyle(
            fontFamily = AppFont,
            fontSize = fontSize.sp,
            lineHeight = (fontSize * 1.7f).sp,
            fontWeight = FontWeight.Bold
        )
    )
}

@Composable
private fun NameDialog(
    title: String,
    initial: String,
    limit: Int = 20,
    allowBlank: Boolean = false,
    addLabel: String? = null,
    saved: List<String> = emptyList(),
    onAdd: ((String) -> Unit)? = null,
    onRemoveSaved: ((String) -> Unit)? = null,
    onEditSaved: ((String) -> Unit)? = null,
    swapButtons: Boolean = false,
    addHint: String? = null,
    dateEnabled: Boolean = false,
    initialDate: String = "",
    onDate: ((String, String) -> Unit)? = null,
    savedExtra: (String) -> String = { "" },
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    // optional exam date; only saved if the person actually picked or cleared it
    var date by remember { mutableStateOf(initialDate) }
    var dateTouched by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
    val focusManager = LocalFocusManager.current
    // the empty box shows the prompt until the person taps it
    var focused by remember { mutableStateOf(false) }
    val hintContent: (@Composable () -> Unit)? =
        if (!focused && text.isEmpty() && addHint != null) {
            @Composable { Text(addHint, style = body, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else null
    val cancelButton: @Composable () -> Unit = { TextButton(onClick = onDismiss) { Text("لغو", style = body) } }
    val dismissContent: (@Composable () -> Unit)? = if (swapButtons) null else cancelButton
    val confirm = {
        val name = text.trim()
        if (name.isNotEmpty() || allowBlank) {
            if (dateTouched && name.isNotEmpty()) onDate?.invoke(name, date)
            onConfirm(name)
        }
    }

    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = body) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(limit) },
                    singleLine = true,
                    textStyle = body.copy(fontWeight = FontWeight.Normal),
                    modifier = Modifier.onFocusChanged { focused = it.isFocused },
                    placeholder = hintContent
                )
                if (dateEnabled) {
                    // optional exam date (Persian calendar)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PillButton(
                            text = if (date.isBlank()) "تاریخ آزمون (اختیاری)" else "تاریخ: ${date.toFa()}",
                            modifier = Modifier.weight(1f)
                        ) { showPicker = true }
                        if (date.isNotBlank()) {
                            Text(
                                text = "✕",
                                style = body,
                                modifier = Modifier
                                    .clickableNoRipple { date = ""; dateTouched = true }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
                if (addLabel != null && onAdd != null) {
                    // saves the typed name to the list below
                    TextButton(onClick = {
                        val name = text.trim()
                        if (name.isNotEmpty()) {
                            if (dateTouched) onDate?.invoke(name, date)
                            onAdd(name)
                        }
                        text = ""
                        date = ""
                        dateTouched = false
                        focusManager.clearFocus()
                    }) { Text(addLabel, style = body) }
                    if (saved.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 180.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            saved.forEach { s ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = s + savedExtra(s).let { if (it.isEmpty()) "" else " – $it" },
                                        style = body,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickableNoRipple { onConfirm(s) }
                                            .padding(vertical = 8.dp)
                                    )
                                    if (onEditSaved != null) {
                                        Text(
                                            text = "ویرایش",
                                            style = body,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier
                                                .clickableNoRipple { onEditSaved(s) }
                                                .padding(8.dp)
                                        )
                                    }
                                    Text(
                                        text = "✕",
                                        style = body,
                                        modifier = Modifier
                                            .clickableNoRipple {
                                                onRemoveSaved?.invoke(s)
                                                // the removed name must not stay in the box (confirm would add it back)
                                                if (text.trim() == s) text = ""
                                            }
                                            .padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                if (swapButtons) {
                    // own button row (first = right side): cancel on the right, confirm next to it
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(39.dp)
                    ) {
                        TextButton(onClick = onDismiss) { Text("لغو", style = body) }
                        TextButton(onClick = confirm) { Text("تأیید", style = body) }
                    }
                }
            }
        },
        confirmButton = {
            if (!swapButtons) TextButton(onClick = confirm) { Text("تأیید", style = body) }
        },
        dismissButton = dismissContent
    )

    if (showPicker) {
        JalaliDateDialog(
            initial = date,
            onDismiss = { showPicker = false },
            onConfirm = { picked ->
                date = picked
                dateTouched = true
                showPicker = false
            }
        )
    }
}

// Puts the dialog window at the top of the screen, so it does not jump up and down
// (as a centered dialog does) when its content gets shorter or longer.
@Composable
private fun DialogAtTop() {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    val topPx = with(LocalDensity.current) { 40.dp.roundToPx() }
    SideEffect {
        window?.setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL)
        window?.let { w -> w.attributes = w.attributes.also { it.y = topPx } }
    }
}

// Year / month / day steppers on the Persian calendar. Starts at the saved date, or today.
@Composable
private fun JalaliDateDialog(initial: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    val today = remember { todayJalali() }
    val start = remember(initial) { parseJalali(initial) ?: today }
    var y by remember { mutableStateOf(start.first) }
    var m by remember { mutableStateOf(start.second) }
    var d by remember { mutableStateOf(start.third) }
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
    val maxDay = jalaliDaysIn(y, m)
    val day = d.coerceAtMost(maxDay) // e.g. 31 Mehr becomes 30 when the month changes

    @Composable
    fun Stepper(label: String, onUp: () -> Unit, onDown: () -> Unit) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            TextButton(onClick = onUp) { Text("▲", style = body) }
            Text(label, style = body)
            TextButton(onClick = onDown) { Text("▼", style = body) }
        }
    }

    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text("تاریخ آزمون", style = body) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stepper(
                        label = y.toString().toFa(),
                        onUp = { y = (y + 1).coerceAtMost(1500) },
                        onDown = { y = (y - 1).coerceAtLeast(1300) }
                    )
                    Stepper(
                        label = JALALI_MONTHS[m - 1],
                        onUp = { m = if (m == 12) 1 else m + 1 },
                        onDown = { m = if (m == 1) 12 else m - 1 }
                    )
                    Stepper(
                        label = day.toString().toFa(),
                        onUp = { d = if (day >= maxDay) 1 else day + 1 },
                        onDown = { d = if (day <= 1) maxDay else day - 1 }
                    )
                }
                TextButton(onClick = {
                    y = today.first
                    m = today.second
                    d = today.third
                }) { Text("امروز", style = body) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(String.format(Locale.US, "%04d/%02d/%02d", y, m, day))
            }) { Text("تأیید", style = body) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", style = body) }
        }
    )
}

@Composable
private fun SheetsDialog(
    sheets: List<Sheet>,
    cur: Int,
    onSelect: (Int) -> Unit,
    onAdd: () -> Unit,
    onRename: (Int) -> Unit,
    onDelete: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
    val small = body

    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text("برگه‌ها", style = body) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                sheets.forEachIndexed { i, s ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = (if (i == cur) "✓ " else "") + s.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = body,
                            modifier = Modifier
                                .weight(1f)
                                .clickableNoRipple { onSelect(i) }
                                .padding(vertical = 12.dp)
                        )
                        TextButton(onClick = { onRename(i) }) { Text("ویرایش", style = small) }
                        if (sheets.size > 1) {
                            TextButton(onClick = { onDelete(i) }) { Text("حذف", style = small) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onAdd) { Text("برگه\u0654 جدید", style = body) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("بستن", style = body) }
        }
    )
}

@Composable
private fun KeyDialog(
    current: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
    onStep: (Int) -> Unit
) {
    var text by remember { mutableStateOf(plainTotal(current)) }
    var error by remember { mutableStateOf(false) }
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)

    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text("مقدار دکمه", style = body) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; error = false },
                    singleLine = true,
                    isError = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = body.copy(fontWeight = FontWeight.Normal)
                )
                Text(
                    text = if (error) "عددی بین ۰٫۰۱ و ۹٫۹۹ وارد کن" else "فقط همین دکمه عوض می‌شه (تا ۹٫۹۹).",
                    color = if (error) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    style = body
                )
                Text("یا گام همه\u0654 دکمه‌ها:", style = body)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(25, 50, 10).forEach { step ->
                        PillButton(text = fmtTotal(step)) { onStep(step) }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = parseKey(text)
                if (v == null) error = true else onSave(v)
            }) { Text("تأیید", style = body) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", style = body) }
        }
    )
}

@Composable
private fun MemoryDialog(
    memory: List<Mem>,
    school: String,
    curKey: Pair<String, String>,
    listOnly: Boolean,
    dateOf: (String, String) -> String,
    onEdit: (Int, Int) -> Unit,
    onDelete: (Int) -> Unit,
    onDeleteGroup: (Pair<String, String>) -> Unit,
    onDismiss: () -> Unit
) {
    val baseSize = LocalTextSize.current
    val accent = MaterialTheme.colorScheme.error
    val avgColor = AccentSoft
    // only the papers of the school that is selected now
    val shown = memory.withIndex().filter { it.value.school == school }
    val groups = shown.map { it.value.cls to it.value.exam }.distinct()
    var picked by remember { mutableStateOf<Pair<String, String>?>(if (curKey in groups) curKey else groups.lastOrNull()) }
    var confirmDelete by remember { mutableStateOf(false) }
    var editIdx by remember { mutableStateOf<Int?>(null) }

    // the exam being shown (falls back if its last paper was deleted)
    val sel = picked?.takeIf { it in groups } ?: groups.lastOrNull()
    val items = if (sel == null) emptyList<IndexedValue<Mem>>()
    else shown.filter { it.value.cls == sel.first && it.value.exam == sel.second }
    val scores = items.map { it.value.score }
    val textMeasurer = rememberTextMeasurer()

    // every exam: the name line "class – exam (count)" and, under it, the date line "(date)"
    fun groupTitle(g: Pair<String, String>, mark: Boolean): String {
        val n = shown.count { it.value.cls == g.first && it.value.exam == g.second }
        return (if (mark) "✓ " else "") + groupLabel(g) + " (" + n.toString().toFa() + ")"
    }

    fun groupDate(g: Pair<String, String>): String {
        val dt = dateOf(g.first, g.second)
        return if (dt.isNotEmpty()) "(" + dt.toFa() + ")" else ""
    }

    AppDialog(
        modifier = Modifier.fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = null,
        text = {
            DialogAtTop()
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val availPx = with(LocalDensity.current) { maxWidth.toPx() }
                val probe = TextStyle(fontFamily = AppFont, fontSize = baseSize.sp, fontWeight = FontWeight.Normal)
                val widest = groups.maxOfOrNull { g ->
                    listOf(groupTitle(g, true), groupDate(g)).filter { it.isNotEmpty() }.maxOf { line ->
                        textMeasurer.measure(
                            text = withBoldNumbers(line),
                            style = probe,
                            softWrap = false,
                            maxLines = 1
                        ).size.width
                    }
                }?.toFloat() ?: 0f
                // too wide: the font of the whole page gets smaller until every line fits
                val scale = if (widest > availPx) (availPx / widest).coerceAtLeast(0.4f) else 1f

                CompositionLocalProvider(LocalTextSize provides baseSize * scale) {
                    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // the school name on top (nothing when no school is set)
                        if (school.isNotBlank()) {
                            Text(
                                text = school,
                                style = body,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                            )
                        }
                        if (sel == null) {
                            Text("حافظه خالیه. جمع هر برگه رو با «افزودن به حافظه» ذخیره کن.", style = body)
                        } else {
                            // only this part scrolls: the exams (and, in the list page, the saved papers)
                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // pick the exam
                                groups.forEach { g ->
                                    val dt = groupDate(g)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickableNoRipple { picked = g; confirmDelete = false }
                                            .padding(vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = groupTitle(g, g == sel),
                                            style = body,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        // the date is always under the exam name, shown in full
                                        if (dt.isNotEmpty()) {
                                            Text(
                                                text = dt,
                                                style = body,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }

                                if (listOnly) items.forEachIndexed { k, iv ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${(k + 1).toString().toFa()}) ${fmtTotal(iv.value.score)}",
                                            style = body,
                                            modifier = Modifier.weight(1f)
                                        )
                                        TextButton(onClick = { editIdx = iv.index }) { Text("ویرایش", style = body) }
                                        TextButton(onClick = { onDelete(iv.index) }) { Text("حذف", style = body) }
                                    }
                                }
                                if (listOnly) TextButton(onClick = {
                                    if (confirmDelete) {
                                        onDeleteGroup(sel)
                                        confirmDelete = false
                                    } else {
                                        confirmDelete = true
                                    }
                                }) {
                                    Text(
                                        text = if (confirmDelete) "مطمئنی؟ دوباره بزن" else "حذف کل این آزمون",
                                        color = accent,
                                        style = body
                                    )
                                }
                            }

                            // fixed (does not scroll): the average and the bar chart
                            if (!listOnly) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "میانگین: ${fmtAvg(scores.sum(), scores.size)}",
                                        color = avgColor,
                                        style = body
                                    )
                                    BarChart(
                                        scores = scores,
                                        avg = scores.sum().toDouble() / scores.size,
                                        lineColor = OverRedDark
                                    )
                                }
                            }
                        }
                        // the close button: bottom right (the start side in RTL), outside the scrolling part
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.Start
                        ) {
                            TextButton(onClick = onDismiss) { Text("بستن", style = body) }
                        }
                    }
                }
            }
        },
        confirmButton = {}
    )

    editIdx?.let { idx ->
        val current = memory.getOrNull(idx)
        if (current != null) {
            ScoreDialog(
                initial = current.score,
                onDismiss = { editIdx = null },
                onConfirm = { v ->
                    onEdit(idx, v)
                    editIdx = null
                }
            )
        }
    }
}

@Composable
private fun ScoreDialog(initial: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit) {
    var text by remember { mutableStateOf(plainTotal(initial)) }
    var error by remember { mutableStateOf(false) }
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)

    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text("ویرایش نمره", style = body) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it; error = false },
                    singleLine = true,
                    isError = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = body.copy(fontWeight = FontWeight.Normal)
                )
                if (error) {
                    Text("عددی بین ۰ و ۱۰۰۰ وارد کن", color = MaterialTheme.colorScheme.error, style = body)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val v = parseScore(text)
                if (v == null) error = true else onConfirm(v)
            }) { Text("تأیید", style = body) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغو", style = body) }
        }
    )
}

// One bar per saved paper, numbered 1, 2, 3 ... The red line is the average.
@Composable
private fun BarChart(scores: List<Int>, avg: Double, lineColor: Color) {
    val sz = LocalTextSize.current
    val labelH = (sz * 1.5f).dp
    val barMax = 140.dp
    val barW = 60.dp
    val gap = 6.dp
    val maxV = (scores.maxOrNull() ?: 1).coerceAtLeast(1).toFloat()
    val label = TextStyle(
        fontFamily = AppFont,
        fontSize = sz.sp,
        lineHeight = (sz * 1.5f).sp,
        fontWeight = FontWeight.Bold
    )
    val totalW = barW * scores.size + gap * (scores.size - 1).coerceAtLeast(0)

    Box(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
        Row(horizontalArrangement = Arrangement.spacedBy(gap), verticalAlignment = Alignment.Bottom) {
            scores.forEachIndexed { i, c ->
                Column(
                    modifier = Modifier.width(barW),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = fmtTotal(c),
                        style = label,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.height(labelH)
                    )
                    Box(
                        modifier = Modifier
                            .width(barW - 16.dp)
                            .height(barMax * (c / maxV))
                            .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                            .background(BarGray)
                    )
                    Text(
                        text = (i + 1).toString().toFa(),
                        style = label,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.height(labelH)
                    )
                }
            }
        }
        // average line
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = labelH + barMax * (avg.toFloat() / maxV))
                .width(totalW)
                .height(2.dp)
                .background(lineColor)
        )
    }
}
