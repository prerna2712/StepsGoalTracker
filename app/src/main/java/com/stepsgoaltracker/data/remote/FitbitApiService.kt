package com.stepsgoaltracker.data.remote

import com.stepsgoaltracker.data.remote.model.FitbitActivityResponse
import com.stepsgoaltracker.data.remote.model.FitbitTokenResponse
import com.stepsgoaltracker.data.remote.model.FitbitUserProfile
import retrofit2.Response
import retrofit2.http.*

interface FitbitApiService {
    
    @POST("oauth2/token")
    @FormUrlEncoded
    suspend fun getAccessToken(
        @Field("client_id") clientId: String,
        @Field("code") code: String,
        @Field("grant_type") grantType: String = "authorization_code",
        @Field("redirect_uri") redirectUri: String
    ): Response<FitbitTokenResponse>
    
    @POST("oauth2/token")
    @FormUrlEncoded
    suspend fun refreshAccessToken(
        @Field("grant_type") grantType: String = "refresh_token",
        @Field("refresh_token") refreshToken: String,
        @Field("client_id") clientId: String
    ): Response<FitbitTokenResponse>
    
    @GET("1/user/-/profile.json")
    suspend fun getUserProfile(
        @Header("Authorization") authorization: String
    ): Response<FitbitUserProfile>
    
    @GET("1/user/-/activities/date/{date}.json")
    suspend fun getActivityForDate(
        @Header("Authorization") authorization: String,
        @Path("date") date: String
    ): Response<FitbitActivityResponse>
}
