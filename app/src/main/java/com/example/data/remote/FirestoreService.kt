package com.example.data.remote

import android.util.Log
import com.example.data.local.CertificateEntity
import com.example.data.local.InterviewRecordEntity
import com.example.data.local.JobEntity
import com.example.data.local.ProfileEntity
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

class FirestoreService {

    companion object {
        private const val TAG = "FirestoreService"
        private const val COLLECTION_USERS_CV = "users_cv"
        private const val COLLECTION_JOB_POSTINGS = "job_postings"
        private const val COLLECTION_SKILL_VERIFICATIONS = "skill_verifications"
        private const val COLLECTION_INTERVIEW_RECORDS = "interview_verifications"
    }

    private fun getDb(): FirebaseFirestore? {
        return try {
            FirebaseFirestore.getInstance()
        } catch (e: Throwable) {
            Log.w(TAG, "Firestore not initialized: ${e.message}")
            null
        }
    }

    // ==========================================
    // USER CV / PROFILE DATA
    // ==========================================

    suspend fun saveUserCvData(profile: ProfileEntity): Boolean {
        val db = getDb() ?: return false
        return try {
            val cvMap = mapOf(
                "id" to profile.id,
                "name" to profile.name,
                "headline" to profile.headline,
                "email" to profile.email,
                "location" to profile.location,
                "bio" to profile.bio,
                "topSkills" to profile.topSkills,
                "experienceSummary" to profile.experienceSummary,
                "education" to profile.education,
                "selectedTemplate" to profile.selectedTemplate,
                "lastUpdated" to System.currentTimeMillis()
            )
            db.collection(COLLECTION_USERS_CV)
                .document(profile.id.toString())
                .set(cvMap, SetOptions.merge())
                .await()
            Log.d(TAG, "User CV successfully stored in Firestore")
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Error saving User CV to Firestore: ${e.message}")
            false
        }
    }

    suspend fun fetchUserCvData(profileId: Int = 1): ProfileEntity? {
        val db = getDb() ?: return null
        return try {
            val doc = db.collection(COLLECTION_USERS_CV)
                .document(profileId.toString())
                .get()
                .await()

            if (doc.exists()) {
                ProfileEntity(
                    id = (doc.getLong("id") ?: 1L).toInt(),
                    name = doc.getString("name") ?: "Amina Hassan",
                    headline = doc.getString("headline") ?: "",
                    email = doc.getString("email") ?: "",
                    location = doc.getString("location") ?: "",
                    bio = doc.getString("bio") ?: "",
                    topSkills = doc.getString("topSkills") ?: "",
                    experienceSummary = doc.getString("experienceSummary") ?: "",
                    education = doc.getString("education") ?: "",
                    selectedTemplate = doc.getString("selectedTemplate") ?: "Modern Tech"
                )
            } else {
                null
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error fetching User CV from Firestore: ${e.message}")
            null
        }
    }

    // ==========================================
    // JOB POSTINGS
    // ==========================================

    suspend fun saveJobPosting(job: JobEntity): Boolean {
        val db = getDb() ?: return false
        return try {
            val docId = if (job.id != 0) job.id.toString() else System.currentTimeMillis().toString()
            val jobMap = mapOf(
                "id" to job.id,
                "title" to job.title,
                "company" to job.company,
                "companyLogoUrl" to job.companyLogoUrl,
                "location" to job.location,
                "jobCategory" to job.jobCategory,
                "jobType" to job.jobType,
                "salary" to job.salary,
                "currency" to job.currency,
                "description" to job.description,
                "requiredSkills" to job.requiredSkills,
                "matchScore" to job.matchScore,
                "matchReasons" to job.matchReasons,
                "isSaved" to job.isSaved,
                "isApplied" to job.isApplied,
                "postedDate" to job.postedDate
            )
            db.collection(COLLECTION_JOB_POSTINGS)
                .document(docId)
                .set(jobMap, SetOptions.merge())
                .await()
            Log.d(TAG, "Job posting stored in Firestore: ${job.title}")
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Error saving Job posting to Firestore: ${e.message}")
            false
        }
    }

    suspend fun saveJobPostings(jobs: List<JobEntity>): Boolean {
        var allSuccess = true
        for (job in jobs) {
            val success = saveJobPosting(job)
            if (!success) allSuccess = false
        }
        return allSuccess
    }

    suspend fun fetchJobPostings(): List<JobEntity> {
        val db = getDb() ?: return emptyList()
        return try {
            val snapshot = db.collection(COLLECTION_JOB_POSTINGS)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    JobEntity(
                        id = (doc.getLong("id") ?: doc.id.hashCode().toLong()).toInt(),
                        title = doc.getString("title") ?: "",
                        company = doc.getString("company") ?: "",
                        companyLogoUrl = doc.getString("companyLogoUrl") ?: "",
                        location = doc.getString("location") ?: "",
                        jobCategory = doc.getString("jobCategory") ?: "Remote Jobs",
                        jobType = doc.getString("jobType") ?: "Full-time",
                        salary = doc.getString("salary") ?: "",
                        currency = doc.getString("currency") ?: "USD",
                        description = doc.getString("description") ?: "",
                        requiredSkills = doc.getString("requiredSkills") ?: "",
                        matchScore = (doc.getLong("matchScore") ?: 90L).toInt(),
                        matchReasons = doc.getString("matchReasons") ?: "",
                        isSaved = doc.getBoolean("isSaved") ?: false,
                        isApplied = doc.getBoolean("isApplied") ?: false,
                        postedDate = doc.getString("postedDate") ?: "Today"
                    )
                } catch (e: Throwable) {
                    null
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error fetching job postings from Firestore: ${e.message}")
            emptyList()
        }
    }

    suspend fun updateJobSavedStatus(jobId: Int, isSaved: Boolean) {
        val db = getDb() ?: return
        try {
            db.collection(COLLECTION_JOB_POSTINGS)
                .document(jobId.toString())
                .update("isSaved", isSaved)
                .await()
        } catch (e: Throwable) {
            Log.e(TAG, "Error updating job saved status in Firestore: ${e.message}")
        }
    }

    suspend fun updateJobAppliedStatus(jobId: Int, isApplied: Boolean) {
        val db = getDb() ?: return
        try {
            db.collection(COLLECTION_JOB_POSTINGS)
                .document(jobId.toString())
                .update("isApplied", isApplied)
                .await()
        } catch (e: Throwable) {
            Log.e(TAG, "Error updating job applied status in Firestore: ${e.message}")
        }
    }

    // ==========================================
    // SKILL VERIFICATION RECORDS (CERTIFICATES)
    // ==========================================

    suspend fun saveSkillVerification(cert: CertificateEntity): Boolean {
        val db = getDb() ?: return false
        return try {
            val docId = if (cert.verificationCode.isNotEmpty()) cert.verificationCode else cert.id.toString()
            val certMap = mapOf(
                "id" to cert.id,
                "title" to cert.title,
                "skillCategory" to cert.skillCategory,
                "scorePercentage" to cert.scorePercentage,
                "issueDate" to cert.issueDate,
                "verificationCode" to cert.verificationCode,
                "issuer" to cert.issuer,
                "isVerifiedOnChain" to cert.isVerifiedOnChain,
                "createdTimestamp" to System.currentTimeMillis()
            )
            db.collection(COLLECTION_SKILL_VERIFICATIONS)
                .document(docId)
                .set(certMap, SetOptions.merge())
                .await()
            Log.d(TAG, "Skill verification record stored in Firestore: ${cert.title}")
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Error saving skill verification record to Firestore: ${e.message}")
            false
        }
    }

    suspend fun fetchSkillVerifications(): List<CertificateEntity> {
        val db = getDb() ?: return emptyList()
        return try {
            val snapshot = db.collection(COLLECTION_SKILL_VERIFICATIONS)
                .get()
                .await()

            snapshot.documents.mapNotNull { doc ->
                try {
                    CertificateEntity(
                        id = (doc.getLong("id") ?: 0L).toInt(),
                        title = doc.getString("title") ?: "",
                        skillCategory = doc.getString("skillCategory") ?: "",
                        scorePercentage = (doc.getLong("scorePercentage") ?: 90L).toInt(),
                        issueDate = doc.getString("issueDate") ?: "",
                        verificationCode = doc.getString("verificationCode") ?: doc.id,
                        issuer = doc.getString("issuer") ?: "SkillNet Global Verification Authority",
                        isVerifiedOnChain = doc.getBoolean("isVerifiedOnChain") ?: true
                    )
                } catch (e: Throwable) {
                    null
                }
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error fetching skill verifications from Firestore: ${e.message}")
            emptyList()
        }
    }

    // ==========================================
    // INTERVIEW VERIFICATION RECORDS
    // ==========================================

    suspend fun saveInterviewRecord(record: InterviewRecordEntity): Boolean {
        val db = getDb() ?: return false
        return try {
            val docId = if (record.id != 0) record.id.toString() else System.currentTimeMillis().toString()
            val recordMap = mapOf(
                "id" to record.id,
                "roleTitle" to record.roleTitle,
                "question" to record.question,
                "userAnswer" to record.userAnswer,
                "score" to record.score,
                "feedback" to record.feedback,
                "strengths" to record.strengths,
                "areasToImprove" to record.areasToImprove,
                "sampleAnswer" to record.sampleAnswer,
                "timestamp" to record.timestamp
            )
            db.collection(COLLECTION_INTERVIEW_RECORDS)
                .document(docId)
                .set(recordMap, SetOptions.merge())
                .await()
            Log.d(TAG, "Interview verification record stored in Firestore")
            true
        } catch (e: Throwable) {
            Log.e(TAG, "Error saving interview record to Firestore: ${e.message}")
            false
        }
    }
}
