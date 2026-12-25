/* Thành viên 2 (Phạm Quốc Đạt): Interface DatMocRepository làm cầu nối truy cập dữ liệu chung giữa các phân hệ. */
package com.example.datmoccoffee.domain.repository

import com.example.datmoccoffee.domain.model.*
import kotlinx.coroutines.flow.Flow

interface DatMocRepository {
    fun observeProducts(): Flow<List<Product>>
    fun observeTables(): Flow<List<CafeTable>>
    fun observeOrders(): Flow<List<OrderRecord>>
    fun observeCustomerOrders(customerId: String): Flow<List<OrderRecord>>
    fun observeIngredients(): Flow<List<IngredientItem>>
    fun observeEmployees(): Flow<List<EmployeeProfile>>
    fun getVouchers(): List<Voucher>

    suspend fun createOrder(
        customerName: String,
        tableId: String?,
        orderType: String,
        items: List<CartItem>,
        voucher: Voucher?,
        paymentMethod: String,
        customerId: String? = null,
        deliveryAddress: String? = null,
        contactPhone: String? = null
    ): OrderRecord

    suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus)
    suspend fun collectOrder(id: String, method: String)
    suspend fun checkout(table: CafeTable)
    suspend fun transferOrMergeTable(fromTableId: String, toTableId: String, isMerge: Boolean)
    suspend fun upsertProduct(product: Product)
    suspend fun deleteProduct(productId: String)
    suspend fun adjustInventory(ingredientId: String, delta: Double)
}