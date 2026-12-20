package com.zikri.islamicapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.zikri.islamicapp.data.Challenge
import com.zikri.islamicapp.data.CommunityPost
import com.zikri.islamicapp.data.Content
import com.zikri.islamicapp.data.Conversation
import com.zikri.islamicapp.data.Group
import com.zikri.islamicapp.data.UserState
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.EmptyView
import com.zikri.islamicapp.ui.components.IconBadge
import com.zikri.islamicapp.ui.components.Pill
import com.zikri.islamicapp.ui.components.PrimaryButton
import com.zikri.islamicapp.ui.components.TonalButton
import com.zikri.islamicapp.ui.components.ZikriCard
import com.zikri.islamicapp.ui.pick
import com.zikri.islamicapp.ui.theme.Amiri
import com.zikri.islamicapp.util.AppUtil
import com.zikri.islamicapp.viewmodel.AppViewModel

private val AVATAR_COLORS = listOf(
    Color(0xFF0E5C43), Color(0xFF1E8E5A), Color(0xFF9A7A1E), Color(0xFF3F6B8A),
    Color(0xFF7A4E8A), Color(0xFFB0563A), Color(0xFF2F7F7A), Color(0xFF5B6B3A)
)

@Composable
private fun Avatar(name: String, colorIndex: Int, size: Int = 40) {
    val color = AVATAR_COLORS[(colorIndex % AVATAR_COLORS.size + AVATAR_COLORS.size) % AVATAR_COLORS.size]
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name.take(1).ifBlank { "؟" },
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (size * 0.42f).sp
        )
    }
}

@Composable
fun CommunityScreen(vm: AppViewModel, content: Content, state: UserState, lang: String, onNavigate: (String) -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var tab by remember { mutableStateOf("feed") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(top = 14.dp)) {
            Text(bi(lang, "المجتمع الإسلامي", "Islamic Community"), style = MaterialTheme.typography.headlineMedium)
            Text(
                bi(lang, "منشورات وأذكار ومجموعات وتحديات — بمحبة وأدب", "Posts, adhkar, groups and challenges — with love and manners"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { Pill(bi(lang, "المنشورات", "Feed"), tab == "feed", { tab = "feed" }) }
                item { Pill(bi(lang, "المجموعات", "Groups"), tab == "groups", { tab = "groups" }) }
                item { Pill(bi(lang, "التحديات", "Challenges"), tab == "challenges", { tab = "challenges" }) }
                item { Pill(bi(lang, "الرسائل", "Messages"), tab == "messages", { tab = "messages" }) }
                item { Pill(bi(lang, "ملفي", "Profile"), tab == "profile", { tab = "profile" }) }
            }
        }
        Spacer(Modifier.height(8.dp))
        when (tab) {
            "feed" -> FeedTab(vm, content, state, lang)
            "groups" -> GroupsTab(vm, state, lang)
            "challenges" -> ChallengesTab(vm, state, lang)
            "messages" -> MessagesTab(vm, state, lang)
            else -> ProfileTab(vm, state, lang, onNavigate)
        }
    }
}

// ---------------------------------------------------------------------------
// Feed
// ---------------------------------------------------------------------------

@Composable
private fun FeedTab(vm: AppViewModel, content: Content, state: UserState, lang: String) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var showCompose by remember { mutableStateOf(false) }
    var composeType by remember { mutableStateOf("text") }
    var composeText by remember { mutableStateOf("") }
    var composeImage by remember { mutableStateOf("") }
    var refTitle by remember { mutableStateOf("") }
    var refBody by remember { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }
    var pickerQuery by remember { mutableStateOf("") }
    var reportTarget by remember { mutableStateOf<String?>(null) }
    var reportReason by remember { mutableStateOf("") }
    var commentFor by remember { mutableStateOf<String?>(null) }
    var commentText by remember { mutableStateOf("") }

    val posts = state.community.posts.filter { !it.hidden && it.authorName !in state.account.blocked }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            ZikriCard(onClick = { showCompose = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(state.account.name, state.account.avatarColor)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        bi(lang, "بماذا تشارك اليوم؟ آية، حديث، دعاء، ذكر أو خاطرة…", "What will you share today? A verse, hadith, dua, dhikr or thought…"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    IconBadge(Icons.Rounded.Edit, MaterialTheme.colorScheme.primary, size = 36)
                }
            }
        }
        if (posts.isEmpty()) {
            item {
                EmptyView("🕌", bi(lang, "لا توجد منشورات", "No posts yet"), bi(lang, "كن أول من يشارك خيرًا.", "Be the first to share something good."))
            }
        }
        items(posts, key = { it.id }) { post ->
            PostCard(
                post = post,
                lang = lang,
                saved = post.id in state.fav.posts,
                isMine = post.authorId == "me",
                commentOpen = commentFor == post.id,
                commentText = commentText,
                onCommentText = { commentText = it },
                onToggleComments = {
                    commentFor = if (commentFor == post.id) null else post.id
                    commentText = ""
                },
                onSendComment = {
                    vm.addComment(post.id, commentText)
                    commentText = ""
                },
                onLike = { vm.toggleLike(post.id) },
                onRepost = { vm.toggleRepost(post.id) },
                onSave = { vm.toggleFavPost(post.id) },
                onShare = {
                    val body = buildString {
                        if (post.refBody.isNotBlank()) append(post.refBody).append("\n\n")
                        if (post.text.isNotBlank()) append(post.text).append("\n\n")
                        append("— ").append(post.authorName).append(bi(lang, " عبر تطبيق ذِكري", " via Zikri app"))
                    }
                    AppUtil.shareText(ctx, body)
                },
                onReport = { reportTarget = post.id; reportReason = "" },
                onHide = { vm.hidePost(post.id) },
                onBlock = { vm.toggleBlock(post.authorName) },
                onDelete = { vm.deletePost(post.id) },
                onFollow = { vm.toggleFollow(post.authorName) },
                following = post.authorName in state.account.following
            )
        }
    }

    if (showCompose) {
        AlertDialog(
            onDismissRequest = { showCompose = false },
            title = { Text(bi(lang, "منشور جديد", "New post")) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "text" to bi(lang, "نص", "Text"),
                            "image" to bi(lang, "صورة", "Image"),
                            "ayah" to bi(lang, "آية", "Verse"),
                            "hadith" to bi(lang, "حديث", "Hadith"),
                            "dua" to bi(lang, "دعاء", "Dua"),
                            "dhikr" to bi(lang, "ذكر", "Dhikr")
                        ).forEach { (t, label) ->
                            Pill(label, composeType == t, {
                                composeType = t
                                refTitle = ""
                                refBody = ""
                            })
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (composeType in listOf("ayah", "hadith", "dua", "dhikr")) {
                        TonalButton(
                            text = if (refBody.isBlank()) bi(lang, "اختر من المحتوى", "Pick from content") else bi(lang, "تغيير المحتوى", "Change content"),
                            icon = Icons.Rounded.Search,
                            onClick = { pickerQuery = ""; showPicker = true }
                        )
                        if (refBody.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            ZikriCard(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f), contentPadding = PaddingValues(12.dp)) {
                                Text(refTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text(refBody, fontFamily = Amiri, fontSize = 18.sp, lineHeight = 30.sp, maxLines = 5, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (composeType == "image") {
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = composeImage,
                            onValueChange = { composeImage = it },
                            label = { Text(bi(lang, "رابط الصورة (https://…)", "Image URL (https://…)")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = composeText,
                        onValueChange = { composeText = it },
                        label = { Text(bi(lang, "نص المنشور (اختياري)", "Post text (optional)")) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        bi(lang, "تذكير: لا غيبة ولا نميمة ولا تفاخر. اجعل منشورك خيرًا يُنتفع به.", "Reminder: no backbiting, gossip or boasting. Let your post be beneficial."),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addPost(composeType, composeText, composeImage, refTitle, refBody)
                    composeText = ""
                    composeImage = ""
                    refTitle = ""
                    refBody = ""
                    composeType = "text"
                    showCompose = false
                }) { Text(bi(lang, "نشر", "Publish")) }
            },
            dismissButton = { TextButton(onClick = { showCompose = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }

    if (showPicker) {
        val options = remember(composeType, pickerQuery, lang) {
            when (composeType) {
                "ayah" -> content.quran.surahs.flatMap { s -> s.ayahs.map { Triple("سورة ${s.name} — ${it.n}", it.t, "﴿ ${it.t} ﴾") } }
                    .filter { pickerQuery.isBlank() || AppUtil.matches(it.first + " " + it.second, pickerQuery) }.take(60)
                "hadith" -> content.hadiths.filter { pickerQuery.isBlank() || AppUtil.matches(it.t + " " + it.e + " " + it.ca, pickerQuery) }
                    .take(60).map { Triple(pick(lang, it.g, it.ge) + " • " + pick(lang, it.a, it.ae), it.t, pick(lang, it.t, it.e)) }
                "dua" -> content.adhkar.filter { it.cat == "أدعية القرآن الكريم" || it.src == "حصن المسلم" }
                    .filter { pickerQuery.isBlank() || AppUtil.matches(it.t + " " + it.cat, pickerQuery) }.take(60).map { Triple(it.cat, it.t, it.t) }
                else -> content.adhkar.filter { pickerQuery.isBlank() || AppUtil.matches(it.t + " " + it.cat, pickerQuery) }
                    .take(60).map { Triple(it.cat, it.t, it.t) }
            }
        }
        AlertDialog(
            onDismissRequest = { showPicker = false },
            title = { Text(bi(lang, "اختر المحتوى", "Pick content")) },
            text = {
                Column {
                    OutlinedTextField(
                        value = pickerQuery,
                        onValueChange = { pickerQuery = it },
                        placeholder = { Text(bi(lang, "ابحث…", "Search…")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.height(340.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(options, key = { it.first + it.second.take(40) }) { opt ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    .clickable {
                                        refTitle = opt.first
                                        refBody = opt.third
                                        showPicker = false
                                    }
                                    .padding(10.dp)
                            ) {
                                Text(opt.first, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(opt.second, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showPicker = false }) { Text(bi(lang, "إغلاق", "Close")) } }
        )
    }

    if (reportTarget != null) {
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text(bi(lang, "الإبلاغ عن المنشور", "Report post")) },
            text = {
                Column {
                    Text(bi(lang, "اختر سبب الإبلاغ:", "Choose a reason:"), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    listOf(
                        bi(lang, "محتوى مخالف للشرع", "Religiously inappropriate content"),
                        bi(lang, "إساءة أو كراهية", "Abuse or hate"),
                        bi(lang, "معلومات مضللة", "Misleading information"),
                        bi(lang, "إزعاج أو سبام", "Spam"),
                        bi(lang, "أخرى", "Other")
                    ).forEach { r ->
                        Text(
                            r,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (reportReason == r) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { reportReason = r }
                                .padding(horizontal = 8.dp, vertical = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val id = reportTarget
                    if (id != null) vm.reportContent("post", id, reportReason.ifBlank { bi(lang, "غير محدد", "Unspecified") })
                    reportTarget = null
                }) { Text(bi(lang, "إرسال البلاغ", "Submit report")) }
            },
            dismissButton = { TextButton(onClick = { reportTarget = null }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun PostCard(
    post: CommunityPost,
    lang: String,
    saved: Boolean,
    isMine: Boolean,
    commentOpen: Boolean,
    commentText: String,
    onCommentText: (String) -> Unit,
    onToggleComments: () -> Unit,
    onSendComment: () -> Unit,
    onLike: () -> Unit,
    onRepost: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onReport: () -> Unit,
    onHide: () -> Unit,
    onBlock: () -> Unit,
    onDelete: () -> Unit,
    onFollow: () -> Unit,
    following: Boolean
) {
    val isEn = lang == "en"
    var menu by remember { mutableStateOf(false) }
    val scriptural = post.type in listOf("ayah", "dua", "dhikr", "hadith")

    ZikriCard(contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Avatar(post.authorName, post.authorColor)
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(post.authorName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (post.authorId == "me") {
                        Spacer(Modifier.width(6.dp))
                        Text(bi(lang, "(أنت)", "(you)"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Text(
                    text = AppUtil.timeAgo(post.ts, lang) + " • " + postTypeLabel(post.type, lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (!isMine) {
                TextButton(onClick = onFollow) {
                    Text(
                        if (following) bi(lang, "متابَع", "Following") else bi(lang, "متابعة", "Follow"),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Box {
                IconButton(onClick = { menu = true }) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(bi(lang, "إبلاغ", "Report")) },
                        leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null) },
                        onClick = { menu = false; onReport() }
                    )
                    if (!isMine) {
                        DropdownMenuItem(
                            text = { Text(bi(lang, "إخفاء المنشور", "Hide post")) },
                            leadingIcon = { Icon(Icons.Rounded.VisibilityOff, contentDescription = null) },
                            onClick = { menu = false; onHide() }
                        )
                        DropdownMenuItem(
                            text = { Text(bi(lang, "حظر المستخدم", "Block user")) },
                            leadingIcon = { Icon(Icons.Rounded.Block, contentDescription = null) },
                            onClick = { menu = false; onBlock() }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text(bi(lang, "حذف المنشور", "Delete post")) },
                            leadingIcon = { Icon(Icons.Rounded.Close, contentDescription = null) },
                            onClick = { menu = false; onDelete() }
                        )
                    }
                }
            }
        }

        if (post.refBody.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            if (post.refTitle.isNotBlank()) {
                Text(post.refTitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
            }
            Text(
                text = post.refBody,
                fontFamily = if (scriptural) Amiri else null,
                fontSize = if (scriptural) 20.sp else 16.sp,
                lineHeight = if (scriptural) 36.sp else 24.sp
            )
        }
        if (post.imageUrl.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            AsyncImage(
                model = post.imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
        }
        if (post.text.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(post.text, style = MaterialTheme.typography.bodyMedium, lineHeight = 24.sp)
        }

        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            PostAction(
                icon = if (post.likedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                label = "${post.likes}",
                tint = if (post.likedByMe) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onLike
            )
            PostAction(
                icon = Icons.Rounded.Chat,
                label = "${post.comments.size}",
                tint = if (commentOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onToggleComments
            )
            PostAction(
                icon = Icons.Rounded.Repeat,
                label = "${post.reposts}",
                tint = if (post.repostedByMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onRepost
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSave, modifier = Modifier.size(36.dp)) {
                Icon(
                    if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = null,
                    tint = if (saved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onShare, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
            }
        }

        if (commentOpen) {
            Spacer(Modifier.height(8.dp))
            post.comments.forEach { c ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Avatar(c.author, 0, size = 28)
                    Spacer(Modifier.width(8.dp))
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(c.author, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text(c.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = commentText,
                    onValueChange = onCommentText,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(bi(lang, "اكتب تعليقًا…", "Write a comment…")) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )
                IconButton(onClick = onSendComment) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun PostAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}

// ---------------------------------------------------------------------------
// Groups
// ---------------------------------------------------------------------------

@Composable
private fun GroupsTab(vm: AppViewModel, state: UserState, lang: String) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var showNew by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var newDesc by remember { mutableStateOf("") }
    var newCat by remember { mutableStateOf("القراءة") }
    var openGroupId by remember { mutableStateOf<String?>(null) }
    var groupPostText by remember { mutableStateOf("") }

    val openGroup = state.community.groups.firstOrNull { it.id == openGroupId }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    bi(lang, "مجموعات إسلامية للقراءة والذكر والختمات والعلم والعائلة والأصدقاء", "Islamic groups for reading, dhikr, khatmas, knowledge, family and friends"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                TonalButton(text = bi(lang, "مجموعة جديدة", "New group"), icon = Icons.Rounded.Add, onClick = { newName = ""; newDesc = ""; showNew = true })
            }
        }
        items(state.community.groups, key = { it.id }) { g ->
            ZikriCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Rounded.Groups, MaterialTheme.colorScheme.primary, size = 44)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(g.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${g.category} • ${bi(lang, "${g.members} عضوًا", "${g.members} members")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    TonalButton(
                        text = if (g.joined) bi(lang, "مغادرة", "Leave") else bi(lang, "انضمام", "Join"),
                        onClick = { vm.toggleJoinGroup(g.id) }
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(g.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
                TonalButton(
                    text = bi(lang, "فتح المجموعة (${g.posts.size})", "Open group (${g.posts.size})"),
                    onClick = { openGroupId = g.id; groupPostText = "" }
                )
            }
        }
    }

    if (showNew) {
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text(bi(lang, "إنشاء مجموعة", "Create a group")) },
            text = {
                Column {
                    OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text(bi(lang, "اسم المجموعة", "Group name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = newDesc, onValueChange = { newDesc = it }, label = { Text(bi(lang, "الوصف", "Description")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Text(bi(lang, "التصنيف", "Category"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("القراءة", "الذكر", "الختمات", "العلم", "العائلة", "الأصدقاء")) { c ->
                            Pill(c, newCat == c, { newCat = c })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newName.isBlank()) {
                        AppUtil.toast(ctx, bi(lang, "أدخل اسم المجموعة", "Enter a group name"))
                    } else {
                        vm.createGroup(newName, newDesc, newCat)
                        showNew = false
                    }
                }) { Text(bi(lang, "إنشاء", "Create")) }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }

    if (openGroup != null) {
        AlertDialog(
            onDismissRequest = { openGroupId = null },
            title = { Text(openGroup.name) },
            text = {
                Column {
                    Text(
                        "${openGroup.category} • ${bi(lang, "${openGroup.members} عضوًا", "${openGroup.members} members")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(openGroup.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    if (openGroup.joined) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = groupPostText,
                                onValueChange = { groupPostText = it },
                                placeholder = { Text(bi(lang, "اكتب في المجموعة…", "Write to the group…")) },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            IconButton(onClick = {
                                vm.addGroupPost(openGroup.id, groupPostText)
                                groupPostText = ""
                            }) { Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = MaterialTheme.colorScheme.primary) }
                        }
                        Spacer(Modifier.height(8.dp))
                    } else {
                        TonalButton(text = bi(lang, "انضم للمشاركة", "Join to participate"), onClick = { vm.toggleJoinGroup(openGroup.id) })
                        Spacer(Modifier.height(8.dp))
                    }
                    if (openGroup.posts.isEmpty()) {
                        Text(bi(lang, "لا توجد مشاركات بعد.", "No posts yet."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(openGroup.posts, key = { it.id }) { p ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                        .padding(10.dp)
                                ) {
                                    Text("${p.author} • ${AppUtil.timeAgo(p.ts, lang)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.height(3.dp))
                                    Text(p.text, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { openGroupId = null }) { Text(bi(lang, "إغلاق", "Close")) } }
        )
    }
}

// ---------------------------------------------------------------------------
// Challenges
// ---------------------------------------------------------------------------

@Composable
private fun ChallengesTab(vm: AppViewModel, state: UserState, lang: String) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var showNew by remember { mutableStateOf(false) }
    var showCode by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("istighfar") }
    var target by remember { mutableStateOf("1000") }
    var days by remember { mutableStateOf("30") }
    var isPrivate by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            ZikriCard(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)) {
                Text(bi(lang, "تحديات اختيارية لتحفيز النفس", "Optional challenges to motivate yourself"), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    bi(
                        lang,
                        "اجعل نيتك لله وحده، ولا تقصد التفاخر أو الرياء. التحديات وسيلة للاستمرار على الطاعة، والسرية أفضل.",
                        "Make your intention for Allah alone and avoid boasting or showing off. Challenges are a means to persist in obedience; privacy is better."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TonalButton(text = bi(lang, "تحدٍ جديد", "New challenge"), icon = Icons.Rounded.Add, onClick = {
                        title = ""; desc = ""; type = "istighfar"; target = "1000"; days = "30"; isPrivate = false; showNew = true
                    })
                    TonalButton(text = bi(lang, "رمز دعوة", "Invite code"), icon = Icons.Rounded.GroupAdd, onClick = { code = ""; showCode = true })
                }
            }
        }
        items(state.community.challenges, key = { it.id }) { c ->
            ChallengeCard(c, lang, onJoin = { vm.joinChallenge(c.id) }, onInc = { vm.incrementChallenge(c.id) })
        }
    }

    if (showNew) {
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text(bi(lang, "تحدٍ جديد", "New challenge")) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(bi(lang, "عنوان التحدي", "Challenge title")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(bi(lang, "الوصف", "Description")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Text(bi(lang, "النوع", "Type"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(
                            "istighfar" to bi(lang, "استغفار", "Istighfar"),
                            "adhkar" to bi(lang, "أذكار", "Adhkar"),
                            "quran" to bi(lang, "قرآن", "Quran"),
                            "hifz" to bi(lang, "حفظ", "Memorization"),
                            "kahf" to bi(lang, "الكهف", "Al-Kahf"),
                            "salawat" to bi(lang, "صلاة على النبي", "Salawat")
                        )) { (t, label) -> Pill(label, type == t, { type = t }) }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = target, onValueChange = { target = it.filter { ch -> ch.isDigit() }.take(6) }, label = { Text(bi(lang, "الهدف", "Target")) }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = days, onValueChange = { days = it.filter { ch -> ch.isDigit() }.take(3) }, label = { Text(bi(lang, "الأيام", "Days")) }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(bi(lang, "تحدٍ خاص (برمز دعوة)", "Private challenge (invite code)"), style = MaterialTheme.typography.titleSmall)
                            Text(bi(lang, "ينضم إليه من تملك رمزه فقط", "Only people with the code can join"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val t = target.toIntOrNull() ?: 0
                    if (title.isBlank() || t <= 0) {
                        AppUtil.toast(ctx, bi(lang, "أكمل العنوان والهدف", "Complete the title and target"))
                    } else {
                        vm.createChallenge(title, desc, type, t, days.toIntOrNull() ?: 30, isPrivate)
                        showNew = false
                    }
                }) { Text(bi(lang, "إنشاء", "Create")) }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }

    if (showCode) {
        AlertDialog(
            onDismissRequest = { showCode = false },
            title = { Text(bi(lang, "الانضمام برمز الدعوة", "Join with invite code")) },
            text = {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.filter { ch -> ch.isDigit() }.take(6) },
                    label = { Text(bi(lang, "رمز الدعوة", "Invite code")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (vm.joinChallengeByCode(code)) {
                        showCode = false
                        AppUtil.toast(ctx, bi(lang, "انضممت إلى التحدي الخاص", "Joined the private challenge"))
                    } else {
                        AppUtil.toast(ctx, bi(lang, "رمز غير صحيح", "Invalid code"))
                    }
                }) { Text(bi(lang, "انضمام", "Join")) }
            },
            dismissButton = { TextButton(onClick = { showCode = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

@Composable
private fun ChallengeCard(c: Challenge, lang: String, onJoin: () -> Unit, onInc: () -> Unit) {
    val isEn = lang == "en"
    val frac = if (c.target > 0) (c.progress.toFloat() / c.target.toFloat()).coerceIn(0f, 1f) else 0f
    ZikriCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Rounded.EmojiEvents, MaterialTheme.colorScheme.secondary, size = 44)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(c.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${bi(lang, "${c.days} يومًا", "${c.days} days")} • ${bi(lang, "${c.participants} مشاركًا", "${c.participants} participants")}" +
                        if (c.isPrivate) " • " + bi(lang, "خاص", "Private") else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(c.desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (c.isPrivate && c.inviteCode.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(
                bi(lang, "رمز الدعوة: ${c.inviteCode}", "Invite code: ${c.inviteCode}"),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { frac },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${c.progress} / ${c.target} ${c.unit} (${(frac * 100).toInt()}%)",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TonalButton(
                text = if (c.joined) bi(lang, "مغادرة", "Leave") else bi(lang, "انضمام", "Join"),
                icon = if (c.joined) Icons.Rounded.Check else Icons.Rounded.Add,
                onClick = onJoin
            )
            if (c.joined) {
                TonalButton(
                    text = bi(lang, "+1 تقدم", "+1 progress"),
                    icon = Icons.Rounded.Check,
                    onClick = onInc,
                    enabled = c.progress < c.target
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Messages
// ---------------------------------------------------------------------------

@Composable
private fun MessagesTab(vm: AppViewModel, state: UserState, lang: String) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var openConvId by remember { mutableStateOf<String?>(null) }
    var showNew by remember { mutableStateOf(false) }
    var newPeer by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var showImage by remember { mutableStateOf(false) }

    val openConv = state.community.conversations.firstOrNull { it.id == openConvId }

    if (openConv == null) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        bi(lang, "رسائل خاصة نصية وصور — تُحفظ على جهازك", "Private text & image messages — stored on your device"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    TonalButton(text = bi(lang, "محادثة جديدة", "New chat"), icon = Icons.Rounded.Add, onClick = { newPeer = ""; showNew = true })
                }
            }
            if (state.community.conversations.isEmpty()) {
                item { EmptyView("💬", bi(lang, "لا توجد محادثات", "No conversations"), bi(lang, "ابدأ محادثة جديدة.", "Start a new conversation.")) }
            }
            items(state.community.conversations, key = { it.id }) { c ->
                val last = c.messages.lastOrNull()
                val blocked = c.peerName in state.account.blocked
                ZikriCard(onClick = { openConvId = c.id; text = ""; imageUrl = ""; showImage = false }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(c.peerName, c.peerColor)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(c.peerName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = when {
                                    blocked -> bi(lang, "محظور", "Blocked")
                                    last == null -> bi(lang, "ابدأ المحادثة", "Start the conversation")
                                    last.imageUrl.isNotBlank() && last.text.isBlank() -> bi(lang, "📷 صورة", "📷 Image")
                                    else -> last.text
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(AppUtil.timeAgo(last?.ts ?: 0L, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    } else {
        val blocked = openConv.peerName in state.account.blocked
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { openConvId = null }) { Icon(Icons.Rounded.Close, contentDescription = null) }
                Avatar(openConv.peerName, openConv.peerColor, size = 36)
                Spacer(Modifier.width(8.dp))
                Text(openConv.peerName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                TonalButton(
                    text = if (blocked) bi(lang, "إلغاء الحظر", "Unblock") else bi(lang, "حظر", "Block"),
                    icon = Icons.Rounded.Block,
                    onClick = { vm.toggleBlock(openConv.peerName) }
                )
            }
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(openConv.messages, key = { it.id }) { m ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = if (m.fromMe) Alignment.End else Alignment.Start
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth(0.82f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (m.fromMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                                .padding(10.dp)
                        ) {
                            if (m.imageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = m.imageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 10f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                )
                                if (m.text.isNotBlank()) Spacer(Modifier.height(6.dp))
                            }
                            if (m.text.isNotBlank()) {
                                Text(m.text, style = MaterialTheme.typography.bodyMedium, color = if (m.fromMe) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Text(
                            AppUtil.timeAgo(m.ts, lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            if (blocked) {
                Text(
                    bi(lang, "لقد حظرت هذا المستخدم. ألغِ الحظر لإرسال الرسائل.", "You blocked this user. Unblock to send messages."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            } else {
                if (showImage) {
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        placeholder = { Text(bi(lang, "رابط الصورة (https://…)", "Image URL (https://…)")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { showImage = !showImage }) {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = if (showImage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(bi(lang, "اكتب رسالة…", "Type a message…")) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                    IconButton(onClick = {
                        if (text.isNotBlank() || imageUrl.isNotBlank()) {
                            vm.sendMessage(openConv.id, text, imageUrl)
                            text = ""
                            imageUrl = ""
                            showImage = false
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }

    if (showNew) {
        val suggestions = remember(state) {
            (state.community.posts.map { it.authorName } + state.community.groups.flatMap { g -> g.posts.map { it.author } } + listOf("أبو عبدالله", "فاطمة", "محمد الأمين", "خالد", "سارة"))
                .filter { it.isNotBlank() && it != state.account.name }.distinct()
        }
        AlertDialog(
            onDismissRequest = { showNew = false },
            title = { Text(bi(lang, "محادثة جديدة", "New conversation")) },
            text = {
                Column {
                    OutlinedTextField(
                        value = newPeer,
                        onValueChange = { newPeer = it },
                        label = { Text(bi(lang, "اسم المستلم", "Recipient name")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(suggestions) { s -> Pill(s, newPeer == s, { newPeer = s }) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newPeer.isBlank()) {
                        AppUtil.toast(ctx, bi(lang, "أدخل اسم المستلم", "Enter a recipient"))
                    } else {
                        openConvId = vm.startConversation(newPeer.trim())
                        showNew = false
                    }
                }) { Text(bi(lang, "بدء", "Start")) }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}

// ---------------------------------------------------------------------------
// Profile
// ---------------------------------------------------------------------------

@Composable
private fun ProfileTab(vm: AppViewModel, state: UserState, lang: String, onNavigate: (String) -> Unit) {
    val isEn = lang == "en"
    val ctx = LocalContext.current
    var showEdit by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf(state.account.name) }
    var bio by remember { mutableStateOf(state.account.bio) }
    var color by remember { mutableStateOf(state.account.avatarColor) }

    val myPosts = state.community.posts.filter { it.authorId == "me" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 28.dp)
    ) {
        ZikriCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(state.account.name, state.account.avatarColor, size = 60)
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.account.name, style = MaterialTheme.typography.titleLarge)
                    Text(
                        if (state.account.mode == "email") state.account.email else bi(lang, "ضيف — سجّل الدخول لمزامنة بياناتك", "Guest — sign in to sync your data"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (state.account.isModerator) {
                        Text(bi(lang, "مشرف مجتمع", "Community moderator"), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                IconButton(onClick = { name = state.account.name; bio = state.account.bio; color = state.account.avatarColor; showEdit = true }) {
                    Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            if (state.account.bio.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(state.account.bio, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TonalButton(
                    text = if (state.account.mode == "email") bi(lang, "إدارة الحساب", "Manage account") else bi(lang, "تسجيل الدخول", "Sign in"),
                    icon = Icons.Rounded.Person,
                    onClick = { onNavigate("auth") }
                )
                TonalButton(
                    text = bi(lang, "المفضلة", "Favorites"),
                    icon = Icons.Rounded.Bookmark,
                    onClick = { onNavigate("favorites") }
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        ZikriCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(bi(lang, "مشاركة إحصائياتي", "Share my stats"), style = MaterialTheme.typography.titleSmall)
                    Text(
                        bi(lang, "لا تُعرض إحصائياتك للآخرين إلا بموافقتك", "Your stats are never shown to others without your consent"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = state.settings.shareStats, onCheckedChange = { vm.setShareStats(it) })
            }
            if (state.settings.shareStats) {
                Spacer(Modifier.height(10.dp))
                val today = state.stats[AppUtil.todayKey()]
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    com.zikri.islamicapp.ui.components.StatBox("${today?.tasbih ?: 0}", bi(lang, "تسبيح اليوم", "Tasbih today"), Modifier.weight(1f))
                    com.zikri.islamicapp.ui.components.StatBox("${today?.istighfar ?: 0}", bi(lang, "استغفار اليوم", "Istighfar today"), Modifier.weight(1f))
                    com.zikri.islamicapp.ui.components.StatBox("${today?.ayat ?: 0}", bi(lang, "آيات اليوم", "Ayahs today"), Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(bi(lang, "منشوراتي (${myPosts.size})", "My posts (${myPosts.size})"), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        if (myPosts.isEmpty()) {
            Text(bi(lang, "لم تنشر بعد.", "You have not posted yet."), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            myPosts.forEach { p ->
                ZikriCard(modifier = Modifier.padding(bottom = 8.dp), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(postTypeLabel(p.type, lang) + " • " + AppUtil.timeAgo(p.ts, lang), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            if (p.refBody.isNotBlank()) Text(p.refBody, fontFamily = Amiri, fontSize = 17.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            if (p.text.isNotBlank()) Text(p.text, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        IconButton(onClick = { vm.deletePost(p.id) }) { Icon(Icons.Rounded.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }

        if (state.account.following.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(bi(lang, "أتابع (${state.account.following.size})", "Following (${state.account.following.size})"), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.account.following) { n ->
                    Pill(n + " ✕", false, { vm.toggleFollow(n) })
                }
            }
        }
        if (state.account.blocked.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Text(bi(lang, "المحظورون (${state.account.blocked.size})", "Blocked (${state.account.blocked.size})"), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.account.blocked) { n ->
                    Pill(bi(lang, "إلغاء حظر $n", "Unblock $n"), false, { vm.toggleBlock(n) })
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            bi(
                lang,
                "المجتمع في هذا الإصدار يعمل محليًا على جهازك (منشورات، رسائل، مجموعات، تحديات) مع بنية جاهزة للمزامنة عند إعداد الخادم.",
                "In this version the community works locally on your device (posts, messages, groups, challenges) with a sync-ready structure once a backend is configured."
            ),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showEdit) {
        AlertDialog(
            onDismissRequest = { showEdit = false },
            title = { Text(bi(lang, "تعديل الملف الشخصي", "Edit profile")) },
            text = {
                Column {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(bi(lang, "الاسم", "Name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text(bi(lang, "نبذة", "Bio")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Text(bi(lang, "لون الصورة الرمزية", "Avatar color"), style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AVATAR_COLORS.forEachIndexed { idx, c ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(if (color == idx) 3.dp else 0.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    .clickable { color = idx }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.updateProfile(name, bio, color)
                    showEdit = false
                    AppUtil.toast(ctx, bi(lang, "تم تحديث الملف الشخصي", "Profile updated"))
                }) { Text(bi(lang, "حفظ", "Save")) }
            },
            dismissButton = { TextButton(onClick = { showEdit = false }) { Text(bi(lang, "إلغاء", "Cancel")) } }
        )
    }
}
