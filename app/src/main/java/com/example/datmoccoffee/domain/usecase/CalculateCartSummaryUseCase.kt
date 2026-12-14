package com.example.datmoccoffee.domain.usecase

import com.example.datmoccoffee.domain.model.CartItem
import com.example.datmoccoffee.domain.model.Voucher
import javax.inject.Inject
import kotlin.math.min

data class CartCalculationResult(
    val subtotal: Double,
    val discount: Double,
    val finalTotal: Double,
    val earnedPoints: Int
)

class CalculateCartSummaryUseCase @Inject constructor() {
    operator fun invoke(items: List<CartItem>, voucher: Voucher?, mode: String): CartCalculationResult {
        val subtotal = items.sumOf { it.totalPrice }
        val discount = if (voucher != null && reason(items, voucher, mode) == null) {
            val rawDiscount = subtotal * (voucher.discountPercent / 100.0)
            min(rawDiscount, voucher.maxDiscount)
        } else {
            0.0
        }
        val finalTotal = (subtotal - discount).coerceAtLeast(0.0)
        val earnedPoints = (finalTotal / 10000).toInt()
        return CartCalculationResult(subtotal, discount, finalTotal, earnedPoints)
    }

    fun reason(items: List<CartItem>, voucher: Voucher, mode: String): String? {
        val missing = voucher.minOrderAmount - items.sumOf { it.totalPrice }
        return when {
            voucher.expires <= System.currentTimeMillis() -> "Mã đã hết hạn"
            voucher.code == "FREESHIP" && mode != "Giao hàng tận nơi" -> "Chỉ dành cho giao hàng"
            voucher.code == "ANYEN15" && items.any {
                it.product.categoryName !in setOf("Cà Phê Mộc", "Trà An Yên") && it.product.id != "P03"
            } -> "Chỉ áp dụng cho đơn gồm trà và cà phê"
            missing > 0 -> "Mua thêm ${"%,d".format(java.util.Locale("vi","VN"), missing.toLong())}đ"
            else -> null
        }
    }
}
