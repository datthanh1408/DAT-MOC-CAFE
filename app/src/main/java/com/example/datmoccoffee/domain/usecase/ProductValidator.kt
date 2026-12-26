package com.example.datmoccoffee.domain.usecase

data class ProductValidationResult(
    val isValid: Boolean,
    val nameError: String? = null,
    val priceError: String? = null,
    val categoryError: String? = null
)

object ProductValidator {
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 80
    const val MAX_PRICE = 10_000_000.0

    fun validateInput(
        name: String,
        priceText: String,
        categoryName: String = "Cà Phê Mộc"
    ): ProductValidationResult {
        val nameError = validateName(name)
        val trimmedPrice = priceText.trim()
        val parsedPrice = trimmedPrice.toDoubleOrNull()
        val priceError = when {
            trimmedPrice.isEmpty() -> "Giá bán không được để trống."
            parsedPrice == null || !parsedPrice.isFinite() -> "Giá bán phải là số hợp lệ."
            else -> validatePrice(parsedPrice)
        }
        val categoryError = if (categoryName.isBlank()) "Danh mục không được để trống." else null

        return ProductValidationResult(
            isValid = nameError == null && priceError == null && categoryError == null,
            nameError = nameError,
            priceError = priceError,
            categoryError = categoryError
        )
    }

    fun validateValues(
        name: String,
        price: Double,
        categoryName: String = "Cà Phê Mộc"
    ): ProductValidationResult {
        val nameError = validateName(name)
        val priceError = validatePrice(price)
        val categoryError = if (categoryName.isBlank()) "Danh mục không được để trống." else null

        return ProductValidationResult(
            isValid = nameError == null && priceError == null && categoryError == null,
            nameError = nameError,
            priceError = priceError,
            categoryError = categoryError
        )
    }

    fun validateName(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Tên món không được để trống."
            trimmed.length < MIN_NAME_LENGTH -> "Tên món phải có ít nhất $MIN_NAME_LENGTH ký tự."
            trimmed.length > MAX_NAME_LENGTH -> "Tên món không vượt quá $MAX_NAME_LENGTH ký tự."
            trimmed.all { it.isDigit() } -> "Tên món không được chỉ chứa số."
            else -> null
        }
    }

    fun validatePrice(price: Double): String? {
        return when {
            !price.isFinite() -> "Giá bán phải là số hợp lệ."
            price <= 0.0 -> "Giá bán phải lớn hơn 0."
            price > MAX_PRICE -> "Giá bán không vượt quá 10.000.000 đ."
            else -> null
        }
    }
}
