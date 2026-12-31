package com.example.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CredentialStatus
import com.example.data.MarketplaceRepository
import com.example.data.OrderEntity
import com.example.data.PlatformSettingsEntity
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.data.VideoEntity
import com.example.data.VideoStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

enum class AppTab(val label: String) {
    EXPLORE("Explore"),
    UPLOAD("Sell"),
    BUYER("Library"),
    SELLER("Studio"),
    ADMIN("Admin")
}

data class DemoCheckoutState(
    val order: OrderEntity,
    val video: VideoEntity?
)

data class SupportChatMessage(
    val id: Long,
    val fromSupport: Boolean,
    val text: String
)

class MarketplaceViewModel(
    private val repository: MarketplaceRepository
) : ViewModel() {

    val isDemoMode: Boolean = true

    val currentUser: StateFlow<UserEntity?> = repository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val hasAdminAccount: StateFlow<Boolean> = repository.hasAdminAccount
        .map { it > 0 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val allVideos: StateFlow<List<VideoEntity>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<PlatformSettingsEntity> = repository.platformSettings
        .map { it ?: PlatformSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PlatformSettingsEntity())

    private val _selectedTab = MutableStateFlow(AppTab.EXPLORE)
    val selectedTab: StateFlow<AppTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedCountry = MutableStateFlow("All")
    val selectedCountry: StateFlow<String> = _selectedCountry.asStateFlow()

    private val _selectedVideo = MutableStateFlow<VideoEntity?>(null)
    val selectedVideo: StateFlow<VideoEntity?> = _selectedVideo.asStateFlow()

    private val _demoCheckout = MutableStateFlow<DemoCheckoutState?>(null)
    val demoCheckout: StateFlow<DemoCheckoutState?> = _demoCheckout.asStateFlow()

    private val _showAccountSheet = MutableStateFlow(false)
    val showAccountSheet: StateFlow<Boolean> = _showAccountSheet.asStateFlow()

    private val _showSupportSheet = MutableStateFlow(false)
    val showSupportSheet: StateFlow<Boolean> = _showSupportSheet.asStateFlow()

    private val supportMessageIdCounter = AtomicLong(1L)

    private val _supportMessages = MutableStateFlow(
        listOf(
            SupportChatMessage(
                id = 1L,
                fromSupport = true,
                text = "Hi! Welcome to Dream World Video Market Support (Demo Mode). How can we help with purchases, uploads, bundles, or creator payouts?"
            )
        )
    )
    val supportMessages: StateFlow<List<SupportChatMessage>> = _supportMessages.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages = _messages.asSharedFlow()

    val filteredVideos: StateFlow<List<VideoEntity>> = combine(
        allVideos,
        searchQuery,
        selectedCategory,
        selectedCountry
    ) { videos, query, category, country ->
        val q = query.trim().lowercase()
        videos.filter { video ->
            val isVisible = video.status == VideoStatus.APPROVED || video.status == VideoStatus.FEATURED
            val matchesCat = category == "All" || video.category.equals(category, ignoreCase = true)
            val matchesCountry = country == "All" || video.country.equals(country, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                video.title.lowercase().contains(q) ||
                video.description.lowercase().contains(q) ||
                video.sellerName.lowercase().contains(q) ||
                video.category.lowercase().contains(q) ||
                video.country.lowercase().contains(q)
            isVisible && matchesCat && matchesCountry && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            runCatching { repository.ensureSeeded() }
                .onFailure { _authError.value = "Startup storage error: ${it.localizedMessage}" }
        }
    }

    fun selectTab(tab: AppTab) { _selectedTab.value = tab }
    fun setSearchQuery(query: String) { _searchQuery.value = query }
    fun setCategory(category: String) { _selectedCategory.value = category }
    fun setCountry(country: String) { _selectedCountry.value = country }
    fun openVideo(video: VideoEntity?) { _selectedVideo.value = video }
    fun dismissDemoCheckout() { _demoCheckout.value = null }
    fun setShowAccountSheet(show: Boolean) { _showAccountSheet.value = show }
    fun setShowSupportSheet(show: Boolean, prefillTopic: String? = null) {
        _showSupportSheet.value = show
        if (show && !prefillTopic.isNullOrBlank()) {
            sendSupportMessage(prefillTopic)
        }
    }
    fun clearAuthError() { _authError.value = null }

    fun effectiveWhatsappNumber(): String {
        return settings.value.whatsappSupportNumber
            .ifBlank { repository.paymentGateway.whatsappSupportNumber() }
    }

    fun credentialStatuses(): List<CredentialStatus> {
        return repository.paymentGateway.inspectCredentials(settings.value.whatsappSupportNumber)
    }

    fun isCloudStorageReady(): Boolean = repository.paymentGateway.isCloudStorageReady()

    fun loginDemo(role: String) {
        val email = when (role) {
            UserRole.ADMIN -> AppDatabase.DEMO_ADMIN_EMAIL
            UserRole.SELLER -> AppDatabase.DEMO_SELLER_EMAIL
            else -> AppDatabase.DEMO_BUYER_EMAIL
        }
        viewModelScope.launch {
            _isBusy.value = true
            _authError.value = null
            repository.loginDemoAccount(email)
                .onSuccess { user ->
                    _selectedTab.value = when (user.role) {
                        UserRole.SELLER -> AppTab.SELLER
                        UserRole.ADMIN -> AppTab.ADMIN
                        else -> AppTab.EXPLORE
                    }
                    _showAccountSheet.value = false
                    _messages.emit("Switched to ${user.fullName} (Demo Mode)")
                }
                .onFailure { _authError.value = it.message ?: "Unable to open demo account." }
            _isBusy.value = false
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _authError.value = null
            repository.loginUser(email, password)
                .onSuccess {
                    _selectedTab.value = when (it.role) {
                        UserRole.SELLER -> AppTab.SELLER
                        UserRole.ADMIN -> AppTab.ADMIN
                        else -> AppTab.EXPLORE
                    }
                    _messages.emit("Welcome back, ${it.fullName}!")
                }
                .onFailure { _authError.value = it.message ?: "Login failed." }
            _isBusy.value = false
        }
    }

    fun register(fullName: String, email: String, country: String, role: String, password: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _authError.value = null
            repository.registerUser(fullName, email, country, role, password)
                .onSuccess { user ->
                    _selectedTab.value = when (user.role) {
                        UserRole.SELLER -> AppTab.SELLER
                        UserRole.ADMIN -> AppTab.ADMIN
                        else -> AppTab.EXPLORE
                    }
                    _messages.emit("Account created as ${user.role}.")
                }
                .onFailure { _authError.value = it.message ?: "Registration failed." }
            _isBusy.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _showAccountSheet.value = false
            _selectedVideo.value = null
            _demoCheckout.value = null
            _selectedTab.value = AppTab.EXPLORE
        }
    }

    suspend fun importPickedVideo(uri: Uri): Result<String> {
        return repository.copyPickedVideoToInternalStorage(uri)
    }

    fun publishVideo(
        title: String,
        description: String,
        category: String,
        country: String,
        priceInr: Double,
        isBundle: Boolean,
        bundleCount: Int,
        durationSec: Int,
        resolution: String,
        previewUri: String,
        thumbnailKey: String,
        onSuccess: () -> Unit
    ) {
        val seller = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.publishVideo(
                seller = seller,
                title = title,
                description = description,
                category = category,
                country = country,
                priceInr = priceInr,
                isBundle = isBundle,
                bundleCount = bundleCount,
                durationSec = durationSec,
                resolution = resolution,
                previewUri = previewUri,
                thumbnailKey = thumbnailKey
            ).onSuccess { saved ->
                val msg = if (saved.status == VideoStatus.APPROVED) {
                    "Video published live to the marketplace!"
                } else {
                    "Video submitted! Switch to Demo Admin to approve or feature it."
                }
                _messages.emit(msg)
                onSuccess()
                _selectedTab.value = AppTab.SELLER
            }.onFailure {
                _messages.emit(it.message ?: "Could not publish video.")
            }
            _isBusy.value = false
        }
    }

    fun buyVideo(video: VideoEntity) {
        val buyer = currentUser.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            repository.createOrderForDemoCheckout(buyer, video)
                .onSuccess { order ->
                    _selectedVideo.value = null
                    _demoCheckout.value = DemoCheckoutState(order = order, video = video)
                }
                .onFailure {
                    _messages.emit(it.message ?: "Could not open checkout.")
                }
            _isBusy.value = false
        }
    }

    fun retryOrderPayment(order: OrderEntity) {
        val video = allVideos.value.firstOrNull { it.id == order.videoId }
        _demoCheckout.value = DemoCheckoutState(order = order, video = video)
    }

    fun completeDemoCheckout(order: OrderEntity, methodLabel: String, succeed: Boolean) {
        viewModelScope.launch {
            _isBusy.value = true
            delay(650L) // Brief simulated gateway handshake
            repository.settleDemoPayment(order, methodLabel, succeed)
                .onSuccess { updated ->
                    _demoCheckout.value = null
                    if (succeed) {
                        _messages.emit("Demo payment complete (${updated.paymentReference})! Unlocked in Library.")
                        _selectedTab.value = AppTab.BUYER
                    } else {
                        _messages.emit("Simulated payment failed (${updated.paymentReference}). Retry from Library.")
                    }
                }
                .onFailure {
                    _messages.emit(it.message ?: "Unable to update demo order.")
                }
            _isBusy.value = false
        }
    }

    fun exportVideoToSaf(video: VideoEntity, destinationUri: Uri) {
        viewModelScope.launch {
            repository.exportVideoToSaf(video, destinationUri)
                .onSuccess {
                    val label = if (video.previewUri.isNotBlank()) "Original video" else "Demo license package"
                    _messages.emit("$label saved successfully!")
                }
                .onFailure { _messages.emit(it.message ?: "Download failed.") }
        }
    }

    fun sendSupportMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val userMsgId = supportMessageIdCounter.incrementAndGet()
        val replyMsgId = supportMessageIdCounter.incrementAndGet()
        val reply = when {
            clean.contains("bundle", ignoreCase = true) || clean.contains("30", ignoreCase = true) ->
                "Our ₹100 Creator Bundle includes 30 cinematic clips (₹3.33 each). You can preview and test-buy it right from the Explore spotlight banner!"
            clean.contains("pay", ignoreCase = true) || clean.contains("order", ignoreCase = true) ->
                "In Demo Mode, checkout simulates UPI, Card, Netbanking, and Wallet flows instantly with no real charge. Real Razorpay keys can be plugged in later."
            clean.contains("download", ignoreCase = true) ->
                "Once an order is marked PAID in Demo Checkout, open Buyer Library and tap Download to save your video or demo license receipt."
            clean.contains("seller", ignoreCase = true) || clean.contains("payout", ignoreCase = true) ->
                "Creators earn ${100 - settings.value.commissionRatePct.toInt()}% of each sale after the ${settings.value.commissionRatePct.toInt()}% platform commission. Open Studio to track live earnings!"
            else ->
                "Thanks for reaching out! Our demo support team noted your message: \"$clean\". Use the quick chips anytime or switch roles in Account to test Seller & Admin views."
        }
        _supportMessages.value = _supportMessages.value + listOf(
            SupportChatMessage(id = userMsgId, fromSupport = false, text = clean),
            SupportChatMessage(id = replyMsgId, fromSupport = true, text = reply)
        )
    }

    // Admin actions
    fun adminUpdateVideoStatus(videoId: Long, status: String) {
        viewModelScope.launch {
            repository.updateVideoStatus(videoId, status)
            _messages.emit("Video status updated to $status.")
        }
    }

    fun adminDeleteVideo(videoId: Long) {
        viewModelScope.launch {
            repository.deleteVideo(videoId)
            _messages.emit("Video removed from catalog.")
        }
    }

    fun adminToggleUserActive(user: UserEntity) {
        if (user.id == currentUser.value?.id) return
        viewModelScope.launch {
            repository.setUserActive(user.id, !user.isActive)
            _messages.emit(if (user.isActive) "${user.fullName} suspended." else "${user.fullName} reactivated.")
        }
    }

    fun adminSetUserRole(user: UserEntity, role: String) {
        if (user.id == currentUser.value?.id) return
        viewModelScope.launch {
            repository.setUserRole(user.id, role)
            _messages.emit("${user.fullName} is now $role.")
        }
    }

    fun adminUpdateOrderStatus(orderId: Long, status: String, reference: String) {
        viewModelScope.launch {
            repository.updateOrderStatusByAdmin(orderId, status, reference)
            _messages.emit("Order #$orderId updated to $status.")
        }
    }

    fun adminDeleteOrder(orderId: Long) {
        viewModelScope.launch {
            repository.deleteOrder(orderId)
            _messages.emit("Order #$orderId removed.")
        }
    }

    fun adminSaveSettings(commissionPct: Double, whatsappNumber: String) {
        viewModelScope.launch {
            repository.updatePlatformSettings(commissionPct, whatsappNumber)
            _messages.emit("Platform settings saved.")
        }
    }

    fun notifyMessage(text: String) {
        viewModelScope.launch { _messages.emit(text) }
    }

    companion object {
        val CATEGORIES = listOf(
            "All",
            "Bundles",
            "Aerial & Drone",
            "Urban & Neon",
            "Travel",
            "Culture & Heritage",
            "Tech & Motion",
            "Nature & Timelapse"
        )

        val COUNTRIES = listOf(
            "All",
            "India",
            "Japan",
            "USA",
            "UAE",
            "Singapore",
            "Switzerland",
            "UK",
            "Global"
        )
    }
}
