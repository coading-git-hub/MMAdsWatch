package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val email: String,
    val userName: String,
    val contactNumber: String,
    val password: String,
    val profilePicture: String,
    val isVerified: Boolean = false,
    val verificationCode: String = "",
    val balance: Double = 0.0,
    val activePlanId: Int = 0, // 0 = None / Subscription Required
    val isBanned: Boolean = false,
    val isTaskRestricted: Boolean = false, // Targeted "Task-Only" restriction
    val referredBy: String = "Direct",
    val easypaisaCardNo: String = "",
    val easypaisaCardName: String = "",
    val jazzcashCardNo: String = "",
    val jazzcashCardName: String = "",
    val sadapayCardNo: String = "",
    val sadapayCardName: String = "",
    val otpExpiryTime: Long = 0L,
    val lastSpinTimestamp: Long = 0L,
    val dailySpinsUsed: Int = 0
)

@Entity(tableName = "plans")
data class PlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Double,
    val dailyEarning: Double,
    val videoAdCount: Int = 1,
    val validity: String = "Lifetime"
)

@Entity(tableName = "deposits")
data class DepositEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val amount: Double,
    val paymentGateway: String,
    val transactionId: String,
    val photoVoucherUrl: String, // Simulates saved path or design placeholder
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "withdrawals")
data class WithdrawalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val amount: Double,
    val paymentGateway: String,
    val accountNumber: String,
    val fullName: String,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userEmail: String,
    val sender: String, // "USER" or "ADMIN"
    val text: String,
    val imageUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "global_config")
data class GlobalConfigEntity(
    @PrimaryKey val id: Int = 1,
    val jazzCashNumber: String = "03030009451",
    val jazzCashName: String = "M-MUBASHAR",
    val easypaisaNumber: String = "03030009451",
    val easypaisaName: String = "M-MUBASHAR",
    val uPaisaNumber: String = "03030009451",
    val uPaisaName: String = "M-MUBASHAR",
    val sadaPayNumber: String = "03030009451",
    val sadaPayName: String = "M-MUBASHAR",
    val ublBankNumber: String = "1006348720426",
    val ublBankName: String = "M-MUBASHAR",
    val binanceUsdtAddress: String = "TKnNuzkd2cHWEq5pWv6mH29jR3vQSVfctf",
    val tillId: String = "982477980",
    val tillIdName: String = "MM MOBILE",
    val whatsAppChannelUrl: String = "https://whatsapp.com/channel/0029VbCCdzhHQbSCFaqU1c1Q",
    val youtubeAdUrl: String = "https://www.youtube.com/embed/dQw4w9WgXcQ",
    val communityLink: String = "https://t.me/mmads_community",
    val channelLink: String = "https://whatsapp.com/channel/0029VbCCdzhHQbSCFaqU1c1Q",
    val adminWhatsAppNumber: String = "03030009451",
    val customerSupportNumber: String = "03030009451",
    val apkFileUrl: String = "https://example.com/mmads.apk",
    val announcementText: String = "🔥 Welcome to MM Ads! Double Earnings Bonus now active for Elite Tiers. Premium lifetime cashouts. 🔥",
    val instagramLink: String = "https://www.instagram.com/mm_ads_watch?igsh=MWJhMDV5Z3F4MGhkeQ==",
    val facebookLink: String = "https://www.facebook.com/mmadswatching",
    val tiktokLink: String = "https://www.tiktok.com/@mm_ads_watch"
)
