package com.example.turniejmobilny.data.model

data class Tournament(
    val id: Long = 0,
    val name: String,
    val sportType: String,
    val date: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "ACTIVE"
)