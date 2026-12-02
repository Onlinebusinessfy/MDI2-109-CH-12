package com.samuel.weatherapp.data

data class WeatherResponse(
    val name: String, // city name
    val main: Main, // a smaller box holding temp + humidity
    val weather: List<Weather>, // a LIST of conditions -- we use the first one
    val wind: Wind // a smaller box holding wind speed
)

// The MAIN box from JSON
data class Main(
    val temp: Double, // Temp, Celsius or metric F
    val humidity: Int //Percentage
)

data class Weather(
    val description: String //"clear sky", "raining"
)

data class Wind(
    val speed: Double // wind speed in meters per second
)