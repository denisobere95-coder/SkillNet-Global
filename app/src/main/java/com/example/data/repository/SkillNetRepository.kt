package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.local.CertificateEntity
import com.example.data.local.InterviewRecordEntity
import com.example.data.local.JobEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.remote.FirestoreService
import com.example.data.remote.GeminiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class SkillNetRepository(
    private val dao: AppDao,
    private val geminiService: GeminiService,
    private val firestoreService: FirestoreService = FirestoreService()
) {

    val profileFlow: Flow<ProfileEntity?> = dao.getProfileFlow()
    val allJobsFlow: Flow<List<JobEntity>> = dao.getAllJobs()
    val certificatesFlow: Flow<List<CertificateEntity>> = dao.getAllCertificates()
    val interviewRecordsFlow: Flow<List<InterviewRecordEntity>> = dao.getAllInterviewRecords()
    val walletTransactionsFlow: Flow<List<WalletTransactionEntity>> = dao.getAllTransactions()

    suspend fun seedInitialDataIfEmpty() {
        // 1. Sync User CV / Profile with Firestore
        var existingProfile = dao.getProfile()
        if (existingProfile == null) {
            val firestoreProfile = firestoreService.fetchUserCvData()
            if (firestoreProfile != null) {
                existingProfile = firestoreProfile
                dao.saveProfile(firestoreProfile)
            } else {
                val newProfile = ProfileEntity()
                dao.saveProfile(newProfile)
                firestoreService.saveUserCvData(newProfile)
                existingProfile = newProfile
            }
        } else {
            firestoreService.saveUserCvData(existingProfile)
        }

        // 2. Sync Jobs with Firestore
        val currentJobs = dao.getAllJobs().firstOrNull() ?: emptyList()
        val firestoreJobs = firestoreService.fetchJobPostings()

        if (firestoreJobs.isNotEmpty()) {
            dao.insertJobs(firestoreJobs)
        } else if (currentJobs.isEmpty()) {
            val initialJobs = listOf(
                JobEntity(
                    title = "Senior Android / Kotlin Engineer",
                    company = "FinTech Global UK",
                    location = "Remote (EMEA / LatAm / Asia)",
                    jobCategory = "Remote Jobs",
                    jobType = "Full-time",
                    salary = "\$4,500 - \$6,200",
                    currency = "USD",
                    description = "We are seeking a high-skilled Kotlin developer to architect offline-first mobile wallet features, modern Jetpack Compose UI, and real-time security modules for emerging market micro-payments.",
                    requiredSkills = "Kotlin, Jetpack Compose, Room, Coroutines, System Design, REST APIs",
                    matchScore = 96,
                    matchReasons = "• 100% skill match in Kotlin & Jetpack Compose\n• Verified SkillNet Digital Certificate in Mobile Architecture\n• Strong background in fintech micro-payments"
                ),
                JobEntity(
                    title = "Remote Executive Virtual Assistant",
                    company = "Apex Ventures San Francisco",
                    location = "Remote Worldwide",
                    jobCategory = "Remote Jobs",
                    jobType = "Full-time",
                    salary = "\$1,800 - \$2,500",
                    currency = "USD",
                    description = "Manage complex C-suite calendar scheduling, international travel logistics, email triage, and executive reporting across US PST & European time zones.",
                    requiredSkills = "Executive Support, Calendar Triage, Google Workspace, English Fluency, Slack",
                    matchScore = 88,
                    matchReasons = "• High score in AI Interview Coach communication assessment\n• Experience in multi-timezone scheduling"
                ),
                JobEntity(
                    title = "Solar Grid & Inverter Technician",
                    company = "SunPower Distributed MicroGrids",
                    location = "Nairobi Industrial Area & Regional Sites",
                    jobCategory = "Local Jobs",
                    jobType = "Contract",
                    salary = "KSh 120,000 - 180,000",
                    currency = "KES",
                    description = "Field technician responsible for commercial solar inverter installation, battery storage diagnostics, and grid synchronization compliance across regional hubs.",
                    requiredSkills = "Solar Inverters, High-Voltage Safety, Battery Diagnostics, Wiring",
                    matchScore = 91,
                    matchReasons = "• Verified Trade Skill Certificate in Solar Engineering\n• Proximity to regional installation hubs"
                ),
                JobEntity(
                    title = "E-Commerce UI/UX & Brand Designer",
                    company = "Shopify Merchant Network",
                    location = "Freelance / Global",
                    jobCategory = "Freelance Marketplace",
                    jobType = "Gig / Milestone",
                    salary = "\$850 Fixed Contract",
                    currency = "USD",
                    description = "Redesign a mobile-first e-commerce checkout flow for a fast-growing fashion brand. High priority on dark mode aesthetics, micro-interactions, and conversion rate optimization.",
                    requiredSkills = "Figma, UI/UX Design, E-commerce, Design Systems, Prototyping",
                    matchScore = 85,
                    matchReasons = "• Strong portfolio match\n• Top-rated freelancer status on SkillNet Network"
                ),
                JobEntity(
                    title = "AI Prompt & Data Annotation Specialist",
                    company = "Cognitive AI Labs USA",
                    location = "Remote Worldwide",
                    jobCategory = "Remote Jobs",
                    jobType = "Part-time",
                    salary = "\$22 / hour",
                    currency = "USD",
                    description = "Evaluate, rate, and refine multimodal LLM outputs for code accuracy, tone, and logical consistency. Flexible working hours with weekly instant payout.",
                    requiredSkills = "Python, Logical Reasoning, Technical Writing, Prompt Engineering",
                    matchScore = 93,
                    matchReasons = "• Passed SkillNet AI Prompt Evaluation Assessment\n• Immediate availability for remote micro-tasks"
                )
            )
            dao.insertJobs(initialJobs)
            firestoreService.saveJobPostings(initialJobs)
        } else {
            firestoreService.saveJobPostings(currentJobs)
        }

        // 3. Sync Skill Verifications / Certificates with Firestore
        val currentCerts = dao.getAllCertificates().firstOrNull() ?: emptyList()
        val firestoreCerts = firestoreService.fetchSkillVerifications()

        if (firestoreCerts.isNotEmpty()) {
            for (c in firestoreCerts) {
                dao.insertCertificate(c)
            }
        } else if (currentCerts.isEmpty()) {
            val initialCerts = listOf(
                CertificateEntity(
                    title = "Mobile App Architecture & Kotlin Master",
                    skillCategory = "Software Engineering",
                    scorePercentage = 95,
                    issueDate = "15 Jan 2026",
                    verificationCode = "SKNET-VERIFIED-8921-KT",
                    issuer = "SkillNet Global Verification Authority"
                ),
                CertificateEntity(
                    title = "Global Remote Communication & Agile Workflows",
                    skillCategory = "Professional Skills",
                    scorePercentage = 92,
                    issueDate = "02 Feb 2026",
                    verificationCode = "SKNET-VERIFIED-4012-RC",
                    issuer = "SkillNet Global Verification Authority"
                )
            )
            for (c in initialCerts) {
                dao.insertCertificate(c)
                firestoreService.saveSkillVerification(c)
            }
        } else {
            for (c in currentCerts) {
                firestoreService.saveSkillVerification(c)
            }
        }

        // 4. Seed Wallet Transactions if empty
        val currentTxs = dao.getAllTransactions().firstOrNull() ?: emptyList()
        if (currentTxs.isEmpty()) {
            val initialTxs = listOf(
                WalletTransactionEntity(
                    title = "Milestone 1 Payment: FinTech UK Contract",
                    type = "EARNINGS",
                    amountUSD = 1250.00,
                    currencyLocalSymbol = "KSh",
                    localAmount = 162500.00,
                    date = "Yesterday",
                    status = "Completed",
                    referenceCode = "TX-MPESA-99201"
                ),
                WalletTransactionEntity(
                    title = "Instant M-Pesa Mobile Withdrawal",
                    type = "WITHDRAWAL",
                    amountUSD = 500.00,
                    currencyLocalSymbol = "KSh",
                    localAmount = 65000.00,
                    date = "3 Days Ago",
                    status = "Completed",
                    referenceCode = "TX-MPESA-88102"
                )
            )
            for (t in initialTxs) {
                dao.insertTransaction(t)
            }
        }
    }

    // Profile updates with Firestore sync
    suspend fun updateProfile(profile: ProfileEntity) {
        dao.saveProfile(profile)
        firestoreService.saveUserCvData(profile)
    }

    // Gemini AI integrations
    suspend fun generateAiCvSummary(
        name: String,
        headline: String,
        topSkills: String,
        experience: String,
        education: String = ""
    ): String {
        return geminiService.generateCvSummary(name, headline, topSkills, experience, education)
    }

    suspend fun generateInterviewQuestion(roleTitle: String, difficulty: String): String {
        return geminiService.generateInterviewQuestion(roleTitle, difficulty)
    }

    suspend fun evaluateInterviewAnswer(roleTitle: String, question: String, answer: String): InterviewRecordEntity {
        val (score, feedback, sample) = geminiService.evaluateInterviewAnswer(roleTitle, question, answer)
        
        val record = InterviewRecordEntity(
            roleTitle = roleTitle,
            question = question,
            userAnswer = answer,
            score = score,
            feedback = feedback,
            strengths = "Clear structural flow, practical situational awareness, and effective core language.",
            areasToImprove = "Incorporate specific metric percentages, latency, or monetary savings achieved.",
            sampleAnswer = sample
        )
        dao.insertInterviewRecord(record)
        firestoreService.saveInterviewRecord(record)
        return record
    }

    suspend fun toggleSaveJob(jobId: Int, isSaved: Boolean) {
        dao.updateJobSavedStatus(jobId, !isSaved)
        firestoreService.updateJobSavedStatus(jobId, !isSaved)
    }

    suspend fun applyToJob(jobId: Int) {
        dao.updateJobAppliedStatus(jobId, true)
        firestoreService.updateJobAppliedStatus(jobId, true)
    }

    suspend fun postNewJob(job: JobEntity) {
        dao.insertJobs(listOf(job))
        firestoreService.saveJobPosting(job)
    }

    suspend fun awardCertificate(title: String, category: String, scorePercentage: Int): CertificateEntity {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val verifyCode = "SKNET-VERIFIED-${UUID.randomUUID().toString().take(8).uppercase()}"

        val cert = CertificateEntity(
            title = title,
            skillCategory = category,
            scorePercentage = scorePercentage,
            issueDate = dateStr,
            verificationCode = verifyCode
        )
        dao.insertCertificate(cert)
        firestoreService.saveSkillVerification(cert)
        return cert
    }

    suspend fun requestPayout(amountUSD: Double, method: String, accountDetails: String): WalletTransactionEntity {
        val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault())
        val dateStr = dateFormat.format(Date())
        val ref = "TX-INSTANT-${UUID.randomUUID().toString().take(6).uppercase()}"

        val tx = WalletTransactionEntity(
            title = "Instant $method Payout ($accountDetails)",
            type = "WITHDRAWAL",
            amountUSD = amountUSD,
            currencyLocalSymbol = "KSh",
            localAmount = amountUSD * 130.0,
            date = dateStr,
            status = "Completed",
            referenceCode = ref
        )
        dao.insertTransaction(tx)
        return tx
    }
}

