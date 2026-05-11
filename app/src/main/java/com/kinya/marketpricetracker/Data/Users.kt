package com.kinya.marketpricetracker.Data

data class User(
    val uid: String = "",
    val fullName: String = "",
    val phone: String = "",
    val email: String = "",
    val city: String = "",
    val role: String = "farmer"
)
