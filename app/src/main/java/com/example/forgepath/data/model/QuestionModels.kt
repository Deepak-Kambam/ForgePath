package com.example.forgepath.data.model

enum class QuestionType {
    MCQ, SHORT, LONG
}

data class Question(
    val id: String,
    val type: QuestionType,
    val difficulty: String, // Easy, Medium, Hard
    val text: String,
    val options: List<String>? = null, // Only for MCQ
    val correctIndex: Int? = null, // Only for MCQ
    val idealAnswer: String? = null, // For SHORT/LONG
    val structure: List<String>? = null, // For LONG
    val explanation: String? = null
)

data class ForgeMission(
    val id: String,
    val topic: String,
    val difficulty: Int,
    val questions: List<Question>
)
