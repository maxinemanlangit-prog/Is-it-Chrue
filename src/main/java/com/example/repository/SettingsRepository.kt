package com.example.repository

import com.example.model.AppLanguage
import com.example.settings.SettingsDataStore
import kotlinx.coroutines.flow.Flow

class SettingsRepository(
    private val settingsDataStore: SettingsDataStore
) {
    val selectedLanguage: Flow<AppLanguage> = settingsDataStore.selectedLanguage
    val onboardingCompleted: Flow<Boolean> = settingsDataStore.onboardingCompleted
    val geminiApiKey: Flow<String> = settingsDataStore.geminiApiKey
    val geminiGroundingEnabled: Flow<Boolean> = settingsDataStore.geminiGroundingEnabled
    val profileDisplayName: Flow<String> = settingsDataStore.profileDisplayName
    val profilePhotoUri: Flow<String> = settingsDataStore.profilePhotoUri
    val profileEmail: Flow<String> = settingsDataStore.profileEmail

    suspend fun setLanguage(language: AppLanguage) {
        settingsDataStore.setLanguage(language)
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        settingsDataStore.setOnboardingCompleted(completed)
    }

    suspend fun setGeminiApiKey(apiKey: String) {
        settingsDataStore.setGeminiApiKey(apiKey)
    }

    suspend fun setGeminiGroundingEnabled(enabled: Boolean) {
        settingsDataStore.setGeminiGroundingEnabled(enabled)
    }

    suspend fun setProfileDisplayName(displayName: String) {
        settingsDataStore.setProfileDisplayName(displayName)
    }

    suspend fun setProfilePhotoUri(photoUri: String) {
        settingsDataStore.setProfilePhotoUri(photoUri)
    }

    suspend fun setProfileEmail(email: String) {
        settingsDataStore.setProfileEmail(email)
    }
}
