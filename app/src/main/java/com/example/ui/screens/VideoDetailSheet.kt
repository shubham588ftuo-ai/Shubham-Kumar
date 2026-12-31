package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.SecurityUtils
import com.example.data.VideoEntity
import com.example.ui.components.StatusPill
import com.example.ui.components.VideoPreviewPlayer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VoidBlack
import com.example.ui.theme.WhatsAppGreen
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoDetailSheet(
    video: VideoEntity,
    isOwned: Boolean,
    isSellerOwner: Boolean,
    hasPendingOrder: Boolean,
    commissionRatePct: Double,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onBuyClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val commissionAmount = ((video.priceInr * commissionRatePct) / 100.0 * 100.0).roundToLong() / 100.0
    val sellerShare = ((video.priceInr - commissionAmount) * 100.0).roundToLong() / 100.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = VelvetSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                        label = if (video.isBundle) "${video.bundleCount}-CLIP BUNDLE" else video.category.uppercase(),
                        color = CinemaGold
                    )
                    StatusPill(label = video.country.uppercase(), color = ElectricCyan)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close preview")
                }
            }

            Spacer(Modifier.height(10.dp))

            VideoPreviewPlayer(
                previewUri = video.previewUri,
                thumbnailKey = video.thumbnailKey,
                title = video.title,
                durationSec = video.durationSec
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = video.title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "By ${video.sellerName}",
                style = MaterialTheme.typography.labelLarge,
                color = CinemaGold
            )

            Spacer(Modifier.height(10.dp))
            Text(
                text = video.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(14.dp))

            // Metadata row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InfoBadge(
                    icon = Icons.Rounded.Schedule,
                    text = SecurityUtils.formatDuration(video.durationSec),
                    modifier = Modifier.weight(1f)
                )
                InfoBadge(
                    icon = Icons.Rounded.Public,
                    text = video.resolution,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            // Transparent Commission & Price Breakdown Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Transparent Revenue Split",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricCyan
                    )
                    SplitRow("Total Price", SecurityUtils.formatInr(video.priceInr), Color.White)
                    SplitRow(
                        "Platform Commission (${commissionRatePct.toInt()}%)",
                        SecurityUtils.formatInr(commissionAmount),
                        MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    SplitRow("Creator Net Earnings", SecurityUtils.formatInr(sellerShare), EmeraldVerified)
                }
            }

            Spacer(Modifier.height(18.dp))

            if (isOwned || isSellerOwner) {
                Button(
                    onClick = onDownloadClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldVerified,
                        contentColor = VoidBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detail_download_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSellerOwner) "Download Your Original" else "Download Purchased Video",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            } else {
                Button(
                    onClick = onBuyClick,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CinemaGold,
                        contentColor = VoidBlack
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("detail_buy_button")
                ) {
                    Icon(
                        imageVector = if (hasPendingOrder) Icons.Rounded.Lock else Icons.Rounded.ShoppingCart,
                        contentDescription = null
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (hasPendingOrder) {
                            "Order Pending • Retry Checkout (${SecurityUtils.formatInr(video.priceInr)})"
                        } else {
                            "Buy Now • ${SecurityUtils.formatInr(video.priceInr)}"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = onWhatsAppClick,
                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("detail_whatsapp_button")
            ) {
                Icon(Icons.Rounded.SupportAgent, contentDescription = null, tint = WhatsAppGreen)
                Spacer(Modifier.width(8.dp))
                Text("Ask About This Video on WhatsApp", color = WhatsAppGreen)
            }
        }
    }
}

@Composable
private fun InfoBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardSurface,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White
            )
        }
    }
}

@Composable
private fun SplitRow(label: String, amount: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = amount,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
            color = color
        )
    }
}
