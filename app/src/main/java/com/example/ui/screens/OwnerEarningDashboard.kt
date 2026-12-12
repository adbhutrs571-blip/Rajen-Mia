package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.model.EarningStreamMeta
import com.example.core.model.ExtendedCatalog
import com.example.data.local.EarningLedgerEntity
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CrimsonError
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.RoyalGold
import kotlin.math.roundToInt

private enum class LedgerTimeframe(val code: String, val labelBn: String, val labelEn: String) {
    ALL("ALL", "সব সময়", "All Time"),
    TODAY("TODAY", "দৈনিক", "Daily"),
    WEEK("WEEK", "সাপ্তাহিক", "Weekly"),
    MONTH("MONTH", "মাসিক", "Monthly"),
    YEAR("YEAR", "বার্ষিক", "Yearly")
}

@Composable
fun OwnerEarningDashboard(
    ledgerEntries: List<EarningLedgerEntity>,
    memberCode: String,
    isBn: Boolean,
    onRecordEvent: (streamId: String, title: String, grossBdt: Long, ratePct: Int, gateway: String, verifyNow: Boolean) -> Unit,
    onVerifyEntry: (String) -> Unit,
    onRefundEntry: (String) -> Unit,
    onNotify: (String) -> Unit
) {
    val clipboard = LocalClipboardManager.current
    var timeframe by rememberSaveable { mutableStateOf(LedgerTimeframe.ALL) }

    // Interactive Revenue Growth Simulator state
    var simBookingsPerDay by rememberSaveable { mutableFloatStateOf(12f) }
    var simOrdersPerDay by rememberSaveable { mutableFloatStateOf(10f) }
    var simProMerchants by rememberSaveable { mutableFloatStateOf(20f) }

    val filteredEntries = remember(ledgerEntries, timeframe) {
        when (timeframe) {
            LedgerTimeframe.ALL -> ledgerEntries
            LedgerTimeframe.TODAY -> ledgerEntries.filter { it.periodBucket == "TODAY" }
            LedgerTimeframe.WEEK -> ledgerEntries.filter { it.periodBucket in listOf("TODAY", "WEEK") }
            LedgerTimeframe.MONTH -> ledgerEntries.filter { it.periodBucket in listOf("TODAY", "WEEK", "MONTH") }
            LedgerTimeframe.YEAR -> ledgerEntries
        }
    }

    val verifiedIncome = filteredEntries.filter { it.status == "VERIFIED_SANDBOX" }.sumOf { it.netCommissionBdt }
    val pendingIncome = filteredEntries.filter { it.status == "PENDING_VERIFICATION" }.sumOf { it.netCommissionBdt }
    val refundedAmount = filteredEntries.filter { it.status == "REFUNDED" }.sumOf { it.netCommissionBdt }
    val grossVolume = filteredEntries.filter { it.status != "REFUNDED" }.sumOf { it.grossAmountBdt }

    val simDailyBookingRev = simBookingsPerDay.roundToInt() * 360L // avg 4500 * 8%
    val simDailyMarketRev = simOrdersPerDay.roundToInt() * 144L   // avg 2400 * 6%
    val simMonthlySubsRev = simProMerchants.roundToInt() * 1500L
    val projectedMonthly = (simDailyBookingRev + simDailyMarketRev) * 30L + simMonthlySubsRev
    val projectedYearly = projectedMonthly * 12L

    val referralUrl = "https://rajbookingultra.app/ref/$memberCode"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("owner_earning_dashboard"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Sandbox Ledger Transparency Notice
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = EmeraldSuccess.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = EmeraldSuccess)
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isBn) "স্বচ্ছ স্যান্ডবক্স আয় লেজার" else "Transparent Sandbox Earning Ledger",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBn) {
                                "এখানে যাচাইকৃত আয় ও অপেক্ষমাণ আয় আলাদা থাকে। লাইভ পেমেন্ট গেটওয়ে ও ব্যাকএন্ড যুক্ত হলে রিয়েল-টাইম রাজস্ব এখানে যুক্ত হবে।"
                            } else {
                                "Verified and pending amounts stay strictly separated. Live gateway webhooks sync here once connected to production."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Timeframe Filter
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LedgerTimeframe.entries.forEach { tf ->
                    FilterChip(
                        selected = timeframe == tf,
                        onClick = { timeframe = tf },
                        label = { Text(if (isBn) tf.labelBn else tf.labelEn) }
                    )
                }
            }
        }

        // 2x2 Summary KPI Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = if (isBn) "যাচাইকৃত নেট আয়" else "Verified Net Income",
                        value = "৳$verifiedIncome",
                        accent = EmeraldSuccess,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_verified_income")
                    )
                    KpiStatCard(
                        title = if (isBn) "অপেক্ষমাণ যাচাই" else "Pending Verification",
                        value = "৳$pendingIncome",
                        accent = AmberWarning,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kpi_pending_income")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiStatCard(
                        title = if (isBn) "রিফান্ড / খরচ" else "Refunds / Expenses",
                        value = "৳$refundedAmount",
                        accent = CrimsonError,
                        modifier = Modifier.weight(1f)
                    )
                    KpiStatCard(
                        title = if (isBn) "মোট লেনদেন (Gross)" else "Gross Volume",
                        value = "৳$grossVolume",
                        accent = RoyalGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom Canvas Bar Chart across 8 Streams
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MidnightNavy)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoGraph, contentDescription = null, tint = RoyalGold)
                        Text(
                            text = if (isBn) "৮টি আয়ের উৎসের তুলনামূলক চার্ট" else "8 Revenue Streams Breakdown Chart",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val streamTotals = ExtendedCatalog.earningStreams.map { stream ->
                        val total = filteredEntries
                            .filter { it.streamId == stream.id && it.status != "REFUNDED" }
                            .sumOf { it.netCommissionBdt }
                        stream to total
                    }
                    val maxBar = (streamTotals.maxOfOrNull { it.second } ?: 1L).coerceAtLeast(100L)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    ) {
                        val barCount = streamTotals.size
                        val slotWidth = size.width / barCount
                        val barWidth = slotWidth * 0.54f
                        val chartBottom = size.height - 8f

                        streamTotals.forEachIndexed { idx, (_, amount) ->
                            val ratio = (amount.toFloat() / maxBar.toFloat()).coerceIn(0.06f, 1f)
                            val barHeight = (chartBottom - 10f) * ratio
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            val top = chartBottom - barHeight
                            val color = when {
                                amount == 0L -> Color.White.copy(alpha = 0.16f)
                                idx % 2 == 0 -> ElectricCyan
                                else -> RoyalGold
                            }
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        streamTotals.forEachIndexed { idx, (stream, total) ->
                            Surface(
                                color = Color.White.copy(alpha = 0.10f),
                                shape = CircleShape
                            ) {
                                Text(
                                    text = "${idx + 1}. ${(if (isBn) stream.titleBn else stream.titleEn).take(12)}: ৳$total",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (idx % 2 == 0) ElectricCyan else RoyalGold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Interactive Revenue Growth Simulator
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, RoyalGold.copy(alpha = 0.6f))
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
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = RoyalGold)
                        Text(
                            text = if (isBn) "ইন্টারঅ্যাক্টিভ আয় ক্যালকুলেটর (What-If)" else "Interactive Revenue Growth Simulator",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = if (isBn) {
                            "দৈনিক যাচাইকৃত বুকিং (৮%): ${simBookingsPerDay.roundToInt()}টি • আনুমানিক ৳${simDailyBookingRev}/দিন"
                        } else {
                            "Daily Verified Bookings (8%): ${simBookingsPerDay.roundToInt()} • Est. ৳${simDailyBookingRev}/day"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = simBookingsPerDay,
                        onValueChange = { simBookingsPerDay = it },
                        valueRange = 0f..50f,
                        colors = SliderDefaults.colors(thumbColor = RoyalGold, activeTrackColor = RoyalGold)
                    )

                    Text(
                        text = if (isBn) {
                            "দৈনিক মার্কেটপ্লেস অর্ডার (৬%): ${simOrdersPerDay.roundToInt()}টি • আনুমানিক ৳${simDailyMarketRev}/দিন"
                        } else {
                            "Daily Marketplace Orders (6%): ${simOrdersPerDay.roundToInt()} • Est. ৳${simDailyMarketRev}/day"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = simOrdersPerDay,
                        onValueChange = { simOrdersPerDay = it },
                        valueRange = 0f..50f
                    )

                    Text(
                        text = if (isBn) {
                            "মাসিক Business Pro সাবস্ক্রাইবার: ${simProMerchants.roundToInt()} জন • ৳${simMonthlySubsRev}/মাস"
                        } else {
                            "Monthly Business Pro Merchants: ${simProMerchants.roundToInt()} • ৳${simMonthlySubsRev}/mo"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = simProMerchants,
                        onValueChange = { simProMerchants = it },
                        valueRange = 0f..100f
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MidnightNavy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (isBn) "সম্ভাব্য মাসিক নেট আয়" else "Projected Monthly Net",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = "৳$projectedMonthly",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RoyalGold,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isBn) "সম্ভাব্য বার্ষিক" else "Projected Annual",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.75f)
                                )
                                Text(
                                    text = "৳$projectedYearly",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Affiliate Referral Link Quick Box
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isBn) "অ্যাফিলিয়েট ও পার্টনার রেফারেল লিংক (৫% আয়)" else "Affiliate & Partner Referral Link (5% Commission)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = referralUrl,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(referralUrl))
                                onNotify(if (isBn) "রেফারেল লিংক কপি হয়েছে!" else "Referral link copied!")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "কপি করুন" else "Copy")
                        }
                        Button(
                            onClick = {
                                onRecordEvent("affiliate", "Affiliate Referral ($memberCode)", 2000L, 5, "Affiliate Sandbox", true)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBn) "+ ৫% স্যান্ডবক্স" else "+ Log 5%")
                        }
                    }
                }
            }
        }

        // 8 Revenue Stream Action Cards
        item {
            Text(
                text = if (isBn) "৮টি আয়ের উৎস পরিচালনা (Sandbox)" else "Manage 8 Earning Streams (Sandbox)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(ExtendedCatalog.earningStreams, key = { it.id }) { stream ->
            StreamActionCard(
                stream = stream,
                entries = filteredEntries.filter { it.streamId == stream.id },
                isBn = isBn,
                onLogPending = {
                    onRecordEvent(
                        stream.id,
                        if (isBn) "${stream.titleBn} (Pending)" else "${stream.titleEn} (Pending)",
                        defaultGrossForStream(stream.id),
                        defaultRateForStream(stream.id),
                        "bKash Sandbox",
                        false
                    )
                },
                onLogVerified = {
                    onRecordEvent(
                        stream.id,
                        if (isBn) "${stream.titleBn} (Verified)" else "${stream.titleEn} (Verified)",
                        defaultGrossForStream(stream.id),
                        defaultRateForStream(stream.id),
                        "Visa Sandbox",
                        true
                    )
                }
            )
        }

        // Transaction Ledger Feed
        item {
            Text(
                text = if (isBn) "আয় ও কমিশন লেজার (${filteredEntries.size})" else "Commission & Revenue Ledger (${filteredEntries.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(filteredEntries, key = { it.id }) { entry ->
            LedgerItemCard(
                entry = entry,
                isBn = isBn,
                onVerify = { onVerifyEntry(entry.id) },
                onRefund = { onRefundEntry(entry.id) }
            )
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = accent
            )
        }
    }
}

@Composable
private fun StreamActionCard(
    stream: EarningStreamMeta,
    entries: List<EarningLedgerEntity>,
    isBn: Boolean,
    onLogPending: () -> Unit,
    onLogVerified: () -> Unit
) {
    val verified = entries.filter { it.status == "VERIFIED_SANDBOX" }.sumOf { it.netCommissionBdt }
    val pending = entries.filter { it.status == "PENDING_VERIFICATION" }.sumOf { it.netCommissionBdt }

    Card(
        shape = RoundedCornerShape(16.dp),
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
                    Text(if (isBn) stream.titleBn else stream.titleEn, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (isBn) stream.rateLabelBn else stream.rateLabelEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("৳$verified", fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                    if (pending > 0) {
                        Text(
                            text = if (isBn) "+৳$pending অপেক্ষমাণ" else "+৳$pending pending",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberWarning
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onLogPending,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("stream_pending_${stream.id}")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isBn) "অপেক্ষমাণ" else "Log Pending", maxLines = 1)
                }
                Button(
                    onClick = onLogVerified,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("stream_verified_${stream.id}")
                ) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isBn) "যাচাইকৃত (+)" else "Log Verified", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun LedgerItemCard(
    entry: EarningLedgerEntity,
    isBn: Boolean,
    onVerify: () -> Unit,
    onRefund: () -> Unit
) {
    val statusColor = when (entry.status) {
        "VERIFIED_SANDBOX" -> EmeraldSuccess
        "REFUNDED" -> CrimsonError
        else -> AmberWarning
    }
    val statusLabel = when (entry.status) {
        "VERIFIED_SANDBOX" -> if (isBn) "যাচাইকৃত ✓" else "Verified ✓"
        "REFUNDED" -> if (isBn) "রিফান্ডকৃত" else "Refunded"
        else -> if (isBn) "যাচাই বাকি" else "Pending"
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(entry.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(color = statusColor.copy(alpha = 0.14f), shape = CircleShape) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            Text(
                text = if (isBn) {
                    "মোট ৳${entry.grossAmountBdt} → নেট কমিশন ৳${entry.netCommissionBdt} • ${entry.gatewayName}"
                } else {
                    "Gross ৳${entry.grossAmountBdt} → Net ৳${entry.netCommissionBdt} • ${entry.gatewayName}"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (entry.status != "REFUNDED") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (entry.status == "PENDING_VERIFICATION") {
                        TextButton(onClick = onVerify) {
                            Text(if (isBn) "যাচাই নিশ্চিত করুন" else "Verify Now", color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(onClick = onRefund) {
                        Text(if (isBn) "রিফান্ড চিহ্নিত করুন" else "Mark Refund", color = CrimsonError)
                    }
                }
            }
        }
    }
}

private fun defaultGrossForStream(streamId: String): Long = when (streamId) {
    "booking_commission" -> 5000L
    "marketplace_commission" -> 3000L
    "business_subscription" -> 1500L
    "ads_revenue" -> 1200L
    "premium_listing" -> 800L
    "affiliate" -> 4000L
    "premium_ai" -> 600L
    "creator_promo" -> 500L
    else -> 1000L
}

private fun defaultRateForStream(streamId: String): Int = when (streamId) {
    "booking_commission" -> 8
    "marketplace_commission" -> 6
    "affiliate" -> 5
    else -> 100
}
