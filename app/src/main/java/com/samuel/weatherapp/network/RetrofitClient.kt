package com.samuel.weatherapp.network

import android.content.Context
import okhttp3.Cache
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit

// Tries a request up to 3 times when the network fails
class RetryInterceptor(private val maxRetries: Int = 3): Interceptor{
    override fun intercept(chain: Interceptor.Chain): Response{
        var lastException: IOException? = null
        repeat(maxRetries){
            try {
                return chain.proceed(chain.request())
            } catch (e: IOException){
                lastException = e
            }
        }
        throw lastException ?: IOException("Request failed $maxRetries tries")
    }
}




object RetrofitClient {

    private lateinit var appContext: Context

    private lateinit var cache: Cache

    // Call once from mainactivity.oncreate()
    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun clearCache(){
        if (::cache.isInitialized){
            cache.evictAll()
        }
    }

    // by lazy - dont build this until someone uses it; then reuse the same one
    val weatherApiService: WeatherApiService by lazy {
        val cacheDir = File(appContext.cacheDir, "http_cache")
        cache = Cache(cacheDir, 5L * 1024 * 1024) // 5MB
        val okHttpClient = OkHttpClient.Builder()
            .cache(cache)
            .addNetworkInterceptor {
                chain -> chain.proceed(chain.request()).newBuilder()
                    .header("Cache-Control", "public, max-age=300")
                    .build()
            }
            .addInterceptor(RetryInterceptor(maxRetries = 3))
            .connectTimeout(30, TimeUnit.SECONDS) // max time to establish the TCP connection
            .readTimeout(30, TimeUnit.SECONDS)  // max time to wait for data after connected
            .build()


        Retrofit.Builder()
            .baseUrl(AppConstants.WEATHER_BASE_URL) //where the server is
            .client(okHttpClient)   // pass our custom OkHttp client to retrofit (was auto before)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> KOTLIN
            .build() // Finish setup
            .create(WeatherApiService::class.java) // make the real menu
    }

    val feedbackApiService: FeedbackApiService by lazy {
        // no cache here: a POSET answer should never be reused
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(RetryInterceptor(maxRetries = 3))
            .connectTimeout(30, TimeUnit.SECONDS) // max time to establish the TCP connection
            .readTimeout(30, TimeUnit.SECONDS)  // max time to wait for data after connected
            .build()

        Retrofit.Builder()
            .baseUrl(AppConstants.FEEDBACK_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create()) // JSON -> KOTLIN
            .build() // Finish setup
            .create(FeedbackApiService::class.java) // make the real menu
    }
}