package com.nutrisnap.data

import com.nutrisnap.data.api.AnalyzeResultDto
import com.nutrisnap.data.api.DailySummaryDto
import com.nutrisnap.data.api.MealCreate
import com.nutrisnap.data.api.MealDto
import com.nutrisnap.data.api.NutriSnapApi
import com.nutrisnap.data.api.RegisterRequest
import com.nutrisnap.data.api.UserDto
import com.nutrisnap.data.api.UserUpdate
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

class Repository(
    private val api: NutriSnapApi,
    private val tokenStore: TokenStore,
) {
    val token: Flow<String?> = tokenStore.token

    suspend fun login(email: String, password: String) {
        val resp = api.login(email.trim().lowercase(), password)
        tokenStore.save(resp.access_token)
    }

    suspend fun register(email: String, password: String, name: String?) {
        api.register(
            RegisterRequest(email = email.trim().lowercase(), password = password, name = name)
        )
        login(email, password)
    }

    suspend fun logout() = tokenStore.clear()

    suspend fun me(): UserDto = api.me()

    suspend fun updateMe(body: UserUpdate): UserDto = api.updateMe(body)

    suspend fun deleteMe() {
        api.deleteMe()
        tokenStore.clear()
    }

    suspend fun listMeals(date: String?): List<MealDto> = api.listMeals(date)

    suspend fun dailySummary(date: String?): DailySummaryDto = api.dailySummary(date)

    suspend fun createMeal(body: MealCreate): MealDto = api.createMeal(body)

    suspend fun deleteMeal(id: Int) = api.deleteMeal(id)

    suspend fun analyzeImage(file: File, contentType: String = "image/jpeg"): AnalyzeResultDto {
        val part = MultipartBody.Part.createFormData(
            name = "file",
            filename = file.name,
            body = file.asRequestBody(contentType.toMediaTypeOrNull()),
        )
        return api.analyzeImage(part)
    }
}
