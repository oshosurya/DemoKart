package com.example.demokart.data.repositories

import com.example.demokart.data.api.ApiService
import com.example.demokart.model.Product
import com.example.demokart.model.User
import com.example.demokart.model.CartItem

import javax.inject.Inject

class FakeStoreRepositoryImpl @Inject constructor(
    private val api: ApiService
) : FakeStoreRepository {

    override suspend fun getAllProducts(): List<Product> {
        return api.getAllProducts()
    }

    override suspend fun getProductDetails(id: Int): Product {
        return api.getProductDetails(id)
    }

    override suspend fun getProductCategories(): List<String> {
        return api.getProductCategories()
    }

    override suspend fun getProductsByCategory(category: String): List<Product> {
        return api.getProductsByCategory(category)
    }

    override suspend fun getUserCart(userId: Int): List<CartItem> {
        return api.getUserCart(userId)
    }

    override suspend fun addToCart(cartItem: CartItem): CartItem {
        return api.addToCart(cartItem)
    }

    override suspend fun deleteCartItem(cartItemId: Int) {
        api.deleteCartItem(cartItemId)
    }

    override suspend fun getUserProfile(userId: Int): User {
        return api.getUserProfile(userId)
    }
}