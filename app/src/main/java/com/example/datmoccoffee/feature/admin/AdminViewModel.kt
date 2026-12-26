/* Thành viên 2 (Phạm Quốc Đạt): ViewModel phân hệ Quản lý theo dõi doanh thu, thêm/xóa món, nhập kho nguyên liệu và nhân sự. */
package com.example.datmoccoffee.feature.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datmoccoffee.domain.model.*
import com.example.datmoccoffee.domain.repository.DatMocRepository
import com.example.datmoccoffee.domain.usecase.ProductValidationResult
import com.example.datmoccoffee.domain.usecase.ProductValidator
import com.example.datmoccoffee.domain.usecase.SearchProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    val db: com.example.datmoccoffee.data.local.database.DatMocDatabase,
    private val repository: DatMocRepository,
    private val searchProductsUseCase: SearchProductsUseCase
) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(SearchProductsUseCase.ALL_CATEGORY)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    val categories: StateFlow<List<String>> = products
        .map { searchProductsUseCase.extractCategories(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf(SearchProductsUseCase.ALL_CATEGORY))

    val filteredProducts: StateFlow<List<Product>> = combine(
        products,
        _searchQuery,
        _selectedCategory
    ) { allProducts, query, category ->
        searchProductsUseCase(allProducts, query, category)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    val orders: StateFlow<List<OrderRecord>> = repository.observeOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ingredients: StateFlow<List<IngredientItem>> = repository.observeIngredients()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val employees: StateFlow<List<EmployeeProfile>> = repository.observeEmployees()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addNewProduct(
        name: String,
        categoryName: String,
        price: Double,
        desc: String
    ): ProductValidationResult {
        val validation = ProductValidator.validateValues(name, price, categoryName)
        if (!validation.isValid) return validation

        viewModelScope.launch {
            repository.upsertProduct(
                Product(
                    id = "P-${UUID.randomUUID().toString().take(4).uppercase()}",
                    categoryId = "CAT_CUSTOM",
                    categoryName = categoryName.trim(),
                    name = name.trim(),
                    description = desc.trim(),
                    basePrice = price,
                    imageUrl = "",
                    isBestSeller = false,
                    isRecommended = true
                )
            )
        }
        return validation
    }

    fun toggleProductAvailability(product: Product) {
        viewModelScope.launch {
            repository.upsertProduct(product.copy(isAvailable = !product.isAvailable))
        }
    }

    fun removeProduct(productId: String) {
        viewModelScope.launch {
            repository.deleteProduct(productId)
        }
    }

    fun restockIngredient(ingredientId: String, amount: Double) {
        viewModelScope.launch {
            repository.adjustInventory(ingredientId, amount)
        }
    }
}