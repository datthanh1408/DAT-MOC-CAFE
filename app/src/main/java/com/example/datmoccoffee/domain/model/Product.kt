/* Thành viên 2 (Phạm Quốc Đạt): Domain model Product biểu diễn món trong thực đơn và bán hàng. */
package com.example.datmoccoffee.domain.model

@kotlinx.serialization.Serializable
data class Product(
    val id: String,
    val categoryId: String,
    val categoryName: String,
    val name: String,
    val description: String,
    val basePrice: Double,
    val imageUrl: String,
    val isBestSeller: Boolean = false,
    val isRecommended: Boolean = false,
    val isAvailable: Boolean = true,
    val rating: Double = 4.9
)
