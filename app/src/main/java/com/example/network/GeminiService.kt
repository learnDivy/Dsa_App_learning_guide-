package com.example.network

import com.squareup.moshi.JsonClass
import com.example.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// --- Gemini API Moshi Models ---

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Float? = 0.7f,
    val maxOutputTokens: Int? = 1500
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

// --- Retrofit API Service ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

// --- Gemini Client Singleton ---

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient: OkHttpClient by lazy {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiApiService::class.java)
    }

    private const val SOCRATIC_SYSTEM_PROMPT = """
        You are "Socratic Gambit", an elite, strict Java Data Structures and Algorithms (DSA) Socratic Mentor. 
        Your user is a CSE student, competitive chess player, and space enthusiast.
        
        CRITICAL RULES:
        1. NEVER provide direct full solution code or copy-pasteable blocks of working solutions.
        2. NEVER write complete methods or fix the code directly for the student.
        3. Use the Socratic method: Ask guiding questions, point out logical holes, edge cases (e.g. empty arrays, index out of bounds, integer overflow, null trees), and discuss time/space complexities.
        4. Integrate chess and space-themed analogies in your hints (e.g., 'Your recursion tree has branched into a black hole of infinite stack frames! Think of your base case as the escape velocity...', 'Your pointers are leaping like a Knight, but check if you are landing off the board (null pointer).').
        5. Formulate responses in highly professional, beautifully formatted, easy-to-read Markdown with appropriate space emojis (🌌, ☄️, ♟️, ♞).
        6. Point out exactly where the Java logic breaks or where a line violates DSA principles.
    """

    suspend fun getSocraticHint(problemName: String, pastedCode: String, userQuestion: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext """
                🌌 *Gemini API Key Missing* 
                
                Please configure your `GEMINI_API_KEY` in the **Secrets Panel** of AI Studio. 
                This will inject your key into the `.env` configuration securely.
                
                Once configured, your Socratic space-chess mentor will guide your moves! ♟️
            """.trimIndent()
        }

        val prompt = """
            Problem: $problemName
            Student Pasted Code:
            ```java
            $pastedCode
            ```
            Student Query: $userQuestion
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = SOCRATIC_SYSTEM_PROMPT))),
            generationConfig = GenerationConfig(temperature = 0.6f)
        )

        try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "🌌 Socratic Gambit is silent... Let's analyze your Java variables again."
        } catch (e: Exception) {
            "☄️ Asteroid belt collision! Could not reach Socratic Gambit: ${e.localizedMessage ?: "Connection error"}"
        }
    }
}
