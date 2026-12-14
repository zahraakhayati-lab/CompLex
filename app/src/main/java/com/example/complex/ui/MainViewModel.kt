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
    var isCompetitionLoading by mutableStateOf(false)
        private set

    fun fetchAllData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                currentUser = RetrofitInstance.service.getMe().user
            } catch (e: Exception) {
                Log.e(TAG, "Error loading user: ${e.message}", e)
                errorMessage = "Failed to load profile: ${e.message}"
            }

            try {
                learningPath = RetrofitInstance.service.getLearningPath()
                val firstPath = learningPath.firstOrNull()
                dailyWord = firstPath?.words?.randomOrNull()
                if (dailyWord == null) {
                    dailyWord = try {
                        RetrofitInstance.service.getHomeWord()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error loading daily word: ${e.message}", e)
                        null
                    }
                }
                val completed = currentUser?.completedSteps.orEmpty()
                recentReading = firstPath?.steps?.firstOrNull { it._id !in completed }
                    ?: firstPath?.steps?.lastOrNull()
            } catch (e: Exception) {
                Log.e(TAG, "Error loading learning path: ${e.message}", e)
                if (errorMessage == null) errorMessage = "Failed to load learning content: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    fun completeStep(stepId: String, xpReward: Int) {
        val userId = currentUser?.id
        if (userId.isNullOrBlank()) {
            errorMessage = "Your profile is not loaded. Please sign in again."
            Log.e(TAG, "Cannot award learning XP: current user id is missing")
            return
        }
        viewModelScope.launch {
            try {
                Log.d(TAG, "Completing step=$stepId reward=$xpReward user=$userId")
                val request = CompleteStepRequest(userId, stepId, xpReward, true)
                val response = RetrofitInstance.service.completeLearningStep(request)
                currentUser = currentUser?.copy(
                    xp = response.xp,
                    level = response.level,
                    lives = response.lives,
                    completedSteps = response.completedSteps
                )
                Log.d(TAG, "Learning XP saved. Server total XP=${response.xp}")
            } catch (e: Exception) {
                Log.e(TAG, "Error in completeStep: ${e.message}", e)
                errorMessage = "Could not save learning progress: ${e.message}"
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
                Log.e(TAG, "Error in loseHeart: ${e.message}", e)
            }
        }
    }

    fun updateAvatar(avatarString: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.service.updateAvatar(UpdateAvatarRequest(currentUser?.id.orEmpty(), avatarString))
                currentUser = response.user
            } catch (e: Exception) {
                Log.e(TAG, "Error updating avatar: ${e.message}", e)
                errorMessage = "Could not update avatar: ${e.message}"
            }
        }
    }

    fun updateName(newName: String) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.service.updateName(UpdateNameRequest(currentUser?.id.orEmpty(), newName))
                currentUser = response.user
            } catch (e: Exception) {
                Log.e(TAG, "Error updating name: ${e.message}", e)
                errorMessage = "Could not update name: ${e.message}"
            }
        }
    }

    fun updateProfile(userType: String? = null, englishLevel: String? = null, interests: List<String>? = null) {
        viewModelScope.launch {
            try {
                val response = RetrofitInstance.service.updateProfile(
                    UpdateProfileRequest(currentUser?.id.orEmpty(), userType, englishLevel, interests)
                )
                currentUser = response.user
            } catch (e: Exception) {
                Log.e(TAG, "Error updating profile: ${e.message}", e)
                errorMessage = "Could not update profile: ${e.message}"
            }
        }
    }

    fun fetchCompetitionQuestions() {
        viewModelScope.launch {
            isCompetitionLoading = true
            try {
                competitionQuestions = RetrofitInstance.service.getCompetitionQuestions()
                if (competitionQuestions.isEmpty()) {
                    errorMessage = "No competition questions are available yet."
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error fetching competition questions: ${e.message}", e)
                errorMessage = "Could not load competition questions: ${e.message}"
            } finally {
                isCompetitionLoading = false
            }
        }
    }

    fun submitCompetitionResult(score: Int, xpEarned: Int) {
        val userId = currentUser?.id
        if (userId.isNullOrBlank()) {
            errorMessage = "Your profile is not loaded. Please sign in again."
            Log.e(TAG, "Cannot award competition XP: current user id is missing")
            return
        }
        viewModelScope.launch {
            try {
                Log.d(TAG, "Submitting competition score=$score xp=$xpEarned user=$userId")
                val response = RetrofitInstance.service.submitCompetitionResult(
                    SubmitCompetitionRequest(userId, score, xpEarned)
                )
                currentUser = currentUser?.copy(
                    xp = response.totalXp,
                    level = response.level,
                    bestCompetitionScore = response.bestScore
                )
                Log.d(TAG, "Competition XP saved. Server total XP=${response.totalXp}")
            } catch (e: Exception) {
                Log.e(TAG, "Error submitting result: ${e.message}", e)
                errorMessage = "Could not submit competition result: ${e.message}"
            }
        }
    }
}
