package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import com.example.viewmodel.RentMapScreen
import com.example.viewmodel.RentMapViewModel

// ==========================================
// 1. FAVORITES SAVED SCREEN
// ==========================================

@Composable
fun FavoritesScreen(
    viewModel: RentMapViewModel,
    onNavigateToDetails: (PropertyEntity) -> Unit,
    onBack: () -> Unit
) {
    val allProperties by viewModel.allProperties.collectAsState()
    val favorites by viewModel.favoritesList.collectAsState()

    val favProperties = remember(favorites, allProperties) {
        allProperties.filter { p -> favorites.any { f -> f.propertyId == p.id } }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("fav_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Saved Visual Matches",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CreamWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            if (favProperties.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(BorderSlate),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(42.dp))
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "No saved properties yet",
                            color = CreamWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Browse the interactive Map, tap on yellow 'R' markers, and press the heart icon to save listings.",
                            color = MediumSlate,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(favProperties) { p ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, BorderSlate),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToDetails(p) }
                                .testTag("fav_property_card_${p.id}")
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(BgSlate),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Apartment, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(32.dp))
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = p.bhkType, color = GoldAmber, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = p.title,
                                        color = CreamWhite,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = p.address,
                                        color = MediumSlate,
                                        fontSize = 11.sp,
                                        maxLines = 1
                                    )
                                }

                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "$${p.monthlyRent}",
                                        color = CreamWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp
                                    )
                                    IconButton(onClick = { viewModel.toggleFavorite(p.id) }) {
                                        Icon(Icons.Default.Favorite, contentDescription = "Unfavorite", tint = AlertRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 2. SYSTEM ALERTS / NOTIFICATIONS SCREEN
// ==========================================

@Composable
fun NotificationsScreen(
    viewModel: RentMapViewModel,
    onBack: () -> Unit
) {
    val alerts by viewModel.unreadNotifications.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "System Alerts",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = CreamWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }

                if (alerts.isNotEmpty()) {
                    Text(
                        text = "Clear All",
                        color = GoldAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .clickable { viewModel.deleteNotificationLogs() }
                            .padding(8.dp)
                    )
                }
            }

            if (alerts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.NotificationsOff, contentDescription = null, tint = BorderSlate, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No active system alerts", color = MediumSlate, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(alerts) { alert ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when (alert.type) {
                                                "Chat" -> AccentBlue.copy(alpha = 0.15f)
                                                "Favorite" -> AlertRed.copy(alpha = 0.15f)
                                                else -> GoldAmber.copy(alpha = 0.15f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (alert.type) {
                                            "Chat" -> Icons.Default.ChatBubbleOutline
                                            "Favorite" -> Icons.Default.FavoriteBorder
                                            else -> Icons.Default.Info
                                        },
                                        contentDescription = null,
                                        tint = when (alert.type) {
                                            "Chat" -> AccentBlue
                                            "Favorite" -> AlertRed
                                            else -> GoldAmber
                                        },
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = alert.title, color = CreamWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(text = alert.message, color = LightSlate, fontSize = 12.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. USER PROFILE SETINGS SCREEN
// ==========================================

@Composable
fun ProfileScreen(
    viewModel: RentMapViewModel,
    onBack: () -> Unit
) {
    val activeUser by viewModel.currentUser.collectAsState()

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("profile_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Lobby Portal",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CreamWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Large Avatar
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Brush.radialGradient(listOf(GoldAmber, DarkGold))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(activeUser.name.first().toString(), color = BgSlate, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(text = activeUser.name, color = CreamWhite, fontWeight = FontWeight.Bold, fontSize = 22.sp)
                Text(text = activeUser.email, color = MediumSlate, fontSize = 13.sp)

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = BorderSlate,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = "Active Role: ${activeUser.role.uppercase()}",
                        color = LightGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                // INTERACTIVE ROLE SWITCHER
                Text(
                    text = "Pivot Account Privilege Matrix",
                    color = CreamWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                
                Spacer(modifier = Modifier.height(10.dp))

                listOf("Renter", "Owner", "Admin").forEach { role ->
                    val isSelected = activeUser.role == role
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) BorderSlate else SurfaceSlate
                        ),
                        border = BorderStroke(1.dp, if (isSelected) GoldAmber else Color.Transparent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.changeUserRole(role) }
                            .testTag("profile_role_${role.lowercase()}"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = when (role) {
                                    "Renter" -> Icons.Default.Search
                                    "Owner" -> Icons.Default.AddBusiness
                                    else -> Icons.Default.AdminPanelSettings
                                },
                                contentDescription = null,
                                tint = if (isSelected) GoldAmber else MediumSlate,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (role) {
                                        "Renter" -> "Discover Nearby Homes (Renter)"
                                        "Owner" -> "List / Manage Properties (Landlord)"
                                        else -> "Monitor Safe Platform (Administrator)"
                                    },
                                    color = CreamWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = when (role) {
                                        "Renter" -> "Explore yellow pins on mapping grids."
                                        "Owner" -> "Pin new properties manually and auto-detect address."
                                        else -> "Review security diagnostics and ban/unban listings."
                                    },
                                    color = MediumSlate,
                                    fontSize = 11.sp
                                )
                            }
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = GoldAmber)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))

                // About details
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("RentMap App Version: 3.1.0", color = LightSlate, fontSize = 12.sp)
                        }
                        Text("Curated by Google AI Studio under high-fidelity client specification guidelines. Built on Android SDK, Room and Kotlin Compose.", color = MediumSlate, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. ADMIN DASHBOARD MODERATION SCREEN
// ==========================================

@Composable
fun AdminDashboardScreen(
    viewModel: RentMapViewModel,
    onBack: () -> Unit
) {
    val allProperties by viewModel.allPropertiesAdmin.collectAsState()
    var selectedTab by remember { mutableStateOf("LISTINGS") } // "LISTINGS", "ANALYTICS"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CreamWhite)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Control Diagnostics Menu",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CreamWhite,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }

            // Tab Selector Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                listOf("LISTINGS", "ANALYTICS").forEach { tab ->
                    val isActive = selectedTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isActive) BorderSlate else SurfaceSlate)
                            .clickable { selectedTab = tab }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tab == "LISTINGS") "Verify Listings" else "Glow Analytics",
                            color = if (isActive) GoldAmber else LightSlate,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (selectedTab == "ANALYTICS") {
                // Interactive Canvas Charting
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("User Matrix Growth Indices", color = CreamWhite, fontWeight = FontWeight.Bold)

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Weekly Signups Rate Tracker", color = MediumSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(10.dp))

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                // Draw bar graphs represented by simple math curves
                                val spacing = size.width / 6f
                                val h = size.height
                                drawLine(color = BorderSlate, start = Offset(0f, h), end = Offset(size.width, h), strokeWidth = 3f)

                                val levels = listOf(0.4f, 0.6f, 0.5f, 0.8f, 0.7f, 0.9f)
                                for (i in levels.indices) {
                                    val x = (i * spacing) + 20f
                                    val barH = levels[i] * h * 0.8f
                                    drawRect(
                                        color = GoldAmber,
                                        size = Size(24f, barH),
                                        topLeft = Offset(x, h - barH)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Real Estate Market Safety Factors", color = LightGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("• Automated Gemini safe-rate checking: Active", color = CreamWhite, fontSize = 12.sp)
                            Text("• Verification rate threshold: 92% accurate", color = CreamWhite, fontSize = 12.sp)
                            Text("• Flagged duplicate listings this quarter: 8 listings", color = CreamWhite, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                // Verify Listings list
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 90.dp)
                ) {
                    items(allProperties) { p ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, if (p.isFraudFlagged) AlertRed else BorderSlate)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = p.title, color = CreamWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(text = p.address, color = MediumSlate, fontSize = 11.sp)
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Surface(
                                        color = if (p.isFraudFlagged) AlertRed.copy(alpha = 0.15f) else SuccessGreen.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = if (p.isFraudFlagged) "SUSPICIOUS FLAG" else "PUBLIC LIVE",
                                            color = if (p.isFraudFlagged) AlertRed else SuccessGreen,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Divider(color = BorderSlate, modifier = Modifier.padding(vertical = 12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Index ID: #${p.id} • $${p.monthlyRent}/mo", color = LightGold, fontSize = 11.sp, fontWeight = FontWeight.Bold)

                                    if (p.isFraudFlagged) {
                                        Button(
                                            onClick = { viewModel.unbanListing(p.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(34.dp).testTag("restore_button_${p.id}")
                                        ) {
                                            Text("Restore Live", color = BgSlate, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    } else {
                                        Button(
                                            onClick = { viewModel.banListing(p.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = AlertRed),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.height(34.dp).testTag("ban_button_${p.id}")
                                        ) {
                                            Text("Ban Listing", color = CreamWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
