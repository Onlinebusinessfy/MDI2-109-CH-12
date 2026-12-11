package com.samuel.weatherapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ---- Class 1 imports ----
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// ---- Class 2 import ----
import android.util.Log
import android.widget.Button
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import com.samuel.weatherapp.network.AppConstants
import com.samuel.weatherapp.network.RetrofitClient

// Class 3
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import com.samuel.weatherapp.data.FeedbackRequest

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitClient.init(this)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    WeatherScreen()
                }
            }
        }
    }
}

@Composable
fun WeatherScreen() {
    var city by remember { mutableStateOf("") }
    var cityResult by remember { mutableStateOf("City: --") }
    var tempResult by remember { mutableStateOf("Temperature: --") }
    var descResult by remember { mutableStateOf("Description: --") }
    var windResult by remember { mutableStateOf("Wind Speed: --") }
    var humidityResult by remember { mutableStateOf("Humidity: --") }
    var isLoading by remember { mutableStateOf(false) }
    var rating by remember { mutableStateOf(3) }
    var comment by remember { mutableStateOf("") }
    var feedbackResult by remember { mutableStateOf("") }
    var currentCity by remember { mutableStateOf("") }
    var recentSearches by remember { mutableStateOf(listOf<String>())}
    var feedbackLoading by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextField(
            value = city,
            onValueChange = { city = it },
            label = { Text("Enter city name") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            enabled = !isLoading,
            onClick = {
                val trimmedCity = city.trim()
                if (trimmedCity.isEmpty()) {
                    Toast.makeText(context, "Please enter a city name", Toast.LENGTH_SHORT).show()
                } else {
                    isLoading = true
                    scope.launch {
                        try {
                            val response = withContext(Dispatchers.IO) {
                                RetrofitClient.weatherApiService.getWeather(
                                    city = trimmedCity,
                                    apiKey = AppConstants.API_KEY,
                                    units = AppConstants.UNITS
                                )
                            }
                            Log.d("WeatherApp", "Request URL: ${response.raw().request.url}")
                            Log.d("WeatherApp", "Response code: ${response.code()}")
                            if (response.isSuccessful) {
                                val weather = response.body()
                                if (weather != null) {
                                    cityResult = "City: ${weather.name}"
                                    tempResult = "Temperature: ${weather.main.temp}°C"
                                    descResult = "Description: ${weather.weather[0].description}"
                                    currentCity = trimmedCity
                                    // ASSIGNMENT 2 -- Steps 1, 2 go here
                                    // 1. windResult line   2. humidityResult line   (copy the tempResult line)
                                    windResult = "Wind: ${weather.wind.speed} m/s"
                                    humidityResult = "Humidity: ${weather.main.humidity}%"
                                    recentSearches = (listOf(weather.name) + recentSearches.filter { it != weather.name }).take(5)
                                }
                            } else {
                                when (response.code()) {
                                    401 -> Toast.makeText(
                                        context,
                                        "Invalid API key. Check AppConstants.kt.",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    404 -> Toast.makeText(
                                        context,
                                        "City not found. Check the name and try again.",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    429 -> Toast.makeText(
                                        context,
                                        "Too many searches. Wait a minute and try again.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    // ASSIGNMENT 2 -- Steps 3, 4 go here
                                    // 3. a 401 line   4. a 429 line   (copy the 404 line, keep them above else)
                                    // Invalid API key. Check AppConstants.kt. Too many searches. Wait a minute and try again
                                    else -> Toast.makeText(
                                        context,
                                        "Something went wrong (code ${response.code()}).",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        } catch (e: Exception) {
                            // ASSIGNMENT 2 -- Step 5 goes here
                            // 5. a Log.e line   (copy a Log.d line) update this toast line into a log e
                            Log.e("WeatherApp", "Network error: ${e.message}", e)
                            Toast.makeText(
                                context,
                                "Network error. Check your connection.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } finally {
                            isLoading = false
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text(if (isLoading) "Loading..." else "Get Weather")
        }
        Text(cityResult, fontSize = 20.sp, modifier = Modifier.padding(top = 24.dp))
        Text(tempResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        Text(descResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        Text(windResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        Text(humidityResult, fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))

        if (recentSearches.isNotEmpty()) {
            Text("Recent Searches", fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp))
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 4.dp)) {
                recentSearches.forEach {
                    recentCity ->
                    AssistChip(
                        onClick = { city = recentCity },
                        label = { Text(recentCity) },
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }

        OutlinedButton(onClick = {
            RetrofitClient.clearCache()
            Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT).show()
            }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text("Clear Cache") }

        HorizontalDivider(modifier = Modifier.padding(top = 24.dp, bottom = 16.dp))
        Text("How do you feel about today's weather?", fontSize = 16.sp)
        Slider(
            value = rating.toFloat(),
            onValueChange = { rating = it.toInt() },
            valueRange = 1f..5f,
            steps = 3
        )
        Text("Rating: $rating/5")

        TextField(
            value = comment,
            onValueChange = { comment = it },
            label = { Text("Leave a comment about the weather...") },
            minLines = 3,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        Button(
            onClick = {
                if (currentCity.isEmpty()) {
                    Toast.makeText(
                        context,
                        "Please fetch weather for a city first",
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (comment.isBlank()) {
                    Toast.makeText(context, "Please leave a comment", Toast.LENGTH_SHORT).show()
                } else {
                    // Assignment 4
                    // Steps to complete:
                    // 1. Declare "var feedbackLoading by remember { mutableStateOf(false) }"
                    //    near the top of WeatherScreen(), next to the other state variables    DONE
                    // 2. Set feedbackLoading = true right before the feedback scope.launch { } DONE

                    feedbackLoading = true

                    // 3. Set feedbackLoading = false inside a finally { } wrapped around the
                    //    feedback try/catch -- same shape as Get Weather's finally block DONE
                    // 4. On the Submit Feedback Button: add enabled = !feedbackLoading,
                    //    and swap its Text to "Submitting..." while feedbackLoading is true DONE
                    scope.launch {
                        try {
                            val request =
                                FeedbackRequest(
                                    city = currentCity,
                                    rating = rating,
                                    comment = comment
                                )
                            val response = withContext(Dispatchers.IO) {
                                RetrofitClient.feedbackApiService.submitFeedback(request)
                            }
                            // ASSIGNMENT 3 -- Step 1 goes here
                            // 1. a Log.d line for the feedback code   (copy a Log.d line)
                            Log.d("WeatherApp", "Feedback response code: ${response.code()}")

                            if (response.isSuccessful) {
                                // ASSIGNMENT 3 -- Steps 2, 3, 4 go here
                                // 2. success message   3. clear the comment   4. rating back to 3
                                feedbackResult = "The feedback was submitted successfully."
                                comment = ""
                                rating = 3
                            } else {
                                // ASSIGNMENT 3 -- Step 5 goes here
                                // 5. failure message feedbackResult = "failure message
                                feedbackResult = "There was an error. Please try again."
                            }
                        } catch (e: Exception) {
                            feedbackResult = "Error submitting feedback. Check your connection."
                        } finally {
                            feedbackLoading = false
                        }
                    }
                }
            },
            enabled = !feedbackLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) { Text(if (feedbackLoading) "Submitting..." else "Submit feedback") }
        Text(feedbackResult, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
    }
}