package com.zikri.islamicapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zikri.islamicapp.BuildConfig
import com.zikri.islamicapp.data.Account
import com.zikri.islamicapp.data.Bookmark
import com.zikri.islamicapp.data.Challenge
import com.zikri.islamicapp.data.ChatMessage
import com.zikri.islamicapp.data.CommunityPost
import com.zikri.islamicapp.data.CommunityState
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.ContentRepository
import com.zikri.islamicapp.data.ContentState
import com.zikri.islamicapp.data.Conversation
import com.zikri.islamicapp.data.CustomDhikr
import com.zikri.islamicapp.data.DayStat
import com.zikri.islamicapp.data.Formulas
import com.zikri.islamicapp.data.Group
import com.zikri.islamicapp.data.GroupPost
import com.zikri.islamicapp.data.HeartDay
import com.zikri.islamicapp.data.KhatmaRecord
import com.zikri.islamicapp.data.KhatmaState
import com.zikri.islamicapp.data.LastRead
import com.zikri.islamicapp.data.NotifItem
import com.zikri.islamicapp.data.PostComment
import com.zikri.islamicapp.data.Report
import com.zikri.islamicapp.data.TasbihSession
import com.zikri.islamicapp.data.UserRepository
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.util.NotificationHelper
import com.zikri.islamicapp.util.PrayerCalc
import com.zikri.islamicapp.util.QuranAudioController
import com.zikri.islamicapp.util.ReminderScheduler
import com.zikri.islamicapp.util.TtsController
import com.zikri.islamicapp.util.ayahAudioUrl
import com.zikri.islamicapp.util.reciterById
import com.zikri.islamicapp.util.surahAudioFile
import com.zikri.islamicapp.util.surahAudioUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

@kotlinx.serialization.Serializable
data class SyncPayload(val id: String, val state: UserState)

sealed class UiEvent {
    data class Message(val text: String) : UiEvent()
    data class KhatmaJuzDone(val juz: Int) : UiEvent()
    data class KhatmaComplete(val name: String, val days: Int) : UiEvent()
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application
    private val contentRepo = ContentRepository(app)
    private val userRepo = UserRepository(app)
    val audio = QuranAudioController(app)
    val tts = TtsController(app)

    private val _content = MutableStateFlow<ContentState>(ContentState.Loading)
    val content: StateFlow<ContentState> = _content.asStateFlow()

    private val _state = MutableStateFlow(UserState())
    val state: StateFlow<UserState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _downloads = MutableStateFlow<Map<String, Int>>(emptyMap())
    val downloads: StateFlow<Map<String, Int>> = _downloads.asStateFlow()

    private var scheduledOnce = false
    private var currentSurah = 0
    private var currentAyah = 0
    private var playMode = "surah"
    private var pendingAyat = 0
    private var ayatFlushJob: Job? = null

    init {
        NotificationHelper.ensureChannels(app)
        audio.onCompletion = { handleAudioCompletion() }
        audio.onError = { msg -> _events.tryEmit(UiEvent.Message(msg)) }
        viewModelScope.launch {
            try {
                _content.value = ContentState.Ready(contentRepo.loadAll())
            } catch (t: Throwable) {
                _content.value = ContentState.Error(t.message ?: "load_failed")
            }
        }
        viewModelScope.launch {
            userRepo.state.collect { loaded ->
                // Never overwrite newer in-memory state while a save is still pending.
                if (saveJob?.isActive == true) return@collect
                val seeded = if (!loaded.community.seeded) seedCommunity(loaded) else loaded
                _state.value = seeded
                if (!loaded.community.seeded) {
                    launch(Dispatchers.IO) { userRepo.save(seeded) }
                }
                if (!scheduledOnce) {
                    scheduledOnce = true
                    ReminderScheduler.reschedule(app, seeded.settings, seeded.istighfar)
                }
            }
        }
    }

    // ------------------------------------------------------------------
    // Core helpers
    // ------------------------------------------------------------------

    private var saveJob: Job? = null

    private fun update(transform: (UserState) -> UserState) {
        val newState = transform(_state.value)
        _state.value = newState
        // Debounced persistence: rapid taps (tasbih counter) are coalesced into one write.
        saveJob?.cancel()
        saveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(250)
            userRepo.save(newState)
        }
    }

    private fun UserState.bumpToday(block: (DayStat) -> DayStat): UserState {
        val key = AppUtil.todayKey()
        val cur = stats[key] ?: DayStat()
        return copy(stats = stats + (key to block(cur)))
    }

    private fun reschedule() {
        val st = _state.value
        ReminderScheduler.reschedule(app, st.settings, st.istighfar)
    }

    fun reloadContent() {
        _content.value = ContentState.Loading
        viewModelScope.launch {
            try {
                _content.value = ContentState.Ready(contentRepo.loadAll())
            } catch (t: Throwable) {
                _content.value = ContentState.Error(t.message ?: "load_failed")
            }
        }
    }

    private fun msg(ar: String, en: String) {
        _events.tryEmit(UiEvent.Message(if (_state.value.settings.lang == "en") en else ar))
    }

    // ------------------------------------------------------------------
    // Tasbih
    // ------------------------------------------------------------------

    fun incTasbih() {
        val s = _state.value.tasbih
        val newCount = s.count + 1
        val hit = newCount > 0 && newCount % s.target == 0
        val formula = Formulas.byId(s.formulaId, s.custom)
        val sessions = if (hit) {
            (s.sessions + TasbihSession(System.currentTimeMillis(), formula?.ar ?: "", s.target, s.target)).takeLast(150)
        } else s.sessions
        update { st ->
            st.copy(tasbih = st.tasbih.copy(count = newCount, total = st.tasbih.total + 1, sessions = sessions))
                .bumpToday { it.copy(tasbih = it.tasbih + 1) }
        }
    }

    fun resetTasbih() {
        val s = _state.value.tasbih
        val sessions = if (s.count > 0) {
            val formula = Formulas.byId(s.formulaId, s.custom)
            (s.sessions + TasbihSession(System.currentTimeMillis(), formula?.ar ?: "", s.count, s.target)).takeLast(150)
        } else s.sessions
        update { it.copy(tasbih = it.tasbih.copy(count = 0, sessions = sessions)) }
    }

    fun setTasbihFormula(id: String) {
        val st = _state.value
        val formula = Formulas.byId(id, st.tasbih.custom)
        update {
            it.copy(
                tasbih = it.tasbih.copy(
                    formulaId = id,
                    count = 0,
                    target = formula?.target ?: it.tasbih.target
                )
            )
        }
    }

    fun setTasbihTarget(target: Int) {
        update { it.copy(tasbih = it.tasbih.copy(target = target.coerceIn(1, 100000))) }
    }

    fun setTasbihSound(on: Boolean) = update { it.copy(tasbih = it.tasbih.copy(sound = on)) }
    fun setTasbihVibration(on: Boolean) = update { it.copy(tasbih = it.tasbih.copy(vibration = on)) }
    fun setTasbihShape(shape: String) = update { it.copy(tasbih = it.tasbih.copy(shape = shape)) }

    fun addCustomDhikr(text: String, target: Int) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val id = "c" + System.currentTimeMillis()
        update { st ->
            val c = st.tasbih.custom + CustomDhikr(id, clean, target.coerceAtLeast(1))
            st.copy(tasbih = st.tasbih.copy(custom = c, formulaId = "custom:$id", count = 0, target = target.coerceAtLeast(1)))
        }
    }

    fun deleteCustomDhikr(id: String) {
        update { st ->
            val c = st.tasbih.custom.filterNot { it.id == id }
            val cur = if (st.tasbih.formulaId == "custom:$id") "subhan_allah" else st.tasbih.formulaId
            st.copy(tasbih = st.tasbih.copy(custom = c, formulaId = cur, count = if (cur != st.tasbih.formulaId) 0 else st.tasbih.count))
        }
    }

    // ------------------------------------------------------------------
    // Istighfar
    // ------------------------------------------------------------------

    fun incIstighfar() {
        update { st ->
            st.copy(istighfar = st.istighfar.copy(count = st.istighfar.count + 1, total = st.istighfar.total + 1))
                .bumpToday { it.copy(istighfar = it.istighfar + 1) }
        }
    }

    fun resetIstighfar() = update { it.copy(istighfar = it.istighfar.copy(count = 0)) }
    fun setIstighfarFormula(id: String) = update { it.copy(istighfar = it.istighfar.copy(formulaId = id, count = 0)) }
    fun setIstighfarTarget(target: Int) = update { it.copy(istighfar = it.istighfar.copy(target = target.coerceIn(1, 100000))) }

    fun toggleFavIstighfar(id: String) {
        update { st ->
            val f = if (id in st.istighfar.fav) st.istighfar.fav - id else st.istighfar.fav + id
            st.copy(istighfar = st.istighfar.copy(fav = f))
        }
    }

    fun setIstighfarReminder(on: Boolean, hour: Int, minute: Int) {
        update { it.copy(istighfar = it.istighfar.copy(reminderOn = on, reminderHour = hour, reminderMinute = minute)) }
        reschedule()
    }

    // ------------------------------------------------------------------
    // Favorites & reading counters
    // ------------------------------------------------------------------

    fun toggleFavAdhkar(id: String) = update { st ->
        val f = if (id in st.fav.adhkar) st.fav.adhkar - id else st.fav.adhkar + id
        st.copy(fav = st.fav.copy(adhkar = f))
    }

    fun toggleFavHadith(id: String) = update { st ->
        val f = if (id in st.fav.hadiths) st.fav.hadiths - id else st.fav.hadiths + id
        st.copy(fav = st.fav.copy(hadiths = f))
    }

    fun toggleFavName(n: Int) = update { st ->
        val f = if (n in st.fav.names) st.fav.names - n else st.fav.names + n
        st.copy(fav = st.fav.copy(names = f))
    }

    fun toggleFavBook(id: String) = update { st ->
        val f = if (id in st.fav.books) st.fav.books - id else st.fav.books + id
        st.copy(fav = st.fav.copy(books = f))
    }

    fun toggleFavMood(id: String) = update { st ->
        val f = if (id in st.fav.moods) st.fav.moods - id else st.fav.moods + id
        st.copy(fav = st.fav.copy(moods = f))
    }

    fun toggleFavPost(id: String) = update { st ->
        val f = if (id in st.fav.posts) st.fav.posts - id else st.fav.posts + id
        st.copy(fav = st.fav.copy(posts = f))
    }

    fun incAdhkar(id: String) {
        update { st ->
            val read = (st.readAdhkar + id).distinct().takeLast(500)
            st.copy(readAdhkar = read).bumpToday { it.copy(adhkar = it.adhkar + 1) }
        }
    }

    fun setBookPosition(bookId: String, chapter: Int) {
        update { it.copy(bookPositions = it.bookPositions + (bookId to chapter)) }
    }

    fun markHadithRead(id: String) {
        update { st -> st.copy(readHadiths = (st.readHadiths + id).distinct().takeLast(1000)) }
    }

    // ------------------------------------------------------------------
    // Quran reading, bookmarks & khatma
    // ------------------------------------------------------------------

    fun setLastRead(surah: Int, ayah: Int) {
        update { it.copy(quran = it.quran.copy(lastRead = LastRead(surah, ayah, System.currentTimeMillis()))) }
    }

    fun toggleBookmark(surah: Int, ayah: Int) {
        update { st ->
            val exists = st.quran.bookmarks.any { it.surah == surah && it.ayah == ayah }
            val list = if (exists) st.quran.bookmarks.filterNot { it.surah == surah && it.ayah == ayah }
            else st.quran.bookmarks + Bookmark(surah, ayah, System.currentTimeMillis())
            st.copy(quran = st.quran.copy(bookmarks = list))
        }
    }

    fun toggleFavAyah(surah: Int, ayah: Int) {
        update { st ->
            val exists = st.quran.favAyahs.any { it.surah == surah && it.ayah == ayah }
            val list = if (exists) st.quran.favAyahs.filterNot { it.surah == surah && it.ayah == ayah }
            else st.quran.favAyahs + Bookmark(surah, ayah, System.currentTimeMillis())
            st.copy(quran = st.quran.copy(favAyahs = list))
        }
    }

    fun addAyatRead(count: Int) {
        if (count <= 0) return
        pendingAyat += count
        if (ayatFlushJob?.isActive == true) return
        ayatFlushJob = viewModelScope.launch {
            delay(1200)
            val c = pendingAyat
            pendingAyat = 0
            if (c > 0) update { st -> st.bumpToday { it.copy(ayat = it.ayat + c) } }
        }
    }

    fun markSurahRead() {
        update { st -> st.bumpToday { it.copy(surahs = it.surahs + 1) } }
    }

    fun startKhatma(name: String, days: Int, dailyJuz: Int) {
        val k = KhatmaState(
            id = "k" + System.currentTimeMillis(),
            name = name.ifBlank { "ختمة القرآن الكريم" },
            planDays = days.coerceAtLeast(1),
            startDay = AppUtil.epochDay(),
            createdAt = System.currentTimeMillis(),
            dailyJuz = dailyJuz.coerceAtLeast(1)
        )
        update { it.copy(quran = it.quran.copy(khatma = k, khatmaModeJuz = null)) }
    }

    fun cancelKhatma() {
        update { it.copy(quran = it.quran.copy(khatma = null, khatmaModeJuz = null)) }
    }

    fun setKhatmaMode(juz: Int?) {
        update { it.copy(quran = it.quran.copy(khatmaModeJuz = juz)) }
    }

    fun updateKhatmaProgress(juz: Int, globalAyah: Int, content: Content) {
        val st = _state.value
        val k = st.quran.khatma ?: return
        val start = content.juzStartGlobal(juz)
        val end = content.juzEndGlobal(juz)
        val clamped = globalAyah.coerceIn(start, end)
        val prev = k.juzLast[juz] ?: 0
        if (clamped <= prev) return
        val newLast = k.juzLast + (juz to clamped)
        val justDone = clamped >= end && juz !in k.juzDone
        val juzDone = if (clamped >= end) (k.juzDone + juz).distinct().sorted() else k.juzDone
        val newK = k.copy(juzLast = newLast, juzDone = juzDone)
        var newState = st.copy(quran = st.quran.copy(khatma = newK))
        if (justDone) {
            newState = newState.bumpToday { it.copy(juz = it.juz + 1) }
            _events.tryEmit(UiEvent.KhatmaJuzDone(juz))
        }
        if (juzDone.size >= 30) {
            val now = System.currentTimeMillis()
            val days = (AppUtil.epochDay() - k.startDay).toInt().coerceAtLeast(1)
            val rec = KhatmaRecord(k.id, k.name, k.createdAt, now, days)
            newState = newState.copy(
                quran = newState.quran.copy(
                    khatma = null,
                    khatmaModeJuz = null,
                    khatmaHistory = newState.quran.khatmaHistory + rec
                )
            )
            _events.tryEmit(UiEvent.KhatmaComplete(k.name, days))
        }
        _state.value = newState
        saveJob?.cancel()
        saveJob = viewModelScope.launch(Dispatchers.IO) { userRepo.save(newState) }
    }

    fun khatmaFraction(k: KhatmaState, content: Content): Float {
        var sum = 0f
        for (j in 1..30) {
            if (j in k.juzDone) {
                sum += 1f
                continue
            }
            val last = k.juzLast[j] ?: continue
            val start = content.juzStartGlobal(j)
            val end = content.juzEndGlobal(j)
            if (end >= start) {
                sum += ((last - start + 1).toFloat() / (end - start + 1).toFloat()).coerceIn(0f, 1f)
            }
        }
        return (sum / 30f).coerceIn(0f, 1f)
    }

    // ------------------------------------------------------------------
    // Settings
    // ------------------------------------------------------------------

    fun setLang(lang: String) {
        update { it.copy(settings = it.settings.copy(lang = lang)) }
        reschedule()
    }

    fun setTheme(theme: String) = update { it.copy(settings = it.settings.copy(theme = theme)) }
    fun setFontScale(f: Float) = update { it.copy(settings = it.settings.copy(fontScale = f.coerceIn(0.8f, 1.4f))) }
    fun setQuranFontScale(f: Float) = update { it.copy(settings = it.settings.copy(quranFontScale = f.coerceIn(0.8f, 1.8f))) }
    fun setReciter(id: String) = update { it.copy(settings = it.settings.copy(reciterId = id)) }
    fun setRepeatMode(mode: String) = update { it.copy(settings = it.settings.copy(repeatMode = mode)) }

    fun setSpeed(speed: Float) {
        update { it.copy(settings = it.settings.copy(speed = speed.coerceIn(0.5f, 2f))) }
        audio.setSpeed(speed.coerceIn(0.5f, 2f))
    }

    fun setCalcMethod(id: String) {
        update { it.copy(settings = it.settings.copy(calcMethod = id)) }
        reschedule()
    }

    fun setAsrHanafi(b: Boolean) {
        update { it.copy(settings = it.settings.copy(asrHanafi = b)) }
        reschedule()
    }

    fun setAdhanSound(s: String) {
        update { it.copy(settings = it.settings.copy(adhanSound = s)) }
        reschedule()
    }

    fun setLocation(lat: Double, lon: Double, city: String) {
        update { it.copy(settings = it.settings.copy(lat = lat, lon = lon, city = city)) }
        reschedule()
    }

    fun setNotif(key: String, on: Boolean) {
        update { st ->
            val s = st.settings
            val ns = when (key) {
                "prayer" -> s.copy(notifPrayer = on)
                "adhkar" -> s.copy(notifAdhkar = on)
                "istighfar" -> s.copy(notifIstighfar = on)
                "daily" -> s.copy(notifDaily = on)
                "khatma" -> s.copy(notifKhatma = on)
                "challenges" -> s.copy(notifChallenges = on)
                else -> s
            }
            st.copy(settings = ns)
        }
        reschedule()
    }

    fun setShareStats(b: Boolean) = update { it.copy(settings = it.settings.copy(shareStats = b)) }
    fun setQuranNight(b: Boolean) = update { it.copy(settings = it.settings.copy(quranNight = b)) }
    fun setAdminPin(pin: String) = update { it.copy(settings = it.settings.copy(adminPin = pin)) }

    // ------------------------------------------------------------------
    // Account (local, private; passwords are salted & hashed)
    // ------------------------------------------------------------------

    private fun hash(pass: String, salt: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest((salt + ":" + pass).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun newSalt(): String {
        val r = java.util.Random()
        return (1..16).map { "0123456789abcdef"[r.nextInt(16)] }.joinToString("")
    }

    /** Returns null on success or an error code. */
    fun signUp(email: String, pass: String, name: String): String? {
        val e = email.trim().lowercase()
        if (!e.contains("@") || e.length < 5) return "invalid_email"
        if (pass.length < 6) return "weak_password"
        if (_state.value.users.any { it.email == e }) return "email_exists"
        val salt = newSalt()
        val acc = Account(
            mode = "email", email = e, name = name.trim().ifBlank { e.substringBefore("@") },
            passHash = hash(pass, salt), salt = salt, createdAt = System.currentTimeMillis(),
            avatarColor = (e.hashCode().let { if (it < 0) -it else it }) % 8
        )
        update { st -> st.copy(account = acc, users = st.users + acc) }
        return null
    }

    fun login(email: String, pass: String): String? {
        val e = email.trim().lowercase()
        val u = _state.value.users.firstOrNull { it.email == e } ?: return "not_found"
        if (hash(pass, u.salt) != u.passHash) return "wrong_password"
        update { it.copy(account = u) }
        return null
    }

    fun resetPassword(email: String, newPass: String): String? {
        val e = email.trim().lowercase()
        if (newPass.length < 6) return "weak_password"
        val u = _state.value.users.firstOrNull { it.email == e } ?: return "not_found"
        val salt = newSalt()
        val updated = u.copy(salt = salt, passHash = hash(newPass, salt))
        update { st ->
            st.copy(
                users = st.users.map { if (it.email == e) updated else it },
                account = if (st.account.email == e) updated else st.account
            )
        }
        return null
    }

    fun continueAsGuest() {
        update { it.copy(account = Account(mode = "guest", name = if (it.settings.lang == "en") "Guest" else "ضيف")) }
    }

    fun logout() {
        update { it.copy(account = Account(mode = "guest", name = if (it.settings.lang == "en") "Guest" else "ضيف")) }
    }

    fun updateProfile(name: String, bio: String, color: Int) {
        update { st ->
            val acc = st.account.copy(name = name.trim().ifBlank { st.account.name }, bio = bio.trim(), avatarColor = color)
            st.copy(account = acc, users = st.users.map { if (it.email == acc.email && acc.email.isNotBlank()) acc else it })
        }
    }

    fun deleteAccount() {
        viewModelScope.launch {
            audio.stop()
            tts.stop()
            userRepo.clear()
            val fresh = seedCommunity(UserState())
            _state.value = fresh
            userRepo.save(fresh)
            _adminUnlocked.value = false
            msg("تم حذف الحساب وجميع البيانات المحلية.", "Account and all local data deleted.")
        }
    }

    // ------------------------------------------------------------------
    // Community (local first; sync-ready)
    // ------------------------------------------------------------------

    private fun seedCommunity(state: UserState): UserState {
        val now = System.currentTimeMillis()
        val posts = listOf(
            CommunityPost(
                id = "seed1", authorId = "u1", authorName = "أبو عبدالله", authorColor = 0, ts = now - 3600_000,
                type = "ayah", refTitle = "سورة الرعد — 28",
                refBody = "﴿الَّذِينَ آمَنُوا وَتَطْمَئِنُّ قُلُوبُهُم بِذِكْرِ اللَّهِ ۗ أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾",
                text = "ما أجمل أن يبدأ يومك بذكر الله.", likes = 12, comments = listOf(
                    PostComment("c1", "سارة", "جزاك الله خيرًا 🌿", now - 1800_000)
                )
            ),
            CommunityPost(
                id = "seed2", authorId = "u2", authorName = "فاطمة", authorColor = 1, ts = now - 7200_000,
                type = "hadith", refTitle = "صحيح مسلم",
                refBody = "«مَن قال: سُبْحانَ اللهِ وبِحَمْدِهِ، في يَومٍ مِائَةَ مَرَّةٍ، حُطَّتْ خَطاياهُ وإنْ كانَتْ مِثْلَ زَبَدِ البَحْرِ»",
                text = "وردي اليوم: 100 مرة سبحان الله وبحمده.", likes = 18
            ),
            CommunityPost(
                id = "seed3", authorId = "u3", authorName = "محمد الأمين", authorColor = 2, ts = now - 10800_000,
                type = "dua", refTitle = "من أدعية القرآن",
                refBody = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
                text = "اللهم اجعل لنا في كل خطوة خيرًا.", likes = 9
            ),
            CommunityPost(
                id = "seed4", authorId = "u4", authorName = "خالد", authorColor = 3, ts = now - 86400_000,
                type = "text", text = "أكملت بحمد الله الجزء الخامس من الختمة اليوم. اللهم أعنا على إتمام كتابك.", likes = 21,
                comments = listOf(
                    PostComment("c2", "أبو عبدالله", "ما شاء الله، ثبّتك الله وأعانك.", now - 80000_000),
                    PostComment("c3", "فاطمة", "بارك الله فيك، ووفقنا وإياك.", now - 75000_000)
                )
            ),
            CommunityPost(
                id = "seed5", authorId = "u5", authorName = "سارة", authorColor = 4, ts = now - 172800_000,
                type = "dhikr", refTitle = "لا حول ولا قوة إلا بالله",
                text = "ذكرٌ خفيف على اللسان، كنزٌ من كنوز الجنة.", likes = 14
            )
        )
        val groups = listOf(
            Group("g1", "حلقة القرآن الكريم", "قراءة يومية وتدارس للتفسير", "القراءة", 128, false, listOf(
                GroupPost("gp1", "أبو عبدالله", "ورد اليوم: سورة الكهف، من أراد المشاركة فليكتب ما تدبره.", now - 5400_000)
            )),
            Group("g2", "الذكر الجماعي", "أذكار الصباح والمساء والاستغفار", "الذكر", 342, false, emptyList()),
            Group("g3", "ختمة العائلة", "ختمة جماعية موزعة على أفراد الأسرة", "الختمات", 12, false, emptyList()),
            Group("g4", "مجلس العلم", "فوائد ودرر من كتب أهل العلم", "العلم", 210, false, emptyList()),
            Group("g5", "ختمة رمضان", "توزيع أجزاء القرآن في الشهر الفضيل", "الختمات", 300, false, emptyList()),
            Group("g6", "أصدقاء الخير", "صحبة صالحة على الطاعة", "الأصدقاء", 25, false, emptyList())
        )
        val challenges = listOf(
            Challenge("ch1", "تحدي الاستغفار", "استغفر 1000 مرة خلال 30 يومًا", "istighfar", 1000, "مرة", 30, participants = 420),
            Challenge("ch2", "أذكار الصباح والمساء", "حافظ على أذكار الصباح والمساء 30 يومًا", "adhkar", 60, "ذكرًا", 30, participants = 318),
            Challenge("ch3", "ختمة القرآن في 30 يومًا", "اقرأ جزءًا واحدًا كل يوم", "quran", 30, "جزءًا", 30, participants = 905),
            Challenge("ch4", "حفظ سورة الملك", "احفظ سورة الملك في 30 يومًا", "hifz", 30, "آية", 30, participants = 156),
            Challenge("ch5", "سورة الكهف كل جمعة", "اقرأ سورة الكهف كل جمعة لمدة 8 أسابيع", "kahf", 8, "جمعة", 56, participants = 512),
            Challenge("ch6", "الصلاة على النبي ﷺ", "صلِّ على النبي ﷺ 1000 مرة", "salawat", 1000, "مرة", 30, participants = 640)
        )
        val convs = listOf(
            Conversation("cv1", "أبو عبدالله", 0, listOf(
                ChatMessage("m1", false, "السلام عليكم، كيف حالك مع وردك اليومي؟", ts = now - 4000_000),
                ChatMessage("m2", true, "وعليكم السلام ورحمة الله، بخير والحمد لله.", ts = now - 3900_000)
            )),
            Conversation("cv2", "فاطمة", 1, listOf(
                ChatMessage("m3", false, "هل لديك دعاء مأثور للهمّ؟", ts = now - 2000_000)
            ))
        )
        return state.copy(
            community = state.community.copy(
                posts = posts, groups = groups, challenges = challenges, conversations = convs, seeded = true
            )
        )
    }

    private fun myName(): String = _state.value.account.name.ifBlank { "ضيف" }
    private fun myColor(): Int = _state.value.account.avatarColor

    fun addPost(type: String, text: String, imageUrl: String = "", refTitle: String = "", refBody: String = "") {
        if (text.isBlank() && imageUrl.isBlank() && refBody.isBlank()) return
        val post = CommunityPost(
            id = "p" + System.currentTimeMillis(),
            authorId = "me",
            authorName = myName(),
            authorColor = myColor(),
            ts = System.currentTimeMillis(),
            type = type, text = text.trim(), imageUrl = imageUrl.trim(), refTitle = refTitle, refBody = refBody
        )
        update { it.copy(community = it.community.copy(posts = listOf(post) + it.community.posts)) }
    }

    fun toggleLike(id: String) = update { st ->
        st.copy(community = st.community.copy(posts = st.community.posts.map { p ->
            if (p.id == id) p.copy(likedByMe = !p.likedByMe, likes = if (p.likedByMe) (p.likes - 1).coerceAtLeast(0) else p.likes + 1) else p
        }))
    }

    fun addComment(id: String, text: String) {
        if (text.isBlank()) return
        val c = PostComment("c" + System.currentTimeMillis(), myName(), text.trim(), System.currentTimeMillis())
        update { st ->
            st.copy(community = st.community.copy(posts = st.community.posts.map { p ->
                if (p.id == id) p.copy(comments = p.comments + c) else p
            }))
        }
    }

    fun toggleRepost(id: String) = update { st ->
        st.copy(community = st.community.copy(posts = st.community.posts.map { p ->
            if (p.id == id) p.copy(repostedByMe = !p.repostedByMe, reposts = if (p.repostedByMe) (p.reposts - 1).coerceAtLeast(0) else p.reposts + 1) else p
        }))
    }

    fun deletePost(id: String) = update { st ->
        st.copy(community = st.community.copy(posts = st.community.posts.filterNot { it.id == id }))
    }

    fun hidePost(id: String) = update { st ->
        st.copy(community = st.community.copy(posts = st.community.posts.map { if (it.id == id) it.copy(hidden = !it.hidden) else it }))
    }

    fun reportContent(targetType: String, targetId: String, reason: String) {
        val r = Report("r" + System.currentTimeMillis(), targetType, targetId, reason, System.currentTimeMillis())
        update { st ->
            val posts = if (targetType == "post") st.community.posts.map { if (it.id == targetId) it.copy(reports = it.reports + 1) else it } else st.community.posts
            st.copy(community = st.community.copy(posts = posts, reports = listOf(r) + st.community.reports))
        }
        msg("تم إرسال البلاغ إلى مراجعة المحتوى.", "Report submitted for content review.")
    }

    fun toggleFollow(name: String) = update { st ->
        val f = if (name in st.account.following) st.account.following - name else st.account.following + name
        st.copy(account = st.account.copy(following = f))
    }

    fun toggleBlock(name: String) = update { st ->
        val b = if (name in st.account.blocked) st.account.blocked - name else st.account.blocked + name
        st.copy(account = st.account.copy(blocked = b))
    }

    fun startConversation(name: String): String {
        val existing = _state.value.community.conversations.firstOrNull { it.peerName == name }
        if (existing != null) return existing.id
        val id = "cv" + System.currentTimeMillis()
        val conv = Conversation(id, name, (name.hashCode().let { if (it < 0) -it else it }) % 8)
        update { it.copy(community = it.community.copy(conversations = listOf(conv) + it.community.conversations)) }
        return id
    }

    fun sendMessage(convId: String, text: String, imageUrl: String = "") {
        if (text.isBlank() && imageUrl.isBlank()) return
        val m = ChatMessage("m" + System.currentTimeMillis(), true, text.trim(), imageUrl.trim(), System.currentTimeMillis())
        update { st ->
            st.copy(community = st.community.copy(conversations = st.community.conversations.map { c ->
                if (c.id == convId) c.copy(messages = c.messages + m) else c
            }))
        }
    }

    fun createGroup(name: String, desc: String, category: String) {
        if (name.isBlank()) return
        val g = Group("g" + System.currentTimeMillis(), name.trim(), desc.trim(), category, 1, joined = true)
        update { it.copy(community = it.community.copy(groups = listOf(g) + it.community.groups)) }
    }

    fun toggleJoinGroup(id: String) = update { st ->
        st.copy(community = st.community.copy(groups = st.community.groups.map { g ->
            if (g.id == id) g.copy(joined = !g.joined, members = if (g.joined) (g.members - 1).coerceAtLeast(1) else g.members + 1) else g
        }))
    }

    fun addGroupPost(id: String, text: String) {
        if (text.isBlank()) return
        val p = GroupPost("gp" + System.currentTimeMillis(), myName(), text.trim(), System.currentTimeMillis())
        update { st ->
            st.copy(community = st.community.copy(groups = st.community.groups.map { g ->
                if (g.id == id) g.copy(posts = listOf(p) + g.posts) else g
            }))
        }
    }

    fun joinChallenge(id: String) = update { st ->
        st.copy(community = st.community.copy(challenges = st.community.challenges.map { c ->
            if (c.id == id) c.copy(joined = !c.joined, participants = if (c.joined) (c.participants - 1).coerceAtLeast(1) else c.participants + 1) else c
        }))
    }

    fun joinChallengeByCode(code: String): Boolean {
        val c = _state.value.community.challenges.firstOrNull { it.inviteCode.isNotBlank() && it.inviteCode == code.trim() }
        if (c == null) return false
        if (!c.joined) joinChallenge(c.id)
        return true
    }

    fun incrementChallenge(id: String) = update { st ->
        st.copy(community = st.community.copy(challenges = st.community.challenges.map { c ->
            if (c.id == id && c.joined) c.copy(progress = (c.progress + 1).coerceAtMost(c.target)) else c
        }))
    }

    fun createChallenge(title: String, desc: String, type: String, target: Int, days: Int, isPrivate: Boolean) {
        if (title.isBlank() || target <= 0) return
        val code = if (isPrivate) (100000 + (System.currentTimeMillis() % 900000)).toString() else ""
        val c = Challenge(
            "ch" + System.currentTimeMillis(), title.trim(), desc.trim(), type, target, "", days.coerceAtLeast(1),
            joined = true, progress = 0, isPrivate = isPrivate, inviteCode = code, participants = 1
        )
        update { it.copy(community = it.community.copy(challenges = listOf(c) + it.community.challenges)) }
        if (isPrivate) {
            msg("تحدي خاص أُنشئ. رمز الدعوة: $code", "Private challenge created. Invite code: $code")
        }
    }

    // ------------------------------------------------------------------
    // Heart companion
    // ------------------------------------------------------------------

    fun toggleHeartItem(key: String) {
        val date = AppUtil.todayKey()
        update { st ->
            val day = st.heart.firstOrNull { it.date == date } ?: HeartDay(date)
            val items = if (key in day.items) day.items - key else day.items + key
            val others = st.heart.filterNot { it.date == date }
            st.copy(heart = (others + day.copy(items = items)).takeLast(60))
        }
    }

    // ------------------------------------------------------------------
    // Admin
    // ------------------------------------------------------------------

    fun unlockAdmin(pin: String): Boolean {
        val ok = pin == _state.value.settings.adminPin
        if (ok) _adminUnlocked.value = true
        return ok
    }

    fun lockAdmin() {
        _adminUnlocked.value = false
    }

    fun adminDeletePost(id: String) = deletePost(id)
    fun adminResolveReport(id: String) = update { st ->
        st.copy(community = st.community.copy(reports = st.community.reports.map { if (it.id == id) it.copy(resolved = true) else it }))
    }

    fun adminDeleteGroup(id: String) = update { st ->
        st.copy(community = st.community.copy(groups = st.community.groups.filterNot { it.id == id }))
    }

    fun adminSetModerator(email: String, mod: Boolean) = update { st ->
        st.copy(users = st.users.map { if (it.email == email) it.copy(isModerator = mod) else it })
    }

    fun adminDeleteUser(email: String) = update { st ->
        st.copy(
            users = st.users.filterNot { it.email == email },
            account = if (st.account.email == email) Account(mode = "guest", name = "ضيف") else st.account
        )
    }

    fun adminSendNotification(title: String, body: String) {
        if (title.isBlank()) return
        val item = NotifItem("n" + System.currentTimeMillis(), title.trim(), body.trim(), System.currentTimeMillis())
        update { it.copy(notifLog = (listOf(item) + it.notifLog).take(50)) }
        NotificationHelper.show(app, 5000 + (System.currentTimeMillis() % 1000).toInt(), NotificationHelper.CH_COMMUNITY, title.trim(), body.trim())
        msg("تم إرسال الإشعار.", "Notification sent.")
    }

    fun adminResetAll() {
        deleteAccount()
    }

    // ------------------------------------------------------------------
    // Cloud sync (optional Supabase REST; configured via gradle properties)
    // ------------------------------------------------------------------

    val cloudConfigured: Boolean get() = BuildConfig.SUPABASE_URL.isNotBlank() && BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    fun syncNow() {
        if (!cloudConfigured) {
            msg(
                "المزامنة السحابية غير مهيأة. أضف ZIKRI_SUPABASE_URL و ZIKRI_SUPABASE_ANON_KEY في gradle.properties.",
                "Cloud sync is not configured. Add ZIKRI_SUPABASE_URL and ZIKRI_SUPABASE_ANON_KEY to gradle.properties."
            )
            return
        }
        val snapshot = _state.value
        viewModelScope.launch(Dispatchers.IO) {
            val ok = runCatching {
                val json = Json { encodeDefaults = true }
                val idSource = snapshot.account.email.ifBlank { "guest-device" }
                val id = MessageDigest.getInstance("SHA-256").digest(idSource.toByteArray()).joinToString("") { "%02x".format(it) }.take(32)
                val payload = json.encodeToString(SyncPayload(id, snapshot))
                val conn = (URL("${BuildConfig.SUPABASE_URL.trimEnd('/')}/rest/v1/user_states").openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 15000
                    readTimeout = 20000
                    setRequestProperty("apikey", BuildConfig.SUPABASE_ANON_KEY)
                    setRequestProperty("Authorization", "Bearer ${BuildConfig.SUPABASE_ANON_KEY}")
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Prefer", "resolution=merge-duplicates")
                }
                conn.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                conn.disconnect()
                code in 200..299
            }.getOrDefault(false)
            if (ok) {
                update { it.copy(lastSync = System.currentTimeMillis()) }
                msg("تمت المزامنة السحابية بنجاح.", "Cloud sync completed successfully.")
            } else {
                msg("تعذرت المزامنة. تحقق من الإعدادات والاتصال.", "Sync failed. Check configuration and connection.")
            }
        }
    }

    // ------------------------------------------------------------------
    // Quran audio & TTS
    // ------------------------------------------------------------------

    fun playSurah(surah: Int, content: Content) {
        val s = content.surah(surah) ?: return
        val r = reciterById(_state.value.settings.reciterId)
        currentSurah = surah
        currentAyah = 0
        playMode = "surah"
        val local = surahAudioFile(app, r.id, surah)
        val src = if (local.exists() && local.length() > 1000) local.absolutePath else surahAudioUrl(r, surah)
        audio.play("surah:$surah", src, "${s.name} — ${r.ar}", _state.value.settings.speed)
    }

    fun playAyah(surah: Int, ayah: Int, content: Content) {
        val r = reciterById(_state.value.settings.reciterId)
        currentSurah = surah
        currentAyah = ayah
        playMode = "ayah"
        val url = ayahAudioUrl(r, surah, ayah)
        if (url == null) {
            msg("هذا القارئ متاح للسورة كاملة فقط؛ سيتم تشغيل السورة.", "This reciter is available for full surahs only; playing the surah.")
            playSurah(surah, content)
            return
        }
        val local = surahAudioFile(app, r.id, surah)
        val s = content.surah(surah)
        val src = if (local.exists() && local.length() > 1000) local.absolutePath else url
        val title = "${s?.name ?: ""} • ${ayah} — ${r.ar}"
        audio.play("ayah:$surah:$ayah", src, title, _state.value.settings.speed)
    }

    private fun handleAudioCompletion() {
        val st = _state.value
        val mode = st.settings.repeatMode
        val c = (_content.value as? ContentState.Ready)?.content ?: return
        if (playMode == "ayah") {
            when (mode) {
                "ayah" -> playAyah(currentSurah, currentAyah, c)
                "surah" -> playSurah(currentSurah, c)
            }
        } else {
            when (mode) {
                "surah" -> playSurah(currentSurah, c)
                "ayah" -> {
                    val s = c.surah(currentSurah) ?: return
                    val idx = s.ayahs.indexOfFirst { it.n == currentAyah }
                    val next = s.ayahs.getOrNull(if (idx < 0) 0 else idx + 1)
                    if (next != null) playAyah(currentSurah, next.n, c)
                }
            }
        }
    }

    fun stopAudio() = audio.stop()

    fun downloadSurah(surah: Int) {
        val r = reciterById(_state.value.settings.reciterId)
        val key = "${r.id}:$surah"
        if (key in _state.value.quran.downloaded || _downloads.value.containsKey(key)) return
        viewModelScope.launch {
            _downloads.value = _downloads.value + (key to 0)
            val dest = surahAudioFile(app, r.id, surah)
            val ok = QuranAudioController.downloadFile(surahAudioUrl(r, surah), dest) { p ->
                _downloads.value = _downloads.value + (key to p)
            }
            _downloads.value = _downloads.value - key
            if (ok) {
                update { st -> st.copy(quran = st.quran.copy(downloaded = (st.quran.downloaded + key).distinct())) }
                msg("تم تنزيل السورة للاستماع دون إنترنت.", "Surah downloaded for offline listening.")
            } else {
                msg("تعذر التنزيل. تحقق من اتصالك بالإنترنت.", "Download failed. Check your internet connection.")
            }
        }
    }

    fun deleteDownload(surah: Int) {
        val r = reciterById(_state.value.settings.reciterId)
        val key = "${r.id}:$surah"
        val f = surahAudioFile(app, r.id, surah)
        if (f.exists()) f.delete()
        update { st -> st.copy(quran = st.quran.copy(downloaded = st.quran.downloaded - key)) }
    }

    fun speak(id: String, text: String) {
        tts.speak(id, text, _state.value.settings.lang)
    }

    fun stopSpeaking() = tts.stop()

    override fun onCleared() {
        super.onCleared()
        audio.release()
        tts.release()
    }
}
