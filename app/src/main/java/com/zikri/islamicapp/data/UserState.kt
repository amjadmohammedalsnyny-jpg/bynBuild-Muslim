package com.zikri.islamicapp.data

import kotlinx.serialization.Serializable

@Serializable
data class Settings(
    val lang: String = "ar",
    val theme: String = "system", // system | light | dark | amoled
    val fontScale: Float = 1f,
    val quranFontScale: Float = 1f,
    val reciterId: String = "alafasy",
    val repeatMode: String = "none", // none | ayah | surah
    val speed: Float = 1f,
    val calcMethod: String = "umm_alqura",
    val asrHanafi: Boolean = false,
    val adhanSound: String = "default", // default | silent
    val lat: Double? = null,
    val lon: Double? = null,
    val city: String = "",
    val notifPrayer: Boolean = false,
    val notifAdhkar: Boolean = false,
    val notifIstighfar: Boolean = false,
    val notifDaily: Boolean = false,
    val notifKhatma: Boolean = false,
    val notifChallenges: Boolean = false,
    val shareStats: Boolean = false,
    val quranNight: Boolean = false,
    val adminPin: String = "2468",
    val cloudSync: Boolean = false
)

@Serializable
data class Account(
    val mode: String = "guest", // guest | email
    val email: String = "",
    val name: String = "ضيف",
    val passHash: String = "",
    val salt: String = "",
    val bio: String = "",
    val avatarColor: Int = 0,
    val isAdmin: Boolean = false,
    val isModerator: Boolean = false,
    val createdAt: Long = 0L,
    val following: List<String> = emptyList(),
    val blocked: List<String> = emptyList()
)

@Serializable
data class CustomDhikr(val id: String, val text: String, val target: Int = 33)

@Serializable
data class TasbihSession(val ts: Long, val formula: String, val count: Int, val target: Int)

@Serializable
data class TasbihState(
    val formulaId: String = "subhan_allah",
    val count: Int = 0,
    val target: Int = 33,
    val sound: Boolean = false,
    val vibration: Boolean = true,
    val shape: String = "circle", // circle | square | diamond | hexagon
    val custom: List<CustomDhikr> = emptyList(),
    val sessions: List<TasbihSession> = emptyList(),
    val total: Int = 0
)

@Serializable
data class IstighfarState(
    val formulaId: String = "astaghfirullah",
    val count: Int = 0,
    val target: Int = 100,
    val fav: List<String> = emptyList(),
    val reminderOn: Boolean = false,
    val reminderHour: Int = 21,
    val reminderMinute: Int = 0,
    val total: Int = 0
)

@Serializable
data class DayStat(
    val tasbih: Int = 0,
    val istighfar: Int = 0,
    val adhkar: Int = 0,
    val ayat: Int = 0,
    val surahs: Int = 0,
    val juz: Int = 0
)

@Serializable
data class Bookmark(val surah: Int, val ayah: Int, val ts: Long, val note: String = "")

@Serializable
data class LastRead(val surah: Int, val ayah: Int, val ts: Long)

@Serializable
data class KhatmaState(
    val id: String,
    val name: String,
    val planDays: Int = 30,
    val startDay: Long = 0L,
    val juzLast: Map<Int, Int> = emptyMap(), // juz -> global ayah reached
    val juzDone: List<Int> = emptyList(),
    val createdAt: Long = 0L,
    val dailyJuz: Int = 1
)

@Serializable
data class KhatmaRecord(val id: String, val name: String, val startedAt: Long, val completedAt: Long, val days: Int)

@Serializable
data class QuranState(
    val lastRead: LastRead? = null,
    val bookmarks: List<Bookmark> = emptyList(),
    val favAyahs: List<Bookmark> = emptyList(),
    val khatma: KhatmaState? = null,
    val khatmaHistory: List<KhatmaRecord> = emptyList(),
    val downloaded: List<String> = emptyList(), // "reciterId:surah"
    val khatmaModeJuz: Int? = null
)

@Serializable
data class Favorites(
    val adhkar: List<String> = emptyList(),
    val hadiths: List<String> = emptyList(),
    val names: List<Int> = emptyList(),
    val books: List<String> = emptyList(),
    val moods: List<String> = emptyList(),
    val posts: List<String> = emptyList()
)

@Serializable
data class PostComment(val id: String, val author: String, val text: String, val ts: Long)

@Serializable
data class CommunityPost(
    val id: String,
    val authorId: String,
    val authorName: String,
    val authorColor: Int = 0,
    val ts: Long,
    val type: String = "text", // text | image | ayah | hadith | dua | dhikr
    val text: String = "",
    val imageUrl: String = "",
    val refTitle: String = "",
    val refBody: String = "",
    val likes: Int = 0,
    val likedByMe: Boolean = false,
    val comments: List<PostComment> = emptyList(),
    val reposts: Int = 0,
    val repostedByMe: Boolean = false,
    val hidden: Boolean = false,
    val reports: Int = 0
)

@Serializable
data class ChatMessage(val id: String, val fromMe: Boolean, val text: String, val imageUrl: String = "", val ts: Long)

@Serializable
data class Conversation(
    val id: String,
    val peerName: String,
    val peerColor: Int = 0,
    val messages: List<ChatMessage> = emptyList()
)

@Serializable
data class GroupPost(val id: String, val author: String, val text: String, val ts: Long)

@Serializable
data class Group(
    val id: String,
    val name: String,
    val desc: String,
    val category: String,
    val members: Int = 1,
    val joined: Boolean = false,
    val posts: List<GroupPost> = emptyList()
)

@Serializable
data class Challenge(
    val id: String,
    val title: String,
    val desc: String,
    val type: String, // istighfar | adhkar | quran | hifz | kahf | salawat
    val target: Int,
    val unit: String = "",
    val days: Int = 30,
    val joined: Boolean = false,
    val progress: Int = 0,
    val isPrivate: Boolean = false,
    val inviteCode: String = "",
    val participants: Int = 1
)

@Serializable
data class Report(val id: String, val targetType: String, val targetId: String, val reason: String, val ts: Long, val resolved: Boolean = false)

@Serializable
data class CommunityState(
    val posts: List<CommunityPost> = emptyList(),
    val conversations: List<Conversation> = emptyList(),
    val groups: List<Group> = emptyList(),
    val challenges: List<Challenge> = emptyList(),
    val reports: List<Report> = emptyList(),
    val seeded: Boolean = false
)

@Serializable
data class HeartDay(val date: String, val items: List<String> = emptyList())

@Serializable
data class NotifItem(val id: String, val title: String, val body: String, val ts: Long, val kind: String = "admin")

@Serializable
data class UserState(
    val settings: Settings = Settings(),
    val account: Account = Account(),
    val users: List<Account> = emptyList(),
    val tasbih: TasbihState = TasbihState(),
    val istighfar: IstighfarState = IstighfarState(),
    val stats: Map<String, DayStat> = emptyMap(),
    val quran: QuranState = QuranState(),
    val fav: Favorites = Favorites(),
    val community: CommunityState = CommunityState(),
    val heart: List<HeartDay> = emptyList(),
    val readHadiths: List<String> = emptyList(),
    val readAdhkar: List<String> = emptyList(),
    val notifLog: List<NotifItem> = emptyList(),
    val lastSync: Long = 0L,
    val bookPositions: Map<String, Int> = emptyMap(),
    val seed: Int = 0
)
