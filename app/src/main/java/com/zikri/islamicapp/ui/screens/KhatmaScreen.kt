package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.KhatmaState
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.StatBox
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@Composable
fun KhatmaScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val khatma = state.quran.khatma
    val lastRead = state.quran.lastRead
    var showNew by remember { mutableStateOf(false) }
    var showCancel by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "الختمة", "Khatma"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            if (khatma != null) {
                val frac = vm.khatmaFraction(khatma, content)
                val daysElapsed = (AppUtil.epochDay() - khatma.startDay).toInt().coerceAtLeast(0)
                val daysLeft = (khatma.planDays - daysElapsed).coerceAtLeast(0)
                val nextJuz = nextJuzToRead(khatma, content)
                val startFmt = SimpleDateFormat(if (isEn) "d MMM y" else "d MMM y", if (isEn) Locale.ENGLISH else Locale("ar"))
                val startStr = startFmt.format(Date(khatma.startDay * 86_400_000L))

                ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Bookmark, MaterialTheme.colorScheme.primary, size = 46)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(lang, "ختمتك الحالية", "Current khatma"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(khatma.name, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                bi(
                                    lang,
                                    "خطة ${khatma.planDays} يومًا • ${khatma.dailyJuz} جزء يوميًا • بدأت في $startStr",
                                    "${khatma.planDays}-day plan • ${khatma.dailyJuz} juz/day • started $startStr"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("${(frac * 100).toInt()}%", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = { frac },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StatBox("${khatma.juzDone.size}/30", bi(lang, "الأجزاء المكتملة", "Juz completed"), Modifier.weight(1f))
                        StatBox("$daysElapsed", bi(lang, "يومًا مضت", "Days elapsed"), Modifier.weight(1f))
                        StatBox("$daysLeft", bi(lang, "يومًا متبقية", "Days left"), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        PrimaryButton(
                            text = bi(lang, "استئناف القراءة", "Resume reading"),
                            icon = Icons.Rounded.PlayArrow,
                            onClick = {
                                val target = resumeTarget(khatma, content)
                                vm.setKhatmaMode(target.first)
                                onOpen("surah/${target.second}?ayah=${target.third}&juz=${target.first}")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        TonalButton(
                            text = bi(lang, "إلغاء", "Cancel"),
                            icon = Icons.Rounded.Delete,
                            onClick = { showCancel = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                ZikriCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.MenuBook, MaterialTheme.colorScheme.secondary, size = 44)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(lang, "وردك اليوم", "Today's portion"), style = MaterialTheme.typography.titleMedium)
                            Text(
                                bi(
                                    lang,
                                    "اقرأ الجزء ${nextJuz} — ${if (daysLeft == 0) "أنت في آخر أيام الخطة، اجتهد لإتمام الختمة" else "تبقّى $daysLeft يومًا لإتمام الختمة"}",
                                    "Read Juz $nextJuz — ${if (daysLeft == 0) "last days of your plan, push to finish" else "$daysLeft days left to complete"}"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TonalButton(
                        text = bi(lang, "افتح الجزء $nextJuz", "Open Juz $nextJuz"),
                        icon = Icons.Rounded.PlayArrow,
                        onClick = {
                            val j = content.juzInfo(nextJuz)
                            if (j != null) {
                                vm.setKhatmaMode(nextJuz)
                                onOpen("surah/${j.s}?ayah=${j.sa}&juz=${nextJuz}")
                            }
                        }
                    )
                }

                Spacer(Modifier.height(18.dp))
                SectionHeader(bi(lang, "الأجزاء الثلاثون", "The 30 Juz"))
                content.quran.juz.forEach { j ->
                    val done = j.n in khatma.juzDone
                    val last = khatma.juzLast[j.n]
                    val startG = content.juzStartGlobal(j.n)
                    val endG = content.juzEndGlobal(j.n)
                    val jFrac = when {
                        done -> 1f
                        last != null && endG >= startG -> ((last - startG + 1).toFloat() / (endG - startG + 1).toFloat()).coerceIn(0f, 1f)
                        else -> 0f
                    }
                    val s1 = content.surah(j.s)
                    val s2 = content.surah(j.e)
                    ZikriCard(
                        modifier = Modifier.padding(bottom = 8.dp),
                        contentPadding = PaddingValues(14.dp),
                        containerColor = if (done) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
                        onClick = {
                            vm.setKhatmaMode(j.n)
                            val startAyah = when {
                                last != null && last < endG -> content.ayahByGlobal(last + 1)?.second?.n ?: j.sa
                                else -> j.sa
                            }
                            val startSurah = when {
                                last != null && last < endG -> content.ayahByGlobal(last + 1)?.first?.n ?: j.s
                                else -> j.s
                            }
                            onOpen("surah/$startSurah?ayah=$startAyah&juz=${j.n}")
                        }
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
                                else Text(AppUtil.arabicIndic(j.n), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bi(lang, "الجزء ${j.n}", "Juz ${j.n}"), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    bi(
                                        lang,
                                        "من ${s1?.name ?: ""} ${j.sa} إلى ${s2?.name ?: ""} ${j.ea}",
                                        "From ${s1?.en ?: ""} ${j.sa} to ${s2?.en ?: ""} ${j.ea}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { jFrac },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = when {
                                    done -> bi(lang, "مكتمل", "Done")
                                    jFrac > 0f -> "${(jFrac * 100).toInt()}%"
                                    else -> bi(lang, "ابدأ", "Start")
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                // No active khatma
                ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                    Text(bi(lang, "ابدأ ختمة جديدة", "Start a new khatma"), style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        bi(
                            lang,
                            "قسّم القرآن الكريم إلى 30 جزءًا حقيقيًا من المصحف، وتابع تقدمك جزءًا بجزء. لا يكتمل الجزء إلا بالوصول إلى آخر آية فيه.",
                            "The Quran is divided into its authentic 30 juz; track your progress part by part. A juz is only completed when you reach its last ayah."
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = bi(lang, "إنشاء ختمة جديدة", "Create a new khatma"),
                        icon = Icons.Rounded.Bookmark,
                        onClick = { showNew = true }
                    )
                }
                if (lastRead != null) {
                    val s = content.surah(lastRead.surah)
                    Spacer(Modifier.height(12.dp))
                    ZikriCard(onClick = { onOpen("surah/${lastRead.surah}?ayah=${lastRead.ayah}") }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Rounded.MenuBook, MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(bi(lang, "استئناف القراءة", "Resume reading"), style = MaterialTheme.typography.titleMedium)
                                Text(
                                    bi(lang, "آخر موضع: سورة ${s?.name ?: ""} — الآية ${lastRead.ayah}", "Last position: Surah ${s?.en ?: ""} — Ayah ${lastRead.ayah}"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionHeader(bi(lang, "سجل الختمات", "Khatma history"))
            if (state.quran.khatmaHistory.isEmpty()) {
                ZikriCard {
                    Text(
                        bi(lang, "لم تُكمل أي ختمة بعد. عندما تُتمّ ختمة كاملة ستُسجَّل هنا مع تاريخها وعدد أيامها.", "No completed khatmas yet. Once you finish a full khatma it will be recorded here with its date and duration."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                state.quran.khatmaHistory.reversed().forEach { rec ->
                    val fmt = SimpleDateFormat("d MMM y", if (isEn) Locale.ENGLISH else Locale("ar"))
                    ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Rounded.EmojiEvents, MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(rec.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    bi(
                                        lang,
                                        "أُكملت في ${fmt.format(Date(rec.completedAt))} • $rec.days يومًا",
                                        "Completed ${fmt.format(Date(rec.completedAt))} • ${rec.days} days"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                bi(
                    lang,
                    "تقسيم الأجزاء مأخوذ من بيانات المصحف الموثوقة (بداية كل جزء وآخره: السورة والآية). نسبة الختمة تُحسب من تقدمك الفعلي في كل جزء.",
                    "Juz boundaries come from the trusted Quran dataset (start/end surah and ayah). The khatma percentage is computed from your actual progress in each juz."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showNew) {
        NewKhatmaDialog(
            lang = lang,
            onDismiss = { showNew = false },
            onStart = { name, days, daily ->
                vm.startKhatma(name, days, daily)
                showNew = false
                AppUtil.toast(ctx, bi(lang, "بدأت الختمة، وفقك الله", "Khatma started, may Allah help you"))
            }
        )
    }

    if (showCancel) {
        AlertDialog(
            onDismissRequest = { showCancel = false },
            title = { Text(bi(lang, "إلغاء الختمة", "Cancel khatma")) },
            text = { Text(bi(lang, "هل تريد إلغاء الختمة الحالية؟ سيُفقد تقدمك في هذه الختمة.", "Cancel the current khatma? Your progress in it will be lost.")) },
            confirmButton = {
                TextButton(onClick = {
                    vm.cancelKhatma()
                    showCancel = false
                }) { Text(bi(lang, "إلغاء الختمة", "Cancel khatma"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showCancel = false }) { Text(bi(lang, "تراجع", "Keep")) } }
        )
    }
}

private fun nextJuzToRead(k: KhatmaState, content: Content): Int {
    for (j in 1..30) {
        if (j in k.juzDone) continue
        val last = k.juzLast[j] ?: 0
        val end = content.juzEndGlobal(j)
        if (last < end) return j
    }
    return 1
}

/** Returns (juz, surah, ayah) for resuming the khatma. */
private fun resumeTarget(k: KhatmaState, content: Content): Triple<Int, Int, Int> {
    var bestJuz = 0
    var bestGlobal = 0
    k.juzLast.forEach { (j, g) -> if (g > bestGlobal) { bestGlobal = g; bestJuz = j } }
    if (bestJuz > 0) {
        val end = content.juzEndGlobal(bestJuz)
        if (bestGlobal < end) {
            val next = content.ayahByGlobal(bestGlobal + 1)
            if (next != null) return Triple(bestJuz, next.first.n, next.second.n)
        }
    }
    val j = nextJuzToRead(k, content)
    val info = content.juzInfo(j)
    return Triple(j, info?.s ?: 1, info?.sa ?: 1)
}

@Composable
private fun NewKhatmaDialog(lang: String, onDismiss: () -> Unit, onStart: (String, Int, Int) -> Unit) {
    val isEn = lang == "en"
    var name by remember { mutableStateOf(bi(lang, "ختمة القرآن الكريم", "Quran Khatma")) }
    var days by remember { mutableStateOf(30) }
    var customDays by remember { mutableStateOf("") }
    val effectiveDays = if (days > 0) days else customDays.toIntOrNull()?.coerceIn(1, 365) ?: 30
    val dailyJuz = ceil(30.0 / effectiveDays.toDouble()).toInt().coerceAtLeast(1)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(bi(lang, "ختمة جديدة", "New khatma")) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(bi(lang, "اسم الختمة", "Khatma name")) },
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                Text(bi(lang, "اختر الخطة", "Choose a plan"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "30 يومًا", "30 days"), days == 30, { days = 30 })
                    Pill(bi(lang, "60 يومًا", "60 days"), days == 60, { days = 60 })
                    Pill(bi(lang, "90 يومًا", "90 days"), days == 90, { days = 90 })
                    Pill(bi(lang, "مخصص", "Custom"), days == 0, { days = 0 })
                }
                if (days == 0) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customDays,
                        onValueChange = { customDays = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text(bi(lang, "عدد الأيام (1-365)", "Number of days (1-365)")) },
                        singleLine = true
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    bi(
                        lang,
                        "المطلوب يوميًا: $dailyJuz ${if (dailyJuz == 1) "جزء" else "أجزاء"} تقريبًا (30 جزءًا على $effectiveDays يومًا).",
                        "Daily target: about $dailyJuz juz (30 juz over $effectiveDays days)."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onStart(name, effectiveDays, dailyJuz) }) { Text(bi(lang, "ابدأ الختمة", "Start")) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(bi(lang, "إلغاء", "Cancel")) } }
    )
}
