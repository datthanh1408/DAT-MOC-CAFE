package com.example.datmoccoffee.domain.model

@kotlinx.serialization.Serializable
data class CartItem(
    val id: String,
    val product: Product,
    val sizeName: String,
    val sizeDelta: Double,
    val selectedToppings: List<String>,
    val toppingTotal: Double,
    val sugarLevel: String,
    val iceLevel: String,
    val quantity: Int,
    val note: String
) {
    val unitFinalPrice: Double get() = product.basePrice + sizeDelta + toppingTotal
    val totalPrice: Double get() = unitFinalPrice * quantity
}
