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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PropertyEntity
import com.example.ui.theme.*
import com.example.viewmodel.RentMapViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PropertyDetailScreen(
    viewModel: RentMapViewModel,
    onBack: () -> Unit,
    onNavigateToChat: (PropertyEntity) -> Unit
) {
    val prop by viewModel.selectedProperty.collectAsState()
    val favorites by viewModel.favoritesList.collectAsState()
    val aiState by viewModel.aiState.collectAsState()

    var activeAiTab by remember { mutableStateOf("NONE") } // "NONE", "VALUATION", "FRAUD_AUDIT"

    if (prop == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = GoldAmber)
        }
        return
    }

    val p = prop!!
    val isFav = favorites.any { it.propertyId == p.id }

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
                .padding(bottom = 80.dp)
        ) {
            // 1. COLLAPSIBLE PARALLAX HERO CONTAINER (Visual abstraction)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Brush.verticalGradient(listOf(SurfaceSlate, BgSlate)))
            ) {
                // Header custom painter overlay representing home blueprint
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(
                        brush = Brush.radialGradient(
                            listOf(GoldAmber.copy(alpha = 0.12f), Color.Transparent)
                        ),
                        size = size
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(96.dp)
                            .clip(CircleShape)
                            .background(BorderSlate),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Apartment,
                            contentDescription = null,
                            tint = GoldAmber,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Luxury Interior Catalog Image",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MediumSlate,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                // Close & Favorite floating action button row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onBack() },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BgSlate.copy(alpha = 0.8f))
                            .testTag("detail_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                    }

                    IconButton(
                        onClick = { viewModel.toggleFavorite(p.id) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(BgSlate.copy(alpha = 0.8f))
                            .testTag("detail_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Save",
                            tint = if (isFav) AlertRed else CreamWhite
                        )
                    }
                }
            }

            // 2. CORE INFORMATION CONTENT
            Column(modifier = Modifier.padding(20.dp)) {
                // Verified Status & Featured badge
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (p.isVerified) {
                        Surface(
                            color = SuccessGreen.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Verified, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Verified Owner", color = SuccessGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (p.isFeatured) {
                        Surface(
                            color = GoldAmber.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Featured Boost", color = GoldAmber, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Title and Address
                Text(
                    text = p.title,
                    color = CreamWhite,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 30.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = p.address, color = LightSlate, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Monthly Rent Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Monthly Rent", color = MediumSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("$${p.monthlyRent}", color = GoldAmber, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Deposit: $${p.deposit}", color = LightSlate, fontSize = 11.sp)
                        }

                        VerticalDivider(color = BorderSlate, modifier = Modifier.height(50.dp).padding(horizontal = 12.dp))

                        Column {
                            Text("BHK Size", color = MediumSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(p.bhkType, color = CreamWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            Text("Size: ${p.sizeSqFt} sq.ft", color = LightSlate, fontSize = 11.sp)
                        }

                        VerticalDivider(color = BorderSlate, modifier = Modifier.height(50.dp).padding(horizontal = 12.dp))

                        Column {
                            Text("Furnishing", color = MediumSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(p.furnishing, color = CreamWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text("Immediate move-in", color = SuccessGreen, fontSize = 10.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. AI UTILITIES BLOCK (Rent valuation and safety analysis)
                Text(
                    text = "Smart AI Toolkit",
                    color = CreamWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Valuation trigger
                    Button(
                        onClick = {
                            activeAiTab = "VALUATION"
                            viewModel.estimateAiRent(p.title, p.bhkType, p.furnishing, p.amenities, p.address)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeAiTab == "VALUATION") GoldAmber else BorderSlate
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("ai_estimate_rent_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Paid, 
                            contentDescription = null, 
                            tint = if (activeAiTab == "VALUATION") BgSlate else GoldAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Rent Appraisal", 
                            color = if (activeAiTab == "VALUATION") BgSlate else CreamWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Fraud Check Trigger
                    Button(
                        onClick = {
                            activeAiTab = "FRAUD_AUDIT"
                            viewModel.verifyListingFraud(p)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeAiTab == "FRAUD_AUDIT") GoldAmber else BorderSlate
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("ai_audit_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Shield, 
                            contentDescription = null, 
                            tint = if (activeAiTab == "FRAUD_AUDIT") BgSlate else GoldAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Safety Audit", 
                            color = if (activeAiTab == "FRAUD_AUDIT") BgSlate else CreamWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // DISPLAY DYNAMIC AI ACTION CONTAINER
                AnimatedVisibility(
                    visible = activeAiTab != "NONE",
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BgSlate),
                        border = BorderStroke(1.dp, GoldAmber),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Psychology, contentDescription = null, tint = GoldAmber)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (activeAiTab == "VALUATION") "Gemini Valuation Analysis" else "Gemini Fraud Security Scan",
                                        color = CreamWhite,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                IconButton(onClick = { activeAiTab = "NONE" }) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = MediumSlate, modifier = Modifier.size(16.dp))
                                }
                            }

                            Divider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))

                            if (aiState.requestLoading) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(color = GoldAmber, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Consulting Gemini market structures...", color = LightSlate, fontSize = 12.sp)
                                }
                            } else {
                                if (activeAiTab == "VALUATION") {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Estimated Rent Value", color = MediumSlate, fontSize = 11.sp)
                                                Text("$${aiState.estimatedRent} /mo", color = GoldAmber, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            Surface(
                                                color = SuccessGreen.copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    "Confidence: 94%",
                                                    color = SuccessGreen,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = aiState.estimateJustification,
                                            color = LightSlate,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )

                                        Spacer(modifier = Modifier.height(12.dp))

                                        // Range high and low indicators
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Market range Low: $${aiState.estimatedLow}", color = MediumSlate, fontSize = 10.sp)
                                            Text("Market range High: $${aiState.estimatedHigh}", color = MediumSlate, fontSize = 10.sp)
                                        }
                                    }
                                } else {
                                    Column {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("Landlord Safety Index", color = MediumSlate, fontSize = 11.sp)
                                                Text("${aiState.safetyScore} / 100", color = if (aiState.isFraudSuspicionLow) SuccessGreen else AlertRed, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                                            }
                                            Surface(
                                                color = if (aiState.isFraudSuspicionLow) SuccessGreen.copy(alpha = 0.15f) else AlertRed.copy(alpha = 0.15f),
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = if (aiState.isFraudSuspicionLow) "SAFE LISTING" else "SUSPICIOUS FLAG",
                                                    color = if (aiState.isFraudSuspicionLow) SuccessGreen else AlertRed,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))

                                        Text(
                                            text = aiState.safetyReport,
                                            color = LightSlate,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Description
                Text(
                    text = "Property Description",
                    color = CreamWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = p.description,
                    color = LightSlate,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Amenities Flow Layout
                Text(
                    text = "Premium Amenities",
                    color = CreamWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    p.amenities.split(",").forEach { amenity ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SurfaceSlate)
                                .border(1.dp, BorderSlate, RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = when {
                                        amenity.contains("Wifi", ignoreCase = true) -> Icons.Default.Wifi
                                        amenity.contains("Gym", ignoreCase = true) -> Icons.Default.FitnessCenter
                                        amenity.contains("Pool", ignoreCase = true) -> Icons.Default.Pool
                                        amenity.contains("Parking", ignoreCase = true) -> Icons.Default.LocalParking
                                        amenity.contains("Security", ignoreCase = true) -> Icons.Default.Security
                                        else -> Icons.Default.CheckCircle
                                    },
                                    contentDescription = null,
                                    tint = GoldAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = amenity.trim(), color = LightSlate, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Geographic / Connectivity Stats Panel
                Text(
                    text = "Geographical Connectivity",
                    color = CreamWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DirectionsSubway, contentDescription = null, tint = AccentBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Nearest Metro Transit", color = MediumSlate, fontSize = 10.sp)
                                Text(p.nearbyMetro, color = CreamWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Divider(color = BorderSlate)

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.School, contentDescription = null, tint = LightGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("Nearest College Perimeter", color = MediumSlate, fontSize = 10.sp)
                                Text(p.nearbyCollege, color = CreamWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // Landlord contact card block
                Text("Your Regional Host", color = MediumSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Landlord picture mock
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.radialGradient(listOf(GoldAmber, DarkGold))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(p.hostName.first().toString(), color = BgSlate, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.hostName, color = CreamWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("Fast response score: 4.9/5", color = LightGold, fontSize = 11.sp)
                        }

                        // Message Owner direct FAB trigger
                        IconButton(
                            onClick = { onNavigateToChat(p) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(BorderSlate)
                                .testTag("detail_chat_now_button")
                        ) {
                            Icon(Icons.Default.Chat, contentDescription = "Chat", tint = GoldAmber)
                        }
                    }
                }
            }
        }

        // 4. FLOATING BOTTOM BOOKING & CONTACT BAR
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .shadow(16.dp),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Monthly Rate", color = MediumSlate, fontSize = 10.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$${p.monthlyRent}", color = GoldAmber, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                        Text("/mo", color = MediumSlate, fontSize = 12.sp)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            // Mock Phone Call Action Dialog logic
                        },
                        border = BorderStroke(1.dp, GoldAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Call Owner", tint = GoldAmber)
                    }

                    Button(
                        onClick = { onNavigateToChat(p) },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAmber),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("detail_inquire_primary_button")
                    ) {
                        Text("Instant Inquiry", color = BgSlate, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
