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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zikri.islamicapp.data.Book
import com.zikri.islamicapp.data.Content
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
fun LibraryScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var favOnly by remember { mutableStateOf(false) }

    val categories = remember(content, lang) { content.books.map { pick(lang, it.cat, it.catEn) }.distinct() }
    val filtered = remember(content, query, category, favOnly, lang, state.fav.books) {
        content.books.filter { b ->
            val cat = pick(lang, b.cat, b.catEn)
            val okCat = category.isBlank() || cat == category
            val okFav = !favOnly || b.id in state.fav.books
            val okQuery = query.isBlank() || AppUtil.matches("${b.title} ${b.titleEn} ${b.author} ${b.authorEn} ${b.desc} ${b.descEn}", query)
            okCat && okFav && okQuery
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(title = bi(lang, "المكتبة الإسلامية", "Islamic Library"), onBack = onBack)
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                bi(
                    lang,
                    "${content.books.size} كتب موثقة ومتاحة للقراءة دون إنترنت — مع حفظ موضع القراءة والمفضلة",
                    "${content.books.size} trusted books available offline — with reading position and favorites"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(bi(lang, "ابحث عن كتاب أو مؤلف…", "Search a book or author…")) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Pill(bi(lang, "الكل", "All"), category.isBlank() && !favOnly, { category = ""; favOnly = false }) }
            item { Pill(bi(lang, "المفضلة", "Favorites"), favOnly, { favOnly = !favOnly }) }
            items(categories) { c -> Pill(c, category == c, { category = if (category == c) "" else c }) }
        }
        if (filtered.isEmpty()) {
            EmptyView("📚", bi(lang, "لا توجد كتب", "No books"), bi(lang, "جرّب بحثًا آخر.", "Try another search."))
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { b ->
                    val fav = b.id in state.fav.books
                    ZikriCard(onClick = { onOpen(b.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Rounded.AutoStories, MaterialTheme.colorScheme.primary, size = 46)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pick(lang, b.title, b.titleEn), fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 28.sp)
                                Text(pick(lang, b.author, b.authorEn), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                            IconButton(onClick = { vm.toggleFavBook(b.id) }) {
                                Icon(
                                    if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(pick(lang, b.desc, b.descEn), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
                                Text(
                                    pick(lang, b.cat, b.catEn),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                bi(lang, "${b.chapters.size} فصلًا", "${b.chapters.size} chapters"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.weight(1f))
                            Text(bi(lang, "قراءة ←", "Read →"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookReaderScreen(vm: AppViewModel, content: Content, state: UserState, bookId: String, lang: String, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val isEn = lang == "en"
    val book: Book? = content.book(bookId)
    val listState = rememberLazyListState()
    var expanded by remember(bookId) { mutableStateOf<Int?>(null) }
    val savedPos = state.bookPositions[bookId]

    LaunchedEffect(bookId) {
        if (book != null && savedPos != null && savedPos in book.chapters.indices) {
            expanded = savedPos
            listState.scrollToItem(savedPos + 1)
        }
    }

    if (book == null) {
        Column(modifier = Modifier.fillMaxSize()) {
            ZikriTopBar(title = bi(lang, "المكتبة", "Library"), onBack = onBack)
            EmptyView("📚", bi(lang, "الكتاب غير موجود", "Book not found"), "")
        }
        return
    }
    val fav = bookId in state.fav.books

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ZikriTopBar(
            title = pick(lang, book.title, book.titleEn),
            onBack = onBack,
            actions = {
                IconButton(onClick = { vm.toggleFavBook(bookId) }) {
                    Icon(if (fav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, contentDescription = null, tint = if (fav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                }
            }
        )
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "book_header") {
                ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)) {
                    Text(pick(lang, book.title, book.titleEn), fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 34.sp, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(4.dp))
                    Text(pick(lang, book.author, book.authorEn), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(8.dp))
                    Text(pick(lang, book.desc, book.descEn), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        bi(lang, "الترخيص والمصدر: ", "License & source: ") + book.license,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (savedPos != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            bi(lang, "آخر موضع محفوظ: الفصل ${savedPos + 1}", "Saved position: chapter ${savedPos + 1}"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            itemsIndexed(book.chapters, key = { idx, ch -> "${book.id}_$idx" }) { idx, ch ->
                val isOpen = expanded == idx
                ZikriCard(
                    onClick = {
                        expanded = if (isOpen) null else idx
                        if (!isOpen) vm.setBookPosition(bookId, idx)
                    },
                    containerColor = if (isOpen) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                            Text(
                                AppUtil.arabicIndic(idx + 1),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = pick(lang, ch.title, ch.titleEn).ifBlank { bi(lang, "فصل ${idx + 1}", "Chapter ${idx + 1}") },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = if (isOpen) 3 else 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(if (isOpen) "−" else "+", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    }
                    if (isOpen) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = pick(lang, ch.body, ch.en),
                            style = MaterialTheme.typography.bodyLarge,
                            lineHeight = (28 * state.settings.fontScale).sp,
                            fontFamily = if (book.id == "nawawi40" || book.id == "hisn") Amiri else null,
                            fontSize = if (book.id == "nawawi40" || book.id == "hisn") (20 * state.settings.fontScale).sp else (16 * state.settings.fontScale).sp
                        )
                        if (ch.hid.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            TonalButton(
                                text = bi(lang, "فتح الحديث في المكتبة", "Open hadith in library"),
                                icon = Icons.Rounded.FormatQuote,
                                onClick = { onOpen("hadith/${ch.hid}") }
                            )
                        }
                    }
                }
            }
        }
    }
}
