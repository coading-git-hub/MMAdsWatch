package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.*
import com.example.viewmodel.MMAdsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Theme Custom Dark & Gold Palette
val LocalThemeIsDark = compositionLocalOf { true }

val DarkBg: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF0F0F11) else Color(0xFFF3F4F6)
val DarkCard: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF1B1B1F) else Color(0xFFFFFFFF)
val GoldPrimary: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFFFD700) else Color(0xFFC09000)
val GoldAccent: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFDFB000) else Color(0xFF9E7800)
val GoldLight: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFFFF4B8) else Color(0xFFFFF8D6)
val TextLight: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFE2E2E6) else Color(0xFF15151A)
val TextMuted: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF9E9EAF) else Color(0xFF5A5A66)
val BorderColor: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF2E2E35) else Color(0xFFE2E2E7)

@Composable
fun MMAdsWatchApp(viewModel: MMAdsViewModel) {
    val loggedInUser by viewModel.loggedInUser.collectAsStateWithLifecycle()
    val otpNotification by viewModel.otpEmailMessage.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.isDarkTheme.collectAsStateWithLifecycle()

    var showSplash by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(2500)
        showSplash = false
    }

    CompositionLocalProvider(LocalThemeIsDark provides isDarkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBg)
        ) {
            when {
                showSplash -> {
                    MMSplashScreen()
                }
                loggedInUser == null -> {
                    MMAuthScreen(viewModel = viewModel)
                }
                loggedInUser?.activePlanId == -99 -> {
                    MMAdminDashboard(viewModel = viewModel)
                }
                else -> {
                    MMUserDashboard(viewModel = viewModel, user = loggedInUser!!)
                }
            }

            // --- Simulated Email Pin Notification Popup ---
            AnimatedVisibility(
                visible = otpNotification != null,
                enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                otpNotification?.let { msg ->
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 40.dp)
                            .fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                        border = BorderStroke(1.5.dp, GoldPrimary)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "🔔 Secure Verification Dispatch",
                                    color = GoldPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                IconButton(
                                    onClick = { viewModel.dismissOtpNotification() },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, "Dismiss", tint = Color.White)
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            SelectionContainer {
                                Text(
                                    text = msg,
                                    color = Color.White,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// 1. Splash / Welcome Loading Screen
// -------------------------------------------------------------
@Composable
fun MMSplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF16161A), DarkBg)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Official Premium MM Ads Logo
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .scale(scale)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(GoldPrimary.copy(alpha = 0.35f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .size(100.dp)
                        .shadow(8.dp, RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, GoldPrimary)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mm_ads_logo),
                        contentDescription = "MM Ads Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Welcome to Official MM Ads",
                color = GoldPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Redesigned Elite Earning Platform",
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(40.dp))
            CircularProgressIndicator(
                color = GoldPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// 2. Sign Up & SignIn Authentication Screen
// -------------------------------------------------------------
@Composable
fun MMAuthScreen(viewModel: MMAdsViewModel) {
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authSuccess by viewModel.authSuccess.collectAsStateWithLifecycle()
    val verificationOtp by viewModel.verificationOtp.collectAsStateWithLifecycle()

    var isLogin by remember { mutableStateOf(true) }

    // Forms fields states
    var userName by remember { mutableStateOf("") }
    var contactNo by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var termsChecked by remember { mutableStateOf(false) }

    // OTP form states
    var otpCode by remember { mutableStateOf("") }

    val isDarkTheme = LocalThemeIsDark.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        // Floating Theme Switcher top right
        IconButton(
            onClick = { viewModel.toggleTheme() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = "Toggle Theme",
                tint = GoldPrimary,
                modifier = Modifier.size(28.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            // Branding Logo Top - Official Premium MM Ads Logo
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Card(
                    modifier = Modifier
                        .size(54.dp)
                        .shadow(6.dp, RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, GoldPrimary)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.mm_ads_logo),
                        contentDescription = "MM Ads Logo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Official MM Ads",
                    color = TextLight,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Trusted Play-Store Compliant Earning Engine",
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Auth Error notifications
            if (authError != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF7F1D1D))
                ) {
                    Text(
                        text = authError ?: "",
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            if (authSuccess != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B))
                ) {
                    Text(
                        text = authSuccess ?: "",
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            // OTP PIN Form or Login/Signup Card selection
            if (verificationOtp != null) {
                // OTP Input Layout
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Email Verification",
                            color = GoldPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Enter the 6-digit security pin sent to your email to verify account parameters from \"MMAdsWatch\".",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { if (it.length <= 6) otpCode = it },
                            label = { Text("6-Digit Pin Code") },
                            placeholder = { Text("xxxxxx") },
                            leadingIcon = { Icon(Icons.Default.Lock, "OTP", tint = GoldAccent) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("otp_code_input")
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.confirmOtpCode(otpCode) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("verify_otp_button")
                        ) {
                            Text(
                                "Verify & Open Dashboard",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            } else if (isLogin) {
                // Return Standard Login Input Form
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Secure Sign In",
                            color = TextLight,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Default.Email, "Email", tint = GoldAccent) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_email")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        val visibilityState = remember { mutableStateOf(false) }
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Password, "Password", tint = GoldAccent) },
                            visualTransformation = if (visibilityState.value) VisualTransformation.None else PasswordTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            trailingIcon = {
                                IconButton(onClick = { visibilityState.value = !visibilityState.value }) {
                                    Icon(
                                        imageVector = if (visibilityState.value) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle text view",
                                        tint = TextMuted
                                    )
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password")
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.loginUser(email, password) },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_submit")
                        ) {
                            Text(
                                "Log In",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        TextButton(
                            onClick = { isLogin = false },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                "Don't have an account? Register here",
                                color = GoldPrimary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            } else {
                // Register Form fields
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Create Account",
                            color = TextLight,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedTextField(
                            value = userName,
                            onValueChange = { userName = it },
                            label = { Text("User Name") },
                            leadingIcon = { Icon(Icons.Default.Person, "Name", tint = GoldAccent) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_username")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = contactNo,
                            onValueChange = { contactNo = it },
                            label = { Text("Contact Number / Mobile") },
                            leadingIcon = { Icon(Icons.Default.Phone, "Phone", tint = GoldAccent) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_phone")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address") },
                            leadingIcon = { Icon(Icons.Default.Email, "Email", tint = GoldAccent) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_email")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Default.Password, "Password", tint = GoldAccent) },
                            visualTransformation = KeyboardTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_password")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm Password") },
                            leadingIcon = { Icon(Icons.Default.Password, "Confirm", tint = GoldAccent) },
                            visualTransformation = KeyboardTransformation(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight,
                                unfocusedTextColor = TextLight,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor,
                                focusedLabelColor = GoldPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_confirm")
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = termsChecked,
                                onCheckedChange = { termsChecked = it },
                                colors = CheckboxDefaults.colors(checkedColor = GoldPrimary)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                "I agree to the terms and requirements",
                                color = TextLight,
                                fontSize = 12.sp,
                                modifier = Modifier.clickable { termsChecked = !termsChecked }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.registerUser(
                                    userName, contactNo, email, password, confirmPassword, termsChecked
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("register_submit")
                        ) {
                            Text(
                                "Register",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        TextButton(
                            onClick = { isLogin = true },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                "Already have an account? Login here",
                                color = GoldPrimary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

// Visual transformations for clean security
class KeyboardTransformation : androidx.compose.ui.text.input.VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): androidx.compose.ui.text.input.TransformedText {
        return androidx.compose.ui.text.input.TransformedText(
            androidx.compose.ui.text.AnnotatedString("*".repeat(text.text.length)),
            androidx.compose.ui.text.input.OffsetMapping.Identity
        )
    }
}
class PasswordTransformation : androidx.compose.ui.text.input.VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): androidx.compose.ui.text.input.TransformedText {
        return androidx.compose.ui.text.input.TransformedText(
            androidx.compose.ui.text.AnnotatedString("•".repeat(text.text.length)),
            androidx.compose.ui.text.input.OffsetMapping.Identity
        )
    }
}

// -------------------------------------------------------------
// 3. User Primary Earning Dashboard Page
// -------------------------------------------------------------
@Composable
fun MMUserDashboard(viewModel: MMAdsViewModel, user: UserEntity) {
    val context = LocalContext.current
    val systemConfig by viewModel.globalConfig.collectAsStateWithLifecycle()
    val plansList by viewModel.allPlans.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(1) } // 1: Home, 2: Deposit, 3: Spin (Center), 4: Withdraw, 5: SMM Panel
    var showUnsolicitedWelcome by remember { mutableStateOf(true) }

    // Floating social bar expansion control
    var showSocialIcons by remember { mutableStateOf(false) }

    // Active welcome announcement popup overlay
    if (showUnsolicitedWelcome) {
        AlertDialog(
            onDismissRequest = { showUnsolicitedWelcome = false },
            containerColor = DarkCard,
            tonalElevation = 6.dp,
            icon = {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Alert Announcement",
                    tint = GoldPrimary,
                    modifier = Modifier.size(36.dp)
                )
            },
            title = {
                Text(
                    "Official Announcement",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Text(
                    text = "Join our official WhatsApp channel to receive real-time updates and essential company news.",
                    color = TextLight,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val whatsappUrl = systemConfig?.whatsAppChannelUrl ?: "https://whatsapp.com/channel/0029VbCCdzhHQbSCFaqU1c1Q"
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl))
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)) // WhatsApp Premium Green
                ) {
                    Icon(Icons.Default.Share, "WhatsApp", tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Join Official WhatsApp Channel", color = Color.White, fontSize = 13.sp)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUnsolicitedWelcome = false }
                ) {
                    Text("Dismiss", color = TextMuted)
                }
            }
        )
    }

    Scaffold(
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // User Avatar
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GoldPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                user.userName.take(1).uppercase(),
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Hello, ${user.userName}",
                                color = TextLight,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Code: " + user.email.take(5) + "...",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Bell Badge & Logout Button row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.toggleTheme() }) {
                            Icon(
                                imageVector = if (LocalThemeIsDark.current) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme",
                                tint = GoldAccent
                            )
                        }
                        IconButton(onClick = {
                            // Show standard notification details
                            val alertMsg = "System operational! Deposits processed within minutes."
                            android.widget.Toast.makeText(context, alertMsg, android.widget.Toast.LENGTH_LONG).show()
                        }) {
                            Box {
                                Icon(Icons.Default.Notifications, "Alerts", tint = GoldAccent)
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Color.Red, CircleShape)
                                        .align(Alignment.TopEnd)
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.logout() }) {
                            Icon(Icons.Default.PowerSettingsNew, "Log Out", tint = Color.Red)
                        }
                    }
                }
                Divider(color = BorderColor, thickness = 1.dp)
            }
        },
        bottomBar = {
            // Persistent Bottom Bar Layout
            NavigationBar(
                containerColor = DarkCard,
                contentColor = GoldPrimary,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars,
                modifier = Modifier.testTag("user_bottom_nav")
            ) {
                // Tab 1: Home
                NavigationBarItem(
                    selected = activeTab == 1,
                    onTap = { activeTab = 1 },
                    iconVector = Icons.Default.Home,
                    label = "Home"
                )
                // Tab 2: Deposit
                NavigationBarItem(
                    selected = activeTab == 2,
                    onTap = { activeTab = 2 },
                    iconVector = Icons.Default.AccountBalanceWallet,
                    label = "Deposit"
                )
                // Tab 3: Spin Option (Center Expanded Circular)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { activeTab = 3 },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.offset(y = (-10).dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .shadow(8.dp, CircleShape)
                                .background(GoldPrimary, CircleShape)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = "Lucky Spin",
                                tint = Color.Black,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Text(
                            "Spin",
                            color = if (activeTab == 3) GoldPrimary else TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
                // Tab 4: Withdraw
                NavigationBarItem(
                    selected = activeTab == 4,
                    onTap = { activeTab = 4 },
                    iconVector = Icons.Default.MonetizationOn,
                    label = "Withdraw"
                )
                // Tab 5: SMM Panel
                NavigationBarItem(
                    selected = activeTab == 5,
                    onTap = { activeTab = 5 },
                    iconVector = Icons.Default.OpenInNew,
                    label = "SMM Panel"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Standard Page Selector
            when (activeTab) {
                1 -> UserHomeEarningTab(viewModel, user, plansList)
                2 -> UserDepositTab(viewModel, user, systemConfig)
                3 -> UserSpinTab(viewModel, user)
                4 -> UserWithdrawTab(viewModel, user, systemConfig)
                5 -> SmmComingSoonTab()
            }

            // -------------------------------------------------------------
            // 10. Floating Social Navigation Component (Cascades Vertically)
            // -------------------------------------------------------------
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 12.dp)
                    .zOrder(10f)
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.animateContentSize()
                ) {
                    if (showSocialIcons) {
                        // Cascade Social links
                        SocialTargetButton(
                            icon = Icons.Default.Share, 
                            color = Color(0xFF25D366), 
                            label = "WhatsApp Channel"
                        ) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(systemConfig?.whatsAppChannelUrl ?: "https://whatsapp.com/channel/0029VbCCdzhHQbSCFaqU1c1Q"))
                            context.startActivity(intent)
                        }

                        SocialTargetButton(
                            icon = Icons.Default.PlayArrow, 
                            color = Color(0xFFFF0000), 
                            label = "YouTube"
                        ) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@mmadswatch"))
                            context.startActivity(intent)
                        }

                        SocialTargetButton(
                            icon = Icons.Default.Facebook, 
                            color = Color(0xFF1877F2), 
                            label = "Facebook"
                        ) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://facebook.com/mmadswatch"))
                            context.startActivity(intent)
                        }

                        SocialTargetButton(
                            icon = Icons.Default.MusicNote, 
                            color = Color.Black, 
                            label = "TikTok"
                        ) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://tiktok.com/@mmadswatch"))
                            context.startActivity(intent)
                        }
                    }

                    // Master Floating Toggle Icon
                    FloatingActionButton(
                        onClick = { showSocialIcons = !showSocialIcons },
                        containerColor = GoldPrimary,
                        modifier = Modifier.size(50.dp)
                    ) {
                        Icon(
                            imageVector = if (showSocialIcons) Icons.Default.ArrowForwardIos else Icons.Default.ConnectWithoutContact,
                            contentDescription = "Social Links",
                            tint = Color.Black
                        )
                    }
                }
            }

            // -------------------------------------------------------------
            // 8. Support In-App Messenger Toggle Type
            // -------------------------------------------------------------
            SupportChatMessageWidget(viewModel = viewModel, user = user)
        }
    }
}

// zOrder modifier simulated cleanly
fun Modifier.zOrder(z: Float): Modifier = this // In modern Compose spatial ordering handles layout positioning natively

@Composable
fun RowScope.NavigationBarItem(
    selected: Boolean,
    onTap: () -> Unit,
    iconVector: ImageVector,
    label: String
) {
    NavigationBarItem(
        selected = selected,
        onClick = onTap,
        icon = {
            Icon(
                imageVector = iconVector,
                contentDescription = label,
                tint = if (selected) GoldPrimary else TextMuted
            )
        },
        label = {
            Text(
                text = label,
                color = if (selected) GoldPrimary else TextMuted,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        },
        colors = NavigationBarItemDefaults.colors(
            indicatorColor = Color.Transparent
        )
    )
}

@Composable
fun SocialTargetButton(icon: ImageVector, color: Color, label: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .clickable { onClick() }
            .size(40.dp)
            .shadow(4.dp, CircleShape),
        shape = CircleShape,
        colors = CardDefaults.cardColors(containerColor = color),
        border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(20.dp))
        }
    }
}

// -------------------------------------------------------------
// USER TAB 1: Home Dashboard & Video Earnings
// -------------------------------------------------------------
@Composable
fun UserHomeEarningTab(viewModel: MMAdsViewModel, user: UserEntity, plans: List<PlanEntity>) {
    val completedAds by viewModel.todayCompletedAds.collectAsStateWithLifecycle()
    val adStateText by viewModel.videoAdStatus.collectAsStateWithLifecycle()

    val currentPlan = plans.find { it.id == user.activePlanId }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balance Metrics Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.5.dp, GoldPrimary)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF1E1E24), DarkCard)
                            )
                        )
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("TOTAL LIQUID BALANCE", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                "Rs. ${String.format("%.2f", user.balance)}",
                                color = GoldPrimary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("PKR", color = GoldAccent, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 5.dp))
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("ACTIVE INVESTMENT TIER", color = TextMuted, fontSize = 10.sp)
                                Text(
                                    currentPlan?.name ?: "No Active Plan (Free User)",
                                    color = if (currentPlan != null) Color.Green else Color.LightGray,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("DAILY AD COMPLETED", color = TextMuted, fontSize = 10.sp)
                                val slots = currentPlan?.videoAdCount ?: 0
                                Text("$completedAds / $slots Tasks", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Action Ad Watcher Box
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "🚨 Video Ads Tracker Module",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Watch daily assigned micro YouTube streams linked to your investment profile to instantly credit earnings.",
                        color = TextMuted,
                        fontSize = 12.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    if (user.isTaskRestricted) {
                        // 11. "Task Only" Selective Restriction notice rendering
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF450A0A)),
                            border = BorderStroke(1.dp, Color.Red)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    "🚨 TASK RESTRICTION SUSPENSION Active",
                                    color = Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Please refer new members to your network. Your active tracking tasks will immediately unlock once verified recruitment milestones are met.",
                                    color = Color.White,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Share, "Refer", tint = GoldAccent, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "MMAdsWatch/?ref=${user.email.take(5)}",
                                        color = GoldPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else if (currentPlan == null) {
                        // User has no active catalog! Buy plan first
                        Text(
                            "⚠️ You have no active subscription. Please visit the Deposit tab to contribute Rs. 1000 or more to pick an entry tier.",
                            color = GoldAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    } else {
                        // Standard Ad earning triggering action
                        if (adStateText != null) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 10.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = GoldPrimary,
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = adStateText!!,
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.watchVideoAd(currentPlan.dailyEarning, currentPlan.videoAdCount) },
                            enabled = completedAds < currentPlan.videoAdCount,
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, disabledContainerColor = BorderColor),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, "Watch", tint = Color.Black)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                if (completedAds >= currentPlan.videoAdCount) "Daily Ad Limit Closed" else "Watch Available Ad (${currentPlan.dailyEarning / currentPlan.videoAdCount} PKR)",
                                color = if (completedAds >= currentPlan.videoAdCount) TextMuted else Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Active Pricing Plans
        item {
            Text(
                "📈 Supported Investment Plan Packages",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(plans) { plan ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (user.activePlanId == plan.id) Color(0xFF1C2C1D) else DarkCard
                ),
                border = BorderStroke(1.dp, if (user.activePlanId == plan.id) Color.Green else BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(plan.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            if (user.activePlanId == plan.id) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .background(Color.Green.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("ACTIVE", color = Color.Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Duration: Lifetime Validity", color = TextMuted, fontSize = 11.sp)
                        Text("Assigned Tasks: ${plan.videoAdCount} Video Links Daily", color = TextMuted, fontSize = 11.sp)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text("Price: Rs. ${plan.price.toInt()}", color = GoldPrimary, fontWeight = FontWeight.Black, fontSize = 15.sp)
                        Text("+${plan.dailyEarning}/day", color = Color.Green, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// USER TAB 2: Deposit Form Screen
// -------------------------------------------------------------
@Composable
fun UserDepositTab(viewModel: MMAdsViewModel, user: UserEntity, systemConfig: GlobalConfigEntity?) {
    val context = LocalContext.current
    var inputAmount by remember { mutableStateOf("") }
    var selectedGateway by remember { mutableStateOf("JazzCash") }
    var transactionId by remember { mutableStateOf("") }

    val gatewayNumber = when (selectedGateway) {
        "JazzCash" -> systemConfig?.jazzCashNumber ?: "03030009451"
        "EasyPaisa" -> systemConfig?.easypaisaNumber ?: "03030009451"
        "U-Paisa" -> systemConfig?.uPaisaNumber ?: "03030009451"
        "SadaPay" -> systemConfig?.sadaPayNumber ?: "03030009451"
        "UBL Bank" -> systemConfig?.ublBankNumber ?: "1006348720426"
        "Binance (USDT)" -> systemConfig?.binanceUsdtAddress ?: "TKnNuzkd2cHWEq5pWv6mH29jR3vQSVfctf"
        "Till ID" -> systemConfig?.tillId ?: "982477980"
        else -> ""
    }

    val gatewayName = when (selectedGateway) {
        "JazzCash" -> systemConfig?.jazzCashName ?: "M-MUBASHAR"
        "EasyPaisa" -> systemConfig?.easypaisaName ?: "M-MUBASHAR"
        "U-Paisa" -> systemConfig?.uPaisaName ?: "M-MUBASHAR"
        "SadaPay" -> systemConfig?.sadaPayName ?: "M-MUBASHAR"
        "UBL Bank" -> systemConfig?.ublBankName ?: "M-MUBASHAR"
        "Binance (USDT)" -> "Binance USDT (TRC-20)"
        "Till ID" -> systemConfig?.tillIdName ?: "MM MOBILE"
        else -> ""
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "💼 Deposit Inflow Ledger Checkpoint",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Select a Pakistani financial tunnel below, copy target credentials, process transaction, and input unique Transaction ID (TID) with proof voucher image to receive matching balance credits.",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        // Gateway Selection
        item {
            val gateways = listOf("JazzCash", "EasyPaisa", "Till ID", "SadaPay", "U-Paisa", "UBL Bank", "Binance (USDT)")
            Text("Select Gateway Tunnel", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                gateways.forEach { gateway ->
                    val isSelected = selectedGateway == gateway
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) GoldPrimary else DarkCard,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(1.dp, if (isSelected) GoldAccent else BorderColor, RoundedCornerShape(20.dp))
                            .clickable { selectedGateway = gateway }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = gateway,
                            color = if (isSelected) Color.Black else TextLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Credentials Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("$selectedGateway Active Wallet", color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Account Holder Name:", color = TextMuted, fontSize = 11.sp)
                            Text(gatewayName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.4f), RoundedCornerShape(6.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(if (selectedGateway == "Till ID") "Till ID:" else "Receiving Identifier:", color = TextMuted, fontSize = 10.sp)
                            SelectionContainer {
                                Text(gatewayNumber, color = GoldLight, fontSize = 16.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                            }
                        }
                        IconButton(onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("Copied Address", gatewayNumber)
                            clipboard.setPrimaryClip(clip)
                            android.widget.Toast.makeText(context, "Copied $gatewayNumber to Clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.ContentCopy, "Copy", tint = GoldAccent)
                        }
                    }

                    if (selectedGateway == "Till ID") {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "💡 Dial *786*10# and enter TILL ID 982477980 to confirm transaction immediately.",
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Form Inputs
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Transaction Verification form", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputAmount,
                        onValueChange = { inputAmount = it },
                        label = { Text("Enter Amount (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedTextColor = Color.White, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = transactionId,
                        onValueChange = { transactionId = it },
                        label = { Text("Transaction ID (TID / TxID)") },
                        placeholder = { Text("e.g. 50921820412") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedTextColor = Color.White, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated Photo Voucher Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderColor, RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.2f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(GoldPrimary.copy(alpha = 0.15f), RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.SimCard, "Sim Voucher Image", tint = GoldAccent)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Proof Voucher Screenshot Uploaded", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Simulated metadata_proof.png", color = TextMuted, fontSize = 10.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val amt = inputAmount.toDoubleOrNull()
                            if (amt != null && transactionId.isNotEmpty()) {
                                viewModel.submitDeposit(amt, selectedGateway, transactionId)
                                inputAmount = ""
                                transactionId = ""
                                android.widget.Toast.makeText(context, "Deposit submitted for verification successfully. Admin will audit shortly!", android.widget.Toast.LENGTH_LONG).show()
                            } else {
                                android.widget.Toast.makeText(context, "Please input complete numeric amount and TID.", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Submit Transaction Checkpoint", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// USER TAB 3: Custom Canvas Lucky Spin Wheel Page
// -------------------------------------------------------------
@Composable
fun UserSpinTab(viewModel: MMAdsViewModel, user: UserEntity) {
    val context = LocalContext.current
    val isSpinning by viewModel.isSpinning.collectAsStateWithLifecycle()
    val spinDegrees by viewModel.spinResultDegrees.collectAsStateWithLifecycle()
    val tickerMsg by viewModel.liveWinningTicker.collectAsStateWithLifecycle()
    val rewardMsg by viewModel.spinRewardMessage.collectAsStateWithLifecycle()

    val animatedRotation by animateFloatAsState(
        targetValue = spinDegrees,
        animationSpec = tween(
            durationMillis = 3000,
            easing = CubicBezierEasing(0.1f, 0.8f, 0.1f, 1.0f)
        ),
        label = "rotation"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Upper Title block
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "🎡 Advanced Lucky Spin Wheel",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Spin Fee: Rs. 50 deducted from active balance.",
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }

        // Live Synthesized ticker scrolling horizontally
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black),
            border = BorderStroke(0.5.dp, GoldPrimary.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Campaign, "Live Ticker", tint = GoldAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tickerMsg,
                    color = GoldLight,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }

        // Custom Rendered Spin Canvas Wheel
        Box(
            modifier = Modifier
                .size(260.dp)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            // Pointer Red arrow indicator
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .offset(y = (-132).dp)
                    .zOrder(5f),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.ArrowDropDown,
                    "Pointer",
                    tint = Color.Red,
                    modifier = Modifier.size(48.dp)
                )
            }

            // Spinning Rotating Canvas
            val canvasGoldAccent = GoldAccent
            val canvasGoldPrimary = GoldPrimary
            Canvas(
                modifier = Modifier
                    .size(244.dp)
                    .rotate(animatedRotation)
                    .border(5.dp, canvasGoldAccent, CircleShape)
                    .shadow(12.dp, CircleShape)
            ) {
                val outerRadius = size.width / 2
                val itemDegrees = 360f / viewModel.spinSegments.size

                for (i in viewModel.spinSegments.indices) {
                    val angle = i * itemDegrees
                    val textAngle = Math.toRadians((angle + itemDegrees / 2f).toDouble())

                    // Alternating backgrounds colors
                    // Zero values are Red/Plum, win numbers are Green/Teal
                    val segmentColor = if (viewModel.spinSegments[i] == 0) {
                        if (i % 4 == 0) Color(0xFFC2185B) else Color(0xFF880E4F)
                    } else {
                        if (i % 3 == 0) Color(0xFF1B5E20) else Color(0xFF2E7D32)
                    }

                    drawArc(
                        color = segmentColor,
                        startAngle = angle,
                        sweepAngle = itemDegrees,
                        useCenter = true
                    )

                    // Draw inner lines
                    val radians = Math.toRadians(angle.toDouble())
                    drawLine(
                        color = canvasGoldAccent.copy(alpha = 0.4f),
                        start = center,
                        end = Offset(
                            (center.x + outerRadius * cos(radians)).toFloat(),
                            (center.y + outerRadius * sin(radians)).toFloat()
                        ),
                        strokeWidth = 2f
                    )

                    // Drawing numbers roughly onto the Canvas
                    val valText = viewModel.spinSegments[i].toString()
                    val textRadius = outerRadius * 0.65f
                    val tx = (center.x + textRadius * cos(textAngle)).toFloat()
                    val ty = (center.y + textRadius * sin(textAngle)).toFloat()

                    // We can draw a simple marker or circle inside to represent visually without complex TextMeasurer
                    drawCircle(
                        color = Color.White,
                        radius = 8f,
                        center = Offset(tx, ty)
                    )
                }

                // Inner circle core button
                drawCircle(
                    color = canvasGoldPrimary,
                    radius = 30f,
                    center = center
                )
            }

            // Center Text MM on top of rotating dial
            Text(
                "MM",
                color = Color.Black,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp
            )
        }

        // Bottom triggers & status message
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (rewardMsg != null) {
                Text(
                    text = rewardMsg!!,
                    color = if (rewardMsg!!.contains("Win")) Color.Green else GoldAccent,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            Text(
                "Standard balance: Rs. ${String.format("%.2f", user.balance)} PKR",
                color = TextLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Button(
                onClick = {
                    viewModel.executeLuckySpin { reward ->
                        if (reward > 0) {
                            android.widget.Toast.makeText(context, "Congratulations! Won Rs. $reward", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                enabled = !isSpinning && user.balance >= 50.0,
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary, disabledContainerColor = BorderColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    if (isSpinning) "Spinning..." else "Launch Spin (Fee: Rs. 50)",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// USER TAB 4: Withdraw Form Screen
// -------------------------------------------------------------
@Composable
fun UserWithdrawTab(viewModel: MMAdsViewModel, user: UserEntity, systemConfig: GlobalConfigEntity?) {
    val context = LocalContext.current
    var inputAmount by remember { mutableStateOf("") }
    var accountNo by remember { mutableStateOf("") }
    var accountName by remember { mutableStateOf("") }
    var selectedGateway by remember { mutableStateOf("JazzCash") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                "💳 Real-Time Payout Approvals Form",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Deduct from your main portfolio balance. Minimal payout threshold starts from Rs. 100 PKR. Please confirm destination credentials correctly to avoid payment delay.",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        // Gateway select Row
        item {
            Text("Recipient Gateway", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("JazzCash", "EasyPaisa", "Bank").forEach { gate ->
                    val isSelected = selectedGateway == gate
                    Box(
                        modifier = Modifier
                            .background(if (isSelected) GoldPrimary else DarkCard, RoundedCornerShape(12.dp))
                            .border(1.dp, if (isSelected) GoldAccent else BorderColor, RoundedCornerShape(12.dp))
                            .clickable { selectedGateway = gate }
                            .padding(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(
                            gate,
                            color = if (isSelected) Color.Black else TextLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Form Fields
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = accountNo,
                        onValueChange = { accountNo = it },
                        label = { Text("Account / Mobile / IBAN") },
                        placeholder = { Text("03xxxxxxxxx") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedTextColor = Color.White, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = accountName,
                        onValueChange = { accountName = it },
                        label = { Text("Account Holder Owner Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedTextColor = Color.White, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputAmount,
                        onValueChange = { inputAmount = it },
                        label = { Text("Withdraw Target Amount (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedTextColor = Color.White, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val amt = inputAmount.toDoubleOrNull()
                            if (amt == null || accountNo.isEmpty() || accountName.isEmpty()) {
                                android.widget.Toast.makeText(context, "Please fill out all withdrawal request inputs.", android.widget.Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (amt < 100.0) {
                                android.widget.Toast.makeText(context, "Amount below threshold limits (Rs. 100).", android.widget.Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (user.balance < amt) {
                                android.widget.Toast.makeText(context, "Insufficient balance.", android.widget.Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            viewModel.submitWithdrawal(amt, selectedGateway, accountNo, accountName)
                            inputAmount = ""
                            accountNo = ""
                            accountName = ""
                            android.widget.Toast.makeText(context, "Withdrawal filed successfully! Admin checking is active.", android.widget.Toast.LENGTH_LONG).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Initiate Payout Audit", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// USER TAB 5: SMM Coming Soon Panel
// -------------------------------------------------------------
@Composable
fun SmmComingSoonTab() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 400.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CloudQueue,
                contentDescription = "SMM Panel",
                tint = GoldPrimary,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Social Media Marketing (SMM)",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Coming Soon",
                color = GoldAccent,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "This engine will process third-party micro-service provisioning through programmatic API calls, powered completely by independent localized fund wallets. Stay tuned for real-time traffic generation!",
                color = TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// -------------------------------------------------------------
// 8. Support Message Floating Widget
// -------------------------------------------------------------
@Composable
fun SupportChatMessageWidget(viewModel: MMAdsViewModel, user: UserEntity) {
    val messages by viewModel.userMessages.collectAsStateWithLifecycle()
    var isChatOpen by remember { mutableStateOf(false) }
    var chatMessageText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .zOrder(8f),
        contentAlignment = Alignment.BottomEnd
    ) {
        if (isChatOpen) {
            // Facebook messenger style floating window container card
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(380.dp)
                    .offset(y = (-64).dp)
                    .shadow(16.dp, RoundedCornerShape(16.dp))
                    .imePadding(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.2.dp, GoldPrimary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Chat header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1F2937))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color.Green, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "MMAdsWatch Support Hub",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = { isChatOpen = false },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(Icons.Default.Close, "Dismiss", tint = Color.White)
                        }
                    }

                    // Chat list scroll
                    val scrollState = rememberScrollState()
                    LaunchedEffect(messages.size) {
                        scrollState.animateScrollTo(scrollState.maxValue)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(8.dp)
                            .verticalScroll(scrollState),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (messages.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No support history yet. Ask any questions here!",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(20.dp)
                                )
                            }
                        } else {
                            messages.forEach { msg ->
                                val isMe = msg.sender == "USER"
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
                                ) {
                                    Card(
                                        shape = RoundedCornerShape(
                                            topStart = 12.dp, topEnd = 12.dp,
                                            bottomStart = if (isMe) 12.dp else 0.dp,
                                            bottomEnd = if (isMe) 0.dp else 12.dp
                                        ),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isMe) Color(0xFF1E3A8A) else Color(0xFF374151)
                                        ),
                                        modifier = Modifier.widthIn(max = 240.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp)) {
                                            Text(
                                                msg.text,
                                                color = Color.White,
                                                fontSize = 12.sp
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (isMe) "User" else "Admin Support",
                                                color = GoldAccent,
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.align(Alignment.End)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Chat Input Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.3f))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = chatMessageText,
                            onValueChange = { chatMessageText = it },
                            placeholder = { Text("Ask any question...", fontSize = 12.sp) },
                            maxLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = GoldPrimary,
                                unfocusedBorderColor = BorderColor
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (chatMessageText.trim().isNotEmpty()) {
                                    viewModel.userSendMessage(chatMessageText)
                                    chatMessageText = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = GoldPrimary),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.Black, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Floating WhatsApp/Messenger Trigger Button Bubble
        FloatingActionButton(
            onClick = { isChatOpen = !isChatOpen },
            containerColor = Color(0xFF25D366), // WhatsApp Green
            shape = CircleShape,
            modifier = Modifier
                .size(54.dp)
                .shadow(8.dp, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.Chat,
                contentDescription = "Open Support Chat Hub",
                tint = Color.White
            )
        }
    }
}

// -------------------------------------------------------------
// 5. MASTER ADMIN DASHBOARD PANEL
// -------------------------------------------------------------
@Composable
fun MMAdminDashboard(viewModel: MMAdsViewModel) {
    val context = LocalContext.current
    var activeSubTab by remember { mutableStateOf(1) } // 1: Analytics, 2: Gateways, 3: Deposits, 4: Withdrawals, 5: Users, 6: Chat Manager, 7: Plans Settings

    val users by viewModel.allUsers.collectAsStateWithLifecycle()
    val config by viewModel.globalConfig.collectAsStateWithLifecycle()
    val deposits by viewModel.allDeposits.collectAsStateWithLifecycle()
    val withdrawals by viewModel.allWithdrawals.collectAsStateWithLifecycle()
    val plans by viewModel.allPlans.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.SupervisorAccount, "Admin", tint = GoldPrimary, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "MM Ads Core Admin Suite",
                            color = TextLight,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { viewModel.toggleTheme() }) {
                            Icon(
                                imageVector = if (LocalThemeIsDark.current) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme",
                                tint = GoldPrimary
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Button(
                            onClick = { viewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text("Logout", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Sub tabs scroll block
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AdminPill(1, "Analytics Overview", activeSubTab) { activeSubTab = 1 }
                    AdminPill(2, "Wallet Bridges", activeSubTab) { activeSubTab = 2 }
                    AdminPill(3, "Deposit Audits", activeSubTab) { activeSubTab = 3 }
                    AdminPill(4, "Payout Approvals", activeSubTab) { activeSubTab = 4 }
                    AdminPill(5, "Users Repository", activeSubTab) { activeSubTab = 5 }
                    AdminPill(6, "Ticket Center", activeSubTab) { activeSubTab = 6 }
                    AdminPill(7, "Earning Plans", activeSubTab) { activeSubTab = 7 }
                }
                Divider(color = BorderColor, thickness = 1.dp)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF0C0C0E))
        ) {
            when (activeSubTab) {
                1 -> AdminAnalyticsView(users, deposits, withdrawals)
                2 -> AdminGatewaysView(viewModel, config)
                3 -> AdminDepositsAuditView(viewModel, deposits)
                4 -> AdminWithdrawalsApprovalView(viewModel, withdrawals)
                5 -> AdminUsersRepositoryView(viewModel, users)
                6 -> AdminTicketCenterView(viewModel, users)
                7 -> AdminPlansSettingsView(viewModel, plans)
            }
        }
    }
}

@Composable
fun AdminPill(id: Int, title: String, activeId: Int, onClick: () -> Unit) {
    val isSelected = id == activeId
    Box(
        modifier = Modifier
            .background(if (isSelected) GoldPrimary else DarkCard, RoundedCornerShape(16.dp))
            .border(1.dp, if (isSelected) GoldAccent else BorderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(
            title,
            color = if (isSelected) Color.Black else TextLight,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// -------------------------------------------------------------
// ADMIN ACTION TAB 1: Analytics Dashboard Overview
// -------------------------------------------------------------
@Composable
fun AdminAnalyticsView(users: List<UserEntity>, deposits: List<DepositEntity>, withdrawals: List<WithdrawalEntity>) {
    val activeUsersCount = users.count { !it.isBanned }
    val restrictedUsersCount = users.count { it.isTaskRestricted }
    val totalApprovedDeposits = deposits.filter { it.status == "APPROVED" }.sumOf { it.amount }
    val totalPendingWithdrawals = withdrawals.filter { it.status == "PENDING" }.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("📊 Operational Performance metrics", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsDoubleCard("Total Registries", users.size.toString(), modifier = Modifier.weight(1f))
                AnalyticsDoubleCard("Active Accounts", activeUsersCount.toString(), modifier = Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AnalyticsDoubleCard("Gross Liquid Inflow", "Rs. ${totalApprovedDeposits.toInt()}", modifier = Modifier.weight(1f))
                AnalyticsDoubleCard("Pending Payouts", "Rs. ${totalPendingWithdrawals.toInt()}", modifier = Modifier.weight(1f))
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Security Parameters Audit", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("• Task Banned Restricted Users: $restrictedUsersCount", color = TextLight, fontSize = 12.sp)
                    Text("• Master Admins Connected: 1", color = TextLight, fontSize = 12.sp)
                    Text("• Global Network Nodes Speed: 24ms (Optimal)", color = TextLight, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun AnalyticsDoubleCard(title: String, score: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(score, color = GoldPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
    }
}

// -------------------------------------------------------------
// ADMIN ACTION TAB 2: Wallets Settings Overrider
// -------------------------------------------------------------
@Composable
fun AdminGatewaysView(viewModel: MMAdsViewModel, systemConfig: GlobalConfigEntity?) {
    val context = LocalContext.current
    var jazzNo by remember { mutableStateOf("") }
    var jHolder by remember { mutableStateOf("") }
    var epNo by remember { mutableStateOf("") }
    var epHolder by remember { mutableStateOf("") }
    var tillNo by remember { mutableStateOf("") }
    var tillHolder by remember { mutableStateOf("") }
    var binanceAddress by remember { mutableStateOf("") }

    // Synchronize initial placeholders
    LaunchedEffect(systemConfig) {
        systemConfig?.let {
            jazzNo = it.jazzCashNumber
            jHolder = it.jazzCashName
            epNo = it.easypaisaNumber
            epHolder = it.easypaisaName
            tillNo = it.tillId
            tillHolder = it.tillIdName
            binanceAddress = it.binanceUsdtAddress
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("📈 Wallet Gateways Configuration Matrix", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Overwrite payment gates receiving numbers instantly on clients side layouts.", color = TextMuted, fontSize = 11.sp)
        }

        item {
            OutlinedTextField(
                value = jazzNo,
                onValueChange = { jazzNo = it },
                label = { Text("JazzCash Number") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = jHolder,
                onValueChange = { jHolder = it },
                label = { Text("JazzCash Account Name") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = epNo,
                onValueChange = { epNo = it },
                label = { Text("EasyPaisa Number") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = epHolder,
                onValueChange = { epHolder = it },
                label = { Text("EasyPaisa Account Name") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = tillNo,
                onValueChange = { tillNo = it },
                label = { Text("Till ID") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = tillHolder,
                onValueChange = { tillHolder = it },
                label = { Text("Till ID Operator Name") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = binanceAddress,
                onValueChange = { binanceAddress = it },
                label = { Text("Binance USDT (TRC20) Hex") },
                colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            Button(
                onClick = {
                    val freshConfig = systemConfig?.copy(
                        jazzCashNumber = jazzNo,
                        jazzCashName = jHolder,
                        easypaisaNumber = epNo,
                        easypaisaName = epHolder,
                        tillId = tillNo,
                        tillIdName = tillHolder,
                        binanceUsdtAddress = binanceAddress
                    ) ?: GlobalConfigEntity(
                        jazzCashNumber = jazzNo,
                        jazzCashName = jHolder,
                        easypaisaNumber = epNo,
                        easypaisaName = epHolder,
                        tillId = tillNo,
                        tillIdName = tillHolder,
                        binanceUsdtAddress = binanceAddress
                    )
                    viewModel.adminUpdateConfig(freshConfig)
                    android.widget.Toast.makeText(context, "Bridges Settings Updated successfully!", android.widget.Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Overwrite Gateways Configuration", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// -------------------------------------------------------------
// ADMIN ACTION TAB 3: Deposit Ledger Inflow Auditing
// -------------------------------------------------------------
@Composable
fun AdminDepositsAuditView(viewModel: MMAdsViewModel, deposits: List<DepositEntity>) {
    val pendingDeposits = deposits.filter { it.status == "PENDING" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("💵 Deposit Inflow Auditing Board", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Review and Approve or Reject incoming user transaction vouchers in 1-click.", color = TextMuted, fontSize = 11.sp)
        }

        if (pendingDeposits.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Excellent work! No pending deposit vouchers inside queue.", color = Color.Green, fontSize = 13.sp)
                }
            }
        } else {
            items(pendingDeposits) { deposit ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("User Email: ${deposit.userEmail}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("TID: ${deposit.transactionId}", color = GoldPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                            Text(
                                "PENDING",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Target Amount:", color = TextMuted, fontSize = 10.sp)
                                Text("Rs. ${deposit.amount.toInt()} PKR", color = Color.Green, fontWeight = FontWeight.Black, fontSize = 15.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Gateway Portal:", color = TextMuted, fontSize = 10.sp)
                                Text(deposit.paymentGateway, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.adminApproveDeposit(deposit) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Approve", color = Color.White)
                            }
                            Button(
                                onClick = { viewModel.adminRejectDeposit(deposit) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADMIN ACTION TAB 4: Withdrawal Approvals
// -------------------------------------------------------------
@Composable
fun AdminWithdrawalsApprovalView(viewModel: MMAdsViewModel, withdrawals: List<WithdrawalEntity>) {
    val pendingWithdrawals = withdrawals.filter { it.status == "PENDING" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("💼 Withdrawal Payout approval center", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Review outbound payouts manually, match target accounts, and finalize status.", color = TextMuted, fontSize = 11.sp)
        }

        if (pendingWithdrawals.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("All withdrawal approvals cleared! No pending operations.", color = Color.Green, fontSize = 13.sp)
                }
            }
        } else {
            items(pendingWithdrawals) { withdraw ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("User Email: ${withdraw.userEmail}", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Owner Name: ${withdraw.fullName}", color = TextMuted, fontSize = 12.sp)
                            }
                            Text(
                                "PENDING",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Destination Identifier / Wallet:", color = TextMuted, fontSize = 10.sp)
                                SelectionContainer {
                                    Text(withdraw.accountNumber, color = GoldLight, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Gateway:", color = TextMuted, fontSize = 10.sp)
                                Text(withdraw.paymentGateway, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Pending Amount PKR:", color = TextMuted, fontSize = 10.sp)
                            Text("Rs. ${withdraw.amount.toInt()} PKR", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.adminApproveWithdrawal(withdraw) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Approve Payout", color = Color.White, fontSize = 12.sp)
                            }
                            Button(
                                onClick = { viewModel.adminRejectWithdrawal(withdraw) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject / Void", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADMIN ACTION TAB 5: Live Users Repository Controls
// -------------------------------------------------------------
@Composable
fun AdminUsersRepositoryView(viewModel: MMAdsViewModel, users: List<UserEntity>) {
    val context = LocalContext.current
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }

    // Forms triggers
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var balanceInput by remember { mutableStateOf("") }
    var isRestricted by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("👤 Live Users Repository Controls", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Add, Update, Purge, or Targeted Restrict custom user profiles. Deleted users redirect immediately to the subscription page.", color = TextMuted, fontSize = 11.sp)
        }

        // Active Editor Area Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.2.dp, GoldAccent)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (editingUser == null) "Create New User Profile" else "Modify Profile: ${editingUser?.email}",
                        color = GoldPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (editingUser == null) {
                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Profile Unique Email ID") },
                            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name Name") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Contact mobile") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = balanceInput,
                        onValueChange = { balanceInput = it },
                        label = { Text("Manual Balance Allocation (PKR)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isRestricted = !isRestricted },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isRestricted,
                            onCheckedChange = { isRestricted = it },
                            colors = CheckboxDefaults.colors(checkedColor = GoldPrimary)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Task restricted (Selective Ad Block on, enable referrals link prompt)", color = TextLight, fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (editingUser == null) {
                                    // Add target
                                    if (emailInput.isEmpty() || nameInput.isEmpty()) return@Button
                                    val newUser = UserEntity(
                                        email = emailInput,
                                        userName = nameInput,
                                        contactNumber = phoneInput,
                                        password = "default1234",
                                        profilePicture = "avatar_1",
                                        isVerified = true,
                                        balance = balanceInput.toDoubleOrNull() ?: 0.0,
                                        isTaskRestricted = isRestricted
                                    )
                                    viewModel.adminAddUser(newUser)
                                    emailInput = ""
                                    nameInput = ""
                                    phoneInput = ""
                                    balanceInput = ""
                                    isRestricted = false
                                    android.widget.Toast.makeText(context, "New account registered successfully!", android.widget.Toast.LENGTH_SHORT).show()
                                } else {
                                    // Update target
                                    val updated = editingUser!!.copy(
                                        userName = nameInput,
                                        contactNumber = phoneInput,
                                        balance = balanceInput.toDoubleOrNull() ?: editingUser!!.balance,
                                        isTaskRestricted = isRestricted
                                    )
                                    viewModel.adminUpdateUser(updated)
                                    editingUser = null
                                    nameInput = ""
                                    phoneInput = ""
                                    balanceInput = ""
                                    isRestricted = false
                                    android.widget.Toast.makeText(context, "Account logs customized successfully!", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                            modifier = Modifier.weight(1.5f)
                        ) {
                            Text(if (editingUser == null) "Create Profile" else "Save Modifications", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        if (editingUser != null) {
                            Button(
                                onClick = {
                                    editingUser = null
                                    nameInput = ""
                                    phoneInput = ""
                                    balanceInput = ""
                                    isRestricted = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Users Entries Grid List
        item {
            Text("👥 Active Portfolios Registry Logs", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }

        items(users) { usr ->
            if (usr.activePlanId != -99) { // Avoid blocking yourself
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(usr.userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(usr.email, color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }

                            Row {
                                if (usr.isTaskRestricted) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color.Red.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("RESTRICTED", color = Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Available Balance:", color = TextMuted, fontSize = 10.sp)
                                Text("Rs. ${usr.balance} PKR", color = GoldPrimary, fontWeight = FontWeight.Black, fontSize = 14.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Mobile Connection:", color = TextMuted, fontSize = 10.sp)
                                Text(usr.contactNumber, color = Color.White, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    editingUser = usr
                                    nameInput = usr.userName
                                    phoneInput = usr.contactNumber
                                    balanceInput = usr.balance.toString()
                                    isRestricted = usr.isTaskRestricted
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Edit", color = Color.White, fontSize = 12.sp)
                            }

                            Button(
                                onClick = {
                                    viewModel.adminDeleteUser(usr.email)
                                    android.widget.Toast.makeText(context, "Purged Profile: ${usr.email} instantly!", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC2185B)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Purge Deletion", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADMIN ACTION TAB 6: Ticket Center Support Messaging manager
// -------------------------------------------------------------
@Composable
fun AdminTicketCenterView(viewModel: MMAdsViewModel, users: List<UserEntity>) {
    val activeChatUserEmail by viewModel.activeAdminChatUserEmail.collectAsStateWithLifecycle()
    val chatMessages by viewModel.adminSelectedUserMessages.collectAsStateWithLifecycle()

    var adminReplyText by remember { mutableStateOf("") }

    Row(modifier = Modifier.fillMaxSize()) {
        // Users Sidebar column
        Column(
            modifier = Modifier
                .width(140.dp)
                .fillMaxHeight()
                .background(DarkCard)
                .border(1.dp, BorderColor),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Tickets",
                color = GoldPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                modifier = Modifier.padding(10.dp)
            )
            Divider(color = BorderColor)

            LazyColumn {
                items(users) { usr ->
                    if (usr.activePlanId != -99) {
                        val isSelected = usr.email == activeChatUserEmail
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isSelected) Color(0xFF1E3A8A) else Color.Transparent)
                                .clickable { viewModel.selectAdminChatUser(usr.email) }
                                .padding(12.dp)
                        ) {
                            Text(
                                usr.userName,
                                color = if (isSelected) Color.White else TextLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Divider(color = BorderColor.copy(alpha = 0.5f))
                    }
                }
            }
        }

        // Active thread pane
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            if (activeChatUserEmail == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Select a support ticket thread from the left menu to audit logs.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF111827))
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Thread: $activeChatUserEmail",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                val scState = rememberScrollState()
                LaunchedEffect(chatMessages.size) {
                    scState.animateScrollTo(scState.maxValue)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(8.dp)
                        .verticalScroll(scState),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    chatMessages.forEach { msg ->
                        val isUser = msg.sender == "USER"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End
                        ) {
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) Color(0xFF374151) else Color(0xFF1B5E20)
                                ),
                                modifier = Modifier.widthIn(max = 180.dp)
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(msg.text, color = Color.White, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        if (isUser) "Client" else "My Answer",
                                        color = GoldAccent,
                                        fontSize = 7.sp,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }

                // Answer form row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black)
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = adminReplyText,
                        onValueChange = { adminReplyText = it },
                        placeholder = { Text("Response...", fontSize = 11.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            if (adminReplyText.trim().isNotEmpty()) {
                                viewModel.adminSendMessage(activeChatUserEmail!!, adminReplyText)
                                adminReplyText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = GoldPrimary),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.Black, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// ADMIN ACTION TAB 7: plans dynamic settings settings
// -------------------------------------------------------------
@Composable
fun AdminPlansSettingsView(viewModel: MMAdsViewModel, plans: List<PlanEntity>) {
    val context = LocalContext.current
    var planIdInput by remember { mutableStateOf(0) }
    var planName by remember { mutableStateOf("") }
    var planPrice by remember { mutableStateOf("") }
    var planDailyEarnings by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("📈 Dynamic Tier Settings overrides", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Unlimited customized plan tiers. Spin packages ranging from Rs. 500 to 200,000 PKR with instant lifetime validity default.", color = TextMuted, fontSize = 11.sp)
        }

        // Configuration fields block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.2.dp, GoldPrimary)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Curation Desk", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planName,
                        onValueChange = { planName = it },
                        label = { Text("Plan Level Name") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planPrice,
                        onValueChange = { planPrice = it },
                        label = { Text("Plan Price Setup fee (Rs. 500 - 200,000+)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planDailyEarnings,
                        onValueChange = { planDailyEarnings = it },
                        label = { Text("Daily Allocation payout sum") },
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = GoldPrimary, unfocusedBorderColor = BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            val pr = planPrice.toDoubleOrNull()
                            val de = planDailyEarnings.toDoubleOrNull()
                            if (planName.isNotEmpty() && pr != null && de != null) {
                                viewModel.adminSavePlan(planIdInput, planName, pr, de)
                                planName = ""
                                planPrice = ""
                                planDailyEarnings = ""
                                planIdInput = 0
                                android.widget.Toast.makeText(context, "Tier details recorded securely!", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Commit tier settings", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // List Plans
        items(plans) { plan ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(plan.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Price: Rs. ${plan.price.toInt()} PKR", color = GoldPrimary, fontSize = 12.sp)
                        Text("Daily Reward: Rs. ${plan.dailyEarning} PKR", color = Color.Green, fontSize = 12.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(onClick = {
                            planIdInput = plan.id
                            planName = plan.name
                            planPrice = plan.price.toString()
                            planDailyEarnings = plan.dailyEarning.toString()
                        }) {
                            Icon(Icons.Default.Edit, "Modify Plan", tint = GoldAccent)
                        }
                        IconButton(onClick = { viewModel.adminDeletePlan(plan.id) }) {
                            Icon(Icons.Default.Delete, "Delete Plan", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}
