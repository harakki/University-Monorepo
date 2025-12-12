package com.example.uni_mdp

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import java.util.concurrent.TimeUnit

interface CbrApiService {
    // Use the JSON daily rates API (more reliable than XML)
    @GET("daily_json.js")
    suspend fun getDailyJsonRates(): CbrDailyJsonResponse
}

object CbrApiClient {
    // Use the JSON API endpoint which is more reliable
    private const val BASE_URL = "https://www.cbr-xml-daily.ru/"
    
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }
    
    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()
    
    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
    
    val service: CbrApiService = retrofit.create(CbrApiService::class.java)
}
