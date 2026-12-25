/* Thành viên 2 (Phạm Quốc Đạt): Thực thể Room bảng cafe_tables lưu sơ đồ bàn, khu vực và trạng thái phục vụ. */
package com.example.datmoccoffee.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cafe_tables")
data class TableEntity(
    @PrimaryKey val id: String,
    val name: String,
    val zone: String,
    val capacity: Int,
    val status: String,
    val currentOrderTotal: Double,
    val occupiedMinutes: Int
)
