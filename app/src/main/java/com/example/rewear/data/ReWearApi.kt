package com.example.rewear.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ReWearApi {

    @GET("api/health")
    suspend fun health(): Response<HealthResponse>

    // Auth
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/signup")
    suspend fun signUp(@Body request: SignUpRequest): Response<AuthResponse>

    @POST("api/auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<MessageResponse>

    @GET("api/auth/me")
    suspend fun me(): Response<UserResponse>

    // Products & Listings
    @GET("api/products")
    suspend fun getProducts(
        @Query("search") search: String? = null,
        @Query("category") category: String? = null
    ): Response<ProductsResponse>

    @POST("api/products")
    suspend fun createProduct(@Body request: CreateProductRequest): Response<ProductResponse>

    @DELETE("api/products/{id}")
    suspend fun deleteProduct(@Path("id") id: String): Response<Unit>

    @GET("api/listings")
    suspend fun getMyListings(): Response<ProductsResponse>

    // Wishlist
    @GET("api/wishlist")
    suspend fun getWishlist(): Response<WishlistResponse>

    @POST("api/wishlist/{id}")
    suspend fun addToWishlist(@Path("id") productId: String): Response<WishlistResponse>

    @DELETE("api/wishlist/{id}")
    suspend fun removeFromWishlist(@Path("id") productId: String): Response<WishlistResponse>

    // Cart
    @GET("api/cart")
    suspend fun getCart(): Response<CartResponse>

    @POST("api/cart/{id}")
    suspend fun addToCart(@Path("id") productId: String): Response<CartResponse>

    @DELETE("api/cart/{id}")
    suspend fun removeFromCart(@Path("id") productId: String): Response<CartResponse>

    // Addresses
    @GET("api/addresses")
    suspend fun getAddresses(): Response<AddressesResponse>

    @POST("api/addresses")
    suspend fun addAddress(@Body request: CreateAddressRequest): Response<AddressesResponse>

    @DELETE("api/addresses/{id}")
    suspend fun deleteAddress(@Path("id") id: String): Response<AddressesResponse>

    // Orders
    @GET("api/orders")
    suspend fun getOrders(): Response<OrdersResponse>

    @POST("api/orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<OrderResponse>

    // Computer Vision Price Estimation
    @POST("api/pricing/estimate")
    suspend fun estimatePrice(@Body request: EstimatePriceRequest): Response<PriceEstimate>
}
