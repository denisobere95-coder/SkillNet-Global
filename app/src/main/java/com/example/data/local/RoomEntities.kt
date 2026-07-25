package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Denis Obere Alumasi",
    val headline: String = "Senior Lead Mobile & Cloud Solutions Architect",
    val email: String = "denisobere95@gmail.com",
    val location: String = "Nairobi, Kenya (Remote Worldwide)",
    val bio: String = "Experienced Software Engineer & Lead App Builder specializing in modern Kotlin Android applications, Cloud Firestore architecture, Jetpack Compose, and AI integration with Gemini.",
    val topSkills: String = "Kotlin, Jetpack Compose, Room DB, Firebase, Cloud Architecture, System Design, REST APIs",
    val experienceSummary: String = "Lead Developer @ SkillNet Global (2022 - Present)\nArchitected offline-first mobile apps and AI-powered job matching engines.\n\nSoftware Engineering Consultant (2020 - 2022)\nEngineered high-performance enterprise systems for international clients.",
    val education: String = "B.Sc. Computer Science & Software Engineering\nCertified Google Cloud Architect & AI Developer",
    val selectedTemplate: String = "Modern Tech"
)

@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val company: String,
    val companyLogoUrl: String = "",
    val location: String,
    val jobCategory: String, // "Remote Jobs", "Local Jobs", "Freelance Marketplace"
    val jobType: String, // "Full-time", "Contract", "Gig"
    val salary: String,
    val currency: String = "USD",
    val description: String,
    val requiredSkills: String,
    val matchScore: Int,
    val matchReasons: String,
    val isSaved: Boolean = false,
    val isApplied: Boolean = false,
    val postedDate: String = "Today"
)

@Entity(tableName = "certificates")
data class CertificateEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val skillCategory: String,
    val scorePercentage: Int,
    val issueDate: String,
    val verificationCode: String,
    val issuer: String = "SkillNet Global Verification Authority",
    val isVerifiedOnChain: Boolean = true
)

@Entity(tableName = "interview_records")
data class InterviewRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val roleTitle: String,
    val question: String,
    val userAnswer: String,
    val score: Int, // 0 to 100
    val feedback: String,
    val strengths: String,
    val areasToImprove: String,
    val sampleAnswer: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val type: String, // "EARNINGS", "WITHDRAWAL", "BONUS"
    val amountUSD: Double,
    val currencyLocalSymbol: String = "KSh",
    val localAmount: Double,
    val date: String,
    val status: String = "Completed", // "Completed", "Processing"
    val referenceCode: String
)
