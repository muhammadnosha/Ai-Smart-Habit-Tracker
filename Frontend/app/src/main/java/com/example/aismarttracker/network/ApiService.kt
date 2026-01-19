// File: java/com/example/aismarttracker/network/ApiService.kt

package com.example.aismarttracker.network

import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/signup")
    suspend fun signUp(@Body signUpRequest: SignUpRequest): Response<SignUpResponse>

    @POST("auth/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<LoginResponse>

    @PUT("auth/reset-password")
    suspend fun resetPassword(@Body request: PasswordResetRequest): Response<PasswordResetResponse>

    @GET("profile/{user_id}")
    suspend fun getProfile(@Path("user_id") userId: Int): Response<ProfileResponse>

    @PUT("profile/{user_id}")
    suspend fun updateProfile(
        @Path("user_id") userId: Int,
        @Body profileUpdateRequest: ProfileUpdateRequest
    ): Response<ProfileResponse>

    @GET("profile/{user_id}/badges")
    suspend fun getUserBadges(@Path("user_id") userId: Int): Response<List<UserBadgeResponse>>

    @POST("habits/")
    suspend fun createHabit(@Body habitCreateRequest: HabitCreateRequest): Response<HabitResponse>

    @GET("habits/user/{user_id}")
    suspend fun getUserHabits(@Path("user_id") userId: Int): Response<List<HabitResponse>>

    @PUT("habits/{habit_id}")
    suspend fun updateHabit(
        @Path("habit_id") habitId: Int,
        @Body habitUpdateRequest: HabitUpdateRequest
    ): Response<HabitResponse>

    @DELETE("habits/{habit_id}")
    suspend fun deleteHabit(@Path("habit_id") habitId: Int): Response<Unit>

    @GET("habits/{habit_id}/logs")
    suspend fun getHabitLogs(@Path("habit_id") habitId: Int): Response<List<HabitLogResponse>>

    @POST("habits/{habit_id}/logs")
    suspend fun createHabitLog(
        @Path("habit_id") habitId: Int,
        @Body logCreateRequest: HabitLogCreateRequest
    ): Response<CreateLogResponse>

    @GET("recommendations/{user_id}")
    suspend fun getRecommendations(@Path("user_id") userId: Int): Response<List<RecommendationResponse>>
    @GET("habits/{habit_id}/suggested_intensity")
    suspend fun getSuggestedIntensity(@Path("habit_id") habitId: Int): Response<IntensitySuggestionResponse>
}