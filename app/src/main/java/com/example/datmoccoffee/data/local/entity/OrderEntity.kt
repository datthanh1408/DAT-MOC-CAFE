/* Thành viên 2 (Phạm Quốc Đạt): Thực thể Room bảng orders lưu đơn hàng, phương thức nhận món và trạng thái thanh toán. */
package com.example.datmoccoffee.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val tableId: String?,
    val tableName: String?,
    val orderType: String,
    val status: String,
    val itemsSummary: String,
    val totalAmount: Double,
    val paymentMethod: String,
    val createdAt: String,
    val waitingMinutes: Int,
    val customerId: String? = null,
    val deliveryAddress: String? = null,
    val contactPhone: String? = null,
    val linesJson: String? = null,
    val createdMillis: Long? = null,
    val paidMillis: Long? = null
)
