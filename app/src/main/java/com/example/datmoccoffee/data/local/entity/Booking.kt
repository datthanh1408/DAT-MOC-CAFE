/* Thành viên 2 (Phạm Quốc Đạt): Thực thể Room bảng bookings và shop_rules lưu lịch đặt bàn và cấu hình quy tắc quán. */
package com.example.datmoccoffee.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey val id: String,
    val tableId: String,
    val owner: String,
    val name: String,
    val start: Long,
    val guests: Int,
    val state: String = "Chờ duyệt"
)

@Entity(tableName = "shop_rules")
data class ShopRule(@PrimaryKey val id: String, val value: String)
