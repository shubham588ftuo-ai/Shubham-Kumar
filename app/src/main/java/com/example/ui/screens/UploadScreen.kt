package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.SecurityUtils
import com.example.ui.components.VideoPreviewPlayer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.VoidBlack
import com.example.ui.viewmodel.MarketplaceViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    defaultCountry: String,
    commissionRatePct: Double,
    isCloudStorageReady: Boolean,
    isBusy: Boolean,
    onImportPickedVideo: suspend (Uri) -> Result<String>,
    onPublish: (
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
        thumbnailKey: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onNotify: (String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Aerial & Drone") }
    var country by remember { mutableStateOf(defaultCountry.ifBlank { "India" }) }
    var priceText by remember { mutableStateOf("10") }
    var isBundle by remember { mutableStateOf(false) }
    var bundleCountText by remember { mutableStateOf("30") }
    var durationText by remember { mutableStateOf("45") }
    var resolution by remember { mutableStateOf("4K UHD") }
    var thumbnailKey by remember { mutableStateOf("india") }
    var pickedPreviewUri by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }
    var countryExpanded by remember { mutableStateOf(false) }
    var isCopying by remember { mutableStateOf(false) }

    // Zero-permission Android Photo Picker (Play Policy compliant)
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                isCopying = true
                onImportPickedVideo(uri)
                    .onSuccess { localUri ->
                        pickedPreviewUri = localUri
                        onNotify("Video attached for preview and local export!")
                    }
                    .onFailure { onNotify(it.message ?: "Could not load selected video.") }
                isCopying = false
            }
        }
    }

    val priceValue = priceText.toDoubleOrNull() ?: 0.0
    val commissionAmt = ((priceValue * commissionRatePct) / 100.0 * 100.0).roundToLong() / 100.0
    val netEarnings = ((priceValue - commissionAmt) * 100.0).roundToLong() / 100.0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBlack),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Upload & Sell Original Video",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                Text(
                    text = "Set your own INR price and earn globally",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            Surface(
                color = ElectricCyan.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Demo Mode • Pick a local clip or use cover artwork for instant preview & export.",
                        style = MaterialTheme.typography.labelSmall,
                        color = ElectricCyan
                    )
                }
            }
        }

        item {
            VideoPreviewPlayer(
                previewUri = pickedPreviewUri,
                thumbnailKey = if (isBundle) "bundle" else thumbnailKey,
                title = title.ifBlank { "Selected Video Preview" },
                durationSec = durationText.toIntOrNull() ?: 45
            )
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = {
                    videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                },
                enabled = !isCopying,
                border = BorderStroke(1.dp, ElectricCyan),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("pick_video_button")
            ) {
                Icon(Icons.Rounded.VideoFile, contentDescription = null, tint = ElectricCyan)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        isCopying -> "Importing video..."
                        pickedPreviewUri.isNotBlank() -> "Change Selected Video"
                        else -> "Pick Original Video (Photo Picker)"
                    },
                    color = ElectricCyan
                )
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Video Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_title_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description & License Notes") },
                        minLines = 3,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_description_input")
                    )

                    ExposedDropdownMenuBox(
                        expanded = catExpanded,
                        onExpandedChange = { catExpanded = !catExpanded }
                    ) {
                        OutlinedTextField(
                            value = category,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = catExpanded,
                            onDismissRequest = { catExpanded = false }
                        ) {
                            MarketplaceViewModel.CATEGORIES.filter { it != "All" }.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat) },
                                    onClick = { category = cat; catExpanded = false }
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = countryExpanded,
                        onExpandedChange = { countryExpanded = !countryExpanded }
                    ) {
                        OutlinedTextField(
                            value = country,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Country of Origin") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(countryExpanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = countryExpanded,
                            onDismissRequest = { countryExpanded = false }
                        ) {
                            MarketplaceViewModel.COUNTRIES.filter { it != "All" }.forEach { c ->
                                DropdownMenuItem(
                                    text = { Text(c) },
                                    onClick = { country = c; countryExpanded = false }
                                )
                            }
                        }
                    }

                    // Cover Artwork Theme Selector
                    Text("Cover Style", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("india" to "Heritage", "night" to "Neon", "hero" to "Aerial", "bundle" to "Bundle")) { (key, label) ->
                            FilterChip(
                                selected = thumbnailKey == key,
                                onClick = { thumbnailKey = key },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CinemaGold,
                                    selectedLabelColor = VoidBlack
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sell as Multi-Video Bundle", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("Example: 30 videos for ₹100", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = isBundle,
                            onCheckedChange = {
                                isBundle = it
                                if (it && priceText == "10") {
                                    priceText = "100"
                                    category = "Bundles"
                                }
                            }
                        )
                    }

                    if (isBundle) {
                        OutlinedTextField(
                            value = bundleCountText,
                            onValueChange = { bundleCountText = it.filter(Char::isDigit) },
                            label = { Text("Videos in Bundle") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Quick Price Presets + Custom Price
                    Text("Price (INR)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("10", "49", "100", "299")) { preset ->
                            FilterChip(
                                selected = priceText == preset,
                                onClick = { priceText = preset },
                                label = { Text("₹$preset") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan,
                                    selectedLabelColor = VoidBlack
                                ),
                                modifier = Modifier.height(48.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                        label = { Text("Custom Price (₹)") },
                        leadingIcon = { Icon(Icons.Rounded.CurrencyRupee, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("upload_price_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = durationText,
                            onValueChange = { durationText = it.filter(Char::isDigit) },
                            label = { Text("Duration (sec)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = resolution,
                            onValueChange = { resolution = it },
                            label = { Text("Resolution") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Live Commission Earnings Preview
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, EmeraldVerified.copy(alpha = 0.45f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Your Earnings Per Sale",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Buyer Pays", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(SecurityUtils.formatInr(priceValue), style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily), color = Color.White)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Platform Commission (${commissionRatePct.toInt()}%)", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("-${SecurityUtils.formatInr(commissionAmt)}", style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily), color = AmberWarning)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Net Creator Payout", color = EmeraldVerified, fontWeight = FontWeight.Bold)
                        Text(SecurityUtils.formatInr(netEarnings), style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily), color = EmeraldVerified)
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    onPublish(
                        title,
                        description,
                        category,
                        country,
                        priceValue,
                        isBundle,
                        bundleCountText.toIntOrNull() ?: 30,
                        durationText.toIntOrNull() ?: 45,
                        resolution.ifBlank { "4K UHD" },
                        pickedPreviewUri,
                        if (isBundle) "bundle" else thumbnailKey
                    ) {
                        title = ""
                        description = ""
                        pickedPreviewUri = ""
                    }
                },
                enabled = !isBusy && !isCopying,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaGold, contentColor = VoidBlack),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("publish_video_button")
            ) {
                Icon(Icons.Rounded.CloudUpload, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Publish Video to Marketplace",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
