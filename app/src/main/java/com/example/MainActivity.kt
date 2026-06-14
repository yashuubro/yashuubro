package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.YashuuDatabase
import com.example.data.YashuuRepository
import com.example.ui.YashuuTab
import com.example.ui.YashuuViewModel
import com.example.ui.screens.YashuuHomeScreen
import com.example.ui.screens.YashuuFeedScreen
import com.example.ui.screens.YashuuUploadScreen
import com.example.ui.screens.YashuuProfileScreen
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var database: YashuuDatabase
    private lateinit var repository: YashuuRepository
    private lateinit var viewModel: YashuuViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize local Room database and storage abstractions
        database = Room.databaseBuilder(
            applicationContext,
            YashuuDatabase::class.java,
            "yashuu_main_db"
        ).fallbackToDestructiveMigration().build()

        repository = YashuuRepository(database)

        // Create ViewModel using specialized factory
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return YashuuViewModel(repository) as T
            }
        }
        viewModel = ViewModelProvider(this, factory)[YashuuViewModel::class.java]

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme(darkTheme = true) { // Explicitly Dark-centric Modern Styling
                val currentTab by viewModel.currentTab.collectAsState()
                val videos by viewModel.videos.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        YashuuHeader()
                    },
                    bottomBar = {
                        YashuuBottomNavBar(
                            currentTab = currentTab,
                            onTabSelected = { viewModel.selectTab(it) }
                        )
                    },
                    containerColor = Color(0xFF121212)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(
                                top = innerPadding.calculateTopPadding(),
                                bottom = innerPadding.calculateBottomPadding()
                            ) // Custom offset to fit navigation bars beautifully
                    ) {
                        when (currentTab) {
                            YashuuTab.HOME -> {
                                YashuuHomeScreen(
                                    viewModel = viewModel,
                                    videos = videos
                                )
                            }
                            YashuuTab.FEED -> {
                                YashuuFeedScreen(
                                    viewModel = viewModel,
                                    videos = videos
                                )
                            }
                            YashuuTab.UPLOAD -> {
                                YashuuUploadScreen(
                                    viewModel = viewModel
                                )
                            }
                            YashuuTab.PROFILE -> {
                                YashuuProfileScreen(
                                    viewModel = viewModel,
                                    videos = videos
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun YashuuBottomNavBar(
    currentTab: YashuuTab,
    onTabSelected: (YashuuTab) -> Unit
) {
    // Custom responsive navbar matching active glowing states
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent)
            .windowInsetsPadding(WindowInsets.navigationBars) // Edge-to-Edge System navigation bar spacing check
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .testTag("app_bottom_bar")
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C1B1F)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavBarItem(
                    selected = currentTab == YashuuTab.HOME,
                    onClick = { onTabSelected(YashuuTab.HOME) },
                    iconSelected = Icons.Rounded.Home,
                    iconUnselected = Icons.Rounded.Home,
                    label = "Home",
                    color = Color(0xFFFF4081),
                    tag = "tab_home"
                )

                NavBarItem(
                    selected = currentTab == YashuuTab.FEED,
                    onClick = { onTabSelected(YashuuTab.FEED) },
                    iconSelected = Icons.Rounded.PlayCircle,
                    iconUnselected = Icons.Rounded.PlayCircle,
                    label = "Feed",
                    color = Color(0xFF03DAC6),
                    tag = "tab_feed"
                )

                NavBarItem(
                    selected = currentTab == YashuuTab.UPLOAD,
                    onClick = { onTabSelected(YashuuTab.UPLOAD) },
                    iconSelected = Icons.Rounded.AddCircle,
                    iconUnselected = Icons.Rounded.AddCircle,
                    label = "Upload",
                    color = Color(0xFFFFBD59),
                    tag = "tab_upload"
                )

                NavBarItem(
                    selected = currentTab == YashuuTab.PROFILE,
                    onClick = { onTabSelected(YashuuTab.PROFILE) },
                    iconSelected = Icons.Rounded.AccountCircle,
                    iconUnselected = Icons.Rounded.AccountCircle,
                    label = "Profile",
                    color = Color(0xFF2196F3),
                    tag = "tab_profile"
                )
            }
        }
    }
}

@Composable
fun RowScope.NavBarItem(
    selected: Boolean,
    onClick: () -> Unit,
    iconSelected: androidx.compose.ui.graphics.vector.ImageVector,
    iconUnselected: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    tag: String
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clickable { onClick() }
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Pill background overlay
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) color.copy(alpha = 0.15f) else Color.Transparent)
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (selected) iconSelected else iconUnselected,
                    contentDescription = label,
                    tint = if (selected) color else Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontSize = 10.sp,
                color = if (selected) Color.White else Color.Gray,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun YashuuHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(56.dp)
            .background(Color(0xFF121212))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "YashuuBro",
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFD0BCFF),
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
            modifier = Modifier.testTag("app_title_header")
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = { /* Search Action */ },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            IconButton(
                onClick = { /* Notifications Action */ },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Notifications",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}
