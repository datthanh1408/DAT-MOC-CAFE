/* Thành viên 2 (Phạm Quốc Đạt): Hộp thoại thanh toán tiền mặt (tính tiền thừa) và chuyển khoản VietQR. */
package com.example.datmoccoffee.feature

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.datmoccoffee.core.utils.CurrencyFormatter

@Composable
fun TransferDialog(amount: Double, reference: String, onReport: (() -> Unit)? = null, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Chuyển khoản VietQR") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Số tiền cần thu", style = MaterialTheme.typography.labelLarge)
                Text(CurrencyFormatter.formatVnd(amount), style = MaterialTheme.typography.headlineSmall)
                Text("Nội dung chuyển khoản · $reference")
                val context = LocalContext.current
                val qr = remember(context) {
                    context.resources.getIdentifier("payment_vietqr", "drawable", context.packageName)
                }
                if (qr != 0) {
                    Image(painterResource(qr), "Mã VietQR", Modifier.fillMaxWidth().heightIn(max = 300.dp))
                    Text("Nhập số tiền và nội dung theo đơn. Thu ngân xác nhận sau khi đối chiếu giao dịch.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("VietQR mô phỏng · Dùng để kiểm thử luồng xác nhận, không chuyển tiền.")
                }
            }
        },
        confirmButton = {
            if (onReport != null) Button(onClick = onReport) { Text("Tôi đã chuyển khoản") }
            else TextButton(onClick = onClose) { Text("Đóng") }
        },
        dismissButton = { if (onReport != null) TextButton(onClick = onClose) { Text("Đóng") } }
    )
}

@Composable
fun CollectPaymentDialog(amount: Double, reference: String, initialMethod: String, onClose: () -> Unit, onConfirm: (String) -> Unit) {
    var method by remember { mutableStateOf(initialMethod) }
    var tender by remember { mutableStateOf("") }
    var qr by remember { mutableStateOf(false) }
    if (qr) {
        TransferDialog(amount, reference) { qr = false }
        return
    }
    val received = tender.toLongOrNull() ?: 0L
    AlertDialog(onDismissRequest = onClose, title = { Text("Thu ${CurrencyFormatter.formatVnd(amount)}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tiền mặt", "VietQR").forEach {
                        FilterChip(method == it, { method = it }, { Text(it) })
                    }
                }
                if (method == "Tiền mặt") {
                    OutlinedTextField(tender, { tender = it.filter { c -> c in '0'..'9' }.take(12) },
                        label = { Text("Tiền khách đưa") }, singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number))
                    TextButton(onClick = { tender = kotlin.math.ceil(amount).toLong().toString() }) { Text("Đủ tiền") }
                    Text(if (received >= amount) "Tiền thừa · " + CurrencyFormatter.formatVnd(received - amount)
                    else "Còn thiếu · " + CurrencyFormatter.formatVnd(amount - received))
                } else {
                    Spacer(Modifier.height(8.dp))
                    Text("Nội dung chuyển khoản · $reference", style = MaterialTheme.typography.bodyMedium)
                    val context = LocalContext.current
                    val qrRes = remember(context) {
                        context.resources.getIdentifier("payment_vietqr", "drawable", context.packageName)
                    }
                    if (qrRes != 0) {
                        Spacer(Modifier.height(6.dp))
                        Image(painterResource(qrRes), "Mã VietQR", Modifier.fillMaxWidth().heightIn(max = 260.dp))
                    } else {
                        Text("VietQR mô phỏng · Dùng để kiểm thử luồng xác nhận, không chuyển tiền.", style = MaterialTheme.typography.bodySmall)
                    }
                    TextButton(onClick = { qr = true }) { Text("Phóng to mã VietQR") }
                    Text("Đối chiếu tiền đã vào tài khoản trước khi xác nhận.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(enabled = method == "VietQR" || received >= amount, onClick = { onConfirm(method) }) { Text("Xác nhận đã thu") }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Quay lại") } }
    )
}
