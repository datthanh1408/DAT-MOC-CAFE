package com.example.datmoccoffee.data.remote.api

import com.example.datmoccoffee.data.remote.dto.ProductDto
import com.example.datmoccoffee.data.remote.dto.SignInRequestDto
import com.example.datmoccoffee.data.remote.dto.SignInResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface SupabaseApiService {

    @POST("auth/v1/token?grant_type=password")
    suspend fun signIn(
        @Header("apikey") apiKey: String,
        @Body request: SignInRequestDto
    ): SignInResponseDto

    @GET("rest/v1/products?select=*")
    suspend fun getProducts(
        @Header("apikey") apiKey: String,
        @Header("Authorization") authorization: String
    ): List<ProductDto>
}
