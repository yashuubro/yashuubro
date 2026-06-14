package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ProfileEntity
import com.example.data.VideoEntity
import com.example.ui.YashuuViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YashuuProfileScreen(
    viewModel: YashuuViewModel,
    videos: List<VideoEntity>,
    modifier: Modifier = Modifier
) {
    val profileState by viewModel.profile.collectAsState()
    val profile = profileState ?: ProfileEntity()

    var showEditDialog by remember { mutableStateOf(false) }

    // Dynamically calculate user statistics from current Room contents!
    val userVideos = videos.filter { it.creatorName == profile.displayName }
    val totalLikes = userVideos.sumOf { it.likesCount }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .testTag("profile_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Profile top layout banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(profile.avatarColor), Color(0xFFFF4081))
                        )
                    )
            )

            // Avatar Overlay Group
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Offset circular avatar overlap
                Box(
                    modifier = Modifier
                        .offset(y = (-45).dp)
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(3.dp, Color(profile.avatarColor), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .clip(CircleShape)
                            .background(Color(profile.avatarColor).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = profile.displayName.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        )
                    }
                }

                // Name Details
                Column(
                    modifier = Modifier
                        .offset(y = (-30).dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "@${profile.username}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF03DAC6),
                            fontWeight = FontWeight.Medium
                        )
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Bio paragraph
                    Text(
                        text = profile.bio,
                        color = Color.LightGray,
                        textAlign = TextAlign.Center,
                        fontSize = 13.sp,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .testTag("profile_bio_label")
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Web URL
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.clickable { /* Copy link logic */ }
                    ) {
                        Icon(
                            Icons.Rounded.Link,
                            contentDescription = null,
                            tint = Color(0xFFFF4081),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = profile.website,
                            color = Color(0xFFFF4081),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Editing trigger
                    Button(
                        onClick = { showEditDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1B1F)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Brush.horizontalGradient(listOf(Color(0xFFFF4081), Color(0xFF03DAC6)))),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.55f)
                            .height(38.dp)
                            .testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Profile", color = Color.White, fontSize = 12.sp)
                    }
                }
            }

            // Stat Row Counters Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatWidget(label = "Loops", count = "${userVideos.size}")
                    ProfileStatWidget(label = "Hearts", count = "$totalLikes")
                    ProfileStatWidget(label = "Followers", count = "14.8K")
                    ProfileStatWidget(label = "Following", count = "192")
                }
            }

            // Portfolio Header
            Text(
                text = "My Creativity Portfolio",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
            )

            // Dynamic grid layout showing thumbnails
            if (userVideos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No uploads published yet. Start creating!", color = Color.Gray, fontSize = 13.sp)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("profile_portfolio_grid"),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(userVideos, key = { it.id }) { video ->
                        Card(
                            modifier = Modifier
                                .aspectRatio(0.82f)
                                .clickable {
                                    val idx = videos.indexOf(video)
                                    if (idx != -1) {
                                        viewModel.selectFeedIndexAndJump(idx)
                                    }
                                }
                                .testTag("portfolio_item_${video.id}"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                // Miniature decorative color gradient representing video type
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                colors = getBgColorsForTemplate(video.templateType)
                                            )
                                        )
                                )

                                // Overlay text
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomStart)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .padding(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = Color(0xFFFF4081),
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = "${video.likesCount}",
                                            color = Color.White,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Custom Floating Dialog for Profile personal Edit
        if (showEditDialog) {
            EditProfileDialog(
                profile = profile,
                onDismiss = { showEditDialog = false },
                onSave = { name, handle, bioStr, webStr, color ->
                    viewModel.updateProfile(name, handle, bioStr, webStr, color)
                    showEditDialog = false
                }
            )
        }
    }
}

@Composable
fun ProfileStatWidget(label: String, count: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = count,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 16.sp
        )
        Text(
            text = label,
            color = Color.Gray,
            fontSize = 11.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileDialog(
    profile: ProfileEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int) -> Unit
) {
    var editName by remember { mutableStateOf(profile.displayName) }
    var editUsername by remember { mutableStateOf(profile.username) }
    var editBio by remember { mutableStateOf(profile.bio) }
    var editWebsite by remember { mutableStateOf(profile.website) }
    var editColor by remember { mutableStateOf(profile.avatarColor) }

    val colorPalette = listOf(
        0xFF6200EE.toInt(), // Deep Indigo
        0xFFFF4081.toInt(), // Pink Neon
        0xFF03DAC6.toInt(), // Tokyo Teal
        0xFFFFBD59.toInt(), // Outrun Bronze Orange
        0xFF2196F3.toInt()  // Retro Sky Blue
    )

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("edit_profile_dialog"),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Edit Creator Space",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium
                )

                // Name Edit
                Column {
                    Text("Display Name", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFF4081),
                            focusedContainerColor = Color.Black,
                            unfocusedContainerColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_display_name_input")
                    )
                }

                // Handle Edit
                Column {
                    Text("Creator Handle", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = editUsername,
                        onValueChange = { editUsername = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFF4081),
                            focusedContainerColor = Color.Black,
                            unfocusedContainerColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_username_input")
                    )
                }

                // Bio Edit
                Column {
                    Text("Creator Bio", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = editBio,
                        onValueChange = { editBio = it },
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFF4081),
                            focusedContainerColor = Color.Black,
                            unfocusedContainerColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_bio_input")
                    )
                }

                // Web URL Edit
                Column {
                    Text("Website / Link Link", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = editWebsite,
                        onValueChange = { editWebsite = it },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = Color(0xFFFF4081),
                            focusedContainerColor = Color.Black,
                            unfocusedContainerColor = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("edit_website_input")
                    )
                }

                // Avatar Glow Color Selection
                Column {
                    Text("Space Glow Identity", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        colorPalette.forEach { colorVal ->
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color(colorVal))
                                    .border(
                                        width = if (editColor == colorVal) 3.dp else 0.dp,
                                        color = Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { editColor = colorVal }
                                    .testTag("avatar_color_option_$colorVal")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Cancel", color = Color.Gray)
                    }
                    Button(
                        onClick = { onSave(editName, editUsername, editBio, editWebsite, editColor) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4081)),
                        modifier = Modifier.weight(1f).testTag("save_profile_button")
                    ) {
                        Text("Save Details", color = Color.White)
                    }
                }
            }
        }
    }
}
