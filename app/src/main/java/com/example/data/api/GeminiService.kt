package com.example.data.api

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

// Moshi-compatible API data models for Gemini REST API
data class Part(val text: String)
data class Content(val parts: List<Part>)
data class GenerateContentRequest(val contents: List<Content>)

data class Candidate(val content: Content?)
data class GenerateContentResponse(val candidates: List<Candidate>?)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun generateTrainingPlan(
        athleteLevel: String,
        planType: String,
        historySummary: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Erro: API Key do Gemini não está configurada nos segredos do AI Studio. Configure GEMINI_API_KEY para habilitar o Coach IA!"
        }

        val prompt = """
            Você é o Coach IA do TrackFit Pro, um treinador de corrida e ciclismo profissional de elite altamente motivador e analítico, parecido com o do Strava.
            Gere um plano de treinos e conselhos personalizados baseados no perfil do atleta:
            - Nível do Atleta: $athleteLevel
            - Objetivo de Treino: $planType
            - Histórico Recente de Atividades: $historySummary
            
            Retorne uma resposta em formato Markdown bem estruturada, dividida em seções claras:
            1. 📊 Análise de Fadiga e Progresso Atual
            2. 🎯 Meta Semanal Proposta
            3. 🗓️ Cronograma Semanal Detalhado (Segunda a Domingo, alternando treino rápido, ritmado, longo e descanso)
            4. 🥗 Dicas Extras de Nutrição e Recuperação Ativa para o nível dele
            
            Mantenha o tom profissional, encorajador e direto ao ponto, usando emojis funcionais e termos que inspirem desempenho. Use português europeu/brasileiro de fácil compreensão.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(prompt))))
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Desculpe, o Coach IA não conseguiu formular uma resposta no momento. Tente novamente."
        } catch (e: Exception) {
            "Erro ao contatar o Coach IA: ${e.localizedMessage ?: e.message}. Certifique-se de que o dispositivo possui acesso à Internet e que a chave de API é válida."
        }
    }
}
