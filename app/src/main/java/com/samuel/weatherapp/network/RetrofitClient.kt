package com.samuel.weatherapp.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    // by lazy - dont build this until someone uses it; then reuse the same one
    val weatherApiService: WeatherApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AppConstants.WEATHER_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> KOTLIN
            .build() // Finish setup
            .create(WeatherApiService::class.java) // make the real menu
    }

    val feedbackApiService: FeedbackApiService by lazy {
        Retrofit.Builder()
            .baseUrl(AppConstants.FEEDBACK_BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> KOTLIN
            .build() // Finish setup
            .create(FeedbackApiService::class.java) // make the real menu
    }
}