package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.roundToLong

@Database(
    entities = [
        UserEntity::class,
        VideoEntity::class,
        OrderEntity::class,
        PlatformSettingsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun marketplaceDao(): MarketplaceDao

    companion object {
        const val DEMO_BUYER_EMAIL = "buyer@dreamworld.demo"
        const val DEMO_SELLER_EMAIL = "seller@dreamworld.demo"
        const val DEMO_ADMIN_EMAIL = "admin@dreamworld.demo"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val seedMutex = Mutex()

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "dream_world_video_market.db"
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }

        suspend fun seedCatalog(dao: MarketplaceDao) = seedMutex.withLock {
            if (dao.getSettings() == null) {
                dao.upsertSettings(
                    PlatformSettingsEntity(
                        id = 1,
                        commissionRatePct = 15.0,
                        whatsappSupportNumber = "910000000000"
                    )
                )
            }

            // Idempotent demo accounts guarded by seedMutex + IGNORE conflict policy.
            val buyerUser = ensureDemoUser(
                dao = dao,
                fullName = "Aanya Sharma (Demo Buyer)",
                email = DEMO_BUYER_EMAIL,
                country = "India",
                role = UserRole.BUYER
            )
            val sellerUser = ensureDemoUser(
                dao = dao,
                fullName = "Aarav Films Studio",
                email = DEMO_SELLER_EMAIL,
                country = "India",
                role = UserRole.SELLER
            )
            ensureDemoUser(
                dao = dao,
                fullName = "Dream World Admin",
                email = DEMO_ADMIN_EMAIL,
                country = "India",
                role = UserRole.ADMIN
            )

            if (dao.countVideos() > 0) return@withLock

            val now = System.currentTimeMillis()
            val sampleVideos = listOf(
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = sellerUser.fullName,
                    title = "Mega Creator Pack — 30 Cinematic 4K Reels",
                    description = "Curated bundle of 30 royalty-free vertical & widescreen stock clips covering drone cityscapes, golden hour landscapes, neon rain streets, and slow-motion transitions.",
                    category = "Bundles",
                    country = "India",
                    priceInr = 100.0,
                    isBundle = true,
                    bundleCount = 30,
                    durationSec = 1350,
                    resolution = "4K UHD • 30 Clips",
                    previewUri = "",
                    thumbnailKey = "bundle",
                    status = VideoStatus.FEATURED,
                    salesCount = 14,
                    createdAt = now - 5_000_000L
                ),
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = sellerUser.fullName,
                    title = "Royal Rajasthan Palace Lake at Twilight",
                    description = "Stabilized golden-hour aerial glide across misty Aravalli peaks and glowing palace reflections. Ideal for travel intros, documentaries, and short films.",
                    category = "Aerial & Drone",
                    country = "India",
                    priceInr = 10.0,
                    isBundle = false,
                    bundleCount = 1,
                    durationSec = 38,
                    resolution = "4K 60fps",
                    previewUri = "",
                    thumbnailKey = "india",
                    status = VideoStatus.FEATURED,
                    salesCount = 29,
                    createdAt = now - 4_000_000L
                ),
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = "Kuroda Motion Labs",
                    title = "Rain-Slicked Tokyo Neon Alley Walk",
                    description = "Moody anamorphic street sequence in Shinjuku after midnight with crisp cyan and amber bokeh reflections on wet asphalt.",
                    category = "Urban & Neon",
                    country = "Japan",
                    priceInr = 10.0,
                    isBundle = false,
                    bundleCount = 1,
                    durationSec = 42,
                    resolution = "4K ProRes",
                    previewUri = "",
                    thumbnailKey = "night",
                    status = VideoStatus.APPROVED,
                    salesCount = 18,
                    createdAt = now - 3_000_000L
                ),
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = "Skyline Cinema Global",
                    title = "Midnight Harbor Metropolis Aerial",
                    description = "Sweeping night drone reveal over a mountain-backed harbor skyline with shimmering water reflections and clean negative space for titles.",
                    category = "Aerial & Drone",
                    country = "Singapore",
                    priceInr = 49.0,
                    isBundle = false,
                    bundleCount = 1,
                    durationSec = 56,
                    resolution = "6K RAW",
                    previewUri = "",
                    thumbnailKey = "hero",
                    status = VideoStatus.APPROVED,
                    salesCount = 9,
                    createdAt = now - 2_000_000L
                ),
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = "Nomad Frame Studios",
                    title = "Global Travel B-Roll — 30 Clips Edition",
                    description = "Thirty ready-to-edit cinematic transitions filmed across India, UAE, Switzerland, and Japan. Includes color-graded Rec.709 masters.",
                    category = "Travel",
                    country = "UAE",
                    priceInr = 100.0,
                    isBundle = true,
                    bundleCount = 30,
                    durationSec = 1480,
                    resolution = "4K UHD • 30 Clips",
                    previewUri = "",
                    thumbnailKey = "bundle",
                    status = VideoStatus.APPROVED,
                    salesCount = 11,
                    createdAt = now - 1_500_000L
                ),
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = "Monsoon Lens India",
                    title = "Heritage Courtyard Lantern Loop",
                    description = "Seamless 4K atmospheric background loop with warm golden reflections suitable for music videos, festival promos, and YouTube intros.",
                    category = "Culture & Heritage",
                    country = "India",
                    priceInr = 10.0,
                    isBundle = false,
                    bundleCount = 1,
                    durationSec = 30,
                    resolution = "4K 30fps",
                    previewUri = "",
                    thumbnailKey = "india",
                    status = VideoStatus.APPROVED,
                    salesCount = 7,
                    createdAt = now - 1_000_000L
                ),
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = "Pacific Drift Media",
                    title = "Cyberpunk Rain Traffic Bokeh",
                    description = "High-contrast night street plate for commercials, tech reels, and lyric videos with rich teal-magenta highlights.",
                    category = "Tech & Motion",
                    country = "USA",
                    priceInr = 25.0,
                    isBundle = false,
                    bundleCount = 1,
                    durationSec = 34,
                    resolution = "4K 60fps",
                    previewUri = "",
                    thumbnailKey = "night",
                    status = VideoStatus.APPROVED,
                    salesCount = 15,
                    createdAt = now - 600_000L
                ),
                VideoEntity(
                    sellerId = sellerUser.id,
                    sellerName = "Alpine Dusk Collective",
                    title = "Starlight City Overlook Timelapse",
                    description = "Long-exposure night-to-blue-hour timelapse overlooking twinkling skyline lights and drifting mountain fog.",
                    category = "Nature & Timelapse",
                    country = "Switzerland",
                    priceInr = 10.0,
                    isBundle = false,
                    bundleCount = 1,
                    durationSec = 28,
                    resolution = "4K UHD",
                    previewUri = "",
                    thumbnailKey = "hero",
                    status = VideoStatus.PENDING,
                    salesCount = 0,
                    createdAt = now - 300_000L
                )
            )
            dao.insertVideos(sampleVideos)

            val commissionPct = 15.0
            val demoOrders = listOf(
                buildDemoOrder(
                    buyer = buyerUser,
                    sellerId = sellerUser.id,
                    sellerName = sellerUser.fullName,
                    videoId = 1L,
                    videoTitle = "Mega Creator Pack — 30 Cinematic 4K Reels",
                    priceInr = 100.0,
                    commissionPct = commissionPct,
                    status = PaymentStatus.PAID,
                    ref = "DEMO_UPI_20261231_001",
                    isBundle = true,
                    bundleCount = 30,
                    createdAt = now - 2_400_000L
                ),
                buildDemoOrder(
                    buyer = buyerUser,
                    sellerId = sellerUser.id,
                    sellerName = sellerUser.fullName,
                    videoId = 2L,
                    videoTitle = "Royal Rajasthan Palace Lake at Twilight",
                    priceInr = 10.0,
                    commissionPct = commissionPct,
                    status = PaymentStatus.PAID,
                    ref = "DEMO_CARD_20261231_002",
                    isBundle = false,
                    bundleCount = 1,
                    createdAt = now - 1_800_000L
                ),
                buildDemoOrder(
                    buyer = buyerUser,
                    sellerId = sellerUser.id,
                    sellerName = "Skyline Cinema Global",
                    videoId = 4L,
                    videoTitle = "Midnight Harbor Metropolis Aerial",
                    priceInr = 49.0,
                    commissionPct = commissionPct,
                    status = PaymentStatus.PENDING_PAYMENT,
                    ref = "",
                    isBundle = false,
                    bundleCount = 1,
                    createdAt = now - 900_000L
                )
            )
            demoOrders.forEach { dao.insertOrder(it) }
        }

        private suspend fun ensureDemoUser(
            dao: MarketplaceDao,
            fullName: String,
            email: String,
            country: String,
            role: String
        ): UserEntity {
            val existing = dao.getUserByEmail(email)
            if (existing != null) return existing
            val salt = SecurityUtils.generateSalt()
            val randomSeedSecret = SecurityUtils.generateSalt()
            val user = UserEntity(
                fullName = fullName,
                email = email,
                country = country,
                role = role,
                passwordHash = SecurityUtils.hashPassword(randomSeedSecret, salt, iterations = 1000),
                passwordSalt = salt,
                isActive = true
            )
            val insertedId = dao.insertUserIgnore(user)
            if (insertedId > 0L) {
                return user.copy(id = insertedId)
            }
            return checkNotNull(dao.getUserByEmail(email)) { "Failed to load demo user: $email" }
        }

        private fun buildDemoOrder(
            buyer: UserEntity,
            sellerId: Long,
            sellerName: String,
            videoId: Long,
            videoTitle: String,
            priceInr: Double,
            commissionPct: Double,
            status: String,
            ref: String,
            isBundle: Boolean,
            bundleCount: Int,
            createdAt: Long
        ): OrderEntity {
            val fee = ((priceInr * commissionPct) / 100.0 * 100.0).roundToLong() / 100.0
            val earning = ((priceInr - fee) * 100.0).roundToLong() / 100.0
            return OrderEntity(
                buyerId = buyer.id,
                buyerName = buyer.fullName,
                sellerId = sellerId,
                sellerName = sellerName,
                videoId = videoId,
                videoTitle = videoTitle,
                grossAmountInr = priceInr,
                commissionRatePct = commissionPct,
                commissionAmountInr = fee,
                sellerEarningInr = earning,
                paymentStatus = status,
                paymentReference = ref,
                isBundle = isBundle,
                bundleCount = bundleCount,
                createdAt = createdAt,
                updatedAt = createdAt
            )
        }
    }
}
