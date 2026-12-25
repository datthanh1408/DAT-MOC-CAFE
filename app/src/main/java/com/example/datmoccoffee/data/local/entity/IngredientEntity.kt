/* Thành viên 2 (Phạm Quốc Đạt): Thực thể Room bảng ingredients lưu nguyên liệu, tồn kho và ngưỡng cảnh báo sắp hết. */
package com.example.datmoccoffee.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey val id: String,
    val name: String,
    val unit: String,
    val quantity: Double,
    val minThreshold: Double
)
