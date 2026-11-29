package com.example.rewear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rewear.data.Address
import com.example.rewear.data.Product
import com.example.rewear.ui.theme.Cream
import com.example.rewear.ui.theme.Dark
import com.example.rewear.ui.theme.Forest
import com.example.rewear.ui.theme.Muted
import com.example.rewear.ui.theme.Sage
import java.util.Locale

@Composable
fun CheckoutScreen(
    cartItems: List<Product>,
    addresses: List<Address>,
    defaultName: String,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onPlaceOrder: (paymentMethod: String, shippingAddress: String) -> Unit
) {
    val total = cartItems.sumOf { it.price }
    var selectedAddressId by remember(addresses) {
        mutableStateOf(addresses.firstOrNull()?.id ?: "NEW")
    }
    var recipientName by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("Cash on Delivery") }

    val selectedSavedAddress = addresses.find { it.id == selectedAddressId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        Text(
            text = "← Back to Cart",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Forest,
            modifier = Modifier
                .clickable(enabled = !isSubmitting, onClick = onBack)
                .padding(vertical = 4.dp)
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = "Checkout",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Forest
        )

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Order Items Summary
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Order Summary (${cartItems.size} items)",
                        fontWeight = FontWeight.Bold,
                        color = Dark,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    cartItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = item.name,
                                fontSize = 13.sp,
                                color = Dark,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = item.formattedPrice(),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Forest
                            )
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total Payable", fontWeight = FontWeight.Bold, color = Dark)
                        Text(
                            text = "₹${String.format(Locale.US, "%.2f", total)}",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = Forest
                        )
                    }
                }
            }

            // Shipping Address
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Shipping Address",
                        fontWeight = FontWeight.Bold,
                        color = Dark,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(10.dp))

                    addresses.forEach { addr ->
                        val selected = selectedAddressId == addr.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) Sage else Cream)
                                .clickable { selectedAddressId = addr.id }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { selectedAddressId = addr.id }
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(addr.label, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Forest)
                                Text(addr.formatted(), fontSize = 12.sp, color = Dark)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selectedAddressId == "NEW") Sage else Cream)
                            .clickable { selectedAddressId = "NEW" }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedAddressId == "NEW",
                            onClick = { selectedAddressId = "NEW" }
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Enter a delivery address", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Forest)
                    }

                    if (selectedAddressId == "NEW") {
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = recipientName,
                            onValueChange = { recipientName = it },
                            label = { Text("Recipient Name") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = street,
                            onValueChange = { street = it },
                            label = { Text("Street / House / Area") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("City") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = pincode,
                                onValueChange = { pincode = it },
                                label = { Text("Pincode") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            // Payment Method
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Payment Method",
                        fontWeight = FontWeight.Bold,
                        color = Dark,
                        fontSize = 15.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    listOf("Cash on Delivery", "UPI (Simulated)", "Card (Simulated)").forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { paymentMethod = method }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = paymentMethod == method,
                                onClick = { paymentMethod = method }
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(method, fontSize = 14.sp, color = Dark)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Button(
            onClick = {
                val finalAddress = if (selectedSavedAddress != null) {
                    selectedSavedAddress.formatted()
                } else if (recipientName.isNotBlank() && phone.isNotBlank() && street.isNotBlank() && city.isNotBlank() && pincode.isNotBlank()) {
                    "$recipientName, $street, $city - $pincode ($phone)"
                } else {
                    ""
                }
                onPlaceOrder(paymentMethod, finalAddress)
            },
            enabled = !isSubmitting && cartItems.isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("PLACE ORDER", fontWeight = FontWeight.Bold)
            }
        }
    }
}
