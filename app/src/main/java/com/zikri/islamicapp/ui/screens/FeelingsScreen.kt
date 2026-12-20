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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.zikri.islamicapp.data.Mood
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.EmptyView
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.components.ZikriTopBar
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

@Composable
fun FeelingsScreen(content: Content, state: UserState, lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "ماذا أشعر؟", "How do I feel?"), onBack = onBack)
        ZikriCard(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ) {
            Text(
                text = bi(
                    lang,
                    "كيف تشعر اليوم؟ اختر ما تشعر به، وسنساعدك في العثور على آيات وأذكار وأدعية تناسب حالتك",
                    "How are you feeling today? Choose what you feel, and we will help you find verses, adhkar and duas that suit your state"
                ),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(content.moods, key = { it.id }) { m ->
                val fav = m.id in state.fav.moods
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onOpen(m.id) }
                        .padding(horizontal = 12.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = m.emo, fontSize = 34.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = pick(lang, m.ar, m.en),
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (fav) {
                        Spacer(Modifier.height(4.dp))
                        Icon(Icons.Rounded.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun FeelingDetailScreen(vm: AppViewModel, content: Content, state: UserState, id: String, lang: String, onBack: () -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    val m: Mood? = content.mood(id)
    val speakingId by vm.tts.speaking.collectAsStateWithLifecycle()

    if (m == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZikriTopBar(title = bi(lang, "ماذا أشعر؟", "How do I feel?"), onBack = onBack)
            EmptyView("🙂", bi(lang, "الحالة غير موجودة", "State not found"), "")
        }
        return
    }
    val fav = id in state.fav.moods
    val title = pick(lang, m.ar, m.en)
    val message = pick(lang, m.msgAr, m.msgEn)
    val explanation = pick(lang, m.expAr, m.expEn)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(
            title = title,
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.toggleFavMood(id) }) {
                    Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                }
                IconButton(onClick = { AppUtil.shareText(ctx, shareMoodText(m, lang)) }) {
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
            // Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(m.emo, fontSize = 52.sp)
                Spacer(Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            }

            // Spiritual message
            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleMedium,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
                    TonalButton(
                        text = if (speakingId == "mood_$id") bi(lang, "إيقاف", "Stop") else bi(lang, "استماع", "Listen"),
                        icon = if (speakingId == "mood_$id") Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                        onClick = { if (speakingId == "mood_$id") vm.stopSpeaking() else vm.speak("mood_$id", message) }
                    )
                }
            }

            if (explanation.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                ZikriCard {
                    Text(bi(lang, "شرح وتوجيه", "Explanation & guidance"), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(explanation, style = MaterialTheme.typography.bodyMedium, lineHeight = 25.sp)
                }
            }

            // Ayahs
            if (m.ayahs.isNotEmpty()) {
                Spacer(Modifier.height(18.dp))
                Text(bi(lang, "آيات تناسب حالتك", "Verses for your state"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                m.ayahs.forEach { a ->
                    ZikriCard(modifier = Modifier.padding(bottom = 10.dp), containerColor = MaterialTheme.colorScheme.surface) {
                        Text(
                            text = "﴿ ${a.t} ﴾",
                            fontFamily = Amiri,
                            fontSize = (21 * state.settings.fontScale).sp,
                            lineHeight = (38 * state.settings.fontScale).sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            bi(lang, "سورة ${a.sn} — الآية ${a.a}", "Surah ${a.sn} — Ayah ${a.a}"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (a.f.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(a.f, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 22.sp)
                        }
                        if (isEn && a.e.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(a.e, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(onClick = { vm.speak("fa_${a.s}_${a.a}", a.t) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { AppUtil.copyText(ctx, "﴿ ${a.t} ﴾\nسورة ${a.sn}: ${a.a}", bi(lang, "تم النسخ", "Copied")) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { AppUtil.shareText(ctx, "﴿ ${a.t} ﴾\nسورة ${a.sn}: ${a.a}") }) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Duas
            if (m.duas.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(bi(lang, "أدعية مأثورة", "Authentic supplications"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                m.duas.forEachIndexed { idx, d ->
                    ZikriCard(modifier = Modifier.padding(bottom = 10.dp)) {
                        Text(
                            text = d.ar,
                            fontFamily = Amiri,
                            fontSize = (20 * state.settings.fontScale).sp,
                            lineHeight = (36 * state.settings.fontScale).sp
                        )
                        if (isEn && d.en.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Text(d.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = bi(lang, "المصدر: ", "Source: ") + d.src,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row {
                            IconButton(onClick = { vm.speak("fd_${id}_$idx", d.ar) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { AppUtil.copyText(ctx, d.ar + "\n" + d.src, bi(lang, "تم النسخ", "Copied")) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { AppUtil.shareText(ctx, d.ar + "\n" + d.src) }) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Adhkar
            if (m.adhkar.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(bi(lang, "أذكار تعينك", "Adhkar that help you"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                m.adhkar.forEachIndexed { idx, z ->
                    ZikriCard(modifier = Modifier.padding(bottom = 10.dp)) {
                        Text(
                            text = z.ar,
                            fontFamily = Amiri,
                            fontSize = (20 * state.settings.fontScale).sp,
                            lineHeight = (34 * state.settings.fontScale).sp
                        )
                        if (isEn && z.en.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(z.en, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row {
                            IconButton(onClick = { vm.speak("fz_${id}_$idx", z.ar) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { AppUtil.copyText(ctx, z.ar, bi(lang, "تم النسخ", "Copied")) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { AppUtil.shareText(ctx, z.ar) }) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Hadiths
            if (m.hadiths.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(bi(lang, "أحاديث صحيحة", "Authentic hadiths"), style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                m.hadiths.forEachIndexed { idx, h ->
                    ZikriCard(modifier = Modifier.padding(bottom = 10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    pick(lang, h.g, h.ge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                pick(lang, h.a, h.ae),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = pick(lang, h.t, h.e),
                            fontFamily = Amiri,
                            fontSize = (19 * state.settings.fontScale).sp,
                            lineHeight = (34 * state.settings.fontScale).sp
                        )
                        val exp = pick(lang, h.x, h.xe)
                        if (exp.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(exp, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 22.sp)
                        }
                        Row {
                            IconButton(onClick = { vm.speak("fh_${h.id}", pick(lang, h.t, h.e)) }) {
                                Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(onClick = { AppUtil.copyText(ctx, shareHadithText(h, lang), bi(lang, "تم النسخ", "Copied")) }) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { AppUtil.shareText(ctx, shareHadithText(h, lang)) }) {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                TonalButton(
                    text = bi(lang, "حفظ الحالة", "Save state"),
                    icon = if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    onClick = { vm.toggleFavMood(id) },
                    modifier = Modifier.weight(1f)
                )
                TonalButton(
                    text = bi(lang, "مشاركة", "Share"),
                    icon = Icons.Rounded.Share,
                    onClick = { AppUtil.shareText(ctx, shareMoodText(m, lang)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                bi(
                    lang,
                    "الآيات من المصحف الموثوق، والأدعية والأحاديث من مصادرها المذكورة. هذه المعاني تذكيرية ولا تُغني عن استشارة مختص أو سؤال أهل العلم عند الحاجة.",
                    "Verses are from the trusted Mushaf; duas and hadiths are from their cited sources. This content is a reminder and does not replace professional help or consulting scholars when needed."
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

fun shareMoodText(m: Mood, lang: String): String {
    val sb = StringBuilder()
    sb.append(pick(lang, m.ar, m.en)).append("\n\n")
    sb.append(pick(lang, m.msgAr, m.msgEn)).append("\n\n")
    m.ayahs.forEach { a ->
        sb.append("﴿ ${a.t} ﴾\n").append(bi(lang, "سورة ${a.sn}: ${a.a}", "Surah ${a.sn}: ${a.a}")).append("\n\n")
    }
    m.duas.forEach { sb.append(it.ar).append(" (").append(it.src).append(")\n\n") }
    sb.append("— ").append(bi(lang, "من تطبيق ذِكري", "From Zikri app"))
    return sb.toString()
}

@Composable
fun MoodChip(m: Mood, selected: Boolean, lang: String, onClick: () -> Unit) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50),
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(m.emo, fontSize = 16.sp)
            Spacer(Modifier.width(6.dp))
            Text(pick(lang, m.ar, m.en), style = MaterialTheme.typography.labelLarge)
        }
    }
}
