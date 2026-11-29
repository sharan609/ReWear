package com.example.rewear

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rewear.data.Product
import com.example.rewear.data.ReWearRepository
import com.example.rewear.ui.ProductImage
import com.example.rewear.ui.theme.Cream
import com.example.rewear.ui.theme.DangerRed
import com.example.rewear.ui.theme.Forest
import com.example.rewear.ui.theme.Muted
import com.example.rewear.ui.theme.ReWearTheme
import java.util.Locale

@Composable
fun CartScreen(
    padding: PaddingValues,
    cartItems: List<Product>,
    onProductClick: (Product) -> Unit,
    onRemoveItem: (Product) -> Unit,
    onProceedToCheckout: () -> Unit
) {
    val total = cartItems.sumOf { it.price }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .padding(20.dp)
    ) {
        Text(
            text = "My Cart",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Forest
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "${cartItems.size} items in your cart",
            color = Muted,
            fontSize = 14.sp
        )

        Spacer(Modifier.height(20.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = null,
                        tint = Forest,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Your cart is empty",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forest
                    )
                    Text(
                        text = "Discover something you love!",
                        fontSize = 13.sp,
                        color = Muted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(items = cartItems, key = { it.id }) { product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White)
                            .clickable { onProductClick(product) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProductImage(
                            product = product,
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = product.name,
                                fontWeight = FontWeight.SemiBold,
                                color = Forest
                            )
                            Text(
                                text = product.formattedPrice(),
                                fontWeight = FontWeight.Bold,
                                color = Forest
                            )
                            Text(
                                text = "${product.condition} • ${product.category}",
                                fontSize = 12.sp,
                                color = Muted
                            )
                            TextButton(
                                onClick = { onRemoveItem(product) },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(text = "Remove", color = DangerRed)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Total: ₹${String.format(Locale.US, "%.2f", total)}",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Forest
            )

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onProceedToCheckout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Forest)
            ) {
                Text(text = "PROCEED TO CHECKOUT", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CartScreenPreview() {
    ReWearTheme {
        CartScreen(
            padding = PaddingValues(0.dp),
            cartItems = ReWearRepository.defaultSeedProducts().take(2),
            onProductClick = {},
            onRemoveItem = {},
            onProceedToCheckout = {}
        )
    }
}
