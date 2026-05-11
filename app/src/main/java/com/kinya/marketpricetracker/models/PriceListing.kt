package com.kinya.marketpricetracker.models

data class PriceListing(
    val id: String = "",
    val productName: String = "",
    val price: Double = 0.0,
    val unit: String = "",
    val category: String = "",
    val market: String = "",
    val city: String = "",
    val farmerName: String = "",
    val farmerPhone: String = "",
    val imageUrl: String = "",
    val userId: String = "",
    val timestamp: Long = 0L
)
