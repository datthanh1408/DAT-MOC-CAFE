/* Thành viên 2 (Phạm Quốc Đạt): Giao diện phân hệ Quản lý hiển thị doanh thu, thực đơn, tồn kho, nhân sự, voucher và định lượng. */
package com.example.datmoccoffee.feature.admin

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.example.datmoccoffee.data.local.entity.ShopRule
import com.example.datmoccoffee.data.repository.defaultRecipes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.datmoccoffee.core.designsystem.components.DatMocStatusBadge
import com.example.datmoccoffee.core.designsystem.theme.*
import com.example.datmoccoffee.core.utils.CurrencyFormatter
import com.example.datmoccoffee.domain.model.*
import com.example.datmoccoffee.domain.usecase.ProductValidator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMainScreen(
    onSwitchRoleClick: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsState()
    val filteredProducts by viewModel.filteredProducts.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val orders by viewModel.orders.collectAsState()
    val ingredients by viewModel.ingredients.collectAsState()
    val employees by viewModel.employees.collectAsState()

    var currentTab by rememberSaveable { mutableIntStateOf(0) }
    var showAddProductDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val tabs = listOf("Tổng quan", "Sản phẩm", "Tồn kho", "Nhân sự", "Khuyến mãi và công thức")
                    Text(tabs[currentTab], style = MaterialTheme.typography.titleLarge, maxLines = 1)
                },
                actions = {
                    if (currentTab == 1) {
                        TextButton(onClick = { showAddProductDialog = true }) {
                            Icon(Icons.Default.Add, null, tint = CaramelGoldLight)
                            Text("Thêm", color = CaramelGoldLight)
                        }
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
            NavigationBar {
                val tabs = listOf(
                    Triple(0, "Tổng quan", Icons.Default.Analytics),
                    Triple(1, "Sản phẩm", Icons.Default.LocalCafe),
                    Triple(2, "Tồn kho", Icons.Default.Inventory),
                    Triple(3, "Nhân sự", Icons.Default.Groups),
                    Triple(4, "Thêm", Icons.Default.Settings)
                )
                tabs.forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = currentTab == idx,
                        onClick = { currentTab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) }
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
                0 -> AdminExecutiveDashboardTab(orders, products, ingredients)
                1 -> AdminProductManagementTab(
                    products = filteredProducts,
                    categories = categories,
                    searchQuery = searchQuery,
                    selectedCategory = selectedCategory,
                    onSearchChange = viewModel::setSearchQuery,
                    onCategoryChange = viewModel::setCategory,
                    onToggleAvailability = viewModel::toggleProductAvailability,
                    onDeleteProduct = viewModel::removeProduct
                )
                2 -> AdminInventoryManagementTab(
                    ingredients = ingredients,
                    onRestock = { viewModel.restockIngredient(it.id, 5.0) }
                )
                3 -> AdminEmployeeManagementTab(employees = employees)
                4 -> RulesTab(viewModel, products, ingredients)
            }
        }
    }

    if (showAddProductDialog) {
        AddProductDialog(
            onDismiss = { showAddProductDialog = false },
            onSave = { name, cat, price, desc ->
                if (viewModel.addNewProduct(name, cat, price, desc).isValid) {
                    showAddProductDialog = false
                }
            }
        )
    }
}

@Composable
private fun AdminExecutiveDashboardTab(
    orders: List<OrderRecord>,
    products: List<Product>,
    ingredients: List<IngredientItem>
) {
    val today = java.time.LocalDate.now()
    val dates = (6 downTo 0).map { today.minusDays(it.toLong()) }
    val byDate = orders.filter { it.createdMillis != null }.groupBy {
        java.time.Instant.ofEpochMilli(it.createdMillis!!).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    }
    val todayOrders = byDate[today].orEmpty()
    val paidByDate = orders.filter { it.paidMillis != null }.groupBy {
        java.time.Instant.ofEpochMilli(it.paidMillis!!).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    }
    fun revenue(date: java.time.LocalDate) = paidByDate[date].orEmpty().sumOf { it.totalAmount }
    val totalRevenue = revenue(today)
    val settledToday = paidByDate[today].orEmpty()
    val cash = settledToday.filter { it.paymentMethod == "Tiền mặt" }.sumOf { it.totalAmount }
    val qr = settledToday.filter { it.paymentMethod == "VietQR" }.sumOf { it.totalAmount }
    val pendingQr = orders.filter { it.paidMillis == null && it.status != OrderStatus.CANCELLED &&
        it.paymentMethod == "VietQR · Chờ xác nhận" }.sumOf { it.totalAmount }
    val lowStockCount = ingredients.count { it.isLowStock }
    val daily = dates.map { revenue(it) }
    val maxRevenue = daily.max()
    val stacked = LocalConfiguration.current.screenWidthDp < 380
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            val stats: @Composable (Modifier) -> Unit = { card ->
                AdminKpiCard("Doanh thu", CurrencyFormatter.formatVnd(totalRevenue), "Đã thu hôm nay", card)
                AdminKpiCard("Đơn hôm nay", "${todayOrders.size} đơn", "${products.count { it.isAvailable }} món đang bán", card)
            }
            if (stacked) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { stats(Modifier.fillMaxWidth()) }
            } else {
                Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    stats(Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        if (lowStockCount > 0) item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = StatusWarning.copy(alpha = 0.12f))
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("$lowStockCount nguyên liệu sắp hết", style = MaterialTheme.typography.titleMedium)
                    Text(ingredients.filter { it.isLowStock }.joinToString { it.name }, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Đối soát thanh toán", style = MaterialTheme.typography.titleMedium)
                    Text("Tiền mặt · " + CurrencyFormatter.formatVnd(cash))
                    Text("VietQR · " + CurrencyFormatter.formatVnd(qr))
                    Text("Khoản thu cũ hoặc khác · " + CurrencyFormatter.formatVnd(totalRevenue - cash - qr))
                    Text("QR chờ xác nhận · " + CurrencyFormatter.formatVnd(pendingQr))
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Doanh thu 7 ngày", style = MaterialTheme.typography.titleMedium)
                    if (maxRevenue == 0.0) {
                        Text("Chưa ghi nhận doanh thu trong 7 ngày qua.", style = MaterialTheme.typography.bodyMedium)
                    } else {
                        dates.forEachIndexed { index, date ->
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text("${date.dayOfMonth}/${date.monthValue}", Modifier.width(54.dp),
                                    style = MaterialTheme.typography.labelMedium)
                                LinearProgressIndicator(
                                    progress = (daily[index] / maxRevenue).toFloat(),
                                    modifier = Modifier.weight(1f).height(8.dp),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(CurrencyFormatter.formatVnd(daily[index]), style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AdminProductManagementTab(
    products: List<Product>,
    categories: List<String>,
    searchQuery: String,
    selectedCategory: String,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onToggleAvailability: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    var pending by remember { mutableStateOf<Product?>(null) }
    val isFiltering = searchQuery.isNotBlank() || selectedCategory != "Tất cả"
    pending?.let { product ->
        AlertDialog(
            onDismissRequest = { pending = null },
            title = { Text("Xóa món?") },
            text = { Text("${product.name} sẽ bị xóa khỏi thực đơn.") },
            confirmButton = {
                TextButton(onClick = { pending = null; onDeleteProduct(product.id) }) {
                    Text("Xóa món", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text("Hủy") } }
        )
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            OutlinedTextField(
                searchQuery, onSearchChange, Modifier.fillMaxWidth(), singleLine = true,
                placeholder = { Text(if (LocalConfiguration.current.screenWidthDp < 380) "Tìm món" else "Tìm theo tên món hoặc danh mục") },
                shape = RoundedCornerShape(14.dp),
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) IconButton(onClick = { onSearchChange("") }) { Icon(Icons.Default.Close, "Xóa tìm kiếm") }
                }
            )
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { onCategoryChange(cat) },
                        label = { Text(cat) }
                    )
                }
            }
        }
        if (isFiltering) {
            item {
                Text(
                    text = "Tìm thấy ${products.size} món",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (products.isEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Không có món phù hợp.")
                    TextButton(onClick = {
                        onCategoryChange("Tất cả")
                        onSearchChange("")
                    }) {
                        Text("Xóa bộ lọc")
                    }
                }
            }
        }
        items(products, key = { it.id }) { product ->
            var open by remember { mutableStateOf(false) }
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(product.name, style = MaterialTheme.typography.titleMedium)
                        Text("${product.categoryName} · ${CurrencyFormatter.formatVnd(product.basePrice)}",
                            style = MaterialTheme.typography.bodyMedium)
                        DatMocStatusBadge(
                            text = if (product.isAvailable) "Đang bán" else "Ngừng bán",
                            color = if (product.isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }
                    Switch(
                        checked = product.isAvailable,
                        onCheckedChange = { onToggleAvailability(product) }
                    )
                    Box {
                        IconButton(onClick = { open = true }) { Icon(Icons.Default.MoreVert, "Tùy chọn ${product.name}") }
                        DropdownMenu(open, { open = false }) {
                            DropdownMenuItem(
                                text = { Text(if (product.isAvailable) "Đánh dấu ngừng bán" else "Mở bán lại") },
                                onClick = { open = false; onToggleAvailability(product) }
                            )
                            DropdownMenuItem(
                                text = { Text("Xóa món", color = MaterialTheme.colorScheme.error) },
                                onClick = { open = false; pending = product }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminInventoryManagementTab(
    ingredients: List<IngredientItem>,
    onRestock: (IngredientItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(ingredients.sortedByDescending { it.isLowStock }, key = { it.id }) { item ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (item.isLowStock) DatMocStatusBadge("Sắp hết", StatusDanger)
                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${"%.1f".format(item.quantity)} ${item.unit}", style = MaterialTheme.typography.titleMedium)
                            Text("Tối thiểu ${item.minThreshold} ${item.unit}", style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(onClick = { onRestock(item) }, modifier = Modifier.heightIn(min = 48.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp)) {
                            Text("+ Nhập 5 ${item.unit}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminEmployeeManagementTab(employees: List<EmployeeProfile>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(employees, key = { it.id }) { emp ->
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(emp.fullName, style = MaterialTheme.typography.titleMedium)
                    Text(emp.position, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(emp.shift, style = MaterialTheme.typography.bodyMedium)
                    Text(emp.phone, style = MaterialTheme.typography.bodyMedium)
                    DatMocStatusBadge("Đang làm việc", StatusAvailable)
                }
            }
        }
    }
}

@Composable
private fun AddProductDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Cà Phê Mộc") }
    var priceText by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var attemptedSubmit by remember { mutableStateOf(false) }

    val validation = ProductValidator.validateInput(name, priceText, category)
    val showNameError = (attemptedSubmit || name.isNotEmpty()) && validation.nameError != null
    val showCategoryError = (attemptedSubmit || category.isNotEmpty()) && validation.categoryError != null
    val showPriceError = (attemptedSubmit || priceText.isNotEmpty()) && validation.priceError != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thêm món") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Tên đồ uống / bánh") },
                    isError = showNameError,
                    singleLine = true
                )
                if (showNameError) {
                    Text(validation.nameError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Danh mục") },
                    isError = showCategoryError,
                    singleLine = true
                )
                if (showCategoryError) {
                    Text(validation.categoryError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Giá bán (đ)") },
                    singleLine = true,
                    isError = showPriceError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (showPriceError) {
                    Text(validation.priceError.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Mô tả hương vị") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    attemptedSubmit = true
                    if (validation.isValid) {
                        val validPrice = priceText.trim().toDoubleOrNull() ?: return@Button
                        onSave(name.trim(), category.trim(), validPrice, desc.trim())
                    }
                }
            ) {
                Text("Lưu món")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy") }
        }
    )
}

@Composable
private fun RulesTab(vm: AdminViewModel, products: List<Product>, stock: List<IngredientItem>) {
    val scope = rememberCoroutineScope()
    val dao = vm.db.datMocDao()
    val rules by remember { dao.rules() }.collectAsState(initial = emptyList())
    var code by rememberSaveable { mutableStateOf("") }
    var percent by rememberSaveable { mutableStateOf("10") }
    var minimum by rememberSaveable { mutableStateOf("50000") }
    var maximum by rememberSaveable { mutableStateOf("20000") }
    var days by rememberSaveable { mutableStateOf("30") }
    var limit by rememberSaveable { mutableStateOf("100") }
    var selected by rememberSaveable { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    var recipes by rememberSaveable { mutableStateOf(false) }
    fun save(rule: ShopRule) {
        scope.launch {
            try {
                dao.saveRule(rule)
                feedback = "Đã lưu"
            } catch (_: android.database.sqlite.SQLiteException) {
                feedback = "Chưa lưu được thay đổi"
            }
        }
    }
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(!recipes, { recipes = false; feedback = "" }, { Text("Mã giảm giá") })
            FilterChip(recipes, { recipes = true; feedback = "" }, { Text("Công thức") })
        }
        if (!recipes) {
            OutlinedTextField(code, { code = it.trim().uppercase() }, label = { Text("Mã mới") })
            OutlinedTextField(percent, { percent = it }, label = { Text("Mức giảm (%)") })
            OutlinedTextField(minimum, { minimum = it }, label = { Text("Đơn tối thiểu (đ)") })
            OutlinedTextField(maximum, { maximum = it }, label = { Text("Giảm tối đa (đ)") })
            OutlinedTextField(days, { days = it }, label = { Text("Số ngày hiệu lực") })
            OutlinedTextField(limit, { limit = it }, label = { Text("Tổng lượt dùng") })
            val valid = code.matches(Regex("[A-Z0-9]{3,24}")) &&
                code !in setOf("FREESHIP", "DATMOC20", "ANYEN15") &&
                rules.none { it.id == "voucher:$code" } &&
                (percent.toIntOrNull() ?: 0) in 1..100 && (days.toIntOrNull() ?: 0) in 1..3650 &&
                (minimum.toIntOrNull() ?: -1) >= 0 && (maximum.toIntOrNull() ?: 0) > 0 &&
                (limit.toIntOrNull() ?: 0) > 0
            Button(enabled = valid, onClick = {
                val voucher = Voucher(code, "Giảm $percent%", "Đơn từ ${minimum}đ, giảm tối đa ${maximum}đ",
                    percent.toInt(), maximum.toDouble(), minimum.toDouble(),
                    System.currentTimeMillis() + days.toLong() * 86400000L, limit.toInt())
                save(ShopRule("voucher:$code", Json.encodeToString(voucher)))
            }) { Text("Tạo mã") }
            Text(feedback)
            rules.filter { it.id.startsWith("voucher:") }.forEach { rule ->
                val v = Json.decodeFromString<Voucher>(rule.value)
                val used = rules.find { it.id == "used:" + v.code }?.value ?: "0"
                Text("${v.code} · ${v.discountPercent}% · $used/${v.limit} lượt")
                if (v.expires > System.currentTimeMillis()) {
                    TextButton(onClick = { save(rule.copy(value = Json.encodeToString(v.copy(expires = 0L)))) }) { Text("Dừng mã") }
                } else Text("Đã dừng")
            }
        } else {
            products.forEach { p ->
                FilterChip(selected == p.id, { selected = p.id; feedback = "" }, { Text(p.name) })
                if (selected == p.id) key(p.id) {
                    val saved = rules.find { it.id == "recipe:" + p.id }?.value
                    val amounts = remember(saved) {
                        val original = saved?.let { Json.decodeFromString<Map<String, Double>>(it) } ?: defaultRecipes[p.id].orEmpty()
                        mutableStateMapOf<String,String>().apply { original.forEach { put(it.key,it.value.toString()) } }
                    }
                    Text("Định lượng cho một phần")
                    stock.forEach { ingredient ->
                        OutlinedTextField(amounts[ingredient.id].orEmpty(), {
                            amounts[ingredient.id] = it.replace(',', '.')
                        }, label = { Text("${ingredient.name} (${ingredient.unit})") }, singleLine = true)
                    }
                    val entries = amounts.filterValues { it.isNotBlank() }
                    Button(enabled = entries.isNotEmpty() && entries.values.all {
                        it.toDoubleOrNull()?.let { n -> n.isFinite() && n > 0 } == true
                    }, onClick = {
                        save(ShopRule("recipe:" + selected, Json.encodeToString(entries.mapValues { it.value.toDouble() })))
                    }) { Text("Lưu công thức") }
                    Text(feedback)
                }
            }
        }
    }
}
