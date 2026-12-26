/* Thành viên 2 (Phạm Quốc Đạt): ViewModel phân hệ Nhân viên dùng StateFlow (WhileSubscribed) xử lý POS, bàn và đơn hàng. */
package com.example.datmoccoffee.feature.staff

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datmoccoffee.domain.model.*
import com.example.datmoccoffee.domain.repository.DatMocRepository
import com.example.datmoccoffee.domain.usecase.SearchProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class StaffViewModel @Inject constructor(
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

    val tables: StateFlow<List<CafeTable>> = repository.observeTables()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orders: StateFlow<List<OrderRecord>> = repository.observeOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _posCart = MutableStateFlow<List<CartItem>>(emptyList())
    val posCart: StateFlow<List<CartItem>> = _posCart.asStateFlow()

    private val _selectedTableId = MutableStateFlow<String?>(null)
    val selectedTableId: StateFlow<String?> = _selectedTableId.asStateFlow()

    fun selectPosTable(tableId: String?) {
        _selectedTableId.value = tableId
    }

    fun addProductToPos(product: Product, sizeName: String = "Size S", sizeDelta: Double = 0.0) {
        _posCart.update { list ->
            val existing = list.find { it.product.id == product.id && it.sizeName == sizeName }
            if (existing != null) {
                list.map { if (it.id == existing.id) it.copy(quantity = it.quantity + 1) else it }
            } else {
                list + CartItem(
                    id = UUID.randomUUID().toString(),
                    product = product,
                    sizeName = sizeName,
                    sizeDelta = sizeDelta,
                    selectedToppings = emptyList(),
                    toppingTotal = 0.0,
                    sugarLevel = "100%",
                    iceLevel = "100%",
                    quantity = 1,
                    note = ""
                )
            }
        }
    }

    fun changeQuantity(itemId: String, delta: Int) {
        _posCart.update { cart ->
            cart.mapNotNull { item ->
                if (item.id != itemId) item
                else item.copy(quantity = item.quantity + delta).takeIf { it.quantity > 0 }
            }
        }
    }

    private val _submitting = MutableStateFlow(false)
    val submitting = _submitting.asStateFlow()

    fun clearPosCart() {
        _posCart.value = emptyList()
    }

    fun submitPosOrder(paymentMethod: String, onFailure: () -> Unit, onDone: (OrderRecord) -> Unit) {
        val items = _posCart.value
        if (items.isEmpty() || !_submitting.compareAndSet(false, true)) return
        val tableId = _selectedTableId.value
        val tableName = tables.value.find { it.id == tableId }?.name ?: "Khách mua mang đi"

        viewModelScope.launch {
            try {
                val created = repository.createOrder(
                    customerName = tableName,
                    tableId = tableId,
                    orderType = if (tableId != null) "Tại bàn" else "Mang đi",
                    items = items,
                    voucher = null,
                    paymentMethod = paymentMethod
                )
                _posCart.value = emptyList()
                onDone(created)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                onFailure()
            } finally {
                _submitting.value = false
            }
        }
    }

    val result = MutableSharedFlow<String>()

    private fun perform(message: String, action: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                action()
                result.emit(message)
            } catch (cancel: kotlinx.coroutines.CancellationException) {
                throw cancel
            } catch (_: Exception) {
                result.emit("Chưa thực hiện được. Kiểm tra đơn đang xử lý, bàn đặt trước và tồn kho.")
            }
        }
    }

    fun advanceOrderStatus(order: OrderRecord, reject: Boolean = false) {
        val next = when (order.status) {
            OrderStatus.PENDING -> if (reject) OrderStatus.CANCELLED else OrderStatus.NEW
            OrderStatus.NEW -> OrderStatus.PREPARING
            OrderStatus.PREPARING -> OrderStatus.READY
            OrderStatus.READY -> OrderStatus.COMPLETED
            else -> return
        }
        perform("#${order.displayId} · ${next.label}") { repository.updateOrderStatus(order.id, next) }
    }

    fun collectOrder(order: OrderRecord, method: String) = perform("Đã thu #${order.displayId}") {
        repository.collectOrder(order.id, method)
    }

    fun checkoutTable(table: CafeTable) = perform("Đã cập nhật ${table.name}") {
        repository.checkout(table)
    }

    fun transferOrMerge(fromId: String, toId: String, isMerge: Boolean) = perform("Đã cập nhật sơ đồ bàn") {
        repository.transferOrMergeTable(fromId, toId, isMerge)
        if (_selectedTableId.value == fromId) _selectedTableId.value = toId
    }
}
