package com.example.datmoccoffee.feature.auth

import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.datmoccoffee.core.designsystem.theme.*
import com.example.datmoccoffee.domain.model.UserRole

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: (UserRole) -> Unit
) {
    var phoneOrEmail by remember { mutableStateOf(if (authViewModel.demo) "khach" else "") }
    var password by remember { mutableStateOf(if (authViewModel.demo) "Demo1234" else "") }
    var error by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    var demoHelp by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(EspressoBrown, ForestGreen)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Logo Thương hiệu Đạt Mộc
            Surface(
                modifier = Modifier.size(60.dp),
                shape = CircleShape,
                color = CaramelGold,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LocalCafe,
                        contentDescription = "Logo Đạt Mộc",
                        tint = EspressoBrown,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "ĐẠT MỘC COFFEE",
                style = MaterialTheme.typography.headlineLarge,
                color = SoftWhite,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Chạm vị mộc – Giữ phút an yên.",
                style = MaterialTheme.typography.bodyLarge,
                color = CaramelGoldLight,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Card Đăng nhập & Chọn Vai trò
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Đăng nhập",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = phoneOrEmail,
                        onValueChange = { phoneOrEmail = it },
                        label = { Text("Email hoặc số điện thoại") },
                        leadingIcon = { Icon(Icons.Default.PhoneAndroid, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Mật khẩu") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        visualTransformation = if (visible) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { visible = !visible }) {
                                Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    if (visible) "Ẩn mật khẩu" else "Hiện mật khẩu")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        enabled = !loading && phoneOrEmail.isNotBlank() && password.isNotEmpty(),
                        onClick = {
                            loading = true
                            scope.launch {
                                val role = authViewModel.login(phoneOrEmail.trim(), password)
                                loading = false
                                error = role == null
                                if (role != null) onLoginSuccess(role)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ForestGreen,
                            contentColor = SoftWhite
                        )
                    ) {
                        Icon(Icons.Default.Login, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (loading) "Đang đăng nhập…" else "Đăng nhập",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (error) Text("Đăng nhập chưa thành công. Kiểm tra tài khoản và kết nối.", color = MaterialTheme.colorScheme.error)
                    if (authViewModel.demo) {
                        TextButton(onClick = { demoHelp = !demoHelp }, modifier = Modifier.fillMaxWidth()) {
                            Text(if (demoHelp) "Ẩn tài khoản thử" else "Tài khoản dùng thử")
                        }
                        if (demoHelp) {
                            Text("Khách: khach, khach2 • Thu ngân: quay • Quản lý: quanly", style = MaterialTheme.typography.bodyMedium)
                            Text("Mật khẩu: Demo1234", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}
