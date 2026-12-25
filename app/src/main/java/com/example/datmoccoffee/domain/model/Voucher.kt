/* Thành viên 2 (Phạm Quốc Đạt): Domain model Voucher định nghĩa mã ưu đãi, mức giảm và điều kiện áp dụng. */
package com.example.datmoccoffee.domain.model

@kotlinx.serialization.Serializable
data class Voucher(
    val code: String,
    val title: String,
    val description: String,
    val discountPercent: Int,
    val maxDiscount: Double,
    val minOrderAmount: Double,
    val expires: Long = Long.MAX_VALUE,
    val limit: Int = Int.MAX_VALUE
)
