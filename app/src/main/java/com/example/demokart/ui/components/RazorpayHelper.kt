package com.example.demokart.ui.components

import android.app.Activity
import android.util.Log
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import org.json.JSONObject

object RazorpayHelper {

    fun startPayment(
        activity: Activity,
        amountInRupees: Double,
        userEmail: String,
        userContact: String,
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val checkout = Checkout()
        checkout.setKeyID("rzp_test_obm1F44juvnmal")

        try {
            val options = JSONObject().apply {
                put("name", "DemoKart")
                put("description", "E-Commerce Transaction")
                put("theme.color", "#3399cc")
                put("currency", "INR")
                put("amount", (amountInRupees * 100).toInt()) // Razorpay accepts amount in paisa
                put("prefill", JSONObject().apply {
                    put("email", userEmail)
                    put("contact", userContact)
                })
            }

            checkout.open(activity, options)

            // Set result listener
            if (activity is PaymentResultListenerWrapper) {
                activity.setRazorpayResultCallback(onSuccess, onFailure)
            }

        } catch (e: Exception) {
            onFailure(e.message ?: "Unexpected error")
            Log.e("RazorpayHelper", "Error in starting Razorpay Checkout", e)
        }
    }

    interface PaymentResultListenerWrapper : PaymentResultListener {
        fun setRazorpayResultCallback(
            onSuccess: (String) -> Unit,
            onFailure: (String) -> Unit
        )
    }
}



