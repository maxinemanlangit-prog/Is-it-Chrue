package com.example.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "is_it_chrue_settings"
)

class SettingsDataStore(
    private val dataStore: DataStore<Preferences>
) {
    constructor(context: Context) : this(context.applicationContext.appSettingsDataStore)

    private object Keys {
        val LANGUAGE = stringPreferencesKey("selected_language")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val GEMINI_API_KEY = stringPreferencesKey("gemini_api_key")
        val GEMINI_GROUNDING_ENABLED = booleanPreferencesKey("gemini_grounding_enabled")
        val PROFILE_DISPLAY_NAME = stringPreferencesKey("profile_display_name")
        val PROFILE_PHOTO_URI = stringPreferencesKey("profile_photo_uri")
        val PROFILE_EMAIL = stringPreferencesKey("profile_email")
    }

    val selectedLanguage: Flow<AppLanguage> = dataStore.data.map { prefs ->
        AppLanguage.fromCode(prefs[Keys.LANGUAGE])
    }

    val onboardingCompleted: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val geminiApiKey: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.GEMINI_API_KEY].orEmpty()
    }

    // Default OFF: Google Search grounding is not available on Gemini 3.5 Flash-Lite Free Tier.
    val geminiGroundingEnabled: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.GEMINI_GROUNDING_ENABLED] ?: false
    }

    val profileDisplayName: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.PROFILE_DISPLAY_NAME].orEmpty().trim()
    }

    val profilePhotoUri: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.PROFILE_PHOTO_URI].orEmpty().trim()
    }

    val profileEmail: Flow<String> = dataStore.data.map { prefs ->
        prefs[Keys.PROFILE_EMAIL].orEmpty().trim()
    }

    suspend fun setLanguage(language: AppLanguage) {
        dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setGeminiApiKey(apiKey: String) {
        dataStore.edit { prefs ->
            val trimmed = apiKey.trim()
            if (trimmed.isBlank()) prefs.remove(Keys.GEMINI_API_KEY) else prefs[Keys.GEMINI_API_KEY] = trimmed
        }
    }

    suspend fun setGeminiGroundingEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[Keys.GEMINI_GROUNDING_ENABLED] = enabled }
    }

    suspend fun setProfileDisplayName(displayName: String) {
        val normalized = displayName.trim()
        dataStore.edit { prefs ->
            if (normalized.isBlank()) {
                prefs.remove(Keys.PROFILE_DISPLAY_NAME)
            } else {
                prefs[Keys.PROFILE_DISPLAY_NAME] = normalized
            }
        }
    }

    suspend fun setProfilePhotoUri(photoUri: String) {
        val normalized = photoUri.trim()
        dataStore.edit { prefs ->
            if (normalized.isBlank()) {
                prefs.remove(Keys.PROFILE_PHOTO_URI)
            } else {
                prefs[Keys.PROFILE_PHOTO_URI] = normalized
            }
        }
    }

    suspend fun setProfileEmail(email: String) {
        val normalized = email.trim()
        dataStore.edit { prefs ->
            if (normalized.isBlank()) {
                prefs.remove(Keys.PROFILE_EMAIL)
            } else {
                prefs[Keys.PROFILE_EMAIL] = normalized
            }
        }
    }
}
