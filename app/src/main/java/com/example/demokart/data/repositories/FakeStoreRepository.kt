package com.example.demokart.data.repositories

import com.example.demokart.model.CartItem
import com.example.demokart.model.Product
import com.example.demokart.model.User


interface FakeStoreRepository {

    suspend fun getAllProducts(): List<Product>

    suspend fun getProductDetails(id: Int): Product

    suspend fun getProductCategories(): List<String>

    suspend fun getProductsByCategory(category: String): List<Product>

    suspend fun getUserCart(userId: Int): List<CartItem>

    suspend fun addToCart(cartItem: CartItem): CartItem

    suspend fun deleteCartItem(cartItemId: Int)

    suspend fun getUserProfile(userId: Int): User
}
