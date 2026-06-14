package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class YashuuRepository(private val database: YashuuDatabase) {
    private val videoDao = database.videoDao()
    private val commentDao = database.commentDao()
    private val profileDao = database.profileDao()

    val allVideos: Flow<List<VideoEntity>> = videoDao.getAllVideos()
    val currentProfile: Flow<ProfileEntity?> = profileDao.getProfile()

    fun getCommentsForVideo(videoId: Int): Flow<List<CommentEntity>> {
        return commentDao.getCommentsForVideo(videoId)
    }

    suspend fun insertVideo(video: VideoEntity) {
        videoDao.insertVideo(video)
    }

    suspend fun updateVideo(video: VideoEntity) {
        videoDao.updateVideo(video)
    }

    suspend fun deleteVideo(id: Int) {
        videoDao.deleteVideoById(id)
    }

    suspend fun insertComment(comment: CommentEntity) {
        commentDao.insertComment(comment)
    }

    suspend fun saveProfile(profile: ProfileEntity) {
        profileDao.saveProfile(profile)
    }

    suspend fun populateInitialDataIfEmpty() {
        val existingVideos = videoDao.getAllVideos().firstOrNull()
        if (existingVideos.isNullOrEmpty()) {
            // Seed Profile
            profileDao.saveProfile(ProfileEntity())

            // Seed Videos
            val initialVideos = listOf(
                VideoEntity(
                    id = 1,
                    title = "Futuristic UI in Jetpack Compose",
                    caption = "Coding up some gorgeous Material 3 custom layouts for YashuuBro. How is this neon vibes guys? 🚀📱",
                    tags = "#android,#jetpackcompose,#developer,#uiux",
                    templateType = "CYBERPUNK",
                    creatorName = "Yashuu Bro",
                    creatorAvatarColor = 0xFF6200EE.toInt(),
                    likesCount = 824,
                    viewsCount = 3892,
                    isLikedByMe = false
                ),
                VideoEntity(
                    id = 2,
                    title = "Cosmic Glow Canvas Loop",
                    caption = "Who said native Android canvas can't do smooth fluid simulations? Dynamic shader light loop! ✨🪐",
                    tags = "#creativecoding,#flow,#android,#interactive",
                    templateType = "COSMIC",
                    creatorName = "AstroVibe",
                    creatorAvatarColor = 0xFF03DAC6.toInt(),
                    likesCount = 1420,
                    viewsCount = 5910,
                    isLikedByMe = false
                ),
                VideoEntity(
                    id = 3,
                    title = "Retro Sunset Cyber Wave",
                    caption = "Lofi retro landscape rendered step-by-step using custom DrawScope lines. Headphone user warning 🎧🌅",
                    tags = "#synthwave,#retro,#digitalart,#music",
                    templateType = "RETRO",
                    creatorName = "NinjaCoder",
                    creatorAvatarColor = 0xFFCF6679.toInt(),
                    likesCount = 512,
                    viewsCount = 1588,
                    isLikedByMe = false
                ),
                VideoEntity(
                    id = 4,
                    title = "Neo Tokyo Neon Beats",
                    caption = "Late night workspace code sessions paired with pink-cyan breathing lights 🌸🌌",
                    tags = "#nightview,#workspacelife,#setup,#lofi",
                    templateType = "NEON",
                    creatorName = "TokyoLofi",
                    creatorAvatarColor = 0xFFFF4081.toInt(),
                    likesCount = 952,
                    viewsCount = 2814,
                    isLikedByMe = false
                ),
                VideoEntity(
                    id = 5,
                    title = "Deep Sound Wave Minimalist",
                    caption = "Pure minimal visual soundbars listening state. Double tap to check interaction rate!",
                    tags = "#ambient,#relaxation,#soundwave,#canvas",
                    templateType = "MINIMAL",
                    creatorName = "SoundScope",
                    creatorAvatarColor = 0xFF2196F3.toInt(),
                    likesCount = 310,
                    viewsCount = 745,
                    isLikedByMe = false
                )
            )

            for (video in initialVideos) {
                videoDao.insertVideo(video)
            }

            // Seed initial comments
            val initialComments = listOf(
                CommentEntity(videoId = 1, author = "AndroidDev_Guru", text = "This UI looks absolutely phenomenal! Which canvas function are you using?"),
                CommentEntity(videoId = 1, author = "Sneha_02", text = "Omg is that a custom background generator?! Masterclass"),
                CommentEntity(videoId = 1, author = "CodeMage", text = "Wow prompt-engineered? No way, that is skilled labor right there."),
                CommentEntity(videoId = 2, author = "StarGazer", text = "This visual is so relaxing. I left it on loop for 10 minutes."),
                CommentEntity(videoId = 2, author = "GlowCoder", text = "The orbit path is perfect. Excellent use of radial gradient."),
                CommentEntity(videoId = 3, author = "synthwave_dreamer", text = "1984 arcade vibes complete list!! 🔥"),
                CommentEntity(videoId = 4, author = "Kengo_T", text = "Tokyo looks stunning in cyan/magenta!"),
                CommentEntity(videoId = 5, author = "MaxMeditation", text = "Need an endless audio mode for this visual!")
            )

            for (comment in initialComments) {
                commentDao.insertComment(comment)
            }
        }
    }
}
