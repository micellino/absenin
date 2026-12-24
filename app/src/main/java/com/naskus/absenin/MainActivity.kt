package com.naskus.absenin

import android.Manifest; import android.content.Intent; import android.content.SharedPreferences; import android.content.pm.PackageManager; import android.net.Uri
import android.app.KeyguardManager; import android.content.Context; import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.Bitmap; import android.graphics.BitmapFactory; import android.os.Build; import android.os.Bundle; import android.widget.Toast
import androidx.activity.ComponentActivity; import androidx.activity.SystemBarStyle; import androidx.activity.compose.BackHandler; import androidx.activity.compose.setContent; import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas; import androidx.compose.foundation.Image; import androidx.compose.foundation.background; import androidx.compose.foundation.clickable; import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn; import androidx.compose.foundation.lazy.items; import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape; import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions; import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.*; import androidx.compose.material.icons.outlined.*; import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*; import androidx.compose.material3.pulltorefresh.*; import androidx.compose.runtime.*; import androidx.compose.runtime.saveable.*
import androidx.compose.ui.Alignment; import androidx.compose.ui.Modifier; import androidx.compose.ui.draw.clip; import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*; import androidx.compose.ui.graphics.drawscope.Stroke; import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale; import androidx.compose.ui.platform.LocalClipboardManager; import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString; import androidx.compose.ui.text.font.FontStyle; import androidx.compose.ui.text.font.FontWeight; import androidx.compose.ui.text.input.*; import androidx.compose.ui.text.style.*; import androidx.compose.ui.unit.*; import androidx.compose.ui.zIndex
import androidx.lifecycle.lifecycleScope; import kotlinx.coroutines.*; import org.json.*; import java.io.*; import java.net.*; import java.nio.charset.StandardCharsets; import java.text.*; import java.util.*; import java.util.concurrent.atomic.AtomicReference

private object OledPalette {
    val LightBg = Color(0xFFF2F3F5); val LightCard = Color(0xFFE8EAEE); val LightChip = Color(0xFFDCE0E7); val LightActiveTab = Color(0xFFD2DAE6); val LightInk = Color(0xFF262930); val LightSub = Color(0xFF5A606B); val LightDivider = Color(0xFFD4D8DF)
    val DarkBg = Color(0xFF000000); val DarkDimBg = Color(0xFF090A0C); val DarkCard = Color(0xFF14161A); val DarkElevated = Color(0xFF1A1D23); val DarkChip = Color(0xFF1F232A); val DarkActiveTab = Color(0xFF242A34); val DarkInk = Color(0xFFCFD3DC); val DarkSub = Color(0xFF8A919E); val DarkDivider = Color(0xFF1E2229)
    val SlateBlueTextLight = Color(0xFF3E5F8A); val SlateBlueTextDark = Color(0xFF93AECB); val SageGreenTextLight = Color(0xFF3B6E52); val SageGreenTextDark = Color(0xFF92BFA5)
    val CoralTextLight = Color(0xFF96524B); val CoralTextDark = Color(0xFFD69A93); val AmberTextLight = Color(0xFF8C6234); val AmberTextDark = Color(0xFFCBA374); val WarmGrayTextLight = Color(0xFF5E636E); val WarmGrayTextDark = Color(0xFF9AA0AC)
}

private fun soften(c: Color, t: Color, a: Float) = lerp(c, t, a.coerceIn(0f, 1f))
@Composable private fun rememberSoftScheme(dark: Boolean): ColorScheme {
    val ctx = LocalContext.current
    val base = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) (if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)) else (if (dark) darkColorScheme() else lightColorScheme())
    val anchor = if (dark) OledPalette.DarkInk else OledPalette.LightInk
    val p = soften(base.primary, anchor, if (dark) 0.28f else 0.34f); val s = soften(base.secondary, anchor, if (dark) 0.32f else 0.36f)
    return if (dark) base.copy(primary = p, secondary = s, background = OledPalette.DarkBg, surface = OledPalette.DarkDimBg, onSurface = OledPalette.DarkInk, onSurfaceVariant = OledPalette.DarkSub, surfaceContainerLowest = OledPalette.DarkBg, surfaceContainerLow = OledPalette.DarkCard, surfaceContainer = OledPalette.DarkCard, surfaceContainerHigh = OledPalette.DarkChip, secondaryContainer = OledPalette.DarkElevated)
    else base.copy(primary = p, secondary = s, background = OledPalette.LightBg, surface = OledPalette.LightBg, onSurface = OledPalette.LightInk, onSurfaceVariant = OledPalette.LightSub, surfaceContainerLowest = OledPalette.LightCard, surfaceContainerLow = OledPalette.LightCard, surfaceContainer = OledPalette.LightCard, surfaceContainerHigh = OledPalette.LightChip, secondaryContainer = OledPalette.LightActiveTab)
}

private val BarDark = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT); private val BarLight = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
private val S16 = RoundedCornerShape(16.dp); private val S14 = RoundedCornerShape(14.dp); private val S12 = RoundedCornerShape(12.dp); private val S10 = RoundedCornerShape(10.dp); private val SBadge = RoundedCornerShape(8.dp); private val SPill = RoundedCornerShape(50); private val SNavTop = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
private val LId = Locale("id", "ID"); private val FDate = SimpleDateFormat("dd-MM-yyyy", Locale.US); private val FDay = SimpleDateFormat("EEEE", LId); private val FRup = NumberFormat.getInstance(LId)
private val DayOrd = mapOf("SENIN" to 1, "SELASA" to 2, "RABU" to 3, "KAMIS" to 4, "JUMAT" to 5, "SABTU" to 6, "MINGGU" to 7)
private val Days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
private val DayShort = mapOf("Senin" to "Sen", "Selasa" to "Sel", "Rabu" to "Rab", "Kamis" to "Kam", "Jumat" to "Jum", "Sabtu" to "Sab", "Minggu" to "Min")
private val MonthMap = mapOf("januari" to 1, "january" to 1, "februari" to 2, "february" to 2, "maret" to 3, "march" to 3, "april" to 4, "mei" to 5, "may" to 5, "juni" to 6, "june" to 6, "juli" to 7, "july" to 7, "agustus" to 8, "august" to 8, "september" to 9, "oktober" to 10, "october" to 10, "november" to 11, "desember" to 12, "december" to 12)
private val FotoCache: MutableMap<String, Bitmap> = Collections.synchronizedMap(object : LinkedHashMap<String, Bitmap>(24, 0.75f, true) { override fun removeEldestEntry(e: MutableMap.MutableEntry<String, Bitmap>?) = size > 24 })

@Synchronized private fun fTodayKey() = FDate.format(Date())
@Synchronized private fun fTodayName() = FDay.format(Date()).uppercase(LId)
@Synchronized private fun fRp(v: Double) = "Rp ${FRup.format(Math.round(v))}"
private fun jOpt(o: JSONObject?, k: String): String = o?.takeIf { !it.isNull(k) }?.opt(k)?.takeIf { it != JSONObject.NULL }?.toString()?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", true) } ?: ""
private fun jDash(o: JSONObject?, k: String) = jOpt(o, k).ifEmpty { "-" }
private fun cleanNakh(raw: String): String { val v = raw.trim(); if (v.isEmpty() || v.equals("null", true)) return "-"; return if (v.replace(Regex("\\s+"), "") in listOf("-|-", "--")) "-" else v }
private fun hasNum(raw: String) = raw.trim().takeIf { it.isNotEmpty() && it != "-" && !it.equals("null", true) }?.replace(',', '.')?.toDoubleOrNull() != null
private fun jDouble(o: JSONObject?, k: String): Double? = o?.takeIf { !it.isNull(k) }?.opt(k)?.takeIf { it != JSONObject.NULL }?.let { if (it is Number) it.toDouble() else it.toString().trim().replace(',', '.').toDoubleOrNull() }
private fun jInt(o: JSONObject?, k: String, def: Int = 0): Int = o?.takeIf { !it.isNull(k) }?.opt(k)?.takeIf { it != JSONObject.NULL }?.let { if (it is Number) it.toInt() else it.toString().trim().toIntOrNull() } ?: def
private fun examKey(s: String): Long { if (s == "-" || s.isBlank()) return Long.MAX_VALUE; val p = s.substringAfter(',').trim().lowercase(Locale.US).split(Regex("\\s+")); if (p.size < 3) return Long.MAX_VALUE - 1; val d = p[0].toIntOrNull() ?: return Long.MAX_VALUE - 1; val m = MonthMap[p[1]] ?: return Long.MAX_VALUE - 1; val y = p[2].toIntOrNull() ?: return Long.MAX_VALUE - 1; return y * 10000L + m * 100L + d }
private fun fmtTime(d: String, s: String): String { val cd = d.trim(); val cs = s.trim(); val noS = cs.isEmpty() || cs == "-" || cs.equals("jadwal belum ditentukan", true); return if (noS) cd.takeIf { it.isNotEmpty() && it != "-" } ?: "Jadwal fleksibel" else if (cd.isNotEmpty() && cd != "-") "$cd | $cs" else cs }
private fun extractStartMinutes(timeStr: String): Int {
    val match = Regex("""(\d{1,2})[:.](\d{2})""").find(timeStr) ?: return 9999
    return (match.groupValues[1].toIntOrNull() ?: 0) * 60 + (match.groupValues[2].toIntOrNull() ?: 0)
}
private fun extractTimeRange(timeStr: String): Pair<Int, Int> {
    val matches = Regex("""(\d{1,2})[:.](\d{2})""").findAll(timeStr).toList()
    if (matches.size >= 2) {
        val start = (matches[0].groupValues[1].toIntOrNull() ?: 0) * 60 + (matches[0].groupValues[2].toIntOrNull() ?: 0)
        val end = (matches[1].groupValues[1].toIntOrNull() ?: 0) * 60 + (matches[1].groupValues[2].toIntOrNull() ?: 0)
        return start to end
    } else if (matches.size == 1) {
        val start = (matches[0].groupValues[1].toIntOrNull() ?: 0) * 60 + (matches[0].groupValues[2].toIntOrNull() ?: 0)
        return start to (start + 120)
    }
    return 9999 to 9999
}
private fun getDynamicPriority(item: PItem): Int {
    if (!item.today) return 2
    val cal = Calendar.getInstance()
    val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val (start, end) = extractTimeRange(item.time)
    return when {
        nowMin in start..end -> 0
        nowMin < start -> 1
        else -> 2
    }
}
private fun tipeTone(tipe: String): ToneKind = when {
    tipe.contains("Teori-Praktek", true) || tipe.contains("Teori/Praktek", true) || tipe.contains("Teori & Praktek", true) -> ToneKind.WARN
    tipe.contains("Praktek", true) || tipe.contains("Praktikum", true) -> ToneKind.ACCENT
    tipe.contains("Teori", true) -> ToneKind.NEUTRAL
    else -> ToneKind.NEUTRAL
}
private fun normFoto(raw: String, nim: String): String { val u = raw.trim(); if (u.isNotEmpty()) return when { u.startsWith("http://", true) || u.startsWith("https://", true) -> u; u.startsWith("//") -> "https:$u"; else -> "https://mahasiswa.dinus.ac.id/${u.trimStart('/')}" }; val p = nim.split(".").filter { it.isNotBlank() }; return if (p.size >= 3) "https://mahasiswa.dinus.ac.id/images/foto/${p[0].uppercase(Locale.US).first()}/${p[0].uppercase(Locale.US)}${p[1]}/${p[2]}/$nim.jpg" else "" }
private fun fetchBmp(nim: String, url: String): Bitmap? {
    val cleanNim = nim.trim()
    if (cleanNim.isNotEmpty() && FotoCache.containsKey(cleanNim)) return FotoCache[cleanNim]
    if (url.isBlank()) return null
    val c = (URL(url).openConnection() as HttpURLConnection).apply { connectTimeout = 5000; readTimeout = 7000; setRequestProperty("Referer", "https://mhs.dinus.ac.id/"); setRequestProperty("User-Agent", "Mozilla/5.0") }
    return try {
        if (c.responseCode !in 200..299) null
        else c.inputStream.use { BitmapFactory.decodeStream(it) }?.also {
            if (cleanNim.isNotEmpty()) FotoCache[cleanNim] = it
            FotoCache[url] = it
        }
    } catch (_: Exception) {
        null
    } finally {
        c.disconnect()
    }
}

private enum class ToneKind { ACCENT, OK, WARN, INFO, NEUTRAL }
@Composable private fun toneColors(k: ToneKind, dark: Boolean): Pair<Color, Color> {
    val s = MaterialTheme.colorScheme
    return when (k) {
        ToneKind.ACCENT -> (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) s.primary else if (dark) OledPalette.SlateBlueTextDark else OledPalette.SlateBlueTextLight).let { it to it.copy(alpha = if (dark) 0.16f else 0.13f) }
        ToneKind.OK -> (if (dark) OledPalette.SageGreenTextDark else OledPalette.SageGreenTextLight).let { fg -> val bg = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) s.secondaryContainer else fg.copy(alpha = 0.15f); fg to soften(bg, fg, if (dark) 0.25f else 0.18f).copy(alpha = if (dark) 0.34f else 0.22f) }
        ToneKind.WARN -> (if (dark) OledPalette.CoralTextDark else OledPalette.CoralTextLight).let { it to it.copy(alpha = if (dark) 0.16f else 0.13f) }
        ToneKind.INFO -> (if (dark) OledPalette.AmberTextDark else OledPalette.AmberTextLight).let { it to it.copy(alpha = if (dark) 0.16f else 0.13f) }
        ToneKind.NEUTRAL -> (if (dark) OledPalette.WarmGrayTextDark else OledPalette.WarmGrayTextLight).let { it to it.copy(alpha = if (dark) 0.16f else 0.13f) }
    }
}

@Immutable private data class SavedAcc(val nim: String, val password: String, val label: String = "")
@Immutable private data class PItem(val id: String, val nmmk: String, val kdmk: String, val klpk: String, val sks: String, val hari: String, val time: String, val room: String, val bLbl: String, val tone: ToneKind, val today: Boolean)
@Immutable private data class PresItem(val id: String, val ep: String, val postEp: String, val nmmk: String, val kdmk: String, val klpk: String, val sks: String, val sesi: String, val room: String, val idMaster: String, val kdds: String, val attended: Boolean, val open: Boolean, val statusLbl: String, val tone: ToneKind)
@Immutable private data class KItem(val id: String, val nmmk: String, val kdmk: String, val klpk: String, val sks: Int, val tipe: String, val hadirPct: Double?, val st: String)
@Immutable private data class VItem(val id: String, val bank: String, val va: String, val an: String)
@Immutable private data class BItem(val id: String, val tgl: String, val ket: String)
@Immutable private data class TState(val ta: String, val st: String, val tot: String, val byr: String, val sisa: String, val lunas: Boolean)
@Immutable private data class PrState(val nama: String, val nim: String, val ini: String, val kls: String, val st: String, val isBayar: Boolean, val jenisKelamin: String, val marital: String, val wargaNegara: String, val email: String, val emailLain: String, val hp: String, val dsn: String, val nppDsn: String, val emailDsn: String, val wa: String, val agama: String, val golDarah: String, val statusFoto: String, val ttl: String, val tglLahir: String, val alamatAsal: String, val kodeposAsal: String, val alamatSmg: String, val alamatOrtu: String, val kec: String, val nisn: String, val nik: String, val ayah: String, val ibu: String, val wali: String, val foto: String)
@Immutable private data class StudyRem(val label: String, val th: Int, val bl: Int, val hr: Int, val valid: Boolean)
@Immutable private data class GrafikPoint(val label: String, val ips: Double)
@Immutable private data class KhsCourse(val nmmk: String, val kdmk: String, val klpk: String, val sks: String, val dosen: String, val tugas: String, val uts: String, val uas: String, val nakh: String)
@Immutable private data class KhsState(val ta: String, val ips: String, val maxSks: String, val isBayar: Boolean, val grafik: List<GrafikPoint>, val items: List<KhsCourse>)
@Immutable private data class ExamItem(val id: String, val nmmk: String, val kdmk: String, val klpk: String, val sks: String, val ruang: String, val kursi: String, val teoriTgl: String, val teoriJam: String, val prakTgl: String, val prakJam: String, val hadirPct: Double?, val allowUji: Boolean)
@Immutable private data class ExamGroup(val statusBayar: String, val isBayar: Boolean, val isKrsVerified: Boolean, val quizTerisi: Boolean, val listedQuiz: Boolean, val items: List<ExamItem>)
@Immutable private data class Snap(val day: String = "", val pr: PrState? = null, val study: StudyRem = StudyRem("Sisa Masa Studi Ideal", 0, 0, 0, false), val all: List<PItem> = emptyList(), val tdy: List<PItem> = emptyList(), val pres: List<PresItem> = emptyList(), val krs: List<KItem> = emptyList(), val kl: List<KItem> = emptyList(), val tg: TState? = null, val va: List<VItem> = emptyList(), val bm: List<BItem> = emptyList(), val khs: KhsState? = null, val uts: ExamGroup? = null, val uas: ExamGroup? = null)

class MainActivity : ComponentActivity() {
    private lateinit var pf: SharedPreferences; private val con = AtomicReference<HttpURLConnection?>(null)
    private val nimS = mutableStateOf(""); private val pwS = mutableStateOf(""); private val remS = mutableStateOf(false); private val logS = mutableStateOf(false); private val formS = mutableStateOf(true)
    private val botS = mutableStateOf(true); private val drkS = mutableStateOf(true); private val stTxt = mutableStateOf("Berhenti"); private val stBdg = mutableStateOf("OFFLINE"); private val stTone = mutableStateOf(ToneKind.NEUTRAL)
    private val rtS = mutableStateOf("beranda"); private val enLog = mutableStateOf(true); private val refreshing = mutableStateOf(false); private val busyItemId = mutableStateOf<String?>(null)
    private val snp = mutableStateOf(Snap(day = fTodayName())); private val accListS = mutableStateOf<List<SavedAcc>>(emptyList())
    private var secondaryRefreshJob: Job? = null
    private val isProfileUnlocked = mutableStateOf(false)
    private val profileAuthLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            isProfileUnlocked.value = true
        } else {
            Toast.makeText(this, "Autentikasi dibatalkan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun promptProfileAuth() {
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val intent = km.createConfirmDeviceCredentialIntent("Keamanan Profil", "Gunakan kunci perangkat atau biometrik untuk membuka Profil")
        if (intent != null) {
            profileAuthLauncher.launch(intent)
        } else {
            isProfileUnlocked.value = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pf = getSharedPreferences("botsiadin_prefs", MODE_PRIVATE)
        if (pf.contains("cache_info_json")) pf.edit().remove("cache_info_json").apply()
        val rem = pf.getBoolean("remember", false); remS.value = rem; botS.value = pf.getBoolean("auto_bot", false)
        accListS.value = loadAccounts()

        val savedNim = pf.getString("nim", "").orEmpty()
        val rawSavedPw = pf.getString("password", "").orEmpty()
        val savedPw = CryptoUtils.decrypt(rawSavedPw).ifBlank { rawSavedPw }
        val targetAcc = accListS.value.find { it.nim.equals(savedNim, true) } ?: accListS.value.firstOrNull()

        if (targetAcc != null && targetAcc.nim.isNotBlank()) {
            nimS.value = targetAcc.nim
            val usablePw = if (savedPw.isNotBlank()) savedPw else targetAcc.password
            pwS.value = usablePw

            if (usablePw.isNotBlank()) {
                remS.value = true
                logS.value = true
                formS.value = false
                val cached = loadCachedSnap(targetAcc.nim)
                if (cached != null) {
                    snp.value = cached
                } else {
                    snp.value = Snap(day = fTodayName(), pr = fallbackPr(targetAcc.nim, targetAcc.label))
                }
                setSt(if (botS.value) "Bot Berjalan" else "Siap Digunakan", if (botS.value) "RUNNING" else "ONLINE", ToneKind.OK)
            } else {
                logS.value = false
                formS.value = true
                nimS.value = targetAcc.nim
                snp.value = Snap(day = fTodayName(), pr = fallbackPr(targetAcc.nim, targetAcc.label))
                setSt("Perlu Login", "STANDBY", ToneKind.NEUTRAL)
            }
        } else if (rem && savedNim.isNotBlank() && savedPw.isNotBlank()) {
            nimS.value = savedNim
            pwS.value = savedPw
            logS.value = true
            formS.value = false
            val cached = loadCachedSnap(savedNim)
            if (cached != null) snp.value = cached
            setSt(if (botS.value) "Bot Berjalan" else "Siap Digunakan", if (botS.value) "RUNNING" else "ONLINE", ToneKind.OK)
        }

        val dark = pf.getBoolean("dark_mode", true); drkS.value = dark; applyBars(dark)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 101)
        setContent {
            val isDark = drkS.value
            SoftWallpaperTheme(isDark) {
                App(isDark, ::toggleTheme, nimS.value, { nimS.value = it }, pwS.value, { pwS.value = it }, remS.value, { remS.value = it }, logS.value, formS.value, { formS.value = !formS.value }, botS.value, ::setAutoBot, stTxt.value, stBdg.value, stTone.value, rtS.value, { dest -> if (rtS.value == "profil" && dest != "profil") isProfileUnlocked.value = false; rtS.value = dest }, snp.value, enLog.value, refreshing.value, busyItemId.value, accListS.value, isProfileUnlocked.value, ::promptProfileAuth, ::doLogin, ::doLogout, ::switchAccount, ::addOrSaveAccount, ::removeAccount, ::doRefresh, ::attendManual)
            }
        }
        if (logS.value && nimS.value.isNotBlank() && pwS.value.isNotBlank()) {
            doLogin(silentSync = true)
            startBot()
        }
        pf.registerOnSharedPreferenceChangeListener(prefListener)
    }

    private val prefListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == "auto_bot") {
            val newState = pf.getBoolean("auto_bot", false)
            botS.value = newState
            if (newState) {
                setSt("Bot Berjalan", "RUNNING", ToneKind.OK)
            } else {
                setSt("Berhenti", "STANDBY", ToneKind.NEUTRAL)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        botS.value = pf.getBoolean("auto_bot", false)
        if (logS.value && nimS.value.isNotBlank()) {
            startBot()
        }
    }

    override fun onDestroy() {
        if (::pf.isInitialized) pf.unregisterOnSharedPreferenceChangeListener(prefListener)
        super.onDestroy()
    }

    private fun toggleTheme() { val next = !drkS.value; drkS.value = next; applyBars(next); pf.edit().putBoolean("dark_mode", next).apply() }
    private fun applyBars(dark: Boolean) = enableEdgeToEdge(if (dark) BarDark else BarLight, if (dark) BarDark else BarLight)
    private fun loadRawCache(nim: String): MutableMap<String, JSONObject> {
        val n = nim.trim()
        if (n.isEmpty()) return mutableMapOf()
        return pf.getString("snap_cache_$n", null)?.let { raw ->
            runCatching {
                val r = JSONObject(raw)
                val m = mutableMapOf<String, JSONObject>()
                val ks = r.keys()
                while (ks.hasNext()) {
                    val k = ks.next()
                    r.optJSONObject(k)?.let { obj -> m[k] = obj }
                }
                m
            }.getOrNull()
        } ?: mutableMapOf()
    }
    private fun saveCachedSnap(nim: String, raw: Map<String, JSONObject>) {
        val n = nim.trim()
        if (n.isEmpty()) return
        val mergedRaw = loadRawCache(n)
        raw.forEach { (k, v) ->
            if (!v.has("error") || !mergedRaw.containsKey(k)) {
                mergedRaw[k] = v
            }
        }
        val r = JSONObject()
        mergedRaw.forEach { (k, v) -> r.put(k, v) }
        pf.edit().putString("snap_cache_$n", r.toString()).apply()
    }
    private fun loadCachedSnap(nim: String): Snap? {
        val m = loadRawCache(nim)
        if (m.isEmpty()) return null
        return parseSnap(m, nim)
    }
    private fun setAutoBot(e: Boolean) {
        pf.edit().putBoolean("auto_bot", e).apply()
        botS.value = e
        if (e) {
            setSt("Bot Berjalan", "RUNNING", ToneKind.OK)
        } else {
            setSt("Berhenti", "STANDBY", ToneKind.NEUTRAL)
        }
        if (logS.value && nimS.value.isNotBlank()) {
            startBot()
        }
    }
    private fun loadAccounts(): List<SavedAcc> = try {
        val a = JSONArray(pf.getString("accounts_json", "[]").orEmpty())
        buildList {
            for (i in 0 until a.length()) {
                a.optJSONObject(i)?.let { o ->
                    val n = jOpt(o, "nim")
                    val rawP = jOpt(o, "password")
                    val p = CryptoUtils.decrypt(rawP).ifBlank { rawP }
                    if (n.isNotEmpty()) add(SavedAcc(n, p, jOpt(o, "label")))
                }
            }
        }.distinctBy { it.nim.uppercase(Locale.US) }
    } catch (_: Exception) { emptyList() }
    private fun saveAccounts(list: List<SavedAcc>) {
        val u = list.distinctBy { it.nim.uppercase(Locale.US) }
        val a = JSONArray()
        u.forEach { acc ->
            if (acc.nim.isNotEmpty()) {
                val encPw = if (acc.password.isNotEmpty()) CryptoUtils.encrypt(acc.password) else ""
                a.put(
                    JSONObject()
                        .put("nim", acc.nim)
                        .put("password", encPw)
                        .put("label", acc.label)
                )
            }
        }
        pf.edit().putString("accounts_json", a.toString()).apply()
        accListS.value = u
    }
    private fun upsertAccount(n: String, p: String, lb: String = "") {
        val cn = n.trim()
        if (cn.isEmpty()) return
        val cur = accListS.value.toMutableList()
        val i = cur.indexOfFirst { it.nim.equals(cn, true) }
        val finalPw = p.ifBlank { if (i >= 0) cur[i].password else "" }
        val e = SavedAcc(cn, finalPw, lb.ifBlank { if (i >= 0) cur[i].label else "" })
        if (i >= 0) cur[i] = e else cur.add(e)
        saveAccounts(cur)
    }
    private fun addOrSaveAccount(n: String, p: String, lb: String) { val cn = n.trim(); if (cn.isEmpty() || p.isEmpty()) { Toast.makeText(this, "Isi NIM dan Password.", Toast.LENGTH_SHORT).show(); return }; upsertAccount(cn, p, lb); nimS.value = cn; pwS.value = p; remS.value = true; saveAcc(cn, p); Toast.makeText(this, "Akun $cn tersimpan", Toast.LENGTH_SHORT).show(); doLogin() }
    private fun switchAccount(acc: SavedAcc) {
        nimS.value = acc.nim; pwS.value = acc.password; remS.value = true; saveAcc(acc.nim, acc.password)
        logS.value = true; formS.value = false
        val cached = loadCachedSnap(acc.nim)
        if (cached != null) {
            snp.value = cached
        } else {
            snp.value = Snap(day = fTodayName(), pr = fallbackPr(acc.nim, acc.label))
        }
        doLogin()
    }
    private fun clearAllCookies() {
        runCatching {
            val cm = java.net.CookieHandler.getDefault()
            if (cm is java.net.CookieManager) {
                cm.cookieStore.removeAll()
            }
            android.webkit.CookieManager.getInstance().removeAllCookies(null)
            android.webkit.CookieManager.getInstance().flush()
        }
    }
    private fun removeAccount(nim: String) { saveAccounts(accListS.value.filterNot { it.nim.equals(nim, true) }); pf.edit().remove("snap_cache_${nim.trim()}").apply(); if (nim.trim().equals(nimS.value.trim(), true)) doLogout() else Toast.makeText(this, "Akun $nim dihapus", Toast.LENGTH_SHORT).show() }
    private fun doLogout() {
        secondaryRefreshJob?.cancel()
        clearAllCookies()
        isProfileUnlocked.value = false
        stopBot(keepPref = true); logS.value = false; formS.value = true; enLog.value = true; rtS.value = "beranda"; snp.value = Snap(day = fTodayName()); pf.edit().remove("remember").remove("nim").remove("password").apply(); nimS.value = ""; pwS.value = ""; remS.value = false; setSt("Berhenti", "OFFLINE", ToneKind.NEUTRAL); Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show()
    }
    private fun saveAcc(n: String, p: String) {
        val cn = n.trim()
        if (cn.isEmpty()) return
        val existingPw = pf.getString("password", "")?.let { CryptoUtils.decrypt(it) }.orEmpty()
        val finalPw = p.ifBlank { existingPw }
        pf.edit().apply {
            putBoolean("remember", true)
            putString("nim", cn)
            if (finalPw.isNotEmpty()) putString("password", CryptoUtils.encrypt(finalPw))
            apply()
        }
    }
    private fun setSt(t: String, b: String, tone: ToneKind) { if (stTxt.value != t) stTxt.value = t; if (stBdg.value != b) stBdg.value = b; if (stTone.value != tone) stTone.value = tone }

    private fun doLogin(silentSync: Boolean = false) {
        val n = nimS.value.trim(); val p = pwS.value
        if (n.isEmpty() || p.isEmpty()) { Toast.makeText(this, "Isi NIM dan Password.", Toast.LENGTH_SHORT).show(); return }
        saveAcc(n, p)
        if (!silentSync) { setSt("Memeriksa login...", "SYNC", ToneKind.ACCENT); enLog.value = false }
        secondaryRefreshJob?.cancel()
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val c = SiAdinClient(n, p, con)
                c.login()
                val coreInf = c.getCoreInfo()
                val coreSnap = withContext(Dispatchers.Default) { parseSnap(coreInf, n) }
                val mergedCore = mergeSnap(snp.value, coreSnap)
                saveCachedSnap(n, coreInf)
                withContext(Dispatchers.Main) {
                    upsertAccount(n, p, mergedCore.pr?.nama.orEmpty())
                    snp.value = mergedCore
                    logS.value = true; formS.value = false; enLog.value = true
                    setSt(if (botS.value) "Bot Berjalan" else "Siap Digunakan", if (botS.value) "RUNNING" else "ONLINE", ToneKind.OK)
                    startBot()
                }
                secondaryRefreshJob = launch(Dispatchers.IO) {
                    try {
                        val secInf = c.getSecondaryInfo()
                        val rawMap = loadRawCache(n)
                        secInf.forEach { (k, v) ->
                            if (!v.has("error") || !rawMap.containsKey(k)) {
                                rawMap[k] = v
                            }
                        }
                        val secSnap = withContext(Dispatchers.Default) { parseSnap(rawMap, n) }
                        val mergedSec = mergeSnap(snp.value, secSnap)
                        saveCachedSnap(n, secInf)
                        withContext(Dispatchers.Main) { snp.value = mergedSec }
                    } catch (_: Exception) {}
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    enLog.value = true
                    val cached = loadCachedSnap(n)
                    if (cached != null) {
                        snp.value = mergeSnap(snp.value, cached); logS.value = true; formS.value = false
                        setSt(if (botS.value) "Bot Berjalan" else "Offline (Cache)", if (botS.value) "RUNNING" else "OFFLINE", if (botS.value) ToneKind.OK else ToneKind.WARN)
                        if (!silentSync) Toast.makeText(this@MainActivity, "Gagal terhubung, memuat data cache.", Toast.LENGTH_SHORT).show()
                        startBot()
                    } else {
                        val savedAcc = accListS.value.find { it.nim.equals(n, true) }
                        val name = savedAcc?.label?.ifBlank { n } ?: n
                        if (snp.value.pr == null || snp.value.pr?.nim == "-") {
                            snp.value = Snap(day = fTodayName(), pr = fallbackPr(n, name))
                        }
                        logS.value = true; formS.value = false
                        setSt(if (botS.value) "Bot Berjalan" else "Offline", if (botS.value) "RUNNING" else "OFFLINE", if (botS.value) ToneKind.OK else ToneKind.WARN)
                        if (!silentSync) Toast.makeText(this@MainActivity, "Gagal terhubung ke server.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private fun doRefresh() {
        var n = nimS.value.trim()
        var p = pwS.value
        if (p.isEmpty() && n.isNotEmpty()) {
            val acc = accListS.value.find { it.nim.equals(n, true) }
            if (acc != null && acc.password.isNotEmpty()) {
                p = acc.password
                pwS.value = p
            }
        }
        if (n.isEmpty() || p.isEmpty()) {
            Toast.makeText(this, "Login akun SiAdin dulu.", Toast.LENGTH_SHORT).show()
            refreshing.value = true
            lifecycleScope.launch {
                delay(300L)
                refreshing.value = false
            }
            return
        }
        if (refreshing.value) return; refreshing.value = true
        secondaryRefreshJob?.cancel()
        lifecycleScope.launch(Dispatchers.IO) {
            val t0 = System.currentTimeMillis()
            try {
                val c = SiAdinClient(n, p, con)
                c.login()
                val coreInf = c.getCoreInfo()
                val coreSnap = withContext(Dispatchers.Default) { parseSnap(coreInf, n) }
                val mergedCore = mergeSnap(snp.value, coreSnap)
                saveCachedSnap(n, coreInf)
                val dt = System.currentTimeMillis() - t0; if (dt < 350L) delay(350L - dt)
                withContext(Dispatchers.Main) {
                    snp.value = mergedCore
                    refreshing.value = false
                }
                secondaryRefreshJob = launch(Dispatchers.IO) {
                    try {
                        val secInf = c.getSecondaryInfo()
                        val rawMap = loadRawCache(n)
                        secInf.forEach { (k, v) ->
                            if (!v.has("error") || !rawMap.containsKey(k)) {
                                rawMap[k] = v
                            }
                        }
                        val secSnap = withContext(Dispatchers.Default) { parseSnap(rawMap, n) }
                        val mergedSec = mergeSnap(snp.value, secSnap)
                        saveCachedSnap(n, secInf)
                        withContext(Dispatchers.Main) { snp.value = mergedSec }
                    } catch (_: Exception) {}
                }
            }
            catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    val cached = loadCachedSnap(n)
                    if (cached != null) {
                        snp.value = mergeSnap(snp.value, cached)
                        setSt(if (botS.value) "Bot Berjalan" else "Offline (Cache)", if (botS.value) "RUNNING" else "OFFLINE", if (botS.value) ToneKind.OK else ToneKind.WARN)
                        Toast.makeText(this@MainActivity, "Internet terputus, menggunakan data lokal.", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(this@MainActivity, "Gagal refresh: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                }
            }
            finally { withContext(Dispatchers.Main) { refreshing.value = false } }
        }
    }

    private fun attendManual(item: PresItem) {
        var n = nimS.value.trim()
        var p = pwS.value
        if (p.isEmpty() && n.isNotEmpty()) {
            val acc = accListS.value.find { it.nim.equals(n, true) }
            if (acc != null && acc.password.isNotEmpty()) {
                p = acc.password
                pwS.value = p
            }
        }
        if (n.isEmpty() || p.isEmpty()) { Toast.makeText(this, "Login akun SiAdin dulu.", Toast.LENGTH_SHORT).show(); return }
        if (busyItemId.value != null) return; busyItemId.value = item.id
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val c = SiAdinClient(n, p, con); c.login()
                val msg = c.request("POST", item.postEp, JSONObject().put("comment", "").put("id_master", item.idMaster).put("kdds", item.kdds).toString()).optString("message", "Presensi manual berhasil").ifBlank { "Presensi manual berhasil" }
                val td = fTodayKey(); val rw = if (td == pf.getString("riwayat_date", "")) pf.getStringSet("riwayat_set", emptySet())?.toMutableSet() ?: mutableSetOf() else mutableSetOf()
                rw.add("${n}_${item.idMaster}_${item.nmmk}"); pf.edit().putString("riwayat_date", td).putStringSet("riwayat_set", rw.toSet()).apply()
                withContext(Dispatchers.Main) { Toast.makeText(this@MainActivity, "${item.nmmk}: $msg", Toast.LENGTH_LONG).show() }; doRefresh()
            } catch (e: Exception) { withContext(Dispatchers.Main) { Toast.makeText(this@MainActivity, "Gagal presensi: ${e.message}", Toast.LENGTH_LONG).show() } }
            finally { withContext(Dispatchers.Main) { busyItemId.value = null } }
        }
    }

    private fun startBot() { val n = nimS.value.trim(); val p = pwS.value; if (n.isEmpty() || p.isEmpty()) { setSt("Perlu Login", "STANDBY", ToneKind.NEUTRAL); return }; saveAcc(n, p); botS.value = pf.getBoolean("auto_bot", false); if (botS.value) setSt("Bot Berjalan", "RUNNING", ToneKind.OK) else setSt("Berhenti", "STANDBY", ToneKind.NEUTRAL); val i = Intent(this, BotService::class.java); if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(i) else startService(i) }
    private fun stopBot(keepPref: Boolean = false) { botS.value = false; if (!keepPref) pf.edit().putBoolean("auto_bot", false).apply(); setSt("Berhenti", "STANDBY", ToneKind.NEUTRAL); con.getAndSet(null)?.let { c -> lifecycleScope.launch(Dispatchers.IO) { runCatching { c.disconnect() } } }; stopService(Intent(this, BotService::class.java)) }
}

private fun fallbackPr(nim: String, label: String = ""): PrState {
    val nm = label.ifBlank { nim.ifBlank { "Dinusian" } }
    val ini = nm.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "D"
    return PrState(
        nama = nm, nim = nim.ifBlank { "-" }, ini = ini, kls = "-", st = "Aktif", isBayar = true,
        jenisKelamin = "-", marital = "-", wargaNegara = "-", email = "-", emailLain = "-",
        hp = "-", dsn = "-", nppDsn = "-", emailDsn = "-", wa = "-", agama = "-",
        golDarah = "-", statusFoto = "-", ttl = "-", tglLahir = "-", alamatAsal = "-",
        kodeposAsal = "-", alamatSmg = "-", alamatOrtu = "-", kec = "-", nisn = "-",
        nik = "-", ayah = "-", ibu = "-", wali = "-", foto = ""
    )
}

private fun parseProfile(po: JSONObject?, fallbackNim: String): PrState? {
    po ?: return null
    val nim = jOpt(po, "nim").ifBlank { fallbackNim.trim().ifBlank { "-" } }
    val nama = jOpt(po, "nama").ifBlank { "Dinusian" }
    val agamaMap = mutableMapOf<Int, String>().apply { po.optJSONArray("list_agama")?.let { a -> for (i in 0 until a.length()) a.optJSONObject(i)?.let { val id = jInt(it, "id", -1); val nm = jOpt(it, "n_agama"); if (id >= 0 && nm.isNotEmpty()) put(id, nm) } } }
    return PrState(
        nama = nama, nim = nim, ini = nama.firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "D",
        kls = jDash(po, "kelas"), st = jDash(po, "akdm_stat"), isBayar = jInt(po, "is_bayar", 0) == 1,
        jenisKelamin = when (jOpt(po, "sex")) { "1" -> "Laki-laki"; "2" -> "Perempuan"; else -> "-" },
        marital = jDash(po, "marital"), wargaNegara = jDash(po, "warga_negara"), email = jDash(po, "email_mhs"),
        emailLain = listOf(jOpt(po, "email_lain"), jOpt(po, "email_lain_1")).filter { it.isNotEmpty() }.joinToString(", ").ifBlank { "-" },
        hp = jDash(po, "hp_mhs"), dsn = jDash(po, "dosen"), nppDsn = jDash(po, "npp_dosen"), emailDsn = jDash(po, "email_dosen"), wa = jDash(po, "wa_dosen"),
        agama = jOpt(po, "agama").ifBlank { agamaMap[jInt(po, "agama_num", -1)].orEmpty() }.ifBlank { "-" },
        golDarah = jDash(po, "gol_darah"), statusFoto = jDash(po, "status_foto"), ttl = jDash(po, "tmp_lahir"), tglLahir = jDash(po, "tgl_lahir"),
        alamatAsal = jDash(po, "alamat_asal"), kodeposAsal = jDash(po, "kodepos_asal"), alamatSmg = jDash(po, "alamat_smg"), alamatOrtu = jDash(po, "alamat_ortu"),
        kec = jDash(po, "nm_kecamatan"), nisn = jDash(po, "nisn"), nik = jDash(po, "nik"), ayah = jDash(po, "nm_ayah"), ibu = jDash(po, "nm_ibu_kandung"), wali = jDash(po, "nm_wali"),
        foto = normFoto(jOpt(po, "foto"), nim)
    )
}

private fun parsePresensi(m: Map<String, JSONObject>, sksByKdmk: Map<String, String>, ruangByKdmk: Map<String, String>): List<PresItem> = buildList {
    for ((ep, postEp) in SiAdinClient.KATEGORI_ENDPOINTS) {
        val ja = m[ep]?.optJSONObject("data")?.optJSONArray("jadwal") ?: continue
        for (i in 0 until ja.length()) {
            val o = ja.optJSONObject(i) ?: continue; val nm = jDash(o, "nmmk").let { if (it == "-") "Matkul" else it }; val kd = jDash(o, "kdmk"); val kl = jDash(o, "klpk")
            val sks = jOpt(o, "sks").ifBlank { sksByKdmk[kd.uppercase(LId)].orEmpty() }.ifBlank { "-" }; val sesi = jOpt(o, "sesi").ifBlank { jOpt(o, "jam") }.ifBlank { "-" }
            val room = jOpt(o, "ruang").ifBlank { ruangByKdmk[kd.uppercase(LId)].orEmpty() }.ifBlank { "Online" }
            val att = jOpt(o, "is_attend").let { it.isNotEmpty() && it != "0" }; val open = jOpt(o, "jam_kul").let { it.isNotEmpty() && it != "0" }
            add(PresItem("${ep}_${jOpt(o, "id_master")}_${kd}_$i", ep, postEp, nm, kd, kl, sks, sesi, room, jOpt(o, "id_master"), jOpt(o, "kdds"), att, open, if (att) "Hadir" else if (open) "Dibuka" else "Belum Dibuka", if (att) ToneKind.OK else if (open) ToneKind.ACCENT else ToneKind.INFO))
        }
    }
}.distinctBy { "${it.nmmk.uppercase(LId)}_${it.klpk.uppercase(LId)}_${it.sesi}" }

private fun parseGrafik(root: JSONObject?): List<GrafikPoint> {
    if (root == null || jInt(root, "code", 200) == 204) return emptyList(); val raw = root.opt("data")
    val arr = when (raw) { is JSONArray -> raw; is JSONObject -> raw.optJSONArray("grafik") ?: raw.optJSONArray("data") ?: return emptyList(); else -> return emptyList() }
    return buildList { for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { o -> val ips = jDouble(o, "ips") ?: jDouble(o, "ipk") ?: jDouble(o, "nilai") ?: return@let; add(GrafikPoint(jOpt(o, "ta").ifBlank { jOpt(o, "semester") }.ifBlank { "SMT ${i + 1}" }, ips)) } }.distinctBy { it.label }
}

private fun parseKhs(m: Map<String, JSONObject>): KhsState? {
    val root = m["get-khs"] ?: return null; if (jInt(root, "code", 200) == 204) return null; val data = root.optJSONObject("data") ?: return null
    val list = data.optJSONArray("mata_kuliah")?.let { arr -> buildList { for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { o -> add(KhsCourse(jDash(o, "nmmk"), jDash(o, "kdmk"), jDash(o, "klpk"), jDash(o, "sks"), jOpt(o, "nama_dosen").ifBlank { "-" }, jDash(o, "n_tgs"), jDash(o, "n_uts"), jDash(o, "n_uas"), cleanNakh(jOpt(o, "nakh")))) } }.distinctBy { "${it.kdmk}_${it.klpk}_${it.nmmk}" } } ?: emptyList()
    return KhsState(jDash(data, "ta"), jDash(data, "ips"), jDash(data, "max_sks"), jInt(data, "is_bayar", 0) == 1, parseGrafik(m["get-grafik"]), list)
}

private fun parseExam(root: JSONObject?, key: String, prefix: String): ExamGroup? {
    if (root == null || jInt(root, "code", 200) == 204) return null; val data = root.optJSONObject("data") ?: return null
    val list = (data.optJSONArray(key)?.let { arr -> buildList { for (i in 0 until arr.length()) arr.optJSONObject(i)?.let { o -> val nm = jDash(o, "nmmk"); val kd = jDash(o, "kdmk"); val kl = jDash(o, "klpk"); add(ExamItem("${prefix}_${kd}_${kl}_${nm.hashCode()}", nm, kd, kl, jDash(o, "sks"), jDash(o, "ruang"), jDash(o, "no_kursi"), jDash(o, "t_tglhari"), jDash(o, "t_jam"), jDash(o, "p_tglhari"), jDash(o, "p_jam"), jDouble(o, "prsn_hadir"), jInt(o, "allow_uji", 0) == 1)) } } } ?: emptyList())
        .distinctBy { "${it.nmmk.uppercase(LId)}_${it.klpk.uppercase(LId)}" }
        .sortedWith(compareBy<ExamItem> { if (it.teoriTgl != "-" || it.teoriJam != "-" || it.prakTgl != "-" || it.prakJam != "-") 0 else 1 }.thenBy { minOf(examKey(it.teoriTgl), examKey(it.prakTgl)) }.thenBy { it.nmmk })
    return ExamGroup(jDash(data, "status_pembayaran"), jInt(data, "is_bayar", 0) == 1, jInt(data, "is_krs_verified", 0) == 1, jInt(data, "quiz_terisi", 0) == 1, jInt(data, "listed_quiz", 0) == 1, list)
}

private fun isRealProfile(pr: PrState?): Boolean =
    pr != null && pr.nama.isNotBlank() && pr.nama != "Dinusian" && pr.nama != pr.nim && pr.nim != "-"

private fun parseSnap(m: Map<String, JSONObject>, fallbackNim: String = ""): Snap {
    val td = fTodayName(); val pr = parseProfile(m["profile"]?.optJSONObject("data"), fallbackNim)
    val study = m["get-sisa-masa-studi"]?.optJSONObject("data")?.let { StudyRem(jOpt(it, "ket").ifBlank { "Sisa Masa Studi Ideal" }, jInt(it, "tahun", 0).coerceAtLeast(0), jInt(it, "bulan", 0).coerceAtLeast(0), jInt(it, "hari", 0).coerceAtLeast(0), true) } ?: StudyRem("Sisa Masa Studi Ideal", 0, 0, 0, false)
    val ka = m["get-krs"]?.optJSONObject("data")?.optJSONArray("krs"); val sksMap = mutableMapOf<String, String>(); val ruangMap = mutableMapOf<String, String>(); val kl = mutableListOf<KItem>()
    if (ka != null) for (i in 0 until ka.length()) ka.optJSONObject(i)?.let { o -> val nm = jDash(o, "nmmk"); val kd = jDash(o, "kdmk"); val kp = jDash(o, "klpk"); val sk = jDash(o, "sks"); if (kd != "-" && sk != "-") { sksMap[kd.uppercase(LId)] = sk; val r1 = jDash(o, "ruang1"); if (r1 != "-") ruangMap[kd.uppercase(LId)] = r1 }; val pct = jDouble(o, "prsn_hadir"); kl.add(KItem("krs_${kd}_${kp}_$i", nm, kd, kp, jInt(o, "sks", 0).coerceAtLeast(0), jDash(o, "tp"), pct, pct?.let { "${String.format(Locale.US, "%.2f", it)}%" } ?: "Belum ada")) }
    val krsU = kl.distinctBy { "${it.kdmk}_${it.klpk}_${it.nmmk}" }
    val pres = parsePresensi(m, sksMap, ruangMap)
    val sch = mutableListOf<PItem>()
    val matchedPres = mutableSetOf<String>()

    if (ka != null) {
        for (i in 0 until ka.length()) {
            val o = ka.optJSONObject(i) ?: continue
            val nm = jDash(o, "nmmk")
            val kd = jDash(o, "kdmk")
            val kp = jDash(o, "klpk")
            val sk = jDash(o, "sks")
            val pct = jDouble(o, "prsn_hadir")
            val bl = pct?.let { "${String.format(Locale.US, "%.2f", it)}%" } ?: "Belum ada"
            val tn = when { pct == null -> ToneKind.NEUTRAL; pct >= 75.0 -> ToneKind.OK; else -> ToneKind.WARN }
            var hasDay = false

            for (s in 1..3) {
                val h = jOpt(o, "hari$s").uppercase(LId)
                if (h.isEmpty() || h == "-") continue
                hasDay = true

                val sesiRaw = jOpt(o, "sesi$s")
                val roomRaw = jDash(o, "ruang$s")
                val timeFormatted = fmtTime(h, sesiRaw)

                val presMatch = if (h == td) pres.find { it.nmmk.equals(nm, true) || it.kdmk.equals(kd, true) } else null
                if (presMatch != null) {
                    matchedPres.add(presMatch.id)
                    val pTime = if (presMatch.sesi != "-" && presMatch.sesi.isNotBlank()) fmtTime(h, presMatch.sesi) else timeFormatted
                    val pRoom = if (presMatch.room != "-") presMatch.room else roomRaw
                    sch.add(PItem("s_${kd}_${h}_${s}_$i", nm, kd, kp, sk, h, pTime, pRoom, bl, tn, true))
                } else {
                    sch.add(PItem("s_${kd}_${h}_${s}_$i", nm, kd, kp, sk, h, timeFormatted, roomRaw, bl, tn, h == td))
                }
            }
            if (!hasDay) {
                sch.add(PItem("se_${kd}_$i", nm, kd, kp, sk, "-", "Jadwal fleksibel", "-", bl, tn, false))
            }
        }
    }

    pres.filter { !matchedPres.contains(it.id) }.forEachIndexed { i, it ->
        sch.add(PItem("on_${it.ep}_${it.kdmk}_$i", it.nmmk, it.kdmk, it.klpk, it.sks, td, fmtTime(td, it.sesi), it.room, "Belum ada", ToneKind.NEUTRAL, true))
    }

    val srt = sch.distinctBy { "${it.hari}_${it.nmmk}_${it.time}" }.sortedWith(
        compareBy<PItem> { getDynamicPriority(it) }
            .thenBy { !it.today }
            .thenBy { DayOrd[it.hari] ?: 99 }
            .thenBy { extractStartMinutes(it.time) }
    )
    val kll = m["get-krs-lalu"]?.optJSONObject("data")?.optJSONArray("krs")?.let { a -> buildList { for (i in 0 until a.length()) a.optJSONObject(i)?.let { o -> add(KItem("kl_${jDash(o, "kdmk")}_${jDash(o, "klpk")}_$i", jDash(o, "nmmk"), jDash(o, "kdmk"), jDash(o, "klpk"), jInt(o, "sks", 0).coerceAtLeast(0), "Nilai ${jDash(o, "nilai")}", null, "")) } }.distinctBy { "${it.kdmk}_${it.klpk}_${it.nmmk}" } } ?: emptyList()
    val tg = m["get-tagihan"]?.optJSONObject("data")?.let { t -> val st = jDash(t, "status"); val tot = jDouble(t, "total_tagih") ?: 0.0; val full = st.contains("FULL", true) || st.contains("LUNAS", true) || st.contains("TERBAYAR FULL PAYMENT", true); TState(jDash(t, "tahun_ajaran"), st, fRp(tot), fRp(if (full && tot > 0.0) tot else (jDouble(t, "terbayar") ?: 0.0)), fRp(if (full) 0.0 else (jDouble(t, "sisa") ?: 0.0).coerceAtLeast(0.0)), full) }
    val vl = m["get-info-pembayaranweb"]?.optJSONObject("data")?.optJSONArray("metode_bayar")?.let { a -> buildList { for (i in 0 until a.length()) a.optJSONObject(i)?.let { o -> add(VItem("va_${jDash(o, "nama_bank")}_${jDash(o, "va")}_$i", jDash(o, "nama_bank"), jDash(o, "va"), jDash(o, "atas_nama"))) } }.distinctBy { "${it.bank}_${it.va}" } } ?: emptyList()
    val bl = m["get-log-bimbingan"]?.optJSONObject("data")?.optJSONArray("log")?.let { a -> buildList { for (i in 0 until a.length()) a.optJSONObject(i)?.let { o -> val t = jDash(o, "tanggal"); val k = jDash(o, "keterangan"); add(BItem("b_${i}_${t}_${k.hashCode()}", t, k)) } }.distinctBy { "${it.tgl}_${it.ket}" } } ?: emptyList()
    return Snap(td, pr, study, srt, srt.filter { it.today }, pres, krsU, kll, tg, vl, bl, parseKhs(m), parseExam(m["get-jadwal-uts"], "jadwal_uts", "uts"), parseExam(m["get-jadwal-uas"], "jadwal_uas", "uas"))
}

private fun mergeSnap(old: Snap, new: Snap): Snap {
    val mergedPr = when {
        isRealProfile(new.pr) -> {
            if (isRealProfile(old.pr) && old.pr!!.foto.isNotEmpty() && new.pr!!.foto.isEmpty()) {
                new.pr.copy(foto = old.pr.foto)
            } else new.pr
        }
        isRealProfile(old.pr) -> old.pr
        else -> new.pr ?: old.pr
    }

    return Snap(
        day = new.day.ifBlank { old.day },
        pr = mergedPr,
        study = if (new.study.valid) new.study else old.study,
        all = new.all.ifEmpty { old.all },
        tdy = new.tdy.ifEmpty { old.tdy },
        pres = new.pres.ifEmpty { old.pres },
        krs = new.krs.ifEmpty { old.krs },
        kl = new.kl.ifEmpty { old.kl },
        tg = new.tg ?: old.tg,
        va = new.va.ifEmpty { old.va },
        bm = new.bm.ifEmpty { old.bm },
        khs = new.khs ?: old.khs,
        uts = new.uts ?: old.uts,
        uas = new.uas ?: old.uas
    )
}

@Composable private fun SoftWallpaperTheme(dark: Boolean, ct: @Composable () -> Unit) {
    val default = Typography()
    val scaledTypography = Typography(
        displayLarge = default.displayLarge.copy(fontSize = default.displayLarge.fontSize * 1.10f),
        displayMedium = default.displayMedium.copy(fontSize = default.displayMedium.fontSize * 1.10f),
        displaySmall = default.displaySmall.copy(fontSize = default.displaySmall.fontSize * 1.10f),
        headlineLarge = default.headlineLarge.copy(fontSize = default.headlineLarge.fontSize * 1.10f),
        headlineMedium = default.headlineMedium.copy(fontSize = default.headlineMedium.fontSize * 1.10f),
        headlineSmall = default.headlineSmall.copy(fontSize = default.headlineSmall.fontSize * 1.10f),
        titleLarge = default.titleLarge.copy(fontSize = default.titleLarge.fontSize * 1.10f),
        titleMedium = default.titleMedium.copy(fontSize = default.titleMedium.fontSize * 1.10f),
        titleSmall = default.titleSmall.copy(fontSize = default.titleSmall.fontSize * 1.10f),
        bodyLarge = default.bodyLarge.copy(fontSize = default.bodyLarge.fontSize * 1.10f),
        bodyMedium = default.bodyMedium.copy(fontSize = default.bodyMedium.fontSize * 1.10f),
        bodySmall = default.bodySmall.copy(fontSize = default.bodySmall.fontSize * 1.10f),
        labelLarge = default.labelLarge.copy(fontSize = default.labelLarge.fontSize * 1.10f),
        labelMedium = default.labelMedium.copy(fontSize = default.labelMedium.fontSize * 1.10f),
        labelSmall = default.labelSmall.copy(fontSize = default.labelSmall.fontSize * 1.10f)
    )
    MaterialTheme(colorScheme = rememberSoftScheme(dark), typography = scaledTypography, content = ct)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun App(
    dark: Boolean, onToggleTheme: () -> Unit, nim: String, onNim: (String) -> Unit, pw: String, onPw: (String) -> Unit, rem: Boolean, onRem: (Boolean) -> Unit,
    log: Boolean, frm: Boolean, onFrm: () -> Unit, bot: Boolean, onBot: (Boolean) -> Unit, stT: String, stB: String, stTone: ToneKind, rt: String, onNav: (String) -> Unit,
    snp: Snap, enL: Boolean, refreshing: Boolean, busyItemId: String?, accounts: List<SavedAcc>, isProfileUnlocked: Boolean, onUnlockProfile: () -> Unit, onLog: () -> Unit, onLogout: () -> Unit,
    onSwitchAcc: (SavedAcc) -> Unit, onAddAcc: (String, String, String) -> Unit, onRemoveAcc: (String) -> Unit, onPullRefresh: () -> Unit, onAttend: (PresItem) -> Unit
) {
    val hld = rememberSaveableStateHolder(); val sub = rt in setOf("presensi", "krs", "krs_lalu", "khs", "ujian", "pembayaran", "bimbingan", "pengaturan")
    BackHandler(enabled = rt != "beranda") { onNav("beranda") }
    val ttl = when (rt) { "beranda" -> "Beranda"; "jadwal" -> "Kehadiran & Jadwal"; "profil" -> "Profil"; "presensi" -> "Presensi"; "krs" -> "KRS"; "krs_lalu" -> "KRS Lalu"; "khs" -> "KHS & Grafik IPS"; "ujian" -> "Jadwal Ujian"; "pembayaran" -> "Keuangan"; "bimbingan" -> "Bimbingan"; else -> "Pengaturan" }
    val navInsets = NavigationBarDefaults.windowInsets; val navPad = navInsets.asPaddingValues().calculateBottomPadding()
    val bg = if (dark) OledPalette.DarkBg else OledPalette.LightBg; val barBg = if (dark) OledPalette.DarkDimBg else OledPalette.LightCard; val divCol = if (dark) OledPalette.DarkDivider else OledPalette.LightDivider
    val ptrState = rememberPullToRefreshState()
    val context = LocalContext.current

    DisposableEffect(rt) {
        val window = (context as? android.app.Activity)?.window
        if (rt == "pembayaran") {
            window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    Scaffold(
        Modifier.fillMaxSize(), containerColor = bg,
        topBar = { TopAppBar(title = { Text(ttl, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, overflow = TextOverflow.Ellipsis) }, navigationIcon = { if (sub) IconButton({ onNav("beranda") }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Kembali") } }, actions = { IconButton({ onNav("pengaturan") }) { Icon(Icons.Rounded.Settings, "Pengaturan") }; IconButton(onToggleTheme) { Icon(if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, "Tema") } }, colors = TopAppBarDefaults.topAppBarColors(containerColor = bg, titleContentColor = MaterialTheme.colorScheme.onSurface)) },
        bottomBar = { if (!sub) Column(Modifier.fillMaxWidth().clip(SNavTop).background(barBg)) { HorizontalDivider(thickness = 0.5.dp, color = divCol); NavigationBar(containerColor = barBg, tonalElevation = 0.dp, windowInsets = navInsets, modifier = Modifier.height(68.dp + navPad)) { NavigationBarItem(rt == "beranda", { onNav("beranda") }, { Icon(if (rt == "beranda") Icons.Rounded.Home else Icons.Outlined.Home, "Beranda", modifier = Modifier.size(26.dp)) }, label = { Text("Beranda") }); NavigationBarItem(rt == "jadwal", { onNav("jadwal") }, { Icon(if (rt == "jadwal") Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth, "Jadwal", modifier = Modifier.size(26.dp)) }, label = { Text("Jadwal") }); NavigationBarItem(rt == "profil", { onNav("profil") }, { Icon(if (rt == "profil") Icons.Rounded.AccountCircle else Icons.Outlined.AccountCircle, "Profil", modifier = Modifier.size(26.dp)) }, label = { Text("Profil") }) } } }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            PullToRefreshBox(refreshing, onPullRefresh, state = ptrState, modifier = Modifier.fillMaxSize(), indicator = {}) {
                when (rt) {
                    "beranda" -> Beranda(dark, nim, log, snp.pr, bot, onBot, stT, stB, stTone, snp.study, onNav)
                    "jadwal" -> Jadwal(dark, snp.day, snp.all)
                    "profil" -> Profil(dark, snp.pr, nim, isProfileUnlocked, onUnlockProfile, onLogout)
                    else -> Box(Modifier.fillMaxSize().background(bg)) { hld.SaveableStateProvider(rt) { when (rt) { "presensi" -> PresensiScreen(dark, snp.pres, busyItemId, onAttend); "krs" -> KrsScreen(dark, snp.krs, "Data KRS belum tersedia."); "krs_lalu" -> KrsList(dark, snp.kl, "Data KRS Lalu belum tersedia."); "khs" -> KhsScreen(dark, snp.khs); "ujian" -> UjianScreen(dark, snp.uts, snp.uas); "pembayaran" -> Keuangan(dark, snp.tg, snp.va); "bimbingan" -> Bimbingan(dark, snp.bm); "pengaturan" -> Pengaturan(dark, nim, onNim, pw, onPw, rem, onRem, log, frm, onFrm, enL, accounts, onLog, onLogout, onSwitchAcc, onAddAcc, onRemoveAcc) } } }
                }
            }
            PullToRefreshDefaults.Indicator(ptrState, refreshing, containerColor = if (dark) OledPalette.DarkElevated else OledPalette.LightCard, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp).zIndex(20f))
        }
    }
}

@Composable private fun PillChip(text: String, tone: ToneKind, dark: Boolean, modifier: Modifier = Modifier) { val (fg, bg) = toneColors(tone, dark); Text(text, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = fg, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = modifier.clip(SBadge).background(bg).padding(horizontal = 9.dp, vertical = 4.dp)) }
@Composable private fun ProfileCapsule(text: String, fg: Color, bg: Color) = Text(text.ifBlank { "-" }, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = fg, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.clip(SPill).background(bg).padding(horizontal = 11.dp, vertical = 4.dp))

@Composable private fun GrafikIpsSection(points: List<GrafikPoint>, dark: Boolean) {
    val sub = MaterialTheme.colorScheme.onSurfaceVariant; val line = toneColors(ToneKind.ACCENT, dark).first
    val maxV = remember(points) { (points.maxOfOrNull { it.ips } ?: 4.0).let { if (it < 4.0) 4.0 else it * 1.1 } }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Grafik IPS", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = sub)
        if (points.isEmpty()) { Box(Modifier.fillMaxWidth().clip(S12).background(if (dark) OledPalette.DarkChip else OledPalette.LightChip).padding(12.dp, 10.dp)) { Text("Grafik IPS belum tersedia untuk semester ini.", style = MaterialTheme.typography.bodySmall, color = sub) }; return }
        Canvas(Modifier.fillMaxWidth().height(112.dp)) {
            val sizeW = size.width; val sizeH = size.height
            val step = if (points.size > 1) sizeW / (points.size - 1) else 0f
            val pts = points.mapIndexed { i, p -> Offset(if (points.size > 1) i * step else sizeW / 2f, sizeH - ((p.ips / maxV).coerceIn(0.0, 1.0).toFloat() * (sizeH - 16f)) - 8f) }
            if (pts.size > 1) {
                drawPath(Path().apply { moveTo(pts.first().x, sizeH); pts.forEach { lineTo(it.x, it.y) }; lineTo(pts.last().x, sizeH); close() }, line.copy(alpha = 0.14f))
                drawPath(Path().apply { moveTo(pts.first().x, pts.first().y); for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y) }, line, style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            pts.forEach { drawCircle(line, 3.5.dp.toPx(), it) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) { points.takeLast(4).forEach { PillChip("${it.label} | ${String.format(Locale.US, "%.2f", it.ips)}", ToneKind.NEUTRAL, dark, Modifier.weight(1f)) } }
    }
}

@Composable private fun ScoreBox(label: String, value: String, tone: ToneKind, dark: Boolean, modifier: Modifier) { val (fg, bg) = toneColors(tone, dark); Column(modifier.clip(S10).background(bg).padding(8.dp, 7.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) { Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1); Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis) } }

@Composable private fun KhsScreen(dark: Boolean, khs: KhsState?) {
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val divCol = if (dark) OledPalette.DarkDivider else OledPalette.LightDivider; val fg = MaterialTheme.colorScheme.onSurface; val sub = MaterialTheme.colorScheme.onSurfaceVariant
    val cachedItems = remember(khs) { khs?.items.orEmpty() }
    val listState = rememberLazyListState()
    LazyColumn(state = listState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (khs == null) { item("khse", "e") { Empty(dark, "Data KHS belum tersedia. Tarik ke bawah untuk menyinkronkan.") }; return@LazyColumn }
        item("khss", "s") { Column(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(khs.ta, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = fg); Text("Maks. SKS: ${khs.maxSks}", style = MaterialTheme.typography.bodySmall, color = sub) }; PillChip(if (khs.isBayar) "Aktif" else "Tidak Aktif", if (khs.isBayar) ToneKind.OK else ToneKind.WARN, dark) }; Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.Bottom) { Column { Text("IPS Semester", style = MaterialTheme.typography.labelMedium, color = sub); Text(khs.ips, style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold), color = toneColors(ToneKind.ACCENT, dark).first) }; PillChip("${cachedItems.size} Mata Kuliah", ToneKind.NEUTRAL, dark) }; HorizontalDivider(thickness = 0.5.dp, color = divCol); GrafikIpsSection(khs.grafik, dark) } }
        items(cachedItems, key = { "${it.kdmk}_${it.klpk}_${it.nmmk}" }, contentType = { "khs_item" }) { it ->
            Column(Modifier.fillMaxWidth().clip(S14).background(cardBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(it.nmmk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis); Spacer(Modifier.width(8.dp)); PillChip(it.nakh, if (it.nakh != "-") ToneKind.OK else ToneKind.NEUTRAL, dark) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { if (it.kdmk != "-") PillChip(it.kdmk, ToneKind.ACCENT, dark); if (it.klpk != "-") PillChip(it.klpk, ToneKind.NEUTRAL, dark); if (it.sks != "-") PillChip("${it.sks} SKS", ToneKind.NEUTRAL, dark) }
                Text(it.dosen, style = MaterialTheme.typography.bodySmall, color = sub, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { ScoreBox("Tugas", it.tugas, ToneKind.NEUTRAL, dark, Modifier.weight(1f)); ScoreBox("UTS", it.uts, if (hasNum(it.uts)) ToneKind.ACCENT else ToneKind.NEUTRAL, dark, Modifier.weight(1f)); ScoreBox("UAS", it.uas, if (hasNum(it.uas)) ToneKind.OK else ToneKind.NEUTRAL, dark, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable private fun UjianScreen(dark: Boolean, uts: ExamGroup?, uas: ExamGroup?) {
    var tab by rememberSaveable { mutableStateOf(0) }; val isUas = tab == 1; val group = if (isUas) uas else uts
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val activeBg = if (dark) OledPalette.DarkActiveTab else OledPalette.LightActiveTab; val fg = MaterialTheme.colorScheme.onSurface; val sub = MaterialTheme.colorScheme.onSurfaceVariant
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item("utab", "t") { Row(Modifier.fillMaxWidth().clip(S12).background(cardBg).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) { listOf("Jadwal UTS", "Jadwal UAS").forEachIndexed { i, lbl -> val on = tab == i; Box(Modifier.weight(1f).clip(S10).background(if (on) activeBg else Color.Transparent).clickable { tab = i }.padding(vertical = 8.dp), contentAlignment = Alignment.Center) { Text(lbl, style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium), color = if (on) fg else sub) } } } }
        if (group == null) { item("ue", "e") { Empty(dark, "Data ${if (isUas) "UAS" else "UTS"} belum tersedia. Tarik ke bawah untuk menyinkronkan.") }; return@LazyColumn }
        // Tanpa card, tetap rata tengah
        item("ust", "s") {
            val payFg = toneColors(if (group.isBayar) ToneKind.OK else ToneKind.WARN, dark).first
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) { Icon(if (group.isBayar) Icons.Rounded.CheckCircle else Icons.Rounded.Warning, null, tint = payFg, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(group.statusBayar, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = payFg, textAlign = TextAlign.Center) }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) { PillChip(if (group.isKrsVerified) "KRS Terverifikasi" else "KRS Belum", if (group.isKrsVerified) ToneKind.OK else ToneKind.WARN, dark); PillChip("Kuesioner: ${if (group.quizTerisi) "Terisi" else "Belum"} (${if (group.listedQuiz) "Aktif" else "Tidak ada"})", ToneKind.NEUTRAL, dark) }
            }
        }
        items(group.items, key = { it.id }, contentType = { "exam_item" }) { it ->
            Column(Modifier.fillMaxWidth().clip(S14).background(cardBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(it.nmmk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg, modifier = Modifier.weight(1f)); Spacer(Modifier.width(8.dp)); PillChip("${it.sks} SKS", ToneKind.ACCENT, dark) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { if (it.klpk != "-") PillChip(it.klpk, ToneKind.NEUTRAL, dark); if (it.ruang != "-") PillChip("Ruang ${it.ruang}", ToneKind.ACCENT, dark); if (it.kursi != "-") PillChip("Kursi ${it.kursi}", ToneKind.INFO, dark) }
                val hasT = it.teoriTgl != "-" || it.teoriJam != "-"; val hasP = it.prakTgl != "-" || it.prakJam != "-"
                if (hasT) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { Icon(Icons.Rounded.Schedule, null, tint = sub, modifier = Modifier.size(14.dp)); Text(if (it.teoriJam != "-") "Teori: ${it.teoriTgl} | ${it.teoriJam}" else "Teori: ${it.teoriTgl}", style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                if (hasP) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) { Icon(Icons.Rounded.EventNote, null, tint = sub, modifier = Modifier.size(14.dp)); Text(if (it.prakJam != "-") "Praktek: ${it.prakTgl} | ${it.prakJam}" else "Praktek: ${it.prakTgl}", style = MaterialTheme.typography.labelSmall, color = sub, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                if (!hasT && !hasP) Text("Jadwal belum dirilis / Non-ujian", style = MaterialTheme.typography.labelSmall.copy(fontStyle = FontStyle.Italic), color = sub)
                if (isUas) { val pct = it.hadirPct; Row(Modifier.fillMaxWidth().padding(top = 2.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { PillChip("Hadir ${pct?.let { "${String.format(Locale.US, "%.2f", it)}%" } ?: "-"}", when { pct == null -> ToneKind.NEUTRAL; pct < 75.0 -> ToneKind.WARN; else -> ToneKind.OK }, dark); PillChip(if (it.allowUji) "Diizinkan Ujian" else "Belum Diizinkan", if (it.allowUji) ToneKind.OK else ToneKind.INFO, dark) } }
            }
        }
    }
}

@Composable private fun KrsScreen(dark: Boolean, list: List<KItem>, emp: String) {
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val totalSks = remember(list) { list.sumOf { it.sks } }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(14.dp, 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)) { PillChip("Total $totalSks SKS", ToneKind.ACCENT, dark); PillChip("${list.size} Mata Kuliah", ToneKind.NEUTRAL, dark) }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (list.isEmpty()) { item("ke", "e") { Empty(dark, emp) }; return@LazyColumn }
            items(list, key = { it.id }, contentType = { "kr" }) { it ->
                val pct = it.hadirPct; Column(Modifier.fillMaxWidth().clip(S14).background(cardBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(it.nmmk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis); Spacer(Modifier.width(8.dp)); PillChip(it.st, when { pct == null -> ToneKind.NEUTRAL; pct >= 75.0 -> ToneKind.OK; else -> ToneKind.WARN }, dark) }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { if (it.kdmk != "-") PillChip(it.kdmk, ToneKind.ACCENT, dark); if (it.klpk != "-") PillChip(it.klpk, ToneKind.NEUTRAL, dark); if (it.sks > 0) PillChip("${it.sks} SKS", ToneKind.NEUTRAL, dark); if (it.tipe != "-") PillChip(it.tipe, tipeTone(it.tipe), dark) }
            }
            }
        }
    }
}

@Composable private fun PresensiScreen(dark: Boolean, list: List<PresItem>, busyId: String?, onAttend: (PresItem) -> Unit) {
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val fg = MaterialTheme.colorScheme.onSurface; val sub = MaterialTheme.colorScheme.onSurfaceVariant
    val (okFg, okBg) = toneColors(ToneKind.OK, dark); val (accFg, accBg) = toneColors(ToneKind.ACCENT, dark)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (list.isEmpty()) { item("pe", "e") { Empty(dark, "Belum ada sesi presensi aktif. Tarik ke bawah untuk refresh.") }; return@LazyColumn }
        items(list, key = { it.id }, contentType = { "pr_item" }) { it ->
            Row(Modifier.fillMaxWidth().clip(S14).background(cardBg).padding(14.dp, 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(it.nmmk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { if (it.kdmk != "-") PillChip(it.kdmk, ToneKind.ACCENT, dark); if (it.sks != "-") PillChip("${it.sks} SKS", ToneKind.NEUTRAL, dark); if (it.klpk != "-") PillChip(it.klpk, ToneKind.NEUTRAL, dark) }
                    if (it.sesi != "-") MetaLine(Icons.Rounded.Schedule, it.sesi, sub)
                    if (it.room != "-") MetaLine(Icons.Rounded.LocationOn, it.room, sub)
                }
                val canAttend = !it.attended && it.open && busyId == null
                val btnText = when {
                    it.attended -> "Sudah Presensi"
                    it.open -> "Presensi"
                    else -> "Belum Mulai"
                }
                val btnColors = when {
                    it.attended -> ButtonDefaults.filledTonalButtonColors(okBg, okFg, okBg, okFg)
                    it.open -> ButtonDefaults.filledTonalButtonColors(accBg, accFg)
                    else -> ButtonDefaults.filledTonalButtonColors(if (dark) OledPalette.DarkChip else OledPalette.LightChip, sub.copy(alpha = 0.5f))
                }
                FilledTonalButton({ onAttend(it) }, enabled = canAttend, shape = S10, contentPadding = PaddingValues(12.dp, 0.dp), modifier = Modifier.height(34.dp), colors = btnColors) {
                    Text(btnText, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable private fun AvatarFoto(nim: String, foto: String, ini: String, nama: String, sizeDp: Int, fontSize: TextUnit, dark: Boolean) {
    val cleanNim = nim.trim()
    val cleanFoto = foto.trim()
    val key = "$cleanNim|$cleanFoto"
    var bmp by remember(key) { mutableStateOf(FotoCache[key] ?: FotoCache[cleanNim]) }
    LaunchedEffect(key) {
        if (bmp == null && (cleanFoto.isNotBlank() || cleanNim.isNotBlank())) {
            bmp = withContext(Dispatchers.IO) { fetchBmp(cleanNim, cleanFoto) }
        }
    }
    Box(Modifier.size(sizeDp.dp).clip(CircleShape).background(if (dark) OledPalette.DarkChip else OledPalette.LightChip), contentAlignment = Alignment.Center) {
        val img = bmp ?: FotoCache[cleanNim]
        if (img != null) Image(img.asImageBitmap(), "Foto $nama", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Text(ini, fontSize = fontSize, fontWeight = FontWeight.Bold, color = toneColors(ToneKind.ACCENT, dark).first)
    }
}

@Composable private fun StudyNestedPill(study: StudyRem, dark: Boolean, modifier: Modifier = Modifier) {
    val s = MaterialTheme.colorScheme; val (okFg, okBg) = toneColors(ToneKind.OK, dark)
    val outer = soften(if (dark) OledPalette.DarkChip else OledPalette.LightChip, okBg, if (dark) 0.45f else 0.35f)
    val mini = soften(okBg, if (dark) s.primary else s.secondaryContainer, 0.22f).copy(alpha = if (dark) 0.42f else 0.30f)
    val parts = remember(study.valid, study.th, study.bl, study.hr) { if (!study.valid) listOf("-") else listOf("${study.th}th", "${study.bl}bl", "${study.hr}hr") }
    Surface(modifier.fillMaxWidth(), shape = SPill, color = outer, tonalElevation = 0.dp, shadowElevation = 0.dp) {
        Row(Modifier.fillMaxWidth().padding(12.dp, 6.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(study.label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium), color = okFg, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { parts.forEach { Box(Modifier.clip(SPill).background(mini).padding(8.dp, 2.dp)) { Text(it, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = okFg, maxLines = 1, softWrap = false) } } }
        }
    }
}

@Composable private fun ProfileHeaderCard(
    nim: String,
    foto: String,
    ini: String,
    nama: String,
    subtitle: String,
    secondarySubtitle: String? = null,
    dark: Boolean,
    cardBg: Color,
    onClick: (() -> Unit)? = null,
    showArrow: Boolean = false
) {
    val fg = MaterialTheme.colorScheme.onSurface
    val sub = MaterialTheme.colorScheme.onSurfaceVariant
    val (accFg, accBg) = toneColors(ToneKind.ACCENT, dark)
    val (neuFg, neuBg) = toneColors(ToneKind.NEUTRAL, dark)

    Row(
        Modifier
            .fillMaxWidth()
            .clip(S16)
            .background(cardBg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AvatarFoto(nim, foto, ini, nama, 48, 18.sp, dark)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                nama.ifBlank { "Dinusian" },
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                ProfileCapsule(subtitle, accFg, accBg)
                if (!secondarySubtitle.isNullOrBlank() && secondarySubtitle != "-") {
                    ProfileCapsule(secondarySubtitle, neuFg, neuBg)
                }
            }
        }
        if (showArrow) {
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = sub)
        }
    }
}

@Composable private fun Beranda(dark: Boolean, nim: String, log: Boolean, pr: PrState?, bot: Boolean, onBot: (Boolean) -> Unit, stT: String, stB: String, stTone: ToneKind, study: StudyRem, onNav: (String) -> Unit) {
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val fg = MaterialTheme.colorScheme.onSurface; val sub = MaterialTheme.colorScheme.onSurfaceVariant
    val (accFg, accBg) = toneColors(ToneKind.ACCENT, dark); val (neuFg, neuBg) = toneColors(ToneKind.NEUTRAL, dark)
    val menus = listOf(Triple("Presensi", Icons.AutoMirrored.Rounded.FactCheck, "presensi"), Triple("KRS", Icons.AutoMirrored.Rounded.Assignment, "krs"), Triple("KHS", Icons.Rounded.Assessment, "khs"), Triple("Ujian", Icons.Rounded.EventNote, "ujian"), Triple("KRS Lalu", Icons.Rounded.Restore, "krs_lalu"), Triple("Keuangan", Icons.Rounded.Payments, "pembayaran"), Triple("Bimbingan", Icons.Rounded.SupervisorAccount, "bimbingan"))
    val nimText = pr?.nim?.takeIf { it != "-" } ?: nim.ifBlank { "Ketuk untuk login" }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item("bp", "p") {
            ProfileHeaderCard(
                nim = pr?.nim ?: nim,
                foto = pr?.foto.orEmpty(),
                ini = pr?.ini ?: "D",
                nama = pr?.nama ?: "Dinusian",
                subtitle = nimText,
                dark = dark,
                cardBg = cardBg,
                onClick = { onNav(if (log) "profil" else "pengaturan") },
                showArrow = true
            )
        }
        item("bb", "b") { Column(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(14.dp, 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) { Row(Modifier.fillMaxWidth().clickable { onBot(!bot) }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) { Column(Modifier.weight(1f)) { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text("Auto-Presensi", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg); PillChip(stB, stTone, dark) }; Text(stT, style = MaterialTheme.typography.bodySmall, color = sub) }; Switch(bot, onBot, colors = SwitchDefaults.colors(checkedThumbColor = accFg, checkedTrackColor = accBg, checkedBorderColor = Color.Transparent, uncheckedThumbColor = neuFg, uncheckedTrackColor = neuBg, uncheckedBorderColor = Color.Transparent), thumbContent = { Box(Modifier.size(16.dp)) }) }; StudyNestedPill(study, dark) } }
        item("bg", "g") { Column(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(8.dp, 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { menus.chunked(4).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) { row.forEach { (l, ic, r) -> Tile(l, ic, dark, Modifier.weight(1f)) { onNav(r) } }; repeat(4 - row.size) { Spacer(Modifier.weight(1f)) } } } } }
    }
}

@Composable private fun Tile(lbl: String, ic: ImageVector, dark: Boolean, mod: Modifier, oc: () -> Unit) = Column(mod.clip(S12).clickable(onClick = oc).padding(2.dp, 4.dp), horizontalAlignment = Alignment.CenterHorizontally) { Box(Modifier.size(52.dp).clip(S14).background(if (dark) OledPalette.DarkChip else OledPalette.LightChip), contentAlignment = Alignment.Center) { Icon(ic, lbl, tint = toneColors(ToneKind.ACCENT, dark).first, modifier = Modifier.size(26.dp)) }; Spacer(Modifier.height(6.dp)); Text(lbl, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
@Composable private fun MetaLine(ic: ImageVector, txt: String, col: Color) = Row(verticalAlignment = Alignment.CenterVertically) { Icon(ic, null, tint = col, modifier = Modifier.size(15.dp)); Spacer(Modifier.width(6.dp)); Text(txt, style = MaterialTheme.typography.bodySmall, color = col, maxLines = 1, overflow = TextOverflow.Ellipsis) }

@Composable private fun SCardContent(it: PItem, dark: Boolean) {
    val tc = MaterialTheme.colorScheme.onSurface; val sc = MaterialTheme.colorScheme.onSurfaceVariant; val chipBg = if (dark) OledPalette.DarkChip else OledPalette.LightChip; val accFg = toneColors(ToneKind.ACCENT, dark).first
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text(it.nmmk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = tc, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)); Spacer(Modifier.width(8.dp)); PillChip(it.bLbl, it.tone, dark) }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) { if (it.kdmk != "-") Row(Modifier.clip(SBadge).background(chipBg).padding(7.dp, 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) { Icon(Icons.Rounded.Code, null, tint = accFg, modifier = Modifier.size(12.dp)); Text(it.kdmk, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = accFg) }; if (it.sks != "-") PillChip("${it.sks} SKS", ToneKind.NEUTRAL, dark); if (it.klpk != "-") PillChip(it.klpk, ToneKind.NEUTRAL, dark) }
        MetaLine(Icons.Rounded.Schedule, it.time, sc); if (it.room != "-") MetaLine(Icons.Rounded.LocationOn, it.room, sc)
    }
}

@Composable private fun Jadwal(dark: Boolean, td: String, all: List<PItem>) {
    var sel by rememberSaveable { mutableStateOf(Days.firstOrNull { td.contains(it.uppercase(LId)) } ?: "Senin") }
    val flt = remember(all, sel) {
        all.filter { it.hari.contains(sel.uppercase(LId)) }.sortedWith(
            compareBy<PItem> { getDynamicPriority(it) }
                .thenBy { extractStartMinutes(it.time) }
        )
    }
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val activeBg = if (dark) OledPalette.DarkActiveTab else OledPalette.LightActiveTab; val fg = MaterialTheme.colorScheme.onSurface; val sub = MaterialTheme.colorScheme.onSurfaceVariant; val st = rememberLazyListState()
    LazyColumn(state = st, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (all.isEmpty()) { item("je", "e") { Empty(dark, "Data jadwal belum tersedia.") }; return@LazyColumn }
        item("jc", "c") { Row(Modifier.fillMaxWidth().clip(S12).background(cardBg).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) { Days.forEach { d -> val on = sel == d; Box(Modifier.weight(1f).clip(S10).background(if (on) activeBg else Color.Transparent).clickable { sel = d }.padding(vertical = 7.dp), contentAlignment = Alignment.Center) { Text(DayShort[d] ?: d, style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (on) FontWeight.Bold else FontWeight.Medium), color = if (on) fg else sub, maxLines = 1, softWrap = false) } } } }
        if (flt.isEmpty()) item("jfe", "e") { Empty(dark, "Tidak ada jadwal hari $sel.") } else items(flt, key = { it.id }, contentType = { "jadwal_item" }) { it ->
            val passed = it.today && getDynamicPriority(it) == 2
            Column(Modifier.fillMaxWidth().graphicsLayer { alpha = if (passed) 0.5f else 1f }.clip(S16).background(cardBg).padding(13.dp)) { SCardContent(it, dark) }
        }
    }
}

@Composable private fun KrsList(dark: Boolean, list: List<KItem>, emp: String) {
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (list.isEmpty()) { item("ke", "e") { Empty(dark, emp) }; return@LazyColumn }
        items(list, key = { it.id }, contentType = { "kr" }) { it ->
            Column(Modifier.fillMaxWidth().clip(S14).background(cardBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(it.nmmk, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (it.kdmk != "-") PillChip(it.kdmk, ToneKind.ACCENT, dark)
                    if (it.klpk != "-") PillChip(it.klpk, ToneKind.NEUTRAL, dark)
                    if (it.sks > 0) PillChip("${it.sks} SKS", ToneKind.NEUTRAL, dark)
                }
                if (it.tipe.isNotEmpty()) {
                    PillChip(it.tipe, tipeTone(it.tipe), dark)
                }
            }
        }
    }
}

@Composable private fun Keuangan(dark: Boolean, tg: TState?, va: List<VItem>) {
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val divCol = if (dark) OledPalette.DarkDivider else OledPalette.LightDivider; val fg = MaterialTheme.colorScheme.onSurface; val sub = MaterialTheme.colorScheme.onSurfaceVariant
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (tg == null && va.isEmpty()) { item("fe", "e") { Empty(dark, "Data pembayaran belum tersedia.") }; return@LazyColumn }
        tg?.let { t -> item("fs", "s") { Column(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(16.dp)) { Text("Ringkasan Tagihan", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg); Spacer(Modifier.height(10.dp)); IRow("Tahun Ajaran", t.ta, fg); Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text("Status", style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.7f), modifier = Modifier.weight(0.42f)); val statusTone = if (t.lunas) ToneKind.OK else ToneKind.WARN; val statusColor = toneColors(statusTone, dark).first; Row(verticalAlignment = Alignment.CenterVertically) { Icon(if (t.lunas) Icons.Rounded.CheckCircle else Icons.Rounded.Warning, null, tint = statusColor, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(6.dp)); Text(t.st, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = statusColor) } }; IRow("Total Tagihan", t.tot, fg); IRow("Terbayar", t.byr, fg); HorizontalDivider(Modifier.padding(vertical = 6.dp), thickness = 0.5.dp, color = divCol); IRow("Sisa Tagihan", t.sisa, fg) } } }
        if (va.isNotEmpty()) { item("fvt", "h") { Text("Virtual Account Pembayaran", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(top = 4.dp)) }; items(va, key = { it.id }, contentType = { "vr" }) { v -> val clipboardManager = LocalClipboardManager.current; val context = LocalContext.current; Row(Modifier.fillMaxWidth().clip(S16).background(cardBg).clickable { clipboardManager.setText(AnnotatedString(v.va)); Toast.makeText(context, "Nomor VA disalin: ${v.va}", Toast.LENGTH_SHORT).show() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) { Text(v.bank, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(0.42f)); Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(0.58f)) { Text(v.va, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = toneColors(ToneKind.ACCENT, dark).first, textAlign = TextAlign.End); Text(v.an, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End) } } } }
        item("f_info", "info") {
            Column(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("1. Tidak wajib konfirmasi karena akan otomatis terupdate 1x24 jam.", style = MaterialTheme.typography.bodySmall, color = sub)
                Text("2. Pembayaran kuliah reguler hanya dapat dijalankan melalui metode di atas.", style = MaterialTheme.typography.bodySmall, color = sub)
                HorizontalDivider(Modifier.padding(vertical = 4.dp), thickness = 0.5.dp, color = divCol)
                Text("Kontak Pelayanan BIKU UDINUS", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = fg)
                Spacer(Modifier.height(2.dp))
                IRow("Hari", "Senin-Jumat", fg)
                IRow("Website", "informasi-biku.dinus.ac.id", fg)
                IRow("Jam", "08.00 - 15.00", fg)
                IRow("Narahubung", "+62 811-2685-577", fg)
            }
        }
    }
}

@Composable private fun Bimbingan(dark: Boolean, list: List<BItem>) {
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (list.isEmpty()) { item("be", "e") { Empty(dark, "Belum ada log bimbingan.") }; return@LazyColumn }
        items(list, key = { it.id }, contentType = { "br" }) { Column(Modifier.fillMaxWidth().clip(S14).background(cardBg).padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { PillChip(it.tgl, ToneKind.ACCENT, dark); Text(it.ket, style = MaterialTheme.typography.bodySmall) } }
    }
}

@Composable private fun ProfilSection(title: String, accent: Color, cardBg: Color, content: @Composable ColumnScope.() -> Unit) = Column(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(16.dp, 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) { Text(title, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = accent, modifier = Modifier.padding(bottom = 6.dp)); content() }
@Composable private fun ProfilRow(label: String, value: String, fg: Color, sub: Color, divCol: Color, div: Boolean = true) { val v = value.trim().takeIf { it.isNotEmpty() && !it.equals("null", true) } ?: "-"; val m = v == "-"; Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.spacedBy(12.dp), Alignment.Top) { Text(label, style = MaterialTheme.typography.bodySmall, color = sub, modifier = Modifier.weight(0.4f)); Text(v, style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (m) FontWeight.Normal else FontWeight.SemiBold), color = if (m) sub.copy(alpha = 0.65f) else fg, textAlign = TextAlign.End, modifier = Modifier.weight(0.6f)) }; if (div) HorizontalDivider(thickness = 0.5.dp, color = divCol) }

@Composable private fun ProfilLockScreen(dark: Boolean, onUnlock: () -> Unit) {
    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = onUnlock, shape = S12, modifier = Modifier.height(44.dp), contentPadding = PaddingValues(20.dp, 0.dp)) {
                Icon(Icons.Rounded.Fingerprint, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Buka Kunci Profil", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

@Composable private fun Profil(dark: Boolean, pr: PrState?, nim: String, isUnlocked: Boolean, onUnlock: () -> Unit, onLogout: () -> Unit) {
    if (!isUnlocked) {
        ProfilLockScreen(dark, onUnlock)
        return
    }
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val divCol = (if (dark) OledPalette.DarkDivider else OledPalette.LightDivider).copy(alpha = 0.55f)
    val fg = MaterialTheme.colorScheme.onSurface; val sub = MaterialTheme.colorScheme.onSurfaceVariant
    val ttl = remember(pr?.ttl, pr?.tglLahir) { listOfNotNull(pr?.ttl?.takeIf { it != "-" }, pr?.tglLahir?.takeIf { it != "-" }).joinToString(", ").ifBlank { "-" } }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp, 14.dp, 14.dp, 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item("p_hdr", "hdr") {
            ProfileHeaderCard(
                nim = pr?.nim ?: nim,
                foto = pr?.foto.orEmpty(),
                ini = pr?.ini ?: "D",
                nama = pr?.nama ?: "Dinusian",
                subtitle = pr?.nim?.takeIf { it != "-" } ?: nim.ifBlank { "Data profil belum tersedia" },
                secondarySubtitle = pr?.kls?.takeIf { it != "-" }?.let { "Kelas $it" },
                dark = dark,
                cardBg = cardBg,
                onClick = null,
                showArrow = false
            )
        }
        if (pr == null) {
            item("pe", "e") { Empty(dark, "Data profil belum tersedia.") }
            return@LazyColumn
        }
        item("p_acad", "c") {
            val (slateFg, _) = toneColors(ToneKind.ACCENT, dark)
            val (sageFg, _) = toneColors(ToneKind.OK, dark)
            val (coralFg, _) = toneColors(ToneKind.WARN, dark)
            ProfilSection("Informasi Akademik", slateFg, cardBg) {
                ProfilRow("NIM", pr.nim, fg, sub, divCol)
                ProfilRow("Kelas", pr.kls, fg, sub, divCol)
                ProfilRow("Status Akademik", pr.st, fg, sub, divCol)
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    Text("Status Bayar", style = MaterialTheme.typography.bodySmall, color = sub, modifier = Modifier.weight(0.4f))
                    val isPaid = pr.isBayar
                    val statusFg = if (isPaid) sageFg else coralFg
                    Row(Modifier.weight(0.6f), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (isPaid) Icons.Rounded.CheckCircle else Icons.Rounded.Warning, null, tint = statusFg, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isPaid) "LUNAS" else "BELUM LUNAS", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = statusFg)
                    }
                }
                HorizontalDivider(thickness = 0.5.dp, color = divCol)
                ProfilRow("Status Foto", pr.statusFoto, fg, sub, divCol, false)
            }
        }
        item("p_pers", "c") {
            val (sageFg, _) = toneColors(ToneKind.OK, dark)
            ProfilSection("Data Pribadi", sageFg, cardBg) { ProfilRow("Jenis Kelamin", pr.jenisKelamin, fg, sub, divCol); ProfilRow("Tempat & Tgl. Lahir", ttl, fg, sub, divCol); ProfilRow("Gol. Darah", pr.golDarah, fg, sub, divCol); ProfilRow("Agama", pr.agama, fg, sub, divCol); ProfilRow("Kewarganegaraan", pr.wargaNegara, fg, sub, divCol); ProfilRow("Status Nikah", pr.marital, fg, sub, divCol); ProfilRow("NIK", pr.nik, fg, sub, divCol); ProfilRow("NISN", pr.nisn, fg, sub, divCol, false) }
        }
        item("p_addr", "c") {
            val (slateFg, _) = toneColors(ToneKind.ACCENT, dark)
            ProfilSection("Kontak & Alamat", slateFg, cardBg) { ProfilRow("Email", pr.email, fg, sub, divCol); ProfilRow("Email Lain", pr.emailLain, fg, sub, divCol); ProfilRow("No. HP", pr.hp, fg, sub, divCol); ProfilRow("Alamat Asal", pr.alamatAsal, fg, sub, divCol); ProfilRow("Kecamatan", pr.kec, fg, sub, divCol); ProfilRow("Kodepos Asal", pr.kodeposAsal, fg, sub, divCol); ProfilRow("Nama Ayah", pr.ayah, fg, sub, divCol); ProfilRow("Nama Ibu", pr.ibu, fg, sub, divCol); ProfilRow("Alamat Ortu", pr.alamatOrtu, fg, sub, divCol, false) }
        }
        item("p_dsn", "c") {
            val (sageFg, _) = toneColors(ToneKind.OK, dark)
            ProfilSection("Dosen Wali", sageFg, cardBg) { ProfilRow("Nama Dosen Wali", pr.dsn, fg, sub, divCol); ProfilRow("NPP Dosen", pr.nppDsn, fg, sub, divCol); ProfilRow("Email Dosen", pr.emailDsn, fg, sub, divCol); ProfilRow("WA Dosen", pr.wa, fg, sub, divCol, false) }
        }
        item("p_out", "l") {
            val (_, coralBg) = toneColors(ToneKind.WARN, dark)
            val (coralFg, _) = toneColors(ToneKind.WARN, dark)
            Box(Modifier.fillMaxWidth().clip(S14).background(coralBg).clickable(onClick = onLogout).padding(vertical = 14.dp), contentAlignment = Alignment.Center) { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Icon(Icons.Rounded.Logout, null, tint = coralFg, modifier = Modifier.size(18.dp)); Text("Keluar / Logout", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = coralFg) } }
        }
    }
}

@Composable private fun Pengaturan(dark: Boolean, nim: String, onNim: (String) -> Unit, pw: String, onPw: (String) -> Unit, rem: Boolean, onRem: (Boolean) -> Unit, log: Boolean, frm: Boolean, onFrm: () -> Unit, enL: Boolean, accounts: List<SavedAcc>, onLog: () -> Unit, onLogout: () -> Unit, onSwitchAcc: (SavedAcc) -> Unit, onAddAcc: (String, String, String) -> Unit, onRemoveAcc: (String) -> Unit) {
    var vis by remember { mutableStateOf(false) }; var showAdd by remember { mutableStateOf(false) }; var nNim by remember { mutableStateOf("") }; var nPw by remember { mutableStateOf("") }; var nLbl by remember { mutableStateOf("") }
    val cardBg = if (dark) OledPalette.DarkCard else OledPalette.LightCard; val activeBg = if (dark) OledPalette.DarkActiveTab else OledPalette.LightActiveTab
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item("sl", "l") { val warnFg = toneColors(ToneKind.WARN, dark).first; Column(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(16.dp)) { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text(if (log) "Akun SiAdin" else "Login Akun SiAdin", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)); Row { if (log) TextButton(onFrm) { Text(if (frm) "Tutup" else "Ganti") }; if (log) TextButton(onLogout) { Text("Logout", color = warnFg) } } }; if (!log || frm) Column(Modifier.padding(top = 8.dp)) { OutlinedTextField(nim, onNim, label = { Text("NIM") }, singleLine = true, shape = S12, modifier = Modifier.fillMaxWidth()); Spacer(Modifier.height(10.dp)); OutlinedTextField(pw, onPw, label = { Text("Password") }, singleLine = true, shape = S12, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), visualTransformation = if (vis) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { IconButton({ vis = !vis }) { Icon(if (vis) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, "Toggle password") } }, modifier = Modifier.fillMaxWidth()); Spacer(Modifier.height(10.dp)); Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Row(verticalAlignment = Alignment.CenterVertically) { Switch(rem, onRem, colors = SwitchDefaults.colors(checkedBorderColor = Color.Transparent, uncheckedBorderColor = Color.Transparent), thumbContent = { Box(Modifier.size(16.dp)) }); Spacer(Modifier.width(8.dp)); Text("Remember me") }; Button(onLog, enabled = enL, shape = SPill, contentPadding = PaddingValues(24.dp, 10.dp)) { Text("Login") } } } } }
        item("ma_hdr", "h") { Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) { Text("Akun Tersimpan (${accounts.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)); FilledTonalButton({ nNim = ""; nPw = ""; nLbl = ""; showAdd = true }, shape = S12) { Icon(Icons.Rounded.PersonAdd, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Tambah Akun") } } }
        if (accounts.isEmpty()) item("ma_empty", "e") { Empty(dark, "Belum ada akun tersimpan.") } else items(accounts, key = { it.nim }, contentType = { "acc_item" }) { acc -> val warnFg = toneColors(ToneKind.WARN, dark).first; val active = log && nim.trim().equals(acc.nim, true); Row(Modifier.fillMaxWidth().clip(S16).background(cardBg).padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text(acc.label.ifBlank { acc.nim }, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis); if (active) PillChip("AKTIF", ToneKind.OK, dark) }; Text(acc.nim, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }; if (!active) TextButton({ onSwitchAcc(acc) }) { Text("Pakai") }; IconButton({ onRemoveAcc(acc.nim) }) { Icon(Icons.Rounded.DeleteOutline, "Hapus akun", tint = warnFg) } } }
        item("dev_info", "dev") {
            val context = LocalContext.current
            val sub = MaterialTheme.colorScheme.onSurfaceVariant
            val fg = MaterialTheme.colorScheme.onSurface
            val devAvatarUrl = "https://avatars.githubusercontent.com/u/171216517?v=4"
            var devBmp by remember { mutableStateOf(FotoCache[devAvatarUrl]) }
            LaunchedEffect(devAvatarUrl) {
                if (devBmp == null) {
                    devBmp = withContext(Dispatchers.IO) { fetchBmp("micellino_avatar", devAvatarUrl) }
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    "Developer",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = sub
                )
                Row(
                    Modifier
                        .clickable {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/micellino"))
                                context.startActivity(intent)
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val img = devBmp
                    if (img != null) {
                        Image(
                            bitmap = img.asImageBitmap(),
                            contentDescription = "micellino avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (dark) OledPalette.DarkChip else OledPalette.LightChip),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("M", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = fg)
                        }
                    }
                    Text(
                        "micellino",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = sub
                    )
                }
            }
        }
    }
    if (showAdd) AlertDialog({ showAdd = false }, confirmButton = { Button({ onAddAcc(nNim, nPw, nLbl); showAdd = false }) { Text("Simpan & Login") } }, containerColor = cardBg, dismissButton = { TextButton({ showAdd = false }) { Text("Batal") } }, title = { Text("Tambah Akun SiAdin") }, text = { Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { OutlinedTextField(nLbl, { nLbl = it }, label = { Text("Label / Nama (opsional)") }, singleLine = true, shape = S12, modifier = Modifier.fillMaxWidth()); OutlinedTextField(nNim, { nNim = it }, label = { Text("NIM") }, singleLine = true, shape = S12, modifier = Modifier.fillMaxWidth()); OutlinedTextField(nPw, { nPw = it }, label = { Text("Password") }, singleLine = true, shape = S12, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth()) } })
}

@Composable private fun IRow(l: String, v: String, fg: Color) = Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.SpaceBetween) { Text(l, style = MaterialTheme.typography.bodySmall, color = fg.copy(alpha = 0.7f), modifier = Modifier.weight(0.42f)); Text(v, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = fg, textAlign = TextAlign.End, modifier = Modifier.weight(0.58f)) }
@Composable private fun Empty(dark: Boolean, msg: String) = Box(Modifier.fillMaxWidth().clip(S14).background(if (dark) OledPalette.DarkCard else OledPalette.LightCard).padding(16.dp)) { Text(msg, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }

class SiAdinClient(private val nim: String, private val password: String, private val activeConnection: AtomicReference<HttpURLConnection?>? = null) {
    private var token: String? = null; private var expTsMs: Long = 0
    companion object {
        const val BASE_URL = "https://api.dinus.ac.id/api/v1/siadin"
        private const val CONNECT_TIMEOUT_MS = 5000
        private const val READ_TIMEOUT_MS = 8000
        val CORE_ENDPOINTS = arrayOf("profile", "get-sisa-masa-studi", "get-krs", "get-krs-online", "get-krs-online-matr", "get-krs-online-sa")
        val SECONDARY_ENDPOINTS = arrayOf("get-khs", "get-grafik", "get-jadwal-uts", "get-jadwal-uas", "get-tagihan", "get-info-pembayaranweb", "get-log-bimbingan", "get-krs-lalu")
        val KATEGORI_ENDPOINTS = arrayOf("get-krs-online" to "absensi-online", "get-krs-online-matr" to "absensi-online-matr", "get-krs-online-sa" to "absensi-online-sa")
    }
    @Synchronized fun clearSession() {
        token = null
        expTsMs = 0
        runCatching {
            val cm = java.net.CookieHandler.getDefault()
            if (cm is java.net.CookieManager) {
                cm.cookieStore.removeAll()
            }
            android.webkit.CookieManager.getInstance().removeAllCookies(null)
            android.webkit.CookieManager.getInstance().flush()
        }
    }
    @Synchronized fun login() {
        if (token != null && System.currentTimeMillis() < expTsMs) return
        clearSession()
        val tk = exec("POST", "login", JSONObject().put("username", nim).put("password", password).toString(), false).optJSONObject("data")?.optString("access_token").orEmpty()
        if (tk.isEmpty()) {
            clearSession()
            throw Exception("Token tidak ditemukan")
        }
        token = tk
        expTsMs = System.currentTimeMillis() + 3300000L
    }
    fun request(method: String, endpoint: String, jsonBody: String? = null): JSONObject {
        if (token == null || System.currentTimeMillis() >= expTsMs) {
            runCatching { login() }
        }
        return try {
            exec(method, endpoint, jsonBody, true)
        } catch (_: Unauth) {
            clearSession()
            runCatching { login() }
            exec(method, endpoint, jsonBody, true)
        }
    }
    suspend fun getCoreInfo(): Map<String, JSONObject> = coroutineScope {
        CORE_ENDPOINTS.map { ep ->
            async(Dispatchers.IO) {
                ep to try { request("GET", ep) } catch (e: Exception) { JSONObject().put("error", e.message ?: "Error") }
            }
        }.awaitAll().toMap()
    }
    suspend fun getSecondaryInfo(): Map<String, JSONObject> = coroutineScope {
        val result = mutableMapOf<String, JSONObject>()
        for (batch in SECONDARY_ENDPOINTS.toList().chunked(4)) {
            val deferreds = batch.map { ep ->
                async(Dispatchers.IO) {
                    ep to try { request("GET", ep) } catch (e: Exception) { JSONObject().put("error", e.message ?: "Error") }
                }
            }
            result.putAll(deferreds.awaitAll().toMap())
        }
        result
    }
    private fun exec(m: String, ep: String, jb: String?, auth: Boolean): JSONObject {
        val c = (URL("$BASE_URL/$ep").openConnection() as HttpURLConnection).apply {
            requestMethod = m
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json, text/plain, */*")
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Accept-Encoding", "gzip, deflate, br")
            setRequestProperty("Accept-Language", "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7")
            setRequestProperty("Connection", "keep-alive")
            setRequestProperty("Origin", "https://mhs.dinus.ac.id")
            setRequestProperty("Referer", "https://mhs.dinus.ac.id/")
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile; rv:128.0) Gecko/128.0 Firefox/128.0")
            if (auth && token != null) setRequestProperty("Authorization", "Bearer $token")
        }
        activeConnection?.set(c)
        return try {
            if (!jb.isNullOrEmpty()) { c.doOutput = true; c.outputStream.use { it.write(jb.toByteArray(StandardCharsets.UTF_8)) } }
            val cd = c.responseCode
            if (cd == 401 && auth) throw Unauth()
            val encoding = c.contentEncoding
            val isGzip = encoding != null && encoding.lowercase(Locale.US).contains("gzip")
            val rawStream = if (cd in 200..299) c.inputStream else c.errorStream
            val raw = rawStream?.use { input ->
                val wrapped = if (isGzip) java.util.zip.GZIPInputStream(input) else input
                BufferedReader(InputStreamReader(wrapped, StandardCharsets.UTF_8)).readText()
            }.orEmpty()
            if (cd == 204) JSONObject().put("code", 204).put("data", JSONArray())
            else if (cd !in 200..299) throw Exception("HTTP $cd" + (runCatching { JSONObject(raw).optString("message").takeIf { it.isNotBlank() }?.let { " - $it" } }.getOrNull() ?: ""))
            else JSONObject(raw)
        } finally {
            runCatching { c.inputStream?.close() }
            runCatching { c.errorStream?.close() }
            activeConnection?.compareAndSet(c, null)
        }
    }
    private class Unauth : Exception()
}

object CryptoUtils {
    private const val KEY_ALIAS = "absenin_secure_key_v1"
    private const val ANDROID_KEYSTORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_SIZE = 12
    private const val TAG_SIZE = 128

    private fun getOrCreateKey(): javax.crypto.SecretKey {
        val ks = java.security.KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return try {
            (ks.getKey(KEY_ALIAS, null) as? javax.crypto.SecretKey) ?: generateKey(ks)
        } catch (_: Exception) {
            generateKey(ks)
        }
    }

    private fun generateKey(ks: java.security.KeyStore): javax.crypto.SecretKey {
        runCatching { ks.deleteEntry(KEY_ALIAS) }
        val kgen = javax.crypto.KeyGenerator.getInstance(android.security.keystore.KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = android.security.keystore.KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or android.security.keystore.KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .setRandomizedEncryptionRequired(true)
            .build()

        kgen.init(spec)
        return kgen.generateKey()
    }

    fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""
        return runCatching {
            val cipher = javax.crypto.Cipher.getInstance(TRANSFORMATION)
            cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = cipher.iv ?: return ""
            val cipherText = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            val combined = ByteArray(iv.size + cipherText.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
            android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP)
        }.getOrElse {
            runCatching {
                val ks = java.security.KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
                generateKey(ks)
                val cipher = javax.crypto.Cipher.getInstance(TRANSFORMATION)
                cipher.init(javax.crypto.Cipher.ENCRYPT_MODE, getOrCreateKey())
                val iv = cipher.iv ?: return ""
                val cipherText = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
                val combined = ByteArray(iv.size + cipherText.size)
                System.arraycopy(iv, 0, combined, 0, iv.size)
                System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
                android.util.Base64.encodeToString(combined, android.util.Base64.NO_WRAP)
            }.getOrDefault("")
        }
    }

    fun decrypt(encryptedText: String): String {
        if (encryptedText.isEmpty()) return ""
        return runCatching {
            val combined = android.util.Base64.decode(encryptedText, android.util.Base64.NO_WRAP)
            if (combined.size <= IV_SIZE) return ""
            val iv = ByteArray(IV_SIZE)
            val cipherText = ByteArray(combined.size - IV_SIZE)
            System.arraycopy(combined, 0, iv, 0, IV_SIZE)
            System.arraycopy(combined, IV_SIZE, cipherText, 0, cipherText.size)

            val cipher = javax.crypto.Cipher.getInstance(TRANSFORMATION)
            val spec = javax.crypto.spec.GCMParameterSpec(TAG_SIZE, iv)
            cipher.init(javax.crypto.Cipher.DECRYPT_MODE, getOrCreateKey(), spec)
            String(cipher.doFinal(cipherText), StandardCharsets.UTF_8)
        }.getOrElse { "" }
    }
}

object SecurityUtils {
    // Deteksi Root Senyap (Silent Root Detection)
    // Memeriksa binary su dan build tags secara senyap tanpa menampilkan dialog pengganggu
    fun isRootedSilent(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )
        for (p in paths) {
            if (File(p).exists()) return true
        }
        val buildTags = Build.TAGS
        if (buildTags != null && buildTags.contains("test-keys")) return true
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("/system/xbin/which", "su"))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val line = reader.readLine()
            process.destroy()
            line != null
        } catch (_: Exception) {
            false
        }
    }
}