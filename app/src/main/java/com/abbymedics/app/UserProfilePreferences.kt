package com.abbymedics.app

import android.content.Context

internal data class UserProfile(
    val hasLocalProfile: Boolean = false,
    val email: String = "",
    val phoneNumber: String = "",
    val allergies: String = "",
    val allergyDetails: String = "",
    val healthConditions: String = "",
    val otherHealthCondition: String = "",
    val healthNotes: String = "",

    val gender: String = "Female",
    val age: Int = 0,
    val heightVal: Float = 0f,
    val heightUnit: String = "cm", // "cm" or "inch"
    val weightVal: Float = 0f,
    val weightUnit: String = "kg", // "kg" or "lbs"
    val profilePhotoUri: String = "",
    val selectedAvatar: String = "👩"
) {
    val bmi: Float
        get() {
            val heightInMeters = if (heightUnit == "cm") heightVal / 100f else heightVal * 0.0254f
            val weightInKg = if (weightUnit == "kg") weightVal else weightVal * 0.453592f
            return if (heightInMeters > 0f) weightInKg / (heightInMeters * heightInMeters) else 0f
        }

    val bmiCategory: String
        get() = when {
            bmi <= 0f -> "Unknown"
            bmi < 18.5f -> "Underweight"
            bmi < 25f -> "Normal weight"
            bmi < 30f -> "Overweight"
            else -> "Obese"
        }
}

internal object UserProfilePreferences {
    private const val PREFS_NAME = "abby_medics_user_profile"

    fun load(context: Context): UserProfile {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val hasLocalProfile = prefs.getBoolean("has_local_profile", prefs.getBoolean("is_registered", false))
        prefs.edit().putBoolean("has_local_profile", hasLocalProfile).remove("is_registered").remove("pin").apply()
        val rawGender = prefs.getString("gender", "Female") ?: "Female"
        val sanitizedGender = if (rawGender == "Male") "Male" else "Female"
        return UserProfile(
            hasLocalProfile = hasLocalProfile,
            email = prefs.getString("email", "") ?: "",
            phoneNumber = prefs.getString("phone_number", "") ?: "",
            allergies = prefs.getString("health_allergies", "") ?: "",
            allergyDetails = prefs.getString("health_allergy_details", "") ?: "",
            healthConditions = prefs.getString("health_conditions", "") ?: "",
            otherHealthCondition = prefs.getString("health_other_condition", "") ?: "",
            healthNotes = prefs.getString("health_notes", "") ?: "",

            gender = sanitizedGender,
            age = prefs.getInt("age", 0),
            heightVal = prefs.getFloat("height_val", 0f),
            heightUnit = prefs.getString("height_unit", "cm") ?: "cm",
            weightVal = prefs.getFloat("weight_val", 0f),
            weightUnit = prefs.getString("weight_unit", "kg") ?: "kg",
            profilePhotoUri = prefs.getString("profile_photo_uri", "") ?: "",
            selectedAvatar = prefs.getString("selected_avatar", "👩") ?: "👩"
        )
    }

    fun save(context: Context, profile: UserProfile) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean("has_local_profile", profile.hasLocalProfile)
            .putString("email", profile.email)
            .putString("phone_number", profile.phoneNumber)
            .putString("health_allergies", profile.allergies)
            .putString("health_allergy_details", profile.allergyDetails)
            .putString("health_conditions", profile.healthConditions)
            .putString("health_other_condition", profile.otherHealthCondition)
            .putString("health_notes", profile.healthNotes)

            .putString("gender", profile.gender)
            .putInt("age", profile.age)
            .putFloat("height_val", profile.heightVal)
            .putString("height_unit", profile.heightUnit)
            .putFloat("weight_val", profile.weightVal)
            .putString("weight_unit", profile.weightUnit)
            .putString("profile_photo_uri", profile.profilePhotoUri)
            .putString("selected_avatar", profile.selectedAvatar)
            .remove("is_registered")
            .remove("pin")
            .apply()
    }
}

internal object LegacyAuthenticationCleanup {
    fun clear(context: Context) {
        context.applicationContext
            .getSharedPreferences("abby_medics_stg_auth_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
