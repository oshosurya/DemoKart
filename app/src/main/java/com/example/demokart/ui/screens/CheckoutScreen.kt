package com.example.demokart.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.example.demokart.ui.components.CheckoutItemRow
import com.example.demokart.ui.components.RazorpayHelper
import com.example.demokart.ui.components.RazorpayHelper.PaymentResultListenerWrapper
import com.example.demokart.ui.viewmodels.CartViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    userId: Int,
    onBack: () -> Unit,
    total: Double,
    onPlaceOrder: () -> Unit,
    cartViewModel: CartViewModel
) {
    val context = LocalContext.current
    val activity = context as? Activity

    var showPaymentButton by remember { mutableStateOf(true) }
    var paymentError by remember { mutableStateOf<String?>(null) }
    var phoneNumber by remember { mutableStateOf("") }

    val cartItems = cartViewModel.localCart.value.toList()

    LaunchedEffect(Unit) {
        if (activity is PaymentResultListenerWrapper) {
            activity.setRazorpayResultCallback(
                onSuccess = {
                    cartViewModel.placeOrder(userId)
                    onPlaceOrder()
                },
                onFailure = {
                    paymentError = "Payment Failed: $it"
                    showPaymentButton = true
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Main Content
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxSize()
            ) {
                Text(
                    "Order Summary",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(cartItems) { (product, quantity) ->
                        CheckoutItemRow(product = product, productQuantity = quantity)
                    }
                }

                HorizontalDivider(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                )

                Text(
                    "Total: ₹${"%.2f".format(total)}",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(modifier = Modifier.height(20.dp))

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = {
                        phoneNumber = it.filter { char -> char.isDigit() }.take(10)
                    },
                    label = { Text("Phone Number For Payment") },
                    placeholder = { Text("Enter 10-digit number") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                )

                Button(
                    onClick = {
                        if (activity != null && phoneNumber.length == 10) {
                            showPaymentButton = false
                            RazorpayHelper.startPayment(
                                activity = activity,
                                amountInRupees = total,
                                userEmail = "user@example.com",
                                userContact = phoneNumber,
                                onSuccess = {
                                    cartViewModel.placeOrder(userId)
                                    onPlaceOrder()
                                },
                                onFailure = {
                                    paymentError = "Payment Cancelled: Try Again"
                                    showPaymentButton = true
                                }
                            )
                        } else {
                            paymentError = "Please enter a valid 10-digit number"
                        }
                    },
                    enabled = showPaymentButton,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pay with Razorpay")
                }
            }

            // Error Dialog Overlay
            paymentError?.let { errorMsg ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .clickable { paymentError = null },
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(8.dp),
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(0.7f)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = "Error Icon",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(40.dp)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Payment Failed",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { paymentError = null },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("OK")
                            }
                        }
                    }
                }
            }
        }
    }
}



