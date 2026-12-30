package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.CustomTemplate
import com.example.data.EditingTemplate
import com.example.data.RecentEdit
import com.example.data.TemplateCatalog
import com.example.ui.components.GlassSurface
import com.example.ui.components.TemplateCard
import com.example.ui.components.parseHexColor
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.SurfaceBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun LibraryScreen(
    userEmail: String,
    userDisplayName: String,
    recentEdits: List<RecentEdit>,
    favoriteIds: Set<String>,
    customTemplates: List<CustomTemplate>,
    onOpenRecentEdit: (RecentEdit) -> Unit,
    onDeleteRecentEdit: (String) -> Unit,
    onTemplateClick: (EditingTemplate) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCustomPresetClick: (CustomTemplate) -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val favoriteTemplates = remember(favoriteIds) {
        TemplateCatalog.allTemplates.filter { it.id in favoriteIds }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Account Profile Card
        item {
            GlassSurface(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(CyanGlow, ElectricBlue, NeonViolet))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userDisplayName.firstOrNull()?.uppercase() ?: "N",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF040712)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName.ifBlank { "Creator" },
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userEmail.ifBlank { "Synced with Google" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onSignOutClick,
                        modifier = Modifier.testTag("library_sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = CrimsonAccent
                        )
                    }
                }
            }
        }

        // Stats Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LibraryStatTile("Edits", "${recentEdits.size}", CyanGlow, Modifier.weight(1f))
                LibraryStatTile("Favorites", "${favoriteTemplates.size}", CrimsonAccent, Modifier.weight(1f))
                LibraryStatTile("Presets", "${customTemplates.size}", NeonViolet, Modifier.weight(1f))
            }
        }

        // Recent Edits List
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Recent AI Edits", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                if (recentEdits.isEmpty()) {
                    GlassSurface(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = CyanGlow, modifier = Modifier.size(34.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No saved edits yet", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Your generated portraits appear here automatically.", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        recentEdits.forEach { edit ->
                            GlassSurface(
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenRecentEdit(edit) }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = Uri.fromFile(File(edit.localImagePath)),
                                        contentDescription = edit.templateName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = edit.templateName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (edit.liked) {
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Icon(Icons.Rounded.Favorite, contentDescription = "Liked", tint = CrimsonAccent, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        Text(
                                            text = edit.category + if (edit.overlayText.isNotBlank()) " · \"${edit.overlayText}\"" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CyanGlow,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!edit.aiSummary.isNullOrBlank()) {
                                            Text(
                                                text = edit.aiSummary,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = TextSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(onClick = { onDeleteRecentEdit(edit.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete edit", tint = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Favorite Templates Strip
        if (favoriteTemplates.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Favorite Styles", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(favoriteTemplates, key = { it.id }) { tpl ->
                            TemplateCard(
                                template = tpl,
                                isFavorite = true,
                                onClick = { onTemplateClick(tpl) },
                                onToggleFavorite = { onToggleFavorite(tpl.id) },
                                modifier = Modifier.width(156.dp)
                            )
                        }
                    }
                }
            }
        }

        // Custom AI Presets
        if (customTemplates.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Saved Custom Presets", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                    customTemplates.forEach { preset ->
                        val tint = parseHexColor(preset.accentHex, NeonViolet)
                        GlassSurface(
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onCustomPresetClick(preset) }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = tint)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(preset.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(preset.prompt, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun LibraryStatTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    GlassSurface(shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(color = accent, fontWeight = FontWeight.Bold)
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}
