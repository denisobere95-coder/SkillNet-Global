package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    // --- Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getProfileFlow(): Flow<ProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: ProfileEntity)

    // --- Jobs ---
    @Query("SELECT * FROM jobs ORDER BY id ASC")
    fun getAllJobs(): Flow<List<JobEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJobs(jobs: List<JobEntity>)

    @Query("UPDATE jobs SET isSaved = :isSaved WHERE id = :jobId")
    suspend fun updateJobSavedStatus(jobId: Int, isSaved: Boolean)

    @Query("UPDATE jobs SET isApplied = :isApplied WHERE id = :jobId")
    suspend fun updateJobAppliedStatus(jobId: Int, isApplied: Boolean)

    // --- Certificates ---
    @Query("SELECT * FROM certificates ORDER BY id DESC")
    fun getAllCertificates(): Flow<List<CertificateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCertificate(certificate: CertificateEntity)

    // --- Interview Records ---
    @Query("SELECT * FROM interview_records ORDER BY timestamp DESC")
    fun getAllInterviewRecords(): Flow<List<InterviewRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInterviewRecord(record: InterviewRecordEntity)

    // --- Wallet Transactions ---
    @Query("SELECT * FROM wallet_transactions ORDER BY id DESC")
    fun getAllTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: WalletTransactionEntity)
}
