package com.example.rewear.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ApiClient(private val sessionManager: SessionManager) {

    @Volatile
    private var cachedBaseUrl: String? = null

    @Volatile
    private var cachedApi: ReWearApi? = null

    fun api(): ReWearApi {
        val currentUrl = sessionManager.baseUrl
        val existing = cachedApi
        if (existing != null && cachedBaseUrl == currentUrl) {
            return existing
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        val client = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                sessionManager.token?.let { token ->
                    builder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(builder.build())
            }
            .addInterceptor(logging)
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl(currentUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        val created = retrofit.create(ReWearApi::class.java)
        cachedBaseUrl = currentUrl
        cachedApi = created
        return created
    }

    companion object {
        fun <T> extractError(response: Response<T>, fallback: String): String {
            return try {
                val raw = response.errorBody()?.string()
                if (!raw.isNullOrBlank()) {
                    JSONObject(raw).optString("error").ifBlank { fallback }
                } else {
                    fallback
                }
            } catch (_: Exception) {
                fallback
            }
        }
    }
}
