package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CommentEntity
import com.example.data.ProfileEntity
import com.example.data.VideoEntity
import com.example.data.YashuuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class YashuuTab {
    HOME, FEED, UPLOAD, PROFILE
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class YashuuViewModel(private val repository: YashuuRepository) : ViewModel() {

    // Current app navigation state
    private val _currentTab = MutableStateFlow(YashuuTab.HOME)
    val currentTab: StateFlow<YashuuTab> = _currentTab.asStateFlow()

    // Immersive feed currently active item index
    private val _currentFeedIndex = MutableStateFlow(0)
    val currentFeedIndex: StateFlow<Int> = _currentFeedIndex.asStateFlow()

    // Profile state flow (reactively linked to repository)
    val profile: StateFlow<ProfileEntity?> = repository.currentProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Videos state flow (reactively linked to repository)
    val videos: StateFlow<List<VideoEntity>> = repository.allVideos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current selected video ID for viewing comments
    private val _selectedVideoIdForComments = MutableStateFlow<Int?>(null)
    val selectedVideoIdForComments: StateFlow<Int?> = _selectedVideoIdForComments.asStateFlow()

    // Reactive comments flow for the active comments sheet
    val currentVideoComments: StateFlow<List<CommentEntity>> = _selectedVideoIdForComments
        .flatMapLatest { id ->
            if (id != null) {
                repository.getCommentsForVideo(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            repository.populateInitialDataIfEmpty()
        }
    }

    fun selectTab(tab: YashuuTab) {
        _currentTab.value = tab
    }

    fun selectFeedIndexAndJump(index: Int) {
        _currentFeedIndex.value = index
        _currentTab.value = YashuuTab.FEED
    }

    fun setFeedIndex(index: Int) {
        _currentFeedIndex.value = index
    }

    fun showCommentsForVideo(videoId: Int) {
        _selectedVideoIdForComments.value = videoId
    }

    fun closeComments() {
        _selectedVideoIdForComments.value = null
    }

    fun toggleLikeVideo(videoId: Int) {
        viewModelScope.launch {
            val list = videos.value
            val v = list.find { it.id == videoId } ?: return@launch
            val updated = v.copy(
                isLikedByMe = !v.isLikedByMe,
                likesCount = if (v.isLikedByMe) v.likesCount - 1 else v.likesCount + 1
            )
            repository.updateVideo(updated)
        }
    }

    fun incrementViews(videoId: Int) {
        viewModelScope.launch {
            val list = videos.value
            val v = list.find { it.id == videoId } ?: return@launch
            val updated = v.copy(viewsCount = v.viewsCount + 1)
            repository.updateVideo(updated)
        }
    }

    fun uploadVideo(title: String, caption: String, tags: String, template: String) {
        viewModelScope.launch {
            val creator = profile.value?.displayName ?: "Yashuu Bro"
            val avatarColor = profile.value?.avatarColor ?: 0xFF6200EE.toInt()
            
            val cleanTags = if (tags.startsWith("#")) tags else tags.split(",").joinToString(",") { "#${it.trim()}" }
            
            val newVideo = VideoEntity(
                title = title,
                caption = caption,
                tags = cleanTags,
                templateType = template,
                creatorName = creator,
                creatorAvatarColor = avatarColor,
                likesCount = 0,
                viewsCount = 1, // First view by creator!
                isLikedByMe = false
            )
            repository.insertVideo(newVideo)
            // Immediately jump back to video feed to see it uploaded
            _currentFeedIndex.value = 0
            _currentTab.value = YashuuTab.FEED
        }
    }

    fun submitComment(text: String) {
        val videoId = _selectedVideoIdForComments.value ?: return
        if (text.isBlank()) return
        viewModelScope.launch {
            val authorName = profile.value?.displayName ?: "Yashuu Bro"
            val comment = CommentEntity(
                videoId = videoId,
                author = authorName,
                text = text.trim()
            )
            repository.insertComment(comment)
        }
    }

    fun updateProfile(displayName: String, username: String, bio: String, website: String, avatarColor: Int) {
        viewModelScope.launch {
            val uProfile = ProfileEntity(
                id = 1,
                displayName = displayName,
                username = username,
                bio = bio,
                website = website,
                avatarColor = avatarColor
            )
            repository.saveProfile(uProfile)
        }
    }

    fun deleteVideo(videoId: Int) {
        viewModelScope.launch {
            repository.deleteVideo(videoId)
        }
    }
}
