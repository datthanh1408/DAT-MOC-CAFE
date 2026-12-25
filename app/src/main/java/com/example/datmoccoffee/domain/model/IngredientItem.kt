/* Thành viên 2 (Phạm Quốc Đạt): Domain model IngredientItem quản lý tồn kho nguyên liệu và cảnh báo sắp hết. */
package com.example.datmoccoffee.domain.model

data class IngredientItem(
    val id: String,
    val name: String,
    val unit: String,
    val quantity: Double,
    val minThreshold: Double
) {
    val isLowStock: Boolean get() = quantity <= minThreshold
}
