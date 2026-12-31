package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.OrderEntity
import com.example.data.SecurityUtils
import com.example.ui.components.StatusPill
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.VelvetSurface
import com.example.ui.theme.VoidBlack

private data class PaymentMethodOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val DEMO_METHODS = listOf(
    PaymentMethodOption("UPI", "UPI (GPay / PhonePe / Paytm)", "Instant simulated UPI approval", Icons.Rounded.QrCode2),
    PaymentMethodOption("CARD", "Credit / Debit Card", "Visa, Mastercard, RuPay (Mock)", Icons.Rounded.CreditCard),
    PaymentMethodOption("NETBANKING", "Netbanking", "Major Indian & global banks", Icons.Rounded.AccountBalance),
    PaymentMethodOption("WALLET", "Digital Wallet", "Simulated wallet checkout", Icons.Rounded.AccountBalanceWallet)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoCheckoutSheet(
    order: OrderEntity,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onCompletePayment: (methodLabel: String, succeed: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedMethod by remember { mutableStateOf(DEMO_METHODS.first().id) }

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
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    StatusPill(label = "DEMO PAYMENT • NO REAL CHARGE", color = CinemaGold)
                    Spacer(Modifier.height(6.dp))
                    Text("Demo Checkout", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close checkout")
                }
            }

            // Order Summary Card
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Order #${order.id}", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                    Text(order.videoTitle, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Payable Amount", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            SecurityUtils.formatInr(order.grossAmountInr),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                            color = CinemaGold
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Platform Commission (${order.commissionRatePct.toInt()}%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(SecurityUtils.formatInr(order.commissionAmountInr), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Creator Net Earnings", style = MaterialTheme.typography.labelSmall, color = EmeraldVerified)
                        Text(SecurityUtils.formatInr(order.sellerEarningInr), style = MaterialTheme.typography.labelMedium, color = EmeraldVerified)
                    }
                }
            }

            Text("Select Demo Payment Method", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

            DEMO_METHODS.forEach { method ->
                val selected = selectedMethod == method.id
                Surface(
                    color = if (selected) CinemaGold.copy(alpha = 0.1f) else CardSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (selected) CinemaGold else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedMethod = method.id }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(method.icon, contentDescription = null, tint = if (selected) CinemaGold else ElectricCyan, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(method.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text(method.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { selectedMethod = method.id },
                            colors = RadioButtonDefaults.colors(selectedColor = CinemaGold)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = { onCompletePayment(selectedMethod, true) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldVerified, contentColor = VoidBlack),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("demo_pay_success_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(color = VoidBlack, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                } else {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Pay ${SecurityUtils.formatInr(order.grossAmountInr)} (Simulate Success)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }

            OutlinedButton(
                onClick = { onCompletePayment(selectedMethod, false) },
                enabled = !isBusy,
                border = BorderStroke(1.dp, RoseAlert.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("demo_pay_fail_button")
            ) {
                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = RoseAlert, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Simulate Failed Payment", color = RoseAlert)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                Text(
                    "Simulated checkout for demo testing. Production slot ready in PaymentGatewayService for Razorpay/Stripe verification.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
