package com.example.datmoccoffee.data.remote.datasource

import com.example.datmoccoffee.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import com.example.datmoccoffee.domain.model.UserRole
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Nguồn dữ liệu đám mây Supabase (PostgreSQL, Auth, Storage, Realtime).
 * Nếu người dùng chưa cấu hình SUPABASE_URL trong gradle.properties, hệ thống
 * tự động vận hành ở chế độ Offline-First với Room Database mà không gây crash.
 */
@Singleton
class SupabaseRemoteDataSource @Inject constructor() {

    val isCloudConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() &&
                !BuildConfig.SUPABASE_URL.contains("your-project-id") &&
                BuildConfig.SUPABASE_ANON_KEY.isNotBlank()

    private val client = okhttp3.OkHttpClient()

    suspend fun signIn(account: String, password: String): Account = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        require(isCloudConfigured && BuildConfig.SUPABASE_URL.startsWith("https://"))
        val payload = org.json.JSONObject()
            .put(if ('@' in account) "email" else "phone", account)
            .put("password", password)
        val request = okhttp3.Request.Builder()
            .url(BuildConfig.SUPABASE_URL.trimEnd('/') + "/auth/v1/token?grant_type=password")
            .header("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        client.newCall(request).execute().use { response ->
            check(response.isSuccessful)
            val user = org.json.JSONObject(response.body!!.string()).getJSONObject("user")
            val role = when (user.optJSONObject("app_metadata")?.optString("role")?.lowercase()) {
                "admin" -> UserRole.ADMIN
                "staff" -> UserRole.STAFF
                else -> UserRole.CUSTOMER
            }
            Account(user.getString("id"), user.optJSONObject("user_metadata")?.optString("full_name")?.takeIf { it.isNotBlank() } ?: account, role)
        }
    }

}
data class Account(val id: String, val name: String, val role: UserRole)
