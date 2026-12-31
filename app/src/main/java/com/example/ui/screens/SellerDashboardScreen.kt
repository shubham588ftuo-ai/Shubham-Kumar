package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.PaymentStatus
import com.example.data.SecurityUtils
import com.example.data.VideoEntity
import com.example.ui.components.CinematicThumbnail
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.paymentStatusColor
import com.example.ui.components.paymentStatusLabel
import com.example.ui.components.videoStatusColor
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.VoidBlack

@Composable
fun SellerDashboardScreen(
    sellerVideos: List<VideoEntity>,
    sellerOrders: List<OrderEntity>,
    commissionRatePct: Double,
    onUploadClick: () -> Unit,
    onVideoClick: (VideoEntity) -> Unit,
    onDeleteVideo: (Long) -> Unit
) {
    val paidOrders = sellerOrders.filter { it.paymentStatus == PaymentStatus.PAID }
    val grossSales = paidOrders.sumOf { it.grossAmountInr }
    val netEarnings = paidOrders.sumOf { it.sellerEarningInr }
    val totalCommission = paidOrders.sumOf { it.commissionAmountInr }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Seller Studio", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                    Text(
                        "Sales, commissions & listed videos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onUploadClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaGold, contentColor = VoidBlack),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Upload")
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "NET EARNINGS",
                    value = SecurityUtils.formatInr(netEarnings),
                    subtitle = "${paidOrders.size} verified sales",
                    icon = Icons.Rounded.AccountBalanceWallet,
                    accent = EmeraldVerified,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "GROSS SALES",
                    value = SecurityUtils.formatInr(grossSales),
                    subtitle = "${sellerOrders.size} total orders",
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    accent = CinemaGold,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "COMMISSION",
                    value = SecurityUtils.formatInr(totalCommission),
                    subtitle = "${commissionRatePct.toInt()}% platform fee",
                    icon = Icons.Rounded.Percent,
                    accent = AmberWarning,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "LISTED CLIPS",
                    value = sellerVideos.size.toString(),
                    subtitle = "Active catalog",
                    icon = Icons.Rounded.VideoLibrary,
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Your Uploaded Videos",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        if (sellerVideos.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.VideoLibrary, null, tint = CinemaGold, modifier = Modifier.size(36.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No videos uploaded yet", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            "Upload your first original clip (e.g., ₹10 single or ₹100 30-clip bundle) to start selling worldwide.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(sellerVideos, key = { it.id }) { video ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVideoClick(video) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CinematicThumbnail(
                            thumbnailKey = video.thumbnailKey,
                            contentDescription = video.title,
                            modifier = Modifier
                                .size(width = 92.dp, height = 62.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusPill(video.status, videoStatusColor(video.status))
                                Text(
                                    text = SecurityUtils.formatInr(video.priceInr),
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                    color = CinemaGold
                                )
                            }
                        }
                        IconButton(onClick = { onDeleteVideo(video.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete video", tint = RoseAlert)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Recent Orders on Your Videos",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (sellerOrders.isEmpty()) {
            item {
                Text(
                    text = "No buyer orders yet. Once buyers initiate checkout, sales and commission breakdowns appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(sellerOrders, key = { it.id }) { order ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Order #${order.id} • ${order.buyerName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            StatusPill(paymentStatusLabel(order.paymentStatus), paymentStatusColor(order.paymentStatus))
                        }
                        Text(
                            text = order.videoTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Fee: ${SecurityUtils.formatInr(order.commissionAmountInr)} (${order.commissionRatePct.toInt()}%)",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberWarning
                            )
                            Text(
                                text = "Net: ${SecurityUtils.formatInr(order.sellerEarningInr)}",
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                color = EmeraldVerified
                            )
                        }
                    }
                }
            }
        }
    }
}
