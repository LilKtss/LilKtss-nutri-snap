package com.nutrisnap.data.api

import kotlinx.serialization.Serializable

@Serializable
data class TokenResponse(
    val access_token: String,
    val token_type: String = "bearer",
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val name: String? = null,
    val age: Int? = null,
    val weight_kg: Double? = null,
    val height_cm: Double? = null,
)

@Serializable
data class UserDto(
    val id: Int,
    val email: String,
    val name: String? = null,
    val age: Int? = null,
    val weight_kg: Double? = null,
    val height_cm: Double? = null,
    val goal_calories: Int? = null,
    val goal_protein_g: Double? = null,
    val goal_carbs_g: Double? = null,
    val goal_fat_g: Double? = null,
    val created_at: String,
)

@Serializable
data class UserUpdate(
    val name: String? = null,
    val age: Int? = null,
    val weight_kg: Double? = null,
    val height_cm: Double? = null,
    val goal_calories: Int? = null,
    val goal_protein_g: Double? = null,
    val goal_carbs_g: Double? = null,
    val goal_fat_g: Double? = null,
)

@Serializable
data class MealItemDto(
    val id: Int? = null,
    val food_name: String,
    val grams: Double = 0.0,
    val calories: Double = 0.0,
    val protein_g: Double = 0.0,
    val carbs_g: Double = 0.0,
    val fat_g: Double = 0.0,
)

@Serializable
data class MealDto(
    val id: Int,
    val name: String,
    val meal_type: String,
    val consumed_on: String,
    val calories: Double,
    val protein_g: Double,
    val carbs_g: Double,
    val fat_g: Double,
    val notes: String? = null,
    val created_at: String,
    val items: List<MealItemDto> = emptyList(),
)

@Serializable
data class MealCreate(
    val name: String,
    val meal_type: String = "other",
    val consumed_on: String? = null,
    val notes: String? = null,
    val items: List<MealItemDto> = emptyList(),
)

@Serializable
data class DailySummaryDto(
    val consumed_on: String,
    val calories: Double,
    val protein_g: Double,
    val carbs_g: Double,
    val fat_g: Double,
    val meal_count: Int,
    val goal_calories: Int? = null,
    val goal_protein_g: Double? = null,
    val goal_carbs_g: Double? = null,
    val goal_fat_g: Double? = null,
)

@Serializable
data class AnalyzeItemDto(
    val food_name: String,
    val grams: Double,
    val calories: Double,
    val protein_g: Double,
    val carbs_g: Double,
    val fat_g: Double,
    val confidence: Double,
)

@Serializable
data class AnalyzeResultDto(
    val items: List<AnalyzeItemDto>,
    val total_calories: Double,
    val total_protein_g: Double,
    val total_carbs_g: Double,
    val total_fat_g: Double,
    val note: String,
)
