package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.DayStat
import com.zikri.islamicapp.data.Formulas
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.components.HeroBanner
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.ui.theme.Gold
import com.zikri.islamicapp.ui.theme.GoldSoft
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

private val DAILY_AYAHS = listOf(
    2 to 286, 3 to 8, 13 to 28, 94 to 5, 2 to 152, 65 to 3, 39 to 53, 2 to 186, 3 to 139, 16 to 97,
    14 to 7, 40 to 60, 2 to 201, 25 to 74, 3 to 159, 64 to 11, 57 to 4, 50 to 16, 2 to 45, 103 to 3,
    93 to 5, 12 to 87, 9 to 51, 41 to 30, 48 to 4, 2 to 216, 3 to 173, 51 to 58, 21 to 87, 2 to 185
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    vm: AppViewModel,
    content: Content,
    state: UserState,
    lang: String,
    onNavigate: (String) -> Unit
) {
    val isEn = lang == "en"
    val day = AppUtil.epochDay()
    val today = state.stats[AppUtil.todayKey()] ?: DayStat()

    val dailyAyah = DAILY_AYAHS[AppUtil.dailyIndex(day, DAILY_AYAHS.size)].let { (s, a) -> content.ayah(s, a) }
    val hadithsWithHints = remember(content) { content.hadiths.filter { it.h.isNotEmpty() } }
    val dailyHadith = content.hadiths[AppUtil.dailyIndex(day, content.hadiths.size)]
    val dailyBenefit = if (hadithsWithHints.isNotEmpty()) {
        val h = hadithsWithHints[AppUtil.dailyIndex(day, hadithsWithHints.size)]
        h to (if (isEn) h.he.firstOrNull() ?: h.h.first() else h.h.first())
    } else null
    val quranDuas = remember(content) { content.adhkar.filter { it.cat == "أدعية القرآن الكريم" } }
    val dailyDua = if (quranDuas.isNotEmpty()) quranDuas[AppUtil.dailyIndex(day, quranDuas.size)] else null
    val dailyDhikr = Formulas.all[AppUtil.dailyIndex(day, Formulas.all.size)]
    val dailyName = content.names.getOrNull(AppUtil.dailyIndex(day, content.names.size))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 28.dp)
    ) {
        // ---------------- Hero header ----------------
        HeroBanner {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(top = 26.dp, bottom = 22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = bi(lang, "السلام عليكم ورحمة الله", "As-salamu alaykum wa rahmatullah"),
                            color = GoldSoft,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${AppUtil.greeting(lang)}، ${state.account.name}",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Gold),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bi(lang, "ذِكري", "Zikri"),
                            fontFamily = Amiri,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1A1405),
                            fontSize = 18.sp
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DateChip(Icons.Rounded.NightsStay, AppUtil.hijriDate(lang))
                    DateChip(Icons.Rounded.CalendarMonth, AppUtil.gregorianDate(lang))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = bi(lang, "رفيقك اليومي لذكر الله", "Your daily companion for the remembrance of Allah"),
                    color = Color.White.copy(alpha = 0.88f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(16.dp))

            // ---------------- Today summary ----------------
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                TodayChip(
                    modifier = Modifier.weight(1f),
                    value = today.tasbih.toString(),
                    label = bi(lang, "تسبيح اليوم", "Tasbih today"),
                    icon = Icons.Rounded.SelfImprovement,
                    onClick = { onNavigate("tasbih") }
                )
                TodayChip(
                    modifier = Modifier.weight(1f),
                    value = today.istighfar.toString(),
                    label = bi(lang, "استغفار اليوم", "Istighfar today"),
                    icon = Icons.Rounded.VolunteerActivism,
                    onClick = { onNavigate("istighfar") }
                )
                TodayChip(
                    modifier = Modifier.weight(1f),
                    value = today.ayat.toString(),
                    label = bi(lang, "آيات اليوم", "Ayahs today"),
                    icon = Icons.Rounded.MenuBook,
                    onClick = { onNavigate("quran") }
                )
            }

            // ---------------- Khatma progress ----------------
            val khatma = state.quran.khatma
            if (khatma != null) {
                Spacer(Modifier.height(14.dp))
                val frac = vm.khatmaFraction(khatma, content)
                ZikriCard(onClick = { onNavigate("khatma") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Bookmark, MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(lang, "ختمتك الحالية", "Current khatma"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(khatma.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Text("${(frac * 100).toInt()}%", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = bi(
                            lang,
                            "أتممت ${khatma.juzDone.size} من 30 جزءًا — تابع من حيث توقفت",
                            "Completed ${khatma.juzDone.size} of 30 juz — continue where you left off"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // ---------------- Quick links ----------------
            Spacer(Modifier.height(18.dp))
            SectionHeader(bi(lang, "روابط سريعة", "Quick links"))
            val links = listOf(
                QuickLink(bi(lang, "المسبحة", "Tasbih"), Icons.Rounded.SelfImprovement, "tasbih"),
                QuickLink(bi(lang, "الاستغفار", "Istighfar"), Icons.Rounded.VolunteerActivism, "istighfar"),
                QuickLink(bi(lang, "القرآن", "Quran"), Icons.Rounded.MenuBook, "quran"),
                QuickLink(bi(lang, "الأذكار", "Adhkar"), Icons.Rounded.Spa, "adhkar"),
                QuickLink(bi(lang, "الأحاديث", "Hadiths"), Icons.Rounded.FormatQuote, "hadith"),
                QuickLink(bi(lang, "ماذا أشعر؟", "How do I feel?"), Icons.Rounded.Psychology, "feelings"),
                QuickLink(bi(lang, "رفيق قلبي", "Heart companion"), Icons.Rounded.Favorite, "heart"),
                QuickLink(bi(lang, "أسماء الله", "99 Names"), Icons.Rounded.Stars, "names"),
                QuickLink(bi(lang, "مواقيت الصلاة", "Prayer times"), Icons.Rounded.AccessTime, "prayer"),
                QuickLink(bi(lang, "القبلة", "Qibla"), Icons.Rounded.Explore, "qibla"),
                QuickLink(bi(lang, "الختمة", "Khatma"), Icons.Rounded.Bookmark, "khatma"),
                QuickLink(bi(lang, "الإنجازات", "Achievements"), Icons.Rounded.EmojiEvents, "achievements"),
                QuickLink(bi(lang, "المكتبة", "Library"), Icons.Rounded.AutoStories, "library"),
                QuickLink(bi(lang, "الإحصائيات", "Stats"), Icons.Rounded.BarChart, "stats"),
                QuickLink(bi(lang, "المفضلة", "Favorites"), Icons.Rounded.FavoriteBorder, "favorites"),
                QuickLink(bi(lang, "بحث شامل", "Search"), Icons.Rounded.Search, "search")
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                links.chunked(4).forEach { rowLinks ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowLinks.forEach { link ->
                            QuickLinkItem(
                                link = link,
                                modifier = Modifier.weight(1f),
                                onClick = { onNavigate(link.route) }
                            )
                        }
                        repeat(4 - rowLinks.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }

            // ---------------- Ayah of the day ----------------
            Spacer(Modifier.height(20.dp))
            SectionHeader(bi(lang, "آية اليوم", "Verse of the day"))
            if (dailyAyah != null) {
                val (surah, ayah) = dailyAyah
                ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Text(
                        text = "﴿ ${ayah.t} ﴾",
                        fontFamily = Amiri,
                        fontSize = (22 * state.settings.fontScale).sp,
                        lineHeight = (38 * state.settings.fontScale).sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = bi(lang, "سورة ${surah.name} — الآية ${ayah.n}", "Surah ${surah.en} — Ayah ${ayah.n}"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    if (isEn && ayah.e.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = ayah.e,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        TonalButton(
                            text = bi(lang, "اقرأ في المصحف", "Read in Mushaf"),
                            icon = Icons.Rounded.MenuBook,
                            onClick = { onNavigate("surah/${surah.n}?ayah=${ayah.n}") }
                        )
                    }
                }
            }

            // ---------------- Hadith of the day ----------------
            Spacer(Modifier.height(20.dp))
            SectionHeader(
                bi(lang, "حديث اليوم", "Hadith of the day"),
                actionText = bi(lang, "المزيد", "More"),
                onAction = { onNavigate("hadith") }
            )
            ZikriCard(onClick = { onNavigate("hadith/${dailyHadith.id}") }) {
                Text(
                    text = pick(lang, dailyHadith.t, dailyHadith.e),
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = pick(lang, dailyHadith.g, dailyHadith.ge).ifBlank { bi(lang, "حديث", "Hadith") },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = pick(lang, dailyHadith.a, dailyHadith.ae),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // ---------------- Dua & Dhikr of the day ----------------
            Spacer(Modifier.height(20.dp))
            SectionHeader(bi(lang, "دعاء وذكر اليوم", "Dua & dhikr of the day"))
            if (dailyDua != null) {
                ZikriCard(onClick = { onNavigate("adhkar/${dailyDua.id}") }) {
                    Text(bi(lang, "دعاء اليوم", "Dua of the day"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = dailyDua.t,
                        fontFamily = Amiri,
                        fontSize = (19 * state.settings.fontScale).sp,
                        lineHeight = (32 * state.settings.fontScale).sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(dailyDua.r, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(12.dp))
            }
            ZikriCard(onClick = { onNavigate("tasbih") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.SelfImprovement, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "ذكر اليوم", "Dhikr of the day"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = pick(lang, dailyDhikr.ar, dailyDhikr.en),
                            fontFamily = Amiri,
                            fontSize = (19 * state.settings.fontScale).sp,
                            lineHeight = (30 * state.settings.fontScale).sp,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${bi(lang, "المصدر", "Source")}: ${dailyDhikr.src} • ${bi(lang, "التكرار", "Repeat")}: ${dailyDhikr.target}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // ---------------- Name of Allah ----------------
            if (dailyName != null) {
                Spacer(Modifier.height(20.dp))
                SectionHeader(
                    bi(lang, "اسم من أسماء الله", "A Name of Allah"),
                    actionText = bi(lang, "الـ 99 اسمًا", "All 99"),
                    onAction = { onNavigate("names") }
                )
                ZikriCard(onClick = { onNavigate("name/${dailyName.n}") }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dailyName.ar,
                                fontFamily = Amiri,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = pick(lang, dailyName.arM, dailyName.en),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = pick(lang, dailyName.arD, dailyName.enD),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(dailyName.tr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            // ---------------- Spiritual benefit ----------------
            if (dailyBenefit != null) {
                Spacer(Modifier.height(20.dp))
                SectionHeader(bi(lang, "فائدة إيمانية", "Spiritual benefit"))
                ZikriCard(onClick = { onNavigate("hadith/${dailyBenefit.first.id}") }) {
                    Row(verticalAlignment = Alignment.Top) {
                        IconBadge(Icons.Rounded.Stars, MaterialTheme.colorScheme.secondary)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dailyBenefit.second,
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = bi(lang, "من فوائد حديث: ", "From the benefits of: ") + pick(lang, dailyBenefit.first.t, dailyBenefit.first.e).take(70) + "…",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // ---------------- Latest community posts ----------------
            Spacer(Modifier.height(20.dp))
            SectionHeader(
                bi(lang, "أحدث المنشورات", "Latest posts"),
                actionText = bi(lang, "المجتمع", "Community"),
                onAction = { onNavigate("community") }
            )
            val latest = state.community.posts.filter { !it.hidden && it.authorName !in state.account.blocked }.take(3)
            if (latest.isEmpty()) {
                Text(
                    bi(lang, "لا توجد منشورات بعد.", "No posts yet."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                latest.forEach { post ->
                    ZikriCard(modifier = Modifier.padding(bottom = 10.dp), onClick = { onNavigate("community") }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    post.authorName.take(1),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                                Text(AppUtil.timeAgo(post.ts, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (post.type != "text") {
                                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = postTypeLabel(post.type, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        if (post.refBody.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = post.refBody,
                                fontFamily = if (post.type == "ayah" || post.type == "dua" || post.type == "dhikr") Amiri else null,
                                fontSize = if (post.type == "ayah" || post.type == "dua" || post.type == "dhikr") 18.sp else 15.sp,
                                lineHeight = if (post.type == "ayah" || post.type == "dua" || post.type == "dhikr") 30.sp else 22.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (post.text.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = post.text,
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Text("${post.likes}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(14.dp))
                            Icon(Icons.Rounded.FormatQuote, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.width(4.dp))
                            Text("${post.comments.size}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = bi(
                    lang,
                    "المحتوى الإسلامي في التطبيق من مصادر موثقة (القرآن الكريم، حصن المسلم، الموسوعة الحديثية). يُرجى مراجعة الأحكام الشرعية مع أهل العلم.",
                    "Islamic content is sourced from trusted references (Quran, Hisn al-Muslim, HadeethEnc). Please consult scholars for religious rulings."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )
        }
    }
}

@Composable
private fun DateChip(icon: ImageVector, text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        contentColor = Color.White,
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp), tint = GoldSoft)
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

@Composable
private fun TodayChip(modifier: Modifier, value: String, label: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2
        )
    }
}

data class QuickLink(val label: String, val icon: ImageVector, val route: String)

@Composable
private fun QuickLinkItem(link: QuickLink, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        IconBadge(link.icon, MaterialTheme.colorScheme.primary, size = 46)
        Spacer(Modifier.height(6.dp))
        Text(
            text = link.label,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            lineHeight = 14.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

fun postTypeLabel(type: String, lang: String): String = when (type) {
    "ayah" -> bi(lang, "آية", "Verse")
    "hadith" -> bi(lang, "حديث", "Hadith")
    "dua" -> bi(lang, "دعاء", "Dua")
    "dhikr" -> bi(lang, "ذكر", "Dhikr")
    "image" -> bi(lang, "صورة", "Image")
    else -> bi(lang, "منشور", "Post")
}

@Composable
fun rememberDummy() = Unit
