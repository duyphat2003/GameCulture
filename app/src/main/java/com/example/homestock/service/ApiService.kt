package com.example.homestock.service

import com.example.homestock.models.ProductRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {
    @GET("products/")
    suspend fun getProductsByTitle(@Query("title") title: String): Response<List<ProductRequest>>

    @POST("products/")
    suspend fun createProduct(@Body product: ProductRequest): Response<ProductRequest>
}