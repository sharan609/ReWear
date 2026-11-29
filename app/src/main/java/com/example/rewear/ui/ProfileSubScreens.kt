package com.example.rewear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.example.rewear.data.Order
import com.example.rewear.data.Product
import com.example.rewear.ui.theme.Cream
import com.example.rewear.ui.theme.DangerRed
import com.example.rewear.ui.theme.Dark
import com.example.rewear.ui.theme.Forest
import com.example.rewear.ui.theme.Muted
import com.example.rewear.ui.theme.Sage

@Composable
private fun SubScreenTopBar(title: String, onBack: () -> Unit) {
    Column {
        Text(
            text = "← Back to Profile",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = Forest,
            modifier = Modifier
                .clickable(onClick = onBack)
                .padding(vertical = 4.dp)
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = title,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Forest
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun OrdersScreen(
    orders: List<Order>,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        SubScreenTopBar("My Orders", onBack)

        if (orders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No orders placed yet.", color = Muted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(orders, key = { it.id }) { order ->
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(order.id, fontWeight = FontWeight.Bold, color = Forest)
                                Surface(color = Sage, shape = RoundedCornerShape(20.dp)) {
                                    Text(
                                        order.status,
                                        fontSize = 11.sp,
                                        color = Forest,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            order.items.forEach { item ->
                                Text(
                                    "• ${item.name} (${item.formattedPrice()})",
                                    fontSize = 13.sp,
                                    color = Dark
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Payment: ${order.paymentMethod}",
                                fontSize = 12.sp,
                                color = Muted
                            )
                            Text(
                                "Deliver to: ${order.shippingAddress}",
                                fontSize = 12.sp,
                                color = Muted
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Total: ${order.formattedTotal()}",
                                fontWeight = FontWeight.Bold,
                                color = Forest,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyListingsScreen(
    listings: List<Product>,
    onBack: () -> Unit,
    onDeleteListing: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        SubScreenTopBar("My Listings", onBack)

        if (listings.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("You haven't listed any items yet.", color = Muted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(listings, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductImage(
                            product = item,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, fontWeight = FontWeight.Bold, color = Dark)
                            Text(item.formattedPrice(), fontWeight = FontWeight.Bold, color = Forest)
                            Text(
                                "${item.category} • ${item.condition} • ${item.status.uppercase()}",
                                fontSize = 11.sp,
                                color = Muted
                            )
                        }
                        TextButton(onClick = { onDeleteListing(item.id) }) {
                            Text("Delete", color = DangerRed, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddressesScreen(
    addresses: List<Address>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onAddAddress: (label: String, recipient: String, phone: String, street: String, city: String, pincode: String) -> Unit,
    onDeleteAddress: (String) -> Unit
) {
    var label by remember { mutableStateOf("Home") }
    var recipient by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        SubScreenTopBar("Saved Addresses", onBack)

        addresses.forEach { addr ->
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(addr.label, fontWeight = FontWeight.Bold, color = Forest)
                        Text(addr.formatted(), fontSize = 13.sp, color = Dark)
                    }
                    TextButton(onClick = { onDeleteAddress(addr.id) }) {
                        Text("Remove", color = DangerRed, fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add New Address", fontWeight = FontWeight.Bold, color = Dark, fontSize = 15.sp)
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Label (Home / Work)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = recipient,
                    onValueChange = { recipient = it },
                    label = { Text("Recipient Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text("Street / Area") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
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
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        onAddAddress(label, recipient, phone, street, city, pincode)
                        recipient = ""
                        phone = ""
                        street = ""
                        city = ""
                        pincode = ""
                    },
                    enabled = !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest)
                ) {
                    Text("SAVE ADDRESS", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    currentBaseUrl: String,
    isDemoMode: Boolean,
    isTesting: Boolean,
    onBack: () -> Unit,
    onSaveBaseUrl: (String) -> Unit,
    onTestConnection: () -> Unit
) {
    var urlInput by remember(currentBaseUrl) { mutableStateOf(currentBaseUrl) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        SubScreenTopBar("Settings", onBack)

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Backend Server URL", fontWeight = FontWeight.Bold, color = Dark, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Use http://10.0.2.2:3000/ on an Android Emulator, or http://<PC-IP>:3000/ on a physical phone.",
                    fontSize = 12.sp,
                    color = Muted
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onSaveBaseUrl(urlInput) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Forest)
                    ) {
                        Text("Save URL")
                    }
                    OutlinedButton(
                        onClick = {
                            onSaveBaseUrl(urlInput)
                            onTestConnection()
                        },
                        enabled = !isTesting,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (isTesting) "Testing..." else "Test Server", color = Forest)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (isDemoMode) "Current mode: Offline Demo Mode" else "Current mode: REST API Backend",
                    fontSize = 12.sp,
                    color = Forest,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
    ) {
        SubScreenTopBar("Help & Support", onBack)

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("How ReWear Works", fontWeight = FontWeight.Bold, color = Forest, fontSize = 16.sp)
                Text("• Browse pre-loved and upcycled fashion by category or search.", fontSize = 13.sp, color = Dark)
                Text("• Tap any item to view full details and seller information.", fontSize = 13.sp, color = Dark)
                Text("• Use the Sell tab to upload a photo and publish a listing.", fontSize = 13.sp, color = Dark)
                Text("• Seeded backend demo login: demo@rewear.app / demo123.", fontSize = 13.sp, color = Muted)
            }
        }
    }
}
