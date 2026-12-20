package com.zikri.islamicapp.ui.screens

import android.media.AudioManager
import android.media.ToneGenerator
import android.view.HapticFeedbackConstants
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zikri.islamicapp.data.DayStat
import com.zikri.islamicapp.data.Formulas
import com.zikri.islamicapp.data.TasbihSession
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.BarChart
import com.zikri.islamicapp.ui.components.CounterShape
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.SectionHeader
import com.zikri.islamicapp.ui.components.StatBox
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.util.StatsUtil
import com.zikri.islamicapp.viewmodel.AppViewModel
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun TasbihScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val view = LocalView.current
    val s = state.tasbih
    val formula = Formulas.byId(s.formulaId, s.custom) ?: Formulas.all.first()
    var showReset by remember { mutableStateOf(false) }
    var showTarget by remember { mutableStateOf(false) }
    var showCustom by remember { mutableStateOf(false) }
    var customText by remember { mutableStateOf("") }
    var customTarget by remember { mutableStateOf("33") }
    var customTargetInput by remember { mutableStateOf("") }

    val tone = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 55) }.getOrNull() }
    DisposableEffect(Unit) { onDispose { runCatching { tone?.release() } } }

    val progress = if (s.target <= 0) 0f else (s.count % s.target).toFloat() / s.target.toFloat()
    val displayProgress = if (s.count > 0 && s.count % s.target == 0) 1f else progress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "المسبحة", "Tasbih"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            // Formula picker
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Formulas.all) { f ->
                    val selected = s.formulaId == f.id
                    Pill(
                        text = pick(lang, f.ar.take(24), f.en.take(26)) + if (f.ar.length > 24) "…" else "",
                        selected = selected,
                        onClick = { vm.setTasbihFormula(f.id) }
                    )
                }
                items(s.custom) { c ->
                    Pill(
                        text = c.text.take(24),
                        selected = s.formulaId == "custom:${c.id}",
                        onClick = { vm.setTasbihFormula("custom:${c.id}") }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Current dhikr
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                Text(
                    text = pick(lang, formula.ar, formula.en),
                    fontFamily = Amiri,
                    fontSize = (24 * state.settings.fontScale).sp,
                    lineHeight = (40 * state.settings.fontScale).sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${bi(lang, "المصدر", "Source")}: ${formula.src}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                val note = pick(lang, formula.noteAr, formula.noteEn)
                if (note.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Counter
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CounterShape(
                    progress = displayProgress,
                    shape = s.shape,
                    size = 250,
                    onClick = {
                        vm.incTasbih()
                        val newCount = s.count + 1
                        val reached = newCount % s.target == 0
                        if (s.vibration) {
                            view.performHapticFeedback(
                                if (reached) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.VIRTUAL_KEY
                            )
                        }
                        if (s.sound) {
                            runCatching { tone?.startTone(if (reached) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP, 60) }
                        }
                    }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = s.count.toString(),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = bi(lang, "الهدف ${s.target}", "Target ${s.target}"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = bi(lang, "اضغط للعدّ", "Tap to count"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TonalButton(
                    text = bi(lang, "تصفير", "Reset"),
                    icon = Icons.Rounded.Refresh,
                    onClick = { showReset = true },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "تغيير الهدف", "Set target"),
                    onClick = { showTarget = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))
            ZikriCard {
                Text(bi(lang, "إعدادات المسبحة", "Tasbih settings"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "صوت", "Sound") + if (s.sound) " ✓" else "", s.sound, { vm.setTasbihSound(!s.sound) })
                    Pill(bi(lang, "اهتزاز", "Vibration") + if (s.vibration) " ✓" else "", s.vibration, { vm.setTasbihVibration(!s.vibration) })
                }
                Spacer(Modifier.height(12.dp))
                Text(bi(lang, "شكل العدّاد", "Counter shape"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Pill(bi(lang, "دائرة", "Circle"), s.shape == "circle", { vm.setTasbihShape("circle") })
                    Pill(bi(lang, "مربع", "Square"), s.shape == "square", { vm.setTasbihShape("square") })
                    Pill(bi(lang, "معيّن", "Diamond"), s.shape == "diamond", { vm.setTasbihShape("diamond") })
                    Pill(bi(lang, "سداسي", "Hexagon"), s.shape == "hexagon", { vm.setTasbihShape("hexagon") })
                }
            }

            Spacer(Modifier.height(16.dp))
            ZikriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "أذكار مخصصة", "Custom adhkar"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            bi(lang, "أضف ذكرك الخاص وعدّه مع الحفظ التلقائي", "Add your own dhikr and count it with auto-save"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TonalButton(
                        text = bi(lang, "إضافة", "Add"),
                        icon = Icons.Rounded.Add,
                        onClick = { customText = ""; customTarget = "33"; showCustom = true }
                    )
                }
                if (s.custom.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    s.custom.forEach { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { vm.setTasbihFormula("custom:${c.id}") }
                            ) {
                                Text(c.text, fontFamily = Amiri, fontSize = 18.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    bi(lang, "الهدف ${c.target}", "Target ${c.target}"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { vm.deleteCustomDhikr(c.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(bi(lang, "إحصائيات التسبيح", "Tasbih statistics"))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox("${s.total}", bi(lang, "إجمالي التسبيح", "Total tasbih"), Modifier.weight(1f))
                StatBox("${StatsUtil.today(state) { it.tasbih }}", bi(lang, "اليوم", "Today"), Modifier.weight(1f))
                StatBox("${StatsUtil.weekTotal(state) { it.tasbih }}", bi(lang, "هذا الأسبوع", "This week"), Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            ZikriCard {
                Text(bi(lang, "آخر 7 أيام", "Last 7 days"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                BarChart(data = StatsUtil.lastDays(state, 7) { it.tasbih })
            }

            Spacer(Modifier.height(16.dp))
            SectionHeader(bi(lang, "سجل الجلسات", "Session history"))
            if (s.sessions.isEmpty()) {
                ZikriCard {
                    Text(
                        bi(lang, "سيظهر هنا سجل كل مرة تُكمل فيها الهدف.", "Every completed target will be logged here."),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                s.sessions.reversed().take(20).forEach { session ->
                    SessionRow(session, lang)
                }
            }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(bi(lang, "إعادة ضبط العدّاد", "Reset counter")) },
            text = { Text(bi(lang, "هل تريد إعادة العدّاد إلى الصفر؟ سيُحفظ العدّ الحالي في السجل.", "Reset the counter to zero? The current count will be saved to history.")) },
            confirmButton = {
                TextButton(onClick = { vm.resetTasbih(); showReset = false }) { Text(bi(lang, "إعادة ضبط", "Reset")) }
            },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }

    if (showTarget) {
        AlertDialog(
            onDismissRequest = { showTarget = false },
            title = { Text(bi(lang, "هدف التسبيح", "Tasbih target")) },
            text = {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 100, 1000).forEach { t ->
                            Pill("$t", s.target == t, { vm.setTasbihTarget(t); showTarget = false })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customTargetInput,
                        onValueChange = { customTargetInput = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text(bi(lang, "هدف مخصص", "Custom target")) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    customTargetInput.toIntOrNull()?.let { if (it > 0) vm.setTasbihTarget(it) }
                    customTargetInput = ""
                    showTarget = false
                }) { Text(bi(lang, "حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showTarget = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }

    if (showCustom) {
        AlertDialog(
            onDismissRequest = { showCustom = false },
            title = { Text(bi(lang, "إضافة ذكر مخصص", "Add custom dhikr")) },
            text = {
                Column {
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { customText = it },
                        label = { Text(bi(lang, "نص الذكر", "Dhikr text")) },
                        minLines = 2,
                        maxLines = 4
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = customTarget,
                        onValueChange = { customTarget = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text(bi(lang, "الهدف", "Target")) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (customText.isNotBlank()) {
                        vm.addCustomDhikr(customText, customTarget.toIntOrNull() ?: 33)
                        showCustom = false
                    } else {
                        AppUtil.toast(ctx, bi(lang, "أدخل نص الذكر", "Enter the dhikr text"))
                    }
                }) { Text(bi(lang, "إضافة", "Add")) }
            },
            dismissButton = { TextButton(onClick = { showCustom = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun SessionRow(session: TasbihSession, lang: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(Icons.Rounded.Star, MaterialTheme.colorScheme.secondary, size = 34)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = session.formula.ifBlank { bi(lang, "ذكر", "Dhikr") },
                fontFamily = Amiri,
                fontSize = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${bi(lang, "العدد", "Count")}: ${session.count} • ${AppUtil.timeAgo(session.ts, lang)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Istighfar screen
// ---------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IstighfarScreen(vm: AppViewModel, state: UserState, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val view = LocalView.current
    val s = state.istighfar
    val formula = Formulas.istighfar.firstOrNull { it.id == s.formulaId } ?: Formulas.istighfar.first()
    var showReset by remember { mutableStateOf(false) }
    var showTarget by remember { mutableStateOf(false) }
    var customTargetInput by remember { mutableStateOf("") }
    val tone = remember { runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 55) }.getOrNull() }
    DisposableEffect(Unit) { onDispose { runCatching { tone?.release() } } }
    val speakingId by vm.tts.speaking.collectAsStateWithLifecycle()

    val progress = if (s.target <= 0) 0f else (s.count % s.target).toFloat() / s.target.toFloat()
    val displayProgress = if (s.count > 0 && s.count % s.target == 0) 1f else progress

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "الاستغفار", "Istighfar"), onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                Text(
                    text = pick(lang, formula.ar, formula.en),
                    fontFamily = Amiri,
                    fontSize = (21 * state.settings.fontScale).sp,
                    lineHeight = (36 * state.settings.fontScale).sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "${bi(lang, "المصدر", "Source")}: ${formula.src}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                val note = pick(lang, formula.noteAr, formula.noteEn)
                if (note.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CounterShape(
                    progress = displayProgress,
                    shape = "circle",
                    size = 230,
                    onClick = {
                        vm.incIstighfar()
                        val reached = (s.count + 1) % s.target == 0
                        if (state.tasbih.vibration) {
                            view.performHapticFeedback(if (reached) HapticFeedbackConstants.LONG_PRESS else HapticFeedbackConstants.VIRTUAL_KEY)
                        }
                        if (state.tasbih.sound) {
                            runCatching { tone?.startTone(if (reached) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_PROP_BEEP, 60) }
                        }
                    }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(s.count.toString(), style = MaterialTheme.typography.displayLarge, color = MaterialTheme.colorScheme.primary)
                        Text(
                            bi(lang, "الهدف ${s.target}", "Target ${s.target}"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            bi(lang, "اضغط للاستغفار", "Tap to seek forgiveness"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TonalButton(
                    text = bi(lang, "تصفير", "Reset"),
                    icon = Icons.Rounded.Refresh,
                    onClick = { showReset = true },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "تغيير الهدف", "Set target"),
                    onClick = { showTarget = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(18.dp))
            SectionHeader(bi(lang, "إحصائيات الاستغفار", "Istighfar statistics"))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox("${StatsUtil.today(state) { it.istighfar }}", bi(lang, "اليوم", "Today"), Modifier.weight(1f))
                StatBox("${StatsUtil.weekTotal(state) { it.istighfar }}", bi(lang, "هذا الأسبوع", "This week"), Modifier.weight(1f))
                StatBox("${StatsUtil.monthTotal(state) { it.istighfar }}", bi(lang, "هذا الشهر", "This month"), Modifier.weight(1f))
            }
            Spacer(Modifier.height(12.dp))
            ZikriCard {
                Text(bi(lang, "آخر 7 أيام", "Last 7 days"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                BarChart(data = StatsUtil.lastDays(state, 7) { it.istighfar }, barColor = MaterialTheme.colorScheme.secondary)
                Spacer(Modifier.height(14.dp))
                Text(bi(lang, "آخر 30 يومًا (كل 5 أيام)", "Last 30 days (5-day buckets)"), style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(10.dp))
                BarChart(data = StatsUtil.monthBuckets(state) { it.istighfar }, barColor = MaterialTheme.colorScheme.tertiary, height = 120)
            }

            Spacer(Modifier.height(18.dp))
            SectionHeader(bi(lang, "تذكير الاستغفار", "Istighfar reminder"))
            ZikriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "تذكير يومي", "Daily reminder"), style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = String.format("%02d:%02d", s.reminderHour, s.reminderMinute),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    androidx.compose.material3.Switch(
                        checked = s.reminderOn,
                        onCheckedChange = { on ->
                            if (on && android.os.Build.VERSION.SDK_INT >= 33 && !com.zikri.islamicapp.util.NotificationHelper.canNotify(ctx)) {
                                AppUtil.toast(ctx, bi(lang, "فعّل صلاحية الإشعارات من إعدادات التطبيق", "Enable notification permission in app settings"))
                            }
                            vm.setIstighfarReminder(on, s.reminderHour, s.reminderMinute)
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(6 to 0, 12 to 0, 18 to 0, 21 to 0, 23 to 0).forEach { (h, m) ->
                        Pill(
                            text = String.format("%02d:%02d", h, m),
                            selected = s.reminderHour == h && s.reminderMinute == m,
                            onClick = { vm.setIstighfarReminder(s.reminderOn, h, m) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            SectionHeader(bi(lang, "صيغ الاستغفار الصحيحة", "Authentic formulas of istighfar"))
            Formulas.istighfar.forEach { f ->
                val selected = f.id == s.formulaId
                val fav = f.id in s.fav
                ZikriCard(
                    modifier = Modifier.padding(bottom = 10.dp),
                    containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = pick(lang, f.ar, f.en),
                            fontFamily = Amiri,
                            fontSize = (19 * state.settings.fontScale).sp,
                            lineHeight = (32 * state.settings.fontScale).sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { vm.toggleFavIstighfar(f.id) }) {
                            Icon(
                                if (fav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                contentDescription = null,
                                tint = if (fav) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${bi(lang, "المصدر", "Source")}: ${f.src} • ${bi(lang, "التكرار", "Repeat")}: ${f.target}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val note = pick(lang, f.noteAr, f.noteEn)
                    if (note.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TonalButton(
                            text = if (selected) bi(lang, "مختارة", "Selected") else bi(lang, "اختيار", "Select"),
                            onClick = { vm.setIstighfarFormula(f.id) },
                            enabled = !selected
                        )
                        IconButton(onClick = {
                            if (speakingId == "ist_${f.id}") vm.stopSpeaking() else vm.speak("ist_${f.id}", f.ar)
                        }) {
                            Icon(if (speakingId == "ist_${f.id}") Icons.Rounded.Stop else Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { AppUtil.copyText(ctx, f.ar + "\n" + f.src, bi(lang, "تم النسخ", "Copied")) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { AppUtil.shareText(ctx, f.ar + "\n" + f.src + "\n— " + bi(lang, "من تطبيق ذِكري", "From Zikri app")) }) {
                            Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(bi(lang, "إعادة ضبط العدّاد", "Reset counter")) },
            text = { Text(bi(lang, "هل تريد إعادة عدّاد الاستغفار إلى الصفر؟", "Reset the istighfar counter to zero?")) },
            confirmButton = { TextButton(onClick = { vm.resetIstighfar(); showReset = false }) { Text(bi(lang, "إعادة ضبط", "Reset")) } },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }

    if (showTarget) {
        AlertDialog(
            onDismissRequest = { showTarget = false },
            title = { Text(bi(lang, "هدف الاستغفار", "Istighfar target")) },
            text = {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(33, 100, 1000).forEach { t ->
                            Pill("$t", s.target == t, { vm.setIstighfarTarget(t); showTarget = false })
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = customTargetInput,
                        onValueChange = { customTargetInput = it.filter { c -> c.isDigit() }.take(6) },
                        label = { Text(bi(lang, "هدف مخصص", "Custom target")) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    customTargetInput.toIntOrNull()?.let { if (it > 0) vm.setIstighfarTarget(it) }
                    customTargetInput = ""
                    showTarget = false
                }) { Text(bi(lang, "حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showTarget = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

