package com.samuel.weatherapp.network

import com.samuel.weatherapp.data.WeatherResponse
import retrofit2.Response // the envelope: status code + data
import retrofit2.http.GET // the sticky note
import retrofit2.http.Query // the sticky note

// interface = a menu. It lists WHAT we can ask for, not HOW.
// Retrofit writes the HOW for us.
interface WeatherApiService {
    // GET = "please give me data". The text is added after the base URL.
    @GET("date/2.5/weather")
    suspend fun getWeather(
        @Query("q") city: String,
        @Query("appid") apiKey: String,
        @Query("units") units: String
    ): Response<WeatherResponse>
}