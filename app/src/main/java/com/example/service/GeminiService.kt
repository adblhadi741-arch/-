package com.example.service

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

data class Part(val text: String? = null)

data class Content(val parts: List<Part>)

data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

data class Candidate(val content: Content)

data class GenerateContentResponse(val candidates: List<Candidate>?)

interface GeminiApi {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

class GeminiService {
    private val api: GeminiApi

    init {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://generativelanguage.googleapis.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        api = retrofit.create(GeminiApi::class.java)
    }

    suspend fun generateArabicScript(topic: String, style: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            throw IllegalStateException("API_KEY_MISSING")
        }

        val prompt = """
            اكتب نصاً إبداعياً ملائماً باللغة العربية الفصحى ليلقيه راوي (شخصية افتراضية ثنائية الأبعاد).
            الموضوع: $topic
            الأسلوب: $style
            الشروط:
            1. يجب أن يكون النص جذاباً، سلساً في النطق الصوتي، وخالياً من الرموز المعقدة.
            2. لا تزيد عدد الكلمات عن 80 كلمة ليكون ملائماً ومختصراً.
            3. لا تضع أي ردود جانبية أو مقدمات بالإنجليزية. أعطني النص العربي المكتوب مباشرة لإلقائه.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = "أنت صانع محتوى متميز ومحترف بالحديث باللغة العربية الفصحى بأسلوب نقي وجذاب.")))
        )

        val response = api.generateContent(apiKey, request)
        val textResult = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
        return textResult?.trim() ?: throw Exception("استجابة فارغة من خوادم الذكاء الاصطناعي")
    }
}
