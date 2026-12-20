package com.zikri.islamicapp.util

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.core.content.ContextCompat
import com.zikri.islamicapp.R
import com.zikri.islamicapp.data.IstighfarState
import com.zikri.islamicapp.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.Calendar
import java.util.Locale

// ---------------------------------------------------------------------------
// Reciters & audio URLs
// ---------------------------------------------------------------------------

data class Reciter(
    val id: String,
    val ar: String,
    val en: String,
    val surahId: String,
    val ayahFolder: String?
)

val RECITERS = listOf(
    Reciter("alafasy", "مشاري العفاسي", "Mishary Alafasy", "ar.alafasy", "Alafasy_128kbps"),
    Reciter("dosari", "ياسر الدوسري", "Yasser Al-Dosari", "ar.yasseraldossari", "Yasser_Ad-Dussary_128kbps"),
    Reciter("luhaidan", "محمد اللحيدان", "Muhammad Al-Luhaidan", "ar.muhammadalluhaidan", null),
    Reciter("minshawi", "محمد صديق المنشاوي", "Muhammad Siddiq Al-Minshawi", "ar.muhammadsiddiqalminshawimujawwad", "Minshawy_Murattal_128kbps"),
    Reciter("abdulbasit", "عبد الباسط عبد الصمد", "Abdul Basit (Murattal)", "ar.abdulbasitmurattal", null),
    Reciter("maher", "ماهر المعيقلي", "Maher Al-Muaiqly", "ar.mahermuaiqly", "MaherAlMuaiqly128kbps"),
    Reciter("sudais", "عبد الرحمن السديس", "Abdurrahman As-Sudais", "ar.abdurrahmaansudais", "Abdurrahmaan_As-Sudais_192kbps"),
    Reciter("husary", "محمود خليل الحصري", "Mahmoud Khalil Al-Husary", "ar.husary", "Husary_128kbps")
)

fun reciterById(id: String): Reciter = RECITERS.firstOrNull { it.id == id } ?: RECITERS[0]

fun surahAudioUrl(r: Reciter, surah: Int): String =
    "https://cdn.islamic.network/quran/audio-surah/128/${r.surahId}/$surah.mp3"

fun ayahAudioUrl(r: Reciter, surah: Int, ayah: Int): String? {
    val folder = r.ayahFolder ?: return null
    return "https://everyayah.com/data/$folder/${"%03d".format(surah)}${"%03d".format(ayah)}.mp3"
}

fun surahAudioFile(context: Context, reciterId: String, surah: Int): File =
    File(File(context.filesDir, "audio"), "surah_${reciterId}_$surah.mp3")

data class AudioUiState(
    val playing: Boolean = false,
    val loading: Boolean = false,
    val prepared: Boolean = false,
    val position: Int = 0,
    val duration: Int = 0,
    val title: String = "",
    val sourceKey: String = "",
    val error: String? = null
)

class QuranAudioController(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var player: MediaPlayer? = null
    private var progressJob: Job? = null
    private val _state = MutableStateFlow(AudioUiState())
    val state: StateFlow<AudioUiState> = _state.asStateFlow()

    var onCompletion: (() -> Unit)? = null
    var onError: ((String) -> Unit)? = null

    fun play(sourceKey: String, source: String, title: String, speed: Float, startMs: Int = 0) {
        stopInternal()
        _state.value = AudioUiState(loading = true, title = title, sourceKey = sourceKey)
        try {
            val mp = MediaPlayer()
            player = mp
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(source)
            mp.setOnPreparedListener { p ->
                try {
                    p.playbackParams = p.playbackParams.setSpeed(speed)
                } catch (_: Throwable) {
                }
                if (startMs > 0) {
                    try {
                        p.seekTo(startMs)
                    } catch (_: Throwable) {
                    }
                }
                p.start()
                _state.value = _state.value.copy(
                    loading = false,
                    prepared = true,
                    playing = true,
                    duration = runCatching { p.duration }.getOrDefault(0).coerceAtLeast(0)
                )
                startProgress()
            }
            mp.setOnCompletionListener { p ->
                _state.value = _state.value.copy(
                    playing = false,
                    position = runCatching { p.duration }.getOrDefault(0).coerceAtLeast(0)
                )
                onCompletion?.invoke()
            }
            mp.setOnErrorListener { _, what, _ ->
                _state.value = _state.value.copy(loading = false, playing = false, error = "Audio error ($what)")
                onError?.invoke("Audio error ($what)")
                true
            }
            mp.prepareAsync()
        } catch (t: Throwable) {
            _state.value = AudioUiState(error = t.message ?: "Audio error")
            onError?.invoke(t.message ?: "Audio error")
        }
    }

    fun toggle() {
        val p = player ?: return
        try {
            if (p.isPlaying) {
                p.pause()
                _state.value = _state.value.copy(playing = false)
            } else {
                p.start()
                _state.value = _state.value.copy(playing = true)
                startProgress()
            }
        } catch (_: Throwable) {
        }
    }

    fun seekTo(ms: Int) {
        try {
            player?.seekTo(ms)
            _state.value = _state.value.copy(position = ms)
        } catch (_: Throwable) {
        }
    }

    fun setSpeed(speed: Float) {
        try {
            val p = player ?: return
            p.playbackParams = p.playbackParams.setSpeed(speed)
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        stopInternal()
        _state.value = AudioUiState()
    }

    private fun stopInternal() {
        progressJob?.cancel()
        progressJob = null
        try {
            player?.stop()
        } catch (_: Throwable) {
        }
        try {
            player?.release()
        } catch (_: Throwable) {
        }
        player = null
    }

    private fun startProgress() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val p = player ?: break
                try {
                    _state.value = _state.value.copy(
                        position = p.currentPosition.coerceAtLeast(0),
                        duration = p.duration.coerceAtLeast(0)
                    )
                } catch (_: Throwable) {
                }
                delay(300)
            }
        }
    }

    fun release() {
        stopInternal()
    }

    companion object {
        suspend fun downloadFile(url: String, dest: File, onProgress: (Int) -> Unit = {}): Boolean =
            withContext(Dispatchers.IO) {
                var conn: HttpURLConnection? = null
                try {
                    conn = (URL(url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 20000
                        readTimeout = 30000
                        instanceFollowRedirects = true
                    }
                    conn.connect()
                    if (conn.responseCode !in 200..299) return@withContext false
                    val total = conn.contentLength
                    dest.parentFile?.mkdirs()
                    val tmp = File(dest.parentFile, dest.name + ".part")
                    conn.inputStream.use { input ->
                        tmp.outputStream().use { out ->
                            val buf = ByteArray(16 * 1024)
                            var done = 0L
                            var lastPct = -1
                            while (true) {
                                val r = input.read(buf)
                                if (r < 0) break
                                out.write(buf, 0, r)
                                done += r
                                if (total > 0) {
                                    val pct = ((done * 100) / total).toInt()
                                    if (pct != lastPct) {
                                        lastPct = pct
                                        onProgress(pct)
                                    }
                                }
                            }
                        }
                    }
                    if (dest.exists()) dest.delete()
                    val ok = tmp.renameTo(dest)
                    if (ok) onProgress(100)
                    ok
                } catch (_: Throwable) {
                    false
                } finally {
                    try {
                        conn?.disconnect()
                    } catch (_: Throwable) {
                    }
                }
            }
    }
}

// ---------------------------------------------------------------------------
// Text-to-speech for adhkar / hadith / names
// ---------------------------------------------------------------------------

class TtsController(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false
    private var pending: Triple<String, String, String>? = null
    private val _speaking = MutableStateFlow<String?>(null)
    val speaking: StateFlow<String?> = _speaking.asStateFlow()
    private val _error = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val error = _error.asSharedFlow()

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {}
                        override fun onDone(utteranceId: String?) {
                            if (_speaking.value == utteranceId) _speaking.value = null
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (_speaking.value == utteranceId) _speaking.value = null
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (_speaking.value == utteranceId) _speaking.value = null
                        }
                    })
                    pending?.let { p ->
                        pending = null
                        speak(p.first, p.second, p.third)
                    }
                }
            }
        } catch (_: Throwable) {
            tts = null
        }
    }

    fun speak(id: String, text: String, lang: String) {
        if (!ready) {
            pending = Triple(id, text, lang)
            return
        }
        val engine = tts ?: run {
            _error.tryEmit("tts_unavailable")
            return
        }
        try {
            engine.stop()
            val locale = if (lang == "en") Locale.US else Locale("ar")
            val res = engine.setLanguage(locale)
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                _speaking.value = null
                _error.tryEmit(if (lang == "en") "tts_en_unavailable" else "tts_ar_unavailable")
                return
            }
            engine.setSpeechRate(if (lang == "en") 0.95f else 0.85f)
            engine.setPitch(1f)
            val params = Bundle().apply { putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, id) }
            _speaking.value = id
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, id)
        } catch (_: Throwable) {
            _speaking.value = null
            _error.tryEmit("tts_unavailable")
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Throwable) {
        }
        _speaking.value = null
    }

    fun release() {
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
        ready = false
    }
}

// ---------------------------------------------------------------------------
// Notifications, alarms & reminders
// ---------------------------------------------------------------------------

object NotificationHelper {
    const val CH_PRAYER_SOUND = "zikri_prayer_sound"
    const val CH_PRAYER_SILENT = "zikri_prayer_silent"
    const val CH_REMINDERS = "zikri_reminders"
    const val CH_COMMUNITY = "zikri_community"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (nm.getNotificationChannel(CH_REMINDERS) != null) return
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val prayerSound = NotificationChannel(CH_PRAYER_SOUND, "أذان الصلاة", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "تنبيهات مواقيت الصلاة"
            setSound(
                soundUri,
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
            )
            enableVibration(true)
        }
        val prayerSilent = NotificationChannel(CH_PRAYER_SILENT, "تنبيهات الصلاة (صامت)", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)
            enableVibration(true)
        }
        val reminders = NotificationChannel(CH_REMINDERS, "الأذكار والتذكيرات", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "تذكيرات الأذكار والاستغفار والختمة والمحتوى اليومي"
        }
        val community = NotificationChannel(CH_COMMUNITY, "المجتمع", NotificationManager.IMPORTANCE_DEFAULT)
        nm.createNotificationChannels(listOf(prayerSound, prayerSilent, reminders, community))
    }

    fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun show(context: Context, id: Int, channel: String, title: String, body: String) {
        ensureChannels(context)
        if (!canNotify(context)) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent()
        launch.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        val pi = PendingIntent.getActivity(
            context, id, launch,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) Notification.Builder(context, channel)
        else @Suppress("DEPRECATION") Notification.Builder(context)
        val n = builder
            .setSmallIcon(R.drawable.ic_stat_zikri)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(Notification.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        try {
            nm.notify(id, n)
        } catch (_: Throwable) {
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: return
        val body = intent.getStringExtra("body") ?: ""
        val channel = intent.getStringExtra("channel") ?: NotificationHelper.CH_REMINDERS
        val id = intent.getIntExtra("nid", 4000)
        NotificationHelper.show(context, id, channel, title, body)
    }
}

object ReminderScheduler {
    private const val PRAYER_BASE = 2000
    private const val DAILY_BASE = 3000
    private const val PRAYER_NOTIF_BASE = 2100
    private const val DAILY_NOTIF_BASE = 3100

    private fun pending(context: Context, code: Int, title: String, body: String, channel: String, nid: Int): PendingIntent {
        val i = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("title", title)
            putExtra("body", body)
            putExtra("channel", channel)
            putExtra("nid", nid)
        }
        return PendingIntent.getBroadcast(
            context, code, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleAt(context: Context, am: AlarmManager, code: Int, triggerAt: Long, title: String, body: String, channel: String, nid: Int) {
        try {
            val pi = pending(context, code, title, body, channel, nid)
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } catch (_: Throwable) {
        }
    }

    private fun scheduleDaily(context: Context, am: AlarmManager, code: Int, hour: Int, minute: Int, title: String, body: String, channel: String, nid: Int) {
        try {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            val pi = pending(context, code, title, body, channel, nid)
            am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi)
        } catch (_: Throwable) {
        }
    }

    private fun cancel(context: Context, am: AlarmManager, code: Int) {
        try {
            val i = Intent(context, ReminderReceiver::class.java)
            val pi = PendingIntent.getBroadcast(context, code, i, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
            if (pi != null) {
                am.cancel(pi)
                pi.cancel()
            }
        } catch (_: Throwable) {
        }
    }

    fun reschedule(context: Context, s: Settings, ist: IstighfarState) {
        NotificationHelper.ensureChannels(context)
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        for (code in PRAYER_BASE until PRAYER_BASE + 70) cancel(context, am, code)
        for (code in DAILY_BASE until DAILY_BASE + 10) cancel(context, am, code)
        val lang = s.lang
        val chPrayer = if (s.adhanSound == "silent") NotificationHelper.CH_PRAYER_SILENT else NotificationHelper.CH_PRAYER_SOUND
        val lat = s.lat
        val lon = s.lon
        if (s.notifPrayer && lat != null && lon != null) {
            val method = PrayerCalc.method(s.calcMethod)
            val tz = PrayerCalc.localTimezoneHours()
            val now = System.currentTimeMillis()
            for (dayOffset in 0..6) {
                val dayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
                val y = dayCal.get(Calendar.YEAR)
                val m = dayCal.get(Calendar.MONTH) + 1
                val d = dayCal.get(Calendar.DAY_OF_MONTH)
                val t = PrayerCalc.compute(y, m, d, lat, lon, tz, method, s.asrHanafi)
                val prayers = listOf(
                    "fajr" to t.fajr, "dhuhr" to t.dhuhr, "asr" to t.asr, "maghrib" to t.maghrib, "isha" to t.isha
                )
                prayers.forEachIndexed { idx, (key, hours) ->
                    val trig = Calendar.getInstance().apply {
                        set(Calendar.YEAR, y)
                        set(Calendar.MONTH, m - 1)
                        set(Calendar.DAY_OF_MONTH, d)
                        val totalMin = ((hours * 60.0).toInt() + 1440) % 1440
                        set(Calendar.HOUR_OF_DAY, totalMin / 60)
                        set(Calendar.MINUTE, totalMin % 60)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    if (trig.timeInMillis > now + 5000) {
                        val nameAr = prayerNameAr(key)
                        val nameEn = prayerNameEn(key)
                        val title = if (lang == "en") "Prayer time: $nameEn" else "حان وقت صلاة $nameAr"
                        val body = if (lang == "en") "It is time for $nameEn prayer (${AppUtil.formatTime(hours, "en")})."
                        else "حان وقت صلاة $nameAr (${AppUtil.formatTime(hours, "ar")})."
                        scheduleAt(context, am, PRAYER_BASE + dayOffset * 10 + idx, trig.timeInMillis, title, body, chPrayer, PRAYER_NOTIF_BASE + idx)
                    }
                }
            }
        }
        if (s.notifAdhkar) {
            if (lang == "en") {
                scheduleDaily(context, am, DAILY_BASE + 1, 7, 0, "Morning Adhkar", "Start your day with the remembrance of Allah.", NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 1)
                scheduleDaily(context, am, DAILY_BASE + 2, 18, 30, "Evening Adhkar", "Protect your evening with the remembrance of Allah.", NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 2)
            } else {
                scheduleDaily(context, am, DAILY_BASE + 1, 7, 0, "أذكار الصباح", "ابدأ يومك بذكر الله وحصن نفسك.", NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 1)
                scheduleDaily(context, am, DAILY_BASE + 2, 18, 30, "أذكار المساء", "حصن مساءك بذكر الله.", NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 2)
            }
        }
        if (s.notifIstighfar && ist.reminderOn) {
            val title = if (lang == "en") "Istighfar reminder" else "تذكير الاستغفار"
            val body = if (lang == "en") "Say: Astaghfirullah wa atubu ilayh." else "قل: أستغفر الله وأتوب إليه."
            scheduleDaily(context, am, DAILY_BASE + 3, ist.reminderHour, ist.reminderMinute, title, body, NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 3)
        }
        if (s.notifDaily) {
            val title = if (lang == "en") "Today's content" else "محتوى اليوم"
            val body = if (lang == "en") "A verse, a hadith, a dua and a Name of Allah await you." else "آية وحديث ودعاء واسم من أسماء الله بانتظارك."
            scheduleDaily(context, am, DAILY_BASE + 4, 9, 0, title, body, NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 4)
        }
        if (s.notifKhatma) {
            val title = if (lang == "en") "Khatma portion" else "ورد الختمة اليومي"
            val body = if (lang == "en") "Do not forget your daily portion of the Quran." else "لا تنسَ وردك اليومي من القرآن."
            scheduleDaily(context, am, DAILY_BASE + 5, 20, 0, title, body, NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 5)
        }
        if (s.notifChallenges) {
            val title = if (lang == "en") "Weekly challenges" else "تحديات الأسبوع"
            val body = if (lang == "en") "Check the optional challenges and renew your intention." else "اطلع على التحديات الاختيارية وجدّد نيتك."
            scheduleDaily(context, am, DAILY_BASE + 6, 10, 0, title, body, NotificationHelper.CH_REMINDERS, DAILY_NOTIF_BASE + 6)
        }
    }
}

fun prayerNameAr(key: String): String = when (key) {
    "fajr" -> "الفجر"
    "sunrise" -> "الشروق"
    "dhuhr" -> "الظهر"
    "asr" -> "العصر"
    "maghrib" -> "المغرب"
    "isha" -> "العشاء"
    else -> key
}

fun prayerNameEn(key: String): String = when (key) {
    "fajr" -> "Fajr"
    "sunrise" -> "Sunrise"
    "dhuhr" -> "Dhuhr"
    "asr" -> "Asr"
    "maghrib" -> "Maghrib"
    "isha" -> "Isha"
    else -> key
}

// ---------------------------------------------------------------------------
// Location helper (no Play Services required)
// ---------------------------------------------------------------------------

object LocationHelper {
    fun hasPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    @Suppress("MissingPermission")
    fun lastKnown(context: Context): Location? {
        if (!hasPermission(context)) return null
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        var best: Location? = null
        for (p in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)) {
            try {
                val l = lm.getLastKnownLocation(p)
                if (l != null && (best == null || l.time > best.time)) best = l
            } catch (_: Throwable) {
            }
        }
        return best
    }

    @Suppress("MissingPermission")
    fun requestSingle(context: Context, onResult: (Location?) -> Unit) {
        if (!hasPermission(context)) {
            onResult(null)
            return
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: run {
            onResult(null)
            return
        }
        val last = lastKnown(context)
        val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter { p -> runCatching { lm.isProviderEnabled(p) }.getOrDefault(false) }
        if (providers.isEmpty()) {
            onResult(last)
            return
        }
        val handler = Handler(Looper.getMainLooper())
        var finished = false
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                if (finished) return
                finished = true
                try {
                    lm.removeUpdates(this)
                } catch (_: Throwable) {
                }
                onResult(location)
            }

            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        try {
            for (p in providers) {
                lm.requestLocationUpdates(p, 0L, 0f, listener, Looper.getMainLooper())
            }
            handler.postDelayed({
                if (!finished) {
                    finished = true
                    try {
                        lm.removeUpdates(listener)
                    } catch (_: Throwable) {
                    }
                    onResult(last)
                }
            }, 12000)
        } catch (_: Throwable) {
            onResult(last)
        }
    }
}
