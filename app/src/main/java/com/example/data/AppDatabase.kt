package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Dao
interface AppDao {
    // --- Users ---
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("DELETE FROM users WHERE email = :email")
    suspend fun deleteUserByEmail(email: String)

    // --- Plans ---
    @Query("SELECT * FROM plans ORDER BY price ASC")
    fun getAllPlansFlow(): Flow<List<PlanEntity>>

    @Query("SELECT * FROM plans WHERE id = :id LIMIT 1")
    suspend fun getPlanById(id: Int): PlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(plan: PlanEntity)

    @Update
    suspend fun updatePlan(plan: PlanEntity)

    @Query("DELETE FROM plans WHERE id = :id")
    suspend fun deletePlanById(id: Int)

    // --- Deposits ---
    @Query("SELECT * FROM deposits ORDER BY timestamp DESC")
    fun getAllDepositsFlow(): Flow<List<DepositEntity>>

    @Query("SELECT * FROM deposits WHERE userEmail = :email ORDER BY timestamp DESC")
    fun getDepositsByUser(email: String): Flow<List<DepositEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeposit(deposit: DepositEntity)

    @Update
    suspend fun updateDeposit(deposit: DepositEntity)

    // --- Withdrawals ---
    @Query("SELECT * FROM withdrawals ORDER BY timestamp DESC")
    fun getAllWithdrawalsFlow(): Flow<List<WithdrawalEntity>>

    @Query("SELECT * FROM withdrawals WHERE userEmail = :email ORDER BY timestamp DESC")
    fun getWithdrawalsByUser(email: String): Flow<List<WithdrawalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWithdrawal(withdrawal: WithdrawalEntity)

    @Update
    suspend fun updateWithdrawal(withdrawal: WithdrawalEntity)

    // --- Support Messages ---
    @Query("SELECT * FROM messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE userEmail = :email ORDER BY timestamp ASC")
    fun getMessagesByUser(email: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    // --- Configuration ---
    @Query("SELECT * FROM global_config WHERE id = 1 LIMIT 1")
    fun getGlobalConfigFlow(): Flow<GlobalConfigEntity?>

    @Query("SELECT * FROM global_config WHERE id = 1 LIMIT 1")
    suspend fun getGlobalConfig(): GlobalConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGlobalConfig(config: GlobalConfigEntity)
}

@Database(
    entities = [
        UserEntity::class,
        PlanEntity::class,
        DepositEntity::class,
        WithdrawalEntity::class,
        MessageEntity::class,
        GlobalConfigEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mm_ads_watch_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(DatabaseSeederCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseSeederCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    INSTANCE?.let { database ->
                        val dao = database.appDao()

                        // 1. Seed Global Configuration
                        dao.insertGlobalConfig(GlobalConfigEntity())

                        // 2. Seed Default Plans (Exactly 10 tiers with sequential video counts 1 to 10)
                        dao.insertPlan(PlanEntity(id = 1, name = "Starter Star (Tier 1)", price = 1000.0, dailyEarning = 60.0, videoAdCount = 1))
                        dao.insertPlan(PlanEntity(id = 2, name = "Silver Star (Tier 2)", price = 3000.0, dailyEarning = 180.0, videoAdCount = 2))
                        dao.insertPlan(PlanEntity(id = 3, name = "Gold Elite (Tier 3)", price = 5000.0, dailyEarning = 310.0, videoAdCount = 3))
                        dao.insertPlan(PlanEntity(id = 4, name = "Diamond King (Tier 4)", price = 10000.0, dailyEarning = 650.0, videoAdCount = 4))
                        dao.insertPlan(PlanEntity(id = 5, name = "Royal Diamond (Tier 5)", price = 15000.0, dailyEarning = 1050.0, videoAdCount = 5))
                        dao.insertPlan(PlanEntity(id = 6, name = "Imperial Crown (Tier 6)", price = 25000.0, dailyEarning = 1850.0, videoAdCount = 6))
                        dao.insertPlan(PlanEntity(id = 7, name = "Apex Overlord (Tier 7)", price = 40000.0, dailyEarning = 3100.0, videoAdCount = 7))
                        dao.insertPlan(PlanEntity(id = 8, name = "Zenith Master (Tier 8)", price = 60000.0, dailyEarning = 4800.0, videoAdCount = 8))
                        dao.insertPlan(PlanEntity(id = 9, name = "Cosmic Elder (Tier 9)", price = 100000.0, dailyEarning = 8500.0, videoAdCount = 9))
                        dao.insertPlan(PlanEntity(id = 10, name = "Supreme Deity (Tier 10)", price = 200000.0, dailyEarning = 18000.0, videoAdCount = 10))

                        // 3. Seed Default Admin User & Demo Users
                        dao.insertUser(
                            UserEntity(
                                email = "admin@mmadswatch.com",
                                userName = "M-Mubashar Admin",
                                contactNumber = "03030009451",
                                password = "admin",
                                profilePicture = "admin",
                                isVerified = true,
                                balance = 150000.0,
                                activePlanId = -99 // Signals master admin
                            )
                        )

                        dao.insertUser(
                            UserEntity(
                                email = "user@example.com",
                                userName = "Ahmed Raza",
                                contactNumber = "03001234567",
                                password = "user123",
                                profilePicture = "user1",
                                isVerified = true,
                                balance = 1250.0,
                                activePlanId = 2 // Silver Star
                            )
                        )

                        dao.insertUser(
                            UserEntity(
                                email = "restricted@example.com",
                                userName = "Banned Sajid",
                                contactNumber = "03009998877",
                                password = "user123",
                                profilePicture = "user2",
                                isVerified = true,
                                balance = 350.0,
                                activePlanId = 1, // Starter Star
                                isTaskRestricted = true // Task module locked! Shows referral notice.
                            )
                        )

                        // 4. Seed Mock Interactions & Ledger History to make the dashboard look populated
                        dao.insertDeposit(
                            DepositEntity(
                                userEmail = "user@example.com",
                                amount = 3000.0,
                                paymentGateway = "JazzCash",
                                transactionId = "81273948510",
                                photoVoucherUrl = "placeholder_voucher",
                                status = "APPROVED",
                                timestamp = System.currentTimeMillis() - 86450000
                            )
                        )

                        dao.insertDeposit(
                            DepositEntity(
                                userEmail = "user@example.com",
                                amount = 1000.0,
                                paymentGateway = "EasyPaisa",
                                transactionId = "29481057410",
                                photoVoucherUrl = "placeholder_voucher",
                                status = "PENDING",
                                timestamp = System.currentTimeMillis() - 100000
                            )
                        )

                        dao.insertWithdrawal(
                            WithdrawalEntity(
                                userEmail = "user@example.com",
                                amount = 500.0,
                                paymentGateway = "EasyPaisa",
                                accountNumber = "03001234567",
                                fullName = "Ahmed Raza",
                                status = "APPROVED",
                                timestamp = System.currentTimeMillis() - 500000
                            )
                        )

                        dao.insertWithdrawal(
                            WithdrawalEntity(
                                userEmail = "restricted@example.com",
                                amount = 150.0,
                                paymentGateway = "JazzCash",
                                accountNumber = "03009998877",
                                fullName = "Banned Sajid",
                                status = "PENDING",
                                timestamp = System.currentTimeMillis() - 50000
                            )
                        )

                        // 5. Seed Support Logs
                        dao.insertMessage(
                            MessageEntity(
                                userEmail = "user@example.com",
                                sender = "USER",
                                text = "Hello! I sent 3000 PKR via JazzCash, please approve my deposit.",
                                timestamp = System.currentTimeMillis() - 86500000
                            )
                        )
                        dao.insertMessage(
                            MessageEntity(
                                userEmail = "user@example.com",
                                sender = "ADMIN",
                                text = "Hello Ahmed! Deposit has been verified and Silver Star plan activated. Happy Earning!",
                                timestamp = System.currentTimeMillis() - 86450000
                            )
                        )
                        dao.insertMessage(
                            MessageEntity(
                                userEmail = "user@example.com",
                                sender = "USER",
                                text = "Thank you admin! You are super fast.",
                                timestamp = System.currentTimeMillis() - 86400000
                            )
                        )
                    }
                }
            }
        }
    }
}
