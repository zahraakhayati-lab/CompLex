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
    var competitionQuestions by mutableStateOf<List<CompetitionQuestionDto>>(emptyList())
        private set

    fun fetchAllData() {
        viewModelScope.launch {
            isLoading = true
            try {
                val userResponse = RetrofitInstance.service.getMe()
                currentUser = userResponse.user

                val pathResponse = RetrofitInstance.service.getLearningPath()
                learningPath = pathResponse

                if (pathResponse.isNotEmpty()) {
                    val firstPath = pathResponse.first()
                    if (firstPath.words.isNotEmpty()) {
                        dailyWord = firstPath.words.random()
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

    fun fetchCompetitionQuestions() {
        viewModelScope.launch {
            try {
                competitionQuestions = RetrofitInstance.service.getCompetitionQuestions()
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching competition questions: ${e.message}")
            }
        }
    }

    fun submitCompetitionResult(score: Int, xpEarned: Int) {
        val userId = currentUser?.id ?: return
        viewModelScope.launch {
            try {
                val request = SubmitCompetitionRequest(userId, score, xpEarned)
                RetrofitInstance.service.submitCompetitionResult(request)
                fetchAllData()
            } catch (e: Exception) {
                Log.e(TAG, "Error submitting result: ${e.message}")
            }
        }
    }
}