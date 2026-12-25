/* Thành viên 2 (Phạm Quốc Đạt): Thực thể Room bảng products lưu danh sách món trong thực đơn. */
package com.example.datmoccoffee.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val categoryName: String,
    val name: String,
    val description: String,
    val basePrice: Double,
    val imageUrl: String,
    val isBestSeller: Boolean,
    val isRecommended: Boolean,
    val isAvailable: Boolean,
    val rating: Double
)
