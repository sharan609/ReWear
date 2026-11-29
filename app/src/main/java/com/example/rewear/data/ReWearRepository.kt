package com.example.rewear.data

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.example.rewear.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.UUID

class ReWearRepository(
    private val context: Context,
    private val sessionManager: SessionManager,
    private val apiClient: ApiClient = ApiClient(sessionManager)
) {

    // In-memory state used when running in Demo / Offline mode
    private val demoProducts = defaultSeedProducts().toMutableList()
    private val demoWishlist = mutableSetOf<String>()
    private val demoCart = mutableListOf<String>()
    private val demoAddresses = mutableListOf(
        Address(
            id = "addr_demo_1",
            label = "Home",
            recipientName = "ReWear Demo User",
            phone = "9876543210",
            street = "12 MG Road, Indiranagar",
            city = "Bengaluru",
            pincode = "560038"
        )
    )
    private val demoOrders = mutableListOf<Order>()

    val isDemoMode: Boolean
        get() = sessionManager.isDemoMode

    fun getCurrentUser(): UserProfile? = sessionManager.getUser()

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun getBaseUrl(): String = sessionManager.baseUrl

    fun setBaseUrl(url: String) {
        sessionManager.baseUrl = url
    }

    fun enterDemoMode(): UserProfile {
        val user = UserProfile(
            id = "demo_user",
            fullName = "ReWear Demo User",
            email = "demo@rewear.app"
        )
        sessionManager.isDemoMode = true
        sessionManager.saveUser(user)
        return user
    }

    fun logout() {
        sessionManager.clearSession()
    }

    suspend fun login(email: String, password: String, rememberMe: Boolean): Result<UserProfile> =
        withContext(Dispatchers.IO) {
            try {
                val res = apiClient.api().login(LoginRequest(email, password))
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    sessionManager.saveSession(body.token, body.user, rememberMe)
                    Result.success(body.user)
                } else {
                    Result.failure(Exception(ApiClient.extractError(res, "Login failed.")))
                }
            } catch (e: IOException) {
                Result.failure(
                    Exception(
                        "Cannot reach backend at ${sessionManager.baseUrl} (${e.javaClass.simpleName}: ${e.message}). Start `node backend/server.js` or tap 'Explore in Demo Mode'."
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun signUp(fullName: String, email: String, password: String): Result<UserProfile> =
        withContext(Dispatchers.IO) {
            try {
                val res = apiClient.api().signUp(SignUpRequest(fullName, email, password))
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    sessionManager.saveSession(body.token, body.user, remember = true)
                    Result.success(body.user)
                } else {
                    Result.failure(Exception(ApiClient.extractError(res, "Account creation failed.")))
                }
            } catch (e: IOException) {
                Result.failure(
                    Exception(
                        "Cannot reach backend at ${sessionManager.baseUrl} (${e.javaClass.simpleName}: ${e.message}). Start `node backend/server.js` or use Demo Mode."
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun forgotPassword(email: String): Result<String> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            return@withContext Result.success("Demo mode: password reset link simulated for $email.")
        }
        try {
            val res = apiClient.api().forgotPassword(ForgotPasswordRequest(email))
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.message)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Unable to reset password.")))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Cannot reach backend at ${sessionManager.baseUrl}."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchProducts(): Result<List<Product>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            return@withContext Result.success(demoProducts.filter { it.status == "available" })
        }
        try {
            val res = apiClient.api().getProducts()
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.products)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to load products.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchWishlistIds(): Result<Set<String>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            return@withContext Result.success(demoWishlist.toSet())
        }
        try {
            val res = apiClient.api().getWishlist()
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.productIds.toSet())
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to load wishlist.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleWishlist(productId: String, currentlyFavorite: Boolean): Result<Set<String>> =
        withContext(Dispatchers.IO) {
            if (isDemoMode) {
                if (currentlyFavorite) demoWishlist.remove(productId) else demoWishlist.add(productId)
                return@withContext Result.success(demoWishlist.toSet())
            }
            try {
                val res = if (currentlyFavorite) {
                    apiClient.api().removeFromWishlist(productId)
                } else {
                    apiClient.api().addToWishlist(productId)
                }
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    Result.success(body.productIds.toSet())
                } else {
                    Result.failure(Exception(ApiClient.extractError(res, "Failed to update wishlist.")))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun fetchCart(): Result<List<Product>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            val items = demoCart.mapNotNull { id ->
                demoProducts.find { it.id == id && it.status == "available" }
            }
            return@withContext Result.success(items)
        }
        try {
            val res = apiClient.api().getCart()
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.items)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to load cart.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addToCart(productId: String): Result<List<Product>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            if (!demoCart.contains(productId)) demoCart.add(productId)
            val items = demoCart.mapNotNull { id ->
                demoProducts.find { it.id == id && it.status == "available" }
            }
            return@withContext Result.success(items)
        }
        try {
            val res = apiClient.api().addToCart(productId)
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.items)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to add item to cart.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removeFromCart(productId: String): Result<List<Product>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            demoCart.remove(productId)
            val items = demoCart.mapNotNull { id ->
                demoProducts.find { it.id == id && it.status == "available" }
            }
            return@withContext Result.success(items)
        }
        try {
            val res = apiClient.api().removeFromCart(productId)
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.items)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to remove item.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createListing(
        name: String,
        price: Double,
        condition: String,
        type: String,
        category: String,
        description: String,
        imageUri: Uri?
    ): Result<Product> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            val user = getCurrentUser()
            val newProduct = Product(
                id = "prod_demo_${UUID.randomUUID().toString().take(6)}",
                name = name,
                price = price,
                condition = condition,
                type = type,
                category = category,
                description = description,
                imageUrl = imageUri?.toString().orEmpty(),
                drawableRes = if (imageUri == null) R.drawable.white_shirt else null,
                sellerId = user?.id ?: "demo_user",
                sellerName = user?.fullName ?: "ReWear Demo User",
                status = "available",
                createdAt = "Just now"
            )
            demoProducts.add(0, newProduct)
            return@withContext Result.success(newProduct)
        }

        try {
            val encodedImage = imageUri?.let { encodeUriToBase64(it) }
            val res = apiClient.api().createProduct(
                CreateProductRequest(
                    name = name,
                    price = price,
                    condition = condition,
                    type = type,
                    category = category,
                    description = description,
                    imageBase64 = encodedImage?.first,
                    imageExt = encodedImage?.second
                )
            )
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.product)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to publish listing.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchMyListings(): Result<List<Product>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            val uid = getCurrentUser()?.id ?: "demo_user"
            return@withContext Result.success(demoProducts.filter { it.sellerId == uid })
        }
        try {
            val res = apiClient.api().getMyListings()
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.products)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to load listings.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteListing(productId: String): Result<Unit> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            demoProducts.removeAll { it.id == productId }
            demoCart.remove(productId)
            demoWishlist.remove(productId)
            return@withContext Result.success(Unit)
        }
        try {
            val res = apiClient.api().deleteProduct(productId)
            if (res.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to delete listing.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchAddresses(): Result<List<Address>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            return@withContext Result.success(demoAddresses.toList())
        }
        try {
            val res = apiClient.api().getAddresses()
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.addresses)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to load addresses.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addAddress(
        label: String,
        recipientName: String,
        phone: String,
        street: String,
        city: String,
        pincode: String
    ): Result<List<Address>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            val addr = Address(
                id = "addr_${UUID.randomUUID().toString().take(6)}",
                label = label,
                recipientName = recipientName,
                phone = phone,
                street = street,
                city = city,
                pincode = pincode
            )
            demoAddresses.add(0, addr)
            return@withContext Result.success(demoAddresses.toList())
        }
        try {
            val res = apiClient.api().addAddress(
                CreateAddressRequest(label, recipientName, phone, street, city, pincode)
            )
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.addresses)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to save address.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAddress(id: String): Result<List<Address>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            demoAddresses.removeAll { it.id == id }
            return@withContext Result.success(demoAddresses.toList())
        }
        try {
            val res = apiClient.api().deleteAddress(id)
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.addresses)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to delete address.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchOrders(): Result<List<Order>> = withContext(Dispatchers.IO) {
        if (isDemoMode) {
            return@withContext Result.success(demoOrders.toList())
        }
        try {
            val res = apiClient.api().getOrders()
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body.orders)
            } else {
                Result.failure(Exception(ApiClient.extractError(res, "Failed to load orders.")))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun placeOrder(paymentMethod: String, shippingAddress: String): Result<Order> =
        withContext(Dispatchers.IO) {
            if (isDemoMode) {
                val items = demoCart.mapNotNull { id ->
                    demoProducts.find { it.id == id && it.status == "available" }
                }
                if (items.isEmpty()) {
                    return@withContext Result.failure(Exception("Your cart is empty."))
                }
                val order = Order(
                    id = "ORD-${System.currentTimeMillis().toString().takeLast(6)}",
                    buyerId = getCurrentUser()?.id ?: "demo_user",
                    buyerEmail = getCurrentUser()?.email ?: "demo@rewear.app",
                    items = items,
                    total = items.sumOf { it.price },
                    paymentMethod = paymentMethod,
                    shippingAddress = shippingAddress,
                    status = "Confirmed",
                    createdAt = "Just now"
                )
                val boughtIds = items.map { it.id }.toSet()
                for (i in demoProducts.indices) {
                    if (demoProducts[i].id in boughtIds) {
                        demoProducts[i] = demoProducts[i].copy(status = "sold")
                    }
                }
                demoCart.clear()
                demoOrders.add(0, order)
                return@withContext Result.success(order)
            }

            try {
                val res = apiClient.api().createOrder(
                    CreateOrderRequest(paymentMethod = paymentMethod, shippingAddress = shippingAddress)
                )
                val body = res.body()
                if (res.isSuccessful && body != null) {
                    Result.success(body.order)
                } else {
                    Result.failure(Exception(ApiClient.extractError(res, "Checkout failed.")))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun testConnection(): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val res = apiClient.api().health()
            if (res.isSuccessful && res.body()?.ok == true) {
                Result.success(true)
            } else {
                Result.failure(Exception("Server responded with HTTP ${res.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun estimatePriceFromPhoto(
        imageUri: Uri,
        condition: String,
        type: String,
        title: String
    ): Result<PriceEstimate> = withContext(Dispatchers.IO) {
        val labels = VisionAnalyzer.analyzeImage(context, imageUri)
        if (isDemoMode) {
            return@withContext Result.success(localFallbackEstimate(labels, condition, type, title))
        }
        try {
            val encoded = encodeUriToBase64(imageUri)
            val res = apiClient.api().estimatePrice(
                EstimatePriceRequest(
                    visionLabels = labels,
                    condition = condition,
                    type = type,
                    title = title,
                    imageBase64 = encoded?.first
                )
            )
            val body = res.body()
            if (res.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.success(localFallbackEstimate(labels, condition, type, title))
            }
        } catch (_: Exception) {
            Result.success(localFallbackEstimate(labels, condition, type, title))
        }
    }

    private fun localFallbackEstimate(
        labels: List<VisionLabelDto>,
        condition: String,
        type: String,
        title: String
    ): PriceEstimate {
        val textBlob = (labels.map { it.text } + title).joinToString(" ").lowercase()
        val (base, cat, item) = when {
            listOf("sneaker", "shoe", "boot", "footwear").any { textBlob.contains(it) } ->
                Triple(1150.0, "Shoes", "Footwear")
            listOf("jacket", "coat", "blazer", "denim", "outerwear").any { textBlob.contains(it) } ->
                Triple(880.0, "Women", "Jacket / Outerwear")
            listOf("hoodie", "sweatshirt", "sweater").any { textBlob.contains(it) } ->
                Triple(760.0, "Men", "Hoodie / Knitwear")
            listOf("dress", "skirt", "gown").any { textBlob.contains(it) } ->
                Triple(690.0, "Women", "Dress / Skirt")
            listOf("bag", "tote", "backpack", "purse", "sunglasses", "eyewear", "belt", "watch").any { textBlob.contains(it) } ->
                Triple(520.0, "Accessories", "Accessory / Bag")
            listOf("kid", "child", "baby", "toddler").any { textBlob.contains(it) } ->
                Triple(520.0, "Kids", "Kids Wear")
            else -> Triple(540.0, "Women", "Apparel")
        }
        val condFactor = when (condition) {
            "Like New" -> 1.15
            "Fair" -> 0.78
            else -> 1.0
        }
        val typeFactor = if (type == "Upcycled") 1.18 else 1.0
        val suggested = ((base * condFactor * typeFactor) / 50.0).let { kotlin.math.round(it) * 50 - 1 }.toInt().coerceAtLeast(149)
        val tags = labels.take(4).map { it.text }.ifEmpty { listOf(item) }
        return PriceEstimate(
            suggestedPrice = suggested,
            minPrice = (suggested * 0.85).toInt(),
            maxPrice = (suggested * 1.15).toInt(),
            detectedCategory = cat,
            detectedItem = item,
            labels = tags,
            reason = "Detected ${tags.joinToString(", ")} • Adjusted for $condition ${type.lowercase()}."
        )
    }

    private fun encodeUriToBase64(uri: Uri): Pair<String, String>? {
        return try {
            val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
            val ext = when {
                mime.contains("png") -> "png"
                mime.contains("webp") -> "webp"
                else -> "jpg"
            }
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return null
            Pair(Base64.encodeToString(bytes, Base64.NO_WRAP), ext)
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        fun defaultSeedProducts(): List<Product> = listOf(
            Product(
                id = "prod_1",
                name = "Vintage Denim Jacket",
                price = 899.0,
                condition = "Like New",
                type = "Pre-owned",
                category = "Women",
                description = "Classic medium-wash vintage denim jacket in great condition, worn only twice.",
                drawableRes = R.drawable.denim_jacket,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_2",
                name = "Classic White Shirt",
                price = 499.0,
                condition = "Good",
                type = "Pre-owned",
                category = "Men",
                description = "Breathable 100% cotton button-down shirt, freshly laundered and ready to re-wear.",
                drawableRes = R.drawable.white_shirt,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_3",
                name = "Classic Sneakers",
                price = 1299.0,
                condition = "Like New",
                type = "Pre-owned",
                category = "Shoes",
                description = "Clean everyday low-top sneakers with minimal sole wear.",
                drawableRes = R.drawable.sneakers,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_4",
                name = "Black Summer Dress",
                price = 699.0,
                condition = "Good",
                type = "Pre-owned",
                category = "Women",
                description = "Lightweight black summer dress suitable for casual outings and evening wear.",
                drawableRes = R.drawable.black_dress,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_5",
                name = "Oversized Hoodie",
                price = 799.0,
                condition = "Like New",
                type = "Upcycled",
                category = "Men",
                description = "Soft fleece upcycled oversized hoodie with custom reinforced stitching.",
                drawableRes = R.drawable.hoodie,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_6",
                name = "Kids Corduroy Dungarees",
                price = 549.0,
                condition = "Like New",
                type = "Pre-owned",
                category = "Kids",
                description = "Soft ochre corduroy dungarees with adjustable brass buckles (ages 4–6).",
                drawableRes = R.drawable.kids_dungarees,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_7",
                name = "Upcycled Canvas Tote",
                price = 349.0,
                condition = "Like New",
                type = "Upcycled",
                category = "Accessories",
                description = "Handmade heavyweight natural cotton canvas tote stitched from surplus fabric.",
                drawableRes = R.drawable.canvas_tote,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_8",
                name = "Vintage Belt & Sunglasses",
                price = 649.0,
                condition = "Good",
                type = "Pre-owned",
                category = "Accessories",
                description = "Distressed brown leather belt paired with retro tortoiseshell sunglasses.",
                drawableRes = R.drawable.vintage_sunglasses,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_9",
                name = "Olive Corduroy Overshirt",
                price = 949.0,
                condition = "Like New",
                type = "Upcycled",
                category = "Men",
                description = "Structured olive green corduroy overshirt with dual chest pockets.",
                drawableRes = R.drawable.olive_overshirt,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            ),
            Product(
                id = "prod_10",
                name = "Tan Suede Chelsea Boots",
                price = 1499.0,
                condition = "Good",
                type = "Pre-owned",
                category = "Shoes",
                description = "Classic tan suede ankle boots with sturdy stacked soles and minimal creasing.",
                drawableRes = R.drawable.suede_boots,
                sellerId = "demo_user",
                sellerName = "ReWear Demo Seller"
            )
        )
    }
}
