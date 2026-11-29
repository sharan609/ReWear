package com.example.rewear.data

import androidx.annotation.DrawableRes
import java.text.NumberFormat
import java.util.Locale

data class Product(
    val id: String = "",
    val name: String = "",
    val price: Double = 0.0,
    val condition: String = "Good",
    val type: String = "Pre-owned",
    val category: String = "All",
    val description: String = "",
    val imageUrl: String = "",
    @DrawableRes val drawableRes: Int? = null,
    val sellerId: String = "",
    val sellerName: String = "",
    val status: String = "available",
    val createdAt: String = ""
) {
    fun formattedPrice(): String {
        val formatter = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())
        val whole = price.toLong()
        return if (price == whole.toDouble()) {
            "₹${formatter.format(whole)}"
        } else {
            "₹${String.format(Locale.US, "%.2f", price)}"
        }
    }
}

data class UserProfile(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val createdAt: String = ""
) {
    fun initial(): String {
        return fullName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "R"
    }
}

data class Address(
    val id: String = "",
    val label: String = "Home",
    val recipientName: String = "",
    val phone: String = "",
    val street: String = "",
    val city: String = "",
    val pincode: String = ""
) {
    fun formatted(): String = "$recipientName, $street, $city - $pincode ($phone)"
}

data class Order(
    val id: String = "",
    val buyerId: String = "",
    val buyerEmail: String = "",
    val items: List<Product> = emptyList(),
    val total: Double = 0.0,
    val paymentMethod: String = "Cash on Delivery",
    val shippingAddress: String = "",
    val status: String = "Confirmed",
    val createdAt: String = ""
) {
    fun formattedTotal(): String {
        val formatter = NumberFormat.getNumberInstance(Locale.Builder().setLanguage("en").setRegion("IN").build())
        val whole = total.toLong()
        return if (total == whole.toDouble()) {
            "₹${formatter.format(whole)}"
        } else {
            "₹${String.format(Locale.US, "%.2f", total)}"
        }
    }
}

// --- API DTOs ---

data class LoginRequest(val email: String, val password: String)

data class SignUpRequest(val fullName: String, val email: String, val password: String)

data class ForgotPasswordRequest(val email: String)

data class AuthResponse(val token: String, val user: UserProfile)

data class MessageResponse(val message: String)

data class UserResponse(val user: UserProfile)

data class ProductsResponse(val products: List<Product>)

data class ProductResponse(val product: Product)

data class CreateProductRequest(
    val name: String,
    val price: Double,
    val condition: String,
    val type: String,
    val category: String,
    val description: String,
    val imageBase64: String? = null,
    val imageExt: String? = null
)

data class WishlistResponse(
    val productIds: List<String> = emptyList(),
    val products: List<Product> = emptyList()
)

data class CartResponse(val items: List<Product> = emptyList())

data class AddressesResponse(val addresses: List<Address> = emptyList())

data class CreateAddressRequest(
    val label: String,
    val recipientName: String,
    val phone: String,
    val street: String,
    val city: String,
    val pincode: String
)

data class OrdersResponse(val orders: List<Order> = emptyList())

data class OrderResponse(val order: Order)

data class CreateOrderRequest(
    val paymentMethod: String,
    val shippingAddress: String
)

data class HealthResponse(val ok: Boolean = false, val service: String = "")

data class VisionLabelDto(
    val text: String,
    val confidence: Float
)

data class EstimatePriceRequest(
    val visionLabels: List<VisionLabelDto>,
    val condition: String,
    val type: String,
    val title: String = "",
    val imageBase64: String? = null
)

data class PriceEstimate(
    val suggestedPrice: Int = 0,
    val minPrice: Int = 0,
    val maxPrice: Int = 0,
    val detectedCategory: String = "Women",
    val detectedItem: String = "Apparel",
    val labels: List<String> = emptyList(),
    val reason: String = "",
    val source: String = "mlkit-vision-engine"
)
