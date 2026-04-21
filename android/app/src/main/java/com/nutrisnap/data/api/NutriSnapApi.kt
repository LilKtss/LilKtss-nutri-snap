package com.nutrisnap.data.api

import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface NutriSnapApi {

    @FormUrlEncoded
    @POST("api/auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String,
    ): TokenResponse

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): UserDto

    @GET("api/users/me")
    suspend fun me(): UserDto

    @PATCH("api/users/me")
    suspend fun updateMe(@Body body: UserUpdate): UserDto

    @DELETE("api/users/me")
    suspend fun deleteMe()

    @GET("api/meals")
    suspend fun listMeals(@Query("date") date: String? = null): List<MealDto>

    @GET("api/meals/summary")
    suspend fun dailySummary(@Query("date") date: String? = null): DailySummaryDto

    @POST("api/meals")
    suspend fun createMeal(@Body body: MealCreate): MealDto

    @DELETE("api/meals/{id}")
    suspend fun deleteMeal(@Path("id") id: Int)

    @Multipart
    @POST("api/analyze/image")
    suspend fun analyzeImage(@Part file: MultipartBody.Part): AnalyzeResultDto
}
