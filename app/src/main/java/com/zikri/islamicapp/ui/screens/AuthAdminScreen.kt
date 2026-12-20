package com.zikri.islamicapp.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zikri.islamicapp.BuildConfig
import com.zikri.islamicapp.data.Content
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
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star

@Composable
fun AuthScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var mode by remember { mutableStateOf("login") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var showDelete by remember { mutableStateOf(false) }

    fun errText(code: String): String = when (code) {
        "invalid_email" -> bi(lang, "أدخل بريدًا إلكترونيًا صحيحًا", "Enter a valid email address")
        "weak_password" -> bi(lang, "كلمة المرور يجب أن تكون 6 أحرف على الأقل", "Password must be at least 6 characters")
        "email_exists" -> bi(lang, "هذا البريد مسجل مسبقًا", "This email is already registered")
        "not_found" -> bi(lang, "لا يوجد حساب بهذا البريد", "No account found with this email")
        "wrong_password" -> bi(lang, "كلمة المرور غير صحيحة", "Incorrect password")
        else -> bi(lang, "حدث خطأ، حاول مرة أخرى", "Something went wrong, try again")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "الحساب والمزامنة", "Account & Sync"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            if (state.account.mode == "email") {
                ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Rounded.Person, MaterialTheme.colorScheme.primary, size = 48)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(state.account.name, style = MaterialTheme.typography.titleLarge)
                            Text(state.account.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                bi(lang, "تاريخ الإنشاء: ", "Member since: ") + AppUtil.timeAgo(state.account.createdAt, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (state.account.isModerator) {
                            Text(bi(lang, "مشرف", "Moderator"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TonalButton(
                            text = bi(lang, "تسجيل الخروج", "Sign out"),
                            onClick = {
                                vm.logout()
                                AppUtil.toast(ctx, bi(lang, "تم تسجيل الخروج", "Signed out"))
                            }
                        )
                        TonalButton(
                            text = bi(lang, "حذف الحساب", "Delete account"),
                            icon = Icons.Rounded.Delete,
                            onClick = { showDelete = true }
                        )
                    }
                }
            } else {
                ZikriCard {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pill(bi(lang, "دخول", "Sign in"), mode == "login", { mode = "login"; error = "" })
                        Pill(bi(lang, "حساب جديد", "Sign up"), mode == "signup", { mode = "signup"; error = "" })
                        Pill(bi(lang, "استعادة", "Reset"), mode == "reset", { mode = "reset"; error = "" })
                    }
                    Spacer(Modifier.height(12.dp))
                    if (mode == "signup") {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(bi(lang, "الاسم", "Name")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(bi(lang, "البريد الإلكتروني", "Email")) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    if (mode != "reset") {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text(bi(lang, "كلمة المرور", "Password")) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        OutlinedTextField(
                            value = newPass,
                            onValueChange = { newPass = it },
                            label = { Text(bi(lang, "كلمة المرور الجديدة", "New password")) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (error.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(Modifier.height(12.dp))
                    PrimaryButton(
                        text = when (mode) {
                            "login" -> bi(lang, "تسجيل الدخول", "Sign in")
                            "signup" -> bi(lang, "إنشاء الحساب", "Create account")
                            else -> bi(lang, "إعادة تعيين كلمة المرور", "Reset password")
                        },
                        onClick = {
                            val res = when (mode) {
                                "login" -> vm.login(email, password)
                                "signup" -> vm.signUp(email, password, name)
                                else -> vm.resetPassword(email, newPass)
                            }
                            if (res == null) {
                                error = ""
                                password = ""
                                newPass = ""
                                AppUtil.toast(
                                    ctx,
                                    when (mode) {
                                        "login" -> bi(lang, "مرحبًا بك", "Welcome back")
                                        "signup" -> bi(lang, "تم إنشاء الحساب", "Account created")
                                        else -> bi(lang, "تم تعيين كلمة المرور الجديدة", "New password set")
                                    }
                                )
                                mode = "login"
                            } else {
                                error = errText(res)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    TonalButton(
                        text = bi(lang, "المتابعة كضيف", "Continue as guest"),
                        onClick = { vm.continueAsGuest(); onBack() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            ZikriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.CloudSync, MaterialTheme.colorScheme.primary, size = 44)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "المزامنة السحابية", "Cloud sync"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (vm.cloudConfigured) bi(lang, "الخادم مهيأ — يمكنك مزامنة بياناتك", "Backend configured — you can sync your data")
                            else bi(lang, "غير مهيأة — التطبيق يعمل محليًا بالكامل", "Not configured — the app works fully locally"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    bi(
                        lang,
                        "المزامنة اختيارية وتستخدم مفاتيح عامة تُضبط وقت البناء (ZIKRI_SUPABASE_URL و ZIKRI_SUPABASE_ANON_KEY) ولا تُخزَّن أي مفاتيح سرية داخل التطبيق. المفضلة وتقدم القرآن والإحصائيات تُحفظ محليًا دائمًا.",
                        "Sync is optional and uses public keys configured at build time (ZIKRI_SUPABASE_URL and ZIKRI_SUPABASE_ANON_KEY); no secret keys are stored in the app. Favorites, Quran progress and stats are always saved locally."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TonalButton(text = bi(lang, "مزامنة الآن", "Sync now"), onClick = { vm.syncNow() })
                    if (state.lastSync > 0) {
                        Text(
                            bi(lang, "آخر مزامنة ", "Last sync ") + AppUtil.timeAgo(state.lastSync, lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Text(
                bi(
                    lang,
                    "ملاحظة: الحسابات في هذا الإصدار محلية على الجهاز (كلمات المرور تُخزَّن بصيغة مشفّرة Hash مع Salt). لا تُرسل بياناتك إلى أي خادم إلا عند تفعيل المزامنة.",
                    "Note: accounts in this version are local to the device (passwords are stored salted & hashed). No data leaves your device unless cloud sync is enabled."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text(bi(lang, "حذف الحساب والبيانات", "Delete account & data")) },
            text = { Text(bi(lang, "سيتم حذف حسابك وجميع بياناتك المحلية نهائيًا. هل أنت متأكد؟", "Your account and all local data will be permanently deleted. Are you sure?")) },
            confirmButton = {
                TextButton(onClick = { showDelete = false; vm.deleteAccount() }) {
                    Text(bi(lang, "حذف نهائي", "Delete"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

@Composable
fun AdminScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val unlocked by vm.adminUnlocked.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf("overview") }
    var notifTitle by remember { mutableStateOf("") }
    var notifBody by remember { mutableStateOf("") }
    var showReset by remember { mutableStateOf(false) }

    if (!unlocked) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZikriTopBar(title = bi(lang, "لوحة المسؤول", "Admin Panel"), onBack = onBack)
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                IconBadge(Icons.Rounded.Lock, MaterialTheme.colorScheme.error, size = 64)
                Spacer(Modifier.height(12.dp))
                Text(bi(lang, "غير مصرح بالوصول", "Access denied"), style = MaterialTheme.typography.titleLarge)
                Text(
                    bi(lang, "لوحة المسؤول محمية برمز PIN ولا يمكن للمستخدم العادي الوصول إليها. أدخل الرمز من صفحة «المزيد».", "The admin panel is PIN-protected and inaccessible to regular users. Enter the PIN from the More page."),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(
            title = bi(lang, "لوحة المسؤول", "Admin Panel"),
            onBack = onBack,
            actions = {
                TonalButton(
                    text = bi(lang, "قفل", "Lock"),
                    icon = Icons.Rounded.Lock,
                    onClick = { vm.lockAdmin(); onBack() }
                )
            }
        )
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Pill(bi(lang, "نظرة عامة", "Overview"), tab == "overview", { tab = "overview" }) }
            item { Pill(bi(lang, "المستخدمون", "Users"), tab == "users", { tab = "users" }) }
            item { Pill(bi(lang, "المنشورات", "Posts"), tab == "posts", { tab = "posts" }) }
            item { Pill(bi(lang, "البلاغات", "Reports"), tab == "reports", { tab = "reports" }) }
            item { Pill(bi(lang, "المجموعات", "Groups"), tab == "groups", { tab = "groups" }) }
            item { Pill(bi(lang, "الإشعارات", "Notifications"), tab == "notify", { tab = "notify" }) }
            item { Pill(bi(lang, "المحتوى", "Content"), tab == "content", { tab = "content" }) }
            item { Pill(bi(lang, "الإعدادات", "Settings"), tab == "settings", { tab = "settings" }) }
        }
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            when (tab) {
                "overview" -> {
                    val openReports = state.community.reports.count { !it.resolved }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StatBox("${state.users.size}", bi(lang, "الحسابات", "Accounts"), Modifier.weight(1f))
                        StatBox("${state.community.posts.size}", bi(lang, "المنشورات", "Posts"), Modifier.weight(1f))
                        StatBox("$openReports", bi(lang, "بلاغات مفتوحة", "Open reports"), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        StatBox("${state.community.groups.size}", bi(lang, "المجموعات", "Groups"), Modifier.weight(1f))
                        StatBox("${state.community.challenges.size}", bi(lang, "التحديات", "Challenges"), Modifier.weight(1f))
                        StatBox("${state.community.conversations.size}", bi(lang, "المحادثات", "Chats"), Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(12.dp))
                    ZikriCard {
                        Text(bi(lang, "حالة الخادم والمزامنة", "Server & sync status"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        AdminLine(bi(lang, "الخادم السحابي", "Cloud backend"), if (vm.cloudConfigured) bi(lang, "مهيأ (Supabase)", "Configured (Supabase)") else bi(lang, "غير مهيأ — وضع محلي", "Not configured — local mode"))
                        AdminLine(bi(lang, "آخر مزامنة", "Last sync"), if (state.lastSync > 0) AppUtil.timeAgo(state.lastSync, lang) else bi(lang, "لا يوجد", "None"))
                        AdminLine(bi(lang, "إصدار التطبيق", "App version"), BuildConfig.VERSION_NAME)
                        AdminLine(bi(lang, "حالة الجلسة", "Session"), bi(lang, "مسؤول محلي (PIN)", "Local admin (PIN)"))
                    }
                    Spacer(Modifier.height(12.dp))
                    ZikriCard {
                        Text(bi(lang, "إحصائيات المحتوى", "Content statistics"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        AdminLine(bi(lang, "السور", "Surahs"), "${content.quran.surahs.size}")
                        AdminLine(bi(lang, "الآيات", "Ayahs"), "${content.quran.surahs.sumOf { it.count }}")
                        AdminLine(bi(lang, "الأحاديث", "Hadiths"), "${content.hadiths.size}")
                        AdminLine(bi(lang, "الأذكار والأدعية", "Adhkar & duas"), "${content.adhkar.size}")
                        AdminLine(bi(lang, "أسماء الله", "Names of Allah"), "${content.names.size}")
                        AdminLine(bi(lang, "حالات «ماذا أشعر؟»", "Feeling states"), "${content.moods.size}")
                        AdminLine(bi(lang, "كتب المكتبة", "Library books"), "${content.books.size}")
                    }
                }

                "users" -> {
                    ZikriCard {
                        Text(bi(lang, "إدارة المستخدمين والمشرفين", "Manage users & moderators"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            bi(lang, "الحسابات المسجلة على هذا الجهاز. يمكنك منح صفة مشرف أو حذف حساب.", "Accounts registered on this device. You can grant moderator status or delete an account."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    if (state.users.isEmpty()) {
                        ZikriCard { Text(bi(lang, "لا توجد حسابات مسجلة بعد (المستخدم الحالي ضيف).", "No registered accounts yet (current user is a guest)."), style = MaterialTheme.typography.bodyMedium) }
                    }
                    state.users.forEach { u ->
                        ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Rounded.Person, MaterialTheme.colorScheme.primary, size = 38)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(u.name, style = MaterialTheme.typography.titleSmall)
                                    Text(u.email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TonalButton(
                                    text = if (u.isModerator) bi(lang, "إلغاء الإشراف", "Remove mod") else bi(lang, "ترقية لمشرف", "Make moderator"),
                                    onClick = { vm.adminSetModerator(u.email, !u.isModerator) }
                                )
                                Spacer(Modifier.width(6.dp))
                                TonalButton(
                                    text = bi(lang, "حذف", "Delete"),
                                    icon = Icons.Rounded.Delete,
                                    onClick = { vm.adminDeleteUser(u.email) }
                                )
                            }
                        }
                    }
                }

                "posts" -> {
                    ZikriCard {
                        Text(bi(lang, "مراجعة المنشورات", "Post moderation"), style = MaterialTheme.typography.titleMedium)
                        Text(bi(lang, "إخفاء أو حذف المنشورات المخالفة. المنشورات المخفية لا تظهر في التغذية.", "Hide or delete violating posts. Hidden posts do not appear in the feed."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    state.community.posts.forEach { p ->
                        ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${p.authorName} • ${postTypeLabel(p.type, lang)}" + if (p.hidden) " • " + bi(lang, "مخفي", "hidden") else "", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(p.refBody.ifBlank { p.text }.take(140), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                    Text("${bi(lang, "إعجابات", "Likes")}: ${p.likes} • ${bi(lang, "بلاغات", "Reports")}: ${p.reports}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TonalButton(text = if (p.hidden) bi(lang, "إظهار", "Show") else bi(lang, "إخفاء", "Hide"), onClick = { vm.hidePost(p.id) })
                                Spacer(Modifier.width(6.dp))
                                TonalButton(text = bi(lang, "حذف", "Delete"), onClick = { vm.adminDeletePost(p.id) })
                            }
                        }
                    }
                }

                "reports" -> {
                    ZikriCard {
                        Text(bi(lang, "بلاغات المحتوى", "Content reports"), style = MaterialTheme.typography.titleMedium)
                        Text(bi(lang, "راجع البلاغات واتخذ الإجراء المناسب تجاه المنشور.", "Review reports and take appropriate action on the post."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (state.community.reports.isEmpty()) {
                        ZikriCard { Text(bi(lang, "لا توجد بلاغات.", "No reports."), style = MaterialTheme.typography.bodyMedium) }
                    }
                    state.community.reports.forEach { r ->
                        val post = state.community.posts.firstOrNull { it.id == r.targetId }
                        ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Rounded.Flag, if (r.resolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error, size = 38)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(r.reason, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        (post?.let { it.authorName + ": " + it.refBody.ifBlank { it.text }.take(70) } ?: r.targetId) + " • " + AppUtil.timeAgo(r.ts, lang),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2
                                    )
                                    Text(
                                        if (r.resolved) bi(lang, "تمت المعالجة", "Resolved") else bi(lang, "قيد المراجعة", "Pending"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (r.resolved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                    )
                                }
                                if (!r.resolved) {
                                    TonalButton(text = bi(lang, "معالجة", "Resolve"), onClick = { vm.adminResolveReport(r.id) })
                                    Spacer(Modifier.width(6.dp))
                                    TonalButton(text = bi(lang, "حذف المنشور", "Delete post"), onClick = {
                                        vm.adminDeletePost(r.targetId)
                                        vm.adminResolveReport(r.id)
                                    })
                                }
                            }
                        }
                    }
                }

                "groups" -> {
                    ZikriCard {
                        Text(bi(lang, "إدارة المجموعات", "Group management"), style = MaterialTheme.typography.titleMedium)
                        Text(bi(lang, "حذف المجموعات المخالفة أو غير النشطة.", "Remove violating or inactive groups."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    state.community.groups.forEach { g ->
                        ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Rounded.Groups, MaterialTheme.colorScheme.primary, size = 38)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(g.name, style = MaterialTheme.typography.titleSmall)
                                    Text("${g.category} • ${g.members} ${bi(lang, "عضوًا", "members")} • ${g.posts.size} ${bi(lang, "منشورًا", "posts")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                TonalButton(text = bi(lang, "حذف", "Delete"), onClick = { vm.adminDeleteGroup(g.id) })
                            }
                        }
                    }
                }

                "notify" -> {
                    ZikriCard {
                        Text(bi(lang, "إرسال إشعار للمستخدمين", "Send a notification"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = notifTitle, onValueChange = { notifTitle = it }, label = { Text(bi(lang, "العنوان", "Title")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = notifBody, onValueChange = { notifBody = it }, label = { Text(bi(lang, "النص", "Body")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = bi(lang, "إرسال الإشعار", "Send notification"),
                            icon = Icons.Rounded.Campaign,
                            onClick = {
                                if (notifTitle.isBlank()) {
                                    AppUtil.toast(ctx, bi(lang, "أدخل عنوان الإشعار", "Enter a title"))
                                } else {
                                    vm.adminSendNotification(notifTitle, notifBody)
                                    notifTitle = ""
                                    notifBody = ""
                                }
                            }
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(bi(lang, "سجل الإشعارات المرسلة", "Sent notifications log"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    if (state.notifLog.isEmpty()) {
                        Text(bi(lang, "لم تُرسل إشعارات بعد.", "No notifications sent yet."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        state.notifLog.forEach { n ->
                            ZikriCard(modifier = Modifier.padding(bottom = 6.dp), contentPadding = PaddingValues(12.dp)) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall)
                                Text(n.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(AppUtil.timeAgo(n.ts, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                "content" -> {
                    ZikriCard {
                        Text(bi(lang, "إدارة المحتوى الإسلامي والمكتبة", "Islamic content & library management"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            bi(lang, "المحتوى الديني محفوظ داخل التطبيق من مصادر موثقة (القرآن الكريم، حصن المسلم، الموسوعة الحديثية) ولا يُعدَّل آليًا. تُدار الإضافات والتحديثات عبر تحديث ملفات المصادر في مجلد assets ثم إعادة البناء.", "Religious content is bundled from trusted sources (Quran, Hisn al-Muslim, HadeethEnc) and is never machine-generated. Additions and updates are managed by updating the source files in the assets folder and rebuilding."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    content.books.forEach { b ->
                        ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Rounded.Star, MaterialTheme.colorScheme.secondary, size = 36)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pick(lang, b.title, b.titleEn), style = MaterialTheme.typography.titleSmall)
                                    Text("${b.chapters.size} ${bi(lang, "فصلًا", "chapters")} • ${pick(lang, b.cat, b.catEn)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(b.license, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            }
                        }
                    }
                }

                else -> {
                    ZikriCard {
                        Text(bi(lang, "إعدادات التطبيق", "App settings"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        AdminLine(bi(lang, "اللغة", "Language"), if (isEn) "English" else "العربية")
                        AdminLine(bi(lang, "المظهر", "Theme"), state.settings.theme)
                        AdminLine(bi(lang, "طريقة حساب الصلاة", "Prayer method"), state.settings.calcMethod)
                        AdminLine(bi(lang, "رمز المسؤول", "Admin PIN"), bi(lang, "محمي — يُغيَّر من الإعدادات", "Protected — change in Settings"))
                    }
                    Spacer(Modifier.height(12.dp))
                    ZikriCard {
                        Text(bi(lang, "إعادة تعيين التطبيق", "Reset app"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            bi(lang, "يحذف جميع البيانات المحلية (الحسابات، المنشورات، الإحصائيات، المفضلة) ويعيد التطبيق لحالته الأولى.", "Deletes all local data (accounts, posts, stats, favorites) and restores the app to its initial state."),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        TonalButton(
                            text = bi(lang, "إعادة تعيين كل البيانات", "Reset all data"),
                            icon = Icons.Rounded.Delete,
                            onClick = { showReset = true }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    ZikriCard {
                        Text(bi(lang, "ملاحظات أمنية", "Security notes"), style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        listOf(
                            bi(lang, "لوحة المسؤول محمية برمز PIN ولا تظهر إلا للمشرف.", "The admin panel is PIN-protected and shown only to the admin."),
                            bi(lang, "لا تُخزَّن مفاتيح سرية في التطبيق؛ مفاتيح المزامنة العامة تُمرَّر وقت البناء.", "No secret keys are stored in the app; public sync keys are injected at build time."),
                            bi(lang, "كلمات المرور تُخزَّن مشفّرة (SHA-256 مع Salt) على الجهاز.", "Passwords are stored salted & hashed (SHA-256) on-device."),
                            bi(lang, "المحتوى الديني من مصادر موثقة ولا يُولَّد آليًا.", "Religious content comes from trusted sources and is never generated."),
                            bi(lang, "المستخدم العادي لا يستطيع الوصول إلى هذه اللوحة.", "Regular users cannot access this panel.")
                        ).forEach { line ->
                            Row(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text("•  ", color = MaterialTheme.colorScheme.primary)
                                Text(line, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(bi(lang, "إعادة تعيين كل البيانات", "Reset all data")) },
            text = { Text(bi(lang, "سيتم حذف جميع البيانات المحلية نهائيًا. هل أنت متأكد؟", "All local data will be permanently deleted. Are you sure?")) },
            confirmButton = {
                TextButton(onClick = { showReset = false; vm.adminResetAll() }) {
                    Text(bi(lang, "إعادة تعيين", "Reset"), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun AdminLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }
}
