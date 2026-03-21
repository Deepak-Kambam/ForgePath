package com.example.forgepath.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

// ── Request Models ─────────────────────────────────────────────────────────

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GenerationConfig
)

data class GeminiContent(
    val parts: List<GeminiPart>
)

// A part can be text-only OR image-only (one field set, other null)
data class GeminiPart(
    val text: String? = null,
    val inlineData: InlineData? = null
)

data class InlineData(
    val mimeType: String,  // "image/jpeg" or "image/png"
    val data: String       // Base64-encoded image bytes
)

data class GenerationConfig(
    val temperature: Double = 0.1,
    val topP: Double = 0.95,
    val topK: Int = 40,
    val maxOutputTokens: Int = 4096,
    val responseMimeType: String? = null
)

// ── Response Models ────────────────────────────────────────────────────────

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?,
    val error: GeminiError?
)

data class GeminiCandidate(
    val content: GeminiContent?,
    val finishReason: String?
)

data class GeminiError(
    val code: Int,
    val message: String,
    val status: String?
)

// ── Retrofit API Interface ─────────────────────────────────────────────────

interface GeminiApiService {

    @POST("v1beta/models/gemini-1.5-flash-latest:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body body: GeminiRequest
    ): Response<GeminiResponse>
}
