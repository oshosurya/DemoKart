package com.example.demokart.ui.viewmodels

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.example.demokart.data.repositories.FakeStoreRepository
import com.example.demokart.model.CartItem
import com.example.demokart.model.CartProduct
import com.example.demokart.model.Product
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val repository: FakeStoreRepository
) : ViewModel() {

    // Local cart: map of Product to quantity
    private val _localCart = mutableStateOf<Map<Product, Int>>(emptyMap())
    val localCart: State<Map<Product, Int>> = _localCart

    // Add full product
    fun addProduct(product: Product) {
        _localCart.value = _localCart.value.toMutableMap().apply {
            put(product, (this[product] ?: 0) + 1)
        }
    }

    fun removeProduct(product: Product) {
        _localCart.value = _localCart.value.toMutableMap().apply {
            val newQty = (this[product] ?: 0) - 1
            if (newQty > 0) put(product, newQty) else remove(product)
        }
    }

    fun getQuantity(product: Product): Int {
        return _localCart.value[product] ?: 0
    }

    /** Fully remove product from cart regardless of quantity */
    fun removeProductCompletely(product: Product) {
        _localCart.value = _localCart.value.toMutableMap().apply {
            remove(product)
        }
    }

    fun getCartCount(): Int {
        return _localCart.value.values.sum()
    }

    fun placeOrder(userId: Int) {
        viewModelScope.launch {
            try {
                val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                val products = _localCart.value.map { (product, qty) ->
                    CartProduct(productId = product.id, quantity = qty)
                }

                val cartItem = CartItem(
                    userId = userId,
                    date = date,
                    products = products
                )

                repository.addToCart(cartItem)
                _localCart.value = emptyMap() // Clear after placing order
            } catch (e: Exception) {
                Log.e("CartViewModel", "Error placing order: ${e.localizedMessage}")
            }
        }
    }
}







