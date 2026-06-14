package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.VideoEntity
import com.example.ui.YashuuTab
import com.example.ui.YashuuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YashuuHomeScreen(
    viewModel: YashuuViewModel,
    videos: List<VideoEntity>,
    modifier: Modifier = Modifier
) {
    val profileState by viewModel.profile.collectAsState()
    val username = profileState?.displayName ?: "Yashuu Bro"

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .testTag("home_screen"),
        contentPadding = PaddingValues(bottom = 90.dp)
    ) {
        // Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFFD0BCFF).copy(alpha = 0.25f),
                                Color(0xFF381E72).copy(alpha = 0.1f),
                                Color(0xFF121212)
                            )
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Column(
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Text(
                        text = "Hello, $username!",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.LightGray,
                            fontWeight = FontWeight.Normal
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Explore Futurist Beats",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Join thousands streaming reactive vector canvas loops in real-time.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray
                        )
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { viewModel.selectTab(YashuuTab.FEED) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4081)),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("watch_now_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Watch Feed", color = Color.White)
                        }
                        OutlinedButton(
                            onClick = { viewModel.selectTab(YashuuTab.UPLOAD) },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = Brush.horizontalGradient(listOf(Color(0xFF03DAC6), Color(0xFF6200EE)))),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.testTag("upload_now_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = Color(0xFF03DAC6))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload Loop", color = Color.White)
                        }
                    }
                }
            }
        }

        // Stats Card Widget
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatWidget(value = "${videos.size}", label = "Loops", statusColor = Color(0xFF03DAC6))
                    VerticalDivider(modifier = Modifier.height(40.dp), color = Color.DarkGray)
                    StatWidget(value = "${videos.sumOf { it.likesCount }}", label = "Stars", statusColor = Color(0xFFFFBD59))
                    VerticalDivider(modifier = Modifier.height(40.dp), color = Color.DarkGray)
                    StatWidget(value = "${videos.sumOf { it.viewsCount }}", label = "Streams", statusColor = Color(0xFFFF4081))
                }
            }
        }

        // Trending Tags list
        item {
            Column(modifier = Modifier.padding(vertical = 12.dp)) {
                Text(
                    text = "Trending Circles",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
                )

                val trendingCircles = listOf(
                    "#cyberpunk" to Color(0xFF00E676),
                    "#jetpackcompose" to Color(0xFF00B0FF),
                    "#lofi" to Color(0xFFE040FB),
                    "#creativecoding" to Color(0xFFFFEB3B),
                    "#android" to Color(0xFF4CAF50),
                    "#retro" to Color(0xFFFF5722)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(trendingCircles) { (tag, color) ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(30.dp))
                                .background(color.copy(alpha = 0.15f))
                                .clickable {
                                    // Filter by tag could be simulated by finding matching videos in feed
                                    val matchedIndex = videos.indexOfFirst { it.tags.contains(tag, ignoreCase = true) }
                                    if (matchedIndex != -1) {
                                        viewModel.selectFeedIndexAndJump(matchedIndex)
                                    } else {
                                        viewModel.selectTab(YashuuTab.FEED)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = tag, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }

        // Popular Creative Loops (Feeds)
        item {
            Text(
                text = "Popular Videos",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                ),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 12.dp)
            )
        }

        if (videos.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No loops uploaded yet. Be the first!", color = Color.Gray)
                }
            }
        } else {
            items(videos.chunked(2)) { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { video ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(220.dp)
                                .clickable {
                                    val targetIndex = videos.indexOf(video)
                                    if (targetIndex != -1) {
                                        viewModel.selectFeedIndexAndJump(targetIndex)
                                    }
                                }
                                .testTag("popular_loop_card_${video.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F))
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Miniature decorative gradient background symbolizing video poster
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = getBgColorsForTemplate(video.templateType)
                                            )
                                        )
                                )

                                // Play icon overlay
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .align(Alignment.Center)
                                        .background(Color.Black.copy(alpha = 0.5f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Watch",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }

                                // Dark overlay on bottom
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                            )
                                        )
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = video.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    Icons.Filled.Favorite,
                                                    contentDescription = null,
                                                    tint = if (video.isLikedByMe) Color(0xFFFF4081) else Color.LightGray,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${video.likesCount}",
                                                    style = MaterialTheme.typography.labelSmall.copy(color = Color.LightGray)
                                                )
                                            }
                                            Text(
                                                text = video.templateType,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = getAccentColorForTemplate(video.templateType),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun StatWidget(value: String, label: String, statusColor: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(statusColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray)
            )
        }
    }
}

fun getBgColorsForTemplate(template: String): List<Color> {
    return when (template) {
        "COSMIC" -> listOf(Color(0xFF3F51B5), Color(0xFF001133))
        "NEON" -> listOf(Color(0xFFE040FB), Color(0xFF2C003E))
        "CYBERPUNK" -> listOf(Color(0xFF00E676), Color(0xFF001A0D))
        "RETRO" -> listOf(Color(0xFFFF5722), Color(0xFF3E1F00))
        "MINIMAL" -> listOf(Color(0xFF2196F3), Color(0xFF0D1B2A))
        else -> listOf(Color(0xFF4A4A4A), Color(0xFF1E1E1E))
    }
}

fun getAccentColorForTemplate(template: String): Color {
    return when (template) {
        "COSMIC" -> Color(0xFF8C9EFF)
        "NEON" -> Color(0xFFF50057)
        "CYBERPUNK" -> Color(0xFF00E676)
        "RETRO" -> Color(0xFFFF9100)
        "MINIMAL" -> Color(0xFF00B0FF)
        else -> Color.White
    }
}
