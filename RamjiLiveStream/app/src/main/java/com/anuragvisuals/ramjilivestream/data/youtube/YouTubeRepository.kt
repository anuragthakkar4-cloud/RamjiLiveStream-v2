package com.anuragvisuals.ramjilivestream.data.youtube

import com.anuragvisuals.ramjilivestream.data.model.LiveAnalyticsData
import com.anuragvisuals.ramjilivestream.data.model.YouTubeUserProfile
import com.google.android.gms.auth.api.signin.GoogleSignInAccount

class YouTubeRepository(
    private val authManager: YouTubeAuthManager,
    private val apiService: YouTubeApiService = YouTubeApiService.create()
) {
    suspend fun fetchUserProfile(account: GoogleSignInAccount): YouTubeUserProfile {
        val fallback = YouTubeUserProfile(
            accountEmail = account.email.orEmpty(),
            channelTitle = account.displayName ?: "YouTube Creator",
            avatarUrl = account.photoUrl?.toString(),
            isSignedIn = true
        )
        val token = authManager.getAccessToken(account) ?: return fallback
        return try {
            val response = apiService.getMyChannel("Bearer $token")
            val channel = response.items?.firstOrNull()?.snippet
            fallback.copy(
                channelTitle = channel?.title ?: fallback.channelTitle,
                avatarUrl = channel?.thumbnails?.mediumThumb?.url
                    ?: channel?.thumbnails?.defaultThumb?.url
                    ?: fallback.avatarUrl
            )
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun fetchLiveAnalytics(
        account: GoogleSignInAccount,
        accumulatedWatchHours: Double
    ): LiveAnalyticsData {
        val token = authManager.getAccessToken(account)
            ?: return LiveAnalyticsData(
                watchHours = accumulatedWatchHours,
                errorHint = "Re-sign in to refresh YouTube token"
            )

        return try {
            val broadcasts = apiService.getActiveBroadcasts("Bearer $token")
            val active = broadcasts.items?.firstOrNull()
                ?: return LiveAnalyticsData(
                    watchHours = accumulatedWatchHours,
                    errorHint = "Waiting for active YouTube broadcast..."
                )

            val broadcastId = active.id ?: return LiveAnalyticsData(watchHours = accumulatedWatchHours)
            val details = apiService.getLiveVideoDetails("Bearer $token", videoId = broadcastId)
            val video = details.items?.firstOrNull()

            val viewers = video?.liveStreamingDetails?.concurrentViewers?.toLongOrNull() ?: 0L
            val likes = video?.statistics?.likeCount?.toLongOrNull() ?: 0L

            LiveAnalyticsData(
                concurrentViewers = viewers,
                totalLikes = likes,
                watchHours = accumulatedWatchHours,
                broadcastTitle = active.snippet?.title.orEmpty(),
                activeBroadcastId = broadcastId,
                lastUpdatedEpochMs = System.currentTimeMillis(),
                errorHint = null
            )
        } catch (e: Exception) {
            LiveAnalyticsData(
                watchHours = accumulatedWatchHours,
                errorHint = "Analytics sync paused: ${e.localizedMessage ?: "Check network"}"
            )
        }
    }
}
