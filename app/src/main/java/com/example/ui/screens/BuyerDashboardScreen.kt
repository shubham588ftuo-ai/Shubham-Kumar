package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.PaymentStatus
import com.example.data.SecurityUtils
import com.example.data.VideoEntity
import com.example.ui.components.MetricCard
import com.example.ui.components.StatusPill
import com.example.ui.components.WhatsAppSupportButton
import com.example.ui.components.paymentStatusColor
import com.example.ui.components.paymentStatusLabel
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VoidBlack

@Composable
fun BuyerDashboardScreen(
    orders: List<OrderEntity>,
    videosById: Map<Long, VideoEntity>,
    onRetryPayment: (OrderEntity) -> Unit,
    onDownloadVideo: (VideoEntity) -> Unit,
    onOpenWhatsApp: (String) -> Unit
) {
    var filterMode by remember { mutableStateOf("ALL") }
    val paidOrders = orders.filter { it.paymentStatus == PaymentStatus.PAID }
    val pendingOrders = orders.filter { it.paymentStatus == PaymentStatus.PENDING_PAYMENT }
    val visibleOrders = when (filterMode) {
        "PAID" -> paidOrders
        "PENDING" -> pendingOrders
        else -> orders
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Buyer Library", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text(
                    "Purchase history & verified video downloads",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "OWNED",
                    value = paidOrders.size.toString(),
                    subtitle = "Ready to download",
                    icon = Icons.Rounded.CheckCircle,
                    accent = EmeraldVerified,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "PENDING",
                    value = pendingOrders.size.toString(),
                    subtitle = "Awaiting payment",
                    icon = Icons.Rounded.HourglassTop,
                    accent = AmberWarning,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ALL" to "All (${orders.size})", "PAID" to "Owned (${paidOrders.size})", "PENDING" to "Pending (${pendingOrders.size})").forEach { (key, label) ->
                    FilterChip(
                        selected = filterMode == key,
                        onClick = { filterMode = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan,
                            selectedLabelColor = VoidBlack
                        ),
                        modifier = Modifier.height(48.dp)
                    )
                }
            }
        }

        if (visibleOrders.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, null, tint = ElectricCyan, modifier = Modifier.size(38.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("No orders in this view", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text(
                            "Browse the Explore catalog for ₹10 singles and ₹100 30-video bundles.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(visibleOrders, key = { it.id }) { order ->
                val video = videosById[order.videoId]
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    border = BorderStroke(1.dp, BorderSubtle),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ORDER #${order.id}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                            StatusPill(
                                label = paymentStatusLabel(order.paymentStatus),
                                color = paymentStatusColor(order.paymentStatus)
                            )
                        }
                        Text(
                            text = order.videoTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Seller: ${order.sellerName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = SecurityUtils.formatInr(order.grossAmountInr),
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = CinemaGold
                            )
                        }
                        if (order.paymentReference.isNotBlank()) {
                            Text(
                                text = "Ref: ${order.paymentReference}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        when (order.paymentStatus) {
                            PaymentStatus.PAID -> {
                                Button(
                                    onClick = { if (video != null) onDownloadVideo(video) },
                                    enabled = video != null,
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = VoidBlack),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Download Purchased Video")
                                }
                            }
                            PaymentStatus.PENDING_PAYMENT -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onRetryPayment(order) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CinemaGold, contentColor = VoidBlack),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Payment, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Pay Now")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            onOpenWhatsApp("Hello Dream World Support, I need help completing Order #${order.id} (${order.videoTitle}).")
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                    ) {
                                        Text("Support", color = ElectricCyan)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            WhatsAppSupportButton(
                onClick = { onOpenWhatsApp("Hello Dream World Support, I have a question about my purchased videos.") },
                label = "WhatsApp Customer Support",
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
