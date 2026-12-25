package com.example.datmoccoffee.data.remote.datasource

import com.example.datmoccoffee.BuildConfig
import com.example.datmoccoffee.data.local.entity.ProductEntity
import com.example.datmoccoffee.data.remote.api.SupabaseApiService
import com.example.datmoccoffee.data.remote.dto.SignInRequestDto
import com.example.datmoccoffee.domain.model.UserRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Nguồn dữ liệu đám mây Supabase qua Retrofit 2 + Gson Converter.
 * Nếu chưa cấu hình SUPABASE_URL trong gradle.properties hoặc thiết bị mất mạng,
 * hệ thống tự động vận hành ở chế độ Offline-First với Room Database (SSOT) mà không gây crash.
 */
@Singleton
class SupabaseRemoteDataSource @Inject constructor() {

    val isCloudConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() &&
                !BuildConfig.SUPABASE_URL.contains("your-project-id") &&
                BuildConfig.SUPABASE_URL.startsWith("https://") &&
                BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val apiService: SupabaseApiService by lazy {
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/') + "/"
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApiService::class.java)
    }

    suspend fun signIn(account: String, password: String): Account = withContext(Dispatchers.IO) {
        require(isCloudConfigured)
        val request = if ('@' in account) {
            SignInRequestDto(email = account, password = password)
        } else {
            SignInRequestDto(phone = account, password = password)
        }
        val response = apiService.signIn(
            apiKey = BuildConfig.SUPABASE_ANON_KEY,
            request = request
        )
        val user = checkNotNull(response.user) { "Thiếu thông tin tài khoản từ máy chủ" }
        check(user.id.isNotBlank()) { "ID tài khoản không hợp lệ" }

        val role = when ((user.appMetadata?.get("role") as? String)?.lowercase()) {
            "admin" -> UserRole.ADMIN
            "staff" -> UserRole.STAFF
            else -> UserRole.CUSTOMER
        }
        val displayName = (user.userMetadata?.get("full_name") as? String)
            ?.takeIf { it.isNotBlank() }
            ?: account

        Account(user.id, displayName, role)
    }

    /**
     * Đồng bộ danh mục món từ Supabase về Room theo mô hình Single Source of Truth (SSOT).
     * Trả về null nếu chưa cấu hình Cloud hoặc gặp lỗi mạng (Offline-First fallback).
     */
    suspend fun fetchProducts(): List<ProductEntity>? = withContext(Dispatchers.IO) {
        if (!isCloudConfigured) return@withContext null
        try {
            apiService.getProducts(
                apiKey = BuildConfig.SUPABASE_ANON_KEY,
                authorization = "Bearer ${BuildConfig.SUPABASE_ANON_KEY}"
            ).map { it.toEntity() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }
}

data class Account(val id: String, val name: String, val role: UserRole)
