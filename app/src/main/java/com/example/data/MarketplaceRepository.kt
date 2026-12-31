package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.roundToLong

class MarketplaceRepository(
    private val context: Context,
    private val dao: MarketplaceDao,
    private val sessionPreferences: SessionPreferences,
    val paymentGateway: PaymentGatewayService
) {
    val activeUserId: Flow<Long?> = sessionPreferences.activeUserId

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val currentUser: Flow<UserEntity?> = sessionPreferences.activeUserId.flatMapLatest { id ->
        if (id == null) flowOf(null) else dao.observeUserById(id)
    }

    val hasAdminAccount: Flow<Int> = dao.observeAdminCount()
    val allVideos: Flow<List<VideoEntity>> = dao.observeAllVideos()
    val allUsers: Flow<List<UserEntity>> = dao.observeUsers()
    val allOrders: Flow<List<OrderEntity>> = dao.observeAllOrders()
    val platformSettings: Flow<PlatformSettingsEntity?> = dao.observeSettings()

    suspend fun ensureSeeded() {
        withContext(Dispatchers.IO) {
            AppDatabase.seedCatalog(dao)
        }
    }

    suspend fun registerUser(
        fullName: String,
        email: String,
        country: String,
        role: String,
        password: String
    ): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val cleanName = fullName.trim()
            val cleanEmail = email.trim().lowercase()
            require(cleanName.length >= 2) { "Please enter your full name." }
            require(cleanEmail.contains("@") && cleanEmail.contains(".")) { "Please enter a valid email address." }
            require(password.length >= 6) { "Password must be at least 6 characters." }

            if (dao.getUserByEmail(cleanEmail) != null) {
                return@withContext Result.failure(IllegalStateException("An account with this email already exists."))
            }

            // Allow one-time Admin bootstrap ONLY if no Admin exists yet.
            val effectiveRole = if (role == UserRole.ADMIN) {
                if (dao.countAdmins() > 0) {
                    return@withContext Result.failure(IllegalStateException("Admin account already exists. Ask an admin to grant access."))
                }
                UserRole.ADMIN
            } else if (role == UserRole.SELLER) {
                UserRole.SELLER
            } else {
                UserRole.BUYER
            }

            val salt = SecurityUtils.generateSalt()
            val hash = SecurityUtils.hashPassword(password, salt)
            val newUser = UserEntity(
                fullName = cleanName,
                email = cleanEmail,
                country = country.trim().ifBlank { "India" },
                role = effectiveRole,
                passwordHash = hash,
                passwordSalt = salt,
                isActive = true
            )
            val id = dao.insertUser(newUser)
            val saved = newUser.copy(id = id)
            sessionPreferences.setActiveUserId(id)
            Result.success(saved)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            val cleanEmail = email.trim().lowercase()
            require(cleanEmail.isNotBlank() && password.isNotBlank()) { "Enter both email and password." }
            val user = dao.getUserByEmail(cleanEmail)
                ?: return@withContext Result.failure(IllegalStateException("No account found with this email."))
            if (!user.isActive) {
                return@withContext Result.failure(IllegalStateException("This account is suspended. Contact WhatsApp Support."))
            }
            if (!SecurityUtils.verifyPassword(password, user.passwordSalt, user.passwordHash)) {
                return@withContext Result.failure(IllegalStateException("Incorrect password."))
            }
            sessionPreferences.setActiveUserId(user.id)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionPreferences.setActiveUserId(null)
    }

    suspend fun copyPickedVideoToInternalStorage(sourceUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.filesDir, "videos").apply { mkdirs() }
            val targetFile = File(dir, "clip_${System.currentTimeMillis()}.mp4")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext Result.failure(IllegalStateException("Could not open selected video."))
            Result.success(Uri.fromFile(targetFile).toString())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun publishVideo(
        seller: UserEntity,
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
        thumbnailKey: String
    ): Result<VideoEntity> = withContext(Dispatchers.IO) {
        try {
            require(title.trim().length >= 3) { "Title must be at least 3 characters." }
            require(description.trim().length >= 10) { "Add a brief description (10+ characters)." }
            require(priceInr >= 1.0 && priceInr <= 100000.0) { "Set a price between ₹1 and ₹1,00,000." }
            val cleanCount = if (isBundle) bundleCount.coerceIn(2, 200) else 1

            // Videos start as APPROVED if seller is ADMIN, otherwise PENDING for admin moderation
            val initialStatus = if (seller.role == UserRole.ADMIN) VideoStatus.APPROVED else VideoStatus.PENDING
            val video = VideoEntity(
                sellerId = seller.id,
                sellerName = seller.fullName,
                title = title.trim(),
                description = description.trim(),
                category = category,
                country = country,
                priceInr = priceInr,
                isBundle = isBundle,
                bundleCount = cleanCount,
                durationSec = durationSec.coerceIn(5, 7200),
                resolution = resolution,
                previewUri = previewUri,
                thumbnailKey = thumbnailKey,
                status = initialStatus
            )
            val id = dao.insertVideo(video)
            Result.success(video.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginDemoAccount(email: String): Result<UserEntity> = withContext(Dispatchers.IO) {
        try {
            ensureSeeded()
            val user = dao.getUserByEmail(email)
                ?: return@withContext Result.failure(IllegalStateException("Demo account unavailable."))
            if (!user.isActive) {
                return@withContext Result.failure(IllegalStateException("This demo account is suspended. Restore it from Admin."))
            }
            sessionPreferences.setActiveUserId(user.id)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOrderForDemoCheckout(
        buyer: UserEntity,
        video: VideoEntity
    ): Result<OrderEntity> = withContext(Dispatchers.IO) {
        try {
            val alreadyPaid = dao.findPaidOrder(buyer.id, video.id)
            if (alreadyPaid != null) {
                return@withContext Result.failure(IllegalStateException("You already own this video. Open Library to download."))
            }
            val commissionPct = (dao.getSettings()?.commissionRatePct ?: 15.0).coerceIn(0.0, 50.0)
            val commissionAmt = ((video.priceInr * commissionPct) / 100.0 * 100.0).roundToLong() / 100.0
            val sellerEarning = ((video.priceInr - commissionAmt) * 100.0).roundToLong() / 100.0

            val order = OrderEntity(
                buyerId = buyer.id,
                buyerName = buyer.fullName,
                sellerId = video.sellerId,
                sellerName = video.sellerName,
                videoId = video.id,
                videoTitle = video.title,
                grossAmountInr = video.priceInr,
                commissionRatePct = commissionPct,
                commissionAmountInr = commissionAmt,
                sellerEarningInr = sellerEarning,
                paymentStatus = PaymentStatus.PENDING_PAYMENT,
                paymentReference = "",
                isBundle = video.isBundle,
                bundleCount = video.bundleCount
            )
            val id = dao.insertOrder(order)
            Result.success(order.copy(id = id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun settleDemoPayment(
        order: OrderEntity,
        methodLabel: String,
        succeed: Boolean
    ): Result<OrderEntity> = withContext(Dispatchers.IO) {
        try {
            val tag = methodLabel.uppercase().replace(Regex("[^A-Z0-9]+"), "_").take(10)
            val ref = "DEMO_${tag}_${System.currentTimeMillis() % 1_000_000}"
            val nextStatus = if (succeed) PaymentStatus.PAID else PaymentStatus.FAILED
            dao.updateOrderStatus(order.id, nextStatus, ref)
            if (succeed && order.paymentStatus != PaymentStatus.PAID) {
                dao.incrementVideoSales(order.videoId)
            }
            Result.success(order.copy(paymentStatus = nextStatus, paymentReference = ref))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createOrderAndInitiatePayment(
        buyer: UserEntity,
        video: VideoEntity
    ): Result<Pair<OrderEntity, PaymentInitResult>> = withContext(Dispatchers.IO) {
        try {
            val savedOrder = createOrderForDemoCheckout(buyer, video).getOrThrow()
            val paymentResult = paymentGateway.createServerOrder(savedOrder)
            if (paymentResult is PaymentInitResult.CheckoutUrlReady) {
                dao.updateOrderStatus(
                    orderId = savedOrder.id,
                    status = PaymentStatus.PENDING_PAYMENT,
                    reference = paymentResult.providerOrderId
                )
            }
            Result.success(savedOrder to paymentResult)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun retryPaymentForOrder(order: OrderEntity): PaymentInitResult {
        return paymentGateway.createServerOrder(order)
    }

    suspend fun exportVideoToSaf(video: VideoEntity, destinationUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (video.previewUri.isNotBlank()) {
                val srcUri = Uri.parse(video.previewUri)
                val inputStream = if (srcUri.scheme == "file") {
                    File(requireNotNull(srcUri.path)).inputStream()
                } else {
                    context.contentResolver.openInputStream(srcUri)
                }
                inputStream?.use { input ->
                    context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                        input.copyTo(output)
                    } ?: return@withContext Result.failure(IllegalStateException("Unable to write to chosen location."))
                } ?: return@withContext Result.failure(IllegalStateException("Original video file not found locally."))
                Result.success(Unit)
            } else {
                // Demo Mode: save a real downloadable demo license & manifest file to the user's chosen location.
                val manifest = buildString {
                    appendLine("DREAM WORLD VIDEO MARKET — DEMO LICENSE RECEIPT")
                    appendLine("=================================================")
                    appendLine("Title: ${video.title}")
                    appendLine("Seller: ${video.sellerName}")
                    appendLine("Country: ${video.country}")
                    appendLine("Category: ${video.category}")
                    appendLine("Resolution: ${video.resolution}")
                    appendLine("Duration: ${SecurityUtils.formatDuration(video.durationSec)}")
                    appendLine("Bundle Clips: ${video.bundleCount}")
                    appendLine("Price: ${SecurityUtils.formatInr(video.priceInr)}")
                    appendLine()
                    appendLine("NOTE: This file was generated in DEMO MODE.")
                    appendLine("In production, connect VIDEO_CDN_BASE_URL to stream & download the full 4K master MP4.")
                }
                context.contentResolver.openOutputStream(destinationUri)?.use { output ->
                    output.write(manifest.toByteArray(Charsets.UTF_8))
                } ?: return@withContext Result.failure(IllegalStateException("Unable to write demo download file."))
                Result.success(Unit)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Admin actions
    suspend fun updateVideoStatus(videoId: Long, status: String) = withContext(Dispatchers.IO) {
        dao.updateVideoStatus(videoId, status)
    }

    suspend fun deleteVideo(videoId: Long) = withContext(Dispatchers.IO) {
        dao.deleteVideoById(videoId)
    }

    suspend fun setUserActive(userId: Long, active: Boolean) = withContext(Dispatchers.IO) {
        dao.setUserActive(userId, active)
    }

    suspend fun setUserRole(userId: Long, role: String) = withContext(Dispatchers.IO) {
        dao.setUserRole(userId, role)
    }

    suspend fun updateOrderStatusByAdmin(orderId: Long, status: String, reference: String) = withContext(Dispatchers.IO) {
        val existingOrders = dao.observeAllOrders().first()
        val target = existingOrders.firstOrNull { it.id == orderId }
        dao.updateOrderStatus(orderId, status, reference.trim())
        if (target != null && target.paymentStatus != PaymentStatus.PAID && status == PaymentStatus.PAID) {
            dao.incrementVideoSales(target.videoId)
        }
    }

    suspend fun deleteOrder(orderId: Long) = withContext(Dispatchers.IO) {
        dao.deleteOrderById(orderId)
    }

    suspend fun updatePlatformSettings(commissionPct: Double, whatsappNumber: String) = withContext(Dispatchers.IO) {
        dao.upsertSettings(
            PlatformSettingsEntity(
                id = 1,
                commissionRatePct = commissionPct.coerceIn(0.0, 50.0),
                whatsappSupportNumber = SecurityUtils.sanitizeDigits(whatsappNumber),
                updatedAt = System.currentTimeMillis()
            )
        )
    }
}
