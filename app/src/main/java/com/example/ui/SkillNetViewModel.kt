package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CertificateEntity
import com.example.data.local.InterviewRecordEntity
import com.example.data.local.JobEntity
import com.example.data.local.ProfileEntity
import com.example.data.local.WalletTransactionEntity
import com.example.data.remote.GeminiService
import com.example.data.repository.SkillNetRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class JobsUiState(
    val selectedCategory: String = "All", // "All", "Remote Jobs", "Local Jobs", "Freelance Marketplace"
    val searchQuery: String = "",
    val selectedJob: JobEntity? = null,
    val isApplying: Boolean = false,
    val applySuccessMessage: String? = null
)

data class CvUiState(
    val isGeneratingSummary: Boolean = false,
    val selectedTemplate: String = "Modern Tech", // "Modern Tech", "Executive Minimal", "Creative Spark"
    val statusMessage: String? = null
)

data class InterviewUiState(
    val selectedRole: String = "Senior Android Developer",
    val selectedDifficulty: String = "Medium",
    val currentQuestion: String = "How do you manage complex UI state and prevent memory leaks in Kotlin Coroutines?",
    val userAnswer: String = "",
    val isGeneratingQuestion: Boolean = false,
    val isEvaluatingAnswer: Boolean = false,
    val isRecordingMic: Boolean = false,
    val lastEvaluationResult: InterviewRecordEntity? = null,
    val evaluationMessage: String? = null
)

data class QuizQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

data class VerificationUiState(
    val selectedCategory: String = "Software Engineering",
    val isQuizActive: Boolean = false,
    val currentQuestionIndex: Int = 0,
    val userScore: Int = 0,
    val selectedOptionIndex: Int? = null,
    val quizCompletedCertificate: CertificateEntity? = null,
    val questions: List<QuizQuestion> = emptyList()
)

data class WalletUiState(
    val isPayoutModalOpen: Boolean = false,
    val payoutAmountText: String = "250.00",
    val payoutMethod: String = "M-Pesa Mobile Money", // "M-Pesa Mobile Money", "Local Bank Wire", "Crypto USDC"
    val payoutAccount: String = "+254 712 345 678",
    val isProcessingPayout: Boolean = false,
    val payoutSuccessRef: String? = null
)

class SkillNetViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = SkillNetRepository(db.appDao(), GeminiService())

    init {
        viewModelScope.launch {
            repository.seedInitialDataIfEmpty()
        }
    }

    // Flows from Repository
    val profileState: StateFlow<ProfileEntity?> = repository.profileFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val allJobs: StateFlow<List<JobEntity>> = repository.allJobsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val certificatesState: StateFlow<List<CertificateEntity>> = repository.certificatesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val interviewRecordsState: StateFlow<List<InterviewRecordEntity>> = repository.interviewRecordsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val walletTransactionsState: StateFlow<List<WalletTransactionEntity>> = repository.walletTransactionsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // UI state flows
    private val _jobsUiState = MutableStateFlow(JobsUiState())
    val jobsUiState: StateFlow<JobsUiState> = _jobsUiState.asStateFlow()

    private val _cvUiState = MutableStateFlow(CvUiState())
    val cvUiState: StateFlow<CvUiState> = _cvUiState.asStateFlow()

    private val _interviewUiState = MutableStateFlow(InterviewUiState())
    val interviewUiState: StateFlow<InterviewUiState> = _interviewUiState.asStateFlow()

    private val _verificationUiState = MutableStateFlow(VerificationUiState())
    val verificationUiState: StateFlow<VerificationUiState> = _verificationUiState.asStateFlow()

    private val _walletUiState = MutableStateFlow(WalletUiState())
    val walletUiState: StateFlow<WalletUiState> = _walletUiState.asStateFlow()

    // Jobs handlers
    fun selectJobCategory(category: String) {
        _jobsUiState.value = _jobsUiState.value.copy(selectedCategory = category)
    }

    fun updateJobSearchQuery(query: String) {
        _jobsUiState.value = _jobsUiState.value.copy(searchQuery = query)
    }

    fun selectJobForDetails(job: JobEntity?) {
        _jobsUiState.value = _jobsUiState.value.copy(selectedJob = job, applySuccessMessage = null)
    }

    fun toggleSaveJob(jobId: Int, currentSaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSaveJob(jobId, currentSaved)
        }
    }

    fun applyToJob(jobId: Int) {
        viewModelScope.launch {
            _jobsUiState.value = _jobsUiState.value.copy(isApplying = true)
            kotlinx.coroutines.delay(1000)
            repository.applyToJob(jobId)
            _jobsUiState.value = _jobsUiState.value.copy(
                isApplying = false,
                applySuccessMessage = "Application submitted! Your verified SkillNet profile & digital CV have been delivered to the hiring team."
            )
        }
    }

    fun postJob(
        title: String,
        company: String,
        location: String,
        category: String,
        jobType: String,
        salary: String,
        skills: String,
        description: String
    ) {
        viewModelScope.launch {
            val newJob = JobEntity(
                title = title,
                company = company,
                location = location,
                jobCategory = category,
                jobType = jobType,
                salary = salary,
                requiredSkills = skills,
                description = description,
                matchScore = 95,
                matchReasons = "• Newly posted verified opportunity on SkillNet Cloud Firestore",
                postedDate = "Just now"
            )
            repository.postNewJob(newJob)
        }
    }

    // Profile & CV Builder Handlers
    fun updateProfileData(
        name: String,
        headline: String,
        location: String,
        bio: String,
        skills: String,
        experience: String,
        education: String = ""
    ) {
        viewModelScope.launch {
            val current = profileState.value ?: ProfileEntity()
            val updated = current.copy(
                name = name,
                headline = headline,
                location = location,
                bio = bio,
                topSkills = skills,
                experienceSummary = experience,
                education = education.ifBlank { current.education }
            )
            repository.updateProfile(updated)
            _cvUiState.value = _cvUiState.value.copy(statusMessage = "Profile saved successfully!")
        }
    }

    fun selectCvTemplate(templateName: String) {
        _cvUiState.value = _cvUiState.value.copy(selectedTemplate = templateName)
        viewModelScope.launch {
            profileState.value?.let {
                repository.updateProfile(it.copy(selectedTemplate = templateName))
            }
        }
    }

    fun generateAiCvSummary(
        name: String? = null,
        headline: String? = null,
        skills: String? = null,
        experience: String? = null,
        education: String? = null
    ) {
        val currentProfile = profileState.value ?: ProfileEntity()
        val nameToUse = name ?: currentProfile.name
        val headlineToUse = headline ?: currentProfile.headline
        val skillsToUse = skills ?: currentProfile.topSkills
        val expToUse = experience ?: currentProfile.experienceSummary
        val eduToUse = education ?: currentProfile.education

        viewModelScope.launch {
            _cvUiState.value = _cvUiState.value.copy(isGeneratingSummary = true, statusMessage = "Gemini AI crafting executive summary...")
            val generated = repository.generateAiCvSummary(
                name = nameToUse,
                headline = headlineToUse,
                topSkills = skillsToUse,
                experience = expToUse,
                education = eduToUse
            )
            val updatedProfile = currentProfile.copy(
                name = nameToUse,
                headline = headlineToUse,
                topSkills = skillsToUse,
                experienceSummary = expToUse,
                education = eduToUse,
                bio = generated
            )
            repository.updateProfile(updatedProfile)
            _cvUiState.value = _cvUiState.value.copy(isGeneratingSummary = false, statusMessage = "AI summary updated by Gemini!")
        }
    }

    // Interview Coach Handlers
    fun updateInterviewRole(role: String) {
        _interviewUiState.value = _interviewUiState.value.copy(selectedRole = role, userAnswer = "")
        generateNextInterviewQuestion()
    }

    fun updateInterviewAnswerText(text: String) {
        _interviewUiState.value = _interviewUiState.value.copy(userAnswer = text)
    }

    fun toggleMicRecording() {
        val isRecording = _interviewUiState.value.isRecordingMic
        if (!isRecording) {
            _interviewUiState.value = _interviewUiState.value.copy(isRecordingMic = true)
        } else {
            // Simulated voice-to-text input
            val mockDictation = "In my previous project, I solved this by implementing atomic reactive state flows and caching responses in a local Room database with background thread dispatching."
            val updatedAnswer = if (_interviewUiState.value.userAnswer.isBlank()) mockDictation else "${_interviewUiState.value.userAnswer} $mockDictation"
            _interviewUiState.value = _interviewUiState.value.copy(
                isRecordingMic = false,
                userAnswer = updatedAnswer
            )
        }
    }

    fun generateNextInterviewQuestion() {
        viewModelScope.launch {
            _interviewUiState.value = _interviewUiState.value.copy(
                isGeneratingQuestion = true,
                userAnswer = "",
                lastEvaluationResult = null
            )
            val q = repository.generateInterviewQuestion(
                _interviewUiState.value.selectedRole,
                _interviewUiState.value.selectedDifficulty
            )
            _interviewUiState.value = _interviewUiState.value.copy(
                currentQuestion = q,
                isGeneratingQuestion = false
            )
        }
    }

    fun evaluateInterviewAnswer() {
        val role = _interviewUiState.value.selectedRole
        val q = _interviewUiState.value.currentQuestion
        val a = _interviewUiState.value.userAnswer
        if (a.isBlank()) return

        viewModelScope.launch {
            _interviewUiState.value = _interviewUiState.value.copy(isEvaluatingAnswer = true)
            val result = repository.evaluateInterviewAnswer(role, q, a)
            _interviewUiState.value = _interviewUiState.value.copy(
                isEvaluatingAnswer = false,
                lastEvaluationResult = result
            )
        }
    }

    // Skill Verification Quiz Handlers
    fun startSkillQuiz(category: String) {
        val questions = when (category) {
            "Software Engineering" -> listOf(
                QuizQuestion(1, "What is the primary benefit of Jetpack Compose state hoisting?", listOf("Allows direct SQL operations", "Decouples UI layout from state management for reusability & testing", "Compiles Kotlin into JavaScript", "Bypasses thread synchronization"), 1),
                QuizQuestion(2, "In Kotlin Coroutines, which dispatcher is optimized for disk I/O and network requests?", listOf("Dispatchers.Main", "Dispatchers.Default", "Dispatchers.IO", "Dispatchers.Unconfined"), 2),
                QuizQuestion(3, "How does Room Database guarantee thread-safe reactive UI updates?", listOf("By executing raw string queries", "By returning Flow<T> or LiveData<T> observed via background coroutines", "By blocking the main thread during write", "By relying on external cloud webhooks"), 1)
            )
            "Digital Marketing" -> listOf(
                QuizQuestion(1, "Which metric best measures cost-efficiency of user acquisition campaigns?", listOf("Impression Rate", "Customer Acquisition Cost (CAC)", "Bounce Count", "Page Title Length"), 1),
                QuizQuestion(2, "What is the main goal of A/B split testing in email marketing?", listOf("To test server bandwidth", "To compare subject lines or CTA performance against a control group", "To filter spam bots", "To validate SSL certificates"), 1),
                QuizQuestion(3, "In SEO, what does search intent signify?", listOf("The speed of the DNS server", "The underlying purpose behind a user's search query (Informational, Transactional)", "The total backlink domain count", "The pixel density of hero banners"), 1)
            )
            "Solar & Green Tech" -> listOf(
                QuizQuestion(1, "What component converts DC power generated by solar panels into AC power for local grids?", listOf("Inverter", "Charge Controller", "Transformer", "Capacitor Bank"), 0),
                QuizQuestion(2, "What is the safe operating depth of discharge (DoD) for Lithium Iron Phosphate (LiFePO4) solar storage batteries?", listOf("10%", "50%", "80-90%", "100% continuously"), 2),
                QuizQuestion(3, "Why is MPPT (Maximum Power Point Tracking) preferred over PWM charge controllers?", listOf("It is cheaper", "It dynamically adjusts voltage to extract maximum power output from PV panels", "It eliminates wiring requirements", "It operates without sunlight"), 1)
            )
            else -> listOf(
                QuizQuestion(1, "Which approach ensures clear communication in remote C-suite support?", listOf("Informal chat notes", "Structured daily asynchronous digests and calendar block confirmation", "Waiting for weekly meetings", "Random phone calls"), 1),
                QuizQuestion(2, "How do you maintain data privacy when handling confidential client records?", listOf("Store on public cloud folders", "Use encrypted password managers and role-based access controls (RBAC)", "Email in clear text", "Share via instant messaging"), 1),
                QuizQuestion(3, "What is the key principle of Agile sprint planning?", listOf("Setting unchangeable 1-year goals", "Breaking work into short iterative deliverables with continuous feedback", "Eliminating documentation", "Working without deadlines"), 1)
            )
        }

        _verificationUiState.value = VerificationUiState(
            selectedCategory = category,
            isQuizActive = true,
            currentQuestionIndex = 0,
            userScore = 0,
            selectedOptionIndex = null,
            quizCompletedCertificate = null,
            questions = questions
        )
    }

    fun selectQuizOption(optionIndex: Int) {
        _verificationUiState.value = _verificationUiState.value.copy(selectedOptionIndex = optionIndex)
    }

    fun submitQuizAnswer() {
        val state = _verificationUiState.value
        val currentQ = state.questions.getOrNull(state.currentQuestionIndex) ?: return
        val chosen = state.selectedOptionIndex ?: return

        val isCorrect = chosen == currentQ.correctIndex
        val newScore = if (isCorrect) state.userScore + 1 else state.userScore

        if (state.currentQuestionIndex + 1 < state.questions.size) {
            _verificationUiState.value = state.copy(
                currentQuestionIndex = state.currentQuestionIndex + 1,
                userScore = newScore,
                selectedOptionIndex = null
            )
        } else {
            // Quiz completed!
            val total = state.questions.size
            val percentage = ((newScore.toDouble() / total) * 100).toInt()
            
            viewModelScope.launch {
                val certTitle = "Certified ${state.selectedCategory} Professional"
                val cert = repository.awardCertificate(certTitle, state.selectedCategory, percentage)
                _verificationUiState.value = state.copy(
                    isQuizActive = false,
                    quizCompletedCertificate = cert
                )
            }
        }
    }

    fun dismissCertificateDialog() {
        _verificationUiState.value = _verificationUiState.value.copy(quizCompletedCertificate = null)
    }

    // Wallet & Payout Handlers
    fun openPayoutModal() {
        _walletUiState.value = _walletUiState.value.copy(
            isPayoutModalOpen = true,
            payoutSuccessRef = null
        )
    }

    fun closePayoutModal() {
        _walletUiState.value = _walletUiState.value.copy(isPayoutModalOpen = false)
    }

    fun updatePayoutAmount(amountText: String) {
        _walletUiState.value = _walletUiState.value.copy(payoutAmountText = amountText)
    }

    fun updatePayoutMethod(method: String, account: String) {
        _walletUiState.value = _walletUiState.value.copy(payoutMethod = method, payoutAccount = account)
    }

    fun executePayout() {
        val amount = _walletUiState.value.payoutAmountText.toDoubleOrNull() ?: 100.0
        val method = _walletUiState.value.payoutMethod
        val account = _walletUiState.value.payoutAccount

        viewModelScope.launch {
            _walletUiState.value = _walletUiState.value.copy(isProcessingPayout = true)
            kotlinx.coroutines.delay(1200) // Simulated instant settlement network latency
            val tx = repository.requestPayout(amount, method, account)
            _walletUiState.value = _walletUiState.value.copy(
                isProcessingPayout = false,
                isPayoutModalOpen = false,
                payoutSuccessRef = "Payout of \$${tx.amountUSD} (${tx.currencyLocalSymbol} ${tx.localAmount}) initiated via ${tx.title}. Ref: ${tx.referenceCode}"
            )
        }
    }
}
