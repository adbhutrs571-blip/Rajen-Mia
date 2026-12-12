package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.i18n.AppLanguage
import com.example.core.model.ExtendedCatalog
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import com.example.ui.viewmodel.EcosystemViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtraToolsScreen(
    viewModel: EcosystemViewModel,
    memberCode: String,
    language: AppLanguage,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BENGALI
    val clipboard = LocalClipboardManager.current
    val reminders by viewModel.reminders.collectAsStateWithLifecycle()
    val tickets by viewModel.supportTickets.collectAsStateWithLifecycle()

    var selectedCityIndex by rememberSaveable { mutableIntStateOf(0) }
    var reminderTitle by rememberSaveable { mutableStateOf("") }
    var reminderDate by rememberSaveable { mutableStateOf("Today") }
    var rewardPoints by rememberSaveable { mutableIntStateOf(250) }
    var claimedCoupons by rememberSaveable { mutableStateOf(listOf<String>()) }
    var ticketSubject by rememberSaveable { mutableStateOf("") }
    var ticketMessage by rememberSaveable { mutableStateOf("") }

    BackHandler(onBack = onBack)

    val selectedCity = ExtendedCatalog.cities.getOrElse(selectedCityIndex) { ExtendedCatalog.cities.first() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(if (isBn) "ম্যাপ, আবহাওয়া ও ফ্রি টুলস" else "Maps, Weather & Tools") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("extra_tools_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Map Radar & Weather Card
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MidnightNavy)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Map, contentDescription = null, tint = ElectricCyan)
                                Text(
                                    text = if (isBn) "সিটি লোকেশন ও আবহাওয়া রাডার" else "City Location & Weather Radar",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = RoyalGold, modifier = Modifier.size(18.dp))
                                Text("${selectedCity.tempC}°C", color = RoyalGold, fontWeight = FontWeight.ExtraBold)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExtendedCatalog.cities.forEachIndexed { idx, city ->
                                FilterChip(
                                    selected = selectedCityIndex == idx,
                                    onClick = { selectedCityIndex = idx },
                                    label = { Text(if (isBn) city.cityBn else city.cityEn) }
                                )
                            }
                        }

                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val maxRadius = size.minDimension * 0.44f
                            listOf(0.35f, 0.68f, 1.0f).forEach { factor ->
                                drawCircle(
                                    color = ElectricCyan.copy(alpha = 0.22f),
                                    radius = maxRadius * factor,
                                    center = center,
                                    style = Stroke(width = 2f)
                                )
                            }
                            ExtendedCatalog.cities.forEachIndexed { idx, city ->
                                val pt = Offset(size.width * city.lonNorm, size.height * city.latNorm)
                                val isSel = idx == selectedCityIndex
                                if (isSel) {
                                    drawCircle(color = RoyalGold.copy(alpha = 0.28f), radius = 26f, center = pt)
                                }
                                drawCircle(
                                    color = if (isSel) RoyalGold else ElectricCyan,
                                    radius = if (isSel) 11f else 6f,
                                    center = pt
                                )
                            }
                        }

                        Text(
                            text = "${if (isBn) selectedCity.cityBn else selectedCity.cityEn}: ${if (isBn) selectedCity.conditionBn else selectedCity.conditionEn} • ${if (isBn) "আর্দ্রতা" else "Humidity"} ${selectedCity.humidity}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan
                        )
                    }
                }
            }

            // News Feed
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Newspaper, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = if (isBn) "গ্লোবাল নিউজ ও আপডেট" else "Global News & Updates",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(ExtendedCatalog.newsBriefs, key = { it.id }) { news ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), shape = CircleShape) {
                            Text(
                                text = if (isBn) news.tagBn else news.tagEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Text(if (isBn) news.titleBn else news.titleEn, fontWeight = FontWeight.Bold)
                        Text(
                            text = if (isBn) news.summaryBn else news.summaryEn,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Calendar & Reminders
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.EventNote, contentDescription = null, tint = EmeraldSuccess)
                            Text(
                                text = if (isBn) "ক্যালেন্ডার ও রিমাইন্ডার (${reminders.size})" else "Calendar & Reminders (${reminders.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedTextField(
                            value = reminderTitle,
                            onValueChange = { reminderTitle = it },
                            label = { Text(if (isBn) "নতুন রিমাইন্ডার লিখুন" else "New reminder title") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reminder_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Today", "Tomorrow", "Next Week").forEach { d ->
                                val label = when (d) {
                                    "Today" -> if (isBn) "আজ" else "Today"
                                    "Tomorrow" -> if (isBn) "আগামীকাল" else "Tomorrow"
                                    else -> if (isBn) "পরের সপ্তাহ" else "Next Week"
                                }
                                FilterChip(
                                    selected = reminderDate == d,
                                    onClick = { reminderDate = d },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Button(
                            onClick = {
                                viewModel.addReminder(reminderTitle, reminderDate)
                                reminderTitle = ""
                            },
                            enabled = reminderTitle.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_reminder_button")
                        ) {
                            Text(if (isBn) "রিমাইন্ডার সেভ করুন" else "Save Reminder")
                        }

                        reminders.forEach { r ->
                            val localizedDate = when (r.dateLabel) {
                                "Today" -> if (isBn) "আজ" else "Today"
                                "Tomorrow" -> if (isBn) "আগামীকাল" else "Tomorrow"
                                "Next Week" -> if (isBn) "পরের সপ্তাহ" else "Next Week"
                                else -> r.dateLabel
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = r.isCompleted,
                                    onCheckedChange = { viewModel.toggleReminder(r.id, it) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = r.title,
                                        textDecoration = if (r.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text(localizedDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Coupons, Rewards & Referral
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = RoyalGold)
                                Text(
                                    text = if (isBn) "কুপন, রিওয়ার্ড ও রেফারেল" else "Coupons, Rewards & Referral",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "$rewardPoints pts",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Text(
                            text = if (isBn) "আপনার রেফারেল কোড: $memberCode" else "Your Referral Code: $memberCode",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )

                        ExtendedCatalog.coupons.forEach { coupon ->
                            val isClaimed = coupon.code in claimedCoupons
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${coupon.code} • ${if (isBn) coupon.discountBn else coupon.discountEn}", fontWeight = FontWeight.Bold)
                                        Text(if (isBn) coupon.titleBn else coupon.titleEn, style = MaterialTheme.typography.bodySmall)
                                    }
                                    OutlinedButton(onClick = {
                                        clipboard.setText(AnnotatedString(coupon.code))
                                        if (!isClaimed) {
                                            claimedCoupons = claimedCoupons + coupon.code
                                            rewardPoints += 50
                                            viewModel.postFeedback(if (isBn) "কুপন ${coupon.code} কপি ও +৫০ পয়েন্ট!" else "Copied ${coupon.code} (+50 pts)")
                                        } else {
                                            viewModel.postFeedback(if (isBn) "কুপন ${coupon.code} পুনরায় কপি করা হয়েছে" else "Copied ${coupon.code} again")
                                        }
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            if (isClaimed) (if (isBn) "কপি সম্পন্ন ✓" else "Claimed ✓")
                                            else (if (isBn) "কপি" else "Copy")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Help Center & Support Ticket
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = if (isBn) "হেল্প সেন্টার ও সাপোর্ট (${tickets.size})" else "Help Center & Support (${tickets.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedTextField(
                            value = ticketSubject,
                            onValueChange = { ticketSubject = it },
                            label = { Text(if (isBn) "বিষয়" else "Subject") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = ticketMessage,
                            onValueChange = { ticketMessage = it },
                            label = { Text(if (isBn) "আপনার প্রশ্ন বা অভিযোগ" else "Message or Issue") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                viewModel.submitSupportTicket(ticketSubject, ticketMessage)
                                ticketSubject = ""
                                ticketMessage = ""
                            },
                            enabled = ticketSubject.isNotBlank() && ticketMessage.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(if (isBn) "সাপোর্ট টিকেট পাঠান" else "Submit Support Ticket")
                        }
                        if (tickets.isNotEmpty()) {
                            tickets.take(4).forEach { ticket ->
                                val statusText = when (ticket.status) {
                                    "OPEN_REVIEW" -> if (isBn) "পর্যালোচনাধীন" else "Open Review"
                                    else -> ticket.status
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(ticket.subject, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
                                        Text(ticket.message, style = MaterialTheme.typography.bodySmall)
                                        Text(statusText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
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
