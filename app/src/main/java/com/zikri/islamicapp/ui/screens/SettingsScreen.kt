package com.zikri.islamicapp.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.zikri.islamicapp.BuildConfig
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.util.NotificationHelper
import com.zikri.islamicapp.viewmodel.AppViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val s = state.settings
    var showPinDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var newPin by remember { mutableStateOf("") }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    fun requestNotifPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canNotify(ctx)) {
            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "الإعدادات", "Settings"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            SectionHeader(bi(lang, "اللغة والمظهر", "Language & appearance"))
            ZikriCard {
                Text(bi(lang, "لغة التطبيق", "App language"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill("العربية", s.lang == "ar", { vm.setLang("ar") })
                    Pill("English", s.lang == "en", { vm.setLang("en") })
                }
                Spacer(Modifier.height(16.dp))
                Text(bi(lang, "المظهر", "Theme"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "تلقائي", "System"), s.theme == "system", { vm.setTheme("system") })
                    Pill(bi(lang, "فاتح", "Light"), s.theme == "light", { vm.setTheme("light") })
                    Pill(bi(lang, "داكن", "Dark"), s.theme == "dark", { vm.setTheme("dark") })
                    Pill("AMOLED", s.theme == "amoled", { vm.setTheme("amoled") })
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    "${bi(lang, "حجم خط التطبيق", "App font size")}: ${(s.fontScale * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = s.fontScale,
                    onValueChange = { vm.setFontScale(it) },
                    valueRange = 0.8f..1.4f,
                    steps = 5
                )
                Text(
                    "${bi(lang, "حجم خط المصحف", "Quran font size")}: ${(s.quranFontScale * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall
                )
                Slider(
                    value = s.quranFontScale,
                    onValueChange = { vm.setQuranFontScale(it) },
                    valueRange = 0.8f..1.8f,
                    steps = 9
                )
                SwitchRow(
                    title = bi(lang, "الوضع الليلي في المصحف", "Night mode in Mushaf"),
                    subtitle = bi(lang, "خلفية داكنة مريحة لقراءة القرآن", "Comfortable dark background for Quran reading"),
                    checked = s.quranNight,
                    onChange = { vm.setQuranNight(it) }
                )
            }

            Spacer(Modifier.height(8.dp))
            SectionHeader(bi(lang, "الإشعارات والتذكيرات", "Notifications & reminders"))
            ZikriCard {
                if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canNotify(ctx)) {
                    TonalButton(
                        text = bi(lang, "السماح بالإشعارات", "Allow notifications"),
                        onClick = { requestNotifPermissionIfNeeded() },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                }
                SwitchRow(
                    bi(lang, "تنبيهات مواقيت الصلاة", "Prayer time alerts"),
                    bi(lang, "تنبيه عند دخول وقت كل صلاة", "Alert when each prayer time begins"),
                    s.notifPrayer
                ) { on -> requestNotifPermissionIfNeeded(); vm.setNotif("prayer", on) }
                SwitchRow(
                    bi(lang, "تذكير أذكار الصباح والمساء", "Morning & evening adhkar"),
                    bi(lang, "صباحًا 7:00 ومساءً 6:30", "7:00 AM and 6:30 PM"),
                    s.notifAdhkar
                ) { on -> requestNotifPermissionIfNeeded(); vm.setNotif("adhkar", on) }
                SwitchRow(
                    bi(lang, "تذكير الاستغفار", "Istighfar reminder"),
                    bi(lang, "يُضبط وقته من قسم الاستغفار", "Time is set in the Istighfar section"),
                    s.notifIstighfar
                ) { on -> requestNotifPermissionIfNeeded(); vm.setNotif("istighfar", on) }
                SwitchRow(
                    bi(lang, "المحتوى اليومي", "Daily content"),
                    bi(lang, "آية وحديث ودعاء واسم يوميًا", "Daily verse, hadith, dua and Name"),
                    s.notifDaily
                ) { on -> requestNotifPermissionIfNeeded(); vm.setNotif("daily", on) }
                SwitchRow(
                    bi(lang, "ورد الختمة", "Khatma portion"),
                    bi(lang, "تذكير يومي بورد الختمة", "Daily reminder for your khatma portion"),
                    s.notifKhatma
                ) { on -> requestNotifPermissionIfNeeded(); vm.setNotif("khatma", on) }
                SwitchRow(
                    bi(lang, "التحديات", "Challenges"),
                    bi(lang, "تذكير أسبوعي بالتحديات الاختيارية", "Weekly reminder for optional challenges"),
                    s.notifChallenges
                ) { on -> requestNotifPermissionIfNeeded(); vm.setNotif("challenges", on) }
                Spacer(Modifier.height(10.dp))
                Text(bi(lang, "نغمة تنبيه الصلاة", "Prayer alert sound"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "نغمة النظام", "System sound"), s.adhanSound == "default", { vm.setAdhanSound("default") })
                    Pill(bi(lang, "صامت", "Silent"), s.adhanSound == "silent", { vm.setAdhanSound("silent") })
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    bi(
                        lang,
                        "ملاحظة: يُستخدم تنبيه النظام مع الاهتزاز؛ يمكنك اختيار نغمة الأذان من إعدادات النظام.",
                        "Note: the system notification sound with vibration is used; you can pick an adhan tone in system settings."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            SectionHeader(bi(lang, "الموقع والقبلة", "Location & Qibla"))
            ZikriCard {
                Text(
                    text = if (s.lat != null && s.lon != null) {
                        bi(lang, "الموقع الحالي: ", "Current location: ") + s.city.ifBlank { "${"%.3f".format(s.lat)}, ${"%.3f".format(s.lon)}" }
                    } else {
                        bi(lang, "لم يُحدَّد الموقع بعد.", "Location not set yet.")
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    bi(
                        lang,
                        "يمكنك تحديد موقعك من شاشة مواقيت الصلاة (بإذن الموقع) أو باختيار مدينتك. تعمل المواقيت والقبلة دون إنترنت بعد ذلك.",
                        "Set your location from the Prayer Times screen (with location permission) or pick your city. Times and Qibla then work offline."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(8.dp))
            SectionHeader(bi(lang, "الحساب والخصوصية", "Account & privacy"))
            ZikriCard {
                Text(
                    text = if (state.account.mode == "email") "${state.account.name} • ${state.account.email}"
                    else bi(lang, "وضع الضيف", "Guest mode"),
                    style = MaterialTheme.typography.titleSmall
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    bi(
                        lang,
                        "المزامنة السحابية اختيارية وتتطلب إعداد خادم Supabase. لا تُخزَّن أي مفاتيح سرية داخل التطبيق.",
                        "Cloud sync is optional and requires a configured Supabase backend. No secret keys are embedded in the app."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TonalButton(
                        text = bi(lang, "مزامنة الآن", "Sync now"),
                        onClick = { vm.syncNow() }
                    )
                    Text(
                        text = if (vm.cloudConfigured) bi(lang, "الخادم مهيأ", "Backend configured")
                        else bi(lang, "الخادم غير مهيأ", "Backend not configured"),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (vm.cloudConfigured) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (state.lastSync > 0) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        bi(lang, "آخر مزامنة: ", "Last sync: ") + AppUtil.timeAgo(state.lastSync, lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                SwitchRow(
                    bi(lang, "مشاركة إحصائياتي مع المجتمع", "Share my stats with the community"),
                    bi(lang, "إحصائياتك خاصة ولا تُعرض إلا بموافقتك", "Your stats are private unless you opt in"),
                    s.shareStats
                ) { vm.setShareStats(it) }
            }

            Spacer(Modifier.height(8.dp))
            SectionHeader(bi(lang, "الأمان", "Security"))
            ZikriCard {
                TonalButton(
                    text = bi(lang, "تغيير رمز لوحة المسؤول", "Change admin PIN"),
                    onClick = { newPin = ""; showPinDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                TonalButton(
                    text = bi(lang, "حذف الحساب وجميع البيانات", "Delete account & all data"),
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    bi(lang, "يحذف هذا الإجراء بياناتك المحلية نهائيًا (المفضلة، التقدم، الإحصائيات، المنشورات).", "This permanently deletes your local data (favorites, progress, stats, posts)."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(8.dp))
            SectionHeader(bi(lang, "حول التطبيق", "About"))
            ZikriCard {
                Text("ZIKRI – ذِكري", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                Text(bi(lang, "رفيقك اليومي لذكر الله • الإصدار ${BuildConfig.VERSION_NAME}", "Your daily companion for the remembrance of Allah • v${BuildConfig.VERSION_NAME}"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Text(
                    bi(
                        lang,
                        "المصادر: النص القرآني بالرسم العثماني (مشروع تنزيل/Tanzil.net) مع ترجمة المعاني (Saheeh International) والتفسير الميسر؛ الأذكار من حصن المسلم؛ الأحاديث من الموسوعة الحديثية HadeethEnc مع بيان الدرجة والمصدر؛ التلاوات من Islamic Network وEveryAyah؛ مواقيت الصلاة محسوبة فلكيًا على الجهاز.",
                        "Sources: Uthmani Quran text (Tanzil.net) with Saheeh International translation and Al-Muyassar tafsir; adhkar from Hisn al-Muslim; hadiths from HadeethEnc with grades and sources; recitations from Islamic Network and EveryAyah; prayer times computed astronomically on-device."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    bi(
                        lang,
                        "تنبيه: التطبيق أداة مساعدة، ولا يُغني عن سؤال أهل العلم في الأحكام الشرعية. النصوص الدينية منقولة من مصادرها ولم تُؤلَّف آليًا.",
                        "Disclaimer: this app is a study aid and does not replace consulting qualified scholars. Religious texts are reproduced from their sources and are not AI-generated."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text(bi(lang, "رمز مسؤول جديد", "New admin PIN")) },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { newPin = it.filter { c -> c.isDigit() }.take(8) },
                    label = { Text(bi(lang, "4 إلى 8 أرقام", "4 to 8 digits")) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newPin.length in 4..8) {
                        vm.setAdminPin(newPin)
                        showPinDialog = false
                        AppUtil.toast(ctx, bi(lang, "تم تغيير رمز المسؤول", "Admin PIN changed"))
                    } else {
                        AppUtil.toast(ctx, bi(lang, "الرمز يجب أن يكون 4 أرقام على الأقل", "PIN must be at least 4 digits"))
                    }
                }) { Text(bi(lang, "حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(bi(lang, "حذف الحساب والبيانات", "Delete account & data")) },
            text = {
                Text(
                    bi(
                        lang,
                        "هل أنت متأكد؟ سيتم حذف جميع بياناتك المحلية نهائيًا ولا يمكن التراجع عن هذا الإجراء.",
                        "Are you sure? All your local data will be permanently deleted and this cannot be undone."
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.deleteAccount()
                }) { Text(bi(lang, "حذف نهائي", "Delete"), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
