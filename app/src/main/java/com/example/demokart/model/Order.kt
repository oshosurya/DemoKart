package com.example.demokart.model


data class Order(
    val orderId: String,
    val items: List<CartItem>,
    val totalAmount: Double,
    val paymentStatus: PaymentStatus,
    val orderDate: String // or use LocalDateTime
)

enum class PaymentStatus {
    SUCCESS,
    FAILED,
    PENDING
}