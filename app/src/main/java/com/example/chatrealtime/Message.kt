package com.example.chatrealtime

data class Message(
    val id: String = "",
    val content: String = "",
    val senderId: String = "",
    val timestamp: Long = 0L
)
