package com.example.datmoccoffee.data.remote.dto

import com.example.datmoccoffee.data.local.entity.ProductEntity
import com.google.gson.annotations.SerializedName

data class SignInRequestDto(
    @SerializedName("email") val email: String? = null,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("password") val password: String
)

data class SignInResponseDto(
    @SerializedName("user") val user: SupabaseUserDto? = null
)

data class SupabaseUserDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("app_metadata") val appMetadata: Map<String, Any?>? = null,
    @SerializedName("user_metadata") val userMetadata: Map<String, Any?>? = null
)

data class ProductDto(
    @SerializedName("id") val id: String,
    @SerializedName("category_id") val categoryId: String = "cat_coffee",
    @SerializedName("category_name") val categoryName: String = "Cà phê",
    @SerializedName("name") val name: String,
    @SerializedName("description") val description: String = "",
    @SerializedName("base_price") val basePrice: Double,
    @SerializedName("image_url") val imageUrl: String = "",
    @SerializedName("is_best_seller") val isBestSeller: Boolean = false,
    @SerializedName("is_recommended") val isRecommended: Boolean = false,
    @SerializedName("is_available") val isAvailable: Boolean = true,
    @SerializedName("rating") val rating: Double = 4.8
) {
    fun toEntity(): ProductEntity = ProductEntity(
        id = id,
        categoryId = categoryId,
        categoryName = categoryName,
        name = name,
        description = description,
        basePrice = basePrice,
        imageUrl = imageUrl,
        isBestSeller = isBestSeller,
        isRecommended = isRecommended,
        isAvailable = isAvailable,
        rating = rating
    )
}
