/* Thành viên 2 (Phạm Quốc Đạt): Domain model CafeTable biểu diễn thông tin bàn cho khách hàng và nhân viên. */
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
