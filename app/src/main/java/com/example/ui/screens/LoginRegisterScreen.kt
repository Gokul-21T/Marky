package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun LoginRegisterScreen(
    onLoginSuccess: (name: String, email: String, role: String) -> Unit
) {
    var isSignUp by remember { mutableStateOf(false) }
    var useOtpMode by remember { mutableStateOf(false) }
    
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var otpCode by remember { mutableStateOf("") }
    var isOtpSent by remember { mutableStateOf(false) }

    var selectedRole by remember { mutableStateOf("Renter") } // "Renter", "Owner", "Admin"
    var showRoleInfo by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgSlate)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GoldAmber),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Home, contentDescription = null, tint = BgSlate, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "RentMap",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = CreamWhite,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isSignUp) "Create your marketplace account" else "Find your visual rental match",
                style = MaterialTheme.typography.bodyMedium.copy(color = LightGold),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ROLE SELECTOR CARDS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Renter", "Owner", "Admin").forEach { role ->
                    val isSelected = selectedRole == role
                    val borderB = if (isSelected) GoldAmber else BorderSlate
                    val bg = if (isSelected) BorderSlate else SurfaceSlate
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(bg)
                            .clickable { selectedRole = role }
                            .padding(vertical = 12.dp, horizontal = 4.dp)
                            .testTag("role_${role.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = when (role) {
                                    "Renter" -> Icons.Default.Search
                                    "Owner" -> Icons.Default.AddBusiness
                                    else -> Icons.Default.AdminPanelSettings
                                },
                                contentDescription = null,
                                tint = if (isSelected) GoldAmber else MediumSlate,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = role,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = if (isSelected) CreamWhite else LightSlate,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SIGN IN/UP CARDS CONTAINER
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceSlate),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    if (useOtpMode) {
                        // Phone OTP flow
                        Text(
                            text = "OTP Phone Log In",
                            style = MaterialTheme.typography.titleMedium.copy(color = CreamWhite, fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Phone Number", color = MediumSlate) },
                            placeholder = { Text("+1 (555) 012-3456") },
                            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = GoldAmber) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAmber,
                                unfocusedBorderColor = BorderSlate,
                                focusedTextColor = CreamWhite,
                                unfocusedTextColor = LightSlate
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("phone_input")
                        )

                        if (isOtpSent) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { otpCode = it },
                                label = { Text("6-Digit OTP Code", color = MediumSlate) },
                                placeholder = { Text("123456") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldAmber,
                                    unfocusedBorderColor = BorderSlate,
                                    focusedTextColor = CreamWhite
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("otp_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (!isOtpSent) {
                                    isOtpSent = true
                                } else {
                                    onLoginSuccess(
                                        if (name.isEmpty()) "Verified Guest" else name, 
                                        "otp-user@rentmap.com", 
                                        selectedRole
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAmber),
                            modifier = Modifier.fillMaxWidth().testTag("otp_submit_button")
                        ) {
                            Text(
                                text = if (!isOtpSent) "Send Verification Code" else "Confirm Verification",
                                color = BgSlate,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        // Standard Email Login/SignUp flow
                        if (isSignUp) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Full Name", color = MediumSlate) },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = GoldAmber) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldAmber, focusedTextColor = CreamWhite, unfocusedTextColor = LightSlate, unfocusedBorderColor = BorderSlate
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("name_input")
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address", color = MediumSlate) },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = GoldAmber) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAmber, focusedTextColor = CreamWhite, unfocusedTextColor = LightSlate, unfocusedBorderColor = BorderSlate
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("email_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password", color = MediumSlate) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = GoldAmber) },
                            visualTransformation = PasswordVisualTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAmber, focusedTextColor = CreamWhite, unfocusedTextColor = LightSlate, unfocusedBorderColor = BorderSlate
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("password_input")
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                val displayName = if (name.isBlank()) "Gokul Krishna" else name
                                val displayEmail = if (email.isBlank()) "guest@rentmap.com" else email
                                onLoginSuccess(displayName, displayEmail, selectedRole)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldAmber),
                            modifier = Modifier.fillMaxWidth().testTag("login_submit_button")
                        ) {
                            Text(
                                text = if (isSignUp) "Register Instant Listing Access" else "Sign In Visually",
                                color = BgSlate,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // GOOGLE SIGN IN MOCK & OTP TOGGLE
            if (!useOtpMode) {
                OutlinedButton(
                    onClick = { onLoginSuccess("Google User", "google-user@gmail.com", selectedRole) },
                    border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp, brush = Brush.linearGradient(listOf(GoldAmber, DarkGold))),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CreamWhite),
                    modifier = Modifier.fillMaxWidth().testTag("google_login_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Shield, contentDescription = null, tint = GoldAmber, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Continue with Google Auth", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            // Text triggers
            Text(
                text = if (useOtpMode) "Use Standard Email Access" else "Or Log In via OTP Mobile Call",
                color = AccentBlue,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .clickable { useOtpMode = !useOtpMode; isOtpSent = false }
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (isSignUp) "Already have an account? " else "Need a visual portal? ",
                    color = LightSlate,
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = if (isSignUp) "Sign In" else "Sign Up",
                    color = LightGold,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.clickable { isSignUp = !isSignUp }.testTag("toggle_signup_signin")
                )
            }
        }
    }
}
