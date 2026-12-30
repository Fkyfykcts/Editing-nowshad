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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.EditingTemplate
import com.example.data.RecentEdit
import com.example.data.TemplateCatalog
import com.example.data.TemplateCategory
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowPrimaryButton
import com.example.ui.components.NowshadBrandMark
import com.example.ui.components.TemplateCard
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.GlassBorderBrush
import com.example.ui.theme.NeonViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBlack
import java.io.File

@Composable
fun HomeScreen(
    favoriteIds: Set<String>,
    recentEdits: List<RecentEdit>,
    onUploadPhotoClick: () -> Unit,
    onSearchClick: () -> Unit,
    onTemplateClick: (EditingTemplate) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onCategoryClick: (TemplateCategory) -> Unit,
    onOpenRecentEdit: (RecentEdit) -> Unit,
    onOpenGallery: () -> Unit,
    userInitial: String,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val popular = remember { TemplateCatalog.popularTemplates() }
    val trending = remember { TemplateCatalog.trendingTemplates() }
    val newlyAdded = remember { TemplateCatalog.newTemplates() }
    val categories = remember { TemplateCategory.entries.filter { it != TemplateCategory.ALL } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Brand Header + Profile shortcut
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NowshadBrandMark()

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onProfileClick)
                        .testTag("home_profile_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricBlue, NeonViolet)))
                            .border(1.5.dp, CyanGlow.copy(alpha = 0.7f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitial,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        // Search Shortcut Bar
        item {
            GlassSurface(
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onSearchClick)
                    .testTag("home_search_bar")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search templates",
                        tint = CyanGlow,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Search 50+ cinematic styles…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(CyanGlow.copy(alpha = 0.14f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "50+",
                            style = MaterialTheme.typography.labelMedium,
                            color = CyanGlow
                        )
                    }
                }
            }
        }

        // Hero Banner with Upload Photo CTA
        item {
            HeroBannerCard(
                onUploadPhotoClick = onUploadPhotoClick,
                onExploreClick = onOpenGallery,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Categories Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(title = "Categories", actionLabel = "See All", onAction = onOpenGallery)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(categories, key = { it.name }) { category ->
                        val catColor = when (category) {
                            TemplateCategory.CINEMATIC -> ElectricBlue
                            TemplateCategory.SCI_FI -> CyanGlow
                            TemplateCategory.NEON -> NeonViolet
                            TemplateCategory.ANIME -> Color(0xFFFBBF24)
                            TemplateCategory.PORTRAIT -> Color(0xFF93C5FD)
                            TemplateCategory.EFFECTS -> Color(0xFFEC4899)
                            TemplateCategory.RETRO -> Color(0xFFF59E0B)
                            TemplateCategory.CUSTOM -> Color(0xFF10B981)
                            TemplateCategory.ALL -> CyanGlow
                        }
                        Box(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(catColor.copy(alpha = 0.14f))
                                .border(1.dp, catColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .clickable { onCategoryClick(category) }
                                .padding(horizontal = 16.dp)
                                .testTag("category_chip_${category.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }

        // Popular Templates Carousel
        item {
            TemplateCarouselSection(
                title = "Popular Templates",
                templates = popular,
                favoriteIds = favoriteIds,
                onTemplateClick = onTemplateClick,
                onToggleFavorite = onToggleFavorite,
                onSeeAll = onOpenGallery
            )
        }

        // Trending Templates Carousel
        item {
            TemplateCarouselSection(
                title = "Trending Now",
                templates = trending,
                favoriteIds = favoriteIds,
                onTemplateClick = onTemplateClick,
                onToggleFavorite = onToggleFavorite,
                onSeeAll = onOpenGallery
            )
        }

        // New Releases Carousel
        item {
            TemplateCarouselSection(
                title = "New Releases",
                templates = newlyAdded,
                favoriteIds = favoriteIds,
                onTemplateClick = onTemplateClick,
                onToggleFavorite = onToggleFavorite,
                onSeeAll = onOpenGallery
            )
        }

        // Recent Edits Section
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = "Recent Edits",
                    actionLabel = if (recentEdits.isNotEmpty()) "Library" else null,
                    onAction = onProfileClick
                )
                if (recentEdits.isEmpty()) {
                    GlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable(onClick = onUploadPhotoClick)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CyanGlow.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = CyanGlow,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Create your first AI edit",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Upload a selfie and pick any of 50+ cinematic styles.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = CyanGlow
                            )
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(recentEdits.take(10), key = { it.id }) { edit ->
                            RecentEditMiniCard(edit = edit, onClick = { onOpenRecentEdit(edit) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBannerCard(
    onUploadPhotoClick: () -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val preview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_cinematic_1798636915770)
    } else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(RoundedCornerShape(26.dp))
            .border(1.dp, GlassBorderBrush, RoundedCornerShape(26.dp))
    ) {
        AsyncImage(
            model = R.drawable.img_hero_cinematic_1798636915770,
            contentDescription = "Cinematic AI portrait showcase",
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xF0040712),
                            0.58f to Color(0xB3040712),
                            1.0f to Color(0x26040712)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CyanGlow.copy(alpha = 0.16f))
                    .border(0.75.dp, CyanGlow.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = CyanGlow,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "AI CINEMA ENGINE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = CyanGlow,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Column(modifier = Modifier.fillMaxWidth(0.78f)) {
                Text(
                    text = "Ordinary Selfie.\nCinema Poster.",
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Upload JPG, PNG or WEBP and transform lighting & style while keeping your face natural.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlowPrimaryButton(
                        text = "Upload Photo",
                        onClick = onUploadPhotoClick,
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Upload,
                                contentDescription = null,
                                tint = VoidBlack,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        modifier = Modifier.testTag("home_upload_photo_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CyanGlow
                )
            }
        }
    }
}

@Composable
private fun TemplateCarouselSection(
    title: String,
    templates: List<EditingTemplate>,
    favoriteIds: Set<String>,
    onTemplateClick: (EditingTemplate) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSeeAll: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = title, actionLabel = "View All", onAction = onSeeAll)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(templates, key = { it.id }) { tpl ->
                TemplateCard(
                    template = tpl,
                    isFavorite = tpl.id in favoriteIds,
                    onClick = { onTemplateClick(tpl) },
                    onToggleFavorite = { onToggleFavorite(tpl.id) },
                    modifier = Modifier.width(164.dp)
                )
            }
        }
    }
}

@Composable
fun RecentEditMiniCard(
    edit: RecentEdit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(126.dp)
            .aspectRatio(0.8f)
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0A1124))
            .border(1.dp, GlassBorderBrush, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = Uri.fromFile(File(edit.localImagePath)),
            contentDescription = edit.templateName,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6040712))))
                .padding(10.dp)
        ) {
            Text(
                text = edit.templateName,
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
