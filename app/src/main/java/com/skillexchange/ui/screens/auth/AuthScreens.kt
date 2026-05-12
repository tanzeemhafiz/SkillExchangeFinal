package com.skillexchange.ui.screens.auth

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.skillexchange.ui.theme.Green50
import com.skillexchange.ui.theme.Green700
import com.skillexchange.ui.theme.Green900

// ── Phone Auth Screen ─────────────────────────────────────────────────────────

@Composable
fun PhoneAuthScreen(
    onOtpSent: (String, String) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state   by viewModel.state.collectAsState()
    val context = LocalContext.current
    var phone   by remember { mutableStateOf("+91") }

    LaunchedEffect(state) {
        if (state is AuthState.OtpSent) {
            onOtpSent(phone, (state as AuthState.OtpSent).verificationId)
        }
    }

    Box(Modifier.fillMaxSize().background(Color.White)) {

        // Green curved header
        Box(
            Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(
                    Green700,
                    RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp)
                )
        )

        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(60.dp))

            // App logo
            Box(
                Modifier.size(80.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text("🔄", fontSize = 38.sp)
            }

            Spacer(Modifier.height(14.dp))

            Text("Skill-Exchange", fontSize = 26.sp,
                fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text("Barter your skills · Build your community",
                fontSize = 13.sp, color = Color.White.copy(alpha = 0.82f),
                textAlign = TextAlign.Center)

            Spacer(Modifier.height(24.dp))

            // Feature pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FeaturePill("🛠 Skill Swap")
                FeaturePill("⭐ Trust Score")
                FeaturePill("💎 Earn Points")
            }

            Spacer(Modifier.height(36.dp))

            // Login card
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Welcome, Artisan!", fontSize = 18.sp,
                        fontWeight = FontWeight.Bold, color = Green900)
                    Spacer(Modifier.height(4.dp))
                    Text("Enter your mobile number to continue",
                        fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)

                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("Mobile number") },
                        placeholder = { Text("+91 XXXXXXXXXX") },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, null, tint = Green700,
                                modifier = Modifier.size(20.dp))
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green700,
                            focusedLabelColor = Green700,
                            cursorColor = Green700
                        )
                    )

                    if (state is AuthState.Error) {
                        Spacer(Modifier.height(8.dp))
                        Text((state as AuthState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp, textAlign = TextAlign.Center)
                    }

                    Spacer(Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.sendOtp(phone, context as Activity) },
                        enabled = phone.length >= 10 && state !is AuthState.Loading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green700,
                            disabledContainerColor = Green700.copy(alpha = 0.4f)
                        )
                    ) {
                        if (state is AuthState.Loading) {
                            CircularProgressIndicator(Modifier.size(20.dp),
                                color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Sending OTP...", color = Color.White,
                                fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Get OTP", color = Color.White,
                                fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null,
                                tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("We'll send a 6-digit OTP to verify your number",
                        fontSize = 11.sp, color = Color.Gray, textAlign = TextAlign.Center)
                }
            }

            Spacer(Modifier.height(24.dp))
            Text("🌾  Connecting rural artisans across India",
                fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun FeaturePill(text: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .border(1.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Medium)
    }
}

// ── OTP Verify Screen ─────────────────────────────────────────────────────────

@Composable
fun OtpVerifyScreen(
    phone: String,
    verificationId: String,
    onSuccess: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var code  by remember { mutableStateOf("") }

    LaunchedEffect(state) { if (state is AuthState.Success) onSuccess() }

    Box(Modifier.fillMaxSize().background(Color.White)) {

        // Green curved header
        Box(
            Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    Green700,
                    RoundedCornerShape(bottomStart = 48.dp, bottomEnd = 48.dp)
                )
        )

        Column(
            Modifier.fillMaxSize().padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(52.dp))

            Box(
                Modifier.size(72.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text("💬", fontSize = 32.sp)
            }

            Spacer(Modifier.height(12.dp))

            Text("Verify Your Number", fontSize = 22.sp,
                fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(4.dp))
            Text("OTP sent to $phone", fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.82f))

            Spacer(Modifier.height(36.dp))

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Enter 6-digit OTP", fontSize = 16.sp,
                        fontWeight = FontWeight.Bold, color = Green900)
                    Spacer(Modifier.height(4.dp))
                    Text("Check your SMS inbox", fontSize = 13.sp, color = Color.Gray)

                    Spacer(Modifier.height(24.dp))

                    OutlinedTextField(
                        value = code,
                        onValueChange = { if (it.length <= 6) code = it },
                        placeholder = {
                            Text("------", fontSize = 24.sp,
                                letterSpacing = 8.sp, modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center, color = Color.LightGray)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 26.sp, fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center, letterSpacing = 10.sp, color = Green900
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Green700,
                            cursorColor = Green700
                        )
                    )

                    // Progress dots
                    Spacer(Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(6) { i ->
                            Box(
                                Modifier.size(10.dp).clip(CircleShape)
                                    .background(if (i < code.length) Green700 else Green50)
                            )
                        }
                    }

                    if (state is AuthState.Error) {
                        Spacer(Modifier.height(8.dp))
                        Text((state as AuthState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp, textAlign = TextAlign.Center)
                    }

                    Spacer(Modifier.height(24.dp))

                    Button(
                        onClick = { viewModel.verifyOtp(verificationId, code) },
                        enabled = code.length == 6 && state !is AuthState.Loading,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Green700,
                            disabledContainerColor = Green700.copy(alpha = 0.4f)
                        )
                    ) {
                        if (state is AuthState.Loading) {
                            CircularProgressIndicator(Modifier.size(20.dp),
                                color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Verifying...", color = Color.White,
                                fontWeight = FontWeight.SemiBold)
                        } else {
                            Text("Verify & Enter App", color = Color.White,
                                fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    TextButton(onClick = {}) {
                        Text("Didn't get OTP? Resend", fontSize = 12.sp, color = Green700)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Firebase test hint card
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Green50)
            ) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Text("💡", fontSize = 14.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text("Testing? Use Firebase test numbers",
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Green900)
                        Text("Firebase Console → Authentication → Phone numbers for testing",
                            fontSize = 10.sp, color = Green700, lineHeight = 14.sp)
                    }
                }
            }
        }
    }
}
