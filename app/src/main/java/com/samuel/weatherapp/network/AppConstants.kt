package com.samuel.weatherapp.network

// "object" = only ONE AppConstants exists in the whole app.
// We never write AppConstants() -- we just use AppConstants.API_KEY
object AppConstants {

    // The start of every weather address. MUST end with "/"
    const val WEATHER_BASE_URL = "https://api.openweathermap.org/"

    // Paste your own key between the quotes. Keep the quotes.
    const val API_KEY = "0aa6727495abcce1a88c1eb75829eb64"

    // "metric" = Celsius + m/s.  "imperial" = Fahrenheit + mph.
    const val UNITS = "metric"

    // YOUR APIDOG:
    const val FEEDBACK_BASE_URL = "https://mock.apidog.com/m1/1426156-1440514-default/"
}