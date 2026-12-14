package com.example.datmoccoffee.feature

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.room.withTransaction
import com.example.datmoccoffee.data.local.database.DatMocDatabase
import com.example.datmoccoffee.data.local.entity.Booking
import com.example.datmoccoffee.domain.model.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.launch

private const val SLOT = 90 * 60 * 1000L

@Composable
fun BookingDialog(db: DatMocDatabase, tables: List<CafeTable>, owner: String?, name: String, close: () -> Unit) {
    val dao = db.datMocDao()
    val scope = rememberCoroutineScope()
    val bookings by remember(db) { dao.bookings() }.collectAsState(initial = emptyList())
    val format = remember { DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT) }
    var date by remember { mutableStateOf(LocalDateTime.now().plusHours(1).format(format)) }
    var guests by remember { mutableStateOf("2") }
    var table by remember { mutableStateOf<CafeTable?>(null) }
    var message by remember { mutableStateOf("") }
    val start = runCatching { LocalDateTime.parse(date, format).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }.getOrNull()
    val count = guests.toIntOrNull() ?: 0
    fun change(b: Booking, state: String) {
        scope.launch {
            try {
                db.withTransaction {
                    val current = requireNotNull(dao.getTableById(b.tableId))
                    val active = dao.upcoming(b.tableId)
                    val now = System.currentTimeMillis()
                    if (state == "Chờ duyệt") {
                        require(b.start > now && b.guests in 1..current.capacity)
                        require(current.status != "RESERVED" && (current.status == "EMPTY" || b.start > now + SLOT))
                        require(active.none { kotlin.math.abs(it.start - b.start) < SLOT })
                    } else {
                        require(b in active)
                        if (state == "Đã giữ chỗ") {
                            require(b.start + SLOT > now && (current.status == "EMPTY" || b.start > now + SLOT))
                        }
                        if (state == "Đã đến") {
                            require(b.state == "Đã giữ chỗ" && current.status == "EMPTY")
                            require(now in (b.start-SLOT)..(b.start+SLOT))
                            dao.updateTable(current.copy(status = "OCCUPIED"))
                        }
                    }
                    dao.saveBooking(b.copy(state = state))
                }
                message = state
            } catch (e: IllegalArgumentException) {
                message = "Bàn hoặc thời gian không còn phù hợp. Vui lòng kiểm tra lại."
            }
        }
    }
    AlertDialog(onDismissRequest = close, title = { Text("Lịch đặt bàn") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (message.isNotBlank()) Text(message)
                if (owner != null) {
                    OutlinedTextField(date, { date = it }, label = { Text("Ngày giờ · dd/MM/yyyy HH:mm") }, singleLine = true)
                    OutlinedTextField(guests, { guests = it }, label = { Text("Số khách") }, singleLine = true)
                    Text("Thời lượng 90 phút")
                    if (start != null && start > System.currentTimeMillis() && count > 0) {
                        val options = tables.filter { t ->
                            t.capacity >= count && t.status != TableStatus.RESERVED &&
                                (t.status == TableStatus.EMPTY || start > System.currentTimeMillis()+SLOT) &&
                                bookings.none { it.tableId == t.id && it.state in setOf("Đã giữ chỗ","Chờ duyệt") && kotlin.math.abs(it.start-start) < SLOT }
                        }
                        if (options.isEmpty()) Text("Hết bàn phù hợp")
                        options.forEach { t ->
                            FilterChip(table?.id == t.id, { table = t }, { Text("${t.name} · ${t.capacity} ghế · ${t.zone}") })
                        }
                        table?.takeIf { it in options }?.let { chosen ->
                            Button(onClick = {
                                change(Booking(UUID.randomUUID().toString(), chosen.id, owner, name, start, count), "Chờ duyệt")
                            }) { Text("Gửi yêu cầu") }
                        }
                    } else Text("Chọn giờ trong tương lai và nhập số khách")
                }
                val list = bookings.filter { owner == null || it.owner == owner }
                if (list.isEmpty()) Text("Chưa có lịch đặt")
                list.forEach { b ->
                    HorizontalDivider()
                    Text("${tables.find { it.id == b.tableId }?.name} · ${b.name} · ${b.guests} khách")
                    Text(Instant.ofEpochMilli(b.start).atZone(ZoneId.systemDefault()).format(format) + " · " + b.state)
                    if (b.state in setOf("Chờ duyệt","Đã giữ chỗ")) {
                        if (owner == null) {
                            val next = if (b.state == "Chờ duyệt") "Đã giữ chỗ" else "Đã đến"
                            Button(onClick = { change(b, next) }) { Text(if (next == "Đã đến") "Khách đến" else "Giữ bàn") }
                        }
                        TextButton(onClick = { change(b, "Đã hủy") }) { Text("Hủy lịch") }
                    }
                }
            }
        }, confirmButton = { TextButton(onClick = close) { Text("Đóng") } })
}
