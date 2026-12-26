package com.example.datmoccoffee.feature.customer

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.datmoccoffee.core.designsystem.components.QuantityControl
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.datmoccoffee.core.designsystem.components.DatMocProductCard
import com.example.datmoccoffee.core.designsystem.components.DatMocStatusBadge
import com.example.datmoccoffee.core.designsystem.components.ShimmerProductGrid
import com.example.datmoccoffee.core.designsystem.theme.*
import com.example.datmoccoffee.core.utils.CurrencyFormatter
import com.example.datmoccoffee.domain.model.*
import com.example.datmoccoffee.feature.auth.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerMainScreen(
    authViewModel: AuthViewModel,
    onSwitchRoleClick: () -> Unit,
    viewModel: CustomerViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsState()
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val userName by authViewModel.currentUserName.collectAsState()
    val customerId = authViewModel.accountId
    val orders by remember(customerId) { viewModel.orders(customerId) }.collectAsState(initial = emptyList())
    val cartItems by viewModel.cartItems.collectAsState()
    val method by viewModel.mode.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val vouchers by viewModel.vouchers.collectAsState(initial = emptyList())
    val loyaltyPoints = (if (authViewModel.demo) 380 else 0) + orders.filter {
        it.paidMillis != null && it.status != OrderStatus.CANCELLED
    }.sumOf { (it.totalAmount / 10000).toInt() }
    var booking by remember { mutableStateOf(false) }
    val tables by remember { viewModel.tables }.collectAsState(initial = emptyList())
    if (booking) com.example.datmoccoffee.feature.BookingDialog(
        viewModel.db, tables, customerId, userName
    ) { booking = false }
    val appliedVoucher by viewModel.appliedVoucher.collectAsState()

    val compact = LocalConfiguration.current.screenWidthDp < 380
    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var customizingProduct by remember { mutableStateOf<Product?>(null) }
    var pendingQrOrder by remember { mutableStateOf<OrderRecord?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    pendingQrOrder?.let { order ->
        com.example.datmoccoffee.feature.TransferDialog(
            amount = order.totalAmount,
            reference = order.displayId,
            onReport = {
                viewModel.reportTransfer(order)
                pendingQrOrder = null
                snackbarMessage = "Đã báo chuyển khoản! Thu ngân sẽ xác nhận."
            },
            onClose = { pendingQrOrder = null }
        )
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let {
            snackbarHostState.showSnackbar(it)
            snackbarMessage = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    val titles = listOf("Đạt Mộc", "Thực đơn", "Giỏ hàng", "Đơn hàng", "Thành viên")
                    Text(titles[currentTab], style = MaterialTheme.typography.headlineMedium, maxLines = 1)
                },
                actions = {
                    if (currentTab == 0 || currentTab == 3) {
                        TextButton(onClick = { booking = true }) { Text("Đặt bàn", color = CaramelGold) }
                    }
                    IconButton(onClick = { authViewModel.toggleDarkMode() }) {
                        Icon(if (MaterialTheme.colorScheme.background == DarkBackground) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = "Đổi giao diện", tint = SoftWhite)
                    }
                    IconButton(onClick = onSwitchRoleClick) {
                        Icon(Icons.Default.Logout, contentDescription = "Đăng xuất", tint = CaramelGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EspressoBrown,
                    titleContentColor = SoftWhite
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                val tabs = listOf(
                    Triple(0, "Trang chủ", Icons.Default.Home),
                    Triple(1, "Thực đơn", Icons.Default.RestaurantMenu),
                    Triple(2, "Giỏ", Icons.Default.ShoppingBag),
                    Triple(3, "Đơn hàng", Icons.Default.ReceiptLong),
                    Triple(4, "Thành viên", Icons.Default.CardGiftcard)
                )
                tabs.forEach { (index, title, icon) ->
                    NavigationBarItem(
                        selected = currentTab == index,
                        onClick = { currentTab = index },
                        icon = {
                            BadgedBox(badge = {
                                if (index == 2 && cartItems.isNotEmpty()) {
                                    Badge { Text(cartItems.sumOf { it.quantity }.toString()) }
                                }
                            }) { Icon(icon, contentDescription = title) }
                        },
                        label = {
                            val short = listOf("Chính", "Món", "Giỏ", "Đơn", "Điểm")
                            Text(if (compact) short[index] else title, maxLines = 1, fontSize = 11.sp)
                        }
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
                0 -> CustomerHomeTab(
                    onMenu = { currentTab = 1 },
                    products = products,
                    vouchers = vouchers,
                    onSelectProduct = { customizingProduct = it },
                    onQuickAdd = {
                        viewModel.addToCart(it)
                        snackbarMessage = "Đã thêm ${it.name} vào giỏ hàng!"
                    },
                    onApplyVoucher = {
                        viewModel.applyVoucher(it)
                        if (cartItems.isNotEmpty()) currentTab = 2
                        snackbarMessage = "Đã chọn mã ${it.code}!"
                    }
                )
                1 -> CustomerMenuTab(
                    filteredProducts = filteredProducts,
                    categories = categories,
                    selectedCategory = selectedCategory,
                    searchQuery = searchQuery,
                    onCategoryChange = viewModel::setCategory,
                    onSearchChange = viewModel::setSearchQuery,
                    onSelectProduct = { customizingProduct = it },
                    onQuickAdd = {
                        viewModel.addToCart(it)
                        snackbarMessage = "Đã thêm ${it.name} vào giỏ!"
                    }
                )
                2 -> CustomerCartCheckoutTab(
                    vm = viewModel, vouchers = vouchers, tables = tables,
                    cartItems = cartItems,
                    calculation = viewModel.calculateCartSummaryUseCase(cartItems, appliedVoucher?.takeIf { it in vouchers }, method),
                    appliedVoucher = appliedVoucher,
                    onMenu = { currentTab = 1 },
                    onRemoveItem = viewModel::removeCartItem,
                    onCheckout = { orderType, paymentMethod, address, phone ->
                        viewModel.placeCustomerOrder(customerId, address, phone, userName, orderType, paymentMethod,
                            onFailure = { snackbarMessage = "Kiểm tra lại bàn, mã giảm giá và món trong giỏ." }) { created ->
                            snackbarMessage = "Đặt đơn thành công (#${created.displayId})!"
                            currentTab = 3
                            if (paymentMethod == "VietQR") pendingQrOrder = created
                        }
                    }
                )
                3 -> CustomerOrdersTab(
                    onCancel = viewModel::cancel,
                    onRequest = viewModel::requestPayment,
                    onReportTransfer = viewModel::reportTransfer,
                    onMenu = { currentTab = 1 },
                    orders = orders,
                    onReorder = { order ->
                        if (viewModel.reorder(order)) {
                            currentTab = 2
                            snackbarMessage = "Đã thêm các món của đơn vào giỏ."
                        } else {
                            snackbarMessage = "Đơn thiếu chi tiết hoặc có món ngừng bán. Vui lòng chọn lại từ thực đơn."
                        }
                    }
                )
                4 -> CustomerRewardsProfileTab(
                    userName = userName,
                    loyaltyPoints = loyaltyPoints,
                    vouchers = vouchers,
                    onClaimVoucher = {
                        viewModel.applyVoucher(it)
                        if (cartItems.isNotEmpty()) currentTab = 2
                        snackbarMessage = "Đã lưu mã ${it.code} cho đơn tiếp theo!"
                    }
                )
            }
        }
    }

    // BottomSheet tùy chỉnh Size, Topping, Đường/Đá khi chọn món
    customizingProduct?.let { product ->
        ProductCustomizationSheet(
            product = product,
            onDismiss = { customizingProduct = null },
            onConfirmAdd = { sizeName, sizeDelta, toppings, toppingTotal, sugar, ice, qty, note ->
                viewModel.addToCart(product, sizeName, sizeDelta, toppings, toppingTotal, sugar, ice, qty, note)
                customizingProduct = null
                snackbarMessage = "Đã thêm $qty x ${product.name} ($sizeName) vào giỏ!"
            }
        )
    }
}

@Composable
private fun CustomerHomeTab(
    onMenu: () -> Unit,
    products: List<Product>,
    vouchers: List<Voucher>,
    onSelectProduct: (Product) -> Unit,
    onQuickAdd: (Product) -> Unit,
    onApplyVoucher: (Voucher) -> Unit
) {
    val config = LocalConfiguration.current
    val columns = ((config.screenWidthDp - 20) / 164).coerceIn(1, 4)
    val featured = products.filter { it.isBestSeller }.ifEmpty { products }
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (config.screenHeightDp > 500) item {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(EspressoBrown, ForestGreen)))
                    .padding(16.dp)
            ) {
                Column {
                    Text("Chạm vị mộc", style = MaterialTheme.typography.headlineMedium, color = SoftWhite)
                    Text("Cà phê rang mộc mỗi ngày", style = MaterialTheme.typography.bodyMedium, color = CaramelGoldLight)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Text("Bán chạy", style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = onMenu) { Text("Xem thực đơn") }
            }
        }
        if (products.isEmpty()) item { ShimmerProductGrid() }
        items(featured.take(columns * 2).chunked(columns)) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { product ->
                    DatMocProductCard(product, { onSelectProduct(product) }, { onQuickAdd(product) }, Modifier.weight(1f))
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        // Danh sách Voucher nổi bật
        item {
            Text(
                text = "Ưu đãi hôm nay",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(vouchers) { voucher ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.width(270.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = voucher.code,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "-${voucher.discountPercent}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = voucher.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                            Text(text = voucher.description, style = MaterialTheme.typography.bodyMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { onApplyVoucher(voucher) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Dùng mã")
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
private fun CustomerMenuTab(
    filteredProducts: List<Product>,
    categories: List<String>,
    selectedCategory: String,
    searchQuery: String,
    onCategoryChange: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectProduct: (Product) -> Unit,
    onQuickAdd: (Product) -> Unit
) {
    val gridState = rememberLazyGridState()
    LaunchedEffect(searchQuery, selectedCategory) {
        gridState.scrollToItem(0)
    }
    val isFiltering = searchQuery.isNotBlank() || selectedCategory != "Tất cả"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            placeholder = { Text("Tìm theo tên món hoặc danh mục") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotBlank()) IconButton(onClick = { onSearchChange("") }) {
                    Icon(Icons.Default.Close, "Xóa tìm kiếm")
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { onCategoryChange(cat) },
                    label = { Text(cat) }
                )
            }
        }

        if (isFiltering) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tìm thấy ${filteredProducts.size} món",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredProducts.isEmpty()) {
            Text("Không tìm thấy món phù hợp.")
            TextButton(onClick = { onCategoryChange("Tất cả"); onSearchChange("") }) { Text("Xóa bộ lọc") }
        }
        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Adaptive(152.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filteredProducts, key = { it.id }) { prod ->
                DatMocProductCard(
                    product = prod,
                    onClick = { onSelectProduct(prod) },
                    onQuickAdd = { onQuickAdd(prod) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductCustomizationSheet(
    product: Product,
    onDismiss: () -> Unit,
    onConfirmAdd: (String, Double, List<String>, Double, String, String, Int, String) -> Unit
) {
    val sizes = listOf("Size S" to 0.0, "Size M" to 6000.0, "Size L" to 12000.0)
    val toppings = listOf(
        "Kem Phô Mai Macchiato" to 10000.0,
        "Trân Châu Trắng Mộc" to 8000.0,
        "Thạch Cà Phê Espresso" to 8000.0,
        "Hạt Sen Tươi Ninh Mềm" to 10000.0
    )
    var selectedSize by remember { mutableStateOf(sizes[1]) }
    var selectedToppings by remember { mutableStateOf(setOf<String>()) }
    val sugarLevel = "70% đường"
    val iceLevel = "Đá vừa"
    var quantity by remember { mutableIntStateOf(1) }
    var note by remember { mutableStateOf("") }

    val toppingSum = toppings.filter { selectedToppings.contains(it.first) }.sumOf { it.second }
    val itemTotal = (product.basePrice + selectedSize.second + toppingSum) * quantity

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.BottomCenter) {
            Surface(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth().navigationBarsPadding(),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(product.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Đóng") }
                    }
                    Column(
                        Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (product.description.isNotBlank()) Text(product.description, style = MaterialTheme.typography.bodyMedium)
                        Text("Cỡ ly", style = MaterialTheme.typography.titleMedium)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sizes.forEach { size ->
                                val selected = selectedSize == size
                                Surface(
                                    selected = selected,
                                    onClick = { selectedSize = size },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = if (selected) androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.secondary) else null
                                ) {
                                    Column(Modifier.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(size.first.removePrefix("Size "), style = MaterialTheme.typography.titleMedium)
                                        Text(if (size.second == 0.0) "Giá gốc" else "+${CurrencyFormatter.formatVnd(size.second)}",
                                            style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                        Text("Topping", style = MaterialTheme.typography.titleMedium)
                        toppings.forEach { (name, price) ->
                            val checked = name in selectedToppings
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable {
                                    selectedToppings = if (checked) selectedToppings - name else selectedToppings + name
                                },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                                Text("+${CurrencyFormatter.formatVnd(price)}", color = MaterialTheme.colorScheme.secondary)
                                Checkbox(checked, onCheckedChange = null, modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                        OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), label = { Text("Ghi chú pha chế") }, singleLine = true)
                        Spacer(Modifier.height(4.dp))
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        QuantityControl(quantity, { if (quantity > 1) quantity-- }, { quantity++ })
                        Button(
                            onClick = {
                                onConfirmAdd(selectedSize.first, selectedSize.second, selectedToppings.toList(),
                                    toppingSum, sugarLevel, iceLevel, quantity, note)
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            contentPadding = PaddingValues(6.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Thêm · ${CurrencyFormatter.formatVnd(itemTotal)}") }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyOrders(title: String, onMenu: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        Icon(Icons.Default.ShoppingBag, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.secondary)
        Text(title, style = MaterialTheme.typography.titleLarge)
        Button(onClick = onMenu) { Text("Xem thực đơn") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomerCartCheckoutTab(
    vm: CustomerViewModel,
    vouchers: List<Voucher>,
    tables: List<CafeTable>,
    cartItems: List<CartItem>,
    calculation: com.example.datmoccoffee.domain.usecase.CartCalculationResult,
    appliedVoucher: Voucher?,
    onMenu: () -> Unit,
    onRemoveItem: (String) -> Unit,
    onCheckout: (String, String, String?, String?) -> Unit
) {
    val orderType by vm.mode.collectAsState()
    val address by vm.address.collectAsState()
    val phone by vm.phone.collectAsState()
    val tableId by vm.tableId.collectAsState()
    var choose by remember { mutableStateOf(false) }
    val problem = appliedVoucher?.let {
        if (it !in vouchers) "Mã đã hết lượt hoặc hết hạn"
        else vm.calculateCartSummaryUseCase.reason(cartItems, it, orderType)
    }
    if (choose) VoucherPicker(vouchers, vm, cartItems, orderType) {
        vm.applyVoucher(it)
        choose = false
    }
    val delivery = orderType == "Giao hàng tận nơi"
    var paymentMethod by rememberSaveable { mutableStateOf("Tiền mặt") }
    var pickTable by remember { mutableStateOf(false) }
    if (pickTable) {
        ModalBottomSheet(onDismissRequest = { pickTable = false }) {
            LazyColumn(contentPadding = PaddingValues(16.dp)) {
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Chọn bàn", style = MaterialTheme.typography.titleLarge)
                        TextButton(onClick = { pickTable = false }) { Text("Đóng") }
                    }
                }
                items(tables, key = { it.id }) { table ->
                    TextButton(
                        enabled = table.status !in setOf(TableStatus.RESERVED, TableStatus.CLEANING),
                        onClick = { vm.tableId.value = table.id; pickTable = false },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("${table.name} · ${table.zone} · ${table.capacity} ghế") }
                }
            }
        }
    }
    val validPhone = phone.trim().matches(Regex("[+]?[0-9]{9,15}"))

    if (cartItems.isEmpty()) {
        EmptyOrders("Giỏ hàng đang trống", onMenu)
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(cartItems, key = { it.id }) { item ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "${item.quantity}x ${item.product.name}", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${item.sizeName} • ${item.selectedToppings.joinToString().ifEmpty { "Nguyên bản" }}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            text = CurrencyFormatter.formatVnd(item.totalPrice),
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    QuantityControl(item.quantity, { vm.change(item.id, -1) }, { vm.change(item.id, 1) })
                    IconButton(onClick = { onRemoveItem(item.id) }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Xóa", tint = StatusDanger)
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Phương thức nhận món", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Giao hàng tận nơi", "Đặt trước lấy tại quán").forEach { mode ->
                            FilterChip(
                                selected = orderType == mode,
                                onClick = { vm.mode.value = mode },
                                label = { Text(if (mode == "Giao hàng tận nơi") "Giao hàng" else "Lấy tại quán") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    FilterChip(orderType == "Tại bàn", {
                        vm.mode.value = "Tại bàn"
                        pickTable = true
                    }, { Text("Tại bàn") })
                    if (orderType == "Tại bàn") {
                        val table = tables.find { it.id == tableId && it.status !in setOf(TableStatus.RESERVED, TableStatus.CLEANING) }
                        OutlinedButton(onClick = { pickTable = true }, modifier = Modifier.fillMaxWidth()) {
                            Text(table?.let { "${it.name} · Đổi bàn" } ?: "Chọn bàn")
                        }
                    }
                    if (delivery) {
                        OutlinedTextField(address, { vm.address.value = it }, label = { Text("Địa chỉ giao hàng") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            phone, { vm.phone.value = it }, Modifier.fillMaxWidth(),
                            label = { Text("Số điện thoại") }, singleLine = true,
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Phone),
                            isError = phone.isNotEmpty() && !validPhone
                        )
                        if (address.isBlank() || !validPhone) {
                            Text(if (address.isBlank()) "Nhập địa chỉ để giao hàng." else "Nhập số điện thoại từ 9 đến 15 chữ số.",
                                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Phương thức thanh toán", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Tiền mặt", "VietQR").forEach { method ->
                            FilterChip(paymentMethod == method, { paymentMethod = method }, { Text(method) })
                        }
                    }
                    if (paymentMethod == "VietQR") {
                        Text(
                            "Mã VietQR sẽ tự động hiển thị ngay sau khi bấm Đặt hàng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text("Tổng kết thanh toán", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Giá gốc")
                        Text(CurrencyFormatter.formatVnd(calculation.subtotal))
                    }
                    TextButton(onClick = { choose = true }) { Text("Chọn hoặc nhập mã") }
                    if (appliedVoucher != null) {
                        TextButton(onClick = { vm.applyVoucher(null) }) { Text("Bỏ mã ${appliedVoucher.code}") }
                    }
                    if (problem != null) {
                        Text(problem, color = MaterialTheme.colorScheme.error)
                    } else if (calculation.discount > 0) {
                        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                            Text("Mã ${appliedVoucher?.code.orEmpty()}")
                            Text("-${CurrencyFormatter.formatVnd(calculation.discount)}", color = MaterialTheme.colorScheme.secondary)
                        }
                    } else if (appliedVoucher != null) {
                        Text("Chưa đủ điều kiện dùng mã ${appliedVoucher.code}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text("Tổng tiền", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = CurrencyFormatter.formatVnd(calculation.finalTotal),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        enabled = problem == null && (orderType != "Tại bàn" || tables.any { it.id == tableId && it.status !in setOf(TableStatus.RESERVED, TableStatus.CLEANING) }) && (!delivery || (address.isNotBlank() && validPhone)),
                        onClick = { onCheckout(orderType, paymentMethod, address.trim().takeIf { delivery }, phone.trim().takeIf { delivery }) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = SoftWhite),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Đặt hàng · ${CurrencyFormatter.formatVnd(calculation.finalTotal)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerOrdersTab(
    onCancel: (OrderRecord) -> Unit,
    onRequest: (OrderRecord) -> Unit,
    onReportTransfer: (OrderRecord) -> Unit,
    onMenu: () -> Unit,
    orders: List<OrderRecord>,
    onReorder: (OrderRecord) -> Unit
) {
    var qrOrder by remember { mutableStateOf<OrderRecord?>(null) }
    qrOrder?.let { order ->
        com.example.datmoccoffee.feature.TransferDialog(
            order.totalAmount, order.displayId,
            onReport = if (order.paymentMethod == "VietQR") ({ onReportTransfer(order); qrOrder = null }) else null
        ) { qrOrder = null }
    }
    if (orders.isEmpty()) {
        EmptyOrders("Bạn chưa có đơn hàng", onMenu)
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(orders, key = { it.id }) { order ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "#${order.displayId}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        DatMocStatusBadge(
                            text = order.status.label,
                            color = when (order.status) {
                                OrderStatus.PENDING, OrderStatus.NEW -> StatusInfo
                                OrderStatus.PREPARING -> StatusWarning
                                OrderStatus.READY, OrderStatus.COMPLETED -> StatusAvailable
                                OrderStatus.CANCELLED -> StatusDanger
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = order.itemsSummary, style = MaterialTheme.typography.bodyLarge)
                    order.tableName?.let { Text(it) }
                    if (order.paymentMethod.startsWith("VietQR") && order.paidMillis == null && order.status != OrderStatus.CANCELLED) {
                        if (order.paymentMethod.endsWith("Chờ xác nhận")) Text("Chờ xác nhận chuyển khoản")
                        FilledTonalButton(onClick = { qrOrder = order }) { Text("Mở mã VietQR") }
                    }
                    if (order.tableId != null && !order.paymentMethod.startsWith("VietQR") && order.paidMillis == null && order.status in setOf(OrderStatus.NEW, OrderStatus.PREPARING, OrderStatus.READY)) {
                        if (order.paymentMethod == "Yêu cầu thanh toán") Text(order.paymentMethod)
                        else TextButton(onClick = { onRequest(order) }) { Text("Yêu cầu thanh toán") }
                    }
                    if (order.paidMillis != null) Text("Đã thanh toán · +${(order.totalAmount / 10000).toInt()} điểm")
                    if (order.status == OrderStatus.PENDING) {
                        TextButton(onClick = { onCancel(order) }) { Text("Hủy đơn") }
                    }
                    Text(text = "${order.orderType} • ${order.createdAt}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = CurrencyFormatter.formatVnd(order.totalAmount),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedButton(onClick = { onReorder(order) }) {
                            Text("Đặt lại")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerRewardsProfileTab(
    userName: String,
    loyaltyPoints: Int,
    vouchers: List<Voucher>,
    onClaimVoucher: (Voucher) -> Unit
) {
    val tier = when {
        loyaltyPoints >= 500 -> "Hạng Mộc Vàng (VIP)"
        loyaltyPoints >= 200 -> "Hạng Mộc Bạc"
        else -> "Hạng Mộc Đồng"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = EspressoBrown)
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Text(text = userName, style = MaterialTheme.typography.headlineMedium, color = SoftWhite)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = tier, style = MaterialTheme.typography.titleMedium, color = CaramelGold)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "$loyaltyPoints Điểm Mộc",
                        style = MaterialTheme.typography.headlineLarge,
                        color = SoftWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    val next = if (loyaltyPoints < 200) 200 else 500
                    Text(if (loyaltyPoints >= 500) "Bạn đã đạt hạng cao nhất" else "Còn ${next - loyaltyPoints} điểm để lên hạng", color = WarmCream)
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = (loyaltyPoints / if (loyaltyPoints < 200) 200f else 500f).coerceIn(0f, 1f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = CaramelGold,
                        trackColor = SoftWhite.copy(alpha = 0.2f)
                    )
                }
            }
        }

        item {
            Text("Ưu đãi thành viên", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }

        items(vouchers) { voucher ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(voucher.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(voucher.description, style = MaterialTheme.typography.bodyMedium)
                    }
                    Button(
                        onClick = { onClaimVoucher(voucher) },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen, contentColor = SoftWhite)
                    ) {
                        Text("Dùng mã")
                    }
                }
            }
        }
    }
}

@Composable
private fun VoucherPicker(
    vouchers: List<Voucher>, vm: CustomerViewModel, items: List<CartItem>,
    mode: String, select: (Voucher?) -> Unit
) {
    var code by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { select(vm.appliedVoucher.value) },
        title = { Text("Mã giảm giá") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(code, { code = it }, label = { Text("Nhập mã") }, singleLine = true)
                val matches = vouchers.filter { it.code.contains(code.trim(), true) }
                    .sortedByDescending { vm.calculateCartSummaryUseCase(items, it, mode).discount }
                if (matches.isEmpty()) Text("Không tìm thấy mã còn hiệu lực")
                matches.forEach { v ->
                    val reason = vm.calculateCartSummaryUseCase.reason(items, v, mode)
                    val saving = vm.calculateCartSummaryUseCase(items, v, mode).discount
                    TextButton(enabled = reason == null, onClick = { select(v) }) {
                        Text(v.code + " · " + (reason ?: "Giảm " + CurrencyFormatter.formatVnd(saving)))
                    }
                    Text(v.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = { select(vm.appliedVoucher.value) }) { Text("Đóng") } }
    )
}
