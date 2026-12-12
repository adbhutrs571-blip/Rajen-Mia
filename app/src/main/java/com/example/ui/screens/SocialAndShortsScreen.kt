package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Comment
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.AppLanguage
import com.example.data.local.SocialCommentEntity
import com.example.data.local.SocialPostEntity
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.DeepSapphire
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.EcosystemViewModel

private data class StoryPreview(
    val id: String,
    val name: String,
    val titleBn: String,
    val titleEn: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialAndShortsScreen(
    viewModel: EcosystemViewModel,
    language: AppLanguage,
    initialSubTab: Int = 0,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BENGALI
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val comments by viewModel.comments.collectAsStateWithLifecycle()

    var subTab by rememberSaveable { mutableIntStateOf(initialSubTab.coerceIn(0, 1)) }
    var selectedHashtag by rememberSaveable { mutableStateOf("ALL") }
    var showCreateType by remember { mutableStateOf<String?>(null) }
    var activeStory by remember { mutableStateOf<StoryPreview?>(null) }
    var activeCommentsPost by remember { mutableStateOf<SocialPostEntity?>(null) }

    BackHandler(onBack = onBack)

    val stories = remember {
        listOf(
            StoryPreview("s1", "RAJ Club", "কক্সবাজার সূর্যাস্ত প্রিভিউ", "Cox's Bazar Sunset Preview"),
            StoryPreview("s2", "Dhaka Eats", "টপ ৫ বিরিয়ানি ডিসকাউন্ট", "Top 5 Biryani Deals"),
            StoryPreview("s3", "Tech BD", "নতুন স্মার্টওয়াচ আনবক্সিং", "Smartwatch Unboxing"),
            StoryPreview("s4", "Creator Hub", "লাইভ আয়ের টিপস", "Live Creator Monetization")
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isBn) "RAJ সোশ্যাল, শর্টস ও লাইভ" else "RAJ Social, Shorts & Live")
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("social_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            PrimaryTabRow(selectedTabIndex = subTab) {
                Tab(
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    text = { Text(if (isBn) "RAJ সোশ্যাল" else "RAJ Social") },
                    modifier = Modifier.testTag("tab_raj_social")
                )
                Tab(
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    text = { Text(if (isBn) "শর্টস ও লাইভ" else "Shorts & Live") },
                    modifier = Modifier.testTag("tab_raj_shorts")
                )
            }

            if (subTab == 0) {
                val socialPosts = posts.filter {
                    selectedHashtag == "ALL" || it.hashtag.equals(selectedHashtag, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Stories Row
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(stories, key = { it.id }) { story ->
                                Card(
                                    modifier = Modifier
                                        .width(126.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { activeStory = story },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MidnightNavy)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(RoyalGold),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = story.name.first().toString(),
                                                color = MidnightNavy,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = story.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ElectricCyan,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (isBn) story.titleBn else story.titleEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Create Post + Hashtag Filters
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showCreateType = "POST" },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("create_social_post_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isBn) "নতুন পোস্ট লিখুন (লোকাল)" else "Create Community Post (Local)")
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("ALL", "#CoxsBazar", "#RajShorts", "#RajLive", "#RajUltra").forEach { tag ->
                                    FilterChip(
                                        selected = selectedHashtag == tag,
                                        onClick = { selectedHashtag = tag },
                                        label = { Text(if (tag == "ALL") (if (isBn) "সব" else "All") else tag) }
                                    )
                                }
                            }
                        }
                    }

                    items(socialPosts, key = { it.id }) { post ->
                        val postComments = comments.filter { it.postId == post.id }
                        SocialPostCard(
                            post = post,
                            commentCount = postComments.size,
                            isBn = isBn,
                            onToggleLike = { viewModel.toggleLike(post) },
                            onToggleFollow = { viewModel.toggleFollow(post) },
                            onOpenComments = { activeCommentsPost = post },
                            onShare = {
                                viewModel.postFeedback(
                                    if (isBn) "পোস্ট লিংক শেয়ার করার জন্য কপি হয়েছে।" else "Post link copied to share."
                                )
                            }
                        )
                    }
                }
            } else {
                val shortsAndLive = posts.filter { it.postType == "SHORT" || it.postType == "LIVE" }
                val playingIds = remember { mutableStateMapOf<String, Boolean>() }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Creator Center Card
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MidnightNavy)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = RoyalGold)
                                    Text(
                                        text = if (isBn) "Creator Center ও প্রোমোশন" else "Creator Center & Promotions",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isBn) {
                                        "শর্টস ও লাইভ দর্শক: ${shortsAndLive.sumOf { it.viewerCount }} • মোট লাইক: ${shortsAndLive.sumOf { it.likesCount }}"
                                    } else {
                                        "Shorts & Live Viewers: ${shortsAndLive.sumOf { it.viewerCount }} • Total Likes: ${shortsAndLive.sumOf { it.likesCount }}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ElectricCyan
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { showCreateType = "SHORT" },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("upload_short_button")
                                    ) {
                                        Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isBn) "শর্টস দিন" else "Add Short")
                                    }
                                    Button(
                                        onClick = { showCreateType = "LIVE" },
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonError),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("go_live_button")
                                    ) {
                                        Icon(Icons.Rounded.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isBn) "লাইভ শুরু" else "Go Live")
                                    }
                                }
                            }
                        }
                    }

                    items(shortsAndLive, key = { it.id }) { item ->
                        val isPlaying = playingIds[item.id] ?: false
                        val itemComments = comments.filter { it.postId == item.id }

                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(MidnightNavy, DeepSapphire)
                                            )
                                        )
                                        .clickable { playingIds[item.id] = !isPlaying }
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = if (item.postType == "LIVE") CrimsonError else RoyalGold,
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = if (item.postType == "LIVE") {
                                                    if (isBn) "লাইভ • ${item.viewerCount} দেখছেন" else "LIVE • ${item.viewerCount} watching"
                                                } else {
                                                    if (isBn) "শর্টস • ${item.viewerCount} ভিউ" else "SHORT • ${item.viewerCount} views"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (item.postType == "LIVE") Color.White else MidnightNavy,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Surface(color = Color.White.copy(alpha = 0.16f), shape = CircleShape) {
                                            Text(
                                                text = item.hashtag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ElectricCyan,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.2f))
                                            .align(Alignment.Center),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = "Play or Pause",
                                            tint = Color.White,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }

                                    Text(
                                        text = if (isPlaying) {
                                            if (isBn) "স্যান্ডবক্স প্লেয়ার চলছে..." else "Sandbox stream playing..."
                                        } else {
                                            if (isBn) "প্লে করতে ট্যাপ করুন" else "Tap to preview playback"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.8f),
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }

                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.authorName, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = "${item.authorHandle} • ${item.communityName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        OutlinedButton(onClick = { viewModel.toggleFollow(item) }) {
                                            Text(
                                                if (item.isFollowingAuthor) (if (isBn) "ফলোয়িং" else "Following")
                                                else (if (isBn) "ফলো" else "Follow")
                                            )
                                        }
                                    }
                                    Text(item.content, style = MaterialTheme.typography.bodyMedium)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            TextButton(onClick = { viewModel.toggleLike(item) }) {
                                                Icon(
                                                    if (item.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                    contentDescription = "Like",
                                                    tint = if (item.isLikedByMe) CrimsonError else MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${item.likesCount}")
                                            }
                                            TextButton(onClick = { activeCommentsPost = item }) {
                                                Icon(Icons.AutoMirrored.Rounded.Comment, contentDescription = "Comments")
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("${itemComments.size}")
                                            }
                                        }
                                        TextButton(onClick = {
                                            viewModel.recordSandboxEarningEvent(
                                                streamId = "creator_promo",
                                                title = "Creator Boost: ${item.authorHandle}",
                                                grossAmountBdt = 500L,
                                                commissionRatePercent = 100,
                                                gatewayName = "Creator Sandbox",
                                                verifyNow = false
                                            )
                                        }) {
                                            Text(if (isBn) "বুস্ট (৳৫০০)" else "Boost (৳500)")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeStory?.let { story ->
        AlertDialog(
            onDismissRequest = { activeStory = null },
            containerColor = MidnightNavy,
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = { Text(story.name) },
            text = {
                Text(if (isBn) story.titleBn else story.titleEn)
            },
            confirmButton = {
                Button(onClick = { activeStory = null }) {
                    Text(if (isBn) "বন্ধ করুন" else "Close")
                }
            }
        )
    }

    showCreateType?.let { postType ->
        CreateSocialPostDialog(
            postType = postType,
            isBn = isBn,
            onDismiss = { showCreateType = null },
            onPublish = { content, tag, group ->
                viewModel.createPost(content, tag, group, postType)
                showCreateType = null
            }
        )
    }

    activeCommentsPost?.let { post ->
        val postComments = comments.filter { it.postId == post.id }
        CommentsDialog(
            post = post,
            comments = postComments,
            isBn = isBn,
            onDismiss = { activeCommentsPost = null },
            onAddComment = { text -> viewModel.addComment(post.id, text) }
        )
    }
}

@Composable
private fun SocialPostCard(
    post: SocialPostEntity,
    commentCount: Int,
    isBn: Boolean,
    onToggleLike: () -> Unit,
    onToggleFollow: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(post.authorName, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${post.authorHandle} • ${post.communityName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(onClick = onToggleFollow) {
                    Text(
                        if (post.isFollowingAuthor) (if (isBn) "ফলোয়িং" else "Following")
                        else (if (isBn) "ফলো" else "Follow")
                    )
                }
            }
            Text(post.content, style = MaterialTheme.typography.bodyMedium)
            val postTypeLabel = when (post.postType) {
                "SHORT" -> if (isBn) "শর্টস" else "Short"
                "LIVE" -> if (isBn) "লাইভ" else "Live"
                else -> if (isBn) "পোস্ট" else "Post"
            }
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                shape = CircleShape
            ) {
                Text(
                    text = "${post.hashtag} • $postTypeLabel",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onToggleLike) {
                    Icon(
                        if (post.isLikedByMe) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (post.isLikedByMe) CrimsonError else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${post.likesCount}")
                }
                TextButton(onClick = onOpenComments) {
                    Icon(Icons.AutoMirrored.Rounded.Comment, contentDescription = "Comment")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("$commentCount")
                }
                TextButton(onClick = onShare) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isBn) "শেয়ার" else "Share")
                }
            }
        }
    }
}

@Composable
private fun CreateSocialPostDialog(
    postType: String,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onPublish: (String, String, String) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var hashtag by remember { mutableStateOf(if (postType == "LIVE") "#RajLive" else if (postType == "SHORT") "#RajShorts" else "#RajUltra") }
    var community by remember { mutableStateOf("Global Feed") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (postType) {
                    "SHORT" -> if (isBn) "নতুন শর্ট ভিডিও পোস্ট" else "New Short Video (Preview)"
                    "LIVE" -> if (isBn) "লাইভ সেশন শুরু করুন" else "Start Sandbox Live Room"
                    else -> if (isBn) "নতুন সোশ্যাল পোস্ট" else "New Community Post"
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text(if (isBn) "বিস্তারিত লিখুন" else "Caption / Topic") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hashtag,
                    onValueChange = { hashtag = it },
                    label = { Text(if (isBn) "হ্যাশট্যাগ" else "Hashtag") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = community,
                    onValueChange = { community = it },
                    label = { Text(if (isBn) "কমিউনিটি / গ্রুপ" else "Community / Group") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onPublish(content, hashtag, community) },
                enabled = content.isNotBlank()
            ) {
                Text(if (isBn) "প্রকাশ করুন" else "Publish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বাতিল" else "Cancel")
            }
        }
    )
}

@Composable
private fun CommentsDialog(
    post: SocialPostEntity,
    comments: List<SocialCommentEntity>,
    isBn: Boolean,
    onDismiss: () -> Unit,
    onAddComment: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isBn) "কমেন্ট (${comments.size})" else "Comments (${comments.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (comments.isEmpty()) {
                        Text(
                            text = if (isBn) "প্রথম কমেন্ট লিখুন..." else "Be the first to comment...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    } else {
                        comments.forEach { c ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(c.authorName, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Text(c.text, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text(if (isBn) "আপনার কমেন্ট" else "Add comment") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAddComment(draft)
                    draft = ""
                },
                enabled = draft.isNotBlank()
            ) {
                Text(if (isBn) "পাঠান" else "Post")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBn) "বন্ধ করুন" else "Close")
            }
        }
    )
}
