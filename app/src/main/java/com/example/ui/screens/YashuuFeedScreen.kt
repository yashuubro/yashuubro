package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CommentEntity
import com.example.data.VideoEntity
import com.example.ui.YashuuViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YashuuFeedScreen(
    viewModel: YashuuViewModel,
    videos: List<VideoEntity>,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val currentFeedIndex by viewModel.currentFeedIndex.collectAsState()
    val selectedCommentVideoId by viewModel.selectedVideoIdForComments.collectAsState()
    val comments by viewModel.currentVideoComments.collectAsState()

    // Keep the LazyColumn scrolled to the index selected by the view model
    LaunchedEffect(currentFeedIndex) {
        if (videos.isNotEmpty() && currentFeedIndex in videos.indices) {
            listState.animateScrollToItem(currentFeedIndex)
        }
    }

    // Sync active view index back when list scroll settles
    LaunchedEffect(listState.firstVisibleItemIndex) {
        viewModel.setFeedIndex(listState.firstVisibleItemIndex)
        if (videos.isNotEmpty() && listState.firstVisibleItemIndex in videos.indices) {
            viewModel.incrementViews(videos[listState.firstVisibleItemIndex].id)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("feed_screen")
    ) {
        if (videos.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Rounded.SlowMotionVideo,
                        contentDescription = "Empty",
                        tint = Color.Gray,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No loops in the system.", color = Color.Gray)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.selectTab(com.example.ui.YashuuTab.UPLOAD) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF03DAC6))
                    ) {
                        Text("Upload Your First Loop", color = Color.Black)
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = true
            ) {
                itemsIndexed(videos, key = { _, v -> v.id }) { index, video ->
                    Box(
                        modifier = Modifier
                            .fillParentMaxSize()
                            .background(Color.Black)
                    ) {
                        VideoPlayerMock(
                            video = video,
                            isActive = index == currentFeedIndex,
                            viewModel = viewModel,
                            onCommentClick = { viewModel.showCommentsForVideo(video.id) }
                        )
                    }
                }
            }
        }

        // Slide up Custom Comments Overlay Card instead of a native Sheet to maintain absolute performance stability
        AnimatedVisibility(
            visible = selectedCommentVideoId != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            if (selectedCommentVideoId != null) {
                val activeVideo = videos.find { it.id == selectedCommentVideoId }
                CommentsOverlayLayout(
                    activeVideo = activeVideo,
                    comments = comments,
                    onClose = { viewModel.closeComments() },
                    onSendComment = { text -> viewModel.submitComment(text) }
                )
            }
        }
    }
}

@Composable
fun VideoPlayerMock(
    video: VideoEntity,
    isActive: Boolean,
    viewModel: YashuuViewModel,
    onCommentClick: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var followClicked by remember { mutableStateOf(false) }
    var showDoubleTapLove by remember { mutableStateOf(false) }
    var doubleTapOffset by remember { mutableStateOf(Offset.Zero) }

    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val spinRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    // Trigger double tap heart reveal animation
    LaunchedEffect(showDoubleTapLove) {
        if (showDoubleTapLove) {
            delay(800)
            showDoubleTapLove = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(video.id) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        doubleTapOffset = offset
                        showDoubleTapLove = true
                        if (!video.isLikedByMe) {
                            viewModel.toggleLikeVideo(video.id)
                        }
                    },
                    onTap = {
                        isPlaying = !isPlaying
                    }
                )
            }
    ) {
        // Base Generative Background Canvas Loop
        GenerativePlayCanvas(
            template = video.templateType,
            isPlaying = isPlaying && isActive,
            modifier = Modifier.fillMaxSize()
        )

        // Vignette Shadow Gradients Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.45f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // Large Double Tap Love Overlay
        AnimatedVisibility(
            visible = showDoubleTapLove,
            enter = scaleIn(animationSpec = spring(stiffness = Spring.StiffnessLow)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                Icons.Filled.Favorite,
                contentDescription = null,
                tint = Color(0xFFFF4081),
                modifier = Modifier
                    .size(90.dp)
                    .rotate(-15f)
            )
        }

        // Pause state overlay indicator
        AnimatedVisibility(
            visible = !isPlaying,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(Color.Black.copy(alpha = 0.6f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Pause,
                    contentDescription = "Paused",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // Left Information Column Stack
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, bottom = 100.dp, end = 80.dp)
        ) {
            // Creator details
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(video.creatorAvatarColor)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = video.creatorName.take(1).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Text(
                    text = "@${video.creatorName.lowercase().replace(" ", "_")}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )

                // Follow button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (followClicked) Color.DarkGray else Color(0xFFFF4081))
                        .clickable { followClicked = !followClicked }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (followClicked) "Following" else "Follow",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Video Description Title
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Body Caption
            Text(
                text = video.caption,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.LightGray
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Styled tags
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                video.tags.split(",").forEach { tag ->
                    if (tag.isNotBlank()) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = getAccentColorForTemplate(video.templateType),
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Audio track description
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = Color.LightGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Original Audio - Yashuu Beats",
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp
                )
            }
        }

        // Right Vertical Controls Tray
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 100.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Like Button
            ControlIcon(
                icon = if (video.isLikedByMe) Icons.Filled.Favorite else Icons.Rounded.FavoriteBorder,
                label = "${video.likesCount}",
                tint = if (video.isLikedByMe) Color(0xFFFF4081) else Color.White,
                tag = "like_btn_${video.id}",
                onClick = { viewModel.toggleLikeVideo(video.id) }
            )

            // Comments Button
            ControlIcon(
                icon = Icons.Rounded.ChatBubbleOutline,
                label = "Reply",
                tag = "reply_btn_${video.id}",
                onClick = onCommentClick
            )

            // Share Button
            val context = LocalContext.current
            var shareSuccessful by remember { mutableStateOf(false) }

            LaunchedEffect(shareSuccessful) {
                if (shareSuccessful) {
                    delay(2000)
                    shareSuccessful = false
                }
            }

            ControlIcon(
                icon = if (shareSuccessful) Icons.Rounded.CheckCircleOutline else Icons.Rounded.Share,
                label = if (shareSuccessful) "Copied!" else "Share",
                tint = if (shareSuccessful) Color(0xFF03DAC6) else Color.White,
                tag = "share_btn_${video.id}",
                onClick = {
                    shareSuccessful = true
                }
            )

            // Views counter
            ControlIcon(
                icon = Icons.Rounded.OfflineBolt,
                label = "${video.viewsCount}",
                tint = Color.LightGray.copy(alpha = 0.8f),
                tag = "views_${video.id}",
                onClick = {}
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Animated spinning disk vinyl record representing music stream
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray)
                    .padding(3.dp)
                    .rotate(if (isPlaying && isActive) spinRotation else 0f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(Color.Black, Color.DarkGray, Color.Yellow, Color.Magenta, Color.Black)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                    )
                }
            }
        }
    }
}

@Composable
fun ControlIcon(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    tag: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun GenerativePlayCanvas(
    template: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier
) {
    // Dynamic timer ticker values for rendering beautiful fluid math loops
    var frameTick by remember { mutableStateOf(0f) }
    
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                frameTick += 0.04f
                delay(16) // ~60fps calculations
            }
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val centerX = w / 2
        val centerY = h / 2

        when (template) {
            "COSMIC" -> {
                // Drawing continuous stellar deep galactic nebula
                drawRect(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF2C1B4D), 
                            Color(0xFF120C24), 
                            Color(0xFF07040E)
                        ),
                        center = Offset(centerX, centerY),
                        radius = w * 0.95f
                    )
                )

                // Planets or orbit tracks
                drawCircle(
                    color = Color(0xFF6200EE).copy(alpha = 0.25f),
                    radius = w * 0.3f,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 2f)
                )

                // Star dots orbiting
                val planets = listOf(
                    Triple(w * 0.3f, 1.2f, Color(0xFF03DAC6)),
                    Triple(w * 0.45f, -0.8f, Color(0xFFFF4081)),
                    Triple(w * 0.2f, 2.1f, Color(0xFFFFBD59))
                )

                planets.forEach { (radius, speed, color) ->
                    val angle = frameTick * speed
                    val posX = centerX + radius * cos(angle)
                    val posY = centerY + radius * sin(angle)
                    drawCircle(
                        color = color,
                        radius = 8f + 3f * sin(frameTick * 3f),
                        center = Offset(posX, posY)
                    )
                }
            }
            "NEON" -> {
                // Background dark purple
                drawRect(Color(0xFF12001A))

                // Draw pulsing futuristic waves
                val linesCount = 8
                for (i in 0 until linesCount) {
                    val scaleOffset = (i * 120)
                    val color = if (i % 2 == 0) Color(0xFFFF007F) else Color(0xFF00E5FF)
                    
                    val p1 = Offset(0f, centerY + scaleOffset * sin(frameTick + (i * 0.5f)))
                    val p2 = Offset(w, centerY + scaleOffset * cos(frameTick - (i * 0.5f)))

                    drawLine(
                        color = color.copy(alpha = 0.25f),
                        start = p1,
                        end = p2,
                        strokeWidth = 4f
                    )
                }

                // Rising upward glowing neon vertical particles
                for (k in 0..12) {
                    val speed = 1.0f + (k % 4) * 0.5f
                    val posX = (k * (w / 12)) + 30f * sin(frameTick + k)
                    val posY = (h - ((frameTick * 80f * speed) % h))
                    drawCircle(
                        color = if (k % 2 == 0) Color(0xFFE040FB) else Color(0xFF00E676),
                        radius = 5f + (k % 4),
                        center = Offset(posX, posY)
                    )
                }
            }
            "CYBERPUNK" -> {
                // Background dark matrix green
                drawRect(Color(0xFF000802))

                // Falling binary streams
                val colCount = 10
                for (col in 0 until colCount) {
                    val colX = (col * (w / colCount)) + (w / (colCount * 2))
                    val speeds = 120f + (col * 30f) % 90f
                    val yPos = ((frameTick * speeds) % h)

                    // Draw green string dots
                    for (dot in 0..15) {
                        val dotY = yPos - (dot * 24)
                        if (dotY in 0f..h) {
                            val alpha = (1.0f - (dot / 15.0f)).coerceIn(0f, 1f)
                            drawCircle(
                                color = Color(0xFF00FF66).copy(alpha = alpha),
                                radius = 4f,
                                center = Offset(colX, dotY)
                            )
                        }
                    }
                }

                // Cross grid background line wires
                drawLine(
                    color = Color(0xFF00E676).copy(alpha = 0.08f),
                    start = Offset(0f, h * 0.3f),
                    end = Offset(w, h * 0.3f),
                    strokeWidth = 3f
                )
                drawLine(
                    color = Color(0xFF00E676).copy(alpha = 0.08f),
                    start = Offset(0f, h * 0.7f),
                    end = Offset(w, h * 0.7f),
                    strokeWidth = 3f
                )
            }
            "RETRO" -> {
                // Outrun Sunset Background Dark Bronze
                drawRect(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF140713), Color(0xFF2C0F1E), Color(0xFF3F0B21))
                    )
                )

                // retro giant burning sun
                val sunRadius = w * 0.32f
                val sunCenterY = centerY - 50f
                drawCircle(
                    color = Color(0xFFFF5722),
                    radius = sunRadius,
                    center = Offset(centerX, sunCenterY)
                )

                // Sun horizontal slices (dark grid separators mimicking vector sunburst)
                for (slit in -5..5) {
                    val slitY = sunCenterY + (slit * 24f) + (3f * sin(frameTick * 2% h))
                    if (slitY < sunCenterY + sunRadius && slitY > sunCenterY - sunRadius) {
                        drawLine(
                            color = Color(0xFF2C0F1E),
                            start = Offset(centerX - sunRadius, slitY),
                            end = Offset(centerX + sunRadius, slitY),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }

                // Outrun Perspective grid lines starting on horizon
                val horizonY = centerY + 80f
                drawLine(
                    color = Color(0xFFFF2A7A),
                    start = Offset(0f, horizonY),
                    end = Offset(w, horizonY),
                    strokeWidth = 4f
                )

                for (line in 0..10) {
                    val gradLineX = (line * (w / 10))
                    drawLine(
                        color = Color(0xFFFF2A7A).copy(alpha = 0.3f),
                        start = Offset(centerX, horizonY),
                        end = Offset(gradLineX, h),
                        strokeWidth = 2f
                    )
                }
            }
            "MINIMAL" -> {
                // Sound Equalizer canvas
                drawRect(Color(0xFF0F1520))

                val barCount = 18
                val spacing = w / barCount
                for (bar in 0 until barCount) {
                    val sizeFactor = sin(frameTick * 3.5f + bar * 0.4f) * 120f + 160f
                    val x = bar * spacing + (spacing / 2)
                    
                    drawLine(
                        color = Color(0xFF00B0FF).copy(alpha = 0.6f + 0.4f * sin(frameTick + bar)),
                        start = Offset(x, centerY - sizeFactor / 2),
                        end = Offset(x, centerY + sizeFactor / 2),
                        strokeWidth = 12f
                    )
                }
            }
        }
    }
}

@Composable
fun CommentsOverlayLayout(
    activeVideo: VideoEntity?,
    comments: List<CommentEntity>,
    onClose: () -> Unit,
    onSendComment: (String) -> Unit
) {
    var rawText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.65f)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(Color(0xFF1C1B1F))
            .padding(top = 10.dp)
            .testTag("comments_overlay_panel")
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Drag knob & close button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp, 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.DarkGray)
                )

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("close_comments_button")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Title
            Text(
                text = "${comments.size} Comments",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp)
            )

            // Scrollable comments
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (comments.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No comments on this loop yet. Join the buzz!", color = Color.Gray)
                        }
                    }
                } else {
                    items(comments) { comment ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF4081)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = comment.author.take(1).uppercase(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }

                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = comment.author,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "active",
                                        color = Color(0xFF03DAC6),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = comment.text,
                                    color = Color.LightGray,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }

            // Footer Reply Input Box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF121212))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    placeholder = { Text("Add comment for ${activeVideo?.creatorName ?: "creator"}...", color = Color.Gray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFFFF4081),
                        unfocusedBorderColor = Color.DarkGray,
                        focusedContainerColor = Color.Black,
                        unfocusedContainerColor = Color.Black
                    ),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("comment_input_box"),
                    maxLines = 2
                )

                IconButton(
                    onClick = {
                        if (rawText.isNotBlank()) {
                            onSendComment(rawText)
                            rawText = ""
                        }
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color(0xFFFF4081), CircleShape)
                        .testTag("send_comment_button")
                ) {
                    Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}
