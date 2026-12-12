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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.CallMissed
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PresentToAll
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.AppLanguage
import com.example.data.local.CallLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatThreadEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.ActiveSandboxCall
import com.example.ui.viewmodel.EcosystemViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessengerAndCallScreen(
    viewModel: EcosystemViewModel,
    language: AppLanguage,
    initialSubTab: Int = 0,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BENGALI
    val threads by viewModel.threads.collectAsStateWithLifecycle()
    val selectedThreadId by viewModel.selectedThreadId.collectAsStateWithLifecycle()
    val messages by viewModel.messages.collectAsStateWithLifecycle()
    val callLogs by viewModel.callLogs.collectAsStateWithLifecycle()
    val activeCall by viewModel.activeCall.collectAsStateWithLifecycle()

    var subTab by rememberSaveable { mutableIntStateOf(initialSubTab.coerceIn(0, 1)) }
    val activeThread = threads.firstOrNull { it.id == selectedThreadId }

    BackHandler {
        if (subTab == 0 && activeThread != null) {
            viewModel.selectThread(null)
        } else {
            onBack()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (subTab == 0 && activeThread != null) {
                            activeThread.title
                        } else if (isBn) {
                            "RAJ মেসেঞ্জার ও কল সেন্টার"
                        } else {
                            "RAJ Messenger & Calls"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (subTab == 0 && activeThread != null) {
                                viewModel.selectThread(null)
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("messenger_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (subTab == 0 && activeThread != null) {
                        IconButton(onClick = { viewModel.startSandboxCall(activeThread.title, "AUDIO") }) {
                            Icon(Icons.Rounded.Call, contentDescription = "Audio Call")
                        }
                        IconButton(onClick = {
                            val type = if (activeThread.isGroup) "GROUP_VIDEO" else "VIDEO"
                            viewModel.startSandboxCall(activeThread.title, type)
                        }) {
                            Icon(Icons.Rounded.Videocam, contentDescription = "Video Call")
                        }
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
            if (activeThread == null || subTab == 1) {
                PrimaryTabRow(selectedTabIndex = subTab) {
                    Tab(
                        selected = subTab == 0,
                        onClick = { subTab = 0 },
                        text = { Text(if (isBn) "মেসেঞ্জার (${threads.size})" else "Messenger (${threads.size})") },
                        modifier = Modifier.testTag("tab_messenger")
                    )
                    Tab(
                        selected = subTab == 1,
                        onClick = { subTab = 1 },
                        text = { Text(if (isBn) "অডিও ও ভিডিও কল" else "Audio & Video Call") },
                        modifier = Modifier.testTag("tab_calls")
                    )
                }
            }

            if (subTab == 0) {
                if (activeThread == null) {
                    ThreadListSection(
                        threads = threads,
                        isBn = isBn,
                        onSelectThread = { viewModel.selectThread(it.id) },
                        onQuickCall = { thread, isVideo ->
                            val type = if (isVideo) (if (thread.isGroup) "GROUP_VIDEO" else "VIDEO") else "AUDIO"
                            viewModel.startSandboxCall(thread.title, type)
                            subTab = 1
                        }
                    )
                } else {
                    ChatRoomSection(
                        thread = activeThread,
                        allThreads = threads,
                        messages = messages,
                        isBn = isBn,
                        onSend = { text, type, reply ->
                            viewModel.sendMessage(activeThread.id, text, type, reply)
                        },
                        onEdit = { id, newText -> viewModel.editMessage(id, newText) },
                        onDelete = { id -> viewModel.deleteMessage(id) },
                        onForward = { targetId, text -> viewModel.forwardMessage(targetId, text) },
                        onToggleBlock = { viewModel.toggleBlockThread(activeThread.id, !activeThread.isBlocked) },
                        onReport = { viewModel.reportThread(activeThread.id) }
                    )
                }
            } else {
                CallsHubSection(
                    callLogs = callLogs,
                    isBn = isBn,
                    onStartCall = { peer, type -> viewModel.startSandboxCall(peer, type) },
                    onSimulateIncoming = { viewModel.simulateIncomingCall() },
                    onLogMissed = { peer, type -> viewModel.logMissedSandboxCall(peer, type) }
                )
            }
        }
    }

    activeCall?.let { call ->
        ActiveSandboxCallDialog(
            call = call,
            isBn = isBn,
            onAccept = { viewModel.acceptIncomingCall() },
            onReject = { viewModel.rejectIncomingCall() },
            onToggleMute = { viewModel.toggleCallMute() },
            onToggleSpeaker = { viewModel.toggleCallSpeaker() },
            onFlipCamera = { viewModel.flipCallCamera() },
            onScreenShareRoadmap = {
                viewModel.postFeedback(
                    if (isBn) "স্ক্রিন শেয়ারিং ও অনলাইন মিটিং WebRTC ধাপে সক্রিয় হবে।"
                    else "Screen sharing & online meetings activate in live WebRTC upgrade."
                )
            },
            onEnd = { viewModel.endActiveCall() }
        )
    }
}

@Composable
private fun ThreadListSection(
    threads: List<ChatThreadEntity>,
    isBn: Boolean,
    onSelectThread: (ChatThreadEntity) -> Unit,
    onQuickCall: (ChatThreadEntity, Boolean) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            ) {
                Text(
                    text = if (isBn) {
                        "স্যান্ডবক্স মেসেঞ্জার: ১-১ ও গ্রুপ চ্যাট, রিপ্লাই, ফরোয়ার্ড, এডিট, ডিলিট, ফাইল, ভয়েস নোট, ব্লক ও রিপোর্ট সব সক্রিয়।"
                    } else {
                        "Sandbox Messenger: 1:1 & group chats, reply, forward, edit, delete, attachments, voice notes, block & report."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
        items(threads, key = { it.id }) { thread ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onSelectThread(thread) }
                    .testTag("chat_thread_${thread.id}"),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MidnightNavy),
                            contentAlignment = Alignment.Center
                        ) {
                            if (thread.isGroup) {
                                Icon(Icons.Rounded.Groups, contentDescription = null, tint = RoyalGold)
                            } else {
                                Text(
                                    text = thread.title.firstOrNull()?.uppercase() ?: "R",
                                    color = ElectricCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (thread.isOnline && !thread.isBlocked) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSuccess)
                                    .align(Alignment.BottomEnd)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = thread.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (thread.isBlocked) {
                                Surface(color = CrimsonError.copy(alpha = 0.14f), shape = CircleShape) {
                                    Text(
                                        text = if (isBn) "ব্লকড" else "Blocked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonError,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (thread.isReported) {
                                Surface(color = AmberWarning.copy(alpha = 0.16f), shape = CircleShape) {
                                    Text(
                                        text = if (isBn) "রিপোর্টেড" else "Reported",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberWarning,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = thread.lastMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    IconButton(onClick = { onQuickCall(thread, false) }) {
                        Icon(Icons.Rounded.Call, contentDescription = "Audio Call", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { onQuickCall(thread, true) }) {
                        Icon(Icons.Rounded.Videocam, contentDescription = "Video Call", tint = EmeraldSuccess)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatRoomSection(
    thread: ChatThreadEntity,
    allThreads: List<ChatThreadEntity>,
    messages: List<ChatMessageEntity>,
    isBn: Boolean,
    onSend: (String, String, String?) -> Unit,
    onEdit: (String, String) -> Unit,
    onDelete: (String) -> Unit,
    onForward: (String, String) -> Unit,
    onToggleBlock: () -> Unit,
    onReport: () -> Unit
) {
    var draft by rememberSaveable { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<ChatMessageEntity?>(null) }
    var editingMessage by remember { mutableStateOf<ChatMessageEntity?>(null) }
    var forwardingMessage by remember { mutableStateOf<ChatMessageEntity?>(null) }
    var editBuffer by remember { mutableStateOf("") }
    val messageListState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            messageListState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Presence & Moderation Bar
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        thread.isBlocked -> if (isBn) "চ্যাট ব্লক করা আছে" else "Conversation blocked"
                        thread.isOnline -> if (isBn) "অনলাইন • Typing ও Seen সক্রিয়" else "Online • Typing & Seen ready"
                        else -> if (isBn) "অফলাইন • ডেলিভারি কিউ সক্রিয়" else "Offline • Delivery queued"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = if (thread.isOnline && !thread.isBlocked) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = onToggleBlock) {
                        Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (thread.isBlocked) (if (isBn) "আনব্লক" else "Unblock") else (if (isBn) "ব্লক" else "Block"),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                    TextButton(onClick = onReport) {
                        Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp), tint = AmberWarning)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isBn) "রিপোর্ট" else "Report", style = MaterialTheme.typography.labelMedium, color = AmberWarning)
                    }
                }
            }
        }

        LazyColumn(
            state = messageListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                var menuExpanded by remember { mutableStateOf(false) }
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.isFromMe) Alignment.End else Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.isFromMe) MidnightNavy else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.isFromMe) ElectricCyan else MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Box {
                                    IconButton(
                                        onClick = { menuExpanded = true },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.MoreVert,
                                            contentDescription = "Message actions",
                                            tint = if (msg.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = menuExpanded,
                                        onDismissRequest = { menuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(if (isBn) "রিপ্লাই" else "Reply") },
                                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Reply, contentDescription = null) },
                                            onClick = {
                                                replyTarget = msg
                                                menuExpanded = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(if (isBn) "ফরোয়ার্ড" else "Forward") },
                                            leadingIcon = { Icon(Icons.AutoMirrored.Rounded.Forward, contentDescription = null) },
                                            onClick = {
                                                forwardingMessage = msg
                                                menuExpanded = false
                                            }
                                        )
                                        if (msg.isFromMe) {
                                            DropdownMenuItem(
                                                text = { Text(if (isBn) "এডিট" else "Edit") },
                                                leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null) },
                                                onClick = {
                                                    editingMessage = msg
                                                    editBuffer = msg.text
                                                    menuExpanded = false
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text(if (isBn) "ডিলিট" else "Delete", color = CrimsonError) },
                                            leadingIcon = { Icon(Icons.Rounded.Delete, contentDescription = null, tint = CrimsonError) },
                                            onClick = {
                                                onDelete(msg.id)
                                                menuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            if (!msg.replyToText.isNullOrBlank()) {
                                Surface(
                                    color = if (msg.isFromMe) Color.White.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "↩ ${msg.replyToText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (msg.isFromMe) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            if (msg.attachmentType != "TEXT") {
                                val attachLabel = when (msg.attachmentType) {
                                    "IMAGE" -> if (isBn) "সংযুক্ত ছবি" else "Photo Attachment"
                                    "PDF" -> if (isBn) "PDF ফাইল" else "PDF Document"
                                    "VOICE" -> if (isBn) "ভয়েস নোট" else "Voice Note"
                                    "STICKER" -> if (isBn) "স্টিকার" else "Sticker"
                                    else -> if (isBn) "ফাইল" else "Attachment"
                                }
                                AssistChip(
                                    onClick = {},
                                    label = { Text(attachLabel) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = when (msg.attachmentType) {
                                                "PDF" -> Icons.Rounded.PictureAsPdf
                                                "IMAGE" -> Icons.Rounded.Image
                                                "VOICE" -> Icons.Rounded.Mic
                                                else -> Icons.Rounded.AttachFile
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                )
                            }

                            Text(
                                text = msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (msg.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface
                            )

                            Row(
                                modifier = Modifier.align(Alignment.End),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (msg.isEdited) {
                                    Text(
                                        text = if (isBn) "সম্পাদিত" else "Edited",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (msg.isFromMe) Color.White.copy(alpha = 0.7f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (msg.isFromMe) {
                                    Icon(
                                        Icons.Rounded.DoneAll,
                                        contentDescription = msg.deliveryStatus,
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!thread.isBlocked) {
            replyTarget?.let { rep ->
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${if (isBn) "রিপ্লাই:" else "Replying to:"} ${rep.text}",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { replyTarget = null }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Cancel reply")
                        }
                    }
                }
            }

            // Emoji / Stickers / Media attachments simulation bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("👍", "❤️", "🎉", "🙏").forEach { emoji ->
                    AssistChip(
                        onClick = { onSend(emoji, "STICKER", replyTarget?.text); replyTarget = null },
                        label = { Text(emoji) }
                    )
                }
                AssistChip(
                    onClick = { onSend(if (isBn) "ছবি সংযুক্তি (স্যান্ডবক্স)" else "Photo Attachment (Sandbox)", "IMAGE", replyTarget?.text); replyTarget = null },
                    leadingIcon = { Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (isBn) "ছবি" else "Photo") }
                )
                AssistChip(
                    onClick = { onSend("Booking_Receipt_Preview.pdf", "PDF", replyTarget?.text); replyTarget = null },
                    leadingIcon = { Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text("PDF") }
                )
                AssistChip(
                    onClick = { onSend(if (isBn) "ভয়েস নোট (0:08 স্যান্ডবক্স)" else "Voice Note (0:08 Sandbox)", "VOICE", replyTarget?.text); replyTarget = null },
                    leadingIcon = { Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(if (isBn) "ভয়েস" else "Voice") }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text(if (isBn) "মেসেজ লিখুন..." else "Write a message...") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("messenger_input")
                )
                Button(
                    onClick = {
                        onSend(draft, "TEXT", replyTarget?.text)
                        draft = ""
                        replyTarget = null
                    },
                    enabled = draft.isNotBlank(),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("messenger_send_button"),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
                }
            }
        }
    }

    editingMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { editingMessage = null },
            title = { Text(if (isBn) "মেসেজ এডিট করুন" else "Edit Message") },
            text = {
                OutlinedTextField(
                    value = editBuffer,
                    onValueChange = { editBuffer = it },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEdit(msg.id, editBuffer)
                        editingMessage = null
                    },
                    enabled = editBuffer.isNotBlank()
                ) {
                    Text(if (isBn) "সংরক্ষণ" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingMessage = null }) {
                    Text(if (isBn) "বাতিল" else "Cancel")
                }
            }
        )
    }

    forwardingMessage?.let { msg ->
        val otherThreads = allThreads.filter { it.id != thread.id }
        AlertDialog(
            onDismissRequest = { forwardingMessage = null },
            title = { Text(if (isBn) "চ্যাটে ফরোয়ার্ড করুন" else "Forward To Thread") },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (otherThreads.isEmpty()) {
                        Text(if (isBn) "ফরোয়ার্ড করার মতো অন্য কোনো চ্যাট নেই।" else "No other chat threads available.")
                    } else {
                        otherThreads.forEach { target ->
                            OutlinedButton(
                                onClick = {
                                    onForward(target.id, msg.text)
                                    forwardingMessage = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(target.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { forwardingMessage = null }) {
                    Text(if (isBn) "বন্ধ করুন" else "Close")
                }
            }
        )
    }
}

@Composable
private fun CallsHubSection(
    callLogs: List<CallLogEntity>,
    isBn: Boolean,
    onStartCall: (String, String) -> Unit,
    onSimulateIncoming: () -> Unit,
    onLogMissed: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                    Text(
                        text = if (isBn) "স্যান্ডবক্স অডিও ও ভিডিও কল" else "Sandbox Audio & Video Calling",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isBn) {
                            "১-১, গ্রুপ কল, রিসিভ/রিজেক্ট, মাইক, স্পিকার, ক্যামেরা পরিবর্তন ও কল হিস্ট্রি পরীক্ষা করুন (WebRTC ব্যাকএন্ড ধাপে লাইভ হবে)।"
                        } else {
                            "Test 1:1 & group calls, accept/reject, mic, speaker, camera flip & call history logs (live WebRTC signaling added with backend)."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onStartCall("RAJ Support Desk", "AUDIO") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_audio_call_button")
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "অডিও কল" else "Audio", maxLines = 1)
                        }
                        Button(
                            onClick = { onStartCall("Amina Rahman", "VIDEO") },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_video_call_button")
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "ভিডিও কল" else "Video", maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onStartCall("Dhaka Business Room", "GROUP_VIDEO") },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ElectricCyan),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "গ্রুপ ভিডিও" else "Group Call", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onSimulateIncoming,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RoyalGold),
                            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("simulate_incoming_call_button")
                        ) {
                            Text(if (isBn) "ইনকামিং কল টেস্ট" else "Incoming Call", maxLines = 1)
                        }
                    }
                    TextButton(
                        onClick = { onLogMissed("Missed Test Contact", "AUDIO") },
                        colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.8f))
                    ) {
                        Text(if (isBn) "+ একটি মিসড কল লগ যোগ করুন" else "+ Log Sample Missed Call")
                    }
                }
            }
        }

        item {
            Text(
                text = if (isBn) "কল হিস্ট্রি ও মিসড কল (${callLogs.size})" else "Call History & Missed Calls (${callLogs.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (callLogs.isEmpty()) {
            item {
                Text(
                    text = if (isBn) "এখনো কোনো কল লগ নেই। উপরের বাটনে ট্যাপ করে স্যান্ডবক্স কল শুরু করুন।" else "No call logs yet. Start a sandbox call above.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(callLogs, key = { it.id }) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                log.status == "MISSED" || log.status == "REJECTED" -> Icons.Rounded.CallMissed
                                log.callType.contains("VIDEO") -> Icons.Rounded.Videocam
                                else -> Icons.Rounded.Call
                            },
                            contentDescription = null,
                            tint = if (log.status == "MISSED" || log.status == "REJECTED") CrimsonError else EmeraldSuccess
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            val typeLabel = when (log.callType) {
                                "GROUP_VIDEO" -> if (isBn) "গ্রুপ ভিডিও" else "Group Video"
                                "VIDEO" -> if (isBn) "ভিডিও কল" else "Video Call"
                                else -> if (isBn) "অডিও কল" else "Audio Call"
                            }
                            val statusLabel = when (log.status) {
                                "MISSED" -> if (isBn) "মিসড" else "Missed"
                                "REJECTED" -> if (isBn) "রিজেক্টেড" else "Rejected"
                                else -> if (isBn) "সম্পন্ন" else "Ended"
                            }
                            val qualityLabel = if (isBn) "HD • চমৎকার" else log.networkQuality
                            Text(log.peerName, fontWeight = FontWeight.Bold)
                            Text(
                                text = "$typeLabel • $statusLabel • ${log.durationSec}s • $qualityLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onStartCall(log.peerName, log.callType) }) {
                            Icon(Icons.Rounded.Call, contentDescription = "Redial")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveSandboxCallDialog(
    call: ActiveSandboxCall,
    isBn: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onFlipCamera: () -> Unit,
    onScreenShareRoadmap: () -> Unit,
    onEnd: () -> Unit
) {
    var elapsed by remember(call.connectedAtMillis, call.isConnected) { mutableIntStateOf(0) }
    LaunchedEffect(call.isConnected, call.connectedAtMillis) {
        while (call.isConnected) {
            delay(1000L)
            elapsed = ((System.currentTimeMillis() - call.connectedAtMillis) / 1000L).toInt()
        }
    }

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        containerColor = MidnightNavy,
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Surface(color = ElectricCyan.copy(alpha = 0.18f), shape = CircleShape) {
                    Text(
                        text = "${call.callType} • SANDBOX",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(call.peerName, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = when {
                        call.isIncomingPending -> if (isBn) "ইনকামিং কল আসছে..." else "Incoming Sandbox Call..."
                        else -> if (isBn) "সংযুক্ত • ${elapsed}s • নেটওয়ার্ক: HD" else "Connected • ${elapsed}s • Network: HD"
                    },
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.SemiBold
                )
                if (call.callType.contains("VIDEO")) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (call.isFrontCamera) {
                                if (isBn) "ক্যামেরা প্রিভিউ: ফ্রন্ট ক্যামেরা (Sandbox)" else "Camera Preview: Front Lens (Sandbox)"
                            } else {
                                if (isBn) "ক্যামেরা প্রিভিউ: ব্যাক ক্যামেরা (Sandbox)" else "Camera Preview: Rear Lens (Sandbox)"
                            },
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (call.isConnected) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconButton(
                            onClick = onToggleMute,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (call.isMuted) CrimsonError else Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(if (call.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic, contentDescription = "Mute", tint = Color.White)
                        }
                        IconButton(
                            onClick = onToggleSpeaker,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (call.isSpeakerOn) EmeraldSuccess else Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Speaker", tint = Color.White)
                        }
                        if (call.callType.contains("VIDEO")) {
                            IconButton(
                                onClick = onFlipCamera,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Rounded.Cameraswitch, contentDescription = "Flip Camera", tint = Color.White)
                            }
                        }
                        IconButton(
                            onClick = onScreenShareRoadmap,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.15f))
                        ) {
                            Icon(Icons.Rounded.PresentToAll, contentDescription = "Screen Share", tint = RoyalGold)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (call.isIncomingPending) {
                Button(
                    onClick = onAccept,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess),
                    modifier = Modifier.testTag("accept_call_button")
                ) {
                    Text(if (isBn) "রিসিভ" else "Accept")
                }
            } else {
                Button(
                    onClick = onEnd,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError),
                    modifier = Modifier.testTag("end_call_button")
                ) {
                    Icon(Icons.Rounded.CallEnd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isBn) "কল শেষ" else "End Call")
                }
            }
        },
        dismissButton = {
            if (call.isIncomingPending) {
                Button(
                    onClick = onReject,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonError)
                ) {
                    Text(if (isBn) "রিজেক্ট" else "Reject")
                }
            }
        }
    )
}
