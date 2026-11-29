package com.example.rewear.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.rewear.R
import com.example.rewear.data.Product
import com.example.rewear.ui.theme.Cream
import com.example.rewear.ui.theme.Dark
import com.example.rewear.ui.theme.Forest
import com.example.rewear.ui.theme.Muted
import com.example.rewear.ui.theme.Orange
import com.example.rewear.ui.theme.Sage

@Composable
fun ProductImage(
    product: Product,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    when {
        product.drawableRes != null -> {
            Image(
                painter = painterResource(id = product.drawableRes),
                contentDescription = product.name,
                modifier = modifier,
                contentScale = contentScale
            )
        }
        product.imageUrl.isNotBlank() -> {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                placeholder = painterResource(id = R.drawable.white_shirt),
                error = painterResource(id = R.drawable.white_shirt),
                modifier = modifier,
                contentScale = contentScale
            )
        }
        else -> {
            Box(
                modifier = modifier.background(Sage),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.name.take(1).uppercase(),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Forest
                )
            }
        }
    }
}

@Composable
fun Header(
    onWishlistClick: () -> Unit,
    onCartClick: () -> Unit,
    wishlistCount: Int,
    cartCount: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "ReWear.",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Forest
            )
            Text(
                text = "GOOD STYLE. SECOND LIFE.",
                fontSize = 9.sp,
                letterSpacing = 2.sp,
                color = Dark
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(42.dp)
                    .clickable(onClick = onWishlistClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = "Wishlist",
                        tint = Forest,
                        modifier = Modifier.size(21.dp)
                    )
                    if (wishlistCount > 0) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp),
                            color = Orange,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = wishlistCount.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                            )
                        }
                    }
                }
            }

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .size(42.dp)
                    .clickable(onClick = onCartClick)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.ShoppingBag,
                        contentDescription = "Cart",
                        tint = Forest,
                        modifier = Modifier.size(21.dp)
                    )
                    if (cartCount > 0) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp),
                            color = Orange,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = cartCount.toString(),
                                color = Color.White,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 0.5.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchBar(
    search: String,
    onSearchChange: (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = Forest,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = search,
                onValueChange = onSearchChange,
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = TextStyle(color = Dark, fontSize = 14.sp),
                decorationBox = { innerTextField ->
                    Box {
                        if (search.isEmpty()) {
                            Text(
                                "Search pre-loved fashion...",
                                color = Muted,
                                fontSize = 14.sp
                            )
                        }
                        innerTextField()
                    }
                }
            )
            if (search.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = Muted,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onSearchChange("") }
                )
            }
        }
    }
}

@Composable
fun PromoBanner(onExploreClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(Forest, Color(0xFF235C4D))
                )
            )
            .padding(horizontal = 18.dp, vertical = 16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Recycling,
                            contentDescription = null,
                            tint = Orange,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            "PRE-LOVED. RE-LOVED.",
                            color = Orange,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Good style.\nSecond life.",
                        color = Color.White,
                        fontSize = 23.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Curated thrift & upcycled fashion.",
                        color = Sage,
                        fontSize = 12.sp
                    )
                }
                Spacer(Modifier.width(12.dp))
                Surface(
                    color = Orange,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.clickable(onClick = onExploreClick)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "EXPLORE",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    isFavorite: Boolean,
    inCart: Boolean = false,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Cream)
            ) {
                ProductImage(
                    product = product,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    color = Color.White.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        product.condition,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                        color = Forest,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clickable(onClick = onFavoriteClick),
                    color = Color.White.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Orange else Forest,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            val isUpcycled = product.type.equals("Upcycled", ignoreCase = true)
            Text(
                "${product.type.uppercase()} • ${product.category.uppercase()}",
                color = if (isUpcycled) Orange else Muted,
                fontSize = 9.sp,
                fontWeight = if (isUpcycled) FontWeight.Bold else FontWeight.Medium,
                letterSpacing = 0.8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                product.name,
                fontSize = 14.sp,
                color = Dark,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                product.formattedPrice(),
                fontSize = 16.sp,
                color = Forest,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(10.dp))

            Button(
                onClick = onAddToCart,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (inCart) Sage else Forest,
                    contentColor = if (inCart) Forest else Color.White
                ),
                contentPadding = PaddingValues(4.dp)
            ) {
                Text(
                    text = if (inCart) "IN CART ✓" else "ADD TO CART",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(6.dp))

            OutlinedButton(
                onClick = onBuyNow,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp),
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(4.dp)
            ) {
                Text("BUY NOW", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Forest)
            }
        }
    }
}
