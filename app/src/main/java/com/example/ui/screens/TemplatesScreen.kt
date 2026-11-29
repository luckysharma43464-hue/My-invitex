package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InvitationRepository
import com.example.model.OccasionType
import com.example.model.TemplateItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    onSelectTemplate: (TemplateItem) -> Unit,
    onOpenPremium: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") } // All, Trending, Popular, Free, Premium
    var selectedCategory by remember { mutableStateOf<OccasionType?>(null) }
    var previewTemplate by remember { mutableStateOf<TemplateItem?>(null) }

    val allTemplates = InvitationRepository.templates

    val filteredTemplates = remember(searchQuery, selectedFilter, selectedCategory, allTemplates) {
        allTemplates.filter { tmpl ->
            val matchSearch = tmpl.name.contains(searchQuery, ignoreCase = true) ||
                    tmpl.style.contains(searchQuery, ignoreCase = true) ||
                    tmpl.occasion.title.contains(searchQuery, ignoreCase = true)

            val matchCategory = selectedCategory == null || tmpl.occasion == selectedCategory

            val matchFilter = when (selectedFilter) {
                "Trending" -> tmpl.popularBadge
                "Popular" -> tmpl.popularBadge
                "New" -> tmpl.newBadge
                "Free" -> !tmpl.isPremium
                "Premium" -> tmpl.isPremium
                else -> true
            }

            matchSearch && matchCategory && matchFilter
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Template Library", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search templates (Royal, Floral, Modern, Wedding...)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp)
            )

            // Category Chips (All, Wedding, Birthday, Housewarming, Business...)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { selectedCategory = null },
                        label = { Text("All Categories", fontSize = 11.sp) }
                    )
                }
                items(OccasionType.values().toList()) { occ ->
                    val isSel = selectedCategory == occ
                    FilterChip(
                        selected = isSel,
                        onClick = { selectedCategory = if (isSel) null else occ },
                        label = { Text("${occ.defaultEmoji} ${occ.title.split(" ").first()}", fontSize = 11.sp) }
                    )
                }
            }

            // Status Filter Tabs (All, Trending, Popular, New, Free, Premium)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(listOf("All", "Trending", "Popular", "New", "Free", "Premium")) { filter ->
                    val isSel = selectedFilter == filter
                    AssistChip(
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontSize = 11.sp) },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isSel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Grid of Templates
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredTemplates) { template ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { previewTemplate = template },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    ) {
                        Column {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .background(Brush.linearGradient(template.previewGradientColors))
                                    .padding(8.dp)
                            ) {
                                if (template.isPremium) {
                                    Surface(
                                        modifier = Modifier.align(Alignment.TopEnd),
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color(0xFFC59B27)
                                    ) {
                                        Text(
                                            text = "PRO",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Black,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                if (template.popularBadge) {
                                    Surface(
                                        modifier = Modifier.align(Alignment.TopStart),
                                        shape = RoundedCornerShape(6.dp),
                                        color = Color.Black.copy(alpha = 0.6f)
                                    ) {
                                        Text(
                                            text = "🔥 Popular",
                                            fontSize = 9.sp,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = template.occasion.defaultEmoji,
                                    fontSize = 32.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }

                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = template.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                                Text(
                                    text = "${template.style} • ${template.fontName}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = { onSelectTemplate(template) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(vertical = 6.dp)
                                ) {
                                    Text("Use Template", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Template Preview Dialog
    previewTemplate?.let { tmpl ->
        AlertDialog(
            onDismissRequest = { previewTemplate = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = tmpl.occasion.defaultEmoji, fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = tmpl.name, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.linearGradient(tmpl.previewGradientColors)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("|| Shubh Aarambh ||", fontSize = 12.sp, color = Color.White.copy(alpha = 0.9f))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(tmpl.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(tmpl.style, fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("• Font: ${tmpl.fontName}")
                    Text("• Border: ${tmpl.borderStyle}")
                    Text("• Tier: ${if (tmpl.isPremium) "VIP Premium" else "Free to Use"}")
                }
            },
            confirmButton = {
                Button(onClick = {
                    val t = previewTemplate!!
                    previewTemplate = null
                    onSelectTemplate(t)
                }) {
                    Text("Customize This Template →")
                }
            },
            dismissButton = {
                TextButton(onClick = { previewTemplate = null }) {
                    Text("Close")
                }
            }
        )
    }
}
