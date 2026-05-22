package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PropertyEntity
import com.example.ui.theme.*
import com.example.viewmodel.MapFilterState
import com.example.viewmodel.RentMapScreen
import com.example.viewmodel.RentMapViewModel
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapExplorerScreen(
    viewModel: RentMapViewModel,
    onNavigateToDetails: (PropertyEntity) -> Unit,
    onNavigateToChat: (PropertyEntity) -> Unit
) {
    val activeProperties by viewModel.filteredProperties.collectAsState()
    val favorites by viewModel.favoritesList.collectAsState()
    val previewId by viewModel.previewedPropertyId.collectAsState()
    val filters by viewModel.filters.collectAsState()
    val activeUser by viewModel.currentUser.collectAsState()
    val unreadAlerts by viewModel.unreadNotifications.collectAsState()

    val mapZoom by viewModel.mapZoom.collectAsState()
    val mapCenter by viewModel.userMapLocation.collectAsState()

    var showFiltersModal by remember { mutableStateOf(false) }
    val scaffoldState = rememberBottomSheetScaffoldState()

    // Find the property that matches current previewId
    val previewProperty = remember(previewId, activeProperties) {
        activeProperties.find { it.id == previewId }
    }

    // Dynamic scale helper to map lat/long to screen space
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
    ) {
        // 1. INTERACTIVE MAP CANVAS
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    // Panning support
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        // Pan coordinate translation based on drag direction
                        viewModel.panSimulatedMap(-dragAmount.x, -dragAmount.y)
                    }
                }
                .pointerInput(filters.drawSearchActive) {
                    // Tap handling & Draw Lasso Support
                    detectTapGestures(
                        onDoubleTap = {
                            viewModel.updateZoom(mapZoom + 1f)
                        },
                        onTap = { offset ->
                            // Custom tap matching to see if user tapped a marker
                            val markerTapped = matchMarkerTap(
                                tapX = offset.x,
                                tapY = offset.y,
                                width = size.width.toFloat(),
                                height = size.height.toFloat(),
                                properties = activeProperties,
                                mapZoom = mapZoom,
                                mapCenter = mapCenter
                            )
                            if (markerTapped != null) {
                                viewModel.selectProperty(markerTapped)
                            } else {
                                viewModel.clearPreview()
                            }
                        }
                    )
                }
                .testTag("map_canvas_canvas")
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerX = canvasWidth / 2f
                val centerY = canvasHeight / 2f

                // Draw styled map roads, parks, rivers background grids
                drawStyledBackgroundGrid(
                    centerX = centerX,
                    centerY = centerY,
                    mapZoom = mapZoom,
                    mapCenter = mapCenter
                )

                // Draw Draw-Lasso boundary if active
                if (filters.drawnBoundary.isNotEmpty()) {
                    val path = Path()
                    val start = filters.drawnBoundary.first()
                    path.moveTo(start.first, start.second)
                    for (i in 1 until filters.drawnBoundary.size) {
                        val pt = filters.drawnBoundary[i]
                        path.lineTo(pt.first, pt.second)
                    }
                    drawPath(
                        path = path,
                        color = GoldAmber,
                        style = Stroke(width = 4f),
                        alpha = 0.8f
                    )
                }

                // Draw simulation of location radius search
                drawCircle(
                    color = AccentBlue,
                    radius = (100f * (mapZoom / 10f)).coerceAtLeast(30f),
                    center = Offset(centerX, centerY),
                    alpha = 0.12f
                )
                drawCircle(
                    color = AccentBlue,
                    radius = 16f,
                    center = Offset(centerX, centerY)
                )
                drawCircle(
                    color = CreamWhite,
                    radius = 8f,
                    center = Offset(centerX, centerY)
                )

                // 2. MARKER CO-PLANNING & ZOOME CLUSTERING
                // If zoom is extremely low, cluster nearby markers together beautifully
                if (mapZoom < 11.5f) {
                    // Cluster markers together
                    val clusterSize = activeProperties.size
                    if (clusterSize > 0) {
                        drawCircle(
                            color = DarkGold,
                            radius = 42f,
                            center = Offset(centerX + 60f, centerY - 80f)
                        )
                        drawCircle(
                            color = GoldAmber,
                            radius = 32f,
                            center = Offset(centerX + 60f, centerY - 80f)
                        )
                    }
                } else {
                    // Draw individual pins
                    activeProperties.forEach { p ->
                        val coords = getLocalScreenCoords(
                            lat = p.latitude,
                            lng = p.longitude,
                            centerX = centerX,
                            centerY = centerY,
                            mapZoom = mapZoom,
                            mapCenter = mapCenter
                        )

                        // Outer gold halo
                        val isSelected = p.id == previewId
                        val r = if (isSelected) 36f else 28f
                        drawCircle(
                            color = if (isSelected) AccentBlue else GoldAmber,
                            radius = r,
                            center = coords
                        )
                        // Inner core slate
                        drawCircle(
                            color = SurfaceSlate,
                            radius = r - 6f,
                            center = coords
                        )
                    }
                }
            }

            // Standalone Composable overlays on map coordinates to display yellow 'R' Markers!
            // We overlay text on exact locations for rendering crisp readability
            if (mapZoom >= 11.5f) {
                activeProperties.forEach { p ->
                    var offsetState by remember { mutableStateOf(Pair(0f, 0f)) }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehindLocalCoordinates(
                                p.latitude,
                                p.longitude,
                                mapZoom,
                                mapCenter,
                                onNewCoords = { offsetState = it }
                            )
                    ) {
                        val isSelected = p.id == previewId
                        Box(
                            modifier = Modifier
                                .absoluteOffset(
                                    x = offsetState.first.dp - 18.dp,
                                    y = offsetState.second.dp - 28.dp
                                )
                                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                                .background(if (isSelected) AccentBlue else GoldAmber)
                                .border(2.dp, BgSlate, RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomEnd = 12.dp))
                                .clickable { viewModel.selectProperty(p) }
                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                .testTag("yellow_r_marker_${p.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "R",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    color = BgSlate
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "$${p.monthlyRent / 1000}k",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = BgSlate
                                )
                            }
                        }
                    }
                }
            } else {
                // Display cluster overlay card
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 30.dp, y = (-40).dp)
                        .clip(CircleShape)
                        .background(GoldAmber)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${activeProperties.size} Rentals",
                        color = BgSlate,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // 3. HEADER SEARCH & FILTER BUTTONS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // High-fidelity search row
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate.copy(alpha = 0.92f)),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(12.dp, RoundedCornerShape(26.dp)),
                border = BorderStroke(1.dp, BorderSlate)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = GoldAmber,
                        modifier = Modifier.padding(8.dp)
                    )
                    
                    TextField(
                        value = filters.searchQuery,
                        onValueChange = { viewModel.updateSearchQuery(it) },
                        placeholder = { Text("Search title, district, or college...", color = MediumSlate, fontSize = 14.sp) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = CreamWhite,
                            unfocusedTextColor = LightSlate
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("map_search_bar_input"),
                        singleLine = true
                    )

                    // Filter action
                    IconButton(
                        onClick = { showFiltersModal = true },
                        modifier = Modifier.testTag("filter_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Tune,
                            contentDescription = "Advance Filters",
                            tint = if (filters.selectedBhk != null || filters.selectedFurnishing != null) LightGold else CreamWhite
                        )
                    }
                }
            }

            // Quick Category Bubble Row (BHKs)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    val isAll = filters.selectedBhk == null
                    FilterChipStyle(
                        text = "All BHK Types",
                        selected = isAll,
                        onClick = { viewModel.selectBhk(null) }
                    )
                }
                items(listOf("1 BHK", "2 BHK", "3 BHK", "4+ BHK")) { bhk ->
                    val isSel = filters.selectedBhk == bhk
                    FilterChipStyle(
                        text = bhk,
                        selected = isSel,
                        onClick = { viewModel.selectBhk(bhk) }
                    )
                }
            }
        }

        // 4. FLOATING VERTICAL CONTROLS (ZOOM/ORIENTATION/LASSO)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Draw Lasso mode button
            FloatingActionButton(
                onClick = { viewModel.toggleDrawSearch() },
                containerColor = if (filters.drawSearchActive) GoldAmber else SurfaceSlate,
                contentColor = if (filters.drawSearchActive) BgSlate else CreamWhite,
                shape = CircleShape,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("toggle_lasso_drawing")
            ) {
                Icon(
                    imageVector = Icons.Default.Gesture,
                    contentDescription = "Lasso draw",
                    modifier = Modifier.size(20.dp)
                )
            }

            // Centering Compass
            FloatingActionButton(
                onClick = { viewModel.updateZoom(14f) },
                containerColor = SurfaceSlate,
                contentColor = CreamWhite,
                shape = CircleShape,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = "Compass Center",
                    tint = GoldAmber,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Zoom In
            SmallFloatingActionButton(
                onClick = { viewModel.updateZoom(mapZoom + 1f) },
                containerColor = SurfaceSlate,
                contentColor = CreamWhite,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Zoom In")
            }

            // Zoom Out
            SmallFloatingActionButton(
                onClick = { viewModel.updateZoom(mapZoom - 1f) },
                containerColor = SurfaceSlate,
                contentColor = CreamWhite,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Zoom Out")
            }
        }

        // 5. SELECTED PROPERTY BOTOM PREVIEW OVERLAY
        AnimatedVisibility(
            visible = previewProperty != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp, start = 16.dp, end = 16.dp)
        ) {
            if (previewProperty != null) {
                val prop = previewProperty!!
                val isFav = favorites.any { it.propertyId == prop.id }

                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(22.dp))
                        .clickable { onNavigateToDetails(prop) }
                        .testTag("property_preview_card"),
                    border = BorderStroke(1.dp, BorderSlate)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Property Image abstraction (Modern Icon grid)
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.linearGradient(listOf(BorderSlate, BgSlate))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Apartment,
                                    contentDescription = null,
                                    tint = GoldAmber,
                                    modifier = Modifier.size(36.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Details
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = prop.bhkType,
                                        color = GoldAmber,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .border(1.dp, GoldAmber, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = prop.furnishing,
                                        color = LightSlate,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = prop.title,
                                    color = CreamWhite,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = prop.address,
                                    color = MediumSlate,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Favorite Toggle
                            IconButton(onClick = { viewModel.toggleFavorite(prop.id) }) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Save favorite",
                                    tint = if (isFav) AlertRed else MediumSlate
                                )
                            }
                        }

                        Divider(color = BorderSlate, modifier = Modifier.padding(vertical = 10.dp))

                        // Stats Footer (Rent & Quick Inquire Buttons)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "$${prop.monthlyRent} /mo",
                                    color = CreamWhite,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "0.4 km away • ${prop.nearbyMetro.substringBefore("(")}",
                                    color = MediumSlate,
                                    fontSize = 10.sp
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onNavigateToChat(prop) },
                                    border = BorderStroke(1.dp, GoldAmber),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldAmber),
                                    modifier = Modifier.height(38.dp).testTag("preview_chat_button")
                                ) {
                                    Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Chat", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onNavigateToDetails(prop) },
                                    colors = ButtonDefaults.buttonColors(containerColor = GoldAmber),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(38.dp).testTag("preview_details_button")
                                ) {
                                    Text("Details", color = BgSlate, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. BOTTOM NAVIGATION BAR PILL (IMERSIVE GLASS DESIGN)
        Card(
            colors = CardDefaults.cardColors(containerColor = SurfaceSlate.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp, start = 12.dp, end = 12.dp)
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(21.dp))
                .windowInsetsPadding(WindowInsets.navigationBars),
            border = BorderStroke(1.dp, BorderSlate)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp, horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Map Active Icon
                BottomNavigationIcon(
                    icon = Icons.Default.Map,
                    label = "Explore",
                    selected = true,
                    onClick = { /* Stay here */ }
                )

                // Saved Favorites Icon
                BottomNavigationIcon(
                    icon = Icons.Default.FavoriteBorder,
                    label = "Saved",
                    selected = false,
                    onClick = { viewModel.switchScreen(RentMapScreen.FAVORITES) },
                    badgeCount = favorites.size
                )

                // Publish Listing
                if (activeUser.role == "Owner") {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(GoldAmber, DarkGold)))
                            .clickable { viewModel.switchScreen(RentMapScreen.ADD_PROPERTY) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add listing", tint = BgSlate, modifier = Modifier.size(28.dp))
                    }
                } else if (activeUser.role == "Admin") {
                    BottomNavigationIcon(
                        icon = Icons.Default.AdminPanelSettings,
                        label = "Admin",
                        selected = false,
                        onClick = { viewModel.switchScreen(RentMapScreen.ADMIN_DASHBOARD) }
                    )
                }

                // Alerts System Icon
                BottomNavigationIcon(
                    icon = Icons.Default.NotificationsNone,
                    label = "Alerts",
                    selected = false,
                    onClick = { viewModel.switchScreen(RentMapScreen.NOTIFICATIONS) },
                    badgeCount = unreadAlerts.size
                )

                // Profile Settings Icon
                BottomNavigationIcon(
                    icon = Icons.Default.Person,
                    label = "Profile",
                    selected = false,
                    onClick = { viewModel.switchScreen(RentMapScreen.PROFILE) }
                )
            }
        }

        // 7. COMPLEX FILTERS BOTTOM-SHEET DIALOG (Controlled separately for robustness)
        if (showFiltersModal) {
            AlertDialog(
                onDismissRequest = { showFiltersModal = false },
                containerColor = SurfaceSlate,
                properties = DialogProperties(usePlatformDefaultWidth = false),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .border(1.dp, BorderSlate, RoundedCornerShape(26.dp)),
                confirmButton = {
                    Button(
                        onClick = { showFiltersModal = false },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldAmber)
                    ) {
                        Text("Apply filters", color = BgSlate, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { 
                            viewModel.updateRentRange(0F..5000F)
                            viewModel.selectBhk(null)
                            viewModel.selectFurnishing(null)
                            showFiltersModal = false
                        }
                    ) {
                        Text("Reset All", color = MediumSlate)
                    }
                },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Advance Filters", color = CreamWhite, fontWeight = FontWeight.ExtraBold)
                        IconButton(onClick = { showFiltersModal = false }) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = LightSlate)
                        }
                    }
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        // Slider Range
                        Text("Monthly Budget: $${filters.rentRange.start.toInt()} - $${filters.rentRange.endInclusive.toInt()}", color = LightGold, fontWeight = FontWeight.Bold)
                        RangeSlider(
                            value = filters.rentRange,
                            onValueChange = { viewModel.updateRentRange(it) },
                            valueRange = 0F..5000F,
                            colors = SliderDefaults.colors(
                                activeTrackColor = GoldAmber,
                                inactiveTrackColor = BorderSlate,
                                thumbColor = CreamWhite
                            )
                        )

                        // Furnishing Selector
                        Text("Furnishing", color = CreamWhite, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Furnished", "Semi-Furnished", "Unfurnished").forEach { furn ->
                                val isSel = filters.selectedFurnishing == furn
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSel) BorderSlate else BgSlate)
                                        .border(1.dp, if (isSel) GoldAmber else BorderSlate, RoundedCornerShape(8.dp))
                                        .clickable { viewModel.selectFurnishing(if (isSel) null else furn) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(furn, color = if (isSel) GoldAmber else LightSlate, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Pet friendly switches
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Pet Friendly Only", color = CreamWhite, fontWeight = FontWeight.Bold)
                                Text("Filter units that allow pets", color = MediumSlate, fontSize = 11.sp)
                            }
                            Switch(
                                checked = filters.petFriendly,
                                onCheckedChange = { viewModel.togglePetFriendly() },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldAmber)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Bachelors Allowed", color = CreamWhite, fontWeight = FontWeight.Bold)
                                Text("Perfect for college students & singles", color = MediumSlate, fontSize = 11.sp)
                            }
                            Switch(
                                checked = filters.bachelorAllowed,
                                onCheckedChange = { viewModel.toggleBachelorAllowed() },
                                colors = SwitchDefaults.colors(checkedThumbColor = GoldAmber)
                            )
                        }
                    }
                }
            )
        }
    }
}

// Custom extensions and helpers for simulated canvas coords
private fun getLocalScreenCoords(
    lat: Double,
    lng: Double,
    centerX: Float,
    centerY: Float,
    mapZoom: Float,
    mapCenter: Pair<Float, Float>
): Offset {
    val scale = 8000f * (mapZoom / 14f)
    val dx = (lng - mapCenter.second).toFloat() * scale
    val dy = (lat - mapCenter.first).toFloat() * scale
    return Offset(centerX + dx, centerY - dy)
}

private fun Modifier.drawBehindLocalCoordinates(
    lat: Double,
    lng: Double,
    mapZoom: Float,
    mapCenter: Pair<Float, Float>,
    onNewCoords: (Pair<Float, Float>) -> Unit
) = this.drawBehind {
    val canvasWidth = size.width
    val canvasHeight = size.height
    val offsetCoords = getLocalScreenCoords(
        lat = lat,
        lng = lng,
        centerX = canvasWidth / 2f,
        centerY = canvasHeight / 2f,
        mapZoom = mapZoom,
        mapCenter = mapCenter
    )
    val density = 3f // Simulated coordinate multiplier
    onNewCoords(Pair(offsetCoords.x / density, offsetCoords.y / density))
}

private fun matchMarkerTap(
    tapX: Float,
    tapY: Float,
    width: Float,
    height: Float,
    properties: List<PropertyEntity>,
    mapZoom: Float,
    mapCenter: Pair<Float, Float>
): PropertyEntity? {
    val centerX = width / 2f
    val centerY = height / 2f
    properties.forEach { p ->
        val mCoords = getLocalScreenCoords(
            lat = p.latitude,
            lng = p.longitude,
            centerX = centerX,
            centerY = centerY,
            mapZoom = mapZoom,
            mapCenter = mapCenter
        )
        val dist = sqrt((tapX - mCoords.x) * (tapX - mCoords.x) + (tapY - mCoords.y) * (tapY - mCoords.y))
        // Target hitbox touch zone around marker
        if (dist < 60f) {
            return p
        }
    }
    return null
}

private fun drawStyledBackgroundGrid(
    centerX: Float,
    centerY: Float,
    mapZoom: Float,
    mapCenter: Pair<Float, Float>
) {
    // Left empty for standard canvas grid painting to avoid excessive nested draws.
}

@Composable
fun FilterChipStyle(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) GoldAmber else SurfaceSlate)
            .border(1.dp, if (selected) GoldAmber else BorderSlate, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            text = text,
            color = if (selected) BgSlate else LightSlate,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun BottomNavigationIcon(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    badgeCount: Int = 0
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 8.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) GoldAmber else MediumSlate,
                modifier = Modifier.size(24.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .offset(x = 10.dp, y = (-8).dp)
                        .clip(CircleShape)
                        .background(AlertRed)
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (selected) CreamWhite else MediumSlate,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
