package com.example.complex.ui

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.complex.data.remote.*
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val TAG = "BackendDebug"

    var currentUser by mutableStateOf<LoginUser?>(null)
    var isLoading by mutableStateOf(false)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var learningPath by mutableStateOf<List<LearningPathDto>>(emptyList())
        private set
    var dailyWord by mutableStateOf<LearningWordDto?>(null)
        private set
    var recentReading by mutableStateOf<LearningStepDto?>(null)
        private set

    fun fetchAllData() {
        viewModelScope.launch {
            isLoading = true
            try {
                val userResponse = RetrofitInstance.service.getMe()
                currentUser = userResponse.user
                Log.d(TAG, "getMe Response: XP=${currentUser?.xp}, Lives=${currentUser?.lives}, Avatar=${currentUser?.avatar}")

                val pathResponse = RetrofitInstance.service.getLearningPath()
                learningPath = pathResponse

                if (pathResponse.isNotEmpty()) {
                    val firstPath = pathResponse.first()
                    // ✅ اگر کلمه‌ای وجود داشت، رندوم انتخاب کن
                    if (firstPath.words.isNotEmpty()) {
                        dailyWord = firstPath.words.random()
                        Log.d(TAG, "Daily Word loaded: ${dailyWord?.englishWord}")
                    } else {
                        // ✅ اگر دیتابیس خالی بود، یک کلمه پیش‌فرض بده تا UI خالی نماند
                        Log.e(TAG, "No words found in the first learning path! Using fallback.")
                        dailyWord = LearningWordDto(
                            _id = "fallback",
                            englishWord = "Algorithm",
                            definition = "A process or set of rules to be followed in calculations."
                        )
                    }
                    val completedCount = currentUser?.completedSteps?.size ?: 0
                    recentReading = firstPath.steps.getOrNull(completedCount) ?: firstPath.steps.firstOrNull()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in fetchAllData: ${e.message}")
                errorMessage = "Failed to load data: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun completeStep(stepId: String, xpReward: Int) {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            try {
                val request = CompleteStepRequest(userId, stepId, xpReward, true)
                RetrofitInstance.service.completeLearningStep(request)
                fetchAllData()
            } catch (e: Exception) {
                Log.e(TAG, "Error in completeStep: ${e.message}")
            }
        }
    }

    fun loseHeart() {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            try {
                val request = LoseHeartRequest(userId)
                RetrofitInstance.service.loseHeart(request)
                fetchAllData()
            } catch (e: Exception) {
                Log.e(TAG, "Error in loseHeart: ${e.message}")
            }
        }
    }

    fun updateAvatar(avatarString: String) {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            try {
                val request = UpdateAvatarRequest(userId, avatarString)
                val response = RetrofitInstance.service.updateAvatar(request)
                currentUser = currentUser?.copy(avatar = response.user.avatar)
                Log.d(TAG, "Avatar updated successfully to: ${response.user.avatar}")
            } catch (e: Exception) {
                Log.e(TAG, "Error updating avatar: ${e.message}")
            }
        }
    }

    fun updateName(newName: String) {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            try {
                val request = UpdateNameRequest(userId, newName)
                val response = RetrofitInstance.service.updateName(request)
                currentUser = currentUser?.copy(name = response.user.name)
                Log.d(TAG, "Name updated successfully to: ${response.user.name}")
            } catch (e: Exception) {
                Log.e(TAG, "Error updating name: ${e.message}")
            }
        }
    }

    fun updateProfile(userType: String? = null, englishLevel: String? = null, interests: List<String>? = null) {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            try {
                val request = UpdateProfileRequest(userId, userType, englishLevel, interests)
                RetrofitInstance.service.updateProfile(request)
                fetchAllData()
            } catch (e: Exception) {
                Log.e(TAG, "Error updating profile: ${e.message}")
            }
        }
    }
}