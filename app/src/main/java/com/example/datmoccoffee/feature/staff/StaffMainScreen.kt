/* Thành viên 2 (Phạm Quốc Đạt): Giao diện phân hệ Nhân viên gồm bán hàng POS, sơ đồ bàn, pha chế, đơn online và hóa đơn. */
package com.example.datmoccoffee.feature.staff


import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.datmoccoffee.core.designsystem.components.QuantityControl
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.datmoccoffee.core.designsystem.components.DatMocStatusBadge
import com.example.datmoccoffee.core.designsystem.theme.*
import com.example.datmoccoffee.core.utils.CurrencyFormatter
import com.example.datmoccoffee.domain.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffMainScreen(
    onSwitchRoleClick: () -> Unit,
    viewModel: StaffViewModel = hiltViewModel()
) {
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val tables by viewModel.tables.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val submitting by viewModel.submitting.collectAsState()
    val posCart by viewModel.posCart.collectAsState()
    val selectedTableId by viewModel.selectedTableId.collectAsState()

    var collectOrder by remember { mutableStateOf<OrderRecord?>(null) }
    collectOrder?.let { order ->
        com.example.datmoccoffee.feature.CollectPaymentDialog(
            order.totalAmount, order.displayId, if (order.paymentMethod.startsWith("VietQR")) "VietQR" else "Tiền mặt",
            onClose = { collectOrder = null }
        ) { method ->
            viewModel.collectOrder(order, method)
            collectOrder = null
        }
    }
    var invoiceFilter by remember { mutableStateOf("Tất cả") }
    var invoiceSearch by remember { mutableStateOf("") }
    var details by remember { mutableStateOf<OrderRecord?>(null) }
    details?.let { order ->
        AlertDialog(onDismissRequest = { details = null },
            title = { Text("#${order.displayId}") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(order.customerName)
                    Text(order.tableName ?: order.orderType)
                    order.deliveryAddress?.let { Text("$it · ${order.contactPhone.orEmpty()}") }
                    Text(order.itemsSummary)
                    Text(order.paymentMethod)
                    Text(CurrencyFormatter.formatVnd(order.totalAmount))
                }
            },
            confirmButton = { TextButton(onClick = { details = null }) { Text("Đóng") } })
    }
    var currentTab by remember { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarMsg by remember { mutableStateOf<String?>(null) }

    var booking by remember { mutableStateOf(false) }
    if (booking) com.example.datmoccoffee.feature.BookingDialog(viewModel.db, tables, null, "") { booking = false }
    LaunchedEffect(viewModel) { viewModel.result.collect { snackbarMsg = it } }
    val pending = orders.filter { it.status == OrderStatus.PENDING ||
        (it.paidMillis == null && it.paymentMethod == "Yêu cầu thanh toán") }
    LaunchedEffect(pending.size) {
        if (pending.isNotEmpty()) snackbarMsg = "${pending.size} đơn chờ xác nhận"
    }
    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMsg = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    val titles = listOf("Bán hàng", "Sơ đồ bàn", "Pha chế", "Đơn trực tuyến", "Hóa đơn")
                    Text(titles[currentTab], style = MaterialTheme.typography.titleLarge)
                },
                actions = {
                    if (currentTab == 1) TextButton(onClick = { booking = true }) {
                        Text("Lịch đặt", color = SoftWhite)
                    }
                    IconButton(onClick = onSwitchRoleClick) {
                        Icon(Icons.Default.Logout, contentDescription = "Đăng xuất", tint = CaramelGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ForestGreen,
                    titleContentColor = SoftWhite
                )
            )
        },
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    Triple(0, "Bán hàng", Icons.Default.PointOfSale),
                    Triple(1, "Bàn", Icons.Default.TableRestaurant),
                    Triple(2, "Pha chế", Icons.Default.CoffeeMaker),
                    Triple(3, "Đơn (${pending.size})", Icons.Default.Inbox),
                    Triple(4, "Hóa đơn", Icons.Default.Receipt)
                )
                items.forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = currentTab == idx,
                        onClick = { currentTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (currentTab) {
                0 -> StaffPosResponsiveView(
                    products = filteredProducts,
                    categories = categories,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    onSearchChange = viewModel::setSearchQuery,
                    onCategoryChange = viewModel::setCategory,
                    tables = tables,
                    selectedTableId = selectedTableId,
                    posCart = posCart,
                    onSelectTable = viewModel::selectPosTable,
                    onAddProduct = { viewModel.addProductToPos(it) },
                    submitting = submitting,
                    onChangeQuantity = viewModel::changeQuantity,
                    onClearCart = viewModel::clearPosCart,
                    onSubmitOrder = { method ->
                        viewModel.submitPosOrder(method, onFailure = { snackbarMsg = "Chưa lưu được đơn. Vui lòng thử lại." }) { created ->
                            snackbarMsg = "Đã tạo hóa đơn #${created.displayId} • Đã gửi pha chế"
                        }
                    }
                )
                1 -> StaffTableManagementView(
                    tables = tables,
                    onCheckoutTable = viewModel::checkoutTable,
                    onTransferOrMerge = viewModel::transferOrMerge
                )
                2 -> StaffKitchenDisplayView(
                    orders = orders.filter { it.status != OrderStatus.PENDING },
                    onAdvanceStatus = { viewModel.advanceOrderStatus(it) }
                )
                3, 4 -> LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (currentTab == 4) item {
                        OutlinedTextField(invoiceSearch, { invoiceSearch = it }, Modifier.fillMaxWidth(),
                            label = { Text("Tìm mã đơn, khách hoặc bàn") }, singleLine = true)
                        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("Tất cả", "Chưa thu", "Chờ xác nhận", "Đã thu", "Đã hủy")) { filter ->
                                FilterChip(invoiceFilter == filter, { invoiceFilter = filter }, { Text(filter) })
                            }
                        }
                    }
                    val list = if (currentTab == 3) pending else orders.filter { order ->
                        val status = when {
                            order.status == OrderStatus.CANCELLED -> "Đã hủy"
                            order.paidMillis != null -> "Đã thu"
                            else -> "Chưa thu"
                        }
                        (invoiceFilter == "Tất cả" || invoiceFilter == status) &&
                            listOf(order.displayId, order.customerName, order.tableName.orEmpty())
                                .any { it.contains(invoiceSearch.trim().removePrefix("#"), ignoreCase = true) }
                    }
                    if (list.isEmpty()) item { Text("Chưa có đơn") }
                    items(list, key = { it.id }) { order ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val settled = order.paidMillis != null
                                val cancelled = order.status == OrderStatus.CANCELLED
                                val label = when {
                                    cancelled -> "Đã hủy"
                                    settled -> "✓ Đã thu"
                                    order.paymentMethod.endsWith("Chờ xác nhận") -> "Chờ xác nhận"
                                    else -> "Chưa thu"
                                }
                                Text("#${order.displayId} · ${order.customerName}", style = MaterialTheme.typography.titleMedium)
                                DatMocStatusBadge(label, if (cancelled) StatusDanger else if (settled) StatusAvailable else if (label == "Chờ xác nhận") StatusInfo else StatusWarning)
                                Text("${order.tableName ?: order.orderType} · ${order.createdAt}", style = MaterialTheme.typography.bodySmall)
                                Text(order.itemsSummary, maxLines = if (currentTab == 4) 2 else Int.MAX_VALUE,
                                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                                HorizontalDivider()
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(order.status.label, style = MaterialTheme.typography.bodySmall)
                                    Text(CurrencyFormatter.formatVnd(order.totalAmount), fontWeight = FontWeight.Bold)
                                }
                                if (currentTab == 4 && !settled && order.status in setOf(OrderStatus.NEW, OrderStatus.PREPARING, OrderStatus.READY)) {
                                    Text(order.paymentMethod, style = MaterialTheme.typography.bodySmall)
                                    Button(onClick = { collectOrder = order }) { Text("Thu tiền") }
                                }
                                if (currentTab == 4) TextButton(onClick = { details = order }) { Text("Chi tiết") }
                                if (order.paymentMethod == "Yêu cầu thanh toán" && order.paidMillis == null) {
                                    TextButton(onClick = { currentTab = 1 }) { Text("Thu tại ${order.tableName}") }
                                }
                                if (order.status == OrderStatus.PENDING) {
                                    Row {
                                        Button(onClick = { viewModel.advanceOrderStatus(order) }) { Text("Nhận đơn") }
                                        TextButton(onClick = { viewModel.advanceOrderStatus(order, true) }) { Text("Từ chối") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StaffPosResponsiveView(
    products: List<Product>,
    categories: List<String>,
    searchQuery: String,
    selectedCategory: String,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    tables: List<CafeTable>,
    selectedTableId: String?,
    posCart: List<CartItem>,
    onSelectTable: (String?) -> Unit,
    onAddProduct: (Product) -> Unit,
    submitting: Boolean,
    onChangeQuantity: (String, Int) -> Unit,
    onClearCart: () -> Unit,
    onSubmitOrder: (String) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val split = maxWidth >= 600.dp
        val short = maxHeight < 340.dp
        val isFiltering = searchQuery.isNotBlank() || selectedCategory != "Tất cả"
        val menu: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier = modifier) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Tìm theo tên món hoặc danh mục") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Xóa tìm kiếm")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 12.dp),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onCategoryChange(cat) },
                            label = { Text(cat) }
                        )
                    }
                }
                if (isFiltering) {
                    Text(
                        text = "Tìm thấy ${products.size} món",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
                if (products.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("Không tìm thấy món phù hợp.")
                        TextButton(onClick = {
                            onCategoryChange("Tất cả")
                            onSearchChange("")
                        }) {
                            Text("Xóa bộ lọc")
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(134.dp),
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(products, key = { it.id }) { product ->
                            Card(
                                onClick = { onAddProduct(product) },
                                enabled = !submitting && product.isAvailable,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Column(Modifier.padding(12.dp)) {
                                    Text(product.name, style = MaterialTheme.typography.titleSmall, minLines = 2)
                                    Spacer(Modifier.height(8.dp))
                                    Text(CurrencyFormatter.formatVnd(product.basePrice),
                                        style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                        }
                    }
                }
            }
        }
        val bill: @Composable (Modifier) -> Unit = { modifier ->
            PosBillPanel(tables, selectedTableId, posCart, submitting, onSelectTable, onChangeQuantity,
                onClearCart, onSubmitOrder, modifier, short)
        }
        if (split) {
            Row(Modifier.fillMaxSize()) {
                menu(Modifier.weight(1f))
                bill(Modifier.width((this@BoxWithConstraints.maxWidth * 0.44f).coerceAtMost(420.dp)).fillMaxHeight())
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                menu(Modifier.weight(1f))
                bill(Modifier.fillMaxWidth().heightIn(max = this@BoxWithConstraints.maxHeight * 0.56f))
            }
        }
    }
}

@Composable
private fun PosBillPanel(
    tables: List<CafeTable>,
    selectedTableId: String?,
    cart: List<CartItem>,
    submitting: Boolean,
    onSelectTable: (String?) -> Unit,
    onChangeQuantity: (String, Int) -> Unit,
    onClearCart: () -> Unit,
    onSubmitOrder: (String) -> Unit,
    modifier: Modifier,
    short: Boolean
) {
    var choosingTable by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf(false) }
    val destination = tables.find { it.id == selectedTableId }?.name ?: "Mang đi"
    val total = CurrencyFormatter.formatVnd(cart.sumOf { it.totalPrice })
    if (confirming) {
        com.example.datmoccoffee.feature.CollectPaymentDialog(
            cart.sumOf { it.totalPrice }, destination, "Tiền mặt",
            onClose = { confirming = false }
        ) { method ->
            confirming = false
            onSubmitOrder(method)
        }
    }
    Surface(modifier, color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Box(Modifier.weight(1f)) {
                    TextButton(enabled = !submitting, onClick = { choosingTable = true }) {
                        Text(destination, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false))
                        Icon(Icons.Default.ArrowDropDown, "Chọn bàn")
                    }
                    DropdownMenu(choosingTable, onDismissRequest = { choosingTable = false }) {
                        DropdownMenuItem(text = { Text("Mang đi") }, onClick = { onSelectTable(null); choosingTable = false })
                        tables.filter { it.status !in setOf(TableStatus.RESERVED, TableStatus.CLEANING) }.forEach { table ->
                            DropdownMenuItem(
                                text = { Text("${table.name} • ${table.status.label}") },
                                onClick = { onSelectTable(table.id); choosingTable = false }
                            )
                        }
                    }
                }
                if (cart.isNotEmpty()) {
                    TextButton(enabled = !submitting, onClick = onClearCart) { Text("Xóa hết") }
                }
            }
            if (cart.isNotEmpty()) {
                LazyColumn(Modifier.weight(1f, fill = false)) {
                    items(cart, key = { it.id }) { line ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(line.product.name, style = MaterialTheme.typography.titleSmall)
                                Text(CurrencyFormatter.formatVnd(line.totalPrice), style = MaterialTheme.typography.bodyMedium)
                            }
                            if (!submitting) QuantityControl(
                                line.quantity,
                                { onChangeQuantity(line.id, -1) },
                                { onChangeQuantity(line.id, 1) },
                                allowRemove = true
                            )
                        }
                    }
                }
            } else if (!short) {
                Text("Chọn món để lập hóa đơn", style = MaterialTheme.typography.bodyMedium)
            }
            if (!short) {
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), Arrangement.SpaceBetween) {
                    Text("${cart.sumOf { it.quantity }} món")
                    Text(total, style = MaterialTheme.typography.titleMedium)
                }
            }
            Button(
                onClick = { confirming = true },
                enabled = cart.isNotEmpty() && !submitting,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                contentPadding = PaddingValues(6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = SoftWhite)
            ) { Text(if (short) "Thanh toán · $total" else "Thanh toán") }
        }
    }
}

@Composable
private fun StaffTableManagementView(
    tables: List<CafeTable>,
    onCheckoutTable: (CafeTable) -> Unit,
    onTransferOrMerge: (String, String, Boolean) -> Unit
) {
    var sourceTable by remember { mutableStateOf<CafeTable?>(null) }
    var confirm by remember { mutableStateOf<CafeTable?>(null) }
    confirm?.let { selected ->
        AlertDialog(onDismissRequest = { confirm = null }, title = { Text(selected.name) },
            text = { Text(when (selected.status) {
                TableStatus.OCCUPIED -> if (selected.currentOrderTotal == 0.0) "Khách đã rời bàn?" else "Xác nhận đã thu " + CurrencyFormatter.formatVnd(selected.currentOrderTotal) + "?"
                TableStatus.PAID -> "Khách đã rời bàn và nhận đủ món?"
                TableStatus.RESERVED -> "Giải phóng bàn đặt trước?"
                else -> "Đã dọn xong bàn?"
            }) },
            confirmButton = { Button(onClick = { onCheckoutTable(selected); confirm = null; sourceTable = null }) { Text("Xác nhận") } },
            dismissButton = { TextButton(onClick = { confirm = null }) { Text("Quay lại") } })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("${tables.count { it.status in setOf(TableStatus.PAID, TableStatus.OCCUPIED) }}/${tables.size} bàn có khách", style = MaterialTheme.typography.titleMedium)
        if (sourceTable != null) {
            Surface(
                color = CaramelGold.copy(alpha = 0.25f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Từ ${sourceTable?.name} · Chọn bàn đích để chuyển hoặc gộp.",
                    modifier = Modifier.padding(10.dp),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(152.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(tables, key = { it.id }) { table ->
                val badgeColor = when (table.status) {
                    TableStatus.EMPTY -> StatusAvailable
                    TableStatus.OCCUPIED -> StatusDanger
                    TableStatus.RESERVED -> StatusWarning
                    TableStatus.PAID, TableStatus.CLEANING -> StatusInfo
                }

                Card(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 196.dp)
                        .clickable(enabled = table.status in setOf(TableStatus.PAID, TableStatus.OCCUPIED) || (sourceTable != null && table.status == TableStatus.EMPTY)) {
                            if (sourceTable == null) {
                                sourceTable = table
                            } else if (sourceTable?.id != table.id) {
                                val isMerge = table.status != TableStatus.EMPTY
                                onTransferOrMerge(sourceTable!!.id, table.id, isMerge)
                                sourceTable = null
                            } else {
                                sourceTable = null
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Column {
                            Text(table.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            DatMocStatusBadge(table.status.label, badgeColor)
                        }
                        Text("${table.zone} • ${table.capacity} ghế", style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (table.status == TableStatus.OCCUPIED) {
                            Text(
                                text = "Tạm tính: ${CurrencyFormatter.formatVnd(table.currentOrderTotal)}",
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = { confirm = table },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = EspressoBrown, contentColor = SoftWhite)
                            ) {
                                Text(if (table.currentOrderTotal == 0.0) "Kết thúc" else "Thu tiền")
                            }
                        } else if (table.status == TableStatus.EMPTY) {
                            Text(if (table.hasBooking) "Có lịch đặt sau" else "Sẵn sàng đón khách", style = MaterialTheme.typography.bodyMedium)
                        } else if (table.status == TableStatus.RESERVED && table.hasBooking) {
                            Text("Xem lịch đặt")
                        } else {
                            TextButton(onClick = { confirm = table }) {
                                Text(when (table.status) {
                                    TableStatus.PAID -> "Khách đã rời"
                                    TableStatus.RESERVED -> "Giải phóng"
                                    else -> "Dọn xong"
                                })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffKitchenDisplayView(
    orders: List<OrderRecord>,
    onAdvanceStatus: (OrderRecord) -> Unit
) {
    var history by remember { mutableStateOf(false) }
    val closed = setOf(OrderStatus.COMPLETED, OrderStatus.CANCELLED)
    val visible = if (history) orders.filter { it.status in closed }
        else orders.filter { it.status !in closed }.sortedBy { it.createdMillis ?: 0L }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!history, { history = false }, { Text("Đang xử lý (${orders.count { it.status !in closed }})") })
                FilterChip(history, { history = true }, { Text("Lịch sử") })
            }
        }
        if (visible.isEmpty()) item { Text(if (history) "Chưa có đơn đã đóng." else "Đã xử lý hết đơn.") }
        items(visible, key = { it.id }) { order ->
            Card(shape = RoundedCornerShape(18.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            modifier = Modifier.weight(1f),
                            text = "#${order.displayId} • ${order.customerName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        DatMocStatusBadge(order.status.label, when (order.status) {
                            OrderStatus.NEW -> StatusInfo
                            OrderStatus.PREPARING -> StatusWarning
                            OrderStatus.CANCELLED -> StatusDanger
                            else -> StatusAvailable
                        })
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    order.deliveryAddress?.let { Text("Giao tới: $it • ${order.contactPhone.orEmpty()}") }
                    order.tableName?.takeIf { it != order.customerName }?.let { Text(it) }
                    Text(if (order.paidMillis == null) "Cần thu " + CurrencyFormatter.formatVnd(order.totalAmount) else "Đã thanh toán")
                    Text(order.itemsSummary, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text("Thời gian chờ: ${order.waitingMinutes} phút • ${order.orderType}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    if (!history) {
                        Button(
                            onClick = { onAdvanceStatus(order) },
                            enabled = !(order.status == OrderStatus.READY && order.paymentMethod.startsWith("VietQR") && order.paidMillis == null),
                            colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = SoftWhite),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(when (order.status) {
                                OrderStatus.NEW -> "Bắt đầu pha"
                                OrderStatus.PREPARING -> "Pha xong"
                                else -> when {
                                    order.paidMillis != null -> "Đã giao"
                                    order.paymentMethod.startsWith("VietQR") -> "Xác nhận thu trong Hóa đơn"
                                    else -> "Đã giao và thu tiền"
                                }
                            })
                        }
                    }
                }
            }
        }
    }
}

