package com.example.rewear

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rewear.data.Address
import com.example.rewear.data.Order
import com.example.rewear.data.PriceEstimate
import com.example.rewear.data.Product
import com.example.rewear.data.ReWearRepository
import com.example.rewear.data.SessionManager
import com.example.rewear.data.UserProfile
import kotlinx.coroutines.launch

class ReWearViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application.applicationContext)
    private val repository = ReWearRepository(application.applicationContext, sessionManager)

    var isLoggedIn by mutableStateOf(repository.isLoggedIn())
        private set

    var isDemoMode by mutableStateOf(repository.isDemoMode)
        private set

    var currentUser by mutableStateOf(repository.getCurrentUser())
        private set

    var authLoading by mutableStateOf(false)
        private set

    var authMessage by mutableStateOf<String?>(null)
        private set

    var products by mutableStateOf<List<Product>>(emptyList())
        private set

    var wishlistIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var cartItems by mutableStateOf<List<Product>>(emptyList())
        private set

    var orders by mutableStateOf<List<Order>>(emptyList())
        private set

    var myListings by mutableStateOf<List<Product>>(emptyList())
        private set

    var addresses by mutableStateOf<List<Address>>(emptyList())
        private set

    var isLoadingCatalog by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var isEstimatingPrice by mutableStateOf(false)
        private set

    var priceEstimate by mutableStateOf<PriceEstimate?>(null)
        private set

    var statusMessage by mutableStateOf<String?>(null)
        private set

    var baseUrl by mutableStateOf(repository.getBaseUrl())
        private set

    init {
        if (isLoggedIn) {
            refreshAll()
        }
    }

    fun clearAuthMessage() {
        authMessage = null
    }

    fun clearStatusMessage() {
        statusMessage = null
    }

    fun login(email: String, password: String, rememberMe: Boolean) {
        if (email.isBlank() || password.isBlank()) {
            authMessage = "Please enter email and password."
            return
        }
        viewModelScope.launch {
            authLoading = true
            authMessage = null
            repository.login(email.trim(), password, rememberMe).fold(
                onSuccess = { user ->
                    currentUser = user
                    isDemoMode = false
                    isLoggedIn = true
                    refreshAll()
                },
                onFailure = { error ->
                    authMessage = error.localizedMessage ?: "Login failed."
                }
            )
            authLoading = false
        }
    }

    fun signUp(fullName: String, email: String, password: String) {
        viewModelScope.launch {
            authLoading = true
            authMessage = null
            repository.signUp(fullName.trim(), email.trim(), password).fold(
                onSuccess = { user ->
                    currentUser = user
                    isDemoMode = false
                    isLoggedIn = true
                    refreshAll()
                },
                onFailure = { error ->
                    authMessage = error.localizedMessage ?: "Account creation failed."
                }
            )
            authLoading = false
        }
    }

    fun forgotPassword(email: String) {
        if (email.isBlank()) {
            authMessage = "Please enter your email first."
            return
        }
        viewModelScope.launch {
            authLoading = true
            repository.forgotPassword(email.trim()).fold(
                onSuccess = { msg -> authMessage = msg },
                onFailure = { err -> authMessage = err.localizedMessage ?: "Unable to reset password." }
            )
            authLoading = false
        }
    }

    fun enterDemoMode() {
        val user = repository.enterDemoMode()
        currentUser = user
        isDemoMode = true
        isLoggedIn = true
        authMessage = null
        refreshAll()
    }

    fun logout() {
        repository.logout()
        isLoggedIn = false
        isDemoMode = false
        currentUser = null
        authMessage = null
        statusMessage = null
        products = emptyList()
        wishlistIds = emptySet()
        cartItems = emptyList()
        orders = emptyList()
        myListings = emptyList()
        addresses = emptyList()
    }

    fun refreshAll() {
        viewModelScope.launch {
            isLoadingCatalog = true
            repository.fetchProducts().onSuccess { products = it }
                .onFailure { statusMessage = it.localizedMessage }
            repository.fetchWishlistIds().onSuccess { wishlistIds = it }
            repository.fetchCart().onSuccess { cartItems = it }
            repository.fetchAddresses().onSuccess { addresses = it }
            repository.fetchOrders().onSuccess { orders = it }
            repository.fetchMyListings().onSuccess { myListings = it }
            isLoadingCatalog = false
        }
    }

    fun toggleFavorite(productId: String) {
        val wasFavorite = wishlistIds.contains(productId)
        wishlistIds = if (wasFavorite) wishlistIds - productId else wishlistIds + productId
        viewModelScope.launch {
            repository.toggleWishlist(productId, wasFavorite).fold(
                onSuccess = { updated -> wishlistIds = updated },
                onFailure = { err ->
                    wishlistIds = if (wasFavorite) wishlistIds + productId else wishlistIds - productId
                    statusMessage = err.localizedMessage ?: "Could not update wishlist."
                }
            )
        }
    }

    fun addToCart(product: Product, onAdded: (() -> Unit)? = null) {
        if (cartItems.any { it.id == product.id }) {
            statusMessage = "${product.name} is already in your cart."
            onAdded?.invoke()
            return
        }
        viewModelScope.launch {
            repository.addToCart(product.id).fold(
                onSuccess = { items ->
                    cartItems = items
                    statusMessage = "Added ${product.name} to cart."
                    onAdded?.invoke()
                },
                onFailure = { err ->
                    statusMessage = err.localizedMessage ?: "Could not add to cart."
                }
            )
        }
    }

    fun removeFromCart(product: Product) {
        viewModelScope.launch {
            repository.removeFromCart(product.id).fold(
                onSuccess = { items -> cartItems = items },
                onFailure = { err ->
                    statusMessage = err.localizedMessage ?: "Could not remove item."
                }
            )
        }
    }

    fun publishListing(
        name: String,
        priceText: String,
        condition: String,
        type: String,
        category: String,
        description: String,
        imageUri: Uri?,
        onSuccess: () -> Unit
    ) {
        val parsedPrice = priceText.replace(",", "").trim().toDoubleOrNull()
        if (name.isBlank()) {
            statusMessage = "Please enter a product name."
            return
        }
        if (parsedPrice == null || parsedPrice <= 0) {
            statusMessage = "Please enter a valid price greater than 0."
            return
        }
        viewModelScope.launch {
            isSubmitting = true
            repository.createListing(
                name = name.trim(),
                price = parsedPrice,
                condition = condition,
                type = type,
                category = category,
                description = description.trim(),
                imageUri = imageUri
            ).fold(
                onSuccess = {
                    statusMessage = "Listing published!"
                    refreshAll()
                    onSuccess()
                },
                onFailure = { err ->
                    statusMessage = err.localizedMessage ?: "Could not publish listing."
                }
            )
            isSubmitting = false
        }
    }

    fun deleteListing(productId: String) {
        viewModelScope.launch {
            repository.deleteListing(productId).fold(
                onSuccess = {
                    statusMessage = "Listing removed."
                    refreshAll()
                },
                onFailure = { err ->
                    statusMessage = err.localizedMessage ?: "Could not delete listing."
                }
            )
        }
    }

    fun addAddress(
        label: String,
        recipientName: String,
        phone: String,
        street: String,
        city: String,
        pincode: String,
        onSuccess: () -> Unit
    ) {
        if (recipientName.isBlank() || phone.isBlank() || street.isBlank() || city.isBlank() || pincode.isBlank()) {
            statusMessage = "Please fill in all address fields."
            return
        }
        viewModelScope.launch {
            isSubmitting = true
            repository.addAddress(
                label.ifBlank { "Home" }.trim(),
                recipientName.trim(),
                phone.trim(),
                street.trim(),
                city.trim(),
                pincode.trim()
            ).fold(
                onSuccess = { updated ->
                    addresses = updated
                    statusMessage = "Address saved."
                    onSuccess()
                },
                onFailure = { err ->
                    statusMessage = err.localizedMessage ?: "Could not save address."
                }
            )
            isSubmitting = false
        }
    }

    fun deleteAddress(id: String) {
        viewModelScope.launch {
            repository.deleteAddress(id).onSuccess { addresses = it }
                .onFailure { statusMessage = it.localizedMessage }
        }
    }

    fun placeOrder(paymentMethod: String, shippingAddress: String, onSuccess: (Order) -> Unit) {
        if (shippingAddress.isBlank()) {
            statusMessage = "Please select or enter a shipping address."
            return
        }
        viewModelScope.launch {
            isSubmitting = true
            repository.placeOrder(paymentMethod, shippingAddress).fold(
                onSuccess = { order ->
                    statusMessage = "Order ${order.id} placed!"
                    refreshAll()
                    onSuccess(order)
                },
                onFailure = { err ->
                    statusMessage = err.localizedMessage ?: "Checkout failed."
                }
            )
            isSubmitting = false
        }
    }

    fun updateBaseUrl(newUrl: String) {
        repository.setBaseUrl(newUrl)
        baseUrl = repository.getBaseUrl()
        statusMessage = "Backend URL updated to $baseUrl"
    }

    fun testConnection() {
        viewModelScope.launch {
            isSubmitting = true
            repository.testConnection().fold(
                onSuccess = { statusMessage = "Connected to backend at $baseUrl" },
                onFailure = { err -> statusMessage = "Connection failed: ${err.localizedMessage}" }
            )
            isSubmitting = false
        }
    }

    fun clearPriceEstimate() {
        priceEstimate = null
    }

    fun estimateListingPrice(
        imageUri: Uri,
        condition: String,
        type: String,
        title: String,
        onEstimated: (PriceEstimate) -> Unit
    ) {
        viewModelScope.launch {
            isEstimatingPrice = true
            repository.estimatePriceFromPhoto(imageUri, condition, type, title).fold(
                onSuccess = { estimate ->
                    priceEstimate = estimate
                    onEstimated(estimate)
                },
                onFailure = { err ->
                    statusMessage = err.localizedMessage ?: "Could not estimate price."
                }
            )
            isEstimatingPrice = false
        }
    }
}
