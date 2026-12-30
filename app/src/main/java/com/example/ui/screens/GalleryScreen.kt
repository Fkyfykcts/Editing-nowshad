package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomTemplate
import com.example.data.EditingTemplate
import com.example.data.TemplateCatalog
import com.example.data.TemplateCategory
import com.example.ui.components.GlassSurface
import com.example.ui.components.TemplateCard
import com.example.ui.components.parseHexColor
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.SurfaceGlass
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GalleryScreen(
    searchQuery: String,
    selectedCategory: TemplateCategory,
    favoritesOnly: Boolean,
    favoriteIds: Set<String>,
    customTemplates: List<CustomTemplate>,
    selectedTemplateId: String,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (TemplateCategory) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onTemplateClick: (EditingTemplate) -> Unit,
    onCustomPresetClick: (CustomTemplate) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredTemplates = remember(searchQuery, selectedCategory, favoritesOnly, favoriteIds) {
        TemplateCatalog.allTemplates.filter { tpl ->
            val matchesQuery = searchQuery.isBlank() ||
                tpl.name.contains(searchQuery, ignoreCase = true) ||
                tpl.subtitle.contains(searchQuery, ignoreCase = true) ||
                tpl.category.label.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == TemplateCategory.ALL || tpl.category == selectedCategory
            val matchesFav = !favoritesOnly || tpl.id in favoriteIds
            matchesQuery && matchesCategory && matchesFav
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Search Input
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Template Gallery",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${filteredTemplates.size} of ${TemplateCatalog.allTemplates.size} cinematic styles",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (favoritesOnly) CrimsonAccent.copy(alpha = 0.2f) else SurfaceGlass
                        )
                        .border(
                            1.dp,
                            if (favoritesOnly) CrimsonAccent else SurfaceBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable(onClick = onToggleFavoritesOnly)
                        .padding(horizontal = 12.dp)
                        .testTag("gallery_favorites_toggle"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (favoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorites filter",
                            tint = if (favoritesOnly) CrimsonAccent else TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Saved",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search neon, anime, movie poster…", color = TextMuted) },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = CyanGlow)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceGlass,
                    unfocusedContainerColor = SurfaceGlass,
                    focusedBorderColor = CyanGlow,
                    unfocusedBorderColor = SurfaceBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = CyanGlow
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gallery_search_input")
            )
        }

        // Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 12.dp)
        ) {
            items(TemplateCategory.entries, key = { it.name }) { category ->
                val isSelected = selectedCategory == category
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) CyanGlow.copy(alpha = 0.2f) else SurfaceGlass
                        )
                        .border(
                            1.dp,
                            if (isSelected) CyanGlow else SurfaceBorder,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onCategorySelect(category) }
                        .padding(horizontal = 14.dp)
                        .testTag("gallery_cat_${category.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isSelected) CyanGlow else TextSecondary
                    )
                }
            }
        }

        // Responsive Grid of Templates
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 152.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (customTemplates.isNotEmpty() && (selectedCategory == TemplateCategory.ALL || selectedCategory == TemplateCategory.CUSTOM) && !favoritesOnly) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Your Saved AI Presets",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonViolet
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(customTemplates, key = { it.id }) { preset ->
                                val tint = parseHexColor(preset.accentHex, NeonViolet)
                                GlassSurface(
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .width(190.dp)
                                        .clickable { onCustomPresetClick(preset) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = tint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = preset.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = preset.prompt,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            if (filteredTemplates.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (favoritesOnly) Icons.Outlined.FavoriteBorder else Icons.Rounded.Search,
                                contentDescription = null,
                                tint = CyanGlow,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (favoritesOnly) "No favorites yet" else "No matching templates",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = if (favoritesOnly) "Tap the heart on any style card to pin it here."
                                else "Try a different keyword or clear category filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredTemplates, key = { it.id }) { tpl ->
                    TemplateCard(
                        template = tpl,
                        isFavorite = tpl.id in favoriteIds,
                        isSelected = tpl.id == selectedTemplateId,
                        onClick = { onTemplateClick(tpl) },
                        onToggleFavorite = { onToggleFavorite(tpl.id) }
                    )
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
