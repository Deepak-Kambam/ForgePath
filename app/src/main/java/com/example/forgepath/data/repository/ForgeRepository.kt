package com.example.forgepath.data.repository

import android.util.Log
import com.example.forgepath.data.model.*
import com.example.forgepath.data.remote.*
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

// ── Prompt Builder (Academic Exam Engine) ───────────────────────────────────

object JEEPrompts {
    fun getQuestionPrompt(subject: String, chapter: String, difficulty: Int, count: Int): String {
        val difficultyStr = when(difficulty) {
            0 -> "Easy"
            1 -> "Medium"
            else -> "Hard"
        }
        
        return """
        ACT AS A SENIOR JEE PAPER SETTER with expertise in JEE Main and JEE Advanced question patterns.

        SUBJECT: $subject
        CHAPTER: $chapter
        LEVEL: $difficultyStr
        COUNT: $count questions

        TASK: Generate exactly $count questions in a mix of types:
        - MCQ (Multiple Choice Questions with 4 options)
        - NUMERICAL (Precise numerical value answers)

        CRITICAL: 
        1. All questions must match JEE Main/Advanced exam patterns for $subject: $chapter.
        2. Format MUST BE a strict JSON Array ONLY.
        3. No markdown, no code blocks, no preamble.

        SCHEMA:
        [
          {
            "id": "UUID",
            "type": "MCQ",
            "difficulty": "$difficultyStr",
            "text": "...",
            "options": ["A", "B", "C", "D"],
            "correctIndex": 0,
            "explanation": "..."
          },
          {
            "id": "UUID",
            "type": "NUMERICAL",
            "difficulty": "$difficultyStr",
            "text": "...",
            "numericalAnswer": 42.5,
            "explanation": "..."
          },
          {
            "id": "UUID",
            "type": "SHORT",
            "difficulty": "Medium",
            "text": "...",
            "idealAnswer": "..."
          }
        ]
        """.trimIndent()
    }
}

// ── Repository ─────────────────────────────────────────────────────────────

class ForgeRepository {

    private val API_KEY = "AIzaSyAmqTKwa8S7H-cdstpeum7rx4HNkf2deyM"
    private val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val api: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun generateMission(
        subject: String,
        chapter: String,
        difficulty: Int,
        count: Int
    ): ForgeMission {
        return try {
            val prompt = JEEPrompts.getQuestionPrompt(subject, chapter, difficulty, count)
            Log.d("JEEPathRepo", "=== Generating $subject Questions ===")
            
            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = prompt)))
                ),
                generationConfig = GenerationConfig(
                    temperature = 0.2, // Slightly higher for variety in questions
                    topP = 0.95,
                    topK = 40,
                    maxOutputTokens = 4096
                )
            )

            val response = api.generateContent(apiKey = API_KEY, body = request)

            if (!response.isSuccessful) {
                val errBody = response.errorBody()?.string() ?: "No error body"
                return errorMission("HTTP ${response.code()}: $errBody")
            }

            val geminiResponse = response.body()
            val generatedText = geminiResponse
                ?.candidates?.firstOrNull()
                ?.content?.parts?.firstOrNull()
                ?.text

            if (generatedText.isNullOrBlank()) {
                return errorMission("Empty response from AI engine")
            }

            val cleanJson = generatedText
                .replace(Regex("```json\\s*"), "")
                .replace(Regex("```\\s*"), "")
                .trim()

            val questions = parseGeminiResponse(cleanJson, subject, chapter)

            ForgeMission(
                id = UUID.randomUUID().toString(),
                topic = chapter,
                difficulty = difficulty,
                questions = questions
            )
        } catch (e: Exception) {
            Log.e("JEEPathRepo", "Exception: ${e.message}", e)
            errorMission("${e::class.simpleName}: ${e.message}")
        }
    }

    private fun parseGeminiResponse(jsonString: String, subject: String, chapter: String): List<Question> {
        val jsonArray = org.json.JSONArray(jsonString)
        val questions = mutableListOf<Question>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val typeStr = obj.optString("type", "MCQ").uppercase()
            val type = try { QuestionType.valueOf(typeStr) } catch (e: Exception) { QuestionType.MCQ }

            val options = mutableListOf<String>()
            obj.optJSONArray("options")?.let { arr ->
                for (j in 0 until arr.length()) options.add(arr.getString(j))
            }

            val structure = mutableListOf<String>()
            obj.optJSONArray("structure")?.let { arr ->
                for (j in 0 until arr.length()) structure.add(arr.getString(j))
            }

                val diffStr = obj.optString("difficulty", "Medium")
                val difficultyLevel = when (diffStr.lowercase()) {
                    "easy" -> DifficultyLevel.EASY
                    "hard" -> DifficultyLevel.HARD
                    else -> DifficultyLevel.MEDIUM
                }
                questions.add(
                    Question(
                        id = UUID.randomUUID().toString(),
                        type = type,
                        difficulty = difficultyLevel,
                        text = obj.optString("text", "Unknown Question"),
                        subjectId = subject.lowercase(),
                        chapterId = chapter,
                        options = options,
                        correctOptionIndex = if (obj.has("correctIndex")) obj.getInt("correctIndex") else null,
                        correctAnswer = obj.optString("idealAnswer", "").ifEmpty {
                            if (obj.has("numericalAnswer")) obj.getDouble("numericalAnswer").toString() else null
                        },
                        explanation = obj.optString("explanation", "")
                    )
                )
        }
        return questions
    }

    private fun errorMission(msg: String): ForgeMission {
        return ForgeMission(
            id = "error",
            topic = "API Error",
            difficulty = 1,
            questions = listOf(
                Question(
                    id = "e1",
                    type = QuestionType.MCQ,
                    difficulty = DifficultyLevel.EASY,
                    text = "⚠️ JEEPath API Error:\n\n$msg",
                    options = listOf("Go back", "Try again"),
                    correctOptionIndex = 0,
                    explanation = msg,
                    subjectId = "physics",
                    chapterId = "error_chapter"
                )
            )
        )
    }
}
