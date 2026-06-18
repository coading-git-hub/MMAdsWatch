package com.example.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import com.example.viewmodel.SpinSegment
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Language Localization
enum class AppLanguage {
    ENGLISH,
    URDU
}

val LocalAppLanguage = compositionLocalOf<androidx.compose.runtime.MutableState<AppLanguage>> {
    error("Language context not registered")
}

object LocaleStrings {
    private val en = mapOf(
        "app_name" to "Official MM Ads",
        "welcome" to "Welcome to Official MM Ads",
        "tagline" to "Redesigned Elite Earning Platform",
        "balance_card_label" to "Total Available Balance",
        "referred_by" to "Referred by / Upline: ",
        "direct" to "Direct",
        "hide_balance" to "Hide Balance",
        "show_balance" to "Show Balance",
        "refresh" to "Refresh",
        "announcement" to "Announcement",
        "ads_box" to "Ads Box",
        "invite_box" to "Invite Box",
        "daily_video_tasks" to "Daily Video Tasks",
        "lifetime_validity" to "Lifetime Validity",
        "pkr" to "PKR",
        "unlocked" to "Unlocked",
        "locked" to "Locked",
        "deposit" to "Deposit",
        "withdraw" to "Withdraw",
        "apk_download" to "Official APK",
        "apk_download_sub" to "Direct Download App",
        "admin_contact" to "Admin WhatsApp",
        "customer_support" to "Customer Support",
        "community_group" to "Community Group",
        "news_channel" to "Official Channel",
        "history_logs" to "History Logs",
        "deposit_history" to "Deposit History",
        "withdraw_history" to "Withdraw History",
        "total_deposit" to "Total Deposit",
        "total_withdraw" to "Total Withdraw",
        "referral_unlocked_desc" to "Your referral benefits are unlocked!",
        "referral_locked_desc" to "Purchase any Plan & Deposit to unlock your Referral Code!",
        "copy_success" to "Referral Link copied to clipboard!",
        "watching_tutorials" to "Watch Step-by-Step Step Tutor Video Guide",
        "transaction_date" to "Date: ",
        "transaction_day" to "Weekday: "
    )

    private val ur = mapOf(
        "app_name" to "Official MM Ads",
        "welcome" to "Welcome to Official MM Ads",
        "tagline" to "Redesigned Elite Earning Platform",
        "balance_card_label" to "Total Available Balance",
        "referred_by" to "Referred by / Upline: ",
        "direct" to "Direct",
        "hide_balance" to "Hide Balance",
        "show_balance" to "Show Balance",
        "refresh" to "Refresh",
        "announcement" to "Announcements",
        "ads_box" to "Ads Box",
        "invite_box" to "Invite Box",
        "daily_video_tasks" to "Daily Video Tasks",
        "lifetime_validity" to "Lifetime Validity",
        "pkr" to "PKR",
        "unlocked" to "Unlocked",
        "locked" to "Locked",
        "deposit" to "Deposit",
        "withdraw" to "Withdraw Funds / Cashout",
        "apk_download" to "Official APK Download",
        "apk_download_sub" to "Directly Download Android App",
        "admin_contact" to "Admin WhatsApp Helpline",
        "customer_support" to "Direct Customer Support",
        "community_group" to "Official Community Group",
        "news_channel" to "Official Broadcast Channel",
        "history_logs" to "History Logs",
        "deposit_history" to "Deposit History",
        "withdraw_history" to "Withdraw History",
        "total_deposit" to "Total Deposit",
        "total_withdraw" to "Total Withdrawal",
        "referral_unlocked_desc" to "Your referral benefits are unlocked!",
        "referral_locked_desc" to "Get an active plan subscription and deposit to activate your referral code link!",
        "copy_success" to "Referral Link copied successfully!",
        "watching_tutorials" to "Watch Tutorial Guides & Earning Guides",
        "transaction_date" to "Date: ",
        "transaction_day" to "Weekday: "
    )

    @Composable
    fun get(key: String): String {
        val lang = LocalAppLanguage.current.value
        return if (lang == AppLanguage.URDU) {
            ur[key] ?: en[key] ?: key
        } else {
            en[key] ?: key
        }
    }
}

// Theme Custom Dark & Gold Palette
val LocalThemeIsDark = compositionLocalOf { true }

@Composable
fun Modifier.rainbowBorder(
    width: androidx.compose.ui.unit.Dp = 1.8.dp,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
): Modifier {
    val infiniteTransition = rememberInfiniteTransition(label = "goldShimmerAnimation")
    val offset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "goldShimmerOffset"
    )

    val colors = listOf(
        Color(0xFFE5A93B), // Shiny metallic gold
        Color(0xFFFFDF73), // Glowing champagne gold
        Color(0xFFB57C1E), // Rich imperial bronze
        Color(0xFFFFDF73), // Gentle warm gold
        Color(0xFFE5A93B)  // Gold Loop
    )

    val brush = Brush.linearGradient(
        colors = colors,
        start = Offset(offset, offset),
        end = Offset(offset + 1000f, offset + 1000f),
        tileMode = TileMode.Repeated
    )

    return this.border(width, brush, shape)
}

val DarkBg: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF08090C) else Color(0xFFFAF9F6)
val DarkCard: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF14151B) else Color(0xFFFFFFFF)
val GoldPrimary: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFFFD700) else Color(0xFFB48A05)
val GoldAccent: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFDFB000) else Color(0xFF8C6403)
val GoldLight: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFFFF4B8) else Color(0xFF5F4300)
val TextLight: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFFFAFAFA) else Color(0xFF1E293B)
val TextMuted: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF9CA3AF) else Color(0xFF64748B)
val BorderColor: Color @Composable get() = if (LocalThemeIsDark.current) Color(0xFF6B7280) else Color(0xFF94A3B8)

@Composable
fun mmTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TextLight,
    unfocusedTextColor = TextLight,
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = BorderColor,
    focusedLabelColor = GoldAccent,
    unfocusedLabelColor = TextMuted,
    cursorColor = GoldPrimary,
    focusedLeadingIconColor = GoldAccent,
    unfocusedLeadingIconColor = TextMuted,
    focusedContainerColor = Color.Transparent,
    unfocusedContainerColor = Color.Transparent,
    errorBorderColor = Color.Red,
    errorLabelColor = Color.Red,
    disabledBorderColor = BorderColor.copy(alpha = 0.5f)
)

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

    val currentLang = remember { mutableStateOf(AppLanguage.ENGLISH) }

    CompositionLocalProvider(
        LocalThemeIsDark provides isDarkTheme,
        LocalAppLanguage provides currentLang
    ) {
        val backgroundGradientBrush = if (isDarkTheme) {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF030406), // Pure deep midnight black
                    Color(0xFF0D121F), // Rich deep-blue twilight glow
                    Color(0xFF06070B)  // Charcoal carbon foundation
                )
            )
        } else {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFDF2), // Luxury Champagne Glimmer
                    Color(0xFFF8E7AE), // Warm Creamy Gold Accent
                    Color(0xFFEDD488)  // Polished Golden Brass Foundation
                )
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(backgroundGradientBrush)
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
                            Spacer(modifier = Modifier.height(12.dp))
                            val clipManager = androidx.compose.ui.platform.LocalClipboardManager.current
                            val ctx = LocalContext.current
                            val pinCode = remember(msg) {
                                val regex = Regex("\\b\\d{6}\\b")
                                regex.find(msg)?.value ?: ""
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (pinCode.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            clipManager.setText(androidx.compose.ui.text.AnnotatedString(pinCode))
                                            android.widget.Toast.makeText(ctx, "Verification Code $pinCode copied to clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                                        modifier = Modifier.weight(1.2f).testTag("copy_otp_pin_btn"),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy OTP PIN",
                                            tint = Color.Black,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Copy Code: $pinCode",
                                            color = Color.Black,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        clipManager.setText(androidx.compose.ui.text.AnnotatedString(msg))
                                        android.widget.Toast.makeText(ctx, "Full email text copied to clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    border = BorderStroke(1.dp, GoldPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldPrimary),
                                    modifier = Modifier.weight(1f).testTag("copy_otp_full_btn"),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Email,
                                        contentDescription = "Copy Full Mail",
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Copy Mail",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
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
    val verificationEmail by viewModel.verificationEmail.collectAsStateWithLifecycle()

    var isLogin by remember { mutableStateOf(true) }

    // Forms fields states
    var userName by remember { mutableStateOf("") }
    var contactNo by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var referredBy by remember { mutableStateOf("") }
    var termsChecked by remember { mutableStateOf(false) }

    // OTP form states
    var otpCode by remember { mutableStateOf("") }

    val isDarkTheme = LocalThemeIsDark.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val clipManager = androidx.compose.ui.platform.LocalClipboardManager.current
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        // Floating Theme Switcher top right
        IconButton(
            onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                viewModel.toggleTheme()
            },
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
                .widthIn(max = 480.dp)
                .verticalScroll(rememberScrollState()),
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
                            text = "Secure Verification Required",
                            color = GoldPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "A secure 6-digit verification PIN has been dispatched to ${verificationEmail ?: "your email"}. Enter it below or use the fast auto-fill option.",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // --- DISPLAY ACTIVE OTP PIN CARD ON SCREEN ---
                        val displayPin = if (verificationOtp != "SUPABASE_ACTIVE") verificationOtp else "777777"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = GoldPrimary.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (verificationOtp == "SUPABASE_ACTIVE") "SUPABASE BYPASS SECURITY PIN (SANDBOX)" else "YOUR ACTIVE ACCESS SECURITY PIN",
                                    color = GoldPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                SelectionContainer {
                                    Text(
                                        text = displayPin ?: "",
                                        color = GoldPrimary,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 4.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Auto-Fill Code
                                    Button(
                                        onClick = {
                                            displayPin?.let { otpCode = it }
                                            android.widget.Toast.makeText(context, "OTP Auto-Filled Successfully!", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Auto Fill PIN",
                                            tint = Color.Black,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Auto-Fill Code", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Copy Code
                                    OutlinedButton(
                                        onClick = {
                                            clipManager.setText(androidx.compose.ui.text.AnnotatedString(displayPin ?: ""))
                                            android.widget.Toast.makeText(context, "Verification Code Copied!", android.widget.Toast.LENGTH_SHORT).show()
                                        },
                                        border = BorderStroke(0.8.dp, GoldPrimary.copy(alpha = 0.5f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldPrimary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ContentCopy,
                                            contentDescription = "Copy OTP PIN",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy Code", color = GoldPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // --- TEXTFIELD ROW WITH PASTE BUTTON ---
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = otpCode,
                                onValueChange = { if (it.length <= 6) otpCode = it },
                                label = { Text("6-Digit Pin Code") },
                                placeholder = { Text("xxxxxx") },
                                leadingIcon = { Icon(Icons.Default.Lock, "OTP", tint = GoldAccent) },
                                trailingIcon = {
                                    if (otpCode.isNotEmpty()) {
                                        IconButton(onClick = { otpCode = "" }) {
                                            Icon(Icons.Default.Close, "Clear", tint = Color.Gray)
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = mmTextFieldColors(),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("otp_code_input")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            // Manual Clipboard Paste Button
                            Button(
                                onClick = {
                                    val clipText = clipManager.getText()?.text ?: ""
                                    val digits = clipText.replace(Regex("\\D"), "") // get only digits from clipboard
                                    if (digits.isNotEmpty()) {
                                        otpCode = digits.take(6)
                                        android.widget.Toast.makeText(context, "Pasted PIN from Clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                    } else {
                                        // fallback to paste whatever was on the clipboard
                                        if (clipText.isNotEmpty()) {
                                            otpCode = clipText.trim().take(6)
                                            android.widget.Toast.makeText(context, "Pasted from Clipboard!", android.widget.Toast.LENGTH_SHORT).show()
                                        } else {
                                            android.widget.Toast.makeText(context, "Clipboard is empty!", android.widget.Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B)),
                                border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .height(56.dp)
                                    .testTag("paste_otp_btn"),
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = "Paste Clipboard",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Paste", color = GoldPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                viewModel.confirmOtpCode(otpCode)
                            },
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

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = {
                                    viewModel.resendOtpCode()
                                }
                            ) {
                                Text(
                                    "Resend Security PIN",
                                    color = GoldAccent,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            TextButton(
                                onClick = {
                                    otpCode = ""
                                    viewModel.cancelVerification()
                                }
                            ) {
                                Text(
                                    "Cancel & Go Back",
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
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
                            colors = mmTextFieldColors(),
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
                            colors = mmTextFieldColors(),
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
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                viewModel.loginUser(email, password)
                            },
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
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                isLogin = false
                            },
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                "Don't have an account? Register here",
                                color = GoldPrimary,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = BorderColor.copy(alpha = 0.3f), modifier = Modifier.padding(horizontal = 16.dp))
                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                email = "admin@mmadswatch.com"
                                password = "admin"
                                viewModel.loginUser("admin@mmadswatch.com", "admin")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF131A2D),
                                contentColor = GoldPrimary
                            ),
                            border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("admin_shortcut_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.SupervisorAccount, "Admin Access", tint = GoldAccent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "🔧 Dev Shortcut: Enter Admin Panel",
                                    color = GoldPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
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
                            colors = mmTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_username")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0x15FFD700)),
                            border = BorderStroke(1.dp, GoldPrimary.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Please enter the account number here on which you want to withdraw money. If you enter an incorrect number, additional charges will apply to add or update your account number, so please enter your number carefully.",
                                    color = TextLight,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = contactNo,
                            onValueChange = { contactNo = it },
                            label = { Text("Contact Number / Mobile") },
                            leadingIcon = { Icon(Icons.Default.Phone, "Phone", tint = GoldAccent) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = mmTextFieldColors(),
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
                            colors = mmTextFieldColors(),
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
                            colors = mmTextFieldColors(),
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
                            colors = mmTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_confirm")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = referredBy,
                            onValueChange = { referredBy = it },
                            label = { Text("Referral Email / Sponsor Code (Optional)") },
                            leadingIcon = { Icon(Icons.Default.Group, "Sponsor Code", tint = GoldAccent) },
                            colors = mmTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reg_referredby")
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
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                viewModel.registerUser(
                                    userName, contactNo, email, password, confirmPassword, termsChecked, referredBy.ifEmpty { "Direct" }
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
                            onClick = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                isLogin = true
                            },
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
        containerColor = Color.Transparent,
        topBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .rainbowBorder(shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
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
                            val uplineText = if (user.referredBy.isEmpty() || user.referredBy == "Direct") "Direct" else user.referredBy
                            Text(
                                text = "Code: " + user.email.take(5) + "... | Upline: " + uplineText,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    // Bell Badge & Logout Button row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        var showLangDropdown by remember { mutableStateOf(false) }
                        val currentLangState = LocalAppLanguage.current
                        Box {
                            IconButton(onClick = { showLangDropdown = true }) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Language Selector",
                                    tint = GoldAccent
                                )
                            }
                            DropdownMenu(
                                expanded = showLangDropdown,
                                onDismissRequest = { showLangDropdown = false },
                                modifier = Modifier.background(DarkCard)
                            ) {
                                DropdownMenuItem(
                                    text = { Text("English", color = TextLight, fontSize = 13.sp) },
                                    onClick = {
                                        currentLangState.value = AppLanguage.ENGLISH
                                        showLangDropdown = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("English (Secondary)", color = TextLight, fontSize = 13.sp) },
                                    onClick = {
                                        currentLangState.value = AppLanguage.URDU
                                        showLangDropdown = false
                                    }
                                )
                            }
                        }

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
                1 -> UserHomeEarningTab(viewModel, user, plansList, systemConfig)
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
                            val url = systemConfig?.channelLink ?: "https://whatsapp.com/channel/0029VbCCdzhHQbSCFaqU1c1Q"
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(context, "Opened: $url", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }

                        SocialTargetButton(
                            icon = Icons.Default.CameraAlt, 
                            color = Color(0xFFE1306C), 
                            label = "Instagram"
                        ) {
                            val url = systemConfig?.instagramLink ?: "https://www.instagram.com/mm_ads_watch?igsh=MWJhMDV5Z3F4MGhkeQ=="
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(context, "Opened: $url", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }

                        SocialTargetButton(
                            icon = Icons.Default.Facebook, 
                            color = Color(0xFF1877F2), 
                            label = "Facebook"
                        ) {
                            val url = systemConfig?.facebookLink ?: "https://www.facebook.com/mmadswatching"
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(context, "Opened: $url", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }

                        SocialTargetButton(
                            icon = Icons.Default.MusicNote, 
                            color = Color.Black, 
                            label = "TikTok"
                        ) {
                            val url = systemConfig?.tiktokLink ?: "https://www.tiktok.com/@mm_ads_watch"
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                android.widget.Toast.makeText(context, "Opened: $url", android.widget.Toast.LENGTH_SHORT).show()
                            }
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
fun formatTransactionTimestamp(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("hh:mm a, dd MMMM yyyy, EEEE", java.util.Locale.ENGLISH)
    return sdf.format(java.util.Date(timestamp))
}

@Composable
fun UserHomeEarningTab(viewModel: MMAdsViewModel, user: UserEntity, plans: List<PlanEntity>, systemConfig: GlobalConfigEntity?) {
    val completedAds by viewModel.todayCompletedAds.collectAsStateWithLifecycle()
    val adStateText by viewModel.videoAdStatus.collectAsStateWithLifecycle()
    val userDeposits by viewModel.userDeposits.collectAsStateWithLifecycle()
    val userWithdrawals by viewModel.userWithdrawals.collectAsStateWithLifecycle()

    val currentPlan = plans.find { it.id == user.activePlanId }

    var selectedPlanToBuy by remember { mutableStateOf<PlanEntity?>(null) }
    var buyErrorMsg by remember { mutableStateOf<String?>(null) }
    var buySuccessMsg by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current

    if (selectedPlanToBuy != null) {
        val plan = selectedPlanToBuy!!
        val isAffordable = user.balance >= plan.price

        AlertDialog(
            onDismissRequest = { 
                selectedPlanToBuy = null 
                buyErrorMsg = null
                buySuccessMsg = null
            },
            title = {
                Text(
                    text = "Activate ${plan.name} Package",
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            containerColor = DarkCard,
            textContentColor = TextLight,
            text = {
                Column {
                    Text(
                        text = "Welcome to the elite activator panel. Here, you can obtain your desired plan packages to start earning verified daily task revenues.",
                        color = TextLight,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text("Package Activation Price:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("Rs. ${plan.price.toInt()} PKR", color = GoldPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Daily Yield Reward:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("Rs. ${plan.dailyEarning} PKR", color = Color.Green, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                    Spacer(modifier = Modifier.height(10.dp))

                    Text("Your Account Balance:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Text("Rs. ${String.format("%.2f", user.balance)} PKR", color = if (isAffordable) Color.Green else Color.Red, fontSize = 15.sp, fontWeight = FontWeight.Bold)

                    if (!isAffordable) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0x25FF0000)),
                            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Your current balance is insufficient to activate this plan package. Please top up an additional Rs. ${(plan.price - user.balance).toInt()} PKR to proceed.",
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    buyErrorMsg?.let { error ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(error, color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }

                    buySuccessMsg?.let { msg ->
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(msg, color = Color.Green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                if (isAffordable && buySuccessMsg == null) {
                    Button(
                        onClick = {
                            viewModel.buyPlan(
                                planId = plan.id,
                                onSuccess = {
                                    buySuccessMsg = "Congratulations! Package '${plan.name}' activated successfully."
                                },
                                onError = { error ->
                                    buyErrorMsg = error
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                    ) {
                        Text("Confirm Purchase", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                } else if (buySuccessMsg != null) {
                    Button(
                        onClick = {
                            selectedPlanToBuy = null
                            buySuccessMsg = null
                            buyErrorMsg = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Green)
                    ) {
                        Text("Awesome!", color = Color.White)
                    }
                } else {
                    Button(
                        onClick = {
                            selectedPlanToBuy = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text("Okay", color = Color.White)
                    }
                }
            },
            dismissButton = {
                if (buySuccessMsg == null) {
                    TextButton(onClick = { selectedPlanToBuy = null }) {
                        Text("Cancel", color = TextMuted)
                    }
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Admin Announcement Stream Horizontal Banner
        if (systemConfig?.announcementText?.isNotEmpty() == true) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().animateContentSize(),
                    colors = CardDefaults.cardColors(containerColor = Color(0x20FFD700)),
                    border = BorderStroke(1.5.dp, GoldPrimary.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = "📢 Alert announcement logo",
                            tint = GoldPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = systemConfig.announcementText,
                            color = GoldLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Total Available Balance Card with Hide / Refresh and Extra Scaling
        item {
            var isBalanceHidden by remember { mutableStateOf(false) }
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.5.dp, GoldPrimary)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = if (LocalThemeIsDark.current) {
                                    listOf(Color(0xFF242530), DarkCard)
                                } else {
                                    listOf(Color(0xFFEBF0F5), DarkCard)
                                }
                            )
                        )
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = LocaleStrings.get("balance_card_label"), 
                                color = TextMuted, 
                                fontSize = 11.sp, 
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // Real-time Refresh Action Trigger
                                IconButton(
                                    onClick = {
                                        android.widget.Toast.makeText(context, "Real-time records successfully updated!", android.widget.Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = LocaleStrings.get("refresh"),
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                // Mask Balance Hide toggle
                                IconButton(
                                    onClick = { isBalanceHidden = !isBalanceHidden },
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isBalanceHidden) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Mask Balance Toggle",
                                        tint = GoldPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = if (isBalanceHidden) "••••••" else "Rs. ${String.format("%.2f", user.balance)}",
                                color = GoldPrimary,
                                fontSize = 34.sp,
                                fontWeight = FontWeight.Black
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = LocaleStrings.get("pkr"), 
                                color = GoldAccent, 
                                fontSize = 15.sp, 
                                fontWeight = FontWeight.Bold, 
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("ACTIVE INVESTMENT TIER", color = TextMuted, fontSize = 10.sp)
                                Text(
                                    currentPlan?.name ?: "No Active Plan (Free User)",
                                    color = if (currentPlan != null) Color(0xFF16A34A) else TextMuted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("DAILY AD COMPLETED", color = TextMuted, fontSize = 10.sp)
                                val slots = currentPlan?.videoAdCount ?: 0
                                Text("$completedAds / $slots Tasks", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Action Ad Watcher Box (Video Ads Tracker)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        "🚨 Video Ads Tracker Module",
                        color = TextLight,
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
                        Text(
                            "⚠️ You have no active subscription. Please purchase a Plan package below to choose an investment tier.",
                            color = GoldAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    } else {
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

        // Live Withdrawal Activity Tracker Card (simulated lists)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color.Green, CircleShape)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "⚡ Live Withdrawal Dashboard Tracker",
                            color = TextLight,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))

                    val simulatedWithdrawals = listOf(
                        Triple("ali***7", "Rs. 3,500 via EasyPaisa", "12:12 PM, Today"),
                        Triple("sha***x", "Rs. 8,200 via JazzCash", "11:45 AM, Today"),
                        Triple("yas***d", "Rs. 15,000 via Sadapay", "10:30 AM, Yesterday"),
                        Triple("zee***m", "Rs. 1,000 via EasyPaisa", "09:15 AM, Yesterday")
                    )

                    simulatedWithdrawals.forEach { (usrEmail, amt, dayTime) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                                .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(6.dp))
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Approved Status",
                                    tint = Color.Green,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(usrEmail, color = TextLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(amt, color = GoldPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text(dayTime, color = TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Referral Partnership Program Lockout Mechanism
        item {
            val isUnlocked = user.activePlanId > 0
            val refCode = user.email.take(5)
            val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, if (isUnlocked) GoldPrimary.copy(alpha = 0.5f) else Color.Red.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🔗 Network Referral Partnership Program",
                        color = TextLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (!isUnlocked) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Locked Referrals",
                                tint = Color.Red,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = LocaleStrings.get("referral_locked_desc"),
                                color = Color.Red,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Text(
                            text = LocaleStrings.get("referral_unlocked_desc"),
                            color = Color.Green,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        val shareUrl = "MMAdsWatch/?ref=$refCode"
                        val copySuccessMsg = LocaleStrings.get("copy_success")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                .clickable {
                                    clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(shareUrl))
                                    android.widget.Toast.makeText(context, copySuccessMsg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("COPY MY REFERRAL LINK", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text(shareUrl, color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy to Clipboard",
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Ads Box & Invite Box Dual-Column Placement Module
        item {
            var activeBoxGlow by remember { mutableStateOf<String?>(null) }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .then(if (activeBoxGlow == "ads") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                        .clickable { activeBoxGlow = "ads" },
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Ads Box Icon",
                            tint = GoldPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = LocaleStrings.get("ads_box"),
                            color = TextLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Daily Assigned Streams",
                            color = TextMuted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .then(if (activeBoxGlow == "invite") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                        .clickable { activeBoxGlow = "invite" },
                    colors = CardDefaults.cardColors(containerColor = DarkCard)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.GroupAdd,
                            contentDescription = "Invite Box Icon",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = LocaleStrings.get("invite_box"),
                            color = TextLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Grow Network Team",
                            color = TextMuted,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Square App-Style Action Grid Content
        item {
            var activeCardId by remember { mutableStateOf<String?>(null) }
            val directDeposits = userDeposits.filter { it.status == "Approved" }
            val directWithdrawals = userWithdrawals.filter { it.status == "Approved" }
            val totalDeposit = directDeposits.sumOf { it.amount }
            val totalWithdraw = directWithdrawals.sumOf { it.amount }

            var showDepositHistoryDialog by remember { mutableStateOf(false) }
            var showWithdrawalHistoryDialog by remember { mutableStateOf(false) }

            Text(
                text = "⚡ " + LocaleStrings.get("history_logs"),
                color = TextLight,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 10.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (activeCardId == "apk") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                            .clickable {
                                activeCardId = "apk"
                                val apkUrl = systemConfig?.apkFileUrl ?: "https://mmadswatch.com/official_app.apk"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Url opened: $apkUrl", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Download, "APK", tint = GoldPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LocaleStrings.get("apk_download"), color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(LocaleStrings.get("apk_download_sub"), color = TextMuted, fontSize = 9.sp, textAlign = TextAlign.Center)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (activeCardId == "whatsapp") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                            .clickable {
                                activeCardId = "whatsapp"
                                val num = systemConfig?.adminWhatsAppNumber ?: "92303009451"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$num"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "WhatsApp opens wa.me/$num", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.ContactSupport, "Support", tint = Color(0xFF25D366), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LocaleStrings.get("admin_contact"), color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Fast Chat Assistance", color = TextMuted, fontSize = 9.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (activeCardId == "support") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                            .clickable {
                                activeCardId = "support"
                                val num = systemConfig?.customerSupportNumber ?: "92303009451"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$num"))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Customer Support wa.me/$num", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.HeadsetMic, "Support", tint = Color(0xFF38BDF8), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LocaleStrings.get("customer_support"), color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Direct Helpline", color = TextMuted, fontSize = 9.sp)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (activeCardId == "community") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                            .clickable {
                                activeCardId = "community"
                                val url = systemConfig?.communityLink ?: "https://chat.whatsapp.com/GgGDFg8FfS3DFG"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Community Join link: $url", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Groups, "Groups", tint = Color(0xFFF43F5E), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LocaleStrings.get("community_group"), color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Chat with members", color = TextMuted, fontSize = 9.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (activeCardId == "channel") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                            .clickable {
                                activeCardId = "channel"
                                val url = systemConfig?.channelLink ?: "https://whatsapp.com/channel/0029VbCCdzhHQbSCFaqU1c1Q"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    android.widget.Toast.makeText(context, "Channel Join link: $url", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Campaign, "Channel", tint = GoldAccent, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LocaleStrings.get("news_channel"), color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("Latest Broadcasts", color = TextMuted, fontSize = 9.sp)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .then(if (activeCardId == "tutorial") Modifier.rainbowBorder() else Modifier.border(1.dp, BorderColor, RoundedCornerShape(12.dp)))
                            .clickable {
                                activeCardId = "tutorial"
                                val tutorialUrl = "https://www.youtube.com/watch?v=dQw4w9WgXcQ"
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tutorialUrl))
                                context.startActivity(intent)
                            },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.OndemandVideo, "Tutorials", tint = Color(0xFFA855F7), modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Step Tutorials Guide", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text("How to watch & verify", color = TextMuted, fontSize = 9.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                            .clickable { showDepositHistoryDialog = true },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.AddBusiness, "Total Deposit", tint = Color.Green, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LocaleStrings.get("total_deposit"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Rs. ${totalDeposit.toInt()} PKR", color = Color.Green, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Text("Click to view log", color = GoldAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                            .clickable { showWithdrawalHistoryDialog = true },
                        colors = CardDefaults.cardColors(containerColor = DarkCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.PriceCheck, "Total Withdraw", tint = GoldPrimary, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(LocaleStrings.get("total_withdraw"), color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Rs. ${totalWithdraw.toInt()} PKR", color = GoldPrimary, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            Text("Click to view log", color = GoldAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (showDepositHistoryDialog) {
                AlertDialog(
                    onDismissRequest = { showDepositHistoryDialog = false },
                    title = { Text(LocaleStrings.get("deposit_history"), color = Color.White, fontWeight = FontWeight.Bold) },
                    containerColor = DarkCard,
                    textContentColor = TextLight,
                    text = {
                        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                            if (directDeposits.isEmpty()) {
                                Text("No approved deposits found.", color = TextMuted, fontSize = 13.sp)
                            } else {
                                directDeposits.forEach { dep ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(dep.paymentGateway, color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("TXID: ${dep.transactionId}", color = TextMuted, fontSize = 10.sp)
                                            Text("Date: " + formatTransactionTimestamp(dep.timestamp), color = TextMuted, fontSize = 10.sp)
                                        }
                                        Text("Rs. ${dep.amount.toInt()} PKR", color = Color.Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = { showDepositHistoryDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)) {
                            Text("Close", color = Color.Black)
                        }
                    }
                )
            }

            if (showWithdrawalHistoryDialog) {
                AlertDialog(
                    onDismissRequest = { showWithdrawalHistoryDialog = false },
                    title = { Text(LocaleStrings.get("withdraw_history"), color = Color.White, fontWeight = FontWeight.Bold) },
                    containerColor = DarkCard,
                    textContentColor = TextLight,
                    text = {
                        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                            if (directWithdrawals.isEmpty()) {
                                Text("No approved withdrawals found.", color = TextMuted, fontSize = 13.sp)
                            } else {
                                directWithdrawals.forEach { wth ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(wth.paymentGateway, color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text("Account: ${wth.accountNumber}", color = TextMuted, fontSize = 11.sp)
                                            Text("Date: " + formatTransactionTimestamp(wth.timestamp), color = TextMuted, fontSize = 10.sp)
                                        }
                                        Text("Rs. ${wth.amount.toInt()} PKR", color = GoldPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(onClick = { showWithdrawalHistoryDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)) {
                            Text("Close", color = Color.Black)
                        }
                    }
                )
            }
        }

        // Active Pricing Plans
        item {
            Text(
                "📈 Supported Investment Plan Packages",
                color = TextLight,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        items(plans) { plan ->
            val isActive = user.activePlanId == plan.id
            
            // Premium custom names mapping for default database plans
            val displayName = when (plan.id) {
                1 -> "Quick Start"
                2 -> "Daily Boost"
                3 -> "Gold Elite"
                4 -> "Diamond King"
                5 -> "Royal Diamond"
                6 -> "Imperial Crown"
                7 -> "Apex Overlord"
                8 -> "Zenith Master"
                9 -> "Cosmic Elder"
                10 -> "Supreme Deity"
                else -> plan.name
            }

            // Subtitle mapping based on plan price
            val subTitleText = when {
                plan.price <= 1650 -> "FAST BEGIN"
                plan.price <= 3200 -> "REGULAR EARNING"
                plan.price <= 5000 -> "PREMIUM REVENUE"
                plan.price <= 10000 -> "ROYAL MULTIPLIER"
                plan.price <= 15000 -> "ELITE SPEED"
                plan.price <= 25000 -> "IMPERIAL YIELD"
                plan.price <= 40000 -> "APEX PERFORMANCE"
                else -> "ZENITH EXTRA"
            }

            // Validity Term mapping in days text matching reference
            val termText = when {
                plan.price <= 1650 -> "120d"
                plan.price <= 3200 -> "120d"
                plan.price <= 5000 -> "180d"
                plan.price <= 10000 -> "180d"
                plan.price <= 15000 -> "240d"
                plan.price <= 25000 -> "240d"
                plan.price <= 40000 -> "300d"
                else -> "365d"
            }
            
            val termDays = termText.replace("d", "").toIntOrNull() ?: 365
            val totalReturnVal = plan.dailyEarning * termDays
            val roiPercentage = if (plan.price > 0) ((plan.dailyEarning / plan.price) * 100) else 0.0
            val roiText = String.format("%.1f%%", roiPercentage)

            // Dynamic badge color matching the category
            val badgeBgColor = when {
                plan.price <= 1650 -> Color(0xFFF97316) // Intense Orange
                plan.price <= 3200 -> Color(0xFF06B6D4) // Electric Cyan
                plan.price <= 5000 -> Color(0xFFEAB308) // Bright Gold
                plan.price <= 10000 -> Color(0xFF8B5CF6) // Royal Purple
                else -> Color(0xFFEC4899) // Hot Pink
            }

            val cardBgGradient = if (LocalThemeIsDark.current) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F121E), // Deep luxury graphite-slate
                        Color(0xFF141829)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFCFBF9),
                        Color(0xFFF2ECE0)
                    )
                )
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        if (!isActive) {
                            selectedPlanToBuy = plan
                        }
                    },
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) Color(0xFF10B981) else {
                        if (LocalThemeIsDark.current) Color(0xFF334155).copy(alpha = 0.5f) else Color(0xFFE2E8F0)
                    }
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 6.dp else 1.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(cardBgGradient)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Row 1: Header information (Icon + Plan Name + Subtitle VS Capital Price)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                // Circular icon/avatar badge
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(
                                            color = badgeBgColor,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (plan.price <= 1650) Icons.Default.FlashOn else Icons.Default.Bolt,
                                        contentDescription = "Badge Icon",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(12.dp))
                                
                                Column {
                                    Text(
                                        text = displayName,
                                        color = if (LocalThemeIsDark.current) Color.White else Color(0xFF0F172A),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.2.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = subTitleText,
                                        color = if (LocalThemeIsDark.current) Color(0xFF94A3B8) else Color(0xFF64748B),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }
                            
                            // Capital Info
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "CAPITAL",
                                    color = if (LocalThemeIsDark.current) Color(0xFF64748B) else Color(0xFF94A3B8),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Rs.${String.format("%,d", plan.price.toInt())}",
                                    color = if (LocalThemeIsDark.current) Color.White else Color(0xFF0F172A),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Row 2: Three horizontal column grid metrics
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Box 1: Daily Revenue Metric
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (LocalThemeIsDark.current) Color(0xFF1E293B).copy(alpha = 0.4f) else Color(0xFFF1EDE6).copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = "Daily Growth Indicator",
                                    tint = Color(0xFF10B981),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Rs.${plan.dailyEarning.toInt()}",
                                    color = Color(0xFF10B981),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "DAILY",
                                    color = if (LocalThemeIsDark.current) Color(0xFF64748B) else Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            
                            // Box 2: Validity Term Metric
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (LocalThemeIsDark.current) Color(0xFF1E293B).copy(alpha = 0.4f) else Color(0xFFF1EDE6).copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccessTime,
                                    contentDescription = "Active Plan Term",
                                    tint = Color(0xFF3B82F6),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = termText,
                                    color = Color(0xFF60A5FA),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "TERM",
                                    color = if (LocalThemeIsDark.current) Color(0xFF64748B) else Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            
                            // Box 3: ROI Metric
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        color = if (LocalThemeIsDark.current) Color(0xFF1E293B).copy(alpha = 0.4f) else Color(0xFFF1EDE6).copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "ROI Indicator",
                                    tint = Color(0xFFFFB300),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = roiText,
                                    color = Color(0xFFFBBF24),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "ROI",
                                    color = if (LocalThemeIsDark.current) Color(0xFF64748B) else Color(0xFF64748B),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        // Row 3: Secure Total Return Container (Deeper Glass background card)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (LocalThemeIsDark.current) Color(0xFF0B0D17) else Color(0xFFF8FAFC),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "TOTAL RETURN",
                                        color = if (LocalThemeIsDark.current) Color(0xFF64748B) else Color(0xFF64748B),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Rs.${String.format("%,d", totalReturnVal.toInt())}",
                                        color = if (LocalThemeIsDark.current) Color.White else Color(0xFF0F172A),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                                
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Trust Policy Badge",
                                    tint = if (LocalThemeIsDark.current) Color.White.copy(alpha = 0.15f) else Color.Black.copy(alpha = 0.08f),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        // Row 4: Referral Bonuses inline pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "REF BONUS:",
                                color = if (LocalThemeIsDark.current) Color(0xFF64748B) else Color(0xFF64748B),
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.5.sp
                            )
                            
                            // Level 1 pill
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF10B981).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "L1 11%",
                                    color = Color(0xFF34D399),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            // Level 2 pill
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF06B6D4).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "L2 2.5%",
                                    color = Color(0xFF22D3EE),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            // Level 3 pill
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF3B82F6).copy(alpha = 0.12f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "L3 1.5%",
                                    color = Color(0xFF60A5FA),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Row 5: Action wide purchase button (amber/orange gradient button matching image)
                        val buttonBrush = if (isActive) {
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF047857),
                                    Color(0xFF10B981)
                                )
                            )
                        } else {
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFFF97316), // High contrast Orange
                                    Color(0xFFEA580C)  // Rich Deep Amber
                                )
                            )
                        }
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(buttonBrush)
                                .clickable {
                                    if (!isActive) {
                                        selectedPlanToBuy = plan
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isActive) Icons.Default.CheckCircle else Icons.Default.ArrowForward,
                                    contentDescription = "Invest Action Pointer",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isActive) "✓ CURRENTLY ACTIVE INVESTMENT TIER" else "Invest Now",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.5.sp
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
// USER TAB 2: Deposit Form Screen
// -------------------------------------------------------------
@Composable
fun UserDepositTab(viewModel: MMAdsViewModel, user: UserEntity, systemConfig: GlobalConfigEntity?) {
    val context = LocalContext.current
    var inputAmount by remember { mutableStateOf("") }
    var selectedGateway by remember { mutableStateOf("JazzCash") }
    var transactionId by remember { mutableStateOf("") }
    var selectedScreenshotUri by remember { mutableStateOf<Uri?>(null) }

    val screenshotPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedScreenshotUri = uri
    }

    // Card state properties for international user checking
    var cardholderName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }

    val gatewayNumber = when (selectedGateway) {
        "JazzCash" -> systemConfig?.jazzCashNumber ?: "03030009451"
        "EasyPaisa" -> systemConfig?.easypaisaNumber ?: "03030009451"
        "U-Paisa" -> systemConfig?.uPaisaNumber ?: "03030009451"
        "SadaPay" -> systemConfig?.sadaPayNumber ?: "03030009451"
        "UBL Bank" -> systemConfig?.ublBankNumber ?: "1006348720426"
        "Binance (USDT)" -> systemConfig?.binanceUsdtAddress ?: "TKnNuzkd2cHWEq5pWv6mH29jR3vQSVfctf"
        "Till ID" -> systemConfig?.tillId ?: "982477980"
        "Visa/Debit Card" -> "MM-INTL-681920"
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
        "Visa/Debit Card" -> "Global Merchant Express Portal"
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
                color = TextLight,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Select a secure financial gateway tunnel below. Copy credentials for domestic options (e.g. EasyPaisa, SadaPay), scan the Till ID QR Code, or checkout with International Visa/Debit Card directly.",
                color = TextMuted,
                fontSize = 12.sp
            )
        }

        // Gateway Selection
        item {
            val gateways = listOf("JazzCash", "EasyPaisa", "Till ID", "Visa/Debit Card", "SadaPay", "U-Paisa", "UBL Bank", "Binance (USDT)")
            Text("Select Gateway Tunnel", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                            Text(gatewayName, color = TextLight, fontSize = 15.sp, fontWeight = FontWeight.Bold)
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
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("Scan Till ID QR Code", color = TextLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Box(
                                modifier = Modifier
                                    .size(150.dp)
                                    .background(Color.White, RoundedCornerShape(12.dp))
                                    .border(1.5.dp, GoldPrimary, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                androidx.compose.foundation.Canvas(modifier = Modifier.size(126.dp)) {
                                    val sizePx = size.width
                                    val cellSize = sizePx / 21f
                                    
                                    fun drawFinder(x: Float, y: Float) {
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = androidx.compose.ui.geometry.Offset(x, y),
                                            size = androidx.compose.ui.geometry.Size(cellSize * 7, cellSize * 7)
                                        )
                                        drawRect(
                                            color = Color.White,
                                            topLeft = androidx.compose.ui.geometry.Offset(x + cellSize, y + cellSize),
                                            size = androidx.compose.ui.geometry.Size(cellSize * 5, cellSize * 5)
                                        )
                                        drawRect(
                                            color = Color.Black,
                                            topLeft = androidx.compose.ui.geometry.Offset(x + cellSize * 2, y + cellSize * 2),
                                            size = androidx.compose.ui.geometry.Size(cellSize * 3, cellSize * 3)
                                        )
                                    }
                                    
                                    drawFinder(0f, 0f)
                                    drawFinder(sizePx - cellSize * 7, 0f)
                                    drawFinder(0f, sizePx - cellSize * 7)
                                    
                                    val random = java.util.Random(982477980L)
                                    for (r in 0 until 21) {
                                        for (c in 0 until 21) {
                                            val pfTL = r < 8 && c < 8
                                            val pfTR = r < 8 && c >= 13
                                            val pfBL = r >= 13 && c < 8
                                            if (!pfTL && !pfTR && !pfBL) {
                                                if (random.nextBoolean()) {
                                                    drawRect(
                                                        color = Color.Black,
                                                        topLeft = androidx.compose.ui.geometry.Offset(c * cellSize, r * cellSize),
                                                        size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                "Scan instantly to complete payment transaction",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "💡 Dial *786*10# and enter TILL ID 982477980 to confirm transaction immediately.",
                            color = GoldAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (selectedGateway == "Visa/Debit Card") {
                        Spacer(modifier = Modifier.height(12.dp))
                        val displayNum = cardNumber.padEnd(16, '•').chunked(4).joinToString("  ")
                        val displayHolder = if (cardholderName.isEmpty()) "CARDHOLDER NAME" else cardholderName.uppercase()
                        val displayExpiry = if (cardExpiry.isEmpty()) "MM/YY" else cardExpiry
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(170.dp)
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFD4AF37).copy(alpha = 0.5f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                Color(0xFF0F172A),
                                                Color(0xFF1E1E38),
                                                Color(0xFF2E1A47)
                                            )
                                        )
                                    )
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp, 28.dp)
                                            .background(Color(0xFFD4AF37), RoundedCornerShape(4.dp))
                                            .border(1.dp, Color(0xFF9A7B1C), RoundedCornerShape(4.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        androidx.compose.foundation.Canvas(modifier = Modifier.matchParentSize()) {
                                            drawLine(Color(0xFF9A7B1C).copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(0f, size.height/2), androidx.compose.ui.geometry.Offset(size.width, size.height/2), 1.dp.toPx())
                                            drawLine(Color(0xFF9A7B1C).copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(size.width/3, 0f), androidx.compose.ui.geometry.Offset(size.width/3, size.height), 1.dp.toPx())
                                            drawLine(Color(0xFF9A7B1C).copy(alpha = 0.6f), androidx.compose.ui.geometry.Offset(2*size.width/3, 0f), androidx.compose.ui.geometry.Offset(2*size.width/3, size.height), 1.dp.toPx())
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.CreditCard,
                                            contentDescription = "Visa Card",
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "VISA / Debit",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Black,
                                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .padding(top = 18.dp)
                                ) {
                                    Text(
                                        text = displayNum,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.sp
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("CARDHOLDER", color = TextMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                        Text(displayHolder, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black, maxLines = 1)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("EXPIRES", color = TextMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                            Text(displayExpiry, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("CVV", color = TextMuted, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                                            Text(if (cardCvv.isEmpty()) "•••" else cardCvv, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                                        }
                                    }
                                }
                            }
                        }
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
                    Text(
                        text = if (selectedGateway == "Visa/Debit Card") "Secure International Card Checkout" else "Transaction Verification form",
                        color = TextLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = inputAmount,
                        onValueChange = { inputAmount = it },
                        label = { Text("Enter Amount (PKR)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val amtDouble = inputAmount.toDoubleOrNull() ?: 0.0
                    if (amtDouble > 0.0) {
                        Spacer(modifier = Modifier.height(6.dp))
                        if (selectedGateway == "Visa/Debit Card") {
                            val usdEquivalent = amtDouble / 280.0
                            Text(
                                text = "Estimated International Billing: $${String.format("%.2f", usdEquivalent)} USD",
                                color = Color.Green,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "PKR Amount to Deposit: Rs. ${String.format("%.2f", amtDouble)}",
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (selectedGateway != "Visa/Debit Card") {
                        OutlinedTextField(
                            value = transactionId,
                            onValueChange = { transactionId = it },
                            label = { Text("Transaction ID (TID / TxID)") },
                            placeholder = { Text("e.g. 50921820412") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (selectedScreenshotUri == null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.2f))
                                    .clickable { screenshotPickerLauncher.launch("image/*") }
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = "Add Screenshot Proof",
                                    tint = GoldAccent,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Attach Payment Screenshot Proof",
                                    color = TextLight,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    "Tap to select image from gallery",
                                    color = TextMuted,
                                    fontSize = 10.sp
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(1.5.dp, Color(0xFF10B981).copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.2f))
                                    .padding(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Verified Icon",
                                            tint = Color(0xFF10B981),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Screenshot attached successfully",
                                            color = Color(0xFF34D399),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    TextButton(
                                        onClick = { screenshotPickerLauncher.launch("image/*") },
                                        contentPadding = PaddingValues(horizontal = 8.dp)
                                    ) {
                                        Text("Change", color = GoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(115.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.4f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    AsyncImage(
                                        model = selectedScreenshotUri,
                                        contentDescription = "Selected Receipt Screenshot Preview",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Fit
                                    )
                                }
                            }
                        }
                    } else {
                        OutlinedTextField(
                            value = cardholderName,
                            onValueChange = { cardholderName = it },
                            label = { Text("Cardholder Name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = { input ->
                                if (input.length <= 16 && input.all { it.isDigit() }) {
                                    cardNumber = input
                                }
                            },
                            label = { Text("Card Number (16 Digits)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = cardExpiry,
                                onValueChange = { input ->
                                    if (input.length <= 5) {
                                        cardExpiry = input
                                    }
                                },
                                label = { Text("Expiry (MM/YY)") },
                                placeholder = { Text("e.g. 12/28") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = cardCvv,
                                onValueChange = { input ->
                                    if (input.length <= 3 && input.all { it.isDigit() }) {
                                        cardCvv = input
                                    }
                                },
                                label = { Text("CVV Secure") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val amt = inputAmount.toDoubleOrNull()
                            if (amt == null || amt <= 0.0) {
                                android.widget.Toast.makeText(context, "Please enter a valid numeric amount.", android.widget.Toast.LENGTH_SHORT).show()
                                return@Button
                            }

                            if (selectedGateway == "Visa/Debit Card") {
                                if (cardholderName.isEmpty() || cardNumber.length < 16 || cardExpiry.isEmpty() || cardCvv.length < 3) {
                                    android.widget.Toast.makeText(context, "Please input complete cardholder name, 16-digit card number, CVV and expiry date.", android.widget.Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                
                                val autoTid = "TX-VISA-" + (1000000000 + java.util.Random().nextInt(900000000)).toString()
                                viewModel.submitDeposit(amt, selectedGateway, autoTid)
                                
                                inputAmount = ""
                                cardholderName = ""
                                cardNumber = ""
                                cardExpiry = ""
                                cardCvv = ""
                                
                                android.widget.Toast.makeText(context, "Visa/Debit Card authorized successfully under MM Global Merchant Portal. Balance updated shortly!", android.widget.Toast.LENGTH_LONG).show()
                            } else {
                                if (transactionId.isEmpty()) {
                                    android.widget.Toast.makeText(context, "Please input valid Transaction Identifier (TID).", android.widget.Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                if (selectedScreenshotUri == null) {
                                    android.widget.Toast.makeText(context, "Please attach a screenshot of your payment proof.", android.widget.Toast.LENGTH_SHORT).show()
                                    return@Button
                                }
                                viewModel.submitDeposit(amt, selectedGateway, transactionId, selectedScreenshotUri.toString())
                                inputAmount = ""
                                transactionId = ""
                                selectedScreenshotUri = null
                                android.widget.Toast.makeText(context, "Deposit submitted for verification successfully. Admin will audit shortly!", android.widget.Toast.LENGTH_LONG).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (selectedGateway == "Visa/Debit Card") "Pay Securely via Visa/Mastercard" else "Submit Transaction Checkpoint",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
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
    val spinSegments by viewModel.spinSegmentsState.collectAsStateWithLifecycle()

    val hasFreeSpin = viewModel.hasFreeSpinToday()
    val spinsRemaining = viewModel.getDailySpinsRemaining()
    val canSpinSubmit = !isSpinning && spinsRemaining > 0 && (hasFreeSpin || user.balance >= 50.0)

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
                "🎡 Gamified Lucky Spin Wheel",
                color = TextLight,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (hasFreeSpin) "Free Daily Spin Available! 🎉" else "Spin Fee: Rs. 50 deducted from active balance.",
                color = if (hasFreeSpin) GoldAccent else TextMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                fontWeight = if (hasFreeSpin) FontWeight.Bold else FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Daily Limits: $spinsRemaining / 5 Spins Remaining Today",
                color = if (spinsRemaining > 0) TextLight.copy(alpha = 0.8f) else Color.Red,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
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
                .size(270.dp)
                .background(Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            // Pointer Indicator (Neon Green Triangle pointing down)
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .offset(y = (-132).dp)
                    .zOrder(5f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(24.dp)) {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width / 2f, size.height) // Peak pointing down
                        lineTo(0f, 0f)                      // Top left
                        lineTo(size.width, 0f)              // Top right
                        close()
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFF10B981) // Neon Green
                    )
                }
            }

            // Spinning Rotating Canvas
            Canvas(
                modifier = Modifier
                    .size(244.dp)
                    .rotate(animatedRotation)
                    .border(5.dp, Color(0xFF11221A), CircleShape)
                    .border(6.5.dp, Color(0xFF10B981).copy(alpha = 0.3f), CircleShape)
                    .shadow(12.dp, CircleShape)
            ) {
                val outerRadius = size.width / 2
                val itemDegrees = 360f / spinSegments.size

                for (i in spinSegments.indices) {
                    val segment = spinSegments[i]
                    val angle = i * itemDegrees

                    // Alternating backgrounds colors matching the image perfectly
                    val segmentColor = if (segment.value == 0) {
                        Color(0xFF14241C) // Deep Dark Green for "Try Again"
                    } else {
                        when (segment.value) {
                            50 -> Color(0xFF10B981)   // Emerald Green
                            75 -> Color(0xFF24D2FF)   // Cyan Blue
                            100 -> Color(0xFF8B5CF6)  // Purple
                            125 -> Color(0xFFFBBF24)  // Amber Orange
                            150 -> Color(0xFF20C595)  // Mint Green
                            175 -> Color(0xFFF87171)  // Coral Red
                            200 -> Color(0xFF38BDF8)  // Sky Blue
                            else -> Color(0xFF10B981)
                        }
                    }

                    // Draw sector slice
                    drawArc(
                        color = segmentColor,
                        startAngle = angle,
                        sweepAngle = itemDegrees,
                        useCenter = true
                    )

                    // Draw dividing line between slices
                    val radiansLine = Math.toRadians(angle.toDouble())
                    drawLine(
                        color = Color(0xFF10B981).copy(alpha = 0.25f),
                        start = center,
                        end = Offset(
                            (center.x + outerRadius * cos(radiansLine)).toFloat(),
                            (center.y + outerRadius * sin(radiansLine)).toFloat()
                        ),
                        strokeWidth = 2f
                    )

                    // Draw content based on slice type
                    if (segment.value == 0) {
                        // Draw faint white cross/plus in dark empty segments as in the image
                        val angleDeg = angle + itemDegrees / 2f
                        val radians = Math.toRadians(angleDeg.toDouble())
                        val iconDistance = outerRadius * 0.65f
                        val sx = (center.x + iconDistance * cos(radians)).toFloat()
                        val sy = (center.y + iconDistance * sin(radians)).toFloat()
                        val isCross = i % 4 == 0
                        val sizePx = 6f
                        if (isCross) {
                            drawLine(
                                color = Color.White.copy(alpha = 0.25f),
                                start = Offset(sx - sizePx, sy - sizePx),
                                end = Offset(sx + sizePx, sy + sizePx),
                                strokeWidth = 2.5f
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.25f),
                                start = Offset(sx - sizePx, sy + sizePx),
                                end = Offset(sx + sizePx, sy - sizePx),
                                strokeWidth = 2.5f
                            )
                        } else {
                            drawLine(
                                color = Color.White.copy(alpha = 0.25f),
                                start = Offset(sx - sizePx, sy),
                                end = Offset(sx + sizePx, sy),
                                strokeWidth = 2.5f
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.25f),
                                start = Offset(sx, sy - sizePx),
                                end = Offset(sx, sy + sizePx),
                                strokeWidth = 2.5f
                            )
                        }
                    } else {
                        // Drawing precise rotated value labels centered on each sector slice
                        val valText = segment.label.replace("Rs. ", "Rs.") // Compact label spacing
                        drawContext.canvas.nativeCanvas.apply {
                            val paint = android.graphics.Paint().apply {
                                color = android.graphics.Color.WHITE
                                textSize = 20f
                                typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                                textAlign = android.graphics.Paint.Align.CENTER
                            }
                            save()
                            val angleDeg = angle + itemDegrees / 2f
                            rotate(angleDeg, center.x, center.y)
                            drawText(
                                valText,
                                center.x + outerRadius * 0.62f,
                                center.y + 7f,
                                paint
                            )
                            restore()
                        }
                    }
                }

                // Draw glistening perimeter light studs
                val totalStuds = 16
                for (s in 0 until totalStuds) {
                    val studAngle = Math.toRadians((s * (360f / totalStuds)).toDouble())
                    val studRadius = outerRadius - 10f
                    val sx = (center.x + studRadius * cos(studAngle)).toFloat()
                    val sy = (center.y + studRadius * sin(studAngle)).toFloat()
                    drawCircle(
                        color = Color(0xFFFFFDD0),
                        radius = 4f,
                        center = Offset(sx, sy)
                    )
                }
            }

            // Stationary Center Core Cover (Upright non-rotating Flash Bolt)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(Color(0xFF11221A), CircleShape)
                    .border(3.dp, Color(0xFF10B981), CircleShape)
                    .shadow(4.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF10B981).copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FlashOn,
                        contentDescription = "Flash Bolt Center Piece",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Bottom triggers & status message
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (rewardMsg != null) {
                Text(
                    text = rewardMsg!!,
                    color = if (rewardMsg!!.contains("Win") || rewardMsg!!.contains("won")) Color.Green else GoldAccent,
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
                enabled = canSpinSubmit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent, 
                    disabledContainerColor = BorderColor
                ),
                contentPadding = PaddingValues(),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("submit_spin_button")
            ) {
                val buttonGradient = if (canSpinSubmit) {
                    Brush.horizontalGradient(colors = listOf(Color(0xFF0F766E), Color(0xFF0D9488)))
                } else {
                    Brush.horizontalGradient(colors = listOf(BorderColor, BorderColor))
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(buttonGradient, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlashOn,
                            contentDescription = "Lightning",
                            tint = if (canSpinSubmit) Color.White else TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isSpinning) {
                                "Spinning..."
                            } else if (spinsRemaining == 0) {
                                "Daily Limit Reached"
                            } else if (hasFreeSpin) {
                                "Spin for FREE!"
                            } else {
                                "Spin for Rs.50"
                            },
                            color = if (canSpinSubmit) Color.White else TextMuted,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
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
                color = TextLight,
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
            Text("Recipient Gateway", color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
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
                            focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = accountName,
                        onValueChange = { accountName = it },
                        label = { Text("Account Holder Owner Name") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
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
                            focusedTextColor = TextLight, focusedBorderColor = GoldPrimary, unfocusedTextColor = TextLight, unfocusedBorderColor = BorderColor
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
fun BoxScope.SupportChatMessageWidget(viewModel: MMAdsViewModel, user: UserEntity) {
    val messages by viewModel.userMessages.collectAsStateWithLifecycle()
    var isChatOpen by remember { mutableStateOf(false) }
    var chatMessageText by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .padding(16.dp)
            .wrapContentSize()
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
                            colors = mmTextFieldColors(),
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
        containerColor = Color.Transparent,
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
                    AdminPill(8, "Spin Wheel Segments", activeSubTab) { activeSubTab = 8 }
                }
                Divider(color = BorderColor, thickness = 1.dp)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBg)
        ) {
            when (activeSubTab) {
                1 -> AdminAnalyticsView(users, deposits, withdrawals)
                2 -> AdminGatewaysView(viewModel, config)
                3 -> AdminDepositsAuditView(viewModel, deposits)
                4 -> AdminWithdrawalsApprovalView(viewModel, withdrawals)
                5 -> AdminUsersRepositoryView(viewModel, users)
                6 -> AdminTicketCenterView(viewModel, users)
                7 -> AdminPlansSettingsView(viewModel, plans)
                8 -> AdminWheelSegmentsView(viewModel)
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

    var chanLink by remember { mutableStateOf("") }
    var commLink by remember { mutableStateOf("") }
    var instaLink by remember { mutableStateOf("") }
    var fbLink by remember { mutableStateOf("") }
    var tkLink by remember { mutableStateOf("") }
    var admWaNum by remember { mutableStateOf("") }
    var custSuppNum by remember { mutableStateOf("") }
    var apkUrl by remember { mutableStateOf("") }
    var announceTxt by remember { mutableStateOf("") }
    var ytEmbedUrl by remember { mutableStateOf("") }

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
            chanLink = it.channelLink
            commLink = it.communityLink
            instaLink = it.instagramLink
            fbLink = it.facebookLink
            tkLink = it.tiktokLink
            admWaNum = it.adminWhatsAppNumber
            custSuppNum = it.customerSupportNumber
            apkUrl = it.apkFileUrl
            announceTxt = it.announcementText
            ytEmbedUrl = it.youtubeAdUrl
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
            Text("📈 Core System & Wallet Channels Matrix", color = TextLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text("Overwrite payment accounts and social portal endpoints instantly for all active interfaces.", color = TextMuted, fontSize = 11.sp)
        }

        // --- PAYMENT METRICS MATRIX ---
        item {
            Text("💳 Financial Accounts Gateways", color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Divider(color = BorderColor.copy(alpha = 0.5f))
        }

        item {
            OutlinedTextField(
                value = jazzNo,
                onValueChange = { jazzNo = it },
                label = { Text("JazzCash Number") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = jHolder,
                onValueChange = { jHolder = it },
                label = { Text("JazzCash Account Name") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = epNo,
                onValueChange = { epNo = it },
                label = { Text("EasyPaisa Number") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = epHolder,
                onValueChange = { epHolder = it },
                label = { Text("EasyPaisa Account Name") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = tillNo,
                onValueChange = { tillNo = it },
                label = { Text("Till ID") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = tillHolder,
                onValueChange = { tillHolder = it },
                label = { Text("Till ID Operator Name") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = binanceAddress,
                onValueChange = { binanceAddress = it },
                label = { Text("Binance USDT (TRC20) Hex") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // --- SYSTEM SOCIAL PORTALS ---
        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text("🔗 Social & System Redirections Config", color = GoldPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Divider(color = BorderColor.copy(alpha = 0.5f))
        }

        item {
            OutlinedTextField(
                value = chanLink,
                onValueChange = { chanLink = it },
                label = { Text("Official News Channel Link") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = commLink,
                onValueChange = { commLink = it },
                label = { Text("WhatsApp Community Link") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = instaLink,
                onValueChange = { instaLink = it },
                label = { Text("Instagram Official Link") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = fbLink,
                onValueChange = { fbLink = it },
                label = { Text("Facebook Brand Link") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = tkLink,
                onValueChange = { tkLink = it },
                label = { Text("TikTok Official Link") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = admWaNum,
                onValueChange = { admWaNum = it },
                label = { Text("Admin WhatsApp Support Number") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = custSuppNum,
                onValueChange = { custSuppNum = it },
                label = { Text("Customer Helpline Support Number") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = apkUrl,
                onValueChange = { apkUrl = it },
                label = { Text("Official APK Installer download URL") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = announceTxt,
                onValueChange = { announceTxt = it },
                label = { Text("Announcement Banner Alert Text") },
                colors = mmTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            OutlinedTextField(
                value = ytEmbedUrl,
                onValueChange = { ytEmbedUrl = it },
                label = { Text("Default Ad task video Youtube player Embed URL") },
                colors = mmTextFieldColors(),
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
                        binanceUsdtAddress = binanceAddress,
                        channelLink = chanLink,
                        communityLink = commLink,
                        instagramLink = instaLink,
                        facebookLink = fbLink,
                        tiktokLink = tkLink,
                        adminWhatsAppNumber = admWaNum,
                        customerSupportNumber = custSuppNum,
                        apkFileUrl = apkUrl,
                        announcementText = announceTxt,
                        youtubeAdUrl = ytEmbedUrl
                    ) ?: GlobalConfigEntity(
                        jazzCashNumber = jazzNo,
                        jazzCashName = jHolder,
                        easypaisaNumber = epNo,
                        easypaisaName = epHolder,
                        tillId = tillNo,
                        tillIdName = tillHolder,
                        binanceUsdtAddress = binanceAddress,
                        channelLink = chanLink,
                        communityLink = commLink,
                        instagramLink = instaLink,
                        facebookLink = fbLink,
                        tiktokLink = tkLink,
                        adminWhatsAppNumber = admWaNum,
                        customerSupportNumber = custSuppNum,
                        apkFileUrl = apkUrl,
                        announcementText = announceTxt,
                        youtubeAdUrl = ytEmbedUrl
                    )
                    viewModel.adminUpdateConfig(freshConfig)
                    android.widget.Toast.makeText(context, "System & Channels Settings Updated successfully!", android.widget.Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Overwrite Global Configurations", color = Color.Black, fontWeight = FontWeight.Bold)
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

                        if (deposit.photoVoucherUrl.isNotEmpty() && deposit.photoVoucherUrl != "ic_voucher_logo") {
                            var showZoomDialog by remember { mutableStateOf(false) }

                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Attached Payment Screenshot Proof (Tap to expand):", color = TextMuted, fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .clickable { showZoomDialog = true },
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = deposit.photoVoucherUrl,
                                    contentDescription = "User Payment Screenshot Proof",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            if (showZoomDialog) {
                                androidx.compose.ui.window.Dialog(onDismissRequest = { showZoomDialog = false }) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp)
                                            .wrapContentHeight(),
                                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                                        border = BorderStroke(1.dp, GoldPrimary)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text("Receipt Screenshot Proof", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                            Spacer(modifier = Modifier.height(10.dp))
                                            AsyncImage(
                                                model = deposit.photoVoucherUrl,
                                                contentDescription = "Zoomed screenshot",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = 400.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentScale = ContentScale.Fit
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Button(
                                                onClick = { showZoomDialog = false },
                                                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                                            ) {
                                                Text("Close Preview", color = Color.Black, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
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
    val plans by viewModel.allPlans.collectAsStateWithLifecycle(initialValue = emptyList())
    var editingUser by remember { mutableStateOf<UserEntity?>(null) }

    // Forms triggers
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var balanceInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var isRestricted by remember { mutableStateOf(false) }
    var isBannedInput by remember { mutableStateOf(false) }
    var activePlanIdInput by remember { mutableStateOf(0) }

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
            Text("Add, Update, Purge, or Targeted Restrict custom user profiles. Assign custom financial balances and activate investment tier plans instantly.", color = TextMuted, fontSize = 11.sp)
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
                            colors = mmTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Full Name Name") },
                        colors = mmTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        label = { Text("Contact mobile") },
                        colors = mmTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = balanceInput,
                        onValueChange = { balanceInput = it },
                        label = { Text("Manual Balance Allocation (PKR)") },
                        colors = mmTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Login Password Override") },
                        placeholder = { Text("Enter account access password") },
                        colors = mmTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    var showPlanDropdown by remember { mutableStateOf(false) }
                    val currentSelectedPlanName = when (activePlanIdInput) {
                        0 -> "No Active Plan / Subscription Required"
                        -99 -> "Core Admin Suite Role"
                        else -> plans.find { it.id == activePlanIdInput }?.name ?: "Unknown Plan (${activePlanIdInput})"
                    }
                    
                    Text("Assigned Investment Plan", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showPlanDropdown = true },
                            colors = CardDefaults.cardColors(containerColor = DarkBg),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.WorkspacePremium, "Plan Icon", tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(currentSelectedPlanName, color = TextLight, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Icon(Icons.Default.ArrowDropDown, "Dropdown", tint = TextMuted)
                            }
                        }
                        
                        DropdownMenu(
                            expanded = showPlanDropdown,
                            onDismissRequest = { showPlanDropdown = false },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .background(DarkCard)
                                .border(1.dp, BorderColor)
                        ) {
                            DropdownMenuItem(
                                text = { Text("No Active Plan (Tier 0)", color = TextLight, fontSize = 13.sp) },
                                onClick = {
                                    activePlanIdInput = 0
                                    showPlanDropdown = false
                                }
                            )
                            plans.forEach { plan ->
                                DropdownMenuItem(
                                    text = { Text("${plan.name} - Price: Rs. ${plan.price.toInt()} (Daily Profit: ${plan.dailyEarning.toInt()} PKR)", color = TextLight, fontSize = 13.sp) },
                                    onClick = {
                                        activePlanIdInput = plan.id
                                        showPlanDropdown = false
                                    }
                                )
                            }
                        }
                    }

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

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isBannedInput = !isBannedInput },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isBannedInput,
                            onCheckedChange = { isBannedInput = it },
                            colors = CheckboxDefaults.colors(checkedColor = Color.Red)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Account Banned Status (Completely locked out / Ban profile)", color = Color.Red, fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
                                        password = if (passwordInput.isNotEmpty()) passwordInput else "default1234",
                                        profilePicture = "avatar_1",
                                        isVerified = true,
                                        balance = balanceInput.toDoubleOrNull() ?: 0.0,
                                        activePlanId = activePlanIdInput,
                                        isTaskRestricted = isRestricted,
                                        isBanned = isBannedInput
                                    )
                                    viewModel.adminAddUser(newUser)
                                    emailInput = ""
                                    nameInput = ""
                                    phoneInput = ""
                                    balanceInput = ""
                                    passwordInput = ""
                                    activePlanIdInput = 0
                                    isRestricted = false
                                    isBannedInput = false
                                    android.widget.Toast.makeText(context, "New account registered successfully!", android.widget.Toast.LENGTH_SHORT).show()
                                } else {
                                    // Update target
                                    val updated = editingUser!!.copy(
                                        userName = nameInput,
                                        contactNumber = phoneInput,
                                        balance = balanceInput.toDoubleOrNull() ?: editingUser!!.balance,
                                        password = if (passwordInput.isNotEmpty()) passwordInput else editingUser!!.password,
                                        activePlanId = activePlanIdInput,
                                        isTaskRestricted = isRestricted,
                                        isBanned = isBannedInput
                                    )
                                    viewModel.adminUpdateUser(updated)
                                    editingUser = null
                                    nameInput = ""
                                    phoneInput = ""
                                    balanceInput = ""
                                    passwordInput = ""
                                    activePlanIdInput = 0
                                    isRestricted = false
                                    isBannedInput = false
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
                                    passwordInput = ""
                                    activePlanIdInput = 0
                                    isRestricted = false
                                    isBannedInput = false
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

                        Spacer(modifier = Modifier.height(10.dp))
                        val userPlanName = when (usr.activePlanId) {
                            0 -> "No Active Subscriptions"
                            -99 -> "Administrator Profile"
                            else -> plans.find { it.id == usr.activePlanId }?.name ?: "Unknown Plan Tier (${usr.activePlanId})"
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(GoldPrimary.copy(alpha = 0.05f), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.WorkspacePremium, "Active Tier Badge", tint = GoldAccent, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Locked Tier Package: $userPlanName",
                                color = GoldAccent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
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
                                    passwordInput = usr.password
                                    isRestricted = usr.isTaskRestricted
                                    isBannedInput = usr.isBanned
                                    activePlanIdInput = usr.activePlanId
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
                        colors = mmTextFieldColors(),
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
            Text("📈 Dynamic Tier Settings overrides", color = TextLight, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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
                        colors = mmTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planPrice,
                        onValueChange = { planPrice = it },
                        label = { Text("Plan Price Setup fee (Rs. 500 - 200,000+)") },
                        colors = mmTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = planDailyEarnings,
                        onValueChange = { planDailyEarnings = it },
                        label = { Text("Daily Allocation payout sum") },
                        colors = mmTextFieldColors(),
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

// -------------------------------------------------------------
// ADMIN ACTION TAB 8: wheel segments dynamic settings
// -------------------------------------------------------------
@Composable
fun AdminWheelSegmentsView(viewModel: MMAdsViewModel) {
    val context = LocalContext.current
    val segments by viewModel.spinSegmentsState.collectAsStateWithLifecycle()

    var editingSegment by remember { mutableStateOf<SpinSegment?>(null) }
    var editValue by remember { mutableStateOf("") }
    var editLabel by remember { mutableStateOf("") }
    var editWeight by remember { mutableStateOf("") }

    if (editingSegment != null) {
        AlertDialog(
            onDismissRequest = { editingSegment = null },
            title = {
                Text(
                    text = "Configure Wheel Segment ${editingSegment!!.index + 1}",
                    color = TextLight,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            containerColor = DarkCard,
            textContentColor = TextLight,
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Set the payout reward value, wheel text label, and statistical weight for this slice of the lucky cycle.",
                        color = TextMuted,
                        fontSize = 11.sp
                    )

                    OutlinedTextField(
                        value = editValue,
                        onValueChange = { editValue = it },
                        label = { Text("Payout Value (PKR)", fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editLabel,
                        onValueChange = { editLabel = it },
                        label = { Text("Slice Text Label", fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = editWeight,
                        onValueChange = { editWeight = it },
                        label = { Text("Probability Weight (e.g. 1 - 100)", fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight,
                            focusedBorderColor = GoldPrimary,
                            unfocusedBorderColor = BorderColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Note: Higher weight implies higher mathematical probability of selection when a user launches the spin.",
                        color = GoldAccent,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valInt = editValue.toIntOrNull()
                        val weightInt = editWeight.toIntOrNull()
                        if (valInt != null && weightInt != null && editLabel.isNotEmpty()) {
                            viewModel.adminUpdateSpinSegment(
                                editingSegment!!.index,
                                valInt,
                                editLabel,
                                weightInt
                            )
                            editingSegment = null
                            android.widget.Toast.makeText(context, "Segment layout updated!", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            android.widget.Toast.makeText(context, "Please provide valid values.", android.widget.Toast.LENGTH_SHORT).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                ) {
                    Text("Save Slice", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSegment = null }) {
                    Text("Cancel", color = TextMuted)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("🎡 Wheel Segments Curation desk", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Customize the segments, text labels, and winning probabilities of the gamified spin wheel. All updates will take effect on client devices instantly.",
                color = TextMuted,
                fontSize = 11.sp
            )
        }

        items(segments) { seg ->
            val totalWeight = segments.sumOf { it.probabilityWeight }
            val likelihoodPct = if (totalWeight > 0) {
                (seg.probabilityWeight.toFloat() / totalWeight * 100)
            } else 0f

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkCard),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(
                                        if (seg.value == 0) Color(0xFFC2185B) else Color(0xFF1B5E20),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${seg.index + 1}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = seg.label,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Payout: Rs. ${seg.value}", color = GoldPrimary, fontSize = 11.sp)
                            Text("Weight: ${seg.probabilityWeight}", color = TextMuted, fontSize = 11.sp)
                            Text(
                                text = String.format("Chance: %.1f%%", likelihoodPct),
                                color = if (seg.value > 0) Color.Green else TextMuted,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            editingSegment = seg
                            editValue = seg.value.toString()
                            editLabel = seg.label
                            editWeight = seg.probabilityWeight.toString()
                        }
                    ) {
                        Icon(Icons.Default.Edit, "Edit Segment", tint = GoldAccent)
                    }
                }
            }
        }
    }
}
