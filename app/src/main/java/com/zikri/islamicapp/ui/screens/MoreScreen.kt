package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

@Composable
fun MoreScreen(vm: AppViewModel, state: UserState, lang: String, onNavigate: (String) -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var showPin by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 16.dp, bottom = 28.dp)
    ) {
        Text(bi(lang, "المزيد", "More"), style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        // Profile card
        ZikriCard(onClick = { onNavigate("auth") }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.account.name.take(1),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.account.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = if (state.account.mode == "email") state.account.email else bi(lang, "وضع الضيف — اضغط لتسجيل الدخول أو إنشاء حساب", "Guest mode — tap to sign in or create an account"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(8.dp))
        SectionHeader(bi(lang, "العبادة", "Worship"))
        MoreGroup(
            items = listOf(
                MoreItem(bi(lang, "المسبحة", "Tasbih"), bi(lang, "عدّاد التسبيح والاستغفار والصلاة على النبي", "Counter for tasbih, istighfar and salawat"), Icons.Rounded.SelfImprovement, "tasbih"),
                MoreItem(bi(lang, "الاستغفار", "Istighfar"), bi(lang, "صيغ صحيحة وأهداف وإحصائيات", "Authentic formulas, goals and stats"), Icons.Rounded.VolunteerActivism, "istighfar"),
                MoreItem(bi(lang, "الختمة", "Khatma"), bi(lang, "خطط 30 و60 و90 يومًا وخطة مخصصة", "30, 60, 90-day and custom plans"), Icons.Rounded.Bookmark, "khatma"),
                MoreItem(bi(lang, "رفيق قلبي", "Heart companion"), bi(lang, "وردك اليومي في خطوات بسيطة", "Your daily wird in simple steps"), Icons.Rounded.Favorite, "heart"),
                MoreItem(bi(lang, "الإنجازات", "Achievements"), bi(lang, "شاراتك وتقدمك", "Your badges and progress"), Icons.Rounded.EmojiEvents, "achievements")
            ),
            onNavigate = onNavigate
        )

        Spacer(Modifier.height(8.dp))
        SectionHeader(bi(lang, "المحتوى", "Content"))
        MoreGroup(
            items = listOf(
                MoreItem(bi(lang, "الأحاديث", "Hadith library"), bi(lang, "${state.readHadiths.size} حديثًا مقروءًا", "${state.readHadiths.size} hadiths read"), Icons.Rounded.FormatQuote, "hadith"),
                MoreItem(bi(lang, "ماذا أشعر؟", "How do I feel?"), bi(lang, "آيات وأدعية وأذكار لحالتك", "Verses, duas and adhkar for your state"), Icons.Rounded.Psychology, "feelings"),
                MoreItem(bi(lang, "أسماء الله الحسنى", "99 Names of Allah"), bi(lang, "المعنى والشرح والدليل", "Meanings, explanations and evidences"), Icons.Rounded.Stars, "names"),
                MoreItem(bi(lang, "المكتبة", "Library"), bi(lang, "كتب إسلامية موثوقة للقراءة", "Trusted Islamic books to read"), Icons.Rounded.AutoStories, "library"),
                MoreItem(bi(lang, "بحث شامل", "Unified search"), bi(lang, "بحث عربي وإنجليزي في كل الأقسام", "Arabic & English search across sections"), Icons.Rounded.Search, "search"),
                MoreItem(bi(lang, "المفضلة", "Favorites"), bi(lang, "أذكارك وأحاديثك وآياتك المحفوظة", "Your saved adhkar, hadiths and verses"), Icons.Rounded.FavoriteBorder, "favorites")
            ),
            onNavigate = onNavigate
        )

        Spacer(Modifier.height(8.dp))
        SectionHeader(bi(lang, "الأدوات", "Tools"))
        MoreGroup(
            items = listOf(
                MoreItem(bi(lang, "مواقيت الصلاة", "Prayer times"), bi(lang, "حسب موقعك وطرق حساب متعددة", "Based on your location with multiple methods"), Icons.Rounded.AccessTime, "prayer"),
                MoreItem(bi(lang, "بوصلة القبلة", "Qibla compass"), bi(lang, "تعمل دون إنترنت بعد تحديد الموقع", "Works offline after setting location"), Icons.Rounded.Explore, "qibla"),
                MoreItem(bi(lang, "الإحصائيات", "Statistics"), bi(lang, "يومية وأسبوعية وشهرية وخاصة بك", "Daily, weekly and monthly — private"), Icons.Rounded.BarChart, "stats"),
                MoreItem(bi(lang, "الإشعارات والتذكيرات", "Notifications & reminders"), bi(lang, "تخصيص تنبيهات الأذكار والصلاة والختمة", "Customize prayer, adhkar and khatma alerts"), Icons.Rounded.Notifications, "notifications")
            ),
            onNavigate = onNavigate
        )

        Spacer(Modifier.height(8.dp))
        SectionHeader(bi(lang, "الحساب والتطبيق", "Account & app"))
        MoreGroup(
            items = listOf(
                MoreItem(bi(lang, "الحساب والمزامنة", "Account & sync"), bi(lang, "تسجيل الدخول والمزامنة السحابية", "Sign in and cloud sync"), Icons.Rounded.Person, "auth"),
                MoreItem(bi(lang, "الإعدادات", "Settings"), bi(lang, "اللغة والمظهر والخط والإشعارات", "Language, theme, font and notifications"), Icons.Rounded.Settings, "settings")
            ),
            onNavigate = onNavigate
        )

        Spacer(Modifier.height(8.dp))
        ZikriCard(onClick = {
            if (vm.adminUnlocked.value) onNavigate("admin") else showPin = true
        }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge(Icons.Rounded.AdminPanelSettings, MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(bi(lang, "لوحة المسؤول", "Admin panel"), style = MaterialTheme.typography.titleMedium)
                    Text(
                        bi(lang, "محمية برمز PIN — للمشرفين فقط", "Protected by PIN — for administrators only"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    if (showPin) {
        AlertDialog(
            onDismissRequest = { showPin = false },
            title = { Text(bi(lang, "رمز المسؤول", "Administrator PIN")) },
            text = {
                Column {
                    Text(
                        bi(lang, "أدخل رمز PIN للوصول إلى لوحة الإدارة.", "Enter the PIN to access the admin panel."),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = pin,
                        onValueChange = { pin = it.filter { c -> c.isDigit() }.take(8) },
                        label = { Text(bi(lang, "رمز PIN", "PIN")) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (vm.unlockAdmin(pin)) {
                        showPin = false
                        pin = ""
                        onNavigate("admin")
                    } else {
                        AppUtil.toast(ctx, bi(lang, "رمز غير صحيح", "Incorrect PIN"))
                    }
                }) { Text(bi(lang, "دخول", "Enter")) }
            },
            dismissButton = {
                TextButton(onClick = { showPin = false; pin = "" }) { Text(bi(lang, "إلغاء", "Cancel")) }
            }
        )
    }
}

data class MoreItem(val title: String, val subtitle: String, val icon: ImageVector, val route: String)

@Composable
private fun MoreGroup(items: List<MoreItem>, onNavigate: (String) -> Unit) {
    ZikriCard(contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 4.dp)) {
        items.forEachIndexed { index, item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigate(item.route) }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBadge(item.icon, MaterialTheme.colorScheme.primary, size = 40)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall)
                    Text(item.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (index != items.lastIndex) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                )
            }
        }
    }
}
