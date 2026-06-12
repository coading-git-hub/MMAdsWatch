package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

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
    val spinSegments = listOf(0, 50, 0, 75, 0, 100, 0, 125, 0, 150, 0, 175, 0, 200)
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

    fun executeLuckySpin(onDone: (Int) -> Unit) {
        val user = _loggedInUser.value ?: return
        if (user.balance < 50.0) {
            _spinRewardMessage.value = "Insufficient Balance! Spin fee is Rs. 50."
            return
        }

        if (_isSpinning.value) return

        viewModelScope.launch(Dispatchers.IO) {
            _isSpinning.value = true
            _spinRewardMessage.value = null

            // Deduct entry fee Rs. 50 immediately from user balance
            val updatedUser = user.copy(balance = user.balance - 50.0)
            dao.updateUser(updatedUser)
            _loggedInUser.value = updatedUser

            systemTotalSpins++

            // Algorithmic Profit Control: strictly 1 win per 10 spin requests across the system.
            // Under this layout, if it's the 3rd, 13th, 23rd, etc. spin, they win a reward. Otherwise, they get 0.
            val selectedSegmentIndex = if (systemTotalSpins % 10 == 3) {
                // Determine a winning segment index (odd indices: 1, 3, 5, 7, 9, 11, 13 correspond to values 50, 75, 100, 125, 150, 175, 200)
                val winIndices = listOf(1, 3, 5, 7, 9, 11, 13)
                winIndices.random()
            } else {
                // Zero segment index (even indices: 0, 2, 4, 6, 8, 10, 12 correspond to value 0)
                val zeroIndices = listOf(0, 2, 4, 6, 8, 10, 12)
                zeroIndices.random()
            }

            val wonAmount = spinSegments[selectedSegmentIndex]

            // Calculate precise degree offset. Each segment covers 360 / 14 = 25.71 degrees.
            val segmentAngle = 360f / spinSegments.size
            // Angle to point nicely at the segment
            val targetDegrees = 3600f - (selectedSegmentIndex * segmentAngle) - (segmentAngle / 2f)

            _spinResultDegrees.value = targetDegrees

            // Simulate spinning delay
            delay(3200)

            _isSpinning.value = false

            // Credit the wonAmount if any
            if (wonAmount > 0) {
                val finalUser = updatedUser.copy(balance = updatedUser.balance + wonAmount)
                dao.updateUser(finalUser)
                _loggedInUser.value = finalUser
                _spinRewardMessage.value = "Lucky Win! You won Rs. $wonAmount! 🎉"
            } else {
                _spinRewardMessage.value = "Settle on Rs. 0 segment. Try your luck again!"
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

    // --- Authentication Core Actions ---
    fun registerUser(
        name: String,
        phone: String,
        email: String,
        pass: String,
        confirm: String,
        termsChecked: Boolean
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

            // Generate 6 digit pin code
            val pin = (100000..999999).random().toString()
            val randomAvatar = "avatar_${Random.nextInt(1, 9)}"

            val newUser = UserEntity(
                email = email,
                userName = name,
                contactNumber = phone,
                password = pass,
                profilePicture = randomAvatar,
                isVerified = false,
                verificationCode = pin,
                balance = 0.0,
                activePlanId = 0
            )

            dao.insertUser(newUser)
            _verificationEmail.value = email
            _verificationOtp.value = pin
            _otpEmailMessage.value = """
                ✉️ NEW MAIL RETRIEVED
                FROM: MMAdsWatch Verification Hub <verify@mmadswatch.com>
                TO: $email
                
                Hello $name,
                Welcome to MM Ads Watch Official earning community. Your security pin code is:
                
                👉   $pin   👈
                
                Enter this 6-digit code in the app config to authorize your dashboard session immediately.
                MMAdsWatch Security Team
            """.trimIndent()
        }
    }

    fun confirmOtpCode(code: String) {
        val email = _verificationEmail.value ?: return
        val expected = _verificationOtp.value ?: return

        _authError.value = null

        if (code != expected) {
            _authError.value = "Incorrect 6-digit security pin. Please check your email inbox."
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val user = dao.getUserByEmail(email)
            if (user != null) {
                val verifiedUser = user.copy(isVerified = true)
                dao.updateUser(verifiedUser)
                _loggedInUser.value = verifiedUser
                _authSuccess.value = "OTP Verified successfully! Welcome to MM Ads Watch."
                // Clean temporary values
                _verificationEmail.value = null
                _verificationOtp.value = null
                _otpEmailMessage.value = null
            } else {
                _authError.value = "Error recovering user entity parameters."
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
            if (user == null || user.password != pass) {
                _authError.value = "Invalid credentials. Please attempt again."
                return@launch
            }

            if (user.isBanned) {
                _authError.value = "This account remains restricted/banned. Contact support."
                return@launch
            }

            if (!user.isVerified) {
                // Send them to OTP screen again
                val pin = (100000..999999).random().toString()
                val updatedVerificationUser = user.copy(verificationCode = pin)
                dao.updateUser(updatedVerificationUser)

                _verificationEmail.value = email
                _verificationOtp.value = pin
                _otpEmailMessage.value = """
                    ✉️ PIN CODE FORWARDED
                    FROM: MMAdsWatch Verification Hub
                    TO: $email
                    
                    Here is your backup 6-digit access OTP pin:
                    
                    👉   $pin   👈
                    
                    MMAdsWatch Security Hub
                """.trimIndent()
                return@launch
            }

            _loggedInUser.value = user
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
    fun submitDeposit(amount: Double, gateway: String, tid: String) {
        val user = _loggedInUser.value ?: return

        viewModelScope.launch(Dispatchers.IO) {
            val newDeposit = DepositEntity(
                userEmail = user.email,
                amount = amount,
                paymentGateway = gateway,
                transactionId = tid,
                photoVoucherUrl = "ic_voucher_logo",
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
}
