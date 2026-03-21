package com.example.forgepath.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forgepath.data.model.ForgeMission
import com.example.forgepath.data.repository.ForgeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ForgeUiState {
    object Idle : ForgeUiState()
    object Generating : ForgeUiState()
    data class Success(val mission: ForgeMission) : ForgeUiState()
    data class Error(val message: String) : ForgeUiState()
}

class ForgeViewModel(private val repository: ForgeRepository = ForgeRepository()) : ViewModel() {
    
    private val _uiState = MutableStateFlow<ForgeUiState>(ForgeUiState.Idle)
    val uiState: StateFlow<ForgeUiState> = _uiState.asStateFlow()
    
    // Test Session State
    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()
    
    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()
    
    private val _answerHistory = MutableStateFlow<List<Boolean>>(emptyList())
    val answerHistory: StateFlow<List<Boolean>> = _answerHistory.asStateFlow()

    fun generateMission(content: String, imageBase64: String?, subject: String, difficulty: Int, count: Int) {
        viewModelScope.launch {
            _uiState.value = ForgeUiState.Generating
            try {
                // In JEEPath, 'content' represents the chapter name
                val mission = repository.generateMission(subject, content, difficulty, count)
                _uiState.value = ForgeUiState.Success(mission)
                // Reset session
                _score.value = 0
                _currentQuestionIndex.value = 0
                _answerHistory.value = emptyList()
            } catch (e: Exception) {
                _uiState.value = ForgeUiState.Error(e.message ?: "Unknown Error")
            }
        }
    }
    
    fun submitAnswer(isCorrect: Boolean, isLastQuestion: Boolean) {
        if (isCorrect) _score.value += 1
        _answerHistory.value = _answerHistory.value + isCorrect
        
        if (!isLastQuestion) {
            _currentQuestionIndex.value += 1
        }
    }
    
    fun skipQuestion() {
        _answerHistory.value = _answerHistory.value + false
        if (!isAtEnd()) {
            _currentQuestionIndex.value += 1
        }
    }
    
    fun previousQuestion() {
        if (_currentQuestionIndex.value > 0) {
            _currentQuestionIndex.value -= 1
            // Remove the last answer from history when going back
            if (_answerHistory.value.isNotEmpty()) {
                _answerHistory.value = _answerHistory.value.dropLast(1)
            }
        }
    }

    private fun isAtEnd(): Boolean {
        val st = _uiState.value
        return if (st is ForgeUiState.Success) {
            _currentQuestionIndex.value == st.mission.questions.size - 1
        } else false
    }

    fun getHistoryString(): String {
        return _answerHistory.value.joinToString(",") { if (it) "1" else "0" }
    }
}
