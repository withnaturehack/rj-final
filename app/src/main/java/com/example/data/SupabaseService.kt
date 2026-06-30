package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Supabase Data Models ---

@JsonClass(generateAdapter = true)
data class SupabaseSignUpRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

@JsonClass(generateAdapter = true)
data class SupabaseSignInRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

@JsonClass(generateAdapter = true)
data class SupabaseUser(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String?
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponse(
    @Json(name = "access_token") val accessToken: String?,
    @Json(name = "user") val user: SupabaseUser?
)

@JsonClass(generateAdapter = true)
data class SupabaseProfile(
    @Json(name = "id") val id: String,
    @Json(name = "email") val email: String,
    @Json(name = "nickname") val nickname: String,
    @Json(name = "phase") val phase: String,
    @Json(name = "archetype") val archetype: String?,
    @Json(name = "social_handle") val socialHandle: String?,
    @Json(name = "photo_1") val photo1: String?,
    @Json(name = "photo_2") val photo2: String?,
    @Json(name = "photo_3") val photo3: String?,
    @Json(name = "answers") val answersJson: String?,
    @Json(name = "referral_code") val referralCode: String?
)

@JsonClass(generateAdapter = true)
data class SupabaseMatch(
    @Json(name = "match_id") val matchId: String,
    @Json(name = "user_a_id") val userAId: String,
    @Json(name = "user_b_id") val userBId: String,
    @Json(name = "user_a_name") val userAName: String,
    @Json(name = "user_b_name") val userBName: String,
    @Json(name = "user_a_archetype") val userAArchetype: String,
    @Json(name = "user_b_archetype") val userBArchetype: String,
    @Json(name = "status") val status: String,
    @Json(name = "user_a_response") val userAResponse: String?,
    @Json(name = "user_b_response") val userBResponse: String?,
    @Json(name = "response_note") val responseNote: String?,
    @Json(name = "letter_text") val letterText: String
)

@JsonClass(generateAdapter = true)
data class SupabaseMessage(
    @Json(name = "message_id") val messageId: String,
    @Json(name = "match_id") val matchId: String,
    @Json(name = "sender_id") val senderId: String,
    @Json(name = "text") val text: String,
    @Json(name = "timestamp") val timestamp: Long
)

// --- Retrofit Service ---

interface SupabaseService {

    // --- Authentication (GoTrue) ---
    @POST("auth/v1/signup")
    suspend fun signUp(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseSignUpRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(
        @Header("apikey") apiKey: String,
        @Body request: SupabaseSignInRequest
    ): Response<SupabaseAuthResponse>

    @POST("auth/v1/recover")
    suspend fun recoverPassword(
        @Header("apikey") apiKey: String,
        @Body request: Map<String, String>
    ): Response<ResponseBody>

    // --- Profiles (PostgREST) ---
    @GET("rest/v1/profiles")
    suspend fun getProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("id") idFilter: String // e.g. "eq.xxxx-xxxx"
    ): Response<List<SupabaseProfile>>

    @POST("rest/v1/profiles")
    @Headers("Prefer: resolution=merge-duplicates")
    suspend fun upsertProfile(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Body profile: SupabaseProfile
    ): Response<ResponseBody>

    // --- Matches (PostgREST) ---
    @GET("rest/v1/matches")
    suspend fun getMatches(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String
    ): Response<List<SupabaseMatch>>

    @POST("rest/v1/matches")
    @Headers("Prefer: resolution=merge-duplicates")
    suspend fun upsertMatch(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Body match: SupabaseMatch
    ): Response<ResponseBody>

    @PATCH("rest/v1/matches")
    suspend fun updateMatch(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("match_id") idFilter: String,
        @Body updates: Map<String, String?>
    ): Response<ResponseBody>

    // --- Messages (PostgREST) ---
    @GET("rest/v1/messages")
    suspend fun getMessages(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Query("match_id") matchIdFilter: String // e.g. "eq.xxxx-xxxx"
    ): Response<List<SupabaseMessage>>

    @POST("rest/v1/messages")
    suspend fun sendMessage(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authHeader: String,
        @Body message: SupabaseMessage
    ): Response<ResponseBody>
}

object RetrofitClient {
    private const val BASE_URL = "https://cfbomqmeweclipfwqgjs.supabase.co/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    val supabaseService: SupabaseService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(SupabaseService::class.java)
    }
}
