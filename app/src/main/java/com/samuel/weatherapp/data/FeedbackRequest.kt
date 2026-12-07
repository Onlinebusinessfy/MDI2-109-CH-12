package com.samuel.weatherapp.data
// the lunchbox we SEND, GSON turns it into JSON for request
data class FeedbackRequest (
    val city: String, // city we search
    val rating: Int,
    val comment: String
)