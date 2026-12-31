package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.CredentialStatus
import com.example.data.UserEntity
import com.example.ui.components.CredentialStatusList
import com.example.ui.components.StatusPill
import com.example.ui.components.WhatsAppSupportButton
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RoseAlert
import com.example.ui.theme.VelvetSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSheet(
    user: UserEntity,
    credentials: List<CredentialStatus>,
    onSwitchDemoRole: (String) -> Unit,
    onDismiss: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onLogout: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Account & Demo Switcher", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close account sheet")
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(user.fullName, style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(user.role, CinemaGold)
                        StatusPill(user.country.uppercase(), ElectricCyan)
                        StatusPill("DEMO MODE", com.example.ui.theme.EmeraldVerified)
                    }
                }
            }

            Text(
                text = "Switch Demo Role Instantly",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    com.example.data.UserRole.BUYER to "Buyer",
                    com.example.data.UserRole.SELLER to "Seller",
                    com.example.data.UserRole.ADMIN to "Admin"
                ).forEach { (role, label) ->
                    Button(
                        onClick = { onSwitchDemoRole(role) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (user.role == role) CinemaGold else CardSurface,
                            contentColor = if (user.role == role) com.example.ui.theme.VoidBlack else Color.White
                        ),
                        border = BorderStroke(1.dp, if (user.role == role) CinemaGold else BorderSubtle),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(label)
                    }
                }
            }

            Text(
                text = "Production Integration Placeholders (Optional Later)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CredentialStatusList(items = credentials)

            WhatsAppSupportButton(
                onClick = onOpenWhatsApp,
                label = "WhatsApp Support (Demo Chat)",
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = RoseAlert.copy(alpha = 0.2f), contentColor = RoseAlert),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Sign Out")
            }
        }
    }
}
