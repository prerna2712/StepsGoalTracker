package com.stepsgoaltracker.data.remote.model

import com.google.gson.annotations.SerializedName

data class FitbitTokenResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String,
    @SerializedName("expires_in")
    val expiresIn: Long,
    @SerializedName("token_type")
    val tokenType: String,
    @SerializedName("user_id")
    val userId: String
)

data class FitbitUserProfile(
    val user: User
) {
    data class User(
        @SerializedName("encodedId")
        val encodedId: String,
        @SerializedName("displayName")
        val displayName: String,
        val avatar: String?
    )
}

data class FitbitActivityResponse(
    val summary: Summary
) {
    data class Summary(
        val steps: Int,
        val distances: List<Distance>?,
        val caloriesOut: Int?
    )
    
    data class Distance(
        val activity: String,
        val distance: Double
    )
}
