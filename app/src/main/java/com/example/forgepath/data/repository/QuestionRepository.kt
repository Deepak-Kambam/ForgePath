package com.example.forgepath.data.repository

import com.example.forgepath.config.AppConstants
import com.example.forgepath.data.model.*
import com.example.forgepath.data.remote.GeminiApiService
import com.example.forgepath.data.remote.GeminiContent
import com.example.forgepath.data.remote.GeminiPart
import com.example.forgepath.data.remote.GeminiRequest
import com.example.forgepath.data.remote.GenerationConfig
import android.util.Log
import org.json.JSONArray
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

/**
 * Question repository for JEEPath.
 * All questions are generated dynamically via Gemini AI to match
 * JEE Main/Advanced exam patterns from previous year papers.
 */
object QuestionRepository {

    private val TAG = "QuestionRepo"

    private val api: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AppConstants.AI.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }

    // ── Local Question Bank (Fallback) ──────────────────────────────────

    fun getQuestionsForChapter(
        chapterId: String,
        difficulty: DifficultyLevel? = null,
        questionType: QuestionType? = null,
        limit: Int = 50
    ): List<Question> {
        // Always empty — forces AI generation as primary source
        return emptyList()
    }

    fun getQuestionsForChapters(
        chapterIds: List<String>,
        difficulty: DifficultyLevel? = null,
        limit: Int = 50
    ): List<Question> {
        return emptyList()
    }

    fun getQuestionsForSubject(
        subjectId: String,
        difficulty: DifficultyLevel? = null,
        limit: Int = 50
    ): List<Question> {
        return emptyList()
    }

    /**
     * Generate professional JEE-level questions using Gemini.
     * Trained on JEE Main & Advanced patterns from 2015-2025.
     */
    suspend fun generateAIQuestions(
        chapterId: String,
        subjectId: String,
        chapterName: String,
        difficulty: DifficultyLevel,
        questionCount: Int,
        questionTypes: List<QuestionType> = listOf(QuestionType.MCQ, QuestionType.NUMERICAL),
        examStyle: String = "jee"
    ): List<Question> {
        return try {
            val prompt = buildJEEPrompt(chapterName, subjectId, difficulty, questionCount, questionTypes)
            Log.d(TAG, "Generating $questionCount JEE questions for $chapterName [$difficulty]")

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = listOf(GeminiPart(text = prompt)))
                ),
                generationConfig = GenerationConfig(
                    temperature = AppConstants.AI.TEMPERATURE,
                    topP = AppConstants.AI.TOP_P,
                    topK = AppConstants.AI.TOP_K,
                    maxOutputTokens = AppConstants.AI.MAX_OUTPUT_TOKENS,
                    responseMimeType = "application/json"
                )
            )

            val response = api.generateContent(
                apiKey = com.example.forgepath.BuildConfig.GEMINI_API_KEY,
                body = request
            )

            if (!response.isSuccessful) {
                val errorBody = response.errorBody()?.string()
                Log.e(TAG, "API failed: $errorBody")
                throw Exception("AI Service unavailable: ${response.code()} $errorBody")
            }

            val generatedText = response.body()
                ?.candidates?.firstOrNull()
                ?.content?.parts?.firstOrNull()
                ?.text

            if (generatedText.isNullOrBlank()) {
                Log.e(TAG, "Empty response from Gemini")
                throw java.lang.Exception("AI returned an empty response. Please try again.")
            }

                val cleanJson = generatedText
                    .replace("```json", "")
                    .replace("```", "")
                    .trim()

                parseAIResponse(cleanJson, chapterId, subjectId)
            } catch (e: Exception) {
                Log.e(TAG, "Generation failed: ${e.message}", e)
                throw e
            }
    }

    // ── Search ──────────────────────────────────────────────────────────

    fun searchQuestions(query: String, subjectId: String? = null): List<Question> {
        return emptyList()
    }

    fun getBookmarkedQuestions(bookmarkIds: List<String>): List<Question> {
        return emptyList()
    }

    // ── Professional JEE Prompt Engineering ─────────────────────────────

    private fun buildJEEPrompt(
        chapterName: String,
        subjectId: String,
        difficulty: DifficultyLevel,
        count: Int,
        types: List<QuestionType>
    ): String {
        val subjectName = when (subjectId) {
            "physics" -> "Physics"
            "chemistry" -> "Chemistry"
            "mathematics" -> "Mathematics"
            else -> "Science"
        }

        val mcqCount = (count * 0.7).toInt().coerceAtLeast(1)
        val numCount = count - mcqCount

        return """
            You are a senior JEE exam paper setter with 15 years of experience at NTA (National Testing Agency).
            You have deep expertise in setting questions that match the exact pattern, difficulty, and style
            of JEE Main and JEE Advanced papers from 2015 to 2025.

            TASK: Generate exactly $count questions for the following:

            SUBJECT: $subjectName
            CHAPTER: $chapterName
            DIFFICULTY: ${difficulty.displayName}
            
            QUESTION DISTRIBUTION:
            - MCQ (Single Correct): $mcqCount questions with exactly 4 options
            - Numerical Value Type: $numCount questions (answer is a decimal/integer value)

            STRICT REQUIREMENTS:
            1. Each question MUST match the style and rigor seen in actual JEE Main papers.
            2. For ${difficulty.displayName} difficulty:
               ${getDifficultyGuidelines(difficulty)}
            3. MCQ questions must have exactly 4 options labeled as full statements (not just A/B/C/D).
            4. Options must be plausible — include common student mistakes as distractors.
            5. Numerical answers must be precise to 2 decimal places where applicable.
            6. Each explanation must show the complete step-by-step solution including:
               - The concept/principle used
               - The formula applied
               - Full mathematical working
               - Final answer derivation
            7. Marking scheme: MCQ = +4 correct / -1 wrong. Numerical = +4 correct / 0 wrong.
            8. Questions should test conceptual understanding and application, NOT rote memorization.
            9. Include the specific formula or theorem used for each question.
            10. Do NOT repeat question patterns within the same set.

            OUTPUT FORMAT: Return ONLY a valid JSON array. No markdown, no code blocks, no commentary.

            JSON SCHEMA (follow exactly):
            [
              {
                "type": "MCQ",
                "difficulty": "${difficulty.displayName}",
                "question": "The complete question text with all data...",
                "options": ["Option text 1", "Option text 2", "Option text 3", "Option text 4"],
                "correct_index": 0,
                "explanation": "Step-by-step solution...",
                "formula_used": "Relevant formula or theorem",
                "marks": 4,
                "negative_marks": 1
              },
              {
                "type": "NUMERICAL",
                "difficulty": "${difficulty.displayName}",
                "question": "The complete question text...",
                "correct_answer": "12.50",
                "explanation": "Step-by-step solution...",
                "formula_used": "Relevant formula or theorem",
                "marks": 4,
                "negative_marks": 0
              }
            ]
        """.trimIndent()
    }

    private fun getDifficultyGuidelines(difficulty: DifficultyLevel): String {
        return when (difficulty) {
            DifficultyLevel.EASY -> """
                - Direct application of formulas and basic concepts
                - Single-step or two-step problem solving
                - Similar to JEE Main easy-tier questions
                - Tests fundamental understanding of definitions and laws
            """.trimIndent()
            DifficultyLevel.MEDIUM -> """
                - Multi-step problem solving requiring 2-3 concepts
                - Moderate computation and conceptual reasoning
                - Typical JEE Main mid-tier to high-tier difficulty
                - May involve combining formulas from the same chapter
                - Questions similar to frequently asked PYQs (Previous Year Questions)
            """.trimIndent()
            DifficultyLevel.HARD -> """
                - Complex multi-concept problems requiring deep understanding
                - JEE Advanced level difficulty with tricky applications
                - May require combining concepts from related chapters
                - Non-obvious approaches and lateral thinking required
                - Problems that test mastery beyond textbook examples
                - Similar to JEE Advanced Paper 1/Paper 2 difficulty tier
            """.trimIndent()
        }
    }

    // ── Response Parser ─────────────────────────────────────────────────

    private fun parseAIResponse(jsonString: String, chapterId: String, subjectId: String): List<Question> {
        return try {
            val jsonArray = JSONArray(jsonString)
            val questions = mutableListOf<Question>()

            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                val typeStr = obj.optString("type", "MCQ").uppercase().replace(" ", "_")
                val type = try {
                    QuestionType.valueOf(typeStr)
                } catch (e: Exception) {
                    QuestionType.MCQ
                }

                val options = mutableListOf<String>()
                obj.optJSONArray("options")?.let { arr ->
                    for (j in 0 until arr.length()) options.add(arr.getString(j))
                }

                val diffStr = obj.optString("difficulty", "Medium")
                val difficulty = when (diffStr.lowercase()) {
                    "easy" -> DifficultyLevel.EASY
                    "hard" -> DifficultyLevel.HARD
                    else -> DifficultyLevel.MEDIUM
                }

                questions.add(
                    Question(
                        id = UUID.randomUUID().toString(),
                        chapterId = chapterId,
                        subjectId = subjectId,
                        type = type,
                        difficulty = difficulty,
                        text = obj.optString("question", ""),
                        options = options.ifEmpty { emptyList() },
                        correctOptionIndex = if (obj.has("correct_index")) obj.getInt("correct_index") else null,
                        correctAnswer = obj.optString("correct_answer", "").ifEmpty {
                             obj.optString("ideal_answer", "").ifEmpty { null }
                        },
                        explanation = obj.optString("explanation", ""),
                        formulaUsed = obj.optString("formula_used", "").ifEmpty { null },
                        marks = obj.optInt("marks", 4),
                        negativeMarks = obj.optDouble("negative_marks", 0.0)
                    )
                )
            }
            Log.d(TAG, "Successfully parsed ${questions.size} questions")
            questions
        } catch (e: Exception) {
            Log.e(TAG, "Parse error: ${e.message}", e)
            throw java.lang.Exception("Failed to decode AI response. The model may have returned an invalid format.")
        }
    }
}
