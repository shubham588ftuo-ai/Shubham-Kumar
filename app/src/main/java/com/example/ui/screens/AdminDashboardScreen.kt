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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CredentialStatus
import com.example.data.OrderEntity
import com.example.data.PaymentStatus
import com.example.data.PlatformSettingsEntity
import com.example.data.SecurityUtils
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.data.VideoEntity
import com.example.data.VideoStatus
import com.example.ui.components.CredentialStatusList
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
fun AdminDashboardScreen(
    currentAdminId: Long,
    users: List<UserEntity>,
    videos: List<VideoEntity>,
    orders: List<OrderEntity>,
    settings: PlatformSettingsEntity,
    credentials: List<CredentialStatus>,
    onUpdateVideoStatus: (Long, String) -> Unit,
    onDeleteVideo: (Long) -> Unit,
    onToggleUserActive: (UserEntity) -> Unit,
    onSetUserRole: (UserEntity, String) -> Unit,
    onUpdateOrderStatus: (Long, String, String) -> Unit,
    onDeleteOrder: (Long) -> Unit,
    onSaveSettings: (Double, String) -> Unit
) {
    var section by remember { mutableStateOf("VIDEOS") }
    var commissionText by remember(settings.commissionRatePct) { mutableStateOf(settings.commissionRatePct.toInt().toString()) }
    var whatsappText by remember(settings.whatsappSupportNumber) { mutableStateOf(settings.whatsappSupportNumber) }

    val paidOrders = orders.filter { it.paymentStatus == PaymentStatus.PAID }
    val gmv = paidOrders.sumOf { it.grossAmountInr }
    val totalCommission = paidOrders.sumOf { it.commissionAmountInr }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text("Admin Control Center", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text(
                    "Users, videos, orders, commission & API readiness",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "VERIFIED GMV",
                    value = SecurityUtils.formatInr(gmv),
                    subtitle = "${paidOrders.size} paid orders",
                    icon = Icons.Rounded.Payments,
                    accent = CinemaGold,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "COMMISSION",
                    value = SecurityUtils.formatInr(totalCommission),
                    subtitle = "${settings.commissionRatePct.toInt()}% active rate",
                    icon = Icons.Rounded.Percent,
                    accent = EmeraldVerified,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    title = "USERS",
                    value = users.size.toString(),
                    subtitle = "${users.count { it.isActive }} active",
                    icon = Icons.Rounded.Group,
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "VIDEOS",
                    value = videos.size.toString(),
                    subtitle = "${videos.count { it.status == VideoStatus.PENDING }} pending",
                    icon = Icons.Rounded.VideoLibrary,
                    accent = AmberWarning,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Section selector chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("VIDEOS" to "Videos", "USERS" to "Users", "ORDERS" to "Orders", "SETTINGS" to "Config").forEach { (key, label) ->
                    FilterChip(
                        selected = section == key,
                        onClick = { section = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaGold,
                            selectedLabelColor = VoidBlack
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }
            }
        }

        when (section) {
            "VIDEOS" -> {
                items(videos, key = { it.id }) { video ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = video.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(8.dp))
                                StatusPill(video.status, videoStatusColor(video.status))
                            }
                            Text(
                                text = "${video.sellerName} • ${video.country} • ${SecurityUtils.formatInr(video.priceInr)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onUpdateVideoStatus(video.id, VideoStatus.APPROVED) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, null, tint = EmeraldVerified, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Approve", color = EmeraldVerified)
                                }
                                OutlinedButton(
                                    onClick = { onUpdateVideoStatus(video.id, VideoStatus.FEATURED) },
                                    modifier = Modifier.weight(1f).height(48.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp)
                                ) {
                                    Icon(Icons.Rounded.Star, null, tint = CinemaGold, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Feature", color = CinemaGold)
                                }
                                IconButton(onClick = { onDeleteVideo(video.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete video", tint = RoseAlert)
                                }
                            }
                        }
                    }
                }
            }

            "USERS" -> {
                items(users, key = { it.id }) { user ->
                    val isSelf = user.id == currentAdminId
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.fullName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                                    Text("${user.email} • ${user.country}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(
                                    label = if (user.isActive) user.role else "SUSPENDED",
                                    color = if (user.isActive) ElectricCyan else RoseAlert
                                )
                            }
                            if (!isSelf) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    val nextRole = if (user.role == UserRole.SELLER) UserRole.BUYER else UserRole.SELLER
                                    OutlinedButton(
                                        onClick = { onSetUserRole(user, nextRole) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Make $nextRole", color = CinemaGold)
                                    }
                                    OutlinedButton(
                                        onClick = { onToggleUserActive(user) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Block, null, tint = if (user.isActive) RoseAlert else EmeraldVerified, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (user.isActive) "Suspend" else "Restore", color = if (user.isActive) RoseAlert else EmeraldVerified)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "ORDERS" -> {
                if (orders.isEmpty()) {
                    item {
                        Text(
                            text = "No marketplace orders created yet. Buyer orders appear here with live commission splits.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    items(orders, key = { it.id }) { order ->
                        var refInput by remember(order.id) { mutableStateOf(order.paymentReference) }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            border = BorderStroke(1.dp, BorderSubtle),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Order #${order.id}", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                    StatusPill(paymentStatusLabel(order.paymentStatus), paymentStatusColor(order.paymentStatus))
                                }
                                Text(order.videoTitle, style = MaterialTheme.typography.bodyMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "Buyer: ${order.buyerName} • Gross ${SecurityUtils.formatInr(order.grossAmountInr)} • Fee ${SecurityUtils.formatInr(order.commissionAmountInr)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = refInput,
                                    onValueChange = { refInput = it },
                                    label = { Text("Verified Bank/Gateway UTR Reference") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val ref = refInput.trim().ifBlank { "DEMO_ADMIN_${order.id}" }
                                            onUpdateOrderStatus(order.id, PaymentStatus.PAID, ref)
                                        },
                                        enabled = order.paymentStatus != PaymentStatus.PAID,
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Mark Paid (Demo)", color = EmeraldVerified)
                                    }
                                    OutlinedButton(
                                        onClick = { onUpdateOrderStatus(order.id, PaymentStatus.REFUNDED, refInput) },
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Text("Refund", color = AmberWarning)
                                    }
                                    IconButton(onClick = { onDeleteOrder(order.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete order", tint = RoseAlert)
                                    }
                                }
                                Text(
                                    text = "Demo Mode: Leave reference blank to generate a simulated ID, or enter a real UTR in production.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            "SETTINGS" -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderSubtle),
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Marketplace Commission & Support", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            OutlinedTextField(
                                value = commissionText,
                                onValueChange = { commissionText = it.filter(Char::isDigit) },
                                label = { Text("Platform Commission (%) — max 50") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = whatsappText,
                                onValueChange = { whatsappText = it.filter(Char::isDigit) },
                                label = { Text("WhatsApp Support Number (digits, e.g. 919876543210)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val rate = (commissionText.toDoubleOrNull() ?: 15.0).coerceIn(0.0, 50.0)
                                    onSaveSettings(rate, whatsappText)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CinemaGold, contentColor = VoidBlack),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Save, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Save Platform Settings", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item {
                    Text(
                        text = "Production Integration Placeholders (Optional)",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    CredentialStatusList(items = credentials)
                }
            }
        }
    }
}
