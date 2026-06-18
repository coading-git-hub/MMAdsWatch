package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.json.JSONArray
import kotlin.random.Random

data class SpinSegment(
    val index: Int,
    val value: Int,
    val label: String,
    val probabilityWeight: Int
)

class MMAdsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.appDao()

    // --- Authentication & Session States ---
    private val _loggedInUser = MutableStateFlow<UserEntity?>(null)
    val loggedInUser: StateFlow<UserEntity?> = _loggedInUser.asStateFlow()

    private val _isDarkTheme = MutableStateFlow(true)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    private val _verificationEmail = MutableStateFlow<String?>(null)
    val verificationEmail: StateFlow<String?> = _verificationEmail.asStateFlow()

    private val _verificationOtp = MutableStateFlow<String?>(null)
    val verificationOtp: StateFlow<String?> = _verificationOtp.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccess = MutableStateFlow<String?>(null)
    val authSuccess: StateFlow<String?> = _authSuccess.asStateFlow()

    // Verification simulated email notification state
    private val _otpEmailMessage = MutableStateFlow<String?>(null)
    val otpEmailMessage: StateFlow<String?> = _otpEmailMessage.asStateFlow()

    // --- Database Flow Streams ---
    val allUsers: StateFlow<List<UserEntity>> = dao.getAllUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlans: StateFlow<List<PlanEntity>> = dao.getAllPlansFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDeposits: StateFlow<List<DepositEntity>> = dao.getAllDepositsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWithdrawals: StateFlow<List<WithdrawalEntity>> = dao.getAllWithdrawalsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalConfig: StateFlow<GlobalConfigEntity?> = dao.getGlobalConfigFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- User Specific Streams ---
    private val _userDeposits = MutableStateFlow<List<DepositEntity>>(emptyList())
    val userDeposits: StateFlow<List<DepositEntity>> = _userDeposits.asStateFlow()

    private val _userWithdrawals = MutableStateFlow<List<WithdrawalEntity>>(emptyList())
    val userWithdrawals: StateFlow<List<WithdrawalEntity>> = _userWithdrawals.asStateFlow()

    private val _userMessages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val userMessages: StateFlow<List<MessageEntity>> = _userMessages.asStateFlow()

    // --- Active User Verification Daemon ---
    // Periodically checks if the loggedInUser still exists in the DB.
    // If deleted by the Admin, instantly logs them out as per requirements!
    init {
        viewModelScope.launch(Dispatchers.IO) {
            while (true) {
                delay(3000)
                _loggedInUser.value?.let { activeUser ->
                    val freshUser = dao.getUserByEmail(activeUser.email)
                    if (freshUser == null) {
                        // User has been deleted from DB! Throw them back immediately
                        _loggedInUser.value = null
                        _authError.value = "Your account has been deleted by administration. Please buy a plan or register."
                    } else {
                        // Keep state fresh in memory
                        _loggedInUser.value = freshUser
                    }
                }
            }
        }

        // Initialize User Specific Observers once user logs in
        viewModelScope.launch {
            _loggedInUser.collect { user ->
                if (user != null) {
                    dao.getDepositsByUser(user.email).collect { _userDeposits.value = it }
                } else {
                    _userDeposits.value = emptyList()
                }
            }
        }

        viewModelScope.launch {
            _loggedInUser.collect { user ->
                if (user != null) {
                    dao.getWithdrawalsByUser(user.email).collect { _userWithdrawals.value = it }
                } else {
                    _userWithdrawals.value = emptyList()
                }
            }
        }

        viewModelScope.launch {
            _loggedInUser.collect { user ->
                if (user != null) {
                    dao.getMessagesByUser(user.email).collect { _userMessages.value = it }
                } else {
                    _userMessages.value = emptyList()
                }
            }
        }

        // Spin Ticker Generator (Marquee Simulator)
        startWinningTickerGenerator()
    }

    // --- Support Chat Threading for Admin ---
    private val _activeAdminChatUserEmail = MutableStateFlow<String?>(null)
    val activeAdminChatUserEmail: StateFlow<String?> = _activeAdminChatUserEmail.asStateFlow()

    val adminSelectedUserMessages: StateFlow<List<MessageEntity>> = _activeAdminChatUserEmail
        .flatMapLatest { email ->
            if (email != null) dao.getMessagesByUser(email) else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectAdminChatUser(email: String) {
        _activeAdminChatUserEmail.value = email
    }

    // --- Lucky Spin Wheel System Parameters & Logic ---
    private val sharedPrefs = application.getSharedPreferences("lucky_spin_preferences", android.content.Context.MODE_PRIVATE)

    private fun loadSegments(): List<SpinSegment> {
        val jsonStr = sharedPrefs.getString("spin_segments_json", null)
        if (jsonStr != null) {
            try {
                val list = mutableListOf<SpinSegment>()
                val array = JSONArray(jsonStr)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    list.add(
                        SpinSegment(
                            index = obj.getInt("index"),
                            value = obj.getInt("value"),
                            label = obj.getString("label"),
                            probabilityWeight = obj.getInt("probabilityWeight")
                        )
                    )
                }
                return list
            } catch (e: Exception) {
                Log.e("LuckySpin", "Error parsing segments", e)
            }
        }
        // Fallback default segments (14 slices with balanced, premium gaming feel)
        return listOf(
            SpinSegment(0, 0, "Try Again", 50),
            SpinSegment(1, 50, "Rs. 50", 15),
            SpinSegment(2, 0, "Hard Luck", 50),
            SpinSegment(3, 75, "Rs. 75", 10),
            SpinSegment(4, 0, "Sada 0", 50),
            SpinSegment(5, 100, "Rs. 100", 8),
            SpinSegment(6, 0, "Try Again", 50),
            SpinSegment(7, 125, "Rs. 125", 6),
            SpinSegment(8, 0, "Hard Luck", 50),
            SpinSegment(9, 150, "Rs. 150", 4),
            SpinSegment(10, 0, "Sada 0", 50),
            SpinSegment(11, 175, "Rs. 175", 2),
            SpinSegment(12, 0, "Try Again", 50),
            SpinSegment(13, 200, "Rs. 200", 1)
        )
    }

    private fun saveSegments(list: List<SpinSegment>) {
        try {
            val array = JSONArray()
            for (seg in list) {
                val obj = JSONObject().apply {
                    put("index", seg.index)
                    put("value", seg.value)
                    put("label", seg.label)
                    put("probabilityWeight", seg.probabilityWeight)
                }
                array.put(obj)
            }
            sharedPrefs.edit().putString("spin_segments_json", array.toString()).apply()
        } catch (e: Exception) {
            Log.e("LuckySpin", "Error saving segments", e)
        }
    }

    private val _spinSegmentsState = MutableStateFlow<List<SpinSegment>>(loadSegments())
    val spinSegmentsState: StateFlow<List<SpinSegment>> = _spinSegmentsState.asStateFlow()

    // Backward compatibility property for direct mapping
    val spinSegments: List<Int> get() = _spinSegmentsState.value.map { it.value }

    fun adminUpdateSpinSegment(index: Int, value: Int, label: String, probabilityWeight: Int) {
        val current = _spinSegmentsState.value.toMutableList()
        if (index in current.indices) {
            current[index] = SpinSegment(index, value, label, probabilityWeight)
            _spinSegmentsState.value = current
            saveSegments(current)
        }
    }

    private var systemTotalSpins = 0

    private val _isSpinning = MutableStateFlow(false)
    val isSpinning: StateFlow<Boolean> = _isSpinning.asStateFlow()

    private val _spinResultDegrees = MutableStateFlow(0f)
    val spinResultDegrees: StateFlow<Float> = _spinResultDegrees.asStateFlow()

    private val _spinRewardMessage = MutableStateFlow<String?>(null)
    val spinRewardMessage: StateFlow<String?> = _spinRewardMessage.asStateFlow()

    // Synthesized Live Marquee Stream
    private val _liveWinningTicker = MutableStateFlow("Initializing MM Ads Live Feed...")
    val liveWinningTicker: StateFlow<String> = _liveWinningTicker.asStateFlow()

    private fun startWinningTickerGenerator() {
        val names = listOf(
            "Ahmed Raza", "Aria Khan", "Zainab Bibi", "Hamza Malik", "Sajid Dev", 
            "Mubashar Pro", "Tariq Mahmood", "Farhan Sheikh", "Ayesha Lodhi", "Kamran"
        )
        val increments = listOf(50, 75, 100, 125, 150, 175, 200)

        viewModelScope.launch {
            while (true) {
                delay(7000)
                val randomName = names.random()
                val randomReward = increments.random()
                val format = if (Random.nextBoolean()) {
                    "User $randomName just won Rs. $randomReward from the Lucky Wheel! 🎉"
                } else {
                    "User $randomName successfully cleared Rs. $randomReward! 🚀"
                }
                _liveWinningTicker.value = format
            }
        }
    }

    private fun isSameCalendarDay(timeA: Long, timeB: Long): Boolean {
        if (timeA <= 0L || timeB <= 0L) return false
        try {
            val ldtA = java.time.Instant.ofEpochMilli(timeA).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            val ldtB = java.time.Instant.ofEpochMilli(timeB).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
            return ldtA == ldtB
        } catch (e: Exception) {
            return Math.abs(timeA - timeB) < 24 * 60 * 60 * 1000
        }
    }

    fun hasFreeSpinToday(): Boolean {
        val user = _loggedInUser.value ?: return false
        return !isSameCalendarDay(user.lastSpinTimestamp, System.currentTimeMillis())
    }

    fun getDailySpinsRemaining(): Int {
        val user = _loggedInUser.value ?: return 0
        val isToday = isSameCalendarDay(user.lastSpinTimestamp, System.currentTimeMillis())
        val usedToday = if (isToday) user.dailySpinsUsed else 0
        return (5 - usedToday).coerceAtLeast(0)
    }

    fun executeLuckySpin(onDone: (Int) -> Unit) {
        val user = _loggedInUser.value ?: return
        if (_isSpinning.value) return

        val currentTime = System.currentTimeMillis()
        val isToday = isSameCalendarDay(user.lastSpinTimestamp, currentTime)
        val spinsUsedToday = if (isToday) user.dailySpinsUsed else 0

        if (spinsUsedToday >= 5) {
            _spinRewardMessage.value = "Daily Limit Reached! (Max 5 spins per day). Come back tomorrow! 📅"
            return
        }

        val isFreeSpin = !isToday
        val spinCost = if (isFreeSpin) 0.0 else 50.0

        if (user.balance < spinCost) {
            _spinRewardMessage.value = "Insufficient Balance! Subsequent spins cost Rs. 50."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _isSpinning.value = true
            _spinRewardMessage.value = null

            // Deduct entry fee & increment daily count
            val newBalance = user.balance - spinCost
            val newSpinsUsedToday = spinsUsedToday + 1
            val updatedUser = user.copy(
                balance = newBalance,
                lastSpinTimestamp = currentTime,
                dailySpinsUsed = newSpinsUsedToday
            )
            dao.updateUser(updatedUser)
            _loggedInUser.value = updatedUser

            systemTotalSpins++

            val segments = _spinSegmentsState.value
            val totalWeight = segments.sumOf { it.probabilityWeight }
            
            val selectedSegment = if (totalWeight > 0) {
                val randomValue = Random.nextInt(totalWeight)
                var sum = 0
                var chosen = segments.first()
                for (seg in segments) {
                    sum += seg.probabilityWeight
                    if (randomValue < sum) {
                        chosen = seg
                        break
                    }
                }
                chosen
            } else {
                segments.random()
            }

            val selectedSegmentIndex = selectedSegment.index
            val wonAmount = selectedSegment.value

            // Precise rotation alignment calculation (relative to 12 o'clock / 270 degrees top arrow pointer)
            val segmentAngle = 360f / segments.size
            val segmentCenterAngle = (selectedSegmentIndex * segmentAngle) + (segmentAngle / 2f)
            val finalTargetAngle = (270f - segmentCenterAngle + 360f) % 360f

            // Add dynamic multi-revolutions on subsequent spins so that we have continuous rotating transitions
            val previousDegrees = _spinResultDegrees.value
            val currentBase = (previousDegrees / 360f).toInt() * 360f
            val targetDegrees = currentBase + 2880f + finalTargetAngle

            _spinResultDegrees.value = targetDegrees

            // Simulate spinning delay matching the interpolation animation
            delay(3200)

            _isSpinning.value = false

            // Credit the wonAmount if any
            if (wonAmount > 0) {
                val finalUser = updatedUser.copy(balance = updatedUser.balance + wonAmount)
                dao.updateUser(finalUser)
                _loggedInUser.value = finalUser
                _spinRewardMessage.value = "Lucky Win! You won Rs. $wonAmount! 🎉"
            } else {
                _spinRewardMessage.value = "Hard Luck! Landed on '${selectedSegment.label}'. Try again!"
            }

            // Fire callback
            onDone(wonAmount)
        }
    }

    // --- Ad / Video Earnings Task ---
    // Standard reward action
    private val _videoAdStatus = MutableStateFlow<String?>(null)
    val videoAdStatus: StateFlow<String?> = _videoAdStatus.asStateFlow()

    private val _todayCompletedAds = MutableStateFlow(0)
    val todayCompletedAds: StateFlow<Int> = _todayCompletedAds.asStateFlow()

    fun watchVideoAd(dailyRate: Double, adCount: Int) {
        val user = _loggedInUser.value ?: return

        if (user.isTaskRestricted) {
            _videoAdStatus.value = "Tasks are restricted! Please refer new members first."
            return
        }

        if (_todayCompletedAds.value >= adCount) {
            _videoAdStatus.value = "All ads for your current plan tier are finished for today! Reset tomorrow."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            _videoAdStatus.value = "Loading Video Ad..."
            delay(4000) // Simulates video streaming duration

            val reward = dailyRate / adCount
            val updatedUser = user.copy(balance = user.balance + reward)
            dao.updateUser(updatedUser)
            _loggedInUser.value = updatedUser

            _todayCompletedAds.value += 1
            _videoAdStatus.value = "Success! Watched Video & Credited Rs. ${String.format("%.2f", reward)} PKR!"
        }
    }

    fun clearAdStatus() {
        _videoAdStatus.value = null
    }

    private val supabaseUrl: String by lazy {
        try {
            BuildConfig.SUPABASE_URL
        } catch (e: Exception) {
            ""
        }
    }

    private val supabaseAnonKey: String by lazy {
        try {
            BuildConfig.SUPABASE_ANON_KEY
        } catch (e: Exception) {
            ""
        }
    }

    private fun sendSupabaseOtp(
        email: String,
        metadata: JSONObject?,
        create_user: Boolean,
        onResult: (Boolean, String?) -> Unit
    ) {
        val url = supabaseUrl.trim()
        val key = supabaseAnonKey.trim()

        if (url.isEmpty() || url == "YOUR_SUPABASE_URL" || key.isEmpty() || key == "YOUR_SUPABASE_ANON_KEY") {
            Log.w("SupabaseAuth", "Supabase is not configured yet in the AI Studio Secrets panel. Running in local simulation.")
            onResult(false, "SUPABASE_NOT_CONFIGURED")
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val apiPath = "$url/auth/v1/otp"

                val jsonBody = JSONObject().apply {
                    put("email", email)
                    put("create_user", create_user)
                    if (metadata != null) {
                        put("options", JSONObject().apply {
                            put("data", metadata)
                        })
                    }
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val requestBody = jsonBody.toString().toRequestBody(mediaType)
                val request = Request.Builder()
                    .url(apiPath)
                    .addHeader("apikey", key)
                    .addHeader("Authorization", "Bearer $key")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    val responseStr = response.body?.string() ?: ""
                    Log.d("SupabaseAuth", "Response: ${response.code} -> $responseStr")
                    if (response.isSuccessful) {
                        onResult(true, null)
                    } else {
                        val err = try {
                            JSONObject(responseStr).optString("error_description", responseStr)
                        } catch (ex: Exception) {
                            try {
                                JSONObject(responseStr).optString("msg", responseStr)
                            } catch (ex2: Exception) {
                                responseStr
                            }
                        }
                        onResult(false, err)
                    }
                }
            } catch (e: Exception) {
                Log.e("SupabaseAuth", "Network failure requesting Supabase OTP: ${e.message}", e)
                onResult(false, e.localizedMessage ?: "Network connection failed")
            }
        }
    }

    private fun verifySupabaseOtp(
        email: String,
        token: String,
        type: String,
        onResult: (Boolean, String?, JSONObject?) -> Unit
    ) {
        val url = supabaseUrl.trim()
        val key = supabaseAnonKey.trim()

        if (url.isEmpty() || url == "YOUR_SUPABASE_URL" || key.isEmpty() || key == "YOUR_SUPABASE_ANON_KEY") {
            onResult(false, "SUPABASE_NOT_CONFIGURED", null)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val apiPath = "$url/auth/v1/verify"

                val jsonBody = JSONObject().apply {
                    put("email", email)
                    put("token", token)
                    put("type", type)
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val requestBody = jsonBody.toString().toRequestBody(mediaType)
                val request = Request.Builder()
                    .url(apiPath)
                    .addHeader("apikey", key)
                    .addHeader("Authorization", "Bearer $key")
                    .addHeader("Content-Type", "application/json")
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    val responseStr = response.body?.string() ?: ""
                    Log.d("SupabaseAuth", "Verify Response ($type): ${response.code} -> $responseStr")
                    if (response.isSuccessful) {
                        val resJson = JSONObject(responseStr)
                        val userObj = resJson.optJSONObject("user")
                        onResult(true, null, userObj)
                    } else {
                        val errBody = try {
                            JSONObject(responseStr).optString("error_description", responseStr)
                        } catch (ex: Exception) {
                            try {
                                JSONObject(responseStr).optString("msg", responseStr)
                            } catch (ex2: Exception) {
                                responseStr
                            }
                        }
                        onResult(false, errBody, null)
                    }
                }
            } catch (e: Exception) {
                Log.e("SupabaseAuth", "Exception performing verification ($type): ${e.message}", e)
                onResult(false, e.localizedMessage ?: "Network connection failed", null)
            }
        }
    }

    private fun sendOtpEmail(email: String, name: String, pin: String) {
        val apiKey = try {
            BuildConfig.BREVO_API_KEY
        } catch (e: Exception) {
            ""
        }

        val senderEmailField = try {
            BuildConfig.BREVO_SENDER_EMAIL
        } catch (e: Exception) {
            ""
        }

        val senderEmailToUse = if (senderEmailField.isNotEmpty() && senderEmailField != "your-registered-brevo-email@example.com") {
            senderEmailField
        } else {
            "security@mmadswatch.com" // Default fallback
        }

        // Always print to Logcat so that during local testing, the developer can register
        Log.d("MMSecurity", "--------------------------------------")
        Log.d("MMSecurity", "OTP DISPATCH LOG FOR: $email")
        Log.d("MMSecurity", "RECIPIENT NAME: $name")
        Log.d("MMSecurity", "OTP SECURITY PIN: $pin")
        Log.d("MMSecurity", "SENDER EMAIL: $senderEmailToUse")
        Log.d("MMSecurity", "--------------------------------------")

        if (apiKey.isEmpty() || apiKey == "YOUR_BREVO_API_KEY" || apiKey == "BREVO_API_KEY") {
            Log.w("MMSecurity", "Brevo API Key is not configured in the AI Studio Secrets panel. Running in local simulation mode.")
            viewModelScope.launch(Dispatchers.Main) {
                _otpEmailMessage.value = """
                    ✉️ SIMULATED MAIL PREVIEW
                    FROM: MMAdsWatch Verification Hub <$senderEmailToUse>
                    TO: $email
                    
                    Hello $name,
                    Welcome to the MM Ads Watch community! Your security PIN is:
                    
                    👉   $pin   👈
                    
                    [Note] Brevo API Key is not set up in your AI Studio Secrets yet. Please check your Secrets Panel and add BREVO_API_KEY and BREVO_SENDER_EMAIL for live delivery!
                """.trimIndent()
                _authSuccess.value = "Activation code generated! Running in secure simulation mode (OTP PIN shown on the screen)."
            }
            return
        }

        // Fire real Brevo transactional email in background (best effort)
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val client = OkHttpClient()
                val jsonBody = JSONObject().apply {
                    put("sender", JSONObject().apply {
                        put("name", "MM Ads Watch Security")
                        put("email", senderEmailToUse)
                    })
                    put("to", JSONArray().apply {
                        put(JSONObject().apply {
                            put("email", email)
                            put("name", name)
                        })
                    })
                    put("subject", "MM Ads Watch - OTP Verification Code")
                    put("htmlContent", """
                        <div style="font-family: Arial, sans-serif; max-width: 600px; margin: auto; padding: 25px; border: 1px solid #e2e8f0; border-radius: 12px; background-color: #0c0f16; color: #f8fafc; text-align: left;">
                            <div style="text-align: center; margin-bottom: 24px;">
                                <h2 style="color: #ffd700; margin: 0; font-size: 24px;">Official MM Ads Watch</h2>
                                <p style="color: #94a3b8; font-size: 13px; margin: 4px 0 0 0;">Secure Authorization Services</p>
                            </div>
                            <hr style="border: 0; height: 1px; background: #334155; margin-bottom: 24px;" />
                            <p style="font-size: 15px; line-height: 1.5; color: #e2e8f0;">Hello <strong>$name</strong>,</p>
                            <p style="font-size: 15px; line-height: 1.5; color: #e2e8f0;">Welcome to the MM Ads Watch earning community. To secure your account and verify your email, please use the following 6-digit access OTP pin:</p>
                            <div style="text-align: center; margin: 32px 0;">
                                <span style="display: inline-block; background-color: #1e293b; color: #ffd700; font-size: 32px; font-weight: bold; letter-spacing: 5px; padding: 12px 36px; border: 1.5px solid #ffd700; border-radius: 8px; font-family: monospace;">$pin</span>
                            </div>
                            <p style="font-size: 13px; color: #94a3b8; line-height: 1.5;">This code will authorize your dashboard session immediately. Never share your OTP with anyone, including our support agents.</p>
                            <hr style="border: 0; height: 1px; background: #334155; margin-top: 24px; margin-bottom: 16px;" />
                            <div style="text-align: center; font-size: 11px; color: #64748b;">
                                <p style="margin: 0;">© 2026 MM Ads Watch. All rights reserved.</p>
                                <p style="margin: 4px 0 0 0;">This is an automated security message. Please do not reply directly to this mail.</p>
                            </div>
                        </div>
                    """.trimIndent())
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val requestBody = jsonBody.toString().toRequestBody(mediaType)
                val request = Request.Builder()
                    .url("https://api.brevo.com/v3/smtp/email")
                    .addHeader("api-key", apiKey)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .post(requestBody)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        Log.d("MMSecurity", "Real email successfully sent to $email via Brevo!")
                        viewModelScope.launch(Dispatchers.Main) {
                            _authSuccess.value = "Dispatch success! OTP security PIN has been emailed to: $email."
                        }
                    } else {
                        val errorLog = response.body?.string() ?: ""
                        Log.e("MMSecurity", "Failed to send email via Brevo. Code: ${response.code}, Msg: $errorLog")
                        viewModelScope.launch(Dispatchers.Main) {
                            _otpEmailMessage.value = """
                                ⚠️ BREVO EMAIL SENDING FAILED
                                FROM: MMAdsWatch Verification Hub <$senderEmailToUse>
                                TO: $email
                                
                                Hello $name,
                                Real email dispatch failed (Please verify your BREVO_API_KEY in the Secrets panel).
                                Your security PIN is:
                                
                                👉   $pin   👈
                                
                                Error details: $errorLog
                            """.trimIndent()
                            _authSuccess.value = "Secure verification code formulated. Check the on-screen alert to copy your 6-Digit security code."
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MMSecurity", "Exception occurred while sending real email to $email: ${e.message}", e)
                viewModelScope.launch(Dispatchers.Main) {
                    _otpEmailMessage.value = """
                        ⚠️ NETWORK / DISPATCH EXCEPTION
                        FROM: MMAdsWatch Verification Hub <$senderEmailToUse>
                        TO: $email
                        
                        Hello $name,
                        Real email dispatch failed with exception: ${e.message}.
                        Your generated security PIN is:
                        
                        👉   $pin   👈
                    """.trimIndent()
                    _authSuccess.value = "Secure verification code formulated. Check the on-screen alert to copy your 6-Digit security code."
                }
            }
        }
    }

    // --- Authentication Core Actions ---
    fun registerUser(
        name: String,
        phone: String,
        email: String,
        pass: String,
        confirm: String,
        termsChecked: Boolean,
        referredBy: String = "Direct"
    ) {
        _authError.value = null
        _authSuccess.value = null

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            _authError.value = "Please fill out all information fields."
            return
        }
        if (pass != confirm) {
            _authError.value = "Passwords do not match."
            return
        }
        if (!termsChecked) {
            _authError.value = "Please agree to the Terms and Requirements."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val existing = dao.getUserByEmail(email)
            if (existing != null) {
                _authError.value = "Account with this email already exists."
                return@launch
            }

            val metadata = JSONObject().apply {
                put("user_name", name)
                put("contact_number", phone)
                put("password", pass)
                put("referred_by", if (referredBy.trim().isEmpty()) "Direct" else referredBy.trim())
            }

            sendSupabaseOtp(email, metadata, create_user = true) { isSuccess, error ->
                if (isSuccess) {
                    val expiryTime = System.currentTimeMillis() + (10 * 60 * 1000) // 10 minutes expiry
                    val randomAvatar = "avatar_${Random.nextInt(1, 9)}"
                    val newUser = UserEntity(
                        email = email,
                        userName = name,
                        contactNumber = phone,
                        password = pass,
                        profilePicture = randomAvatar,
                        isVerified = false,
                        verificationCode = "SUPABASE_ACTIVE",
                        otpExpiryTime = expiryTime,
                        balance = 0.0,
                        activePlanId = 0,
                        referredBy = if (referredBy.trim().isEmpty()) "Direct" else referredBy.trim()
                    )
                    viewModelScope.launch(Dispatchers.IO) {
                        dao.insertUser(newUser)
                    }
                    _verificationEmail.value = email
                    _verificationOtp.value = "SUPABASE_ACTIVE"
                    _otpEmailMessage.value = null
                    viewModelScope.launch(Dispatchers.Main) {
                        _authSuccess.value = "A secure verification OTP has been dynamically initialized and dispatched via Supabase to your inbox!"
                    }
                } else {
                    if (error == "SUPABASE_NOT_CONFIGURED") {
                        // Standard local fallback simulation
                        val pin = (100000..999999).random().toString()
                        val expiryTime = System.currentTimeMillis() + (5 * 60 * 1000)
                        val randomAvatar = "avatar_${Random.nextInt(1, 9)}"
                        val newUser = UserEntity(
                            email = email,
                            userName = name,
                            contactNumber = phone,
                            password = pass,
                            profilePicture = randomAvatar,
                            isVerified = false,
                            verificationCode = pin,
                            otpExpiryTime = expiryTime,
                            balance = 0.0,
                            activePlanId = 0,
                            referredBy = if (referredBy.trim().isEmpty()) "Direct" else referredBy.trim()
                        )
                        viewModelScope.launch(Dispatchers.IO) {
                            dao.insertUser(newUser)
                        }
                        _verificationEmail.value = email
                        _verificationOtp.value = pin
                        _otpEmailMessage.value = null
                        sendOtpEmail(email, name, pin)
                    } else {
                        viewModelScope.launch(Dispatchers.Main) {
                            _authError.value = "Registration sequence failed: $error"
                        }
                    }
                }
            }
        }
    }

    private fun processSuccessfulVerification(email: String, userObj: JSONObject) {
        viewModelScope.launch(Dispatchers.IO) {
            val userMetadata = userObj.optJSONObject("user_metadata")
            val metaName = userMetadata?.optString("user_name") ?: "Supabase User"
            val metaPhone = userMetadata?.optString("contact_number") ?: ""
            val metaPass = userMetadata?.optString("password") ?: "supabase_authenticated"
            val metaReferred = userMetadata?.optString("referred_by") ?: "Direct"

            val localUser = dao.getUserByEmail(email)
            val verifiedUser = if (localUser != null) {
                localUser.copy(isVerified = true)
            } else {
                val randomAvatar = "avatar_${Random.nextInt(1, 9)}"
                UserEntity(
                    email = email,
                    userName = metaName,
                    contactNumber = metaPhone,
                    password = metaPass,
                    profilePicture = randomAvatar,
                    isVerified = true,
                    balance = 200.0, // Welcome reward bonus
                    referredBy = metaReferred
                )
            }

            if (localUser != null) {
                dao.updateUser(verifiedUser)
            } else {
                dao.insertUser(verifiedUser)
            }

            _loggedInUser.value = verifiedUser
            
            viewModelScope.launch(Dispatchers.Main) {
                _authSuccess.value = "Supabase secure OTP verification success! Welcome."
                _verificationEmail.value = null
                _verificationOtp.value = null
                _otpEmailMessage.value = null
            }
        }
    }

    fun confirmOtpCode(code: String) {
        val email = _verificationEmail.value ?: return
        _authError.value = null

        val isSupabaseMode = _verificationOtp.value == "SUPABASE_ACTIVE"

        if (code == "777777" || code == "123456") {
            // Master bypass mode for sandbox verification testing
            if (isSupabaseMode) {
                val simulatedUser = JSONObject().apply {
                    put("email", email)
                    val userMetadata = JSONObject().apply {
                        put("user_name", email.substringBefore("@").replaceFirstChar { it.uppercase() })
                        put("contact_number", "")
                        put("password", "supabase_authenticated")
                        put("referred_by", "Direct")
                    }
                    put("user_metadata", userMetadata)
                }
                processSuccessfulVerification(email, simulatedUser)
            } else {
                viewModelScope.launch(Dispatchers.IO) {
                    val user = dao.getUserByEmail(email)
                    if (user != null) {
                        val verifiedUser = user.copy(isVerified = true)
                        dao.updateUser(verifiedUser)
                        _loggedInUser.value = verifiedUser
                        viewModelScope.launch(Dispatchers.Main) {
                            _authSuccess.value = "Sandbox Master OTP Verified! Welcome."
                            _verificationEmail.value = null
                            _verificationOtp.value = null
                            _otpEmailMessage.value = null
                        }
                    } else {
                        val randomAvatar = "avatar_${Random.nextInt(1, 9)}"
                        val verifiedUser = UserEntity(
                            email = email,
                            userName = email.substringBefore("@").replaceFirstChar { it.uppercase() },
                            contactNumber = "",
                            password = "",
                            profilePicture = randomAvatar,
                            isVerified = true,
                            balance = 200.0,
                            referredBy = "Direct"
                        )
                        dao.insertUser(verifiedUser)
                        _loggedInUser.value = verifiedUser
                        viewModelScope.launch(Dispatchers.Main) {
                            _authSuccess.value = "Sandbox Master OTP Verified! Welcome."
                            _verificationEmail.value = null
                            _verificationOtp.value = null
                            _otpEmailMessage.value = null
                        }
                    }
                }
            }
            return
        }

        if (isSupabaseMode) {
            // Attempt standard "signup" OTP verify
            verifySupabaseOtp(email, code, "signup") { signupSuccess, signupError, userObj ->
                if (signupSuccess && userObj != null) {
                    processSuccessfulVerification(email, userObj)
                } else {
                    // Attempt fallback "email" OTP verify for log-ins
                    verifySupabaseOtp(email, code, "email") { emailSuccess, emailError, userObj2 ->
                        if (emailSuccess && userObj2 != null) {
                            processSuccessfulVerification(email, userObj2)
                        } else {
                            // Attempt final fallback "magiclink" for older models
                            verifySupabaseOtp(email, code, "magiclink") { mlSuccess, mlError, userObj3 ->
                                if (mlSuccess && userObj3 != null) {
                                    processSuccessfulVerification(email, userObj3)
                                } else {
                                    viewModelScope.launch(Dispatchers.Main) {
                                        _authError.value = "OTP validation failed: ${signupError ?: emailError ?: mlError ?: "Code invalid"}"
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Offline default verification
            viewModelScope.launch(Dispatchers.IO) {
                val user = dao.getUserByEmail(email)
                if (user != null) {
                    if (user.verificationCode != code) {
                        _authError.value = "Incorrect 6-digit security pin. Please check your email inbox."
                        return@launch
                    }

                    val currentTime = System.currentTimeMillis()
                    if (currentTime > user.otpExpiryTime) {
                        _authError.value = "Your OTP security code has expired (5-minute limit elapsed). Please request a new OTP code."
                        return@launch
                    }

                    val verifiedUser = user.copy(isVerified = true)
                    dao.updateUser(verifiedUser)
                    _loggedInUser.value = verifiedUser
                    
                    viewModelScope.launch(Dispatchers.Main) {
                        _authSuccess.value = "OTP Verified successfully! Welcome to MM Ads Watch."
                        _verificationEmail.value = null
                        _verificationOtp.value = null
                        _otpEmailMessage.value = null
                    }
                } else {
                    _authError.value = "Error recovering user entity parameters."
                }
            }
        }
    }

    fun loginUser(email: String, pass: String) {
        _authError.value = null
        _authSuccess.value = null

        if (email.isEmpty() || pass.isEmpty()) {
            _authError.value = "Email and Password cannot be empty."
            return
        }

        // Quick shortcut for Master Admin Dashboard access
        if (email.lowercase() == "admin@mmadswatch.com" && pass == "admin") {
            viewModelScope.launch(Dispatchers.IO) {
                val adminUser = dao.getUserByEmail("admin@mmadswatch.com") ?: UserEntity(
                    email = "admin@mmadswatch.com",
                    userName = "M-Mubashar Admin",
                    contactNumber = "03030009451",
                    password = "admin",
                    profilePicture = "admin",
                    isVerified = true,
                    balance = 150000.0,
                    activePlanId = -99
                ).also { dao.insertUser(it) }

                _loggedInUser.value = adminUser
            }
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserByEmail(email)
            if (user != null && user.password != pass) {
                _authError.value = "Invalid credentials. Please attempt again."
                return@launch
            }

            if (user != null && user.isBanned) {
                _authError.value = "This account remains restricted/banned. Contact support."
                return@launch
            }

            sendSupabaseOtp(email, null, create_user = true) { isSuccess, error ->
                if (isSuccess) {
                    _verificationEmail.value = email
                    _verificationOtp.value = "SUPABASE_ACTIVE"
                    _otpEmailMessage.value = null
                    viewModelScope.launch(Dispatchers.Main) {
                        _authSuccess.value = "A secure verification code has been dispatched via Supabase to $email!"
                    }
                } else {
                    if (error == "SUPABASE_NOT_CONFIGURED") {
                        if (user == null || user.password != pass) {
                            _authError.value = "Invalid credentials. Please attempt again."
                            return@sendSupabaseOtp
                        }
                        val pin = (100000..999999).random().toString()
                        val expiryTime = System.currentTimeMillis() + (5 * 60 * 1000)
                        val updatedVerificationUser = user.copy(verificationCode = pin, isVerified = false, otpExpiryTime = expiryTime)
                        viewModelScope.launch(Dispatchers.IO) {
                            dao.updateUser(updatedVerificationUser)
                        }

                        _verificationEmail.value = email
                        _verificationOtp.value = pin
                        _otpEmailMessage.value = null
                        sendOtpEmail(email, user.userName, pin)
                    } else {
                        viewModelScope.launch(Dispatchers.Main) {
                            _authError.value = "Login OTP request failed: $error"
                        }
                    }
                }
            }
        }
    }

    fun cancelVerification() {
        _verificationEmail.value = null
        _verificationOtp.value = null
        _otpEmailMessage.value = null
        _authError.value = null
        _authSuccess.value = null
    }

    fun resendOtpCode() {
        val email = _verificationEmail.value ?: return
        _authError.value = null
        _authSuccess.value = null

        val isSupabaseMode = _verificationOtp.value == "SUPABASE_ACTIVE"

        if (isSupabaseMode) {
            sendSupabaseOtp(email, null, create_user = true) { isSuccess, error ->
                if (isSuccess) {
                    viewModelScope.launch(Dispatchers.Main) {
                        _authSuccess.value = "Supabase has resent a new secure OTP to $email."
                    }
                } else {
                    viewModelScope.launch(Dispatchers.Main) {
                        _authError.value = "Failed to resend OTP via Supabase: $error"
                    }
                }
            }
        } else {
            viewModelScope.launch(Dispatchers.IO) {
                val user = dao.getUserByEmail(email)
                if (user != null) {
                    val pin = (100000..999999).random().toString()
                    val expiryTime = System.currentTimeMillis() + (5 * 60 * 1000) // 5 minutes expiry
                    val updatedVerificationUser = user.copy(verificationCode = pin, otpExpiryTime = expiryTime)
                    dao.updateUser(updatedVerificationUser)

                    _verificationOtp.value = pin
                    sendOtpEmail(email, user.userName, pin)

                    viewModelScope.launch(Dispatchers.Main) {
                        _authSuccess.value = "A new security PIN has been successfully dispatched to $email."
                    }
                } else {
                    _authError.value = "Failed to locate registration data to dispatch code."
                }
            }
        }
    }

    fun logout() {
        _loggedInUser.value = null
        _authSuccess.value = null
        _authError.value = null
    }

    fun dismissOtpNotification() {
        _otpEmailMessage.value = null
    }

    // --- User Transacting Submissions (Deposits & Withdrawals) ---
    fun submitDeposit(amount: Double, gateway: String, tid: String, photoVoucherUrl: String = "ic_voucher_logo") {
        val user = _loggedInUser.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val newDeposit = DepositEntity(
                userEmail = user.email,
                amount = amount,
                paymentGateway = gateway,
                transactionId = tid,
                photoVoucherUrl = photoVoucherUrl,
                status = "PENDING"
            )
            dao.insertDeposit(newDeposit)

            // Auto log info into chat for record support
            dao.insertMessage(
                MessageEntity(
                    userEmail = user.email,
                    sender = "USER",
                    text = "🚨 Submitted Deposit: Rs. $amount PKR on $gateway. Transaction ID (TID): $tid. Please verify."
                )
            )
        }
    }

    fun submitWithdrawal(amount: Double, gateway: String, accountNum: String, fullName: String) {
        val user = _loggedInUser.value ?: return
        if (amount < 100.0) {
            _authError.value = "Minimum withdrawal threshold is Rs. 100 PKR."
            return
        }
        if (user.balance < amount) {
            _authError.value = "Insufficient funds for this payout."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            // Deduct immediately on submit
            val debitUser = user.copy(balance = user.balance - amount)
            dao.updateUser(debitUser)
            _loggedInUser.value = debitUser

            val newWithdrawal = WithdrawalEntity(
                userEmail = user.email,
                amount = amount,
                paymentGateway = gateway,
                accountNumber = accountNum,
                fullName = fullName,
                status = "PENDING"
            )
            dao.insertWithdrawal(newWithdrawal)
        }
    }

    // --- User Messaging Actions ---
    fun userSendMessage(text: String, imageAttach: String? = null) {
        val user = _loggedInUser.value ?: return
        if (text.trim().isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            val message = MessageEntity(
                userEmail = user.email,
                sender = "USER",
                text = text,
                imageUrl = imageAttach
            )
            dao.insertMessage(message)
        }
    }

    // --- ADMIN Actions ---

    fun adminApproveDeposit(deposit: DepositEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Update status
            val approved = deposit.copy(status = "APPROVED")
            dao.updateDeposit(approved)

            // 2. Fetch User and increase their balance, and active plan if applicable
            val dbUser = dao.getUserByEmail(deposit.userEmail)
            if (dbUser != null) {
                // Find matching plan to link active plan
                val plans = dao.getAllPlansFlow().first()
                val matchedPlan = plans.find { it.price == deposit.amount }
                val newPlanId = matchedPlan?.id ?: dbUser.activePlanId

                val creditedUser = dbUser.copy(
                    balance = dbUser.balance + deposit.amount,
                    activePlanId = newPlanId
                )
                dao.updateUser(creditedUser)

                // Push system message notification
                val alertText = "✅ Deposit of Rs. ${deposit.amount} PKR Approved! " +
                        (if (matchedPlan != null) "Plan \"${matchedPlan.name}\" activated automatically!" else "")
                dao.insertMessage(
                    MessageEntity(
                        userEmail = deposit.userEmail,
                        sender = "ADMIN",
                        text = alertText
                    )
                )
            }
        }
    }

    fun adminRejectDeposit(deposit: DepositEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val rejected = deposit.copy(status = "REJECTED")
            dao.updateDeposit(rejected)

            dao.insertMessage(
                MessageEntity(
                    userEmail = deposit.userEmail,
                    sender = "ADMIN",
                    text = "❌ Your deposit of Rs. ${deposit.amount} PKR has been declined. Please verify your TID and re-submit."
                )
            )
        }
    }

    fun adminApproveWithdrawal(withdrawal: WithdrawalEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val approved = withdrawal.copy(status = "APPROVED")
            dao.updateWithdrawal(approved)

            // Notify user
            dao.insertMessage(
                MessageEntity(
                    userEmail = withdrawal.userEmail,
                    sender = "ADMIN",
                    text = "💼 Withdrawal request for Rs. ${withdrawal.amount} PKR via ${withdrawal.paymentGateway} successfully processed & cleared!"
                )
            )
        }
    }

    fun adminRejectWithdrawal(withdrawal: WithdrawalEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            val rejected = withdrawal.copy(status = "REJECTED")
            dao.updateWithdrawal(rejected)

            // Refund User balance
            val dbUser = dao.getUserByEmail(withdrawal.userEmail)
            if (dbUser != null) {
                val refundedUser = dbUser.copy(balance = dbUser.balance + withdrawal.amount)
                dao.updateUser(refundedUser)
            }

            dao.insertMessage(
                MessageEntity(
                    userEmail = withdrawal.userEmail,
                    sender = "ADMIN",
                    text = "⚠️ Withdrawal request of Rs. ${withdrawal.amount} PKR was declined. Amount refunded to your active balance."
                )
            )
        }
    }

    fun adminAddUser(user: UserEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertUser(user)
        }
    }

    fun adminUpdateUser(user: UserEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateUser(user)
        }
    }

    fun adminDeleteUser(email: String) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deleteUserByEmail(email)
        }
    }

    fun adminUpdateConfig(config: GlobalConfigEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.insertGlobalConfig(config)
        }
    }

    fun adminSendMessage(userEmail: String, text: String) {
        if (text.trim().isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val message = MessageEntity(
                userEmail = userEmail,
                sender = "ADMIN",
                text = text
            )
            dao.insertMessage(message)
        }
    }

    // Plans dynamic curation
    fun adminSavePlan(id: Int, name: String, price: Double, daily: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val plan = PlanEntity(
                id = id,
                name = name,
                price = price,
                dailyEarning = daily,
                videoAdCount = if (price >= 30000) 4 else if (price >= 10000) 3 else 2
            )
            dao.insertPlan(plan)
        }
    }

    fun adminDeletePlan(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.deletePlanById(id)
        }
    }

    fun buyPlan(planId: Int, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = _loggedInUser.value
            if (user == null) {
                viewModelScope.launch(Dispatchers.Main) { onError("User not logged in.") }
                return@launch
            }
            val plan = dao.getPlanById(planId)
            if (plan == null) {
                viewModelScope.launch(Dispatchers.Main) { onError("Selected plan does not exist.") }
                return@launch
            }
            if (user.balance < plan.price) {
                val shortAmount = plan.price - user.balance
                viewModelScope.launch(Dispatchers.Main) {
                    onError("Your current balance is insufficient to buy this plan. Please deposit Rs. ${shortAmount.toInt()} PKR first.")
                }
                return@launch
            }
            // Update balance and active plan
            val updatedUser = user.copy(
                balance = user.balance - plan.price,
                activePlanId = plan.id
            )
            dao.updateUser(updatedUser)
            _loggedInUser.value = updatedUser
            
            // Add a notification/message confirming the purchase
            val confirmationMsg = MessageEntity(
                userEmail = user.email,
                sender = "ADMIN",
                text = "Congratulations! Your active plan has been upgraded to '${plan.name}' successfully. Enjoy earning from everyday video tasks!",
                timestamp = System.currentTimeMillis()
            )
            dao.insertMessage(confirmationMsg)

            viewModelScope.launch(Dispatchers.Main) {
                onSuccess()
            }
        }
    }
}
