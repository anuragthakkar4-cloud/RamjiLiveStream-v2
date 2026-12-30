package com.anuragvisuals.ramjilivestream.data.youtube

import com.anuragvisuals.ramjilivestream.data.model.ChannelsResponse
import com.anuragvisuals.ramjilivestream.data.model.LiveBroadcastsResponse
import com.anuragvisuals.ramjilivestream.data.model.VideosResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface YouTubeApiService {

    @GET("youtube/v3/channels")
    suspend fun getMyChannel(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "snippet",
        @Query("mine") mine: Boolean = true
    ): ChannelsResponse

    @GET("youtube/v3/liveBroadcasts")
    suspend fun getActiveBroadcasts(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "id,snippet,status",
        @Query("broadcastStatus") broadcastStatus: String = "active",
        @Query("broadcastType") broadcastType: String = "all"
    ): LiveBroadcastsResponse

    @GET("youtube/v3/videos")
    suspend fun getLiveVideoDetails(
        @Header("Authorization") bearerToken: String,
        @Query("part") part: String = "liveStreamingDetails,statistics",
        @Query("id") videoId: String
    ): VideosResponse

    companion object {
        private const val BASE_URL = "https://www.googleapis.com/"

        fun create(): YouTubeApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(YouTubeApiService::class.java)
        }
    }
}
