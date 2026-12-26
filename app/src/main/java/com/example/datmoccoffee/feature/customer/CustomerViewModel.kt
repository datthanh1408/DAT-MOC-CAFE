package com.example.datmoccoffee.feature.customer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.datmoccoffee.domain.model.*
import com.example.datmoccoffee.domain.repository.DatMocRepository
import com.example.datmoccoffee.domain.usecase.CalculateCartSummaryUseCase
import com.example.datmoccoffee.domain.usecase.SearchProductsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CustomerViewModel @Inject constructor(
    private val repository: DatMocRepository,
    val db: com.example.datmoccoffee.data.local.database.DatMocDatabase,
    val calculateCartSummaryUseCase: CalculateCartSummaryUseCase,
    private val searchProductsUseCase: SearchProductsUseCase
) : ViewModel() {

    val products: StateFlow<List<Product>> = repository.observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun orders(customerId: String) = repository.observeCustomerOrders(customerId)

    val tables = repository.observeTables()
    val vouchers = db.datMocDao().rules().map { rules ->
        val saved = rules.filter { it.id.startsWith("voucher:") }.map {
            kotlinx.serialization.json.Json.decodeFromString<Voucher>(it.value)
        }
        (saved + repository.getVouchers()).distinctBy { it.code }.filter { v ->
            v.expires > System.currentTimeMillis() &&
                (rules.find { it.id == "used:" + v.code }?.value?.toIntOrNull() ?: 0) < v.limit
        }
    }
    val mode = MutableStateFlow("Giao hàng tận nơi")
    val address = MutableStateFlow("")
    val phone = MutableStateFlow("")
    val tableId = MutableStateFlow<String?>(null)
    fun reportTransfer(order: OrderRecord) {
        val owner = order.customerId ?: return
        viewModelScope.launch { db.datMocDao().reportTransfer(order.id, owner) }
    }

    fun requestPayment(order: OrderRecord) {
        viewModelScope.launch { db.datMocDao().requestPayment(order.id) }
    }

    fun cancel(order: OrderRecord) {
        viewModelScope.launch {
            try { repository.updateOrderStatus(order.id, OrderStatus.CANCELLED) }
            catch (_: IllegalArgumentException) { /* The list reflects the current status. */ }
        }
    }

    fun change(id: String, delta: Int) {
        _cartItems.update { list -> list.map {
            if (it.id == id) it.copy(quantity = (it.quantity + delta).coerceAtLeast(1)) else it
        } }
    }

    private val _selectedCategory = MutableStateFlow(SearchProductsUseCase.ALL_CATEGORY)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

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

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _appliedVoucher = MutableStateFlow<Voucher?>(null)
    val appliedVoucher: StateFlow<Voucher?> = _appliedVoucher.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(setOf("P01", "P02"))
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(productId: String) {
        _favoriteIds.update { current ->
            if (current.contains(productId)) current - productId else current + productId
        }
    }

    fun addToCart(
        product: Product,
        sizeName: String = "Size S",
        sizeDelta: Double = 0.0,
        toppings: List<String> = emptyList(),
        toppingTotal: Double = 0.0,
        sugar: String = "70% đường",
        ice: String = "Đá vừa",
        quantity: Int = 1,
        note: String = ""
    ) {
        _cartItems.update { list ->
            val added = CartItem(
                id = UUID.randomUUID().toString(),
                product = product,
                sizeName = sizeName,
                sizeDelta = sizeDelta,
                selectedToppings = toppings,
                toppingTotal = toppingTotal,
                sugarLevel = sugar,
                iceLevel = ice,
                quantity = quantity,
                note = note
            )
            val match = list.find { it.copy(id = added.id, quantity = added.quantity) == added }
            if (match == null) list + added else list.map {
                if (it.id == match.id) it.copy(quantity = it.quantity + quantity) else it
            }
        }
    }

    fun removeCartItem(cartItemId: String) {
        _cartItems.update { list -> list.filterNot { it.id == cartItemId } }
    }

    fun applyVoucher(voucher: Voucher?) {
        _appliedVoucher.value = voucher
    }

    fun reorder(order: OrderRecord): Boolean {
        val saved = order.linesJson?.let {
            runCatching { kotlinx.serialization.json.Json.decodeFromString<List<CartItem>>(it) }.getOrNull()
        } ?: return false
        val items = saved.map { line ->
            val current = products.value.find { it.id == line.product.id && it.isAvailable } ?: return false
            line.copy(id = UUID.randomUUID().toString(), product = current)
        }
        if (items.isEmpty()) return false
        _cartItems.update { it + items }
        return true
    }

    private var submitting = false

    fun placeCustomerOrder(
        customerId: String,
        deliveryAddress: String?,
        contactPhone: String?,
        customerName: String,
        orderType: String,
        paymentMethod: String,
        onFailure: () -> Unit,
        onSuccess: (OrderRecord) -> Unit
    ) {
        val currentItems = _cartItems.value
        if (currentItems.isEmpty() || submitting) return
        submitting = true
        val selected = _appliedVoucher.value

        viewModelScope.launch {
            val created = try {
                repository.createOrder(
                    customerName = customerName,
                    tableId = if (orderType == "Tại bàn") requireNotNull(tableId.value) else null,
                    orderType = orderType,
                    items = currentItems,
                    voucher = selected,
                    paymentMethod = paymentMethod,
                    customerId = customerId,
                    deliveryAddress = deliveryAddress,
                    contactPhone = contactPhone
                )
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                onFailure()
                return@launch
            } finally {
                submitting = false
            }
            if (orderType != "Tại bàn") tableId.value = null
            _cartItems.value = emptyList()
            _appliedVoucher.value = null
            onSuccess(created)
        }
    }
}