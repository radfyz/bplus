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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.core.content.FileProvider
import kotlinx.coroutines.launch
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.foundation.shape.CircleShape
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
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
private val AccentBlue = Color(0xFF60A5FA)    // exam names in the memory page
private val AccentSoft = Color(0xFFF08CC8)    // accent text
private val WarnFill = Color(0xFF7A2A58)      // warning fill of the empty school / class / exam buttons (darker pink)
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

// All text uses Vazirmatn Text (res/font/vazirmatn_text.ttf); numbers use Vazirmatn Numeric
// (res/font/vazirmatn_numeric.ttf). Both are single-weight files, so every weight maps to the same file
// (no synthetic bold).
private val LetterFont = FontFamily(
    Font(R.font.vazirmatn_text, FontWeight.Normal),
    Font(R.font.vazirmatn_text, FontWeight.Bold)
)
private val NumberFont = FontFamily(
    Font(R.font.vazirmatn_numeric, FontWeight.Normal),
    Font(R.font.vazirmatn_numeric, FontWeight.Bold)
)

private val AppFont = LetterFont

// Every Material text style (buttons, dialogs, text fields, placeholders) uses Vazirmatn Text.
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

// Letters use Vazirmatn Text, numbers (digits, decimal point, "+" and the thin space) use Vazirmatn Numeric.
private fun isDigit(c: Char) = c in '0'..'9' || c in '۰'..'۹' || c in '٠'..'٩'

private fun isNumberChar(c: Char) = isDigit(c) || c == '٫' || c == '+' || c == '\u2009'

// A dot between two digits is a decimal point: it is part of the number (the Numeric font draws it as the separator).
// A dot anywhere else (end of a sentence) is an ordinary letter-font character.
private fun isNumberAt(s: String, i: Int): Boolean {
    val c = s[i]
    if (c == '.') return i > 0 && i < s.length - 1 && isDigit(s[i - 1]) && isDigit(s[i + 1])
    return isNumberChar(c)
}

private fun withNumberFont(s: String): AnnotatedString = buildAnnotatedString {
    append(s)
    // everything that is not a number: explicitly the Text font
    addStyle(SpanStyle(fontFamily = LetterFont, fontWeight = FontWeight.Normal), 0, s.length)
    var i = 0
    while (i < s.length) {
        if (isNumberAt(s, i)) {
            var j = i
            while (j < s.length && isNumberAt(s, j)) j++
            addStyle(SpanStyle(fontFamily = NumberFont, fontWeight = FontWeight.Normal), i, j)
            i = j
        } else i++
    }
}

// Bottom messages: a toast with the app's own fonts (Vazirmatn Text letters, Vazirmatn Numeric numbers).
private class ToastFontSpan(private val tf: android.graphics.Typeface) : android.text.style.MetricAffectingSpan() {
    override fun updateDrawState(p: android.text.TextPaint) { p.typeface = tf }
    override fun updateMeasureState(p: android.text.TextPaint) { p.typeface = tf }
}

@Suppress("DEPRECATION")
private fun appToast(context: android.content.Context, msg: String, long: Boolean = false) {
    val letters = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.vazirmatn_text) ?: android.graphics.Typeface.DEFAULT
    val numbers = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.vazirmatn_numeric) ?: android.graphics.Typeface.DEFAULT
    val sp = android.text.SpannableString(msg)
    sp.setSpan(ToastFontSpan(letters), 0, msg.length, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    var i = 0
    while (i < msg.length) {
        if (isNumberAt(msg, i)) {
            var j = i
            while (j < msg.length && isNumberAt(msg, j)) j++
            sp.setSpan(ToastFontSpan(numbers), i, j, android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            i = j
        } else i++
    }
    val d = context.resources.displayMetrics.density
    val tv = android.widget.TextView(context).apply {
        text = sp
        setTextColor(android.graphics.Color.WHITE)
        textSize = 15f
        gravity = android.view.Gravity.CENTER
        textDirection = android.view.View.TEXT_DIRECTION_RTL
        setPadding((20 * d).toInt(), (12 * d).toInt(), (20 * d).toInt(), (12 * d).toInt())
        background = android.graphics.drawable.GradientDrawable().apply {
            setColor(0xE6323232.toInt())
            cornerRadius = 24 * d
        }
    }
    Toast(context).apply {
        view = tv
        duration = if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT
        setGravity(android.view.Gravity.BOTTOM or android.view.Gravity.CENTER_HORIZONTAL, 0, (72 * d).toInt())
    }.show()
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
    style: TextStyle = LocalTextStyle.current,
    numbersInTextFont: Boolean = false // true: digits too use the Text font (the app version in the menu)
) {
    androidx.compose.material3.Text(
        text = if (numbersInTextFont) {
            buildAnnotatedString {
                append(text)
                addStyle(SpanStyle(fontFamily = LetterFont, fontWeight = FontWeight.Normal), 0, text.length)
            }
        } else withNumberFont(text),
        modifier = modifier,
        color = color,
        textAlign = textAlign ?: if (LocalInDialog.current) TextAlign.Right else null,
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
// five scores still fits the screen width (a row is about 17.8 em wide in Vazirmatn Numeric).
private val LocalTextSize = compositionLocalOf { 19f }

// Text-size levels chosen in the settings: 0 = small, 1 = medium, 2 = large.
// "Large" is the original size, so it multiplies by 1.
private fun sizeFactor(level: Int): Float = when (level) { 0 -> 0.8f; 1 -> 0.9f; else -> 1f }

// Level of the small windows (dialogs). They are separate windows, so every dialog
// reads it from here and shrinks its own text with it.
private val LocalDialogLevel = compositionLocalOf { 2 }
private val LocalInDialog = compositionLocalOf { false }

// Same as AlertDialog, but everything inside it is drawn at the chosen dialog text size.
@Composable
private fun DialogTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .clickableNoRipple(onClick)
            .padding(end = 16.dp, top = 12.dp, bottom = 12.dp)
    ) {
        CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.primary
        ) { content() }
    }
}

// Frosted glass: blurs what is behind the window (Android 12+). Returns false where blur is not available.
@Composable
private fun rememberBlurAvailable(): Boolean {
    val context = LocalContext.current
    return remember {
        android.os.Build.VERSION.SDK_INT >= 31 &&
            (context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager).isCrossWindowBlurEnabled
    }
}

// Must be called from inside a dialog, so that "parent" is the dialog's own window.
@Composable
private fun BlurBehindDialog() {
    val view = androidx.compose.ui.platform.LocalView.current
    val radius = with(LocalDensity.current) { 24.dp.roundToPx() }
    androidx.compose.runtime.SideEffect {
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { w ->
                w.addFlags(android.view.WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                w.attributes = w.attributes.also { it.blurBehindRadius = radius }
                w.setDimAmount(0.25f)
            }
        }
    }
}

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
    // every slot gets the dialog text size, and its text is aligned right
    val slot: @Composable (@Composable () -> Unit) -> Unit = { content ->
        CompositionLocalProvider(
            LocalTextSize provides base * factor,
            LocalInDialog provides true
        ) { content() }
    }
    // see-through when the background can be blurred; nearly solid otherwise, so the text stays readable
    val glassAlpha = if (rememberBlurAvailable()) 0.72f else 0.92f
    AlertDialog(
        containerColor = androidx.compose.material3.AlertDialogDefaults.containerColor.copy(alpha = glassAlpha),
        onDismissRequest = onDismissRequest,
        // both buttons in one full-width row, starting from the right (the start side in RTL)
        confirmButton = {
            slot {
                BlurBehindDialog()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                    dismissButton?.invoke()
                    confirmButton()
                }
            }
        },
        // a thin light edge, like glass
        modifier = modifier.border(1.dp, Color.White.copy(alpha = 0.14f), androidx.compose.foundation.shape.RoundedCornerShape(28.dp)),
        title = title?.let { t -> { slot(t) } },
        text = text?.let { t -> { slot(t) } },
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
        // the dot stays a dot: the Numeric font draws it as the decimal separator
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

// ---------- data ----------
// "photos" are the file names of the pictures taken of the paper (kept until the sheet is added to memory).
private data class Sheet(
    val name: String,
    val entries: List<Int>,
    val maxQ: Int,
    val photos: List<String> = emptyList(),
    // the name of the student whose paper this is (asked for once the first score is typed)
    val student: String = ""
)

// One saved paper: its total, tagged with the class and exam that were set at the time.
// "entries" are the scores that were typed on the main screen and added up to the total
// (empty for papers saved before this was stored).
private data class Mem(
    val school: String,
    val cls: String,
    val exam: String,
    val score: Int,
    val entries: List<Int> = emptyList(),
    val photos: List<String> = emptyList(),
    val student: String = ""
)

// What a memory delete removed: the papers with their old positions, plus the exam's date if the whole exam went.
private data class MemUndo(
    val items: List<Pair<Int, Mem>>,
    val examKey: Triple<String, String, String>?,
    val date: String?,
    val label: String
)

// One step of the memory window's undo / redo. "after" is set only for a score removed from inside a paper.
private class MemStep(val undo: () -> Unit, val redo: () -> Unit, val group: Pair<String, String>, val after: Mem? = null, val redoGroup: Pair<String, String> = group)

// "school/ class/ exam" in one line (a space after every slash); empty names are left out
private fun groupLabel(g: Pair<String, String>, school: String = ""): String =
    listOf(school, g.first, g.second).filter { it.isNotBlank() }.joinToString("/ ").ifEmpty { "بدون نام" }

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

// ---------- storage (Room) ----------
// All data lives in the Room database "baromplus.db". The old SharedPreferences/JSON data is read once
// (the load* functions below) and copied into Room on the first launch; it is left untouched afterwards.
private fun snapToDb(db: BaromDb, s: Snap) {
    val d = db.dao()
    db.runInTransaction(Runnable {
        d.clearSheets(); d.clearEntries(); d.clearMemory(); d.clearSchools()
        d.clearClasses(); d.clearExams(); d.clearExamDates(); d.clearState()
        d.putSheets(s.sheets.mapIndexed { i, sh -> SheetRow(i, sh.name, sh.maxQ, sh.photos.joinToString(","), sh.student) })
        d.putEntries(s.sheets.flatMapIndexed { i, sh -> sh.entries.mapIndexed { j, v -> EntryRow(i, j, v) } })
        d.putMemory(s.memory.mapIndexed { i, m -> MemRow(i, m.school, m.cls, m.exam, m.score, m.entries.joinToString(","), m.photos.joinToString(","), m.student) })
        d.putSchools(s.schools.mapIndexed { i, n -> SchoolRow(i, n) })
        d.putClasses(s.classes.mapIndexed { i, c -> ClassRow(i, c.first, c.second) })
        d.putExams(s.exams.mapIndexed { i, e -> ExamRow(i, e.first, e.second, e.third) })
        d.putExamDates(s.examDates.entries.mapIndexed { i, e -> ExamDateRow(i, e.key.first, e.key.second, e.key.third, e.value) })
        d.putState(StateRow(0, s.cur, s.keys.joinToString(","), s.school, s.cls, s.exam))
    })
}

private fun dbToSnap(db: BaromDb): Snap {
    val d = db.dao()
    val entries = d.entries().groupBy { it.sheetPos }
    var sheets = d.sheets().map { Sheet(it.name, entries[it.pos].orEmpty().map { e -> e.value }, it.maxQ, it.photos.split(",").filter { n -> n.isNotBlank() }, it.student) }
    if (sheets.isEmpty()) sheets = listOf(Sheet(defaultSheetName(1), emptyList(), DEFAULT_MAX))
    val st = d.state()
    val keys = st?.keys?.split(",")?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 12 } ?: keysForStep(25)
    val dates = LinkedHashMap<Triple<String, String, String>, String>()
    d.examDates().forEach { dates[Triple(it.school, it.cls, it.name)] = it.date }
    return Snap(
        sheets = sheets,
        cur = (st?.cur ?: 0).coerceIn(0, sheets.lastIndex),
        keys = keys,
        school = st?.school.orEmpty(),
        cls = st?.cls.orEmpty(),
        exam = st?.exam.orEmpty(),
        memory = d.memory().map { Mem(it.school, it.cls, it.exam, it.score, it.entries.split(",").mapNotNull { e -> e.toIntOrNull() }, it.photos.split(",").filter { n -> n.isNotBlank() }, it.student) },
        schools = d.schools().map { it.name },
        classes = d.classes().map { it.school to it.name },
        exams = d.exams().map { Triple(it.school, it.cls, it.name) },
        examDates = dates
    )
}

// What the screen used to read straight from SharedPreferences.
private fun legacySnap(prefs: SharedPreferences): Snap {
    val sheets = loadSheets(prefs)
    return Snap(
        sheets = sheets,
        cur = prefs.getInt("cur", 0).coerceIn(0, sheets.lastIndex),
        keys = loadKeys(prefs),
        school = prefs.getString("school", "").orEmpty(),
        cls = prefs.getString("class", "").orEmpty(),
        exam = prefs.getString("exam", "").orEmpty(),
        memory = loadMemory(prefs),
        schools = loadNames(prefs, "saved_schools"),
        classes = loadScopedNames(prefs, "saved_classes"),
        exams = loadExams(prefs),
        examDates = loadExamDates(prefs)
    )
}

private fun loadSnap(context: Context, prefs: SharedPreferences): Snap {
    val db = BaromDb.get(context)
    return runBlocking(Dispatchers.IO) {
        if (!prefs.getBoolean("room_migrated", false)) {
            snapToDb(db, legacySnap(prefs))
            prefs.edit().putBoolean("room_migrated", true).commit() // only after the copy succeeded
        }
        dbToSnap(db)
    }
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

    fun tap() = buzz(when (level) { 0 -> 14L; 2 -> 50L; else -> 30L })
    fun strong() = buzz(when (level) { 0 -> 30L; 2 -> 100L; else -> 60L })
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
            var mainLevel by remember { mutableIntStateOf(settings.getInt("text_main", 1).coerceIn(0, 2)) }
            var dialogLevel by remember { mutableIntStateOf(settings.getInt("text_dialog", 1).coerceIn(0, 2)) }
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
    val focusManager = LocalFocusManager.current
    val buzzer = remember { Buzzer(context) }
    val prefs = remember { context.getSharedPreferences("barom_plus", Context.MODE_PRIVATE) }
    val db = remember { BaromDb.get(context) }
    val initial = remember { loadSnap(context, prefs) }

    // Everything below is restored on start and saved on every change.
    val sheets = remember { mutableStateListOf<Sheet>().also { it.addAll(initial.sheets) } }
    var cur by remember { mutableIntStateOf(initial.cur.coerceIn(0, sheets.lastIndex)) }
    val keys = remember { mutableStateListOf<Int>().also { it.addAll(initial.keys) } }

    var cleared by remember { mutableStateOf<Pair<Int, List<Int>>?>(null) }
    // photos of the paper: taken with the camera and kept with the sheet until it is added to memory
    val scope = rememberCoroutineScope()
    var clearedPhotos by remember { mutableStateOf<List<String>>(emptyList()) }
    var clearedStudent by remember { mutableStateOf("") }
    // (sheet, saved paper) while a saved paper is being edited on the main screen: "save" puts it back in its place
    var editing by remember { mutableStateOf<Pair<Int, Mem>?>(null) }
    var showPhotos by remember { mutableStateOf(false) }
    // message above the camera icon while the total is still zero
    var cameraHint by remember { mutableStateOf(false) }
    // custom message bar (same place as the other bars above the keys); every new message restarts the timer
    var notice by remember { mutableStateOf<String?>(null) }
    var noticeId by remember { mutableIntStateOf(0) }
    // typed = true: the message is typed out letter by letter (from the right), stays 500 ms, then fades away
    var noticeTyped by remember { mutableStateOf(false) }
    var noticeShown by remember { mutableIntStateOf(0) }
    val noticeAlpha = remember { androidx.compose.animation.core.Animatable(1f) }
    fun showNotice(msg: String, typed: Boolean = false) {
        notice = msg
        noticeTyped = typed
        noticeId++
    }
    LaunchedEffect(noticeId) {
        val msg = notice
        if (msg != null) {
            noticeAlpha.snapTo(1f)
            if (noticeTyped) {
                for (n in 0..msg.length) {
                    noticeShown = n
                    delay(50)
                }
                delay(500)
                noticeAlpha.animateTo(0f, androidx.compose.animation.core.tween(300))
            } else {
                noticeShown = msg.length
                delay(6000)
            }
            notice = null
        }
    }
    // camera tapped with no student name: the name box's hint turns white and is typed out (0 = normal; each tap restarts it)
    var nameWarn by remember { mutableIntStateOf(0) }
    // the white hint is typed out letter by letter (typewriter, starting from the right) on every such tap
    val nameHint = "نام (و/یا) نام خانوادگی دانش‌آموز را وارد کنید..."
    var nameHintShown by remember { mutableIntStateOf(nameHint.length) }
    LaunchedEffect(nameWarn) {
        if (nameWarn > 0) {
            for (n in 0..nameHint.length) {
                nameHintShown = n
                delay(50)
            }
            // the typed hint stays white for half a second, then goes back to the dim color
            delay(500)
            nameWarn = 0
        } else nameHintShown = nameHint.length
    }
    var pendingPhoto by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCur by rememberSaveable { mutableStateOf(0) }
    val takePhoto = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { taken ->
        val name = pendingPhoto
        pendingPhoto = null
        if (name != null) {
            val f = photoFile(context, name)
            if (taken) {
                scope.launch {
                    val good = withContext(Dispatchers.IO) { shrinkPhoto(f) }
                    if (good && pendingCur in sheets.indices) {
                        sheets[pendingCur] = sheets[pendingCur].copy(photos = sheets[pendingCur].photos + name)
                    } else {
                        f.delete()
                        appToast(context, "عکس ذخیره نشد")
                    }
                }
            } else {
                f.delete()
            }
        }
    }
    var showSheets by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var vibLevel by remember { mutableIntStateOf(prefs.getInt("vib_level", 1).coerceIn(0, 2)) }
    buzzer.level = vibLevel
    var school by remember { mutableStateOf(initial.school) }
    var cls by remember { mutableStateOf(initial.cls) }
    var exam by remember { mutableStateOf(initial.exam) }
    val memory = remember { mutableStateListOf<Mem>().also { it.addAll(initial.memory) } }
    // which paper was last added to memory (so the button can say "show memory")
    // at startup: if the memory already holds papers and the current sheet is empty, the button shows "show memory"
    var memMark by remember {
        mutableStateOf<Pair<Int, List<Int>>?>(
            if (memory.isNotEmpty() && sheets[cur].entries.isEmpty()) cur to emptyList() else null
        )
    }
    var editField by remember { mutableStateOf<Int?>(null) } // 0 school, 1 class, 2 exam
    // The empty name buttons get the warning color (a dark pink) from the moment the
    // "all three names" message starts typing. It stays until the first letter is typed in that button's
    // dialog (then the normal color), and comes back if the dialog is cancelled with the name still empty.
    var namesWarn by remember { mutableStateOf(false) }
    var typingFilled by remember { mutableStateOf(false) }
    val filledNames = listOf(school, cls, exam).count { it.isNotBlank() }
    LaunchedEffect(filledNames) { if (filledNames !in 1..2) namesWarn = false }
    fun nameFill(field: Int, value: String): Color =
        if (namesWarn && value.isBlank() && !(editField == field && typingFilled)) WarnFill else ButtonFill
    var showMemory by remember { mutableStateOf(false) }
    // last thing deleted from the memory, kept for a few seconds so it can be restored
    var memUndo by remember { mutableStateOf<MemUndo?>(null) }
    // "memory is empty" bar: 0 = hidden; every new request restarts its timer
    var emptyHint by remember { mutableIntStateOf(0) }
    // true when opened from "show memory": only the score list, no average and no chart
    var memListOnly by remember { mutableStateOf(false) }
    var showProgress by remember { mutableStateOf(false) }
    var nameFocused by remember { mutableStateOf(false) }
    // names added from the edit dialogs, so they can be picked again later
    val schools = remember { mutableStateListOf<String>().also { it.addAll(initial.schools) } }
    val classes = remember { mutableStateListOf<Pair<String, String>>().also { it.addAll(initial.classes) } }
    val exams = remember { mutableStateListOf<Triple<String, String, String>>().also { it.addAll(initial.exams) } }
    // optional date of each saved exam, picked from the Persian calendar
    val examDates = remember { mutableStateMapOf<Triple<String, String, String>, String>().also { it.putAll(initial.examDates) } }
    // (field, old name) while a saved name is being edited
    var renamingSaved by remember { mutableStateOf<Pair<Int, String>?>(null) }
    var renameIdx by remember { mutableStateOf<Int?>(null) }
    var deleteIdx by remember { mutableStateOf<Int?>(null) }
    var editKey by remember { mutableStateOf<Int?>(null) }
    val listScroll = rememberScrollState()

    LaunchedEffect(Unit) {
        snapshotFlow { Snap(sheets.toList(), cur, keys.toList(), school, cls, exam, memory.toList(), schools.toList(), classes.toList(), exams.toList(), examDates.toMap()) }
            .collect { snap -> withContext(Dispatchers.IO + NonCancellable) { snapToDb(db, snap) } }
    }

    // the edit of a saved paper ends when its scores are all gone
    LaunchedEffect(sheets[cur].entries.isEmpty(), cur) {
        if (sheets[cur].entries.isEmpty() && editing?.first == cur) editing = null
    }

    // pictures that no sheet and no saved paper uses any more are removed (only old ones, so a picture being taken is safe)
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val used = (initial.sheets.flatMap { it.photos } + initial.memory.flatMap { it.photos }).toSet()
            val limit = System.currentTimeMillis() - 24L * 60L * 60L * 1000L
            photosDir(context).listFiles()?.forEach { f -> if (f.name !in used && f.lastModified() < limit) f.delete() }
        }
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

    // no saved paper for the school selected now
    val noPapers = memory.none { it.school == school }
    // memory asked for while empty, or just emptied by a delete: close the window and show the bar
    LaunchedEffect(noPapers, showMemory, memUndo) {
        if (!noPapers) emptyHint = 0
        else if (showMemory || memUndo != null) {
            // closing the window runs this again; the bar is then already up
            if (showMemory || emptyHint == 0) emptyHint++
            showMemory = false
        }
    }
    LaunchedEffect(emptyHint) {
        if (emptyHint > 0) {
            delay(6000)
            emptyHint = 0
        }
    }

    fun update(f: (Sheet) -> Sheet) {
        sheets[cur] = f(sheets[cur])
    }


    fun startCamera() {
        // no score typed yet (total is zero): a picture needs scores first
        if (sheet.entries.isEmpty()) {
            cameraHint = true
            return
        }
        // once the name box is on screen (a score is typed), the name must be filled in before a picture
        if (sheet.entries.isNotEmpty() && sheet.student.isBlank()) {
            // only spaces typed: clear them so the hint is visible
            update { it.copy(student = "") }
            nameWarn++
            return
        }
        if (sheet.photos.size >= MAX_PHOTOS) {
            appToast(context, "حداکثر ${MAX_PHOTOS.toString().toFa()} عکس برای هر برگه")
            return
        }
        val name = "p_${System.currentTimeMillis()}.jpg"
        val f = photoFile(context, name)
        try {
            f.createNewFile()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", f)
            pendingPhoto = name
            pendingCur = cur
            takePhoto.launch(uri)
        } catch (e: Exception) {
            pendingPhoto = null
            f.delete()
            appToast(context, "دوربین پیدا نشد")
        }
    }

    // Brings the typed scores of a saved paper to the main screen. The paper stays in the memory until it is saved again.
    fun editInMain(idx: Int) {
        val m = memory.getOrNull(idx) ?: return
        if (m.entries.isEmpty()) return
        if (sheet.entries.isEmpty() && sheet.photos.isEmpty()) {
            update { it.copy(entries = m.entries, photos = m.photos, student = m.student) }
        } else {
            // the sheet in use keeps its scores: the paper opens on a new sheet
            sheets.add(Sheet(defaultSheetName(sheets.size + 1), m.entries, DEFAULT_MAX, m.photos, m.student))
            cur = sheets.lastIndex
        }
        cls = m.cls
        exam = m.exam
        cleared = null
        memMark = null
        editing = cur to m
        showMemory = false
        showNotice("نمره‌ها در صفحه اصلی‌اند؛ بعد از ویرایش «ذخیره\u0654 ویرایش» را بزن")
    }

    fun clearAll() {
        buzzer.strong()
        if (sheet.entries.isNotEmpty()) {
            cleared = cur to sheet.entries // restore bar for 6 seconds, in case "new sheet" was tapped by mistake
            clearedPhotos = sheet.photos
            clearedStudent = sheet.student
            update { it.copy(entries = emptyList(), photos = emptyList(), student = "") }
        }
        // the sheet is empty now: if the memory already has scores, the memory button shows the memory instead of "add to memory"
        if (memory.isNotEmpty()) memMark = cur to emptyList()
    }

    // Saved names: schools are shared, classes belong to a school, exams belong to a class of a school.
    fun savedFor(f: Int): List<String> = when (f) {
        0 -> schools.toList()
        1 -> classes.filter { it.first == school }.map { it.second }
        else -> {
            val named = exams.filter { it.first == school && it.second == cls }.map { it.third }
            // an exam without a name (papers saved while no exam was set) is listed too, as the empty name
            if (memory.any { it.school == school && it.cls == cls && it.exam.isBlank() }) listOf("") + named else named
        }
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

    // puts deleted papers back (and their exam and date)
    fun restoreMemory(u: MemUndo) {
        // the papers go back to their old places, lowest position first
        u.items.sortedBy { it.first }.forEach { (i, m) -> memory.add(i.coerceAtMost(memory.size), m) }
        u.examKey?.let { k ->
            if (k.third.isNotBlank() && k !in exams) exams.add(k)
            if (!u.date.isNullOrEmpty()) examDates[k] = u.date
        }
        // the sheet is empty and the memory has papers again: the button shows the memory
        if (sheets[cur].entries.isEmpty()) memMark = cur to emptyList()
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
        if (f == 2 && v.isEmpty()) {
            // the unnamed exam only exists through its papers: they are removed (with the restore bar)
            val gone = memory.withIndex().filter { it.value.school == school && it.value.cls == cls && it.value.exam.isBlank() }
            if (gone.isNotEmpty()) {
                gone.asReversed().forEach { memory.removeAt(it.index) }
                memUndo = MemUndo(gone.map { it.index to it.value }, null, null, "برگه‌های بدون نام پاک شد")
            }
            if (exam.isEmpty()) memMark = null
            return
        }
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
                if (Triple(school, cls, new) !in exams) exams.add(Triple(school, cls, new))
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
                    PillButton(text = school.ifBlank { "نام مدرسه" }, modifier = Modifier.width(keyW * 3 + 10.dp), background = nameFill(0, school)) { editField = 0 }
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
                    PillButton(text = cls.ifBlank { "نام کلاس" }, modifier = Modifier.weight(1f), background = nameFill(1, cls)) { editField = 1 }
                    PillButton(text = exam.ifBlank { "نام آزمون" }, modifier = Modifier.weight(1f), background = nameFill(2, exam)) { editField = 2 }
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

        // "Memory is empty": listed first, so it sits above any other bar and drops down when that one goes
        if (emptyHint > 0 && noPapers) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(Color(0xFF262626))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "حافظه خالیه. جمع هر برگه رو با «افزودن به حافظه» ذخیره کن.",
                    color = Color.White,
                    style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                )
            }
        }

        // Hint bar (same place and text size as the restore bar): camera or "add to memory" pressed before any score
        // the first score entered ends the hint for good (it must not come back when the sheet is emptied again)
        val hasScores = sheet.entries.isNotEmpty()
        LaunchedEffect(hasScores) { if (hasScores) cameraHint = false }
        if (cameraHint && sheet.entries.isEmpty()) {
            LaunchedEffect(Unit) {
                delay(6000)
                cameraHint = false
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .background(Color(0xFF262626))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ابتدا نمره‌ها را وارد کنید...",
                    color = Color.White,
                    style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                )
            }
        }

        // Custom message bar (same place and text size as the other bars)
        notice?.let { msg ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(noticeAlpha.value)
                    .heightIn(min = 48.dp)
                    .background(Color(0xFF262626))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val noticeStyle = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                if (noticeTyped) {
                    // the letters not typed yet are transparent, so the bar keeps its full size
                    androidx.compose.material3.Text(
                        text = buildAnnotatedString {
                            append(msg)
                            if (noticeShown < msg.length) addStyle(SpanStyle(color = Color.Transparent), noticeShown, msg.length)
                        },
                        color = Color.White,
                        style = noticeStyle.copy(fontWeight = FontWeight.Normal)
                    )
                } else {
                    Text(text = msg, color = Color.White, style = noticeStyle)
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
                    style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = {
                    buzzer.tap()
                    update { it.copy(entries = restore + it.entries, photos = clearedPhotos + it.photos, student = it.student.ifBlank { clearedStudent }) }
                    clearedPhotos = emptyList()
                    clearedStudent = ""
                    cleared = null
                }) {
                    Text(
                        text = "بازگردانی",
                        color = AccentSoft,
                        style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.5f).sp, fontWeight = FontWeight.Bold)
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
                    style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = {
                    buzzer.tap()
                    restoreMemory(u)
                    memUndo = null
                }) {
                    Text(
                        text = "بازگردانی",
                        color = AccentSoft,
                        style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.5f).sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }

        // The student's name: asked for as soon as the first score is typed (kept with the paper).
        if (sheet.entries.isNotEmpty()) {
            val nameStyle = TextStyle(
                fontFamily = AppFont,
                fontSize = (LocalTextSize.current * 0.8f).sp,
                fontWeight = FontWeight.Light,
                color = sumText
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bottomBg)
                    .padding(start = 5.dp, end = 5.dp, top = 8.dp)
                    .clip(RoundedCornerShape(ButtonRadius))
                    .background(sumBg)
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                // names already used in this class, so one student is not saved with two spellings
                val typed = searchKey(sheet.student.trim())
                val suggestions = if (!nameFocused || typed.isEmpty()) emptyList() else memory
                    .filter { it.school == school && it.cls == cls && it.student.isNotBlank() }
                    .map { it.student }.distinct()
                    .filter { searchKey(it).contains(typed) && searchKey(it) != typed }.take(4)
                androidx.compose.material3.DropdownMenu(
                    expanded = suggestions.isNotEmpty(),
                    // taps on the keyboard count as "outside": they must not take the focus from the name
                    onDismissRequest = {},
                    properties = androidx.compose.ui.window.PopupProperties(focusable = false, dismissOnClickOutside = false)
                ) {
                    suggestions.forEach { n ->
                        androidx.compose.material3.DropdownMenuItem(
                            text = { Text(n) },
                            onClick = {
                                update { it.copy(student = n) }
                                focusManager.clearFocus()
                            }
                        )
                    }
                }
                BasicTextField(
                    value = sheet.student,
                    onValueChange = { v ->
                        nameWarn = 0
                        update { it.copy(student = v.take(40)) }
                    },
                    singleLine = true,
                    textStyle = nameStyle,
                    cursorBrush = SolidColor(sumText),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth().onFocusChanged { nameFocused = it.isFocused },
                    decorationBox = { inner ->
                        if (sheet.student.isEmpty()) {
                            // the letters not typed yet are transparent, so the line keeps its full size
                            val hintColor = if (nameWarn > 0) Color.White else sumText.copy(alpha = 0.5f)
                            val hintStyle = nameStyle.copy(color = hintColor, fontFamily = AppFont, fontWeight = FontWeight.Normal)
                            val measurer = rememberTextMeasurer()
                            // too long for a narrow screen: the hint gets smaller so it stays on one line
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val avail = with(LocalDensity.current) { maxWidth.toPx() }
                                val w = measurer.measure(nameHint, style = hintStyle, softWrap = false, maxLines = 1).size.width
                                val fit = if (w > avail) avail / w * 0.98f else 1f
                            androidx.compose.material3.Text(
                                text = buildAnnotatedString {
                                    append(nameHint)
                                    if (nameWarn > 0 && nameHintShown < nameHint.length) {
                                        addStyle(SpanStyle(color = Color.Transparent), nameHintShown, nameHint.length)
                                    }
                                },
                                color = hintColor,
                                // nameStyle carries its own color, so the hint color has to replace it
                                style = if (fit < 1f) hintStyle.copy(fontSize = hintStyle.fontSize * fit) else hintStyle,
                                maxLines = 1,
                                softWrap = false
                            )
                            }
                        }
                        inner()
                    }
                )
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
                            appToast(context, "کپی شد")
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
            // Photos of the paper: the eye (with the count) shows the ones taken so far, the camera takes another one.
            if (sheet.photos.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(ButtonShape)
                        .background(ButtonFill)
                        .clickableNoRipple { showPhotos = true }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    EyeIcon(color = Ink, modifier = Modifier.size(22.dp))
                    Text(
                        text = sheet.photos.size.toString().toFa(),
                        color = Ink,
                        maxLines = 1,
                        softWrap = false,
                        style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(ButtonShape)
                    .background(ButtonFill)
                    .clickableNoRipple { startCamera() },
                contentAlignment = Alignment.Center
            ) {
                CameraIcon(color = Ink, modifier = Modifier.size(26.dp))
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
                text = if (editing?.first == cur && sheet.entries.isNotEmpty()) "ذخیره\u0654 ویرایش" else if (added) "نمایش حافظه" else "افزودن به حافظه",
                modifier = Modifier.weight(1.8f),
                background = ButtonFill,
                outline = AccentPink
            ) {
                if (added) {
                    memListOnly = true
                    showMemory = true
                } else if (sheet.entries.isEmpty()) {
                    cameraHint = true
                } else if (listOf(school, cls, exam).count { it.isNotBlank() } in 1..2) {
                    // school, class and exam go together: one or two of them alone cannot be saved
                    namesWarn = true
                    // only the names that are still empty are mentioned
                    val missing = listOf("نام مدرسه" to school, "نام کلاس" to cls, "نام آزمون" to exam)
                        .filter { it.second.isBlank() }.map { it.first }
                    showNotice("هنوز ${missing.joinToString(" و ")} وارد نشده...", typed = true)
                } else if (sheet.photos.isNotEmpty() && sheet.student.isBlank()) {
                    // a paper with a picture needs a name, so it can be found later
                    update { it.copy(student = "") }
                    nameWarn++
                } else {
                    buzzer.tap()
                    val ed = editing?.takeIf { it.first == cur }
                    if (ed != null) {
                        // an edited paper goes back to the place it came from
                        val updated = ed.second.copy(score = total, entries = sheet.entries, photos = sheet.photos, student = sheet.student.trim())
                        val at = memory.indexOf(ed.second)
                        if (at >= 0) memory[at] = updated else memory.add(updated)
                        editing = null
                    } else {
                        memory.add(Mem(school, cls, exam, total, sheet.entries, sheet.photos, sheet.student.trim()))
                    }
                    // the total is zero again and all entered scores are cleared
                    cleared = null
                    cameraHint = false
                    update { it.copy(entries = emptyList(), photos = emptyList(), student = "") }
                    memMark = cur to emptyList()
                }
            }
            PillButton(text = "پیشرفت", modifier = Modifier.weight(1f), outline = AccentGreen) {
                showProgress = true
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
            searchable = f == 2,
            addHint = when (f) {
                0 -> "نام مدرسه را وارد کنید..."
                1 -> "نام کلاس را وارد کنید..."
                else -> "نام آزمون را وارد کنید..."
            },
            onTextChange = { typingFilled = it.isNotBlank() },
            onDismiss = { editField = null },
            onConfirm = { v ->
                // a name that was typed and confirmed (or picked) is always kept in the saved list
                addSaved(f, v)
                // Only replacing a name that was already there changes things. Filling in an empty name
                // (in any order) keeps the other names and the entered scores.
                val oldName = when (f) { 0 -> school; 1 -> cls; else -> exam }
                if (oldName.isNotBlank() && v != oldName) {
                    if (f == 0) {
                        cls = "" // the class belongs to the old school
                        exam = "" // and so does its exam
                    }
                    if (f == 1) exam = "" // the exam belongs to the old class
                    // a different school / class / exam: the entered scores are cleared, the total is zero
                    memMark = null
                    cleared = null
                    update { it.copy(entries = emptyList(), photos = emptyList(), student = "") }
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
            }
        )
    }

    if (showPhotos) {
        PhotosDialog(
            names = sheet.photos,
            onRemove = { n -> update { it.copy(photos = it.photos - n) } },
            onRestore = { i, n ->
                update { sh ->
                    val l = sh.photos.toMutableList()
                    l.add(i.coerceIn(0, l.size), n)
                    sh.copy(photos = l)
                }
            },
            onDismiss = { showPhotos = false }
        )
    }

    if (showProgress) {
        ProgressDialog(
            papers = memory.filter { it.school == school && it.cls == cls },
            dates = examDates,
            onDismiss = { showProgress = false },
            onExams = {
                showProgress = false
                memListOnly = false
                showMemory = true
            }
        )
    }

    if (showMemory && !noPapers) {
        MemoryDialog(
            memory = memory,
            school = school,
            curKey = cls to exam,
            listOnly = memListOnly,
            dateOf = { c, e -> examDates[Triple(school, c, e)].orEmpty() },
            onEdit = { idx, v ->
                // a changed total no longer matches the typed scores, so they are removed
                if (idx in memory.indices && memory[idx].score != v) memory[idx] = memory[idx].copy(score = v, entries = emptyList())
            },
            onRestore = { u ->
                restoreMemory(u)
                // already restored here: the bar must not add it a second time
                memUndo = null
            },
            onDelete = { idx ->
                var removed: MemUndo? = null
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
                    removed = memUndo
                }
                removed
            },
            onReplace = { old, new ->
                val i = memory.indexOf(old)
                if (i >= 0) memory[i] = new
            },
            onDeleteEntry = { idx, ei ->
                var change: Pair<Mem, Mem>? = null
                val m = memory.getOrNull(idx)
                if (m != null && ei in m.entries.indices && m.entries.size > 1) {
                    val left = m.entries.toMutableList().also { it.removeAt(ei) }
                    // the total follows the scores, as on the main screen
                    val new = m.copy(entries = left, score = left.sum())
                    memory[idx] = new
                    change = m to new
                }
                change
            },
            onBuzz = { buzzer.strong() },
            onEditInMain = { idx -> editInMain(idx) },
            onPhotosChange = { idx, f ->
                val m = memory.getOrNull(idx)
                if (m != null) memory[idx] = m.copy(photos = f(m.photos))
            },
            onDeleteGroup = { k ->
                val key = Triple(school, k.first, k.second)
                val date = examDates[key]
                val removed = memory.withIndex()
                    .filter { it.value.school == school && it.value.cls == k.first && it.value.exam == k.second }
                    .map { it.index to it.value }
                memory.removeAll { it.school == school && it.cls == k.first && it.exam == k.second }
                forgetExam(school, k.first, k.second)
                MemUndo(removed, key, date, "کل آزمون پاک شد").also { memUndo = it }
            },
            onRenameGroup = { k, newName, newDate ->
                // an exam of the memory page: new name (blank = keep it) and/or new date
                val old = k.second
                val target = newName.ifBlank { old }
                // what was there before, so the edit can be undone
                val oldKey = Triple(school, k.first, old)
                val newKey = Triple(school, k.first, target)
                val renamed = memory.indices.filter { memory[it].school == school && memory[it].cls == k.first && memory[it].exam == old }
                val examsBefore = exams.toList()
                val oldDate = examDates[oldKey]
                val targetDate = examDates[newKey]
                val examBefore = exam
                val editingBefore = editing
                if (target != old) {
                    for (i in memory.indices) {
                        if (memory[i].school == school && memory[i].cls == k.first && memory[i].exam == old) {
                            memory[i] = memory[i].copy(exam = target)
                        }
                    }
                    val e2 = exams.map { if (it == Triple(school, k.first, old)) Triple(school, k.first, target) else it }.distinct()
                    exams.clear(); exams.addAll(e2)
                    remapDates { if (it == Triple(school, k.first, old)) Triple(school, k.first, target) else it }
                    if (cls == k.first && exam == old) exam = target
                    editing?.let { ed ->
                        if (ed.second.school == school && ed.second.cls == k.first && ed.second.exam == old) {
                            editing = ed.first to ed.second.copy(exam = target)
                        }
                    }
                }
                if (newDate != null && target.isNotBlank()) {
                    val dk = Triple(school, k.first, target)
                    if (newDate.isBlank()) examDates.remove(dk) else examDates[dk] = newDate
                }
                val undo: () -> Unit = {
                    renamed.forEach { i -> if (i < memory.size) memory[i] = memory[i].copy(exam = old) }
                    exams.clear(); exams.addAll(examsBefore)
                    if (targetDate == null) examDates.remove(newKey) else examDates[newKey] = targetDate
                    if (oldDate == null) examDates.remove(oldKey) else examDates[oldKey] = oldDate
                    exam = examBefore
                    editing = editingBefore
                }
                // nothing really changed: no step to undo
                if (target == old && examDates[oldKey] == oldDate) null else undo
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
                DialogTextButton(onClick = { showSettings = false }) {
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
                DialogTextButton(onClick = { showHelp = false }) {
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
                    DialogTextButton(onClick = {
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
                        editing = editing?.let { e ->
                            when {
                                e.first == i -> null
                                e.first > i -> (e.first - 1) to e.second
                                else -> e
                            }
                        }
                        deleteIdx = null
                        showSheets = true
                    }) { TrashIcon(if (dark) OverRedDark else OverRed) }
                },
                dismissButton = {
                    DialogTextButton(onClick = { deleteIdx = null; showSheets = true }) { Text("لغو", style = body) }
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
    val style = TextStyle(fontFamily = AppFont, fontSize = sizeSp.sp, lineHeight = (sizeSp * 1.7f).sp, fontWeight = FontWeight.Light)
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
                        appToast(context, CONTACT_EMAIL, true)
                    }
                }
            )
            DropdownMenuItem(
                text = { Text("نسخه\u0654 اپ: $version", style = itemStyle, numbersInTextFont = true) },
                enabled = false,
                onClick = {}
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

// One score in its own button-like box. Long-press: onLongPress (the caller turns it red, then deletes it).
@Composable
private fun ScoreChip(c: Int, red: Boolean, key: Any, onLongPress: () -> Unit) {
    val fontSize = LocalTextSize.current
    Box(
        modifier = Modifier
            .clip(ButtonShape)
            .background(if (red) OverBright else ButtonFill)
            .pointerInput(key) {
                detectTapGestures(onLongPress = { onLongPress() })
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
}

@Composable
private fun ScorePlus() {
    Text(
        text = "+",
        color = Ink,
        modifier = Modifier.padding(horizontal = 2.dp),
        style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScoreChips(
    entries: List<Int>,
    redIdx: Int?,
    onLongPressScore: (Int) -> Unit
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        entries.forEachIndexed { i, c ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                ScoreChip(c, redIdx == i, i) { onLongPressScore(i) }
                if (i < entries.lastIndex) {
                    Text(
                        text = "+",
                        color = Ink,
                        modifier = Modifier.padding(start = 4.dp),
                        style = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

// The same chips on one line that scrolls sideways (used in the memory page).
@Composable
private fun ScoreChipsLine(
    entries: List<Int>,
    redIdx: Int?,
    onLongPressScore: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        entries.forEachIndexed { i, c ->
            ScoreChip(c, redIdx == i, i) { onLongPressScore(i) }
            if (i < entries.lastIndex) ScorePlus()
        }
    }
}

// ---------- photos ----------
private const val MAX_PHOTOS = 10

private fun photosDir(context: Context): java.io.File = java.io.File(context.filesDir, "photos").also { it.mkdirs() }

private fun photoFile(context: Context, name: String): java.io.File = java.io.File(photosDir(context), name)

// Shrinks a camera picture to at most about 2000 px on its longer side and turns it upright. Returns false if it failed.
private fun shrinkPhoto(file: java.io.File): Boolean = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    var ok = bounds.outWidth > 0 && bounds.outHeight > 0
    if (ok) {
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 2000) sample *= 2
        var bmp = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
        if (bmp == null) {
            ok = false
        } else {
            val orientation = ExifInterface(file.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            val deg = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (deg != 0f) {
                val m = Matrix().apply { postRotate(deg) }
                bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
            }
            file.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        }
    }
    ok
} catch (e: Throwable) {
    false
}

// Reads a picture at a size that fits the screen (the longer side is about "target" px).
private fun decodePhoto(file: java.io.File, target: Int): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    var sample = 1
    while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= target) sample *= 2
    BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
} catch (e: Throwable) {
    null
}

@Composable
private fun CameraIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = w * 0.08f, join = StrokeJoin.Round)
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.04f, h * 0.26f),
            size = Size(w * 0.92f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.1f, w * 0.1f),
            style = stroke
        )
        val bump = Path().apply {
            moveTo(w * 0.3f, h * 0.26f)
            lineTo(w * 0.38f, h * 0.12f)
            lineTo(w * 0.62f, h * 0.12f)
            lineTo(w * 0.7f, h * 0.26f)
        }
        drawPath(bump, color, style = stroke)
        drawCircle(color = color, radius = w * 0.2f, center = Offset(w * 0.5f, h * 0.57f), style = stroke)
    }
}

@Composable
private fun EyeIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val lid = Path().apply {
            moveTo(w * 0.04f, h * 0.5f)
            quadraticBezierTo(w * 0.5f, h * -0.12f, w * 0.96f, h * 0.5f)
            quadraticBezierTo(w * 0.5f, h * 1.12f, w * 0.04f, h * 0.5f)
            close()
        }
        drawPath(lid, color, style = Stroke(width = w * 0.09f, join = StrokeJoin.Round))
        drawCircle(color = color, radius = w * 0.17f, center = Offset(w * 0.5f, h * 0.5f))
    }
}

@Composable
private fun PhotoImage(file: java.io.File) {
    val loaded by produceState<Pair<Boolean, Bitmap?>>(false to null, file.path) {
        value = true to withContext(Dispatchers.IO) { decodePhoto(file, 1400) }
    }
    val bmp = loaded.second
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            Text(if (loaded.first) "عکس پیدا نشد" else "…")
        }
    }
}

// The pictures of one paper, one under the other (scroll to see all). The cross in the top-left corner of a picture
// removes it; the restore bar stays in this window for 6 seconds. (The file itself is cleaned up later, when nothing uses it.)
@Composable
private fun PhotosDialog(
    names: List<String>,
    onRemove: (String) -> Unit,
    onRestore: (Int, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // (old position, file name) of the picture that was removed last
    var undo by remember { mutableStateOf<Pair<Int, String>?>(null) }
    LaunchedEffect(undo) {
        if (undo != null) {
            delay(6000)
            undo = null
        }
    }
    // nothing left to show and nothing to restore: the window closes
    LaunchedEffect(names.isEmpty(), undo == null) {
        if (names.isEmpty() && undo == null) onDismiss()
    }
    AppDialog(
        modifier = Modifier.fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = null,
        text = {
            val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    names.forEach { n ->
                        // left-to-right inside, so the cross is always in the top-left corner of the picture
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                PhotoImage(photoFile(context, n))
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(8.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x99000000))
                                        .clickableNoRipple {
                                            undo = names.indexOf(n) to n
                                            onRemove(n)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✕",
                                        color = Color.White,
                                        style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
                val u = undo
                if (u != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(ButtonRadius))
                            .background(Color(0xFF262626))
                            .padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "عکس پاک شد",
                            color = Color.White,
                            style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                        )
                        DialogTextButton(onClick = {
                            onRestore(u.first, u.second)
                            undo = null
                        }) {
                            Text(
                                text = "بازگردانی",
                                color = AccentSoft,
                                style = TextStyle(fontFamily = AppFont, fontSize = (LocalTextSize.current * 0.8f).sp, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    DialogTextButton(onClick = onDismiss) { Text("بستن", style = body) }
                }
            }
        },
        confirmButton = {}
    )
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
    searchable: Boolean = false,
    onTextChange: (String) -> Unit = {},
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var text by remember { mutableStateOf(initial) }
    LaunchedEffect(text) { onTextChange(text) }
    // the saved list is filtered only by what is typed now, not by the name already in the box
    var typed by remember { mutableStateOf(false) }
    val shownSaved = if (searchable && typed && text.isNotBlank())
        saved.filter { searchKey(it).contains(searchKey(text)) } else saved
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
            @Composable { Text(addHint, style = body.copy(fontFamily = AppFont), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else null
    val cancelButton: @Composable () -> Unit = { DialogTextButton(onClick = onDismiss) { Text("لغو", style = body) } }
    val dismissContent: (@Composable () -> Unit)? = if (swapButtons) null else cancelButton
    val confirm = {
        val name = text.trim()
        // an empty name is fine where allowBlank is set (e.g. an exam without a name)
        if (name.isNotEmpty() || allowBlank) {
            if (dateTouched && name.isNotEmpty()) onDate?.invoke(name, date)
            onConfirm(name)
        }
    }

    AppDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title, style = body)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val onText: (String) -> Unit = {
                    val v = it.take(limit)
                    if (v != text) typed = true
                    text = v
                }
                if (searchable) {
                    SearchBox(
                        value = text,
                        onValueChange = onText,
                        hint = if (focused) null else addHint,
                        style = body,
                        modifier = Modifier.width(280.dp),
                        fieldModifier = Modifier.onFocusChanged { focused = it.isFocused }
                    )
                } else {
                    EditBox(
                        value = text,
                        onValueChange = onText,
                        singleLine = true,
                        textStyle = body.copy(fontFamily = AppFont, fontWeight = FontWeight.Light),
                        modifier = Modifier.width(280.dp).onFocusChanged { focused = it.isFocused },
                        placeholder = hintContent
                    )
                }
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
                    DialogTextButton(onClick = {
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
                            shownSaved.forEach { s ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = s.ifEmpty { "بدون نام" } + savedExtra(s).let { if (it.isEmpty()) "" else " – $it" },
                                        style = body,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickableNoRipple { onConfirm(s) }
                                            .padding(vertical = 8.dp)
                                    )
                                    if (onEditSaved != null) {
                                        PencilIcon(
                                            MaterialTheme.colorScheme.primary,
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
                        DialogTextButton(onClick = onDismiss) { Text("لغو", style = body) }
                        DialogTextButton(onClick = confirm) { Text("تأیید", style = body) }
                    }
                }
            }
        },
        confirmButton = {
            if (!swapButtons) DialogTextButton(onClick = confirm) { Text("تأیید", style = body) }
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
                // add-exam window: with a name typed, this first confirm already registers the exam
                if (addLabel != null && text.trim().isNotEmpty()) confirm()
            }
        )
    }
}

// same letters and digits for searching, whatever keyboard typed them
private fun searchKey(s: String): String = normalizeNumber(s).replace('ي', 'ی').replace('ك', 'ک').lowercase()

// A search box 45 dp high (20% lower than the standard 56 dp text field).
@Composable
private fun SearchBox(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String?,
    style: TextStyle,
    modifier: Modifier = Modifier,
    fieldModifier: Modifier = Modifier
) {
    var active by remember { mutableStateOf(false) }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = style.copy(
            fontFamily = AppFont,
            fontWeight = FontWeight.Light,
            color = MaterialTheme.colorScheme.onSurface
        ),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
        modifier = modifier.then(fieldModifier).onFocusChanged { active = it.isFocused },
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .heightIn(min = 45.dp)
                    .border(
                        width = if (active) 2.dp else 1.dp,
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SearchIcon(MaterialTheme.colorScheme.onSurfaceVariant, Modifier.size(22.dp))
                Box(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                    if (value.isEmpty() && hint != null) {
                        Text(
                            hint,
                            style = style.copy(fontFamily = AppFont),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    inner()
                }
            }
        }
    )
}

// The edit box of the windows: the same height and outline as the search box.
@Composable
private fun EditBox(
    value: String,
    onValueChange: (String) -> Unit,
    textStyle: TextStyle,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    isError: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    placeholder: (@Composable () -> Unit)? = null
) {
    var active by remember { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = singleLine,
        textStyle = textStyle.copy(color = colors.onSurface),
        keyboardOptions = keyboardOptions,
        cursorBrush = SolidColor(colors.primary),
        modifier = modifier.onFocusChanged { active = it.isFocused },
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .heightIn(min = 45.dp)
                    .border(
                        width = if (active) 2.dp else 1.dp,
                        color = if (isError) colors.error else if (active) colors.primary else colors.outline,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) placeholder?.invoke()
                inner()
            }
        }
    )
}

@Composable
private fun SearchIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.minDimension * 0.1f
        drawCircle(
            color = color,
            radius = size.minDimension * 0.3f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.42f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w)
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.64f, size.height * 0.64f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.9f, size.height * 0.9f),
            strokeWidth = w
        )
    }
}

// The edit box that opens under an exam name in the memory page: a name box (with its prompt)
// and, under it, the date picker, as in the add-exam window.
@Composable
private fun ExamInlineEditor(
    hint: String,
    initialDate: String,
    body: TextStyle,
    onCancel: () -> Unit,
    onConfirm: (String, String?) -> Unit
) {
    var text by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(initialDate) }
    var dateTouched by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val hintContent: (@Composable () -> Unit)? =
        if (!focused && text.isEmpty()) {
            @Composable { Text(hint, style = body.copy(fontFamily = AppFont), color = MaterialTheme.colorScheme.onSurfaceVariant) }
        } else null
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        EditBox(
            value = text,
            onValueChange = { text = it.take(20) },
            singleLine = true,
            textStyle = body.copy(fontFamily = AppFont, fontWeight = FontWeight.Light),
            modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            placeholder = hintContent
        )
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(39.dp)
        ) {
            DialogTextButton(onClick = onCancel) { Text("لغو", style = body) }
            DialogTextButton(onClick = { onConfirm(text.trim(), if (dateTouched) date else null) }) { Text("تأیید", style = body) }
        }
    }
    if (showPicker) {
        JalaliDateDialog(
            initial = date,
            onDismiss = { showPicker = false },
            onConfirm = { picked ->
                date = picked
                dateTouched = true
                showPicker = false
                // a new name is already typed: confirming the date finishes the whole edit here
                if (text.isNotBlank()) onConfirm(text.trim(), picked)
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
                DialogTextButton(modifier = Modifier.align(Alignment.CenterHorizontally), onClick = {
                    y = today.first
                    m = today.second
                    d = today.third
                }) { Text("امروز", style = body) }
                // own button row (first = right side), same gap as the other windows
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(39.dp)
                ) {
                    DialogTextButton(onClick = onDismiss) { Text("لغو", style = body) }
                    DialogTextButton(onClick = {
                        onConfirm(String.format(Locale.US, "%04d/%02d/%02d", y, m, day))
                    }) { Text("تأیید", style = body) }
                }
            }
        },
        confirmButton = {}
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
                        DialogTextButton(onClick = { onRename(i) }) { PencilIcon(MaterialTheme.colorScheme.primary) }
                        if (sheets.size > 1) {
                            DialogTextButton(onClick = { onDelete(i) }) { TrashIcon(MaterialTheme.colorScheme.primary) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            DialogTextButton(onClick = onAdd) { Text("برگه\u0654 جدید", style = body) }
        },
        dismissButton = {
            DialogTextButton(onClick = onDismiss) { Text("بستن", style = body) }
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
                EditBox(
                    value = text,
                    onValueChange = { text = it; error = false },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = body.copy(fontFamily = AppFont, fontWeight = FontWeight.Light)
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
            DialogTextButton(onClick = {
                val v = parseKey(text)
                if (v == null) error = true else onSave(v)
            }) { Text("تأیید", style = body) }
        },
        dismissButton = {
            DialogTextButton(onClick = onDismiss) { Text("لغو", style = body) }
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
    onDelete: (Int) -> MemUndo?,
    onRestore: (MemUndo) -> Unit,
    onDeleteEntry: (Int, Int) -> Pair<Mem, Mem>?,
    onReplace: (Mem, Mem) -> Unit,
    onBuzz: () -> Unit,
    onEditInMain: (Int) -> Unit,
    onPhotosChange: (Int, (List<String>) -> List<String>) -> Unit,
    onDeleteGroup: (Pair<String, String>) -> MemUndo,
    onRenameGroup: (Pair<String, String>, String, String?) -> (() -> Unit)?,
    onDismiss: () -> Unit
) {
    val baseSize = LocalTextSize.current
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.error
    val avgColor = AccentSoft
    // only the papers of the school that is selected now
    val shown = memory.withIndex().filter { it.value.school == school }
    val allGroups = shown.map { it.value.cls to it.value.exam }.distinct()
    var query by remember { mutableStateOf("") }
    val q = searchKey(query)
    fun studentMatches(m: Mem) = q.isNotBlank() && searchKey(m.student).contains(q)
    val groups = if (query.isBlank()) allGroups
        else allGroups.filter { g ->
            searchKey(groupLabel(g)).contains(q) ||
                shown.any { it.value.cls == g.first && it.value.exam == g.second && studentMatches(it.value) }
        }
    var picked by remember { mutableStateOf<Pair<String, String>?>(if (curKey in groups) curKey else groups.lastOrNull()) }
    var confirmDelete by remember { mutableStateOf(false) }
    // "مطمئنی؟ دوباره بزن" stays for 3 seconds, then "حذف کل این آزمون" comes back
    LaunchedEffect(confirmDelete) {
        if (confirmDelete) {
            delay(3000)
            confirmDelete = false
        }
    }
    // deletions made in this window, for undo / redo; forgotten when the window closes
    val undoStack = remember { mutableStateListOf<MemStep>() }
    val redoStack = remember { mutableStateListOf<MemStep>() }
    fun record(step: MemStep) {
        redoStack.clear()
        undoStack.add(step)
    }
    fun deleteExam(g: Pair<String, String>) {
        val u = onDeleteGroup(g)
        record(MemStep(undo = { onRestore(u) }, redo = { onDeleteGroup(g) }, group = g))
    }
    fun deletePaper(idx: Int) {
        val u = onDelete(idx) ?: return
        val paper = u.items.first().second
        record(MemStep(
            undo = { onRestore(u) },
            redo = { val i = memory.indexOf(paper); if (i >= 0) onDelete(i) },
            group = paper.cls to paper.exam
        ))
    }
    fun deleteScore(idx: Int, ei: Int) {
        val (old, new) = onDeleteEntry(idx, ei) ?: return
        record(MemStep(undo = { onReplace(new, old) }, redo = { onReplace(old, new) }, group = old.cls to old.exam, after = new))
    }
    // a paper changed in another way: its removed scores can no longer be put back
    fun forgetScoreSteps(changed: (Mem) -> Boolean) {
        redoStack.clear()
        undoStack.removeAll { step -> step.after?.let(changed) == true }
    }
    // exam name tapped: its options (edit / delete) show next to it; the edit box opens under it
    var menuGroup by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editGroup by remember { mutableStateOf<Pair<String, String>?>(null) }
    var delGroup by remember { mutableStateOf<Pair<String, String>?>(null) }
    var editIdx by remember { mutableStateOf<Int?>(null) }
    // the paper whose typed scores are open under it
    var openIdx by remember { mutableStateOf<Int?>(null) }
    // height of the scrolling part while no paper is open: with a paper open it keeps this height (the rest scrolls)
    var listBaseH by remember { mutableIntStateOf(0) }
    // the pictures of a paper (opened with its eye)
    var viewIdx by remember { mutableStateOf<Int?>(null) }
    // the exam whose statistics are open (opened with "آمار" next to its name)
    var statsGroup by remember { mutableStateOf<Pair<String, String>?>(null) }
    // a typed score that was long-pressed: (paper index, score index). It turns red, then is deleted.
    var redEntry by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    LaunchedEffect(redEntry) {
        val r = redEntry
        if (r != null) {
            delay(250)
            deleteScore(r.first, r.second)
            redEntry = null
        }
    }

    // the exam being shown (falls back if its last paper was deleted)
    val sel = picked?.takeIf { it in groups } ?: groups.lastOrNull()
    val items = if (sel == null) emptyList<IndexedValue<Mem>>()
    else shown.filter { it.value.cls == sel.first && it.value.exam == sel.second }
    val scores = items.map { it.value.score }
    // papers found by the student's name (none when the search matched the exam's own name)
    val hits = if (sel == null || searchKey(groupLabel(sel)).contains(q)) emptyList<IndexedValue<Mem>>()
    else items.filter { studentMatches(it.value) }
    val textMeasurer = rememberTextMeasurer()

    // every exam: the name line "school/ class/ exam" and, under it, "(count)" followed by "(date)" if it has one
    fun groupTitle(g: Pair<String, String>, mark: Boolean): String =
        (if (mark) "✓ " else "") + groupLabel(g, school)

    fun groupInfo(g: Pair<String, String>): String {
        val n = shown.count { it.value.cls == g.first && it.value.exam == g.second }
        val dt = dateOf(g.first, g.second)
        return "(" + n.toString().toFa() + " مورد)" + if (dt.isNotEmpty()) " (" + dt.toFa() + ")" else ""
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
                val widest = allGroups.maxOfOrNull { g ->
                    listOf(groupTitle(g, true) + "  آمار", groupInfo(g)).maxOf { line ->
                        textMeasurer.measure(
                            text = withNumberFont(line),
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
                        // search box: filters the exams by name
                        if (allGroups.isNotEmpty()) {
                            SearchBox(
                                value = query,
                                onValueChange = {
                                    query = it.take(40)
                                    confirmDelete = false
                                    menuGroup = null
                                    editGroup = null
                                    delGroup = null
                                },
                                hint = "نام آزمون یا دانش‌آموز...",
                                style = body,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                            )
                        }
                        // undo / redo, at the left edge of the search box. The row always keeps its height,
                        // so nothing moves when the buttons appear.
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                            Row(
                                modifier = Modifier.fillMaxWidth().height(36.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (undoStack.isNotEmpty() || redoStack.isNotEmpty()) {
                                    fun apply(step: MemStep, action: () -> Unit, show: Pair<String, String>) {
                                        action()
                                        picked = show
                                        menuGroup = null
                                        editGroup = null
                                        delGroup = null
                                        confirmDelete = false
                                        // a removed score: its paper stays open, so the change can be seen
                                        if (step.after == null) openIdx = null
                                    }
                                    HistoryButton(redo = false, enabled = undoStack.isNotEmpty()) {
                                        val step = undoStack.removeAt(undoStack.lastIndex)
                                        apply(step, step.undo, step.group)
                                        redoStack.add(step)
                                    }
                                    HistoryButton(redo = true, enabled = redoStack.isNotEmpty()) {
                                        val step = redoStack.removeAt(redoStack.lastIndex)
                                        apply(step, step.redo, step.redoGroup)
                                        undoStack.add(step)
                                    }
                                }
                            }
                        }
                        if (sel == null) {
                            Text("آزمونی با این نام پیدا نشد.", style = body)
                        } else {
                            // only this part scrolls: the exams (and, in the list page, the saved papers)
                            Column(
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    // the list part is never smaller than this, so one score (or a few) has room for its
                                    // breakdown without the window growing; it keeps this height while a score is open
                                    .then(if (listOnly) Modifier.heightIn(min = (LocalConfiguration.current.screenHeightDp * 0.272f).dp) else Modifier)
                                    .then(
                                        if (listOnly && openIdx != null && listBaseH > 0)
                                            Modifier.height(with(LocalDensity.current) { listBaseH.toDp() })
                                        else Modifier
                                    )
                                    .onSizeChanged { if (openIdx == null) listBaseH = it.height }
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // pick the exam
                                groups.forEach { g ->
                                    val info = groupInfo(g)
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickableNoRipple {
                                                    picked = g
                                                    confirmDelete = false
                                                    delGroup = null
                                                    editGroup = null
                                                    menuGroup = if (menuGroup == g) null else g
                                                }
                                                .padding(vertical = 6.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = groupTitle(g, g == sel),
                                                    color = AccentBlue,
                                                    style = body,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "آمار",
                                                    color = AccentSoft,
                                                    style = body,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier
                                                        .clickableNoRipple { statsGroup = g; confirmDelete = false; delGroup = null }
                                                        .padding(start = 8.dp, end = 8.dp)
                                                )
                                                // tapped name: edit and delete, in front of it (an exam without a name can only be deleted)
                                                if (menuGroup == g) {
                                                    // while the edit box is open, "ویرایش" fades out (it keeps its space, so nothing moves)
                                                    val editing = editGroup == g
                                                    val editAlpha by androidx.compose.animation.core.animateFloatAsState(
                                                        targetValue = if (editing) 0f else 1f,
                                                        animationSpec = androidx.compose.animation.core.tween(250),
                                                        label = "editFade"
                                                    )
                                                    if (g.second.isNotBlank()) PencilIcon(
                                                        MaterialTheme.colorScheme.primary,
                                                        modifier = Modifier
                                                            .alpha(editAlpha)
                                                            .clickableNoRipple { if (!editing) { editGroup = g; delGroup = null } }
                                                            .padding(end = 8.dp)
                                                    )
                                                    val delTap = Modifier
                                                    .clickableNoRipple {
                                                                if (delGroup == g) {
                                                                    deleteExam(g)
                                                                    delGroup = null
                                                                    menuGroup = null
                                                                    editGroup = null
                                                                } else {
                                                                    delGroup = g
                                                                }
                                                            }
                                                if (delGroup == g) Text("مطمئنی؟", color = accent, style = body, maxLines = 1, softWrap = false, modifier = delTap)
                                                else TrashIcon(accent, delTap)
                                                }
                                            }
                                            // the count (and the date) is always under the exam name, shown in full
                                            Text(
                                                text = info,
                                                style = body,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        // like the add-exam window: the name box, and the date picker under it
                                        if (editGroup == g) {
                                            ExamInlineEditor(
                                                hint = if (g.second.isBlank()) "نام آزمون را وارد کنید..." else "نام جدید را وارد کنید...",
                                                initialDate = dateOf(g.first, g.second),
                                                body = body,
                                                onCancel = { editGroup = null },
                                                onConfirm = { name, newDate ->
                                                    if (name.isBlank() && g.second.isBlank()) {
                                                        // an exam without a name: a date needs a name to belong to
                                                        if (newDate != null) appToast(context, "ابتدا نام آزمون را وارد کنید...") else editGroup = null
                                                    } else {
                                                        val undoEdit = onRenameGroup(g, name, newDate)
                                                        if (undoEdit != null) record(MemStep(
                                                            undo = undoEdit,
                                                            redo = { onRenameGroup(g, name, newDate) },
                                                            group = g,
                                                            redoGroup = g.first to name.ifBlank { g.second }
                                                        ))
                                                        if (name.isNotBlank()) picked = g.first to name
                                                        editGroup = null
                                                        menuGroup = null
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }

                                // found by student name, on the average page: the student's scores in this exam
                                if (!listOnly) hits.forEach { iv ->
                                    Text("${iv.value.student}: ${fmtTotal(iv.value.score)}", style = body)
                                }

                                if (listOnly) items.withIndex().filter { hits.isEmpty() || it.value in hits }.forEach { (k, iv) ->
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            // tap a score: its typed scores open (or close) under it
                                            Row(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickableNoRipple { openIdx = if (openIdx == iv.index) null else iv.index },
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${(k + 1).toString().toFa()}. ${fmtTotal(iv.value.score)}" +
                                                        // how many scores were added up (nothing for papers saved before this was stored)
                                                        if (iv.value.entries.isEmpty()) "" else " (${iv.value.entries.size.toString().toFa()} مورد)",
                                                    style = body,
                                                    modifier = Modifier.padding(vertical = 6.dp)
                                                )
                                                // the pictures of this paper: tap the eye to open them
                                                if (iv.value.photos.isNotEmpty()) {
                                                    val eyeSize = with(LocalDensity.current) { (LocalTextSize.current * 1.1f).sp.toDp() }
                                                    EyeIcon(
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier
                                                            .clickableNoRipple { viewIdx = iv.index }
                                                            .padding(end = 8.dp, top = 6.dp, bottom = 6.dp)
                                                            .size(eyeSize)
                                                    )
                                                }
                                            }
                                            // same spacing as "edit" and "delete" of the exams above, so the words line up in columns
                                            PencilIcon(
                                                MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .clickableNoRipple { editIdx = iv.index }
                                                    .padding(end = 8.dp, top = 8.dp, bottom = 8.dp)
                                            )
                                            TrashIcon(
                                                MaterialTheme.colorScheme.primary,
                                                modifier = Modifier
                                                    .clickableNoRipple {
                                                        openIdx = null
                                                        redEntry = null
                                                        deletePaper(iv.index)
                                                    }
                                                    .padding(end = 8.dp, top = 8.dp, bottom = 8.dp)
                                            )
                                        }
                                        if (openIdx != iv.index && iv in hits) Text(iv.value.student, style = body)
                                        if (openIdx == iv.index) {
                                            // the student's name sits between the score and its typed scores
                                            if (iv.value.student.isNotBlank()) {
                                                Text(
                                                    text = iv.value.student,
                                                    style = body,
                                                    modifier = Modifier.padding(bottom = 6.dp)
                                                )
                                            }
                                            if (iv.value.entries.isEmpty()) {
                                                Text(
                                                    text = "نمره‌های این برگه ذخیره نشده.",
                                                    style = body,
                                                    modifier = Modifier.padding(bottom = 6.dp)
                                                )
                                            } else {
                                                // the typed scores, like the main screen, on one line that scrolls sideways
                                                Box(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                                    ScoreChipsLine(
                                                        entries = iv.value.entries,
                                                        redIdx = redEntry?.takeIf { it.first == iv.index }?.second,
                                                        onLongPressScore = { ei ->
                                                            if (redEntry == null) {
                                                                if (iv.value.entries.size <= 1) {
                                                                    appToast(context, "برای پاک کردن این برگه، دکمه\u0654 سطل زباله رو بزن")
                                                                } else {
                                                                    onBuzz()
                                                                    redEntry = iv.index to ei
                                                                }
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // fixed (does not scroll): always visible under the list
                            if (listOnly) DialogTextButton(onClick = {
                                if (confirmDelete) {
                                    deleteExam(sel)
                                    confirmDelete = false
                                } else {
                                    confirmDelete = true
                                }
                            }) {
                                if (confirmDelete) Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("مطمئنی؟ دوباره بزن", color = accent, style = body)
                                    CountdownRing(color = accent, millis = 3000, modifier = Modifier.padding(start = 8.dp))
                                } else Text("حذف کل این آزمون", color = accent, style = body)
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
                            DialogTextButton(onClick = onDismiss) { Text("بستن", style = body) }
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
                // only papers whose typed scores were saved can be edited on the main screen
                onEditInMain = if (current.entries.isNotEmpty()) ({
                    editIdx = null
                    onEditInMain(idx)
                }) else null,
                onConfirm = { v ->
                    val before = memory.getOrNull(idx)
                    forgetScoreSteps { it == before }
                    onEdit(idx, v)
                    editIdx = null
                }
            )
        }
    }

    statsGroup?.let { g ->
        val examScores = shown.filter { it.value.cls == g.first && it.value.exam == g.second }.map { it.value.score }
        if (examScores.isNotEmpty()) {
            StatsDialog(title = groupLabel(g, school), scores = examScores, onDismiss = { statsGroup = null })
        }
    }

    viewIdx?.let { idx ->
        val shownPhotos = memory.getOrNull(idx)?.photos
        if (shownPhotos != null) {
            PhotosDialog(
                names = shownPhotos,
                onRemove = { n -> val before = memory.getOrNull(idx); forgetScoreSteps { it == before }; onPhotosChange(idx) { l -> l - n } },
                onRestore = { i, n -> val before = memory.getOrNull(idx); forgetScoreSteps { it == before }; onPhotosChange(idx) { l -> l.toMutableList().also { x -> x.add(i.coerceIn(0, x.size), n) } } },
                onDismiss = { viewIdx = null }
            )
        }
    }
}

// Statistics of one exam. Pass mark: 10 (scores are hundredths).
@Composable
private fun StatsDialog(title: String, scores: List<Int>, onDismiss: () -> Unit) {
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)
    val passed = scores.count { it >= 1000 }

    AppDialog(
        modifier = Modifier.fillMaxWidth(0.94f),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = null,
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(title, color = AccentBlue, style = body)
                    Text("تعداد برگه‌ها: ${scores.size.toString().toFa()}", style = body)
                    Text("میانگین: ${fmtAvg(scores.sum(), scores.size)}", color = AccentSoft, style = body)
                    Text("بالاترین: ${fmtTotal(scores.maxOf { it })}", style = body)
                    Text("پایین‌ترین: ${fmtTotal(scores.minOf { it })}", style = body)
                    Text("قبول: ${passed.toString().toFa()}", style = body)
                    Text("مردود: ${(scores.size - passed).toString().toFa()}", style = body)
                    BarChart(scores = scores, avg = scores.sum().toDouble() / scores.size, lineColor = OverRedDark)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    DialogTextButton(onClick = onDismiss) { Text("بستن", style = body) }
                }
            }
        },
        confirmButton = {}
    )
}

// A round ring that starts full and empties over "millis": the time left to confirm.
// Driven by the frame clock, so it still moves when animations are turned off on the phone.
@Composable
private fun CountdownRing(color: Color, millis: Int, modifier: Modifier = Modifier) {
    var progress by remember { mutableStateOf(1f) }
    LaunchedEffect(Unit) {
        val start = androidx.compose.runtime.withFrameMillis { it }
        while (progress > 0f) {
            val now = androidx.compose.runtime.withFrameMillis { it }
            progress = (1f - (now - start).toFloat() / millis).coerceAtLeast(0f)
        }
    }
    val size = with(LocalDensity.current) { LocalTextSize.current.sp.toDp() }
    Canvas(modifier = modifier.size(size)) {
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = this.size.width * 0.08f)
        drawCircle(color.copy(alpha = 0.25f), radius = (this.size.width - stroke.width) / 2, style = stroke)
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360f * progress,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(stroke.width / 2, stroke.width / 2),
            size = androidx.compose.ui.geometry.Size(this.size.width - stroke.width, this.size.height - stroke.width),
            style = stroke
        )
    }
}

// A grey pill with a curved arrow: left = undo, right (mirrored) = redo.
@Composable
private fun HistoryButton(redo: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val color = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .size(width = 48.dp, height = 36.dp)
            .alpha(if (enabled) 1f else 0.35f)
            .background(ButtonFill, androidx.compose.foundation.shape.RoundedCornerShape(50))
            .clickableNoRipple { if (enabled) onClick() },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val w = size.width
            val h = size.height
            fun x(f: Float) = if (redo) w * (1f - f) else w * f
            val arrow = Path().apply {
                // arrow head
                moveTo(x(0.38f), h * 0.14f)
                lineTo(x(0.14f), h * 0.38f)
                lineTo(x(0.38f), h * 0.62f)
                // shaft and the turn back
                moveTo(x(0.14f), h * 0.38f)
                lineTo(x(0.62f), h * 0.38f)
                cubicTo(x(0.95f), h * 0.38f, x(0.95f), h * 0.84f, x(0.62f), h * 0.84f)
                lineTo(x(0.45f), h * 0.84f)
            }
            drawPath(arrow, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.1f))
        }
    }
}

@Composable
private fun ScoreDialog(initial: Int, onDismiss: () -> Unit, onConfirm: (Int) -> Unit, onEditInMain: (() -> Unit)? = null) {
    var text by remember { mutableStateOf(plainTotal(initial)) }
    var error by remember { mutableStateOf(false) }
    val body = TextStyle(fontFamily = AppFont, fontSize = LocalTextSize.current.sp, fontWeight = FontWeight.Bold)

    AppDialog(
        onDismissRequest = onDismiss,
        title = { Text("ویرایش نمره", style = body) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EditBox(
                    value = text,
                    onValueChange = { text = it; error = false },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = error,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = body.copy(fontFamily = AppFont, fontWeight = FontWeight.Light)
                )
                if (error) {
                    Text("عددی بین ۰ و ۱۰۰۰ وارد کن", color = MaterialTheme.colorScheme.error, style = body)
                }
                // opens the typed scores of this paper on the main screen, to edit them there
                if (onEditInMain != null) {
                    Text(
                        text = "ویرایش در صفحه\u0654 اصلی",
                        color = MaterialTheme.colorScheme.primary,
                        style = body,
                        modifier = Modifier
                            .clickableNoRipple { onEditInMain() }
                            .padding(vertical = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            DialogTextButton(onClick = {
                val v = parseScore(text)
                if (v == null) error = true else onConfirm(v)
            }) { Text("تأیید", style = body) }
        },
        dismissButton = {
            DialogTextButton(onClick = onDismiss) { Text("لغو", style = body) }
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

// One student's scores in every exam of the current class, oldest first (right to left in the chart).
@Composable
private fun ProgressDialog(
    papers: List<Mem>,
    dates: Map<Triple<String, String, String>, String>,
    onDismiss: () -> Unit,
    onExams: () -> Unit
) {
    var student by remember { mutableStateOf<String?>(null) }
    AppDialog(
        onDismissRequest = { if (student != null) student = null else onDismiss() },
        confirmButton = {
            DialogTextButton(onClick = { if (student != null) student = null else onDismiss() }) {
                Text(if (student != null) "بازگشت" else "بستن")
            }
        },
        dismissButton = { DialogTextButton(onClick = onExams) { Text("آزمون‌ها و آمار") } },
        title = { Text(student ?: "پیشرفت", modifier = Modifier.fillMaxWidth()) },
        text = {
            val style = TextStyle(fontSize = LocalTextSize.current.sp)
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val name = student
                if (name == null) {
                    val names = papers.map { it.student }.filter { it.isNotBlank() }.distinct().sortedBy { searchKey(it) }
                    if (papers.isNotEmpty()) {
                        Text("میانگین کلاس: ${fmtAvg(papers.sumOf { it.score }, papers.size)}", Modifier.fillMaxWidth(), style = style)
                    }
                    if (names.isEmpty()) {
                        Text("برای این کلاس هنوز نمره‌ای با نام دانش‌آموز ذخیره نشده.", Modifier.fillMaxWidth(), style = style)
                    }
                    names.forEach { n ->
                        Text(n, Modifier.fillMaxWidth().clickable { student = n }.padding(vertical = 8.dp), style = style)
                    }
                } else {
                    val mine = papers.filter { it.student == name }.sortedBy { p ->
                        parseJalali(dates[Triple(p.school, p.cls, p.exam)] ?: "")
                            ?.let { it.first * 10000 + it.second * 100 + it.third } ?: Int.MAX_VALUE
                    }
                    if (mine.size > 1) {
                        val color = AccentGreen
                        val top = maxOf(2000, mine.maxOf { it.score }).toFloat()
                        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp).padding(8.dp)) {
                            val pts = mine.mapIndexed { i, p ->
                                Offset(size.width * (1f - i.toFloat() / (mine.size - 1)), size.height * (1f - p.score / top))
                            }
                            pts.zipWithNext().forEach { (a, b) -> drawLine(color, a, b, strokeWidth = 3.dp.toPx()) }
                            pts.forEach { drawCircle(color, 5.dp.toPx(), it) }
                        }
                    }
                    mine.forEach { p ->
                        val exam = papers.filter { it.exam == p.exam }
                        val sum = exam.sumOf { it.score }
                        val diff = p.score * exam.size - sum
                        val compare = if (diff == 0) "برابر میانگین"
                            else fmtAvg(kotlin.math.abs(diff), exam.size) + if (diff > 0) " بالاتر از میانگین" else " پایین‌تر از میانگین"
                        val date = dayMonthFa(dates[Triple(p.school, p.cls, p.exam)] ?: "")
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text("${p.exam.ifBlank { "بدون نام" }}: ${fmtTotal(p.score)}", Modifier.fillMaxWidth(), style = style)
                            Text(listOf(date, compare).filter { it.isNotBlank() }.joinToString("، "), Modifier.fillMaxWidth(), style = style.copy(color = Color.Gray))
                        }
                    }
                }
            }
        }
    )
}

// pencil = edit, trash can = delete (about the height of one line of text)
@Composable
private fun PencilIcon(color: Color, modifier: Modifier = Modifier) {
    val side = with(LocalDensity.current) { (LocalTextSize.current * 1.15f).sp.toDp() }
    Canvas(modifier = modifier.size(side)) {
        val u = size.width / 24f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), 1.8f * u, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        line(4f, 20f, 5f, 15f); line(5f, 15f, 16f, 4f); line(16f, 4f, 20f, 8f)
        line(20f, 8f, 9f, 19f); line(9f, 19f, 4f, 20f); line(13.5f, 6.5f, 17.5f, 10.5f)
    }
}

@Composable
private fun TrashIcon(color: Color, modifier: Modifier = Modifier) {
    val side = with(LocalDensity.current) { (LocalTextSize.current * 1.15f).sp.toDp() }
    Canvas(modifier = modifier.size(side)) {
        val u = size.width / 24f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, Offset(x1 * u, y1 * u), Offset(x2 * u, y2 * u), 1.8f * u, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        line(4f, 6f, 20f, 6f); line(9f, 6f, 9f, 3.5f); line(9f, 3.5f, 15f, 3.5f); line(15f, 3.5f, 15f, 6f)
        line(6f, 6f, 7f, 21f); line(7f, 21f, 17f, 21f); line(17f, 21f, 18f, 6f)
        line(10f, 10f, 10f, 17f); line(14f, 10f, 14f, 17f)
    }
}
