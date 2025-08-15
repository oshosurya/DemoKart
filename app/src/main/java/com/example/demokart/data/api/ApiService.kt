package com.example.demokart.data.api

import com.example.demokart.model.CartItem
import com.example.demokart.model.Product
import com.example.demokart.model.User
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {

    // ========== Products ==========
    @GET("products")
    suspend fun getAllProducts(): List<Product>

    @GET("products/{id}")
    suspend fun getProductDetails(
        @Path("id") productId: Int
    ): Product

    @GET("products/categories")
    suspend fun getProductCategories(): List<String>

    @GET("products/category/{category}")
    suspend fun getProductsByCategory(
        @Path("category") category: String
    ): List<Product>

    // ========== Cart ==========
    @GET("carts/user/{userId}")
    suspend fun getUserCart(
        @Path("userId") userId: Int
    ): List<CartItem>

    @POST("carts")
    suspend fun addToCart(
        @Body cartItem: CartItem
    ): CartItem

    @DELETE("carts/{id}")
    suspend fun deleteCartItem(
        @Path("id") cartItemId: Int
    ): Unit

    // ========== Users ==========
    @GET("users/{id}")
    suspend fun getUserProfile(
        @Path("id") userId: Int
    ): User
}