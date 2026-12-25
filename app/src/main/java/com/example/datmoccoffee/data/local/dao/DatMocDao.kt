/* Thành viên 2 (Phạm Quốc Đạt): Khai báo các truy vấn Flow theo dõi dữ liệu tự động và các hàm suspend ghi Room bất đồng bộ. */
package com.example.datmoccoffee.data.local.dao

import androidx.room.*
import com.example.datmoccoffee.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DatMocDao {
    @Query("SELECT * FROM products ORDER BY isBestSeller DESC, name ASC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: String)

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Query("SELECT * FROM cafe_tables ORDER BY id ASC")
    fun observeTables(): Flow<List<TableEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTables(tables: List<TableEntity>)

    @Query("SELECT * FROM cafe_tables WHERE id = :tableId LIMIT 1")
    suspend fun getTableById(tableId: String): TableEntity?

    @Update
    suspend fun updateTable(table: TableEntity)

    @Query("SELECT * FROM orders ORDER BY createdMillis DESC, rowid DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY createdMillis DESC, rowid DESC")
    fun observeCustomerOrders(customerId: String): Flow<List<OrderEntity>>

    @Insert
    suspend fun insertOrder(order: OrderEntity)

    @Query("UPDATE orders SET status = :status, paymentMethod = CASE WHEN :status = 'COMPLETED' AND paymentMethod = 'Yêu cầu thanh toán' THEN 'Thanh toán tại quán' ELSE paymentMethod END, paidMillis = CASE WHEN :status = 'COMPLETED' THEN COALESCE(paidMillis, :now) ELSE paidMillis END WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: String, status: String, now: Long)

    @Query("SELECT * FROM ingredients ORDER BY name ASC")
    fun observeIngredients(): Flow<List<IngredientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(items: List<IngredientEntity>)

    @Query("UPDATE ingredients SET quantity = MAX(0, quantity + :delta) WHERE id = :id")
    suspend fun adjustIngredientQuantity(id: String, delta: Double)

    @Query("UPDATE orders SET paymentMethod='Yêu cầu thanh toán' WHERE id=:id AND paidMillis IS NULL AND tableId IS NOT NULL AND status IN ('NEW','PREPARING','READY')")
    suspend fun requestPayment(id: String)

    @Query("UPDATE orders SET paymentMethod='VietQR · Chờ xác nhận' WHERE id=:id AND customerId=:owner AND paymentMethod='VietQR' AND paidMillis IS NULL AND status!='CANCELLED'")
    suspend fun reportTransfer(id: String, owner: String)

    @Query("SELECT * FROM orders WHERE id=:id")
    suspend fun order(id: String): OrderEntity?

    @Query("SELECT * FROM orders WHERE tableId=:id AND status NOT IN ('COMPLETED','CANCELLED')")
    suspend fun active(id: String): List<OrderEntity>

    @Update
    suspend fun saveOrder(order: OrderEntity)

    @Query("SELECT * FROM ingredients WHERE id=:id")
    suspend fun ingredient(id: String): IngredientEntity?

    @Query("SELECT * FROM products WHERE id=:id")
    suspend fun product(id: String): ProductEntity?

    @Query("SELECT * FROM bookings ORDER BY start")
    fun bookings(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE tableId=:id AND state IN ('Chờ duyệt','Đã giữ chỗ')")
    suspend fun upcoming(id: String): List<Booking>

    @Upsert
    suspend fun saveBooking(booking: Booking)

    @Query("SELECT * FROM shop_rules")
    fun rules(): Flow<List<ShopRule>>

    @Query("SELECT value FROM shop_rules WHERE id=:id")
    suspend fun rule(id: String): String?

    @Upsert
    suspend fun saveRule(rule: ShopRule)
}
