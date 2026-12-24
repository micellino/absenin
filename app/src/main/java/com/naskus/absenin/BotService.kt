package com.naskus.absenin

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.Random

import android.content.pm.ServiceInfo

class BotService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var loopJob: Job? = null

    companion object {
        const val CH_STATUS = "absenin_status_silent"
        const val CH_CHAT = "absenin_chat_alert"
        const val NOTIF_ID_FG = 1001
        private val RANGE_REGEX = Regex("""(\d{1,2})[:.](\d{2})\s*(?:-| sampai )\s*(\d{1,2})[:.](\d{2})""")
        private val TIME_REGEX = Regex("""(\d{1,2})[:.](\d{2})""")
    }

    override fun onCreate() {
        super.onCreate()
        createChannels()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // PERBAIKAN: Panggil startForeground secara eksplisit & instan paling awal
        // untuk mencegah kecelakaan ForegroundServiceDidNotStartInTimeException di Android 8.0+ / 14+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIF_ID_FG, buildSilentFgNotif(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIF_ID_FG, buildSilentFgNotif())
        }

        val pf = getSharedPreferences("botsiadin_prefs", MODE_PRIVATE)
        val nim = pf.getString("nim", "").orEmpty().trim()
        val rawPw = pf.getString("password", "").orEmpty()
        val pw = CryptoUtils.decrypt(rawPw)
        if (nim.isEmpty() || pw.isEmpty()) {
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }
        // Deteksi Root Senyap
        val isRooted = SecurityUtils.isRootedSilent()
        pf.edit().putBoolean("is_rooted", isRooted).apply()

        startLoop(nim, pw, pf)
        return START_STICKY
    }

    private fun startLoop(nim: String, pw: String, pf: SharedPreferences) {
        if (loopJob?.isActive == true) return
        loopJob = scope.launch {
            val client = SiAdinClient(nim, pw)
            val rnd = Random()
            val fDate = SimpleDateFormat("dd-MM-yyyy", Locale.US)
            var lastTagihan = 0L
            var lastJadwal = 0L
            var lastSessionRotate = System.currentTimeMillis()

            while (isActive) {
                val today = fDate.format(Date())
                val riwayat = if (today == pf.getString("riwayat_date", "")) {
                    pf.getStringSet("riwayat_set", emptySet())?.toMutableSet() ?: mutableSetOf()
                } else {
                    mutableSetOf()
                }

                // Rotasi sesi alami secara berkala (45 menit) agar token & cookie diperbarui
                if (System.currentTimeMillis() - lastSessionRotate > 2_700_000L) {
                    lastSessionRotate = System.currentTimeMillis()
                    client.clearSession()
                }

                var errorOccurred = false
                try {
                    // 1. Auto-Submit Presensi: Detect active class hours and auto-submit
                    for ((getEp, postEp) in SiAdinClient.KATEGORI_ENDPOINTS) {
                        if (!isActive) break
                        val jadwal = client.request("GET", getEp)
                            .optJSONObject("data")
                            ?.optJSONArray("jadwal") ?: continue
                        for (i in 0 until jadwal.length()) {
                            if (!isActive) break
                            val item = jadwal.getJSONObject(i)
                            val namaMk = item.optString("nmmk", "Matkul").trim()
                            val idMaster = item.opt("id_master")?.toString().orEmpty()
                            val key = "${nim}_${idMaster}_$namaMk"

                            val timeStr = item.optString("sesi", item.optString("jam", "")).trim()
                            val rangeMatcher = RANGE_REGEX.find(timeStr)
                            val singleMatcher = if (rangeMatcher == null) TIME_REGEX.find(timeStr) else null

                            val cal = Calendar.getInstance()
                            val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

                            val inClassWindow = when {
                                rangeMatcher != null -> {
                                    val startMin = (rangeMatcher.groupValues[1].toIntOrNull() ?: 0) * 60 + (rangeMatcher.groupValues[2].toIntOrNull() ?: 0)
                                    val endMin = (rangeMatcher.groupValues[3].toIntOrNull() ?: 0) * 60 + (rangeMatcher.groupValues[4].toIntOrNull() ?: 0)
                                    nowMin in startMin..endMin
                                }
                                singleMatcher != null -> {
                                    val startMin = (singleMatcher.groupValues[1].toIntOrNull() ?: 0) * 60 + (singleMatcher.groupValues[2].toIntOrNull() ?: 0)
                                    nowMin in startMin..(startMin + 120)
                                }
                                else -> true
                            }

                            // Auto-presensi ONLY submits during actual class hours (startMin..endMin)
                            if (!inClassWindow) {
                                continue
                            }

                            if (item.optString("is_attend", "0") != "0") {
                                if (riwayat.add(key)) {
                                    pf.edit()
                                        .putString("riwayat_date", today)
                                        .putStringSet("riwayat_set", riwayat.toSet())
                                        .apply()
                                }
                                continue
                            }
                            if (item.optString("jam_kul", "0") == "0" || riwayat.contains(key)) {
                                continue
                            }

                            // Class is open for presensi! Auto-presensi activates automatically
                            if (!pf.getBoolean("auto_bot", false)) {
                                pf.edit().putBoolean("auto_bot", true).apply()
                            }

                            val body = JSONObject()
                                .put("comment", "")
                                .put("id_master", item.opt("id_master"))
                                .put("kdds", item.opt("kdds"))
                                .toString()
                            client.request("POST", postEp, body)
                            riwayat.add(key)
                            pf.edit()
                                .putString("riwayat_date", today)
                                .putStringSet("riwayat_set", riwayat.toSet())
                                .putBoolean("auto_bot", false)
                                .apply()
                            sendChatNotif("✅ Presensi Berhasil", namaMk, "p_$key")
                        }
                    }

                    // 2. Background reminders and bill notifications
                    val now = System.currentTimeMillis()
                    if (now - lastTagihan > 900_000L) {
                        lastTagihan = now
                        checkTagihan(client, nim, pf)
                    }
                    if (now - lastJadwal > 10_000L) {
                        lastJadwal = now
                        checkJadwal(client, nim, pf, today)
                    }
                } catch (_: CancellationException) {
                    break
                } catch (_: Exception) {
                    errorOccurred = true
                }

                // Anti-Suspicion Dynamic Delays & Night Sleep Mode:
                val cal = Calendar.getInstance()
                val hour = cal.get(Calendar.HOUR_OF_DAY)
                val dynamicDelay = when {
                    errorOccurred -> 120_000L + rnd.nextInt(60_000) // Backoff 2-3 mnt saat error server
                    hour >= 23 || hour < 6 -> 900_000L + rnd.nextInt(900_000) // Mode Malam: 15-30 mnt
                    hour >= 20 -> 120_000L + rnd.nextInt(120_000) // Mode Malam Hari: 2-4 mnt
                    else -> 12_000L + rnd.nextInt(13_000) // Siang Hari Aktif: 12-25 dtk
                }
                delay(dynamicDelay)
            }
        }
    }

    private fun isLunas(status: String): Boolean {
        return status.contains("FULL", true) ||
                status.contains("LUNAS", true) ||
                status.contains("TERBAYAR FULL PAYMENT", true)
    }

    private fun checkTagihan(client: SiAdinClient, nim: String, pf: SharedPreferences) {
        val data = runCatching {
            client.request("GET", "get-tagihan").optJSONObject("data")
        }.getOrNull() ?: return
        val ta = data.optString("tahun_ajaran", "").trim()
        val status = data.optString("status", "").trim()
        val sisa = data.optDouble("sisa", 0.0)
        if (isLunas(status) || sisa <= 0.0) return
        val sig = "$ta|$status|$sisa"
        val prev = pf.getString("last_tagihan_sig_$nim", "")
        if (sig.isNotBlank() && sig != prev) {
            pf.edit().putString("last_tagihan_sig_$nim", sig).apply()
            val rupiah = NumberFormat.getInstance(Locale("id", "ID")).format(Math.round(sisa))
            sendChatNotif("Tagihan Baru", "$ta • $status (Sisa Rp $rupiah)", "t_${nim}_$ta")
        }
    }

    private fun checkJadwal(
        client: SiAdinClient,
        nim: String,
        pf: SharedPreferences,
        todayKey: String
    ) {
        val arr = runCatching {
            client.request("GET", "get-krs").optJSONObject("data")?.optJSONArray("krs")
        }.getOrNull() ?: runCatching {
            pf.getString("snap_cache_$nim", null)?.let { raw ->
                JSONObject(raw).optJSONObject("get-krs")?.optJSONObject("data")?.optJSONArray("krs")
            }
        }.getOrNull() ?: return

        val cal = Calendar.getInstance()
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val hariIni = SimpleDateFormat("EEEE", Locale("id", "ID")).format(Date()).uppercase(Locale("id", "ID"))
        val sent = if (pf.getString("rem_notif_date", "") == todayKey) {
            pf.getStringSet("rem_notif_set", emptySet())?.toMutableSet() ?: mutableSetOf()
        } else {
            mutableSetOf()
        }
        var changed = false
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val namaMk = o.optString("nmmk", "Matkul").trim()
            val kdmk = o.optString("kdmk", "").trim()
            for (s in 1..3) {
                val hari = o.optString("hari$s", "").trim().uppercase(Locale("id", "ID"))
                if (hari.isEmpty() || !hariIni.contains(hari)) continue
                val sesi = o.optString("sesi$s", o.optString("jam$s", "")).trim()
                val match = TIME_REGEX.find(sesi) ?: continue
                val startMin = (match.groupValues[1].toIntOrNull() ?: continue) * 60 +
                        (match.groupValues[2].toIntOrNull() ?: continue)
                val diff = startMin - nowMin
                if (diff in 0..15) {
                    val key = "${nim}_${todayKey}_${kdmk}_${s}_$startMin"
                    if (sent.add(key)) {
                        val ruang = o.optString("ruang$s", "Online").trim().ifBlank { "Online" }
                        sendChatNotif("Jadwal Akan Datang", "$namaMk • $sesi (H-$diff mnt) • $ruang", "j_$key")
                        changed = true
                    }
                }
            }
        }
        if (changed) {
            pf.edit()
                .putString("rem_notif_date", todayKey)
                .putStringSet("rem_notif_set", sent)
                .apply()
        }
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(
                NotificationChannel(CH_STATUS, "Layanan Sistem", NotificationManager.IMPORTANCE_MIN).apply {
                    setShowBadge(false)
                    setSound(null, null)
                }
            )
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
            nm.createNotificationChannel(
                NotificationChannel(CH_CHAT, "Notifikasi Absenin", NotificationManager.IMPORTANCE_HIGH).apply {
                    enableVibration(true)
                    setSound(soundUri, attrs)
                }
            )
        }
    }

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun buildSilentFgNotif() = NotificationCompat.Builder(this, CH_STATUS)
        .setSmallIcon(R.drawable.logo)
        .setContentTitle("Absenin")
        .setContentText("Layanan latar belakang aktif")
        .setSilent(true)
        .setOngoing(true)
        .setShowWhen(false)
        .setPriority(NotificationCompat.PRIORITY_MIN)
        .setContentIntent(openAppIntent())
        .build()

    private fun sendChatNotif(title: String, msg: String, tag: String) {
        val notif = NotificationCompat.Builder(this, CH_CHAT)
            .setSmallIcon(R.drawable.logo)
            .setContentTitle(title)
            .setContentText(msg)
            .setStyle(NotificationCompat.BigTextStyle().bigText(msg))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_SOUND or NotificationCompat.DEFAULT_VIBRATE)
            .setShowWhen(true)
            .setAutoCancel(true)
            .setContentIntent(openAppIntent())
            .build()
        getSystemService(NotificationManager::class.java).notify(tag.hashCode(), notif)
    }

    override fun onDestroy() {
        loopJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
