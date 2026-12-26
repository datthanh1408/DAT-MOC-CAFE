/* Thành viên 2 (Phạm Quốc Đạt): ViewModel phân hệ Quản lý theo dõi doanh thu, thêm/xóa món, nhập kho nguyên liệu và nhân sự. */
package com.example.datmoccoffee.feature.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datmoccoffee.domain.model.*
import com.example.datmoccoffee.domain.repository.DatMocRepository
import com.example.datmoccoffee.domain.usecase.ProductValidationResult
import com.example.datmoccoffee.domain.usecase.ProductValidator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    val db: com.example.datmoccoffee.data.local.database.DatMocDatabase,
    private val repository: DatMocRepository
) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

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