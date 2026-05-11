package com.kinya.marketpricetracker.models

class PriceItem(
    val id: String ="",
    val productName: String="",
    val category: String="",
    val price: Double=0.0,
    val unit: String = "",
    val city: String = "",
    val market: String = "",
    val farmerName: String = "",
    val farmerId: String = "",
    val timestamp: Long = System.currentTimeMillis()


)