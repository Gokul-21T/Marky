package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.RentMapViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddPropertyScreen(
    viewModel: RentMapViewModel,
    onBack: () -> Unit
) {
    val aiState by viewModel.aiState.collectAsState()

    var title by remember { mutableStateOf("") }
    var rent by remember { mutableStateOf("") }
    var deposit by remember { mutableStateOf("") }
    
    var bhkType by remember { mutableStateOf("2 BHK") }
    var furnishing by remember { mutableStateOf("Furnished") }
    var amenitiesText by remember { mutableStateOf("Wifi, Gym, Parking, Pool, Security") }
    
    var address by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf(37.7749) }
    var longitude by remember { mutableStateOf(-122.4194) }

    var customDescription by remember { mutableStateOf("") }
    var locationSelectedOnMap by remember { mutableStateOf(false) }

    // If Gemini client returns a description, overwrite our customDescription state smoothly
    LaunchedEffect(aiState.generatedDescription) {
        if (aiState.generatedDescription.isNotEmpty()) {
            customDescription = aiState.generatedDescription
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 90.dp)
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("add_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Publish Rental Pin",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CreamWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // Section 1: Visual Map PIN dropping selection
                Text(
                    text = "1. Mapping Coordinates & Pin Placement",
                    color = LightGold,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Tap on the coordinate grid below to manually drop your Rent pin.",
                            color = LightSlate,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        // Interactive canvas mini mapping system
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(BgSlate)
                                .pointerInput(Unit) {
                                    // Custom taps set pinning coords
                                    detectTapGestures { offset ->
                                        // Convert click relative to center
                                        val clickX = offset.x - (size.width / 2f)
                                        val clickY = offset.y - (size.height / 2f)
                                        latitude = 37.7749 + (clickY * -0.0001)
                                        longitude = -122.4194 + (clickX * 0.0001)
                                        locationSelectedOnMap = true
                                    }
                                }
                                .testTag("add_manual_map_pin_canvas")
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Draw lines representing grid mapping
                                drawLine(
                                    color = BorderSlate,
                                    start = Offset(0f, size.height / 2f),
                                    end = Offset(size.width, size.height / 2f),
                                    strokeWidth = 2f
                                )
                                drawLine(
                                    color = BorderSlate,
                                    start = Offset(size.width / 2f, 0f),
                                    end = Offset(size.width / 2f, size.height),
                                    strokeWidth = 2f
                                )

                                // Current selected Pin rendering
                                drawCircle(
                                    color = if (locationSelectedOnMap) GoldAmber else MediumSlate,
                                    radius = 24f,
                                    center = Offset(size.width / 2f + ((longitude.toFloat() - (-122.4194f)) * 1000000000f).coerceIn(-150f, 150f), size.height / 2f)
                                )
                            }

                            // Pulsing location marker indicator overlay
                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .clip(CircleShape)
                                    .background(if (locationSelectedOnMap) GoldAmber else BorderSlate)
                                    .padding(8.dp)
                            ) {
                                Icon(Icons.Default.PinDrop, contentDescription = null, tint = BgSlate, modifier = Modifier.size(16.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Trigger address resolution
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("LAT: ${String.format("%.4f", latitude)}", color = MediumSlate, fontSize = 11.sp)
                                Text("LNG: ${String.format("%.4f", longitude)}", color = MediumSlate, fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    val districts = listOf("SoMa", "Mission", "Pacific Heights", "Nob Hill", "Marina", "Castro")
                                    address = "${(100..999).random()} Broadway St, ${districts.random()} District, SF"
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = BorderSlate),
                                modifier = Modifier.testTag("auto_detect_address_button")
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Auto-Detect Address", fontSize = 11.sp, color = CreamWhite)
                            }
                        }

                        if (address.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = "Resolved: $address", color = SuccessGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                // Section 2: Property specifications Form fields
                Text(
                    text = "2. Core Specifications",
                    color = LightGold,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Property Title", color = MediumSlate) },
                    placeholder = { Text("The Golden Gate Manor") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAmber, unfocusedBorderColor = BorderSlate, focusedTextColor = CreamWhite, unfocusedTextColor = LightSlate
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("add_title_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = rent,
                        onValueChange = { rent = it },
                        label = { Text("Monthly Rent (USD)", color = MediumSlate) },
                        placeholder = { Text("2400") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAmber, unfocusedBorderColor = BorderSlate, focusedTextColor = CreamWhite
                        ),
                        modifier = Modifier.weight(1f).testTag("add_rent_input")
                    )

                    OutlinedTextField(
                        value = deposit,
                        onValueChange = { deposit = it },
                        label = { Text("Deposit Requirement", color = MediumSlate) },
                        placeholder = { Text("3000") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAmber, unfocusedBorderColor = BorderSlate, focusedTextColor = CreamWhite
                        ),
                        modifier = Modifier.weight(1f).testTag("add_deposit_input")
                    )
                }

                // BHK selector
                Text("Select BHK Layout", color = CreamWhite, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1 BHK", "2 BHK", "3 BHK", "4+ BHK").forEach { type ->
                        val isSel = bhkType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) BorderSlate else SurfaceSlate)
                                .border(1.dp, if (isSel) GoldAmber else BorderSlate, RoundedCornerShape(8.dp))
                                .clickable { bhkType = type }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(type, color = if (isSel) GoldAmber else LightSlate, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Furnishing
                Text("Select Furnishing State", color = CreamWhite, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Furnished", "Semi-Furnished", "Unfurnished").forEach { furn ->
                        val isSel = furnishing == furn
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) BorderSlate else SurfaceSlate)
                                .border(1.dp, if (isSel) GoldAmber else BorderSlate, RoundedCornerShape(8.dp))
                                .clickable { furnishing = furn }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(furn, color = if (isSel) GoldAmber else LightSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                OutlinedTextField(
                    value = amenitiesText,
                    onValueChange = { amenitiesText = it },
                    label = { Text("Amenities (Comma separated)", color = MediumSlate) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAmber, unfocusedBorderColor = BorderSlate, focusedTextColor = CreamWhite
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                // Section 3: AI Generated advertising description
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "3. Listing Description",
                        color = LightGold,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    // Autowrite button trigger
                    TextButton(
                        onClick = {
                            viewModel.generateAiDescription(title, bhkType, furnishing, amenitiesText)
                        },
                        modifier = Modifier.testTag("ai_autosuggest_description")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Creative AI Auto-Write", color = GoldAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (aiState.requestLoading) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = GoldAmber, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Drafting premium ad-copy via Gemini...", color = LightGold, fontSize = 12.sp)
                    }
                }

                OutlinedTextField(
                    value = customDescription,
                    onValueChange = { customDescription = it },
                    label = { Text("Advertising Text Copy", color = MediumSlate) },
                    placeholder = { Text("Tell users why your dynamic property is spectacular...") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldAmber, unfocusedBorderColor = BorderSlate, focusedTextColor = CreamWhite, unfocusedTextColor = LightSlate
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .testTag("add_description_input")
                )
            }
        }

        // FLOATING PUBLISH TRIGGER BAR
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                Button(
                    onClick = {
                        val finalTitle = if (title.isBlank()) "Cosmic Heights Home" else title
                        val finalDesc = if (customDescription.isBlank()) "Stunning home located in the heart of the district, with dynamic access lines." else customDescription
                        val finalRent = rent.toIntOrNull() ?: 2100
                        val finalDeposit = deposit.toIntOrNull() ?: 2500
                        val finalAddress = if (address.isBlank()) "820 Guerrero St, San Francisco" else address

                        viewModel.listNewProperty(
                            title = finalTitle,
                            description = finalDesc,
                            rent = finalRent,
                            deposit = finalDeposit,
                            bhk = bhkType,
                            furnishing = furnishing,
                            amenities = amenitiesText,
                            lat = latitude,
                            lng = longitude,
                            address = finalAddress
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldAmber),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("add_publish_submit_button")
                ) {
                    Text("Pin Live Workspace Listing", color = BgSlate, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
                }
            }
        }
    }
}
