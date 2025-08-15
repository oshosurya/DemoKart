package com.example.demokart.model

data class CartItem(
    val id: Int? = null, // returned by API after posting
    val userId: Int,
    val date: String, // format: "2020-03-02"
    val products: List<CartProduct>
)

data class CartProduct(
    val productId: Int,
    val quantity: Int
)
