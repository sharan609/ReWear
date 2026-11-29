package com.example.rewear.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rewear.data.Product
import com.example.rewear.ui.theme.Cream
import com.example.rewear.ui.theme.Dark
import com.example.rewear.ui.theme.Forest
import com.example.rewear.ui.theme.Muted
import com.example.rewear.ui.theme.Orange
import com.example.rewear.ui.theme.Sage

@Composable
fun ProductDetailScreen(
    product: Product,
    isFavorite: Boolean,
    inCart: Boolean,
    onBack: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Forest,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Back",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Forest
                )
            }
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clickable(onClick = onFavoriteClick),
                color = Color.White,
                shadowElevation = 2.dp,
                shape = RoundedCornerShape(50)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Orange else Forest,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            ProductImage(
                product = product,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
                    .clip(RoundedCornerShape(20.dp))
            )

            Spacer(Modifier.height(18.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(color = Sage, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = product.condition,
                        color = Forest,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(color = Color.White, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = "${product.type} • ${product.category}",
                        color = Dark,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = product.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = product.formattedPrice(),
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Forest
            )

            Spacer(Modifier.height(16.dp))

            if (product.sellerName.isNotBlank()) {
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "SELLER",
                            fontSize = 10.sp,
                            letterSpacing = 1.sp,
                            color = Muted,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = product.sellerName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Dark
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            Text(
                text = "Description",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Dark
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = product.description.ifBlank {
                    "Pre-loved piece in ${product.condition.lowercase()} condition, ready for its second life."
                },
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Muted
            )

            Spacer(Modifier.height(16.dp))

            Surface(
                color = Sage,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Recycling,
                        contentDescription = null,
                        tint = Forest,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = "Conscious Choice",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Forest
                        )
                        Text(
                            text = "Choosing pre-loved extends garment life and reduces textile waste.",
                            fontSize = 12.sp,
                            color = Dark
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }

        Surface(color = Color.White, shadowElevation = 6.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onAddToCart,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (inCart) "IN CART" else "ADD TO CART",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Forest
                    )
                }
                Button(
                    onClick = onBuyNow,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Forest)
                ) {
                    Text(
                        text = "BUY NOW",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
