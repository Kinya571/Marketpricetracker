package com.kinya.marketpricetracker.models

data class ChatRoom(
    val id: String = "",
    val lastMessage: String = "",
    val timestamp: Long = 0,
    val participantIds: List<String> = listOf(),
    val names: Map<String, String> = mapOf()
)
