package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppDatabase
import com.example.data.MarketplaceRepository
import com.example.data.PaymentGatewayService
import com.example.data.PaymentStatus
import com.example.data.SecurityUtils
import com.example.data.SessionPreferences
import com.example.data.UserRole
import com.example.data.VideoEntity
import com.example.ui.screens.AccountSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BuyerDashboardScreen
import com.example.ui.screens.DemoCheckoutSheet
import com.example.ui.screens.DemoSupportSheet
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.SellerDashboardScreen
import com.example.ui.screens.UploadScreen
import com.example.ui.screens.VideoDetailSheet
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.DreamWorldTheme
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.AppTab
import com.example.ui.viewmodel.MarketplaceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DreamWorldTheme {
                DreamWorldApp()
            }
        }
    }
}

@Composable
private fun DreamWorldApp() {
    val viewModel: MarketplaceViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val db = AppDatabase.getInstance(app)
                val repo = MarketplaceRepository(
                    context = app,
                    dao = db.marketplaceDao(),
                    sessionPreferences = SessionPreferences(app),
                    paymentGateway = PaymentGatewayService()
                )
                MarketplaceViewModel(repo)
            }
        }
    )

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val hasAdminAccount by viewModel.hasAdminAccount.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val filteredVideos by viewModel.filteredVideos.collectAsStateWithLifecycle()
    val allVideos by viewModel.allVideos.collectAsStateWithLifecycle()
    val allUsers by viewModel.allUsers.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedCountry by viewModel.selectedCountry.collectAsStateWithLifecycle()
    val selectedVideo by viewModel.selectedVideo.collectAsStateWithLifecycle()
    val demoCheckout by viewModel.demoCheckout.collectAsStateWithLifecycle()
    val showAccountSheet by viewModel.showAccountSheet.collectAsStateWithLifecycle()
    val showSupportSheet by viewModel.showSupportSheet.collectAsStateWithLifecycle()
    val supportMessages by viewModel.supportMessages.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var pendingDownloadVideo by remember { mutableStateOf<VideoEntity?>(null) }

    val saveMp4Launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("video/mp4")
    ) { destUri ->
        val video = pendingDownloadVideo
        pendingDownloadVideo = null
        if (destUri != null && video != null) {
            viewModel.exportVideoToSaf(video, destUri)
        }
    }

    val saveLicenseLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { destUri ->
        val video = pendingDownloadVideo
        pendingDownloadVideo = null
        if (destUri != null && video != null) {
            viewModel.exportVideoToSaf(video, destUri)
        }
    }

    fun triggerDownload(video: VideoEntity) {
        pendingDownloadVideo = video
        val safeName = video.title.lowercase().replace(Regex("[^a-z0-9]+"), "_").take(32)
        if (video.previewUri.isNotBlank()) {
            saveMp4Launcher.launch("${safeName}.mp4")
        } else {
            saveLicenseLauncher.launch("${safeName}_demo_license.txt")
        }
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val user = currentUser
    if (user == null) {
        Scaffold(
            containerColor = VoidBlack,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)) {
                AuthScreen(
                    hasAdminAccount = hasAdminAccount,
                    isBusy = isBusy,
                    errorMessage = authError,
                    onLogin = viewModel::login,
                    onDemoLogin = viewModel::loginDemo,
                    onRegister = viewModel::register,
                    onClearError = viewModel::clearAuthError,
                    onOpenWhatsApp = { viewModel.setShowSupportSheet(true) }
                )
            }
        }
        if (showSupportSheet) {
            DemoSupportSheet(
                messages = supportMessages,
                onSendMessage = viewModel::sendSupportMessage,
                onDismiss = { viewModel.setShowSupportSheet(false) }
            )
        }
        return
    }

    if (selectedTab != AppTab.EXPLORE) {
        BackHandler { viewModel.selectTab(AppTab.EXPLORE) }
    }

    val availableTabs = remember(user.role) {
        if (user.role == UserRole.ADMIN) {
            listOf(AppTab.EXPLORE, AppTab.UPLOAD, AppTab.BUYER, AppTab.SELLER, AppTab.ADMIN)
        } else {
            listOf(AppTab.EXPLORE, AppTab.UPLOAD, AppTab.BUYER, AppTab.SELLER)
        }
    }

    val buyerOrders = remember(allOrders, user.id) {
        allOrders.filter { it.buyerId == user.id }
    }
    val sellerOrders = remember(allOrders, user.id) {
        allOrders.filter { it.sellerId == user.id }
    }
    val sellerVideos = remember(allVideos, user.id) {
        allVideos.filter { it.sellerId == user.id }
    }
    val ownedVideoIds = remember(buyerOrders) {
        buyerOrders.filter { it.paymentStatus == PaymentStatus.PAID }.map { it.videoId }.toSet()
    }
    val pendingVideoIds = remember(buyerOrders) {
        buyerOrders.filter { it.paymentStatus == PaymentStatus.PENDING_PAYMENT }.map { it.videoId }.toSet()
    }
    val videosById = remember(allVideos) { allVideos.associateBy { it.id } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(VoidBlack)) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = VoidBlack,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = VelvetSurface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        availableTabs.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = VoidBlack,
                                    selectedTextColor = CinemaGold,
                                    indicatorColor = CinemaGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = VelvetSurface) {
                        availableTabs.forEach { tab ->
                            val selected = tab == selectedTab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = tabIcon(tab, selected),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = VoidBlack,
                                    selectedTextColor = CinemaGold,
                                    indicatorColor = CinemaGold
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        AppTab.EXPLORE -> ExploreScreen(
                            videos = filteredVideos,
                            ownedVideoIds = ownedVideoIds,
                            searchQuery = searchQuery,
                            selectedCategory = selectedCategory,
                            selectedCountry = selectedCountry,
                            onSearchChange = viewModel::setSearchQuery,
                            onCategorySelect = viewModel::setCategory,
                            onCountrySelect = viewModel::setCountry,
                            onVideoClick = { viewModel.openVideo(it) },
                            onQuickBundleClick = {
                                val bundle = allVideos.firstOrNull { it.isBundle && it.priceInr == 100.0 }
                                if (bundle != null) {
                                    viewModel.openVideo(bundle)
                                } else {
                                    viewModel.setCategory("Bundles")
                                }
                            },
                            onOpenWhatsApp = { viewModel.setShowSupportSheet(true) },
                            onOpenAccount = { viewModel.setShowAccountSheet(true) },
                            userInitial = user.fullName
                        )

                        AppTab.UPLOAD -> UploadScreen(
                            defaultCountry = user.country,
                            commissionRatePct = settings.commissionRatePct,
                            isCloudStorageReady = viewModel.isCloudStorageReady(),
                            isBusy = isBusy,
                            onImportPickedVideo = viewModel::importPickedVideo,
                            onPublish = viewModel::publishVideo,
                            onNotify = viewModel::notifyMessage
                        )

                        AppTab.BUYER -> BuyerDashboardScreen(
                            orders = buyerOrders,
                            videosById = videosById,
                            onRetryPayment = viewModel::retryOrderPayment,
                            onDownloadVideo = ::triggerDownload,
                            onOpenWhatsApp = { topic -> viewModel.setShowSupportSheet(true, topic) }
                        )

                        AppTab.SELLER -> SellerDashboardScreen(
                            sellerVideos = sellerVideos,
                            sellerOrders = sellerOrders,
                            commissionRatePct = settings.commissionRatePct,
                            onUploadClick = { viewModel.selectTab(AppTab.UPLOAD) },
                            onVideoClick = { viewModel.openVideo(it) },
                            onDeleteVideo = viewModel::adminDeleteVideo
                        )

                        AppTab.ADMIN -> AdminDashboardScreen(
                            currentAdminId = user.id,
                            users = allUsers,
                            videos = allVideos,
                            orders = allOrders,
                            settings = settings,
                            credentials = viewModel.credentialStatuses(),
                            onUpdateVideoStatus = viewModel::adminUpdateVideoStatus,
                            onDeleteVideo = viewModel::adminDeleteVideo,
                            onToggleUserActive = viewModel::adminToggleUserActive,
                            onSetUserRole = viewModel::adminSetUserRole,
                            onUpdateOrderStatus = viewModel::adminUpdateOrderStatus,
                            onDeleteOrder = viewModel::adminDeleteOrder,
                            onSaveSettings = viewModel::adminSaveSettings
                        )
                    }
                }
            }
        }
    }

    val detailVideo = selectedVideo
    if (detailVideo != null) {
        VideoDetailSheet(
            video = detailVideo,
            isOwned = detailVideo.id in ownedVideoIds,
            isSellerOwner = detailVideo.sellerId == user.id,
            hasPendingOrder = detailVideo.id in pendingVideoIds,
            commissionRatePct = settings.commissionRatePct,
            isBusy = isBusy,
            onDismiss = { viewModel.openVideo(null) },
            onBuyClick = { viewModel.buyVideo(detailVideo) },
            onDownloadClick = { triggerDownload(detailVideo) },
            onWhatsAppClick = {
                viewModel.setShowSupportSheet(
                    show = true,
                    prefillTopic = "Tell me about '${detailVideo.title}' (${SecurityUtils.formatInr(detailVideo.priceInr)})"
                )
            }
        )
    }

    val checkout = demoCheckout
    if (checkout != null) {
        DemoCheckoutSheet(
            order = checkout.order,
            isBusy = isBusy,
            onDismiss = viewModel::dismissDemoCheckout,
            onCompletePayment = { method, succeed ->
                viewModel.completeDemoCheckout(checkout.order, method, succeed)
            }
        )
    }

    if (showAccountSheet) {
        AccountSheet(
            user = user,
            credentials = viewModel.credentialStatuses(),
            onSwitchDemoRole = viewModel::loginDemo,
            onDismiss = { viewModel.setShowAccountSheet(false) },
            onOpenWhatsApp = {
                viewModel.setShowAccountSheet(false)
                viewModel.setShowSupportSheet(true)
            },
            onLogout = viewModel::logout
        )
    }

    if (showSupportSheet) {
        DemoSupportSheet(
            messages = supportMessages,
            onSendMessage = viewModel::sendSupportMessage,
            onDismiss = { viewModel.setShowSupportSheet(false) }
        )
    }
}

private fun tabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.EXPLORE -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
    AppTab.UPLOAD -> if (selected) Icons.Rounded.AddCircle else Icons.Outlined.AddCircleOutline
    AppTab.BUYER -> if (selected) Icons.Rounded.ShoppingBag else Icons.Outlined.ShoppingBag
    AppTab.SELLER -> if (selected) Icons.Rounded.VideoLibrary else Icons.Outlined.VideoLibrary
    AppTab.ADMIN -> if (selected) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
}
