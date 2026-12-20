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
import androidx.compose.material3.Text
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.Name99
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.EmptyView
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

@Composable
fun NamesScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onBack: () -> Unit, onOpen: (Int) -> Unit) {
    val isEn = lang == "en"
    var query by remember { mutableStateOf("") }
    var favOnly by remember { mutableStateOf(false) }
    val filtered = remember(content, query, favOnly, lang, state.fav.names) {
        content.names.filter { n ->
            val okFav = !favOnly || n.n in state.fav.names
            val okQuery = query.isBlank() || AppUtil.matches("${n.ar} ${n.tr} ${n.en} ${n.arM} ${n.arD} ${n.enD} ${n.n}", query)
            okFav && okQuery
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "أسماء الله الحسنى", "The 99 Names of Allah"), onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                bi(lang, "تسعة وتسعون اسمًا مع المعنى والشرح والدليل — «ولله الأسماء الحسنى فادعوه بها»", "Ninety-nine names with meanings, explanations and evidences — “To Allah belong the most beautiful names, so call upon Him by them”"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(bi(lang, "ابحث عن اسم أو معنى…", "Search a name or meaning…")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                com.zikri.islamicapp.ui.components.Pill(bi(lang, "الكل (99)", "All (99)"), !favOnly, { favOnly = false })
                com.zikri.islamicapp.ui.components.Pill(bi(lang, "المفضلة", "Favorites"), favOnly, { favOnly = true })
            }
        }
        if (filtered.isEmpty()) {
            EmptyView("✨", bi(lang, "لا توجد نتائج", "No results"), bi(lang, "جرّب كلمة أخرى.", "Try another term."))
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.n }) { n ->
                    val fav = n.n in state.fav.names
                    ZikriCard(onClick = { onOpen(n.n) }, contentPadding = PaddingValues(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(AppUtil.arabicIndic(n.n), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(n.ar, fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(n.tr, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                                }
                                Text(
                                    text = pick(lang, n.arM, n.en),
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = { vm.toggleFavName(n.n) }) {
                                Icon(
                                    if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NameDetailScreen(vm: AppViewModel, content: Content, state: UserState, number: Int, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val n: Name99? = content.name(number)
    val speakingId by vm.tts.speaking.collectAsStateWithLifecycle()

    if (n == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZikriTopBar(title = bi(lang, "أسماء الله", "Names of Allah"), onBack = onBack)
            EmptyView("✨", bi(lang, "الاسم غير موجود", "Name not found"), "")
        }
        return
    }
    val fav = number in state.fav.names
    val meaning = pick(lang, n.arM, n.en)
    val desc = pick(lang, n.arD, n.enD)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(
            title = bi(lang, "الاسم ${AppUtil.arabicIndic(n.n)}", "Name ${n.n}"),
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.toggleFavName(number) }) {
                    Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = { AppUtil.shareText(ctx, shareNameText(n, lang)) }) {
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
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                Text(
                    text = n.ar,
                    fontFamily = Amiri,
                    fontWeight = FontWeight.Bold,
                    fontSize = (44 * state.settings.fontScale).sp,
                    lineHeight = (60 * state.settings.fontScale).sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = n.tr,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = meaning,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.height(12.dp))
            ZikriCard {
                Text(bi(lang, "الشرح", "Explanation"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(desc, style = MaterialTheme.typography.bodyLarge, lineHeight = 27.sp)
            }
            Spacer(Modifier.height(12.dp))
            ZikriCard {
                Text(bi(lang, "الدليل من القرآن الكريم", "Evidence from the Quran"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (n.ev.isNotBlank()) n.ev else bi(lang, "ثبت في السنة الصحيحة", "Established in the authentic Sunnah"),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    bi(lang, "المراجع بين قوسين: (رقم السورة: رقم الآية)", "References in brackets: (surah: ayah)"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TonalButton(
                    text = if (speakingId == "name_${n.n}") bi(lang, "إيقاف", "Stop") else bi(lang, "النطق", "Pronounce"),
                    icon = if (speakingId == "name_${n.n}") Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                    onClick = { if (speakingId == "name_${n.n}") vm.stopSpeaking() else vm.speak("name_${n.n}", "${n.ar} — ${meaning}") },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "نسخ", "Copy"),
                    icon = Icons.Rounded.ContentCopy,
                    onClick = { AppUtil.copyText(ctx, shareNameText(n, lang), bi(lang, "تم النسخ", "Copied")) },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "مشاركة", "Share"),
                    icon = Icons.Rounded.Share,
                    onClick = { AppUtil.shareText(ctx, shareNameText(n, lang)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                bi(
                    lang,
                    "ملاحظة: إحصاء الأسماء التسعة والتسعين ورد في الحديث الصحيح، والمعاني والشرح اجتهاد توضيحي، والدليل مذكور حيث وُجد.",
                    "Note: the enumeration of the 99 names is mentioned in an authentic hadith; the meanings and explanations are clarifying, with evidences cited where available."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun shareNameText(n: Name99, lang: String): String {
    val sb = StringBuilder()
    sb.append(n.ar).append(" — ").append(n.tr).append("\n")
    sb.append(pick(lang, n.arM, n.en)).append("\n\n")
    sb.append(pick(lang, n.arD, n.enD)).append("\n\n")
    if (n.ev.isNotBlank()) sb.append(bi(lang, "الدليل: ", "Evidence: ")).append(n.ev).append("\n")
    sb.append("— ").append(bi(lang, "من تطبيق ذِكري", "From Zikri app"))
    return sb.toString()
}
