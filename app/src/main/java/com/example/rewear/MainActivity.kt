package com.example.rewear

import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.rewear.data.PriceEstimate
import com.example.rewear.data.Product
import com.example.rewear.data.ReWearRepository
import com.example.rewear.data.UserProfile
import com.example.rewear.ui.*
import com.example.rewear.ui.theme.Cream
import com.example.rewear.ui.theme.Dark
import com.example.rewear.ui.theme.Forest
import com.example.rewear.ui.theme.Muted
import com.example.rewear.ui.theme.Orange
import com.example.rewear.ui.theme.ReWearTheme
import com.example.rewear.ui.theme.Sage

private enum class SubRoute {
    NONE,
    CHECKOUT,
    ORDERS,
    MY_LISTINGS,
    ADDRESSES,
    SETTINGS,
    HELP
}

private data class NavTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.WHITE,
                AndroidColor.WHITE
            )
        )

        setContent {
            ReWearTheme {
                val vm: ReWearViewModel = viewModel()
                var showSignUp by remember { mutableStateOf(false) }

                if (vm.isLoggedIn) {
                    ReWearApp(vm = vm)
                } else if (showSignUp) {
                    SignUpScreen(
                        onCreateAccount = { fullName, email, password ->
                            vm.signUp(fullName, email, password)
                        },
                        onBackToLogin = {
                            showSignUp = false
                            vm.clearAuthMessage()
                        },
                        isLoading = vm.authLoading,
                        message = vm.authMessage
                    )
                } else {
                    LoginScreen(
                        onLogin = { email, password, rememberMe ->
                            vm.login(email, password, rememberMe)
                        },
                        onDemoMode = {
                            vm.enterDemoMode()
                        },
                        onForgotPassword = { email ->
                            vm.forgotPassword(email)
                        },
                        onSignUp = {
                            showSignUp = true
                            vm.clearAuthMessage()
                        },
                        isLoading = vm.authLoading,
                        message = vm.authMessage
                    )
                }
            }
        }
    }
}

@Composable
fun ReWearApp(vm: ReWearViewModel) {
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedTab by remember { mutableStateOf("Home") }
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var subRoute by remember { mutableStateOf(SubRoute.NONE) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(vm.statusMessage) {
        val msg = vm.statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.clearStatusMessage()
        }
    }

    BackHandler(enabled = selectedProduct != null || subRoute != SubRoute.NONE || selectedTab == "Wishlist") {
        when {
            selectedProduct != null -> selectedProduct = null
            subRoute != SubRoute.NONE -> subRoute = SubRoute.NONE
            selectedTab == "Wishlist" -> selectedTab = "Home"
        }
    }

    val categories = listOf("All", "Women", "Men", "Kids", "Shoes", "Accessories")

    val catalogProducts = vm.products.filter { product ->
        val matchesSearch =
            search.isBlank() ||
                product.name.contains(search, ignoreCase = true) ||
                product.description.contains(search, ignoreCase = true)
        val matchesCategory =
            selectedCategory == "All" ||
                product.category.equals(selectedCategory, ignoreCase = true)
        matchesSearch && matchesCategory
    }

    val wishlistProducts = vm.products.filter { vm.wishlistIds.contains(it.id) }
    val cartIds = vm.cartItems.map { it.id }.toSet()

    val detail = selectedProduct
    if (detail != null) {
        ProductDetailScreen(
            product = detail,
            isFavorite = vm.wishlistIds.contains(detail.id),
            inCart = vm.cartItems.any { it.id == detail.id },
            onBack = { selectedProduct = null },
            onFavoriteClick = { vm.toggleFavorite(detail.id) },
            onAddToCart = { vm.addToCart(detail) },
            onBuyNow = {
                vm.addToCart(detail) {
                    selectedProduct = null
                    selectedTab = "Cart"
                }
            }
        )
        return
    }

    when (subRoute) {
        SubRoute.CHECKOUT -> {
            CheckoutScreen(
                cartItems = vm.cartItems,
                addresses = vm.addresses,
                defaultName = vm.currentUser?.fullName ?: "",
                isSubmitting = vm.isSubmitting,
                onBack = { subRoute = SubRoute.NONE },
                onPlaceOrder = { method, address ->
                    vm.placeOrder(method, address) {
                        subRoute = SubRoute.ORDERS
                    }
                }
            )
            return
        }
        SubRoute.ORDERS -> {
            OrdersScreen(
                orders = vm.orders,
                onBack = { subRoute = SubRoute.NONE }
            )
            return
        }
        SubRoute.MY_LISTINGS -> {
            MyListingsScreen(
                listings = vm.myListings,
                onBack = { subRoute = SubRoute.NONE },
                onDeleteListing = { vm.deleteListing(it) }
            )
            return
        }
        SubRoute.ADDRESSES -> {
            AddressesScreen(
                addresses = vm.addresses,
                isSubmitting = vm.isSubmitting,
                onBack = { subRoute = SubRoute.NONE },
                onAddAddress = { label, name, phone, street, city, pin ->
                    vm.addAddress(label, name, phone, street, city, pin) {}
                },
                onDeleteAddress = { vm.deleteAddress(it) }
            )
            return
        }
        SubRoute.SETTINGS -> {
            SettingsScreen(
                currentBaseUrl = vm.baseUrl,
                isDemoMode = vm.isDemoMode,
                isTesting = vm.isSubmitting,
                onBack = { subRoute = SubRoute.NONE },
                onSaveBaseUrl = { vm.updateBaseUrl(it) },
                onTestConnection = { vm.testConnection() }
            )
            return
        }
        SubRoute.HELP -> {
            HelpScreen(onBack = { subRoute = SubRoute.NONE })
            return
        }
        SubRoute.NONE -> Unit
    }

    val navTabs = listOf(
        NavTab("Home", Icons.Rounded.Home, Icons.Outlined.Home),
        NavTab("Explore", Icons.Rounded.Search, Icons.Rounded.Search),
        NavTab("Sell", Icons.Rounded.AddCircle, Icons.Rounded.AddCircle),
        NavTab("Cart", Icons.Rounded.ShoppingBag, Icons.Outlined.ShoppingBag),
        NavTab("Profile", Icons.Rounded.Person, Icons.Outlined.Person)
    )

    Scaffold(
        containerColor = Cream,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(containerColor = Color.White, tonalElevation = 4.dp) {
                navTabs.forEach { tab ->
                    val isSelected = selectedTab == tab.title
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedTab = tab.title },
                        icon = {
                            val tint = when {
                                tab.title == "Sell" -> Orange
                                isSelected -> Forest
                                else -> Muted
                            }
                            if (tab.title == "Cart" && vm.cartItems.isNotEmpty()) {
                                BadgedBox(
                                    badge = {
                                        Badge(containerColor = Orange, contentColor = Color.White) {
                                            Text(vm.cartItems.size.toString(), fontSize = 9.sp)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.title,
                                        tint = tint
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.title,
                                    tint = tint,
                                    modifier = Modifier.size(if (tab.title == "Sell") 28.dp else 23.dp)
                                )
                            }
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Forest,
                            selectedTextColor = Forest,
                            indicatorColor = Sage,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        when (selectedTab) {
            "Home" -> HomeScreen(
                padding = padding,
                products = catalogProducts,
                search = search,
                onSearchChange = { search = it },
                categories = categories,
                selectedCategory = selectedCategory,
                onCategoryChange = { selectedCategory = it },
                favorites = vm.wishlistIds,
                cartIds = cartIds,
                wishlistCount = vm.wishlistIds.size,
                cartCount = vm.cartItems.size,
                isDemoMode = vm.isDemoMode,
                isLoading = vm.isLoadingCatalog,
                onProductClick = { selectedProduct = it },
                onFavoriteClick = { vm.toggleFavorite(it) },
                onAddToCart = { vm.addToCart(it) },
                onBuyNow = { product ->
                    vm.addToCart(product) {
                        selectedTab = "Cart"
                    }
                },
                onNavigateTab = { selectedTab = it }
            )

            "Explore" -> ExploreScreen(
                padding = padding,
                products = catalogProducts,
                search = search,
                onSearchChange = { search = it },
                categories = categories,
                selectedCategory = selectedCategory,
                onCategoryChange = { selectedCategory = it },
                favorites = vm.wishlistIds,
                cartIds = cartIds,
                onProductClick = { selectedProduct = it },
                onFavoriteClick = { vm.toggleFavorite(it) },
                onAddToCart = { vm.addToCart(it) },
                onBuyNow = { product ->
                    vm.addToCart(product) {
                        selectedTab = "Cart"
                    }
                }
            )

            "Sell" -> SellScreen(
                padding = padding,
                isSubmitting = vm.isSubmitting,
                isEstimatingPrice = vm.isEstimatingPrice,
                priceEstimate = vm.priceEstimate,
                onEstimatePrice = { uri, condition, type, title, onEstimated ->
                    vm.estimateListingPrice(uri, condition, type, title, onEstimated)
                },
                onSubmitListing = { name, price, condition, type, category, description, imageUri, onReset ->
                    vm.publishListing(
                        name = name,
                        priceText = price,
                        condition = condition,
                        type = type,
                        category = category,
                        description = description,
                        imageUri = imageUri,
                        onSuccess = {
                            vm.clearPriceEstimate()
                            onReset()
                            search = ""
                            selectedCategory = "All"
                            selectedTab = "Home"
                        }
                    )
                }
            )

            "Cart" -> CartScreen(
                padding = padding,
                cartItems = vm.cartItems,
                onProductClick = { selectedProduct = it },
                onRemoveItem = { vm.removeFromCart(it) },
                onProceedToCheckout = { subRoute = SubRoute.CHECKOUT }
            )

            "Wishlist" -> WishlistScreen(
                padding = padding,
                products = wishlistProducts,
                cartIds = cartIds,
                onBackToHome = { selectedTab = "Home" },
                onProductClick = { selectedProduct = it },
                onFavoriteClick = { vm.toggleFavorite(it) },
                onAddToCart = { vm.addToCart(it) },
                onBuyNow = { product ->
                    vm.addToCart(product) {
                        selectedTab = "Cart"
                    }
                }
            )

            "Profile" -> ProfileScreen(
                padding = padding,
                user = vm.currentUser,
                isDemoMode = vm.isDemoMode,
                ordersCount = vm.orders.size,
                listingsCount = vm.myListings.size,
                wishlistCount = vm.wishlistIds.size,
                onStatClick = { target ->
                    when (target) {
                        "Orders" -> subRoute = SubRoute.ORDERS
                        "Listings" -> subRoute = SubRoute.MY_LISTINGS
                        "Wishlist" -> selectedTab = "Wishlist"
                    }
                },
                onOptionClick = { option ->
                    subRoute = when (option) {
                        "My Orders" -> SubRoute.ORDERS
                        "My Listings" -> SubRoute.MY_LISTINGS
                        "Saved Addresses" -> SubRoute.ADDRESSES
                        "Settings" -> SubRoute.SETTINGS
                        else -> SubRoute.HELP
                    }
                },
                onLogout = { vm.logout() }
            )
        }
    }
}

private fun Modifier.fullBleedHorizontal(horizontalPaddingDp: Int): Modifier =
    layout { measurable, constraints ->
        val paddingPx = horizontalPaddingDp.dp.roundToPx()
        val fullWidth = if (constraints.maxWidth == Int.MAX_VALUE) {
            constraints.maxWidth
        } else {
            constraints.maxWidth + paddingPx * 2
        }
        val placeable = measurable.measure(
            constraints.copy(minWidth = fullWidth, maxWidth = fullWidth)
        )
        layout(constraints.maxWidth, placeable.height) {
            placeable.placeRelative(-paddingPx, 0)
        }
    }

@Composable
fun HomeScreen(
    padding: PaddingValues,
    products: List<Product>,
    search: String,
    onSearchChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    favorites: Set<String>,
    cartIds: Set<String>,
    wishlistCount: Int,
    cartCount: Int,
    isDemoMode: Boolean,
    isLoading: Boolean,
    onProductClick: (Product) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit,
    onNavigateTab: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        userScrollEnabled = true,
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(13.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column {
                Header(
                    onWishlistClick = { onNavigateTab("Wishlist") },
                    onCartClick = { onNavigateTab("Cart") },
                    wishlistCount = wishlistCount,
                    cartCount = cartCount
                )

                if (isDemoMode) {
                    Spacer(Modifier.height(8.dp))
                    Surface(color = Sage, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "DEMO MODE (Offline) — Tap Profile → Settings to connect local server",
                            fontSize = 11.sp,
                            color = Forest,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                SearchBar(search = search, onSearchChange = onSearchChange)

                Spacer(Modifier.height(18.dp))

                Text(
                    "SHOP BY CATEGORY",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = Dark
                )

                Spacer(Modifier.height(10.dp))

                LazyRow(
                    modifier = Modifier.fullBleedHorizontal(20),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(categories) { category ->
                        val selected = selectedCategory == category
                        Surface(
                            shape = RoundedCornerShape(30.dp),
                            color = if (selected) Forest else Color.White,
                            shadowElevation = if (selected) 2.dp else 1.dp,
                            modifier = Modifier.clickable { onCategoryChange(category) }
                        ) {
                            Text(
                                text = category,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 9.dp),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selected) Color.White else Dark
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                PromoBanner(onExploreClick = { onNavigateTab("Explore") })

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Fresh Finds",
                            fontSize = 21.sp,
                            color = Dark,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(color = Sage, shape = RoundedCornerShape(20.dp)) {
                            Text(
                                text = "${products.size}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Forest,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        "VIEW ALL →",
                        color = Forest,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onNavigateTab("Explore") }
                    )
                }
            }
        }

        if (isLoading && products.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Forest)
                }
            }
        } else if (products.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = "No items match your current filter.",
                    color = Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        } else {
            items(products, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    isFavorite = favorites.contains(product.id),
                    inCart = cartIds.contains(product.id),
                    onClick = { onProductClick(product) },
                    onFavoriteClick = { onFavoriteClick(product.id) },
                    onAddToCart = { onAddToCart(product) },
                    onBuyNow = { onBuyNow(product) }
                )
            }
        }
    }
}

@Composable
fun ExploreScreen(
    padding: PaddingValues,
    products: List<Product>,
    search: String,
    onSearchChange: (String) -> Unit,
    categories: List<String>,
    selectedCategory: String,
    onCategoryChange: (String) -> Unit,
    favorites: Set<String>,
    cartIds: Set<String>,
    onProductClick: (Product) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit
) {
    var sortOption by remember { mutableStateOf("Newest") }

    val sortedProducts = remember(products, sortOption) {
        when (sortOption) {
            "Price ↑" -> products.sortedBy { it.price }
            "Price ↓" -> products.sortedByDescending { it.price }
            else -> products
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Explore", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Forest)
            Text("${sortedProducts.size} items", fontSize = 13.sp, color = Muted)
        }
        Spacer(Modifier.height(12.dp))
        SearchBar(search = search, onSearchChange = onSearchChange)
        Spacer(Modifier.height(12.dp))

        LazyRow(
            modifier = Modifier.fullBleedHorizontal(20),
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val selected = selectedCategory == category
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = if (selected) Forest else Color.White,
                    shadowElevation = 1.dp,
                    modifier = Modifier.clickable { onCategoryChange(category) }
                ) {
                    Text(
                        text = category,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        fontSize = 11.sp,
                        color = if (selected) Color.White else Dark
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Newest", "Price ↑", "Price ↓").forEach { option ->
                FilterChip(
                    selected = sortOption == option,
                    onClick = { sortOption = option },
                    label = { Text(option, fontSize = 11.sp) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            items(sortedProducts, key = { it.id }) { product ->
                ProductCard(
                    product = product,
                    isFavorite = favorites.contains(product.id),
                    inCart = cartIds.contains(product.id),
                    onClick = { onProductClick(product) },
                    onFavoriteClick = { onFavoriteClick(product.id) },
                    onAddToCart = { onAddToCart(product) },
                    onBuyNow = { onBuyNow(product) }
                )
            }
        }
    }
}

@Composable
fun WishlistScreen(
    padding: PaddingValues,
    products: List<Product>,
    cartIds: Set<String>,
    onBackToHome: () -> Unit,
    onProductClick: (Product) -> Unit,
    onFavoriteClick: (String) -> Unit,
    onAddToCart: (Product) -> Unit,
    onBuyNow: (Product) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text(
            text = "← Back to Home",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Forest,
            modifier = Modifier
                .clickable(onClick = onBackToHome)
                .padding(vertical = 4.dp)
        )
        Spacer(Modifier.height(8.dp))
        Text("My Wishlist", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Forest)
        Spacer(Modifier.height(6.dp))
        Text("Your saved fashion finds.", fontSize = 14.sp, color = Muted)
        Spacer(Modifier.height(20.dp))

        if (products.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = Forest,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Your wishlist is empty", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Dark)
                    Text("Tap the heart on a product to save it.", fontSize = 13.sp, color = Muted)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        isFavorite = true,
                        inCart = cartIds.contains(product.id),
                        onClick = { onProductClick(product) },
                        onFavoriteClick = { onFavoriteClick(product.id) },
                        onAddToCart = { onAddToCart(product) },
                        onBuyNow = { onBuyNow(product) }
                    )
                }
            }
        }
    }
}

@Composable
fun SellScreen(
    padding: PaddingValues,
    isSubmitting: Boolean,
    isEstimatingPrice: Boolean,
    priceEstimate: PriceEstimate?,
    onEstimatePrice: (
        imageUri: Uri,
        condition: String,
        type: String,
        title: String,
        onEstimated: (PriceEstimate) -> Unit
    ) -> Unit,
    onSubmitListing: (
        name: String,
        price: String,
        condition: String,
        type: String,
        category: String,
        description: String,
        imageUri: Uri?,
        onReset: () -> Unit
    ) -> Unit
) {
    var productName by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Good") }
    var type by remember { mutableStateOf("Pre-owned") }
    var category by remember { mutableStateOf("Women") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    val applyEstimate: (PriceEstimate) -> Unit = { est ->
        price = est.suggestedPrice.toString()
        if (est.detectedCategory in listOf("Women", "Men", "Kids", "Shoes", "Accessories")) {
            category = est.detectedCategory
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedImageUri = uri
        if (uri != null) {
            onEstimatePrice(uri, condition, type, productName, applyEstimate)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Sell with ReWear", fontSize = 27.sp, fontWeight = FontWeight.Bold, color = Forest)
        Spacer(Modifier.height(6.dp))
        Text("Upload a photo and let CV estimate a fair price.", fontSize = 14.sp, color = Muted)
        Spacer(Modifier.height(18.dp))

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(175.dp)
                .clickable {
                    imagePicker.launch("image/*")
                }
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (selectedImageUri != null) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Selected item photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Surface(
                        color = Color.Black.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            "Change Photo",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = "Upload photo",
                            tint = Forest,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Tap to upload a product photo",
                            fontSize = 14.sp,
                            color = Forest,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Auto-detects category & suggested price",
                            fontSize = 11.sp,
                            color = Muted
                        )
                    }
                }
            }
        }

        // CV Price Estimator Card
        if (isEstimatingPrice || priceEstimate != null) {
            Spacer(Modifier.height(14.dp))
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Orange,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                "CV Smart Price Estimate",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Forest
                            )
                        }
                        if (selectedImageUri != null && !isEstimatingPrice) {
                            Text(
                                "Re-estimate",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Orange,
                                modifier = Modifier.clickable {
                                    selectedImageUri?.let {
                                        onEstimatePrice(it, condition, type, productName, applyEstimate)
                                    }
                                }
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    if (isEstimatingPrice) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Forest,
                                strokeWidth = 2.dp
                            )
                            Text(
                                "Analyzing photo with Computer Vision...",
                                fontSize = 12.sp,
                                color = Muted
                            )
                        }
                    } else if (priceEstimate != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Suggested: ₹${priceEstimate.suggestedPrice}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Forest
                            )
                            Text(
                                text = "Range: ₹${priceEstimate.minPrice} – ₹${priceEstimate.maxPrice}",
                                fontSize = 11.sp,
                                color = Muted,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        if (priceEstimate.labels.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(priceEstimate.labels) { tag ->
                                    Surface(color = Sage, shape = RoundedCornerShape(20.dp)) {
                                        Text(
                                            text = tag,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Forest,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (priceEstimate.reason.isNotBlank()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = priceEstimate.reason,
                                fontSize = 11.sp,
                                color = Muted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Product Name", fontWeight = FontWeight.SemiBold, color = Dark)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = productName,
            onValueChange = { productName = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter product name") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Price (₹)", fontWeight = FontWeight.SemiBold, color = Dark)
            if (priceEstimate != null) {
                Text(
                    "Auto-filled from CV (editable)",
                    fontSize = 11.sp,
                    color = Forest,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Enter price in ₹ or upload photo to auto-fill") },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Spacer(Modifier.height(16.dp))

        Text("Category", fontWeight = FontWeight.SemiBold, color = Dark)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(listOf("Women", "Men", "Kids", "Shoes", "Accessories")) { option ->
                FilterChip(
                    selected = category == option,
                    onClick = { category = option },
                    label = { Text(option) }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text("Type", fontWeight = FontWeight.SemiBold, color = Dark)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Pre-owned", "Upcycled").forEach { option ->
                FilterChip(
                    selected = type == option,
                    onClick = {
                        type = option
                        selectedImageUri?.let {
                            onEstimatePrice(it, condition, option, productName, applyEstimate)
                        }
                    },
                    label = { Text(option) }
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Text("Condition", fontWeight = FontWeight.SemiBold, color = Dark)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Like New", "Good", "Fair").forEach { option ->
                FilterChip(
                    selected = condition == option,
                    onClick = {
                        condition = option
                        selectedImageUri?.let {
                            onEstimatePrice(it, option, type, productName, applyEstimate)
                        }
                    },
                    label = { Text(option) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("Description", fontWeight = FontWeight.SemiBold, color = Dark)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = { Text("Describe size, fabric, and wear...") },
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                onSubmitListing(
                    productName,
                    price,
                    condition,
                    type,
                    category,
                    description,
                    selectedImageUri
                ) {
                    productName = ""
                    price = ""
                    description = ""
                    selectedImageUri = null
                }
            },
            enabled = !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("PUBLISH LISTING", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ProfileScreen(
    padding: PaddingValues,
    user: UserProfile?,
    isDemoMode: Boolean,
    ordersCount: Int,
    listingsCount: Int,
    wishlistCount: Int,
    onStatClick: (String) -> Unit,
    onOptionClick: (String) -> Unit,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Text("My Profile", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Forest)
        Spacer(Modifier.height(18.dp))

        Surface(
            color = Color.White,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(50.dp))
                            .background(Sage),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = user?.initial() ?: "R",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = Forest
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = user?.fullName?.ifBlank { "Welcome to ReWear!" } ?: "Welcome to ReWear!",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = Dark
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = buildString {
                                append(user?.email?.ifBlank { "Your sustainable fashion journey starts here." } ?: "")
                                if (isDemoMode) append(" • Demo Mode")
                            },
                            fontSize = 12.sp,
                            color = Muted
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = Cream)
                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStat("Orders", ordersCount) { onStatClick("Orders") }
                    ProfileStat("Listings", listingsCount) { onStatClick("Listings") }
                    ProfileStat("Wishlist", wishlistCount) { onStatClick("Wishlist") }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        listOf("My Orders", "My Listings", "Saved Addresses", "Settings", "Help & Support").forEach { title ->
            ProfileOption(title = title, onClick = { onOptionClick(title) })
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest)
        ) {
            Text(
                "LOG OUT",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Cream
            )
        }
    }
}

@Composable
private fun ProfileStat(label: String, count: Int, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = count.toString(),
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Forest
        )
        Text(text = label, fontSize = 11.sp, color = Muted)
    }
}

@Composable
fun ProfileOption(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(18.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Dark)
        Text("→", fontSize = 18.sp, color = Forest)
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ReWearTheme {
        HomeScreen(
            padding = PaddingValues(0.dp),
            products = ReWearRepository.defaultSeedProducts(),
            search = "",
            onSearchChange = {},
            categories = listOf("All", "Women", "Men", "Kids", "Shoes", "Accessories"),
            selectedCategory = "All",
            onCategoryChange = {},
            favorites = setOf("prod_1"),
            cartIds = setOf("prod_2"),
            wishlistCount = 1,
            cartCount = 1,
            isDemoMode = true,
            isLoading = false,
            onProductClick = {},
            onFavoriteClick = {},
            onAddToCart = {},
            onBuyNow = {},
            onNavigateTab = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SellScreenPreview() {
    ReWearTheme {
        SellScreen(
            padding = PaddingValues(0.dp),
            isSubmitting = false,
            isEstimatingPrice = false,
            priceEstimate = PriceEstimate(
                suggestedPrice = 849,
                minPrice = 720,
                maxPrice = 980,
                detectedCategory = "Women",
                detectedItem = "Jacket / Outerwear",
                labels = listOf("Jacket", "Denim", "Outerwear"),
                reason = "Detected Jacket, Denim • Adjusted for Good pre-owned & 2 similar listings."
            ),
            onEstimatePrice = { _, _, _, _, _ -> },
            onSubmitListing = { _, _, _, _, _, _, _, _ -> }
        )
    }
}
