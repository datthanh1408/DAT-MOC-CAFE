/* Thành viên 2 (Phạm Quốc Đạt): Triển khai DatMocRepositoryImpl xử lý Room, seedInitialDatMocData(), chuyển/gộp bàn, kho và thanh toán. */
package com.example.datmoccoffee.data.repository

import com.example.datmoccoffee.data.local.dao.DatMocDao
import com.example.datmoccoffee.data.local.entity.*
import com.example.datmoccoffee.domain.model.*
import com.example.datmoccoffee.domain.repository.DatMocRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import androidx.room.withTransaction
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.example.datmoccoffee.data.local.database.DatMocDatabase
import com.example.datmoccoffee.data.remote.datasource.SupabaseRemoteDataSource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatMocRepositoryImpl @Inject constructor(
    private val database: DatMocDatabase,
    private val dao: DatMocDao,
    private val remoteDataSource: SupabaseRemoteDataSource
) : DatMocRepository {

    private val employeesState = MutableStateFlow(
        listOf(
            EmployeeProfile("EMP01", "Võ Văn Thành Đạt", "Founder / Quản lý cửa hàng", "Full-time", "0905123456"),
            EmployeeProfile("EMP02", "Nguyễn Minh Thư", "Head Barista (Pha chế trưởng)", "Ca Sáng (06:30 - 14:30)", "0905234567"),
            EmployeeProfile("EMP03", "Trần Quốc Bảo", "Thu ngân & POS", "Ca Sáng (06:30 - 14:30)", "0905345678"),
            EmployeeProfile("EMP04", "Lê Hoàng Nam", "Barista Pha máy", "Ca Tối (14:30 - 22:30)", "0905456789")
        )
    )

    init {
        CoroutineScope(Dispatchers.IO).launch {
            database.withTransaction {
                if (dao.getProductCount() == 0 && dao.getTableById("T01") == null) seedInitialDatMocData()
                if (dao.ingredient("ING07") == null) dao.insertIngredients(listOf(
                    IngredientEntity("ING07", "Croissant", "cái", 30.0, 5.0),
                    IngredientEntity("ING08", "Tiramisu", "phần", 25.0, 5.0)
                ))
            }
            syncProductsFromCloud()
        }
    }

    private suspend fun syncProductsFromCloud() {
        val remoteProducts = remoteDataSource.fetchProducts()
        if (!remoteProducts.isNullOrEmpty()) {
            dao.insertProducts(remoteProducts)
        }
    }

    override fun observeProducts(): Flow<List<Product>> =
        dao.observeProducts().map { list ->
            list.map {
                Product(
                    id = it.id,
                    categoryId = it.categoryId,
                    categoryName = it.categoryName,
                    name = it.name,
                    description = it.description,
                    basePrice = it.basePrice,
                    imageUrl = it.imageUrl,
                    isBestSeller = it.isBestSeller,
                    isRecommended = it.isRecommended,
                    isAvailable = it.isAvailable,
                    rating = it.rating
                )
            }
        }

    override fun observeTables(): Flow<List<CafeTable>> =
        combine(dao.observeTables(), dao.bookings(), flow {
            while (true) {
                emit(System.currentTimeMillis())
                kotlinx.coroutines.delay(30000)
            }
        }) { list, bookings, now ->
            list.map {
                CafeTable(
                    id = it.id,
                    name = it.name,
                    zone = it.zone,
                    capacity = it.capacity,
                    status = if (it.status == "EMPTY" && bookings.any { b ->
                        b.tableId == it.id && b.state == "Đã giữ chỗ" && kotlin.math.abs(b.start-now) < 5400000L
                    }) TableStatus.RESERVED else runCatching { TableStatus.valueOf(it.status) }.getOrDefault(TableStatus.EMPTY),
                    currentOrderTotal = it.currentOrderTotal,
                    occupiedMinutes = it.occupiedMinutes,
                    hasBooking = bookings.any { b -> b.tableId == it.id && b.state == "Đã giữ chỗ" }
                )
            }
        }

    override fun observeOrders(): Flow<List<OrderRecord>> =
        dao.observeOrders().map { rows -> rows.map { it.toRecord() } }

    override fun observeCustomerOrders(customerId: String): Flow<List<OrderRecord>> =
        dao.observeCustomerOrders(customerId).map { rows -> rows.map { it.toRecord() } }

    private fun OrderEntity.toRecord() = OrderRecord(
        id, customerName, tableId, tableName, orderType,
        OrderStatus.valueOf(status), itemsSummary, totalAmount, paymentMethod,
        createdAt, waitingMinutes, customerId, deliveryAddress, contactPhone, linesJson, createdMillis, paidMillis
    )

    override fun observeIngredients(): Flow<List<IngredientItem>> =
        dao.observeIngredients().map { list ->
            list.map {
                IngredientItem(
                    id = it.id,
                    name = it.name,
                    unit = it.unit,
                    quantity = it.quantity,
                    minThreshold = it.minThreshold
                )
            }
        }

    override fun observeEmployees(): Flow<List<EmployeeProfile>> = employeesState.asStateFlow()

    override fun getVouchers(): List<Voucher> = listOf(
        Voucher("DATMOC20", "Giảm 20% Vị Mộc Đầu Ngày", "Giảm 20% tối đa 30.000đ cho đơn từ 60.000đ", 20, 30000.0, 60000.0),
        Voucher("ANYEN15", "Ưu đãi Phút An Yên 15%", "Giảm 15% tối đa 25.000đ cho trà và cà phê từ 45.000đ", 15, 25000.0, 45000.0),
        Voucher("FREESHIP", "Trợ giá Giao hàng 10%", "Giảm 10% tối đa 20.000đ cho đơn giao từ 90.000đ", 10, 20000.0, 90000.0)
    )

    override suspend fun createOrder(
        customerName: String,
        tableId: String?,
        orderType: String,
        items: List<CartItem>,
        voucher: Voucher?,
        paymentMethod: String,
        customerId: String?,
        deliveryAddress: String?,
        contactPhone: String?
    ): OrderRecord = database.withTransaction {
        require(items.isNotEmpty())
        if (orderType == "Giao hàng tận nơi") {
            require(!deliveryAddress.isNullOrBlank() && contactPhone.orEmpty().matches(Regex("[+]?[0-9]{9,15}")))
        }
        require(items.all { it.quantity > 0 && dao.product(it.product.id)?.let { p ->
            p.isAvailable && p.basePrice == it.product.basePrice
        } == true })
        val calculator = com.example.datmoccoffee.domain.usecase.CalculateCartSummaryUseCase()
        if (voucher != null) {
            val stored = dao.rule("voucher:" + voucher.code)
            val actual = stored?.let { Json.decodeFromString<Voucher>(it) }
                ?: getVouchers().find { it.code == voucher.code }
            require(voucher == actual && calculator.reason(items, voucher, orderType) == null)
            val key = "used:" + voucher.code
            val used = dao.rule(key)?.toInt() ?: 0
            require(used < voucher.limit)
            dao.saveRule(ShopRule(key, (used + 1).toString()))
        }
        val finalAmount = calculator(items, voucher, orderType).finalTotal
        val summary = items.joinToString("\n") { item ->
            val options = listOf(item.sizeName) + item.selectedToppings + listOf(item.sugarLevel, item.iceLevel, item.note)
            "${item.quantity}x ${item.product.name} (${options.filter { it.isNotBlank() }.joinToString(", ")})"
        }
        val timeFmt = SimpleDateFormat("HH:mm - dd/MM", Locale.getDefault()).format(Date())
        val orderId = "DM-${UUID.randomUUID()}"

        val tableEntity = if (tableId != null) dao.getTableById(tableId) else null
        val entity = OrderEntity(
            id = orderId,
            customerName = customerName,
            tableId = tableId,
            tableName = tableEntity?.name,
            orderType = orderType,
            status = if (customerId == null) OrderStatus.NEW.name else OrderStatus.PENDING.name,
            itemsSummary = summary,
            totalAmount = finalAmount,
            paymentMethod = paymentMethod,
            createdAt = timeFmt,
            waitingMinutes = 1, customerId = customerId, deliveryAddress = deliveryAddress,
            contactPhone = contactPhone, linesJson = Json.encodeToString(items), createdMillis = System.currentTimeMillis(),
            paidMillis = if (customerId == null) System.currentTimeMillis() else null
        )
        if (tableId != null) {
            require(tableEntity != null && tableEntity.status in available)
            require(dao.upcoming(tableId).none { it.state == "Đã giữ chỗ" && it.start in (System.currentTimeMillis()-5400000)..(System.currentTimeMillis()+5400000) })
        }
        dao.insertOrder(entity)
        if (voucher != null) dao.saveRule(ShopRule("discount:$orderId", voucher.code))
        if (customerId == null) consume(items)

        if (tableEntity != null) {
            dao.updateTable(
                tableEntity.copy(
                    status = if (customerId == null && tableEntity.currentOrderTotal == 0.0) "PAID" else "OCCUPIED",
                    currentOrderTotal = tableEntity.currentOrderTotal + if (customerId == null) 0.0 else finalAmount,
                    occupiedMinutes = 5
                )
            )
        }

        entity.toRecord()
    }

    private val available = setOf("EMPTY", "OCCUPIED", "PAID")

    private suspend fun consume(items: List<CartItem>) {
        for (line in items) {
            val recipe = dao.rule("recipe:" + line.product.id)?.let {
                Json.decodeFromString<Map<String, Double>>(it)
            } ?: defaultRecipes[line.product.id].orEmpty()
            for ((id, amount) in recipe) {
                val needed = amount * line.quantity
                require(needed > 0 && (dao.ingredient(id)?.quantity ?: 0.0) >= needed)
                dao.adjustIngredientQuantity(id, -needed)
            }
        }
    }

    override suspend fun updateOrderStatus(orderId: String, newStatus: OrderStatus) = database.withTransaction {
        val old = requireNotNull(dao.order(orderId))
        val next = when (OrderStatus.valueOf(old.status)) {
            OrderStatus.PENDING -> setOf(OrderStatus.NEW, OrderStatus.CANCELLED)
            OrderStatus.NEW -> setOf(OrderStatus.PREPARING)
            OrderStatus.PREPARING -> setOf(OrderStatus.READY)
            OrderStatus.READY -> setOf(OrderStatus.COMPLETED)
            else -> emptySet()
        }
        require(newStatus in next)
        if (newStatus == OrderStatus.NEW) consume(Json.decodeFromString(requireNotNull(old.linesJson)))
        if (newStatus == OrderStatus.CANCELLED) {
            dao.rule("discount:$orderId")?.let { code ->
                val key = "used:$code"
                dao.saveRule(ShopRule(key, ((dao.rule(key)?.toInt() ?: 1) - 1).coerceAtLeast(0).toString()))
            }
        }
        require(newStatus != OrderStatus.COMPLETED || !old.paymentMethod.startsWith("VietQR") || old.paidMillis != null)
        dao.updateOrderStatus(orderId, newStatus.name, System.currentTimeMillis())
        if (old.tableId != null) refreshTable(old.tableId, newStatus == OrderStatus.CANCELLED)
    }

    private suspend fun refreshTable(id: String, cancelled: Boolean = false) {
        val table = requireNotNull(dao.getTableById(id))
        val open = dao.active(id)
        val due = open.filter { it.paidMillis == null }.sumOf { it.totalAmount }
        val state = when {
            open.isEmpty() && cancelled -> "EMPTY"
            open.any { it.paidMillis == null } -> "OCCUPIED"
            else -> "PAID"
        }
        dao.updateTable(table.copy(status = state, currentOrderTotal = due))
    }

    override suspend fun collectOrder(id: String, method: String) = database.withTransaction {
        val order = requireNotNull(dao.order(id))
        require(order.paidMillis == null && order.status in setOf("NEW", "PREPARING", "READY"))
        require(method in setOf("Tiền mặt", "VietQR"))
        dao.saveOrder(order.copy(paymentMethod = method, paidMillis = System.currentTimeMillis()))
        order.tableId?.let { refreshTable(it) }
        Unit
    }

    override suspend fun checkout(table: CafeTable) = database.withTransaction {
        val current = requireNotNull(dao.getTableById(table.id))
        require(current.status == table.status.name && current.currentOrderTotal == table.currentOrderTotal)
        val open = dao.active(table.id)
        when (table.status) {
            TableStatus.OCCUPIED -> {
                if (open.isEmpty() && current.currentOrderTotal == 0.0) {
                    dao.updateTable(current.copy(status = "CLEANING"))
                    return@withTransaction
                }
                require(open.none { it.status == "PENDING" })
                val unpaid = open.filter { it.paidMillis == null }
                require(unpaid.none { it.paymentMethod.startsWith("VietQR") }) { "Xác nhận VietQR trong Hóa đơn" }
                require(unpaid.isNotEmpty() && unpaid.sumOf { it.totalAmount } == current.currentOrderTotal)
                val now = System.currentTimeMillis()
                unpaid.forEach { dao.saveOrder(it.copy(paidMillis = now, paymentMethod = "Thanh toán tại quán")) }
                refreshTable(table.id)
            }
            TableStatus.PAID -> {
                require(open.isEmpty())
                dao.updateTable(current.copy(status = "CLEANING", occupiedMinutes = 0))
            }
            TableStatus.RESERVED, TableStatus.CLEANING -> dao.updateTable(current.copy(status = "EMPTY"))
            else -> error("Bàn trống")
        }
    }

    override suspend fun transferOrMergeTable(fromTableId: String, toTableId: String, isMerge: Boolean) =
        database.withTransaction {
            val from = requireNotNull(dao.getTableById(fromTableId))
            val to = requireNotNull(dao.getTableById(toTableId))
            require(from.id != to.id && from.status in setOf("PAID", "OCCUPIED"))
            require(to.status in available && isMerge == (to.status != "EMPTY"))
            require(dao.upcoming(to.id).none { it.state == "Đã giữ chỗ" && kotlin.math.abs(it.start-System.currentTimeMillis()) < 5400000 })
            val open = dao.active(from.id)
            require(open.isNotEmpty())
            open.forEach {
                dao.saveOrder(it.copy(tableId = to.id, tableName = to.name,
                    customerName = if (it.customerId == null) to.name else it.customerName))
            }
            refreshTable(to.id)
            dao.updateTable(from.copy(status = "EMPTY", currentOrderTotal = 0.0, occupiedMinutes = 0))
        }

    override suspend fun upsertProduct(product: Product) {
        dao.upsertProduct(
            ProductEntity(
                id = product.id,
                categoryId = product.categoryId,
                categoryName = product.categoryName,
                name = product.name,
                description = product.description,
                basePrice = product.basePrice,
                imageUrl = product.imageUrl,
                isBestSeller = product.isBestSeller,
                isRecommended = product.isRecommended,
                isAvailable = product.isAvailable,
                rating = product.rating
            )
        )
    }

    override suspend fun deleteProduct(productId: String) {
        dao.deleteProduct(productId)
    }

    override suspend fun adjustInventory(ingredientId: String, delta: Double) {
        dao.adjustIngredientQuantity(ingredientId, delta)
    }

    private suspend fun seedInitialDatMocData() {
        val seedProducts = listOf(
            ProductEntity(
                id = "P01",
                categoryId = "CAT_COFFEE",
                categoryName = "Cà Phê Mộc",
                name = "Cà Phê Sữa Đá Đạt Mộc",
                description = "Hạt Robusta Đắk Lắk phối cùng Arabica Cầu Đất rang mộc, quyện sữa đặc béo thơm chuẩn vị truyền thống.",
                basePrice = 32000.0,
                imageUrl = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=800",
                isBestSeller = true,
                isRecommended = true,
                isAvailable = true,
                rating = 4.9
            ),
            ProductEntity(
                id = "P02",
                categoryId = "CAT_COFFEE",
                categoryName = "Cà Phê Mộc",
                name = "Bạc Xỉu Kem Muối Biển",
                description = "Ba tầng hương vị: sữa tươi thanh mát, espresso đậm hương và lớp kem muối biển mặn dịu béo ngậy.",
                basePrice = 39000.0,
                imageUrl = "https://images.unsplash.com/photo-1461023058943-07fcbe16d735?w=800",
                isBestSeller = true,
                isRecommended = true,
                isAvailable = true,
                rating = 5.0
            ),
            ProductEntity(
                id = "P03",
                categoryId = "CAT_SIGNATURE",
                categoryName = "Đặc Sản Đạt Mộc",
                name = "Cold Brew Cam Vàng Quế Mộc",
                description = "Cà phê ủ lạnh 18 giờ thanh khiết kết hợp cốt cam vàng tươi và hương quế rừng ấm áp.",
                basePrice = 49000.0,
                imageUrl = "https://images.unsplash.com/photo-1517701550927-30cf4ba1dba5?w=800",
                isBestSeller = true,
                isRecommended = true,
                isAvailable = true,
                rating = 4.9
            ),
            ProductEntity(
                id = "P04",
                categoryId = "CAT_TEA",
                categoryName = "Trà An Yên",
                name = "Trà Ô Long Sen Vàng Kem Phô Mai",
                description = "Trà Ô Long cao nguyên ủ cùng hạt sen bùi mềm, phủ lớp Macchiato phô mai thơm béo.",
                basePrice = 45000.0,
                imageUrl = "https://images.unsplash.com/photo-1544787219-7f47ccb76574?w=800",
                isBestSeller = true,
                isRecommended = false,
                isAvailable = true,
                rating = 4.8
            ),
            ProductEntity(
                id = "P05",
                categoryId = "CAT_TEA",
                categoryName = "Trà An Yên",
                name = "Trà Đào Cam Sả Thanh Mộc",
                description = "Đào miếng giòn ngọt ngâm mật ong rừng, cam vàng cắt lát và hương sả tươi thư thái.",
                basePrice = 42000.0,
                imageUrl = "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=800",
                isBestSeller = false,
                isRecommended = true,
                isAvailable = true,
                rating = 4.8
            ),
            ProductEntity(
                id = "P06",
                categoryId = "CAT_MATCHA",
                categoryName = "Matcha & Cacao",
                name = "Matcha Latte Uji Nhật Bản",
                description = "Bột trà xanh Uji thượng hạng đánh bọt thủ công cùng sữa tươi thanh trùng Dalatmilk.",
                basePrice = 48000.0,
                imageUrl = "https://images.unsplash.com/photo-1536256263959-770b48d82b0a?w=800",
                isBestSeller = false,
                isRecommended = true,
                isAvailable = true,
                rating = 4.9
            ),
            ProductEntity(
                id = "P07",
                categoryId = "CAT_BAKERY",
                categoryName = "Bánh Thủ Công",
                name = "Croissant Bơ Pháp Trứng Muối",
                description = "Bánh sừng bò ngàn lớp nướng mới mỗi sáng, nhân sốt kim sa trứng muối tan chảy.",
                basePrice = 38000.0,
                imageUrl = "https://images.unsplash.com/photo-1555507036-ab1f4038808a?w=800",
                isBestSeller = true,
                isRecommended = false,
                isAvailable = true,
                rating = 4.9
            ),
            ProductEntity(
                id = "P08",
                categoryId = "CAT_BAKERY",
                categoryName = "Bánh Thủ Công",
                name = "Tiramisu Espresso Cacao Mộc",
                description = "Bánh Tiramisu cốt bánh quy thấm đẫm rượu Rum và Espresso Đạt Mộc.",
                basePrice = 45000.0,
                imageUrl = "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=800",
                isBestSeller = false,
                isRecommended = true,
                isAvailable = true,
                rating = 4.9
            )
        )
        dao.insertProducts(seedProducts)

        val seedTables = listOf(
            TableEntity("T01", "Bàn Mộc 01", "Không gian Vườn", 4, TableStatus.OCCUPIED.name, 116000.0, 22),
            TableEntity("T02", "Bàn Mộc 02", "Không gian Vườn", 2, TableStatus.EMPTY.name, 0.0, 0),
            TableEntity("T03", "Bàn Mộc 03", "Không gian Vườn", 4, TableStatus.EMPTY.name, 0.0, 0),
            TableEntity("T04", "Bàn An Yên 04", "Phòng Máy Lạnh", 6, TableStatus.OCCUPIED.name, 185000.0, 35),
            TableEntity("T05", "Bàn An Yên 05", "Phòng Máy Lạnh", 4, TableStatus.RESERVED.name, 0.0, 0),
            TableEntity("T06", "Bàn An Yên 06", "Phòng Máy Lạnh", 2, TableStatus.EMPTY.name, 0.0, 0),
            TableEntity("T07", "Bàn Ban Công 07", "Tầng Thượng Acoustic", 4, TableStatus.CLEANING.name, 0.0, 0),
            TableEntity("T08", "Bàn VIP Mộc 08", "Tầng Thượng Acoustic", 8, TableStatus.EMPTY.name, 0.0, 0)
        )
        dao.insertTables(seedTables)

        val seedOrders = listOf(
            OrderEntity(
                id = "DM-8821",
                customerName = "Bàn Mộc 01",
                tableId = "T01",
                tableName = "Bàn Mộc 01",
                orderType = "Tại bàn",
                status = OrderStatus.PREPARING.name,
                itemsSummary = "2x Bạc Xỉu Kem Muối Biển (L), 1x Croissant Bơ Pháp",
                totalAmount = 116000.0,
                paymentMethod = "Chuyển khoản QR",
                createdAt = "08:45 - Hôm nay",
                waitingMinutes = 6
            ),
            OrderEntity(
                id = "DM-8822",
                customerName = "Nguyễn Lan Anh",
                tableId = null,
                tableName = null,
                orderType = "Mang đi",
                status = OrderStatus.NEW.name,
                itemsSummary = "1x Cold Brew Cam Vàng Quế Mộc (L), 1x Trà Đào Cam Sả (M)",
                totalAmount = 97000.0,
                paymentMethod = "COD / Tiền mặt",
                createdAt = "09:02 - Hôm nay",
                waitingMinutes = 2
            ),
            OrderEntity(
                id = "DM-8819",
                customerName = "Bàn An Yên 04",
                tableId = "T04",
                tableName = "Bàn An Yên 04",
                orderType = "Tại bàn",
                status = OrderStatus.READY.name,
                itemsSummary = "2x Trà Ô Long Sen Vàng (L), 2x Tiramisu Espresso",
                totalAmount = 185000.0,
                paymentMethod = "Tiền mặt",
                createdAt = "08:30 - Hôm nay",
                waitingMinutes = 11
            )
        )
        if (com.example.datmoccoffee.BuildConfig.DEBUG) seedOrders.forEach { dao.insertOrder(it) }

        val seedIngredients = listOf(
            IngredientEntity("ING01", "Hạt Cà Phê Arabica Cầu Đất Rang Mộc", "kg", 14.5, 5.0),
            IngredientEntity("ING02", "Hạt Cà Phê Robusta Đắk Lắk Honey", "kg", 18.0, 6.0),
            IngredientEntity("ING03", "Sữa Tươi Thanh Trùng Dalatmilk", "lít", 4.2, 8.0), // Cảnh báo tồn kho thấp
            IngredientEntity("ING04", "Bột Matcha Uji Nhật Bản Thượng Hạng", "kg", 0.8, 1.5), // Cảnh báo tồn kho thấp
            IngredientEntity("ING05", "Trà Ô Long Cao Nguyên Bảo Lộc", "kg", 6.5, 2.0),
            IngredientEntity("ING06", "Kem Phô Mai Macchiato & Muối Biển", "hộp", 12.0, 4.0)
        )
        dao.insertIngredients(seedIngredients)
    }
}
val defaultRecipes = mapOf(
    "P01" to mapOf("ING02" to 0.020),
    "P02" to mapOf("ING02" to 0.015, "ING03" to 0.10, "ING06" to 0.04),
    "P03" to mapOf("ING01" to 0.025),
    "P04" to mapOf("ING05" to 0.012, "ING06" to 0.05),
    "P05" to mapOf("ING05" to 0.010),
    "P07" to mapOf("ING07" to 1.0),
    "P08" to mapOf("ING08" to 1.0),
    "P06" to mapOf("ING04" to 0.005, "ING03" to 0.15)
)
