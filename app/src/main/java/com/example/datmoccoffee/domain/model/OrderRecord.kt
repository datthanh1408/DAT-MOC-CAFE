package com.example.datmoccoffee.domain.model

data class OrderRecord(
    val id: String,
    val customerName: String,
    val tableId: String?,
    val tableName: String?,
    val orderType: String, // Mang đi, Tại bàn, Giao hàng
    val status: OrderStatus,
    val itemsSummary: String,
    val totalAmount: Double,
    val paymentMethod: String,
    val createdAt: String,
    val waitingMinutes: Int = 3,
    val customerId: String? = null,
    val deliveryAddress: String? = null,
    val contactPhone: String? = null,
    val linesJson: String? = null,
    val createdMillis: Long? = null,
    val paidMillis: Long? = null
) {
    val displayId: String get() = id.take(11).uppercase()
}
