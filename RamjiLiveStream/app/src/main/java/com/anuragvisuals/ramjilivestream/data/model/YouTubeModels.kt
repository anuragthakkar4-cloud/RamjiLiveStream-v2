package com.anuragvisuals.ramjilivestream.data.model

import com.google.gson.annotations.SerializedName

data class YouTubeUserProfile(
    val accountEmail: String = "",
    val channelTitle: String = "",
    val avatarUrl: String? = null,
    val isSignedIn: Boolean = false
)

data class LiveAnalyticsData(
    val concurrentViewers: Long = 0L,
    val totalLikes: Long = 0L,
    val watchHours: Double = 0.0,
    val broadcastTitle: String = "",
    val activeBroadcastId: String? = null,
    val lastUpdatedEpochMs: Long = 0L,
    val errorHint: String? = null
)

// --- Retrofit DTOs for YouTube Data API v3 ---

data class ChannelsResponse(
    @SerializedName("items") val items: List<ChannelItem>? = null
)

data class ChannelItem(
    @SerializedName("id") val id: String? = null,
    @SerializedName("snippet") val snippet: ChannelSnippet? = null
)

data class ChannelSnippet(
    @SerializedName("title") val title: String? = null,
    @SerializedName("thumbnails") val thumbnails: ThumbnailSet? = null
)

data class ThumbnailSet(
    @SerializedName("default") val defaultThumb: ThumbnailItem? = null,
    @SerializedName("medium") val mediumThumb: ThumbnailItem? = null
)

data class ThumbnailItem(
    @SerializedName("url") val url: String? = null
)

data class LiveBroadcastsResponse(
    @SerializedName("items") val items: List<LiveBroadcastItem>? = null
)

data class LiveBroadcastItem(
    @SerializedName("id") val id: String? = null,
    @SerializedName("snippet") val snippet: BroadcastSnippet? = null
)

data class BroadcastSnippet(
    @SerializedName("title") val title: String? = null,
    @SerializedName("actualStartTime") val actualStartTime: String? = null
)

data class VideosResponse(
    @SerializedName("items") val items: List<VideoItem>? = null
)

data class VideoItem(
    @SerializedName("id") val id: String? = null,
    @SerializedName("statistics") val statistics: VideoStatistics? = null,
    @SerializedName("liveStreamingDetails") val liveStreamingDetails: LiveStreamingDetails? = null
)

data class VideoStatistics(
    @SerializedName("likeCount") val likeCount: String? = null,
    @SerializedName("viewCount") val viewCount: String? = null
)

data class LiveStreamingDetails(
    @SerializedName("concurrentViewers") val concurrentViewers: String? = null,
    @SerializedName("actualStartTime") val actualStartTime: String? = null
)
