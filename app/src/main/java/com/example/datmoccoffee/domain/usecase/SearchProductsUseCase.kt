package com.example.datmoccoffee.domain.usecase

import com.example.datmoccoffee.domain.model.Product
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

class SearchProductsUseCase @Inject constructor() {

    operator fun invoke(
        products: List<Product>,
        query: String,
        selectedCategory: String = ALL_CATEGORY
    ): List<Product> {
        val normalizedQuery = normalizeText(query)
        return products.filter { product ->
            val matchCategory = selectedCategory == ALL_CATEGORY || product.categoryName == selectedCategory
            val matchQuery = normalizedQuery.isEmpty() ||
                normalizeText(product.name).contains(normalizedQuery) ||
                normalizeText(product.categoryName).contains(normalizedQuery)
            matchCategory && matchQuery
        }
    }

    fun extractCategories(products: List<Product>): List<String> =
        listOf(ALL_CATEGORY) + products.map { it.categoryName }.distinct()

    private fun normalizeText(input: String): String {
        val cleaned = input.trim()
            .lowercase(Locale.ROOT)
            .replace('đ', 'd')
            .replace('Đ', 'd')
        val decomposed = Normalizer.normalize(cleaned, Normalizer.Form.NFD)
        return DIACRITICS_REGEX.replace(decomposed, "")
    }

    companion object {
        const val ALL_CATEGORY = "Tất cả"
        private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    }
}
