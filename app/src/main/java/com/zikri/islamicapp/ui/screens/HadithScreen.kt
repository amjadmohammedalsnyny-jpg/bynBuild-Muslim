package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.Hadith
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.EmptyView
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

@Composable
fun HadithScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    var query by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }
    var favOnly by remember { mutableStateOf(false) }

    val topics = remember(content, lang) {
        content.hadiths.groupingBy { if (isEn) it.ce.ifBlank { it.ca } else it.ca }
            .eachCount().entries.sortedByDescending { it.value }.map { it.key }.filter { it.isNotBlank() }
    }
    val filtered = remember(content, query, topic, favOnly, lang, state.fav.hadiths) {
        content.hadiths.filter { h ->
            val t = if (isEn) h.ce.ifBlank { h.ca } else h.ca
            val okTopic = topic.isBlank() || t == topic
            val okFav = !favOnly || h.id in state.fav.hadiths
            val okQuery = query.isBlank() || AppUtil.matches(
                listOf(h.t, h.e, h.nar, h.nae, h.g, h.a, h.ae, h.x, h.ca, h.ce, h.id).joinToString(" "), query
            )
            okTopic && okFav && okQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "مكتبة الأحاديث", "Hadith Library"), onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                bi(
                    lang,
                    "${content.hadiths.size} حديثًا موثقًا مع الدرجة والمصدر والشرح والفوائد — الموسوعة الحديثية",
                    "${content.hadiths.size} authentic hadiths with grade, source, explanation and benefits — HadeethEnc"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(bi(lang, "ابحث في المتون والرواة والموضوعات…", "Search texts, narrators and topics…")) },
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
            item { Pill(bi(lang, "الكل", "All"), topic.isBlank() && !favOnly, { topic = ""; favOnly = false }) }
            item { Pill(bi(lang, "المفضلة", "Favorites"), favOnly, { favOnly = !favOnly }) }
            items(topics) { t -> Pill(t, topic == t, { topic = if (topic == t) "" else t }) }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = bi(lang, "${filtered.size} حديثًا", "${filtered.size} hadiths"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        if (filtered.isEmpty()) {
            EmptyView(
                emoji = "📜",
                title = bi(lang, "لا توجد نتائج", "No results"),
                subtitle = bi(lang, "جرّب كلمة بحث أخرى أو موضوعًا مختلفًا.", "Try another search term or topic.")
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { h ->
                    HadithCard(
                        h = h,
                        lang = lang,
                        fav = h.id in state.fav.hadiths,
                        read = h.id in state.readHadiths,
                        onFav = { vm.toggleFavHadith(h.id) },
                        onOpen = { onOpen(h.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun HadithCard(h: Hadith, lang: String, fav: Boolean, read: Boolean, onFav: () -> Unit, onOpen: () -> Unit) {
    ZikriCard(onClick = onOpen, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                Text(
                    text = pick(lang, h.g, h.ge).ifBlank { bi(lang, "حديث", "Hadith") },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                Text(
                    text = pick(lang, h.ca, h.ce),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.weight(1f))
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
            text = pick(lang, h.t, h.e),
            fontFamily = Amiri,
            fontSize = 18.sp,
            lineHeight = 31.sp,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = listOf(
                    pick(lang, h.nar, h.nae),
                    pick(lang, h.a, h.ae)
                ).filter { it.isNotBlank() }.joinToString(" • "),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (read) {
                Text(
                    bi(lang, "مقروء", "Read"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
fun HadithDetailScreen(vm: AppViewModel, content: Content, state: UserState, id: String, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val h = content.hadith(id)
    val speakingId by vm.tts.speaking.collectAsStateWithLifecycle()

    LaunchedEffect(id) { vm.markHadithRead(id) }

    if (h == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZikriTopBar(title = bi(lang, "حديث", "Hadith"), onBack = onBack)
            EmptyView("📜", bi(lang, "الحديث غير موجود", "Hadith not found"), "")
        }
        return
    }
    val fav = id in state.fav.hadiths
    val text = pick(lang, h.t, h.e)
    val explanation = pick(lang, h.x, h.xe)
    val benefits = if (isEn) h.he.ifEmpty { h.h } else h.h

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(
            title = pick(lang, h.ca, h.ce).ifBlank { bi(lang, "حديث", "Hadith") },
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.toggleFavHadith(id) }) {
                    Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = { AppUtil.shareText(ctx, shareHadithText(h, lang)) }) {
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
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                    Text(
                        text = pick(lang, h.g, h.ge).ifBlank { bi(lang, "حديث", "Hadith") },
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(50)) {
                    Text(
                        text = pick(lang, h.ca, h.ce),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)) {
                Text(
                    text = text,
                    fontFamily = Amiri,
                    fontSize = (22 * state.settings.fontScale).sp,
                    lineHeight = (40 * state.settings.fontScale).sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(Modifier.height(12.dp))
            ZikriCard {
                if (pick(lang, h.nar, h.nae).isNotBlank()) DetailLine(bi(lang, "الراوي", "Narrator"), pick(lang, h.nar, h.nae))
                DetailLine(bi(lang, "المصدر / الكتاب", "Source / Book"), pick(lang, h.a, h.ae).ifBlank { bi(lang, "الموسوعة الحديثية", "HadeethEnc") })
                DetailLine(bi(lang, "الدرجة", "Grade"), pick(lang, h.g, h.ge).ifBlank { bi(lang, "غير مذكورة", "Not stated") })
                DetailLine(bi(lang, "الموضوع", "Topic"), pick(lang, h.ca, h.ce))
                DetailLine(bi(lang, "رقم الحديث في الموسوعة", "Encyclopedia no."), h.id)
            }

            if (explanation.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                ZikriCard {
                    Text(bi(lang, "الشرح", "Explanation"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(explanation, style = MaterialTheme.typography.bodyMedium, lineHeight = 25.sp)
                }
            }

            if (benefits.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                ZikriCard {
                    Text(bi(lang, "الفوائد", "Benefits"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    benefits.forEach { b ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text("•  ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            Text(b, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TonalButton(
                    text = if (speakingId == "hadith_$id") bi(lang, "إيقاف", "Stop") else bi(lang, "استماع", "Listen"),
                    icon = if (speakingId == "hadith_$id") Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                    onClick = { if (speakingId == "hadith_$id") vm.stopSpeaking() else vm.speak("hadith_$id", text) },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "نسخ", "Copy"),
                    icon = Icons.Rounded.ContentCopy,
                    onClick = { AppUtil.copyText(ctx, shareHadithText(h, lang), bi(lang, "تم النسخ", "Copied")) },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "مشاركة", "Share"),
                    icon = Icons.Rounded.Share,
                    onClick = { AppUtil.shareText(ctx, shareHadithText(h, lang)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                bi(
                    lang,
                    "المصدر: الموسوعة الحديثية HadeethEnc.com — المحتوى مُراجع ومصنف، والدرجة كما ذكرها المصدر. لا يفترض التطبيق صحة كل حديث بل يبين الدرجة.",
                    "Source: HadeethEnc.com — reviewed and classified content; the grade is as stated by the source. The app does not assume every hadith is authentic; the grade is shown."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun shareHadithText(h: Hadith, lang: String): String {
    val sb = StringBuilder()
    sb.append(pick(lang, h.t, h.e)).append("\n\n")
    val meta = listOf(
        pick(lang, h.g, h.ge),
        pick(lang, h.a, h.ae),
        pick(lang, h.nar, h.nae)
    ).filter { it.isNotBlank() }.joinToString(" • ")
    if (meta.isNotBlank()) sb.append(meta).append("\n")
    sb.append("— ").append(bi(lang, "من تطبيق ذِكري", "From Zikri app"))
    return sb.toString()
}
