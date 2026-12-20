package com.zikri.islamicapp.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.util.NotificationHelper
import com.zikri.islamicapp.viewmodel.AppViewModel

@Composable
fun HeartScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val isEn = lang == "en"
    val today = AppUtil.todayKey()
    val day = state.heart.firstOrNull { it.date == today }
    val done = day?.items ?: emptyList()

    val items = listOf(
        HeartItem("morning", bi(lang, "أذكار الصباح", "Morning adhkar"), bi(lang, "حصن يومك بذكر الله", "Fortify your day with Allah's remembrance"), Icons.Rounded.Spa, "adhkar"),
        HeartItem("evening", bi(lang, "أذكار المساء", "Evening adhkar"), bi(lang, "اختم نهارك بذكر الله", "End your day with Allah's remembrance"), Icons.Rounded.Spa, "adhkar"),
        HeartItem("quran", bi(lang, "ورد القرآن", "Quran portion"), bi(lang, "اقرأ ولو صفحة بتدبر", "Read at least a page with reflection"), Icons.Rounded.MenuBook, "quran"),
        HeartItem("tasbih", bi(lang, "100 تسبيحة", "100 tasbih"), bi(lang, "سبحان الله وبحمده", "Subhan Allahi wa bihamdih"), Icons.Rounded.SelfImprovement, "tasbih"),
        HeartItem("istighfar", bi(lang, "100 استغفار", "100 istighfar"), bi(lang, "أستغفر الله وأتوب إليه", "Astaghfirullah wa atubu ilayh"), Icons.Rounded.VolunteerActivism, "istighfar"),
        HeartItem("salawat", bi(lang, "الصلاة على النبي ﷺ", "Salawat on the Prophet ﷺ"), bi(lang, "10 مرات على الأقل", "At least 10 times"), Icons.Rounded.Favorite, "tasbih"),
        HeartItem("hadith", bi(lang, "حديث اليوم", "Hadith of the day"), bi(lang, "اقرأ حديثًا وتدبر شرحه", "Read a hadith and its explanation"), Icons.Rounded.FormatQuote, "hadith"),
        HeartItem("dua", bi(lang, "دعاء صادق", "A sincere dua"), bi(lang, "ادعُ لنفسك ولوالديك والمسلمين", "Supplicate for yourself, your parents and the Muslims"), Icons.Rounded.Favorite, "adhkar")
    )
    val completed = items.count { it.key in done }
    val frac = completed.toFloat() / items.size.toFloat()
    val streak = run {
        var s = 0
        for (off in 0..60) {
            val d = state.heart.firstOrNull { it.date == AppUtil.todayKey(-off) }
            if (d != null && d.items.size >= 3) s++ else if (off > 0) break
        }
        s
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "رفيق قلبي", "Heart Companion"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                Text(
                    bi(lang, "ورفيقك اليومي", "Your daily companion"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    bi(lang, "خطوات صغيرة كل يوم تقرّبك من الله", "Small daily steps that bring you closer to Allah"),
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = AppUtil.hijriDate(lang) + " • " + AppUtil.gregorianDate(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$completed / ${items.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            bi(lang, "أيام الالتزام المتتالية: $streak", "Consecutive commitment days: $streak"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            SectionHeader(bi(lang, "ورد اليوم", "Today's checklist"))
            items.forEach { item ->
                val checked = item.key in done
                ZikriCard(
                    modifier = Modifier.padding(bottom = 8.dp),
                    contentPadding = PaddingValues(12.dp),
                    containerColor = if (checked) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surface,
                    onClick = { vm.toggleHeartItem(item.key) }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (checked) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        IconBadge(item.icon, MaterialTheme.colorScheme.primary, size = 36)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.title, style = MaterialTheme.typography.titleSmall)
                            Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton(onClick = { onNavigate(item.route) }) { Text(bi(lang, "فتح", "Open")) }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            ZikriCard {
                Text(bi(lang, "رسالة لقلبك", "A message for your heart"), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(6.dp))
                Text(
                    bi(
                        lang,
                        "«أحب الأعمال إلى الله أدومها وإن قل». لا تحقرن من المعروف شيئًا، وابدأ اليوم بخطوة صغيرة تُحسن بها علاقتك بالله، واستعن بالله ولا تعجز.",
                        "“The most beloved deeds to Allah are the most consistent, even if small.” Never belittle any good deed; start today with a small step that improves your relationship with Allah."
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 26.sp
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                bi(lang, "يُحفظ تقدمك اليومي على جهازك، ويعود إلى الصفر كل يوم لتبدأ من جديد بنية صادقة.", "Your daily progress is stored on your device and resets each day for a fresh, sincere start."),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

data class HeartItem(val key: String, val title: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val route: String)

@Composable
fun NotificationsScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val s = state.settings
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }
    fun askPermission() {
        if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canNotify(ctx)) {
            permLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "الإشعارات والتذكيرات", "Notifications & Reminders"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.NotificationsActive, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "إشعارات اختيارية قابلة للتخصيص", "Optional, customizable notifications"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            bi(lang, "فعّل ما يناسبك فقط، ويمكنك إيقافها في أي وقت.", "Enable only what suits you; you can turn them off anytime."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canNotify(ctx)) {
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(
                        text = bi(lang, "السماح بالإشعارات", "Allow notifications"),
                        icon = Icons.Rounded.NotificationsActive,
                        onClick = { askPermission() }
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            ZikriCard {
                SwitchRow(
                    bi(lang, "مواقيت الصلاة", "Prayer times"),
                    bi(lang, "تنبيه عند دخول وقت كل صلاة (يتطلب تحديد الموقع)", "Alert at each prayer time (requires location)"),
                    s.notifPrayer
                ) { on -> askPermission(); vm.setNotif("prayer", on) }
                SwitchRow(
                    bi(lang, "أذكار الصباح والمساء", "Morning & evening adhkar"),
                    bi(lang, "صباحًا 7:00 ومساءً 6:30", "7:00 AM and 6:30 PM"),
                    s.notifAdhkar
                ) { on -> askPermission(); vm.setNotif("adhkar", on) }
                SwitchRow(
                    bi(lang, "تذكير الاستغفار", "Istighfar reminder"),
                    bi(lang, "الوقت المحدد: ${String.format("%02d:%02d", state.istighfar.reminderHour, state.istighfar.reminderMinute)}", "Set time: ${String.format("%02d:%02d", state.istighfar.reminderHour, state.istighfar.reminderMinute)}"),
                    s.notifIstighfar
                ) { on -> askPermission(); vm.setNotif("istighfar", on) }
                SwitchRow(
                    bi(lang, "المحتوى اليومي", "Daily content"),
                    bi(lang, "آية وحديث ودعاء واسم يوميًا الساعة 9:00", "Daily verse, hadith, dua and Name at 9:00"),
                    s.notifDaily
                ) { on -> askPermission(); vm.setNotif("daily", on) }
                SwitchRow(
                    bi(lang, "ورد الختمة", "Khatma portion"),
                    bi(lang, "تذكير يومي الساعة 8:00 مساءً", "Daily reminder at 8:00 PM"),
                    s.notifKhatma
                ) { on -> askPermission(); vm.setNotif("khatma", on) }
                SwitchRow(
                    bi(lang, "التحديات", "Challenges"),
                    bi(lang, "تذكير أسبوعي بالتحديات الاختيارية", "Weekly reminder for optional challenges"),
                    s.notifChallenges
                ) { on -> askPermission(); vm.setNotif("challenges", on) }
            }

            Spacer(Modifier.height(12.dp))
            ZikriCard {
                Text(bi(lang, "نغمة تنبيه الصلاة", "Prayer alert sound"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "نغمة النظام", "System sound"), s.adhanSound == "default", { vm.setAdhanSound("default") })
                    Pill(bi(lang, "صامت", "Silent"), s.adhanSound == "silent", { vm.setAdhanSound("silent") })
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    bi(lang, "تُستخدم نغمة إشعارات النظام مع الاهتزاز. يمكنك تغيير نغمة قناة «أذان الصلاة» من إعدادات النظام.", "The system notification sound with vibration is used. You can change the “Prayer alerts” channel sound in system settings."),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(bi(lang, "إشعارات المجتمع والإدارة", "Community & admin notifications"))
            if (state.notifLog.isEmpty()) {
                ZikriCard {
                    Text(
                        bi(lang, "لا توجد إشعارات بعد. ستظهر هنا إشعارات الإدارة والمجتمع.", "No notifications yet. Admin and community notifications will appear here."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                state.notifLog.forEach { n ->
                    ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Rounded.Campaign, MaterialTheme.colorScheme.secondary, size = 36)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall)
                                Text(n.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(AppUtil.timeAgo(n.ts, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
