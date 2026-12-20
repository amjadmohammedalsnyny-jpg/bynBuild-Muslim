package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.Dhikr
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.EmptyView
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

@Composable
fun AdhkarScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var favOnly by remember { mutableStateOf(false) }

    val categories = remember(content, lang) { content.adhkarCategories(lang) }
    val filtered = remember(content, query, category, favOnly, lang, state.fav.adhkar) {
        content.adhkar.filter { d ->
            val cat = pick(lang, d.cat, d.catEn)
            val okCat = category.isBlank() || cat == category
            val okFav = !favOnly || d.id in state.fav.adhkar
            val okQuery = query.isBlank() || AppUtil.matches(
                listOf(d.t, d.e, d.tr, d.cat, d.catEn, d.r, d.x, d.src).joinToString(" "),
                query
            )
            okCat && okFav && okQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(bi(lang, "مكتبة الأذكار والأدعية", "Adhkar & Duas Library"), style = MaterialTheme.typography.headlineMedium)
                    Text(
                        bi(
                            lang,
                            "${content.adhkar.size} ذكرًا ودعاءً موثقًا — حصن المسلم وأدعية القرآن والسنة",
                            "${content.adhkar.size} authentic adhkar & duas — Hisn al-Muslim, Quran and Sunnah"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(bi(lang, "ابحث في الأذكار والأدعية…", "Search adhkar and duas…")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Pill(bi(lang, "الكل", "All"), category.isBlank() && !favOnly, { category = ""; favOnly = false })
            }
            item {
                Pill(bi(lang, "المفضلة", "Favorites"), favOnly, { favOnly = !favOnly })
            }
            items(categories) { c ->
                Pill(c, category == c, { category = if (category == c) "" else c })
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = bi(lang, "${filtered.size} نتيجة", "${filtered.size} results"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        if (filtered.isEmpty()) {
            EmptyView(
                emoji = "🔍",
                title = bi(lang, "لا توجد نتائج", "No results"),
                subtitle = bi(lang, "جرّب كلمة بحث أخرى أو اختر تصنيفًا مختلفًا.", "Try another search term or category.")
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { d ->
                    DhikrCard(
                        d = d,
                        lang = lang,
                        fav = d.id in state.fav.adhkar,
                        onFav = { vm.toggleFavAdhkar(d.id) },
                        onOpen = { onOpen(d.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DhikrCard(d: Dhikr, lang: String, fav: Boolean, onFav: () -> Unit, onOpen: () -> Unit) {
    ZikriCard(onClick = onOpen, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = pick(lang, d.cat, d.catEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.weight(1f))
            if (d.n > 1) {
                Text(
                    text = bi(lang, "${d.n} مرات", "${d.n}×"),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.width(6.dp))
            }
            IconButton(onClick = onFav, modifier = Modifier.size(32.dp)) {
                Icon(
                    if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = null,
                    tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = d.t,
            fontFamily = Amiri,
            fontSize = 19.sp,
            lineHeight = 32.sp,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        if (d.r.isNotBlank() || d.g.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = listOf(
                    pick(lang, d.g, d.ge),
                    pick(lang, d.r, d.r)
                ).filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AdhkarDetailScreen(vm: AppViewModel, content: Content, state: UserState, id: String, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val d = content.dhikr(id)
    val speakingId by vm.tts.speaking.collectAsStateWithLifecycle()
    var count by remember(id) { mutableStateOf(0) }

    if (d == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZikriTopBar(title = bi(lang, "ذكر", "Dhikr"), onBack = onBack)
            EmptyView("📿", bi(lang, "الذكر غير موجود", "Dhikr not found"), "")
        }
        return
    }
    val fav = id in state.fav.adhkar
    val target = d.n.coerceAtLeast(1)
    val done = count >= target

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(
            title = pick(lang, d.cat, d.catEn),
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.toggleFavAdhkar(id) }) {
                    Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = { AppUtil.shareText(ctx, shareDhikrText(d, lang)) }) {
                    Icon(Icons.Rounded.Share, contentDescription = null)
                }
            }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)) {
                Text(
                    text = d.t,
                    fontFamily = Amiri,
                    fontSize = (24 * state.settings.fontScale).sp,
                    lineHeight = (42 * state.settings.fontScale).sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.fillMaxWidth()
                )
                if (d.tr.isNotBlank() && isEn) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = d.tr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (d.e.isNotBlank() && isEn) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = d.e,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            ZikriCard {
                DetailLine(bi(lang, "التصنيف", "Category"), pick(lang, d.cat, d.catEn))
                DetailLine(bi(lang, "التكرار", "Repetition"), bi(lang, "${d.n} مرة", "${d.n}×"))
                if (d.r.isNotBlank()) DetailLine(bi(lang, "المصدر", "Source"), d.r)
                if (d.g.isNotBlank()) DetailLine(bi(lang, "الدرجة", "Grade"), pick(lang, d.g, d.ge))
                if (d.src.isNotBlank()) DetailLine(bi(lang, "المرجع", "Reference"), d.src)
            }

            val exp = pick(lang, d.x, d.xe)
            if (exp.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                ZikriCard {
                    Text(bi(lang, "الشرح", "Explanation"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(exp, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp)
                }
            }

            Spacer(Modifier.height(14.dp))
            ZikriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(bi(lang, "عدّاد الذكر", "Dhikr counter"), style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = bi(lang, "$count من $target", "$count of $target"),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    PrimaryButton(
                        text = if (done) bi(lang, "أتممت ✓", "Completed ✓") else bi(lang, "عدّ", "Count"),
                        onClick = {
                            if (count < target) {
                                count += 1
                                vm.incAdhkar(id)
                                if (count == target) {
                                    AppUtil.toast(ctx, bi(lang, "أتممت الذكر، تقبل الله منك", "Dhikr completed, may Allah accept it"))
                                }
                            }
                        }
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                )
                if (count > 0) {
                    Spacer(Modifier.height(8.dp))
                    TonalButton(
                        text = bi(lang, "إعادة العدّ", "Reset count"),
                        onClick = { count = 0 }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TonalButton(
                    text = if (speakingId == id) bi(lang, "إيقاف", "Stop") else bi(lang, "استماع", "Listen"),
                    icon = if (speakingId == id) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                    onClick = { if (speakingId == id) vm.stopSpeaking() else vm.speak(id, d.t) },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "نسخ", "Copy"),
                    icon = Icons.Rounded.ContentCopy,
                    onClick = { AppUtil.copyText(ctx, shareDhikrText(d, lang), bi(lang, "تم النسخ", "Copied")) },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "مشاركة", "Share"),
                    icon = Icons.Rounded.Share,
                    onClick = { AppUtil.shareText(ctx, shareDhikrText(d, lang)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = bi(
                    lang,
                    "الصوت عبر محرك النطق في الجهاز، ويعمل دون إنترنت إذا كان محرك النطق العربي مثبتًا.",
                    "Audio uses the device's text-to-speech engine and works offline if Arabic TTS is installed."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun DetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(86.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
    }
}

fun shareDhikrText(d: Dhikr, lang: String): String {
    val sb = StringBuilder()
    sb.append(d.t).append("\n\n")
    if (lang == "en" && d.e.isNotBlank()) sb.append(d.e).append("\n\n")
    if (d.n > 1) sb.append(bi(lang, "التكرار: ${d.n}", "Repeat: ${d.n}")).append("\n")
    if (d.r.isNotBlank()) sb.append(bi(lang, "المصدر: ", "Source: ")).append(d.r).append("\n")
    if (d.g.isNotBlank()) sb.append(bi(lang, "الدرجة: ", "Grade: ")).append(pick(lang, d.g, d.ge)).append("\n")
    sb.append("— ").append(bi(lang, "من تطبيق ذِكري", "From Zikri app"))
    return sb.toString()
}
