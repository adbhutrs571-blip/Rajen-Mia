package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.AppStrings
import com.example.core.model.ModuleCategory
import com.example.core.model.ModuleId
import com.example.core.model.SuperAppCatalog

private enum class ModuleFilter { ALL, EVERYDAY, SOCIAL_MEDIA, BUSINESS_TOOLS }

@Composable
fun ModulesHubScreen(
    strings: AppStrings,
    language: AppLanguage,
    onOpenModule: (ModuleId) -> Unit,
    modifier: Modifier = Modifier
) {
    val isBn = language == AppLanguage.BENGALI
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(ModuleFilter.ALL) }

    val filtered = SuperAppCatalog.modules.filter { module ->
        val matchesFilter = when (filter) {
            ModuleFilter.ALL -> true
            ModuleFilter.EVERYDAY -> module.category == ModuleCategory.EVERYDAY
            ModuleFilter.SOCIAL_MEDIA -> module.category == ModuleCategory.SOCIAL_MEDIA
            ModuleFilter.BUSINESS_TOOLS -> module.category == ModuleCategory.BUSINESS_TOOLS
        }
        val cleanQuery = query.trim()
        val matchesQuery = cleanQuery.isEmpty() ||
            module.titleBn.contains(cleanQuery, ignoreCase = true) ||
            module.titleEn.contains(cleanQuery, ignoreCase = true) ||
            module.summaryBn.contains(cleanQuery, ignoreCase = true) ||
            module.summaryEn.contains(cleanQuery, ignoreCase = true)
        matchesFilter && matchesQuery
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 1
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("modules_hub_screen")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = strings.modulesTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isBn) {
                        "সব ১৪টি সেবা বিভাগ অনুযায়ী সাজানো আছে — যেকোনো কার্ডে ট্যাপ করে খুলুন।"
                    } else {
                        "All 14 services organized by category — tap any card to open."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(strings.modulesSearchHint) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("modules_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filter == ModuleFilter.ALL,
                        onClick = { filter = ModuleFilter.ALL },
                        label = { Text(strings.filterAll) }
                    )
                    FilterChip(
                        selected = filter == ModuleFilter.EVERYDAY,
                        onClick = { filter = ModuleFilter.EVERYDAY },
                        label = { Text(if (isBn) ModuleCategory.EVERYDAY.titleBn else ModuleCategory.EVERYDAY.titleEn) }
                    )
                    FilterChip(
                        selected = filter == ModuleFilter.SOCIAL_MEDIA,
                        onClick = { filter = ModuleFilter.SOCIAL_MEDIA },
                        label = { Text(if (isBn) ModuleCategory.SOCIAL_MEDIA.titleBn else ModuleCategory.SOCIAL_MEDIA.titleEn) }
                    )
                    FilterChip(
                        selected = filter == ModuleFilter.BUSINESS_TOOLS,
                        onClick = { filter = ModuleFilter.BUSINESS_TOOLS },
                        label = { Text(if (isBn) ModuleCategory.BUSINESS_TOOLS.titleBn else ModuleCategory.BUSINESS_TOOLS.titleEn) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SearchOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (isBn) "কোনো মডিউল পাওয়া যায়নি" else "No matching services found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = {
                            query = ""
                            filter = ModuleFilter.ALL
                        }) {
                            Text(if (isBn) "সবগুলো দেখুন" else "Show All")
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val rows = filtered.chunked(columns)
                    items(rows) { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowItems.forEach { module ->
                                SuperAppModuleCard(
                                    module = module,
                                    isBn = isBn,
                                    strings = strings,
                                    onClick = { onOpenModule(module.id) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
