package com.example.forgepath.data.repository

import android.util.Log
import com.example.forgepath.data.model.ForgeMission
import com.example.forgepath.data.model.Question
import com.example.forgepath.data.model.QuestionType
import com.example.forgepath.data.remote.GeminiApiService
import com.example.forgepath.data.remote.GeminiContent
import com.example.forgepath.data.remote.GeminiPart
import com.example.forgepath.data.remote.GeminiRequest
import com.example.forgepath.data.remote.GenerationConfig
import com.example.forgepath.data.remote.InlineData
import org.json.JSONArray
import org.json.JSONObject
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.UUID

// ── Prompt Builder ─────────────────────────────────────────────────────────

object ForgePrompts {
    fun getQuestionPrompt(scannedText: String): String = """
        ACT AS AN ACADEMIC ASSESSMENT ENGINE.

        CRITICAL: USE ONLY THE CONTENT PROVIDED BELOW. NO EXTERNAL KNOWLEDGE.

        SCANNED CONTENT:
        $scannedText

        TASK: Generate exactly 13 questions distributed as:
        - 6 MCQs: 2 Easy, 2 Medium, 2 Hard. (1 correct answer, 3 distractors).
        - 4 Short Answer Questions: Conceptual testing, 2-4 lines answer.
        - 3 Long Answer Questions: Structured, 10-15 lines answer.

        OUTPUT FORMAT: Strict JSON Array ONLY.
        Do NOT include markdown, code blocks, or any text outside the JSON array.

        SCHEMA (follow exactly):
        [
          {
            "type": "MCQ",
            "difficulty": "Easy",
            "question": "...",
            "options": ["A", "B", "C", "D"],
            "correct_index": 0,
            "explanation": "..."
          },
          {
            "type": "SHORT",
            "difficulty": "Medium",
            "question": "...",
            "ideal_answer": "..."
          },
          {
            "type": "LONG",
            "difficulty": "Hard",
            "question": "...",
            "ideal_answer": "...",
            "structure": ["Point 1", "Point 2", "Point 3"]
          }
        ]
    """.trimIndent()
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
        content: String?,
        imageBase64: String?,
        topic: String,
        difficulty: Int,
        count: Int
    ): ForgeMission {
        return try {
            val prompt = ForgePrompts.getQuestionPrompt(content ?: "Analyze the provided image.")
            Log.d("ForgeRepo", "=== Starting Gemini API call ===")
            
            val parts = mutableListOf<GeminiPart>()
            parts.add(GeminiPart(text = prompt))
            
            imageBase64?.let {
                parts.add(GeminiPart(inlineData = InlineData(mimeType = "image/jpeg", data = it)))
            }

            val request = GeminiRequest(
                contents = listOf(
                    GeminiContent(parts = parts)
                ),
                generationConfig = GenerationConfig(
                    temperature = 0.1,
                    topP = 0.95,
                    topK = 40,
                    maxOutputTokens = 4096
                )
            )

            val response = api.generateContent(apiKey = API_KEY, body = request)
            Log.d("ForgeRepo", "HTTP response code: ${response.code()}")

            if (!response.isSuccessful) {
                val errBody = response.errorBody()?.string() ?: "No error body"
                Log.e("ForgeRepo", "API failed: $errBody")
                return errorMission("HTTP ${response.code()}: $errBody")
            }

            val geminiResponse = response.body()
            Log.d("ForgeRepo", "Response body received: ${geminiResponse != null}")

            geminiResponse?.error?.let { err ->
                Log.e("ForgeRepo", "Gemini error in body: ${err.code} ${err.message}")
                return errorMission("Gemini Error ${err.code}: ${err.message}")
            }

            val generatedText = geminiResponse
                ?.candidates?.firstOrNull()
                ?.content?.parts?.firstOrNull()
                ?.text

            Log.d("ForgeRepo", "Generated text length: ${generatedText?.length}")

            if (generatedText.isNullOrBlank()) {
                return errorMission("Gemini returned empty content. Candidates: ${geminiResponse?.candidates?.size}")
            }

            val cleanJson = generatedText
                .replace(Regex("```json\\s*"), "")
                .replace(Regex("```\\s*"), "")
                .trim()

            Log.d("ForgeRepo", "Clean JSON preview: ${cleanJson.take(100)}")

            val questions = parseGeminiResponse(cleanJson)
            Log.d("ForgeRepo", "Parsed ${questions.size} questions successfully")

            ForgeMission(
                id = UUID.randomUUID().toString(),
                topic = topic,
                difficulty = difficulty,
                questions = questions
            )
        } catch (e: Exception) {
            Log.e("ForgeRepo", "Exception: ${e::class.simpleName}: ${e.message}", e)
            errorMission("${e::class.simpleName}: ${e.message}")
        }
    }

    // ── JSON Parser ────────────────────────────────────────────────────────

    private fun parseGeminiResponse(jsonString: String): List<Question> {
        val jsonArray = JSONArray(jsonString)
        val questions = mutableListOf<Question>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val typeStr = obj.optString("type", "MCQ").uppercase()
            val type = try {
                QuestionType.valueOf(typeStr)
            } catch (e: Exception) {
                QuestionType.MCQ
            }

            val options = mutableListOf<String>()
            obj.optJSONArray("options")?.let { arr ->
                for (j in 0 until arr.length()) options.add(arr.getString(j))
            }

            val structure = mutableListOf<String>()
            obj.optJSONArray("structure")?.let { arr ->
                for (j in 0 until arr.length()) structure.add(arr.getString(j))
            }

            questions.add(
                Question(
                    id = UUID.randomUUID().toString(),
                    type = type,
                    difficulty = obj.optString("difficulty", "Medium"),
                    text = obj.optString("question", "Unknown Question"),
                    options = options.ifEmpty { null },
                    correctIndex = if (obj.has("correct_index")) obj.getInt("correct_index") else null,
                    idealAnswer = obj.optString("ideal_answer", "").ifEmpty {
                        obj.optString("explanation", "").ifEmpty { null }
                    },
                    structure = structure.ifEmpty { null },
                    explanation = obj.optString("explanation", "").ifEmpty { null }
                )
            )
        }
        return questions
    }

    // ── Error Fallback ─────────────────────────────────────────────────────

    private fun errorMission(msg: String): ForgeMission {
        return ForgeMission(
            id = "error",
            topic = "API Error",
            difficulty = 1,
            questions = listOf(
                Question(
                    id = "e1",
                    type = QuestionType.MCQ,
                    difficulty = "N/A",
                    text = "⚠ Gemini API Error:\n\n$msg",
                    options = listOf("Retry", "Check API key", "Check internet", "Go back"),
                    correctIndex = 0,
                    explanation = msg
                )
            )
        )
    }
}
