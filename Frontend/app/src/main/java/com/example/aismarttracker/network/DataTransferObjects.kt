// File: java/com/example/aismarttracker/network/DataTransferObjects.kt

package com.example.aismarttracker.network

import com.google.gson.annotations.SerializedName

data class SignUpRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class SignUpResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("email")
    val email: String
)

data class LoginRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("password")
    val password: String
)

data class LoginResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("email")
    val email: String,
    @SerializedName("name")
    val name: String?,
    @SerializedName("age")
    val age: Int?,
    @SerializedName("preferences")
    val preferences: String?,
    @SerializedName("points")
    val points: Int = 0
)

data class PasswordResetRequest(
    @SerializedName("email")
    val email: String,
    @SerializedName("new_password")
    val new_password: String
)

data class PasswordResetResponse(
    @SerializedName("message")
    val message: String
)


// --- PROFILE ---
data class ProfileUpdateRequest(
    @SerializedName("name")
    val name: String?,
    @SerializedName("age")
    val age: Int?,
    @SerializedName("preferences")
    val preferences: String?
)

data class ProfileResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("email")
    val email: String,
    @SerializedName("name")
    val name: String?,
    @SerializedName("age")
    val age: Int?,
    @SerializedName("preferences")
    val preferences: String?,
    @SerializedName("points")
    val points: Int = 0
)




data class HabitCreateRequest(
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("goal")
    val goal: String,
    @SerializedName("frequency")
    val frequency: String,
    @SerializedName("start_date")
    val startDate: String,
    @SerializedName("end_date")
    val endDate: String,
    @SerializedName("reminder_settings")
    val reminderSettings: String?,
    @SerializedName("category")
    val category: String?,
    // --- ADD THESE FIELDS ---
    @SerializedName("intensity")
    val intensity: String?,
    @SerializedName("unit")
    val unit: String?
)

data class HabitResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("user_id")
    val userId: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("goal")
    val goal: String,
    @SerializedName("frequency")
    val frequency: String,
    @SerializedName("start_date")
    val startDate: String,
    @SerializedName("end_date")
    val endDate: String,
    @SerializedName("reminder_settings")
    val reminderSettings: String?,
    @SerializedName("category")
    val category: String?,
    // --- ADD THESE FIELDS ---
    @SerializedName("intensity")
    val intensity: String?,
    @SerializedName("unit")
    val unit: String?
)

data class HabitUpdateRequest(
    @SerializedName("name")
    val name: String?,
    @SerializedName("goal")
    val goal: String?,
    @SerializedName("frequency")
    val frequency: String?,
    @SerializedName("start_date")
    val startDate: String?,
    @SerializedName("end_date")
    val endDate: String?,
    @SerializedName("reminder_settings")
    val reminderSettings: String?,
    @SerializedName("category")
    val category: String?,
    // --- ADD THESE FIELDS ---
    @SerializedName("intensity")
    val intensity: String?,
    @SerializedName("unit")
    val unit: String?
)

data class HabitLogCreateRequest(
    @SerializedName("log_date")
    val logDate: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("notes")
    val notes: String? = null
)

data class HabitLogResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("habit_id")
    val habitId: Int,
    @SerializedName("log_date")
    val logDate: String,
    @SerializedName("status")
    val status: String,
    @SerializedName("notes")
    val notes: String?
)


data class BadgeResponse(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String,
    @SerializedName("description")
    val description: String
)

data class UserBadgeResponse(
    @SerializedName("earned_at")
    val earnedAt: String,
    @SerializedName("badge")
    val badge: BadgeResponse
)

data class CreateLogResponse(
    @SerializedName("log")
    val log: HabitLogResponse,
    @SerializedName("new_badges")
    val newBadges: List<BadgeResponse>
)

data class RecommendationResponse(
    @SerializedName("name")
    val name: String,
    @SerializedName("goal")
    val goal: String,
    @SerializedName("category")
    val category: String
)
data class IntensitySuggestionResponse(
    @SerializedName("suggestion")
    val suggestion: String?
)