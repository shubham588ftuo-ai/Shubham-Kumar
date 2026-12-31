package com.example.ui.components

import android.net.Uri
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CredentialStatus
import com.example.data.PaymentStatus
import com.example.data.VideoStatus
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.WhatsAppGreen

fun resolveThumbnailRes(thumbnailKey: String): Int = when (thumbnailKey) {
    "bundle" -> R.drawable.img_bundle_showcase_1798739711329
    "india" -> R.drawable.img_india_cinema_1798739710992
    "night" -> R.drawable.img_global_night_1798739711222
    else -> R.drawable.img_hero_banner_1798739709757
}

@Composable
fun CinematicThumbnail(
    thumbnailKey: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val resId = resolveThumbnailRes(thumbnailKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun VideoPreviewPlayer(
    previewUri: String,
    thumbnailKey: String,
    title: String,
    durationSec: Int = 30,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember(previewUri, title) { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var elapsedSec by remember(previewUri, title) { mutableStateOf(0) }
    val safeDuration = durationSec.coerceAtLeast(10)

    LaunchedEffect(isPlaying, previewUri, safeDuration) {
        if (previewUri.isBlank() && isPlaying) {
            while (isPlaying) {
                delay(1000L)
                elapsedSec = if (elapsedSec + 1 >= safeDuration) 0 else elapsedSec + 1
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(16.dp))
            .background(VoidBlack)
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
    ) {
        if (previewUri.isNotBlank() && isPlaying) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val controller = MediaController(ctx)
                        controller.setAnchorView(this)
                        setMediaController(controller)
                        setVideoURI(Uri.parse(previewUri))
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val infinite = rememberInfiniteTransition(label = "preview_ken_burns")
            val zoom by infinite.animateFloat(
                initialValue = 1.0f,
                targetValue = if (isPlaying) 1.16f else 1.04f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = if (isPlaying) 5000 else 9000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "preview_zoom"
            )
            CinematicThumbnail(
                thumbnailKey = thumbnailKey,
                contentDescription = title,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.12f),
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
            )
            // Watermark & Demo Preview Pill
            Surface(
                color = VoidBlack.copy(alpha = 0.72f),
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(1.dp, CinemaGold.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = if (previewUri.isNotBlank()) "LOCAL ORIGINAL PREVIEW" else if (isPlaying) "PLAYING • DEMO PREVIEW" else "DEMO PREVIEW READY",
                    style = MaterialTheme.typography.labelMedium,
                    color = CinemaGold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            // Center Play/Pause Button
            Surface(
                onClick = { isPlaying = !isPlaying },
                color = if (isPlaying) VoidBlack.copy(alpha = 0.55f) else CinemaGold,
                shape = CircleShape,
                border = if (isPlaying) BorderStroke(1.5.dp, CinemaGold) else null,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause preview" else "Play preview",
                        tint = if (isPlaying) CinemaGold else VoidBlack,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            // Bottom Scrubber & Time Counter
            if (previewUri.isBlank()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${com.example.data.SecurityUtils.formatDuration(elapsedSec)} / ${com.example.data.SecurityUtils.formatDuration(safeDuration)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                        Surface(
                            onClick = { isMuted = !isMuted },
                            color = Color.Transparent,
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = if (isMuted) "Unmute preview" else "Mute preview",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    LinearProgressIndicator(
                        progress = { (elapsedSec.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f) },
                        color = CinemaGold,
                        trackColor = Color.White.copy(alpha = 0.22f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

fun paymentStatusColor(status: String): Color = when (status) {
    PaymentStatus.PAID -> EmeraldVerified
    PaymentStatus.PENDING_PAYMENT -> AmberWarning
    PaymentStatus.FAILED, PaymentStatus.REFUNDED -> RoseAlert
    else -> ElectricCyan
}

fun paymentStatusLabel(status: String): String = when (status) {
    PaymentStatus.PAID -> "PAID"
    PaymentStatus.PENDING_PAYMENT -> "PENDING PAYMENT"
    PaymentStatus.FAILED -> "FAILED"
    PaymentStatus.REFUNDED -> "REFUNDED"
    else -> status
}

fun videoStatusColor(status: String): Color = when (status) {
    VideoStatus.FEATURED -> CinemaGold
    VideoStatus.APPROVED -> EmeraldVerified
    VideoStatus.PENDING -> AmberWarning
    VideoStatus.REJECTED -> RoseAlert
    else -> ElectricCyan
}

@Composable
fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderSubtle),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CredentialStatusList(
    items: List<CredentialStatus>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { item ->
            val color = if (item.isConfigured) EmeraldVerified else AmberWarning
            Surface(
                color = CardSurface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (item.isConfigured) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                        contentDescription = if (item.isConfigured) "Configured" else "Needs credentials",
                        tint = color,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (item.isConfigured) "READY" else "NEEDS KEY",
                                style = MaterialTheme.typography.labelMedium,
                                color = color
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.keyName,
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.purpose,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WhatsAppSupportButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "WhatsApp Support"
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = WhatsAppGreen,
            contentColor = Color(0xFF042611)
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.height(48.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.SupportAgent,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun PaymentNotConfiguredNotice(
    orderId: Long,
    missingKeys: List<String>,
    onOpenWhatsApp: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, AmberWarning.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = AmberWarning,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Live Payment Credentials Needed",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Order #$orderId has been saved as PENDING_PAYMENT. This app never fakes successful payments or unlocks downloads without server-verified settlement.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            Surface(
                color = VoidBlack,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Add these in AI Studio Secrets:",
                        style = MaterialTheme.typography.labelSmall,
                        color = CinemaGold
                    )
                    missingKeys.forEach { key ->
                        Text(
                            text = "• $key",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text("Close")
                }
                WhatsAppSupportButton(
                    onClick = onOpenWhatsApp,
                    label = "Get Help",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
