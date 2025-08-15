package com.example.demokart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.demokart.ui.components.RazorpayHelper
import com.example.demokart.ui.navigation.NavGraph
import com.example.demokart.ui.theme.DemoKartTheme
import com.razorpay.Checkout
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity(), RazorpayHelper.PaymentResultListenerWrapper {

    private var onSuccessCallback: ((String) -> Unit)? = null
    private var onFailureCallback: ((String) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Checkout.preload(applicationContext)

        setContent {
            DemoKartTheme {
                NavGraph()
            }
        }
    }

    override fun onPaymentSuccess(razorpayPaymentID: String) {
        onSuccessCallback?.invoke(razorpayPaymentID)
    }

    override fun onPaymentError(code: Int, response: String?) {
        onFailureCallback?.invoke(response ?: "Unknown error")
    }

    override fun setRazorpayResultCallback(
        onSuccess: (String) -> Unit,
        onFailure: (String) -> Unit
    ) {
        onSuccessCallback = onSuccess
        onFailureCallback = onFailure
    }
}

