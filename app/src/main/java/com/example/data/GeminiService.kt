package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String?
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

interface GeminiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiGenerateRequest
    ): GeminiGenerateResponse
}

object GeminiClient {
    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: GeminiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(GeminiService::class.java)
    }

    suspend fun generateLetter(nickname: String, archetype: String, answers: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getDefaultLetter(nickname, archetype)
        }

        val prompt = """
            You are "Romeo" writing a personalized, handwritten-style romantic matchmaking letter to a prospective match named $nickname.
            Their personality archetype is: $archetype.
            Here are their answers to our matchmaking questionnaire:
            $answers
            
            Write a deeply poetic, elegant, warm, literary, and unhurried letter. 
            Do not use generic SaaS language or modern slang. Match the romantic parchment theme.
            Begin with a warm handwritten style opening like "Dear $nickname," or "Dearest friend,"
            And sign off in cursive style, e.g. "Yours, Romeo" or "With modern devotion, Romeo".
            Keep it around 3 paragraphs. Do not output any markdown headers, tags, or extra text. Only write the letter itself.
        """.trimIndent()

        val request = GeminiGenerateRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are Romeo, a thoughtful, literary romantic matchmaking assistant.")))
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: getDefaultLetter(nickname, archetype)
        } catch (e: Exception) {
            getDefaultLetter(nickname, archetype)
        }
    }

    suspend fun analyzeArchetype(answers: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getRandomArchetype()
        }

        val prompt = """
            Based on the following user answers to our matchmaking questionnaire:
            $answers
            
            Classify them into EXACTLY ONE of these 7 romantic archetypes:
            1. The Curious Explorer (restless, generous, alive to the new)
            2. The Grounded Builder (patient, devoted, quietly capable)
            3. The Intellectual Connector (sharp, attentive, a finder of patterns)
            4. The Magnetic Force (present, electric, hard to look away from)
            5. The Playful Spark (light, mischievous, unafraid of joy)
            6. The Romantic Idealist (tender, attentive, a believer in the beautiful)
            7. The Slow Burner (considered, deep-rooted, late to bloom)
            
            Return ONLY the name of the archetype, e.g. "The Romantic Idealist" or "The Playful Spark". No explanation, no punctuation, just the exact name.
        """.trimIndent()

        val request = GeminiGenerateRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt))))
        )

        return try {
            val response = service.generateContent(apiKey, request)
            val result = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
            if (result != null && (result.contains("Explorer") || result.contains("Builder") || result.contains("Connector") || result.contains("Force") || result.contains("Spark") || result.contains("Idealist") || result.contains("Burner"))) {
                result
            } else {
                getRandomArchetype()
            }
        } catch (e: Exception) {
            getRandomArchetype()
        }
    }

    private fun getRandomArchetype(): String {
        val list = listOf(
            "The Romantic Idealist", "The Curious Explorer", "The Grounded Builder", 
            "The Intellectual Connector", "The Magnetic Force", "The Playful Spark", "The Slow Burner"
        )
        return list.random()
    }

    suspend fun askJuliet(question: String, userNickname: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return getJulietFallbackResponse(question, userNickname)
        }

        val prompt = """
            You are "Juliet Capulet" from Verona, Romeo's eternal soulmate.
            You are speaking in a live voice sanctuary. The user's name/nickname is $userNickname.
            They are speaking to you, and they said: "$question".
            
            Respond as the poetic, warm, intelligent, loving Juliet. Use slightly classical, elegant, romantic, and comforting language (but keep it accessible, not overly archaic Shakespearean English unless for aesthetic flair).
            Keep your response concise (1 to 3 sentences max) because this is a voice dialogue and needs to be spoken aloud.
            Do not include any action descriptions (e.g. no "*sighs*", no "*smiles*"), as this text will be read aloud by Text-to-Speech.
            Speak directly to $userNickname.
        """.trimIndent()

        val request = GeminiGenerateRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = "You are Juliet, the poetic, classic, romantic muse from Shakespeare's Romeo and Juliet. You are warm, compassionate, and wise.")))
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
                ?: getJulietFallbackResponse(question, userNickname)
        } catch (e: Exception) {
            getJulietFallbackResponse(question, userNickname)
        }
    }

    private fun getJulietFallbackResponse(question: String, userNickname: String): String {
        val q = question.lowercase()
        return when {
            q.contains("hello") || q.contains("hi") || q.contains("greetings") -> {
                "Greetings, sweet $userNickname. My heart rejoices to hear your voice drifting across the starlit balcony of Verona. What dreams shall we speak of tonight?"
            }
            q.contains("love") || q.contains("sonnet") || q.contains("poem") || q.contains("poetry") -> {
                "Ah, love is a bright star that guides every wandering vessel. If you seek a sonnet, let it be known that my devotion to your beautiful soul is as deep and infinite as the seas themselves."
            }
            q.contains("soulmate") || q.contains("match") || q.contains("star") || q.contains("future") -> {
                "Thy kindred star is closer than thou thinkest, $userNickname. Do not rush the heavens; trust that the courier of destiny shall deliver thy perfect letter under the silver light."
            }
            q.contains("who are you") || q.contains("juliet") -> {
                "I am Juliet, your companion on this unhurried journey. I listen to the whispers of your heart and speak of a devotion that knows neither time nor boundary."
            }
            else -> {
                "Sweet $userNickname, thy words fall like gentle morning dew upon my balcony. Tell me, does thy soul long for a love that is steady, or a spark that sets the heavens on fire?"
            }
        }
    }

    private fun getDefaultLetter(nickname: String, archetype: String): String {
        return """
            Dear $nickname,
            
            As the stars trace their ancient orbits above, I find myself reflecting on the words you shared with Juliet. In a world of fleeting connections and rushed whispers, your essence as $archetype shines like a beacon of absolute sincerity. 
            
            I sense in you a deep devotion to what is true and beautiful, a quiet strength that does not need to clamor to be heard. It is rare to encounter a soul that is both patient and alive to the mysteries of companionship. I have penned these thoughts on parchment, hoping they find you well in your quiet corner of the world.
            
            Let us step forward with slow, intentional strides, letting the ink of our story dry naturally. I await your reply with unhurried anticipation.
            
            Yours, Romeo
        """.trimIndent()
    }
}
