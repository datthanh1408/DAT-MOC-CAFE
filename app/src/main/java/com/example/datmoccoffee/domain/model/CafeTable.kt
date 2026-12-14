package com.example.datmoccoffee.domain.model

data class CafeTable(
    val id: String,
    val name: String,
    val zone: String,
    val capacity: Int,
    val status: TableStatus,
    val currentOrderTotal: Double = 0.0,
    val occupiedMinutes: Int = 0,
    val hasBooking: Boolean = false
)
