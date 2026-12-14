package com.example.datmoccoffee.feature.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.datmoccoffee.data.remote.datasource.SupabaseRemoteDataSource
import com.example.datmoccoffee.domain.model.UserRole
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val supabaseDataSource: SupabaseRemoteDataSource
) : ViewModel() {

    private val _currentRole = MutableStateFlow(UserRole.CUSTOMER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _currentUserName = MutableStateFlow("Võ Văn Thành Đạt")
    val currentUserName: StateFlow<String> = _currentUserName.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    val demo = com.example.datmoccoffee.BuildConfig.DEBUG && !supabaseDataSource.isCloudConfigured
    var accountId by androidx.compose.runtime.mutableStateOf("")
        private set

    suspend fun login(account: String, password: String): UserRole? {
        val session = if (demo) {
            val role = when (account) {
                "khach", "khach2" -> UserRole.CUSTOMER
                "quay" -> UserRole.STAFF
                "quanly" -> UserRole.ADMIN
                else -> return null
            }
            if (password != "Demo1234") return null
            com.example.datmoccoffee.data.remote.datasource.Account("demo:$account", account, role)
        } else {
            try {
                supabaseDataSource.signIn(account, password)
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                return null
            }
        }
        accountId = session.id
        _currentRole.value = session.role
        _currentUserName.value = session.name
        return session.role
    }

    var requestedTable by androidx.compose.runtime.mutableStateOf<String?>(null)

    fun logout() {
        requestedTable = null
        accountId = ""
        _currentRole.value = UserRole.CUSTOMER
        _currentUserName.value = ""
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }
}