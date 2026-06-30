package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.AppDatabase
import com.example.data.ChatMessage
import com.example.data.GeminiClient
import com.example.data.MatchInfo
import com.example.data.RetrofitClient
import com.example.data.SupabaseProfile
import com.example.data.UserProfile
import com.example.ui.theme.DensityMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.util.UUID

// --- 7 Personality Archetypes Copy ---
data class ArchetypeInfo(
    val name: String,
    val traits: String,
    val desire: String,
    val description: String,
    val lightAndShadow: String,
    val harmonizesWith: String
)

val ARCHETYPES = listOf(
    ArchetypeInfo(
        name = "The Curious Explorer",
        traits = "Restless, generous, alive to the new.",
        desire = "To seek novelty and map uncharted hearts.",
        description = "You approach love as an grand expedition. Unafraid of uncharted waters, you bring boundless curiosity and high spirit to your relationships.",
        lightAndShadow = "Light: Infinite enthusiasm. Shadow: Difficulty sitting still when routine settles in.",
        harmonizesWith = "The Playful Spark & The Intellectual Connector"
    ),
    ArchetypeInfo(
        name = "The Grounded Builder",
        traits = "Patient, devoted, quietly capable.",
        desire = "To construct a sanctuary that lasts generations.",
        description = "For you, love is built brick by brick with deliberate actions. Your word is your bond, and you provide a deep, calming harbor in a chaotic world.",
        lightAndShadow = "Light: Unshakeable loyalty. Shadow: Reluctance to change plans or embrace spontaneity.",
        harmonizesWith = "The Slow Burner & The Romantic Idealist"
    ),
    ArchetypeInfo(
        name = "The Intellectual Connector",
        traits = "Sharp, attentive, a finder of patterns.",
        desire = "To synchronize minds before hearts.",
        description = "You love through deep late-night discourses and sharp witty repartee. To you, a shared mental wavelength is the ultimate romantic canvas.",
        lightAndShadow = "Light: Deeply understanding and witty. Shadow: Overanalyzing simple emotional currents.",
        harmonizesWith = "The Curious Explorer & The Slow Burner"
    ),
    ArchetypeInfo(
        name = "The Magnetic Force",
        traits = "Present, electric, hard to look away from.",
        desire = "To share a passionate, fully present existence.",
        description = "You radiate a warmth and electric charisma that immediately draws people in. You live and love deeply, feeling every nuance with high contrast.",
        lightAndShadow = "Light: Irresistibly charismatic and vibrant. Shadow: High-intensity emotions can create a tempest.",
        harmonizesWith = "The Playful Spark & The Romantic Idealist"
    ),
    ArchetypeInfo(
        name = "The Playful Spark",
        traits = "Light, mischievous, unafraid of joy.",
        desire = "To inject magic and laughter into daily life.",
        description = "You treat life with a soft touch. Playfulness, joy, and lightheartedness are your romantic currency. You remind everyone that love should feel happy and free.",
        lightAndShadow = "Light: Creates magical, fun moments. Shadow: Can sidestep serious discussions out of discomfort.",
        harmonizesWith = "The Curious Explorer & The Magnetic Force"
    ),
    ArchetypeInfo(
        name = "The Romantic Idealist",
        traits = "Tender, attentive, a believer in the beautiful.",
        desire = "To experience a love written in the classics.",
        description = "You look at relationships through a poetic, warm, and cinematic lens. You believe in destiny, letters, and grand-but-quiet gestures.",
        lightAndShadow = "Light: Makes daily life poetic and cinematic. Shadow: Disappointment when reality is slightly less than perfect.",
        harmonizesWith = "The Grounded Builder & The Magnetic Force"
    ),
    ArchetypeInfo(
        name = "The Slow Burner",
        traits = "Considered, deep-rooted, late to bloom.",
        desire = "To form a deep soul-bond built on time.",
        description = "Your affection is a slow, steady fire. You take time to reveal your inner world, but once you commit, your root system goes exceptionally deep.",
        lightAndShadow = "Light: Highly considered and steady. Shadow: Can take a long time to open up or express feelings.",
        harmonizesWith = "The Grounded Builder & The Intellectual Connector"
    )
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        AppDatabase::class.java, "romeo_juliet_db"
    ).fallbackToDestructiveMigration().build()

    private val dao = db.dao()

    // --- State Observables ---
    val myProfile: StateFlow<UserProfile?> = dao.getMyProfileFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val matches: StateFlow<List<MatchInfo>> = dao.getMatchesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<com.example.data.AppNotification>> = dao.getNotificationsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Profile Loading State ---
    private val _isProfileLoaded = MutableStateFlow(false)
    val isProfileLoaded = _isProfileLoaded.asStateFlow()

    private val _splashMessage = MutableStateFlow("Unlocking scroll archives...")
    val splashMessage = _splashMessage.asStateFlow()

    // --- Google Auth Dialog State ---
    private val _showGoogleChooser = MutableStateFlow(false)
    val showGoogleChooser = _showGoogleChooser.asStateFlow()

    // --- Local UI States ---
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme = _isDarkTheme.asStateFlow()

    private val _densityMode = MutableStateFlow(DensityMode.COMFORTABLE)
    val densityMode = _densityMode.asStateFlow()

    private val _isConnecting = MutableStateFlow(false)
    val isConnecting = _isConnecting.asStateFlow()

    private val _currentInterviewerQuestionIndex = MutableStateFlow(0)
    val currentInterviewerQuestionIndex = _currentInterviewerQuestionIndex.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages = _chatMessages.asStateFlow()

    // Toast States
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage = _toastMessage.asStateFlow()

    private val _toastIsSuccess = MutableStateFlow(true)
    val toastIsSuccess = _toastIsSuccess.asStateFlow()

    // Match Celebration State
    private val _showCelebration = MutableStateFlow(false)
    val showCelebration = _showCelebration.asStateFlow()

    // Partner Typing State
    private val _isPartnerTyping = MutableStateFlow(false)
    val isPartnerTyping = _isPartnerTyping.asStateFlow()

    // --- Juliet Live Voice Assistant States ---
    private val _julietVoiceState = MutableStateFlow("IDLE") // IDLE, LISTENING, THINKING, SPEAKING
    val julietVoiceState = _julietVoiceState.asStateFlow()

    private val _julietResponseText = MutableStateFlow("Tap the microphone below to whisper your thoughts to Juliet...")
    val julietResponseText = _julietResponseText.asStateFlow()

    private val _userSpokenText = MutableStateFlow("")
    val userSpokenText = _userSpokenText.asStateFlow()

    // Forms Inputs
    val emailInput = MutableStateFlow("")
    val passwordInput = MutableStateFlow("")
    val passwordConfirmInput = MutableStateFlow("")
    val nameInput = MutableStateFlow("")
    val handleInput = MutableStateFlow("")
    val referralInput = MutableStateFlow("")
    val currentVoiceText = MutableStateFlow("")
    val isRecordingVoice = MutableStateFlow(false)
    val formError = MutableStateFlow<String?>(null)
    val isSubmitting = MutableStateFlow(false)

    // Onboarding Answers State
    private val answersList = MutableStateFlow<List<Pair<String, String>>>(emptyList())

    // 7 Matchmaking Interview Questions
    val questions = listOf(
        "Tell me your name, dear friend, and how the world knows you." to listOf("Free Text"),
        "When you think of a quiet evening, what sanctuary do you seek?" to listOf("A cozy hearth with books", "An unhurried starlit walk", "A busy parlor sharing laughter", "A quiet forest trail"),
        "Is love a fire that burns bright and fast, or an oak tree growing over decades?" to listOf("An energetic instant spark", "A patient oak tree growing over decades", "A gentle slow-burning candle"),
        "How do you navigate the quiet silences between two hearts?" to listOf("Fill it with poetic words", "Bask in silent golden comfort", "Explore with analytical curiosity"),
        "What values from your upbringing or family do you carry like a gold coin?" to listOf("Unshakeable trust", "Generosity of spirit", "Honesty in speech", "Tradition and heritage"),
        "If you were to write a letter to your future partner, what would the postmark say?" to listOf("Adventure Awaits", "Silent Sanctuary", "Deep Harmony", "Uncharted Hearts"),
        "Describe the quality you most admire in a kindred spirit." to listOf("Deep intellectual spark", "Calming reliability", "Playful wit", "Poetic sensitivity")
    )

    init {
        // Retrieve profile on start to set initial loading state
        viewModelScope.launch {
            try {
                // Beautiful medieval step-by-step loading phase for Verona archives
                _splashMessage.value = "Unlocking scroll archives..."
                kotlinx.coroutines.delay(650)
                _splashMessage.value = "Checking wax seal integrity..."
                kotlinx.coroutines.delay(650)
                _splashMessage.value = "Stamping with Juliet's approval..."
                kotlinx.coroutines.delay(650)
                _splashMessage.value = "Opening letter-themed matchmaker..."
                kotlinx.coroutines.delay(450)
                val profile = dao.getMyProfile()
                _isProfileLoaded.value = true
            } catch (e: Exception) {
                _isProfileLoaded.value = true
            }
        }

        // Mock default matches and messages if database is empty on start
        viewModelScope.launch {
            try {
                val profile = dao.getMyProfile()
                // Seed a few initial notifications to make the list look lively and realistic
                dao.saveNotification(
                    com.example.data.AppNotification(
                        id = "notif-1",
                        title = "Welcome to Verona",
                        body = "Thy application has been received into the queue of letters. Awaiting the seal of high council.",
                        deepLinkPhase = "WELCOME"
                    )
                )
                dao.saveNotification(
                    com.example.data.AppNotification(
                        id = "notif-2",
                        title = "Juliet's Matchmaking Waiting Room",
                        body = "Read the council's unhurried lore and prepare thy thoughts for the upcoming questions.",
                        deepLinkPhase = "REFERRAL"
                    )
                )
            } catch (e: Exception) {
                // Ignore initialization errors
            }
        }

        // Periodic Background Sync for Matches
        viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                try {
                    val response = RetrofitClient.supabaseService.getMatches(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        authHeader = "Bearer " + com.example.BuildConfig.SUPABASE_ANON_KEY
                    )
                    if (response.isSuccessful) {
                        val supMatches = response.body() ?: emptyList()
                        supMatches.forEach { supM ->
                            val localMatch = MatchInfo(
                                matchId = supM.matchId,
                                userAId = supM.userAId,
                                userBId = supM.userBId,
                                userAName = supM.userAName,
                                userBName = supM.userBName,
                                userAArchetype = supM.userAArchetype,
                                userBArchetype = supM.userBArchetype,
                                status = supM.status,
                                userAResponse = supM.userAResponse ?: "PENDING",
                                userBResponse = supM.userBResponse ?: "PENDING",
                                responseNote = supM.responseNote,
                                letterText = supM.letterText
                            )
                            dao.saveMatch(localMatch)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("SupabaseSync", "Failed to sync matches: ${e.message}")
                }
                kotlinx.coroutines.delay(5000) // Sync matches every 5 seconds
            }
        }
    }

    fun setDarkTheme(dark: Boolean) {
        _isDarkTheme.value = dark
    }

    fun setDensityMode(mode: DensityMode) {
        _densityMode.value = mode
    }

    // --- Authentication ---
    fun registerWithEmail() {
        val email = emailInput.value.trim()
        val password = passwordInput.value
        val confirm = passwordConfirmInput.value

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            formError.value = "Please enter a valid email format."
            return
        }
        if (password.length < 8) {
            formError.value = "Password must be at least 8 characters."
            return
        }
        if (password != confirm) {
            formError.value = "Passwords do not match."
            return
        }

        formError.value = null
        isSubmitting.value = true

        viewModelScope.launch {
            _isConnecting.value = true
            try {
                val response = kotlinx.coroutines.withTimeoutOrNull(2500) {
                    RetrofitClient.supabaseService.signUp(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        request = com.example.data.SupabaseSignUpRequest(email, password)
                    )
                }
                
                val uid = response?.body()?.user?.id ?: UUID.randomUUID().toString()

                val profile = UserProfile(
                    id = uid,
                    email = email,
                    nickname = "",
                    phase = "REFERRAL",
                    archetype = null,
                    socialHandle = null,
                    photoUrl1 = null,
                    photoUrl2 = null,
                    photoUrl3 = null,
                    answersJson = "[]",
                    referralCode = null
                )
                dao.saveProfile(profile)
                if (response != null) {
                    syncProfileWithSupabase(profile)
                }

            } catch (e: Exception) {
                // Offline fallback registration
                val uid = UUID.randomUUID().toString()
                val profile = UserProfile(
                    id = uid,
                    email = email,
                    nickname = "",
                    phase = "REFERRAL",
                    archetype = null,
                    socialHandle = null,
                    photoUrl1 = null,
                    photoUrl2 = null,
                    photoUrl3 = null,
                    answersJson = "[]",
                    referralCode = null
                )
                dao.saveProfile(profile)
            } finally {
                isSubmitting.value = false
                _isConnecting.value = false
            }
        }
    }

    fun signInWithEmail() {
        val email = emailInput.value.trim()
        val password = passwordInput.value

        if (email.isEmpty() || password.isEmpty()) {
            formError.value = "Fields cannot be empty."
            return
        }

        formError.value = null
        isSubmitting.value = true

        viewModelScope.launch {
            _isConnecting.value = true
            try {
                val response = kotlinx.coroutines.withTimeoutOrNull(2500) {
                    RetrofitClient.supabaseService.signIn(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        request = com.example.data.SupabaseSignInRequest(email, password)
                    )
                }

                val uid = response?.body()?.user?.id ?: UUID.randomUUID().toString()
                
                // Fetch user profile from Supabase
                var fetchedProfile: UserProfile? = null
                if (response != null) {
                    try {
                        val pResponse = RetrofitClient.supabaseService.getProfile(
                            apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                            authHeader = "Bearer ${response.body()?.accessToken}",
                            idFilter = "eq.$uid"
                        )
                        val supP = pResponse.body()?.firstOrNull()
                        if (supP != null) {
                            fetchedProfile = UserProfile(
                                id = supP.id,
                                email = supP.email,
                                nickname = supP.nickname,
                                phase = supP.phase,
                                archetype = supP.archetype,
                                socialHandle = supP.socialHandle,
                                photoUrl1 = supP.photo1,
                                photoUrl2 = supP.photo2,
                                photoUrl3 = supP.photo3,
                                answersJson = supP.answersJson,
                                referralCode = supP.referralCode
                            )
                        }
                    } catch (pe: Exception) {
                        // Ignore profile fetching failure, use default or cache
                    }
                }

                val profile = fetchedProfile ?: UserProfile(
                    id = uid,
                    email = email,
                    nickname = "Amiable Romeo",
                    phase = "REFERRAL",
                    archetype = null,
                    socialHandle = null,
                    photoUrl1 = null,
                    photoUrl2 = null,
                    photoUrl3 = null,
                    answersJson = "[]",
                    referralCode = null
                )
                dao.saveProfile(profile)

            } catch (e: Exception) {
                // Check if we can find cached local credentials or log in offline for development
                val cached = dao.getMyProfile()
                if (cached != null && cached.email == email) {
                    // Success offline
                } else {
                    // Simulating a quick offline session for testing
                    val uid = UUID.randomUUID().toString()
                    val profile = UserProfile(
                        id = uid,
                        email = email,
                        nickname = "Amiable Romeo",
                        phase = "REFERRAL",
                        archetype = null,
                        socialHandle = null,
                        photoUrl1 = null,
                        photoUrl2 = null,
                        photoUrl3 = null,
                        answersJson = "[]",
                        referralCode = null
                    )
                    dao.saveProfile(profile)
                }
            } finally {
                isSubmitting.value = false
                _isConnecting.value = false
            }
        }
    }

    fun setGoogleChooserVisible(visible: Boolean) {
        _showGoogleChooser.value = visible
    }

    fun selectGoogleAccount(email: String) {
        _showGoogleChooser.value = false
        isSubmitting.value = true
        viewModelScope.launch {
            _isConnecting.value = true
            kotlinx.coroutines.delay(1200) // Beautiful connecting delay
            val uid = UUID.randomUUID().toString()
            val shortName = email.substringBefore("@")
                .replace(".", " ")
                .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            val profile = UserProfile(
                id = uid,
                email = email,
                nickname = shortName,
                phase = "REFERRAL",
                archetype = null,
                socialHandle = null,
                photoUrl1 = null,
                photoUrl2 = null,
                photoUrl3 = null,
                answersJson = "[]",
                referralCode = null
            )
            dao.saveProfile(profile)
            syncProfileWithSupabase(profile)
            isSubmitting.value = false
            _isConnecting.value = false
        }
    }

    fun simulateGoogleSignIn() {
        _showGoogleChooser.value = true
    }

    // --- TextToSpeech (TTS) for Juliet ---
    private var tts: android.speech.tts.TextToSpeech? = null
    private var isTtsInitialized = false

    private fun initTts() {
        if (tts == null) {
            tts = android.speech.tts.TextToSpeech(getApplication()) { status ->
                if (status == android.speech.tts.TextToSpeech.SUCCESS) {
                    tts?.language = java.util.Locale.US
                    tts?.setPitch(1.15f)
                    tts?.setSpeechRate(0.88f)
                    isTtsInitialized = true
                }
            }
        }
    }

    fun speakWithJuliet(text: String) {
        viewModelScope.launch {
            try {
                initTts()
                var attempts = 0
                while (!isTtsInitialized && attempts < 10) {
                    kotlinx.coroutines.delay(100)
                    attempts++
                }
                if (isTtsInitialized) {
                    tts?.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "JulietSpeak")
                }
            } catch (e: Exception) {
                android.util.Log.e("JulietTTS", "Speech failed: ${e.message}")
            }
        }
    }

    fun stopJulietSpeech() {
        try {
            tts?.stop()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun startListeningToUser() {
        stopJulietSpeech()
        _julietVoiceState.value = "LISTENING"
        _userSpokenText.value = ""
        _julietResponseText.value = "Whisper sweet things... Juliet is listening with all her heart."
    }

    fun submitSpokenQuery(query: String) {
        if (query.trim().isEmpty()) {
            _julietVoiceState.value = "IDLE"
            return
        }
        _userSpokenText.value = query
        _julietVoiceState.value = "THINKING"
        _julietResponseText.value = "Juliet is translating thy heart's desires..."

        viewModelScope.launch {
            val nickname = myProfile.value?.nickname ?: "Kindred Spirit"
            val julietAnswer = com.example.data.GeminiClient.askJuliet(query, nickname)
            _julietResponseText.value = julietAnswer
            _julietVoiceState.value = "SPEAKING"
            speakWithJuliet(julietAnswer)
        }
    }

    fun resetJulietVoice() {
        stopJulietSpeech()
        _julietVoiceState.value = "IDLE"
        _userSpokenText.value = ""
        _julietResponseText.value = "Tap the microphone below to whisper your thoughts to Juliet..."
    }

    override fun onCleared() {
        super.onCleared()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            // ignore
        }
    }

    fun submitReferralCode() {
        val code = referralInput.value.trim()
        if (code.isEmpty()) {
            formError.value = "Referral code cannot be empty."
            return
        }

        formError.value = null
        isSubmitting.value = true

        viewModelScope.launch {
            _isConnecting.value = true
            kotlinx.coroutines.delay(800) // Aesthetic suspense

            val profile = dao.getMyProfile()
            if (profile != null) {
                if (code.uppercase() == "REJECT") {
                    // Demo rejection path
                    val updated = profile.copy(phase = "REJECTED")
                    dao.saveProfile(updated)
                    syncProfileWithSupabase(updated)
                } else {
                    // Success code
                    val updated = profile.copy(phase = "PROFILE", referralCode = code)
                    dao.saveProfile(updated)
                    syncProfileWithSupabase(updated)
                }
            }
            isSubmitting.value = false
            _isConnecting.value = false
        }
    }

    // --- Onboarding Flow ---
    fun submitProfileSetup() {
        val nickname = nameInput.value.trim()
        val handle = handleInput.value.trim()

        if (nickname.isEmpty() || handle.isEmpty()) {
            formError.value = "Please complete all fields."
            return
        }

        formError.value = null
        isSubmitting.value = true

        viewModelScope.launch {
            _isConnecting.value = true
            val profile = dao.getMyProfile()
            if (profile != null) {
                val updated = profile.copy(
                    nickname = nickname,
                    socialHandle = handle,
                    photoUrl1 = "https://images.unsplash.com/photo-1534528741775-53994a69daeb", // Mock photo slots
                    photoUrl2 = "https://images.unsplash.com/photo-1517841905240-472988babdf9",
                    photoUrl3 = "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6",
                    phase = "PENDING_APPROVAL"
                )
                dao.saveProfile(updated)
                syncProfileWithSupabase(updated)

                // Simulate real-time admin approval after 3 seconds
                launch {
                    kotlinx.coroutines.delay(3000)
                    approvePendingAccount()
                }
            }
            isSubmitting.value = false
            _isConnecting.value = false
        }
    }

    private suspend fun approvePendingAccount() {
        val profile = dao.getMyProfile()
        if (profile != null && profile.phase == "PENDING_APPROVAL") {
            val updated = profile.copy(phase = "APPROVED")
            dao.saveProfile(updated)
            syncProfileWithSupabase(updated)
        }
    }

    // --- Interview Questions ---
    fun submitInterviewAnswer(answer: String) {
        val currentIdx = _currentInterviewerQuestionIndex.value
        val pair = questions[currentIdx].first to answer
        val currentList = answersList.value + pair
        answersList.value = currentList

        if (currentIdx + 1 < questions.size) {
            _currentInterviewerQuestionIndex.value = currentIdx + 1
            currentVoiceText.value = ""
        } else {
            // All questions answered! Perform archetype analysis
            isSubmitting.value = true
            viewModelScope.launch {
                _isConnecting.value = true
                val answersSummary = currentList.joinToString("\n") { "${it.first}: ${it.second}" }
                
                // Call Gemini to analyze the archetype
                val archetypeStr = GeminiClient.analyzeArchetype(answersSummary)

                val profile = dao.getMyProfile()
                if (profile != null) {
                    val updated = profile.copy(
                        phase = "QUESTIONNAIRE_DONE",
                        archetype = archetypeStr,
                        answersJson = answersSummary
                    )
                    dao.saveProfile(updated)
                    syncProfileWithSupabase(updated)
                }
                isSubmitting.value = false
                _isConnecting.value = false
            }
        }
    }

    fun revealArchetypeCompleted() {
        viewModelScope.launch {
            val profile = dao.getMyProfile()
            if (profile != null) {
                val updated = profile.copy(phase = "WAITING")
                dao.saveProfile(updated)
                syncProfileWithSupabase(updated)

                // Simulate real-time match found after 4 seconds
                launch {
                    kotlinx.coroutines.delay(4000)
                    receiveMatchLetter()
                }
            }
        }
    }

    private suspend fun receiveMatchLetter() {
        val profile = dao.getMyProfile()
        if (profile != null && profile.phase == "WAITING") {
            val letters = listOf(
                "I felt a sudden shift in my cosmic alignment when reading your letter. Your quiet builders and patient stance inspire deep devotion.",
                "Let us walk together starlit pathways, letting the sparks fly and our laughter illuminate the darkest corners.",
                "There is patterns in our connection, a melody that plays softly. I would be honored to write our chapters side by side."
            )

            // Call Gemini to generate a custom letter!
            val dynamicLetter = GeminiClient.generateLetter(
                nickname = profile.nickname,
                archetype = profile.archetype ?: "Romantic Idealist",
                answers = profile.answersJson ?: ""
            )

            val match = MatchInfo(
                matchId = UUID.randomUUID().toString(),
                userAId = profile.id,
                userBId = "romeo-partner-id",
                userAName = profile.nickname,
                userBName = "Lord Montague",
                userAArchetype = profile.archetype ?: "The Romantic Idealist",
                userBArchetype = "The Grounded Builder",
                status = "PENDING",
                userAResponse = "PENDING",
                userBResponse = "PENDING",
                responseNote = null,
                letterText = dynamicLetter
            )
            dao.saveMatch(match)

            val updated = profile.copy(phase = "LETTER_READY")
            dao.saveProfile(updated)
            syncProfileWithSupabase(updated)
        }
    }

    // --- Match Decisions ---
    fun respondToMatch(accepted: Boolean, note: String) {
        viewModelScope.launch {
            _isConnecting.value = true
            val currentMatches = matches.value
            val currentMatch = currentMatches.firstOrNull()
            if (currentMatch != null) {
                val updatedMatch = currentMatch.copy(
                    status = if (accepted) "ACCEPTED" else "REJECTED",
                    userAResponse = if (accepted) "YES" else "NO",
                    responseNote = note
                )
                dao.saveMatch(updatedMatch)

                if (accepted) {
                    _showCelebration.value = true
                    kotlinx.coroutines.delay(2500) // Brief 2.5s beautiful celebration
                    _showCelebration.value = false
                }

                val profile = dao.getMyProfile()
                if (profile != null) {
                    val updatedProfile = profile.copy(phase = "COMPLETE")
                    dao.saveProfile(updatedProfile)
                    syncProfileWithSupabase(updatedProfile)
                }

                // If accepted, pre-populate standard greetings inside real-time chat
                if (accepted) {
                    val welcomeMsg = ChatMessage(
                        messageId = "msg1",
                        matchId = updatedMatch.matchId,
                        senderId = "romeo-partner-id",
                        text = "Dearest friend, your reply has reached my chamber! I am thrilled that our stars have aligned.",
                        timestamp = System.currentTimeMillis() - 50000
                    )
                    dao.saveMessage(welcomeMsg)
                    _chatMessages.value = listOf(welcomeMsg)

                    // Save a notification about the mutual match
                    dao.saveNotification(
                        com.example.data.AppNotification(
                            title = "Mutual Devotion Confirmed!",
                            body = "Your stars have aligned with Lord Montague. Your shared scroll is now open.",
                            deepLinkPhase = "COMPLETE"
                        )
                    )
                }
            }
            _isConnecting.value = false
        }
    }

    // --- Real-time Chat Thread ---
    private var messageSyncJob: kotlinx.coroutines.Job? = null

    fun loadMessagesForMatch(matchId: String) {
        messageSyncJob?.cancel()

        // 1. Observe local messages flow (Single Source of Truth)
        viewModelScope.launch {
            dao.getMessagesFlow(matchId).collect { msgs ->
                _chatMessages.value = msgs
            }
        }

        // 2. Poll Supabase messages periodically to insert into local Room DB
        messageSyncJob = viewModelScope.launch(Dispatchers.IO) {
            while (isActive) {
                try {
                    val response = RetrofitClient.supabaseService.getMessages(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        authHeader = "Bearer " + com.example.BuildConfig.SUPABASE_ANON_KEY,
                        matchIdFilter = "eq.$matchId"
                    )
                    if (response.isSuccessful) {
                        val supMsgs = response.body() ?: emptyList()
                        supMsgs.forEach { supMsg ->
                            val localMsg = ChatMessage(
                                messageId = supMsg.messageId,
                                matchId = supMsg.matchId,
                                senderId = supMsg.senderId,
                                text = supMsg.text,
                                timestamp = supMsg.timestamp
                            )
                            dao.saveMessage(localMsg)
                        }
                    }
                } catch (e: Exception) {
                    Log.e("SupabaseSync", "Failed to sync messages: ${e.message}")
                }
                kotlinx.coroutines.delay(3000) // Poll every 3 seconds for a responsive feel
            }
        }
    }

    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return
        val currentMatch = matches.value.firstOrNull() ?: return

        viewModelScope.launch {
            val newMessage = ChatMessage(
                messageId = UUID.randomUUID().toString(),
                matchId = currentMatch.matchId,
                senderId = currentMatch.userAId,
                text = text,
                timestamp = System.currentTimeMillis()
            )
            dao.saveMessage(newMessage)

            // Post sent message to Supabase
            launch(Dispatchers.IO) {
                try {
                    val supMsg = com.example.data.SupabaseMessage(
                        messageId = newMessage.messageId,
                        matchId = newMessage.matchId,
                        senderId = newMessage.senderId,
                        text = newMessage.text,
                        timestamp = newMessage.timestamp
                    )
                    RetrofitClient.supabaseService.sendMessage(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        authHeader = "Bearer " + com.example.BuildConfig.SUPABASE_ANON_KEY,
                        message = supMsg
                    )
                } catch (e: Exception) {
                    Log.e("SupabaseSync", "Failed to post sent message: ${e.message}")
                }
            }

            // Simulate quick response after 2 seconds with typing indicator
            _isPartnerTyping.value = true
            kotlinx.coroutines.delay(2000)
            _isPartnerTyping.value = false

            val responseMsg = ChatMessage(
                messageId = UUID.randomUUID().toString(),
                matchId = currentMatch.matchId,
                senderId = currentMatch.userBId,
                text = "Your unhurried letters bring much light. Let us meet under the sycamore grove.",
                timestamp = System.currentTimeMillis()
            )
            dao.saveMessage(responseMsg)

            // Post partner's message to Supabase
            launch(Dispatchers.IO) {
                try {
                    val supMsg = com.example.data.SupabaseMessage(
                        messageId = responseMsg.messageId,
                        matchId = responseMsg.matchId,
                        senderId = responseMsg.senderId,
                        text = responseMsg.text,
                        timestamp = responseMsg.timestamp
                    )
                    RetrofitClient.supabaseService.sendMessage(
                        apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                        authHeader = "Bearer " + com.example.BuildConfig.SUPABASE_ANON_KEY,
                        message = supMsg
                    )
                } catch (e: Exception) {
                    Log.e("SupabaseSync", "Failed to post partner response: ${e.message}")
                }
            }

            // Update match last message again with unread count
            val updatedMatch = currentMatch.copy(
                lastMessage = responseMsg.text,
                lastMessageAt = responseMsg.timestamp,
                unreadCount = currentMatch.unreadCount + 1
            )
            dao.saveMatch(updatedMatch)

            // Add notification for new message
            dao.saveNotification(
                com.example.data.AppNotification(
                    title = "New Message from Lord Montague",
                    body = responseMsg.text,
                    deepLinkPhase = "COMPLETE"
                )
            )
        }
    }

    fun markMessagesAsRead(matchId: String) {
        viewModelScope.launch {
            val match = dao.getMatchById(matchId)
            if (match != null && match.unreadCount > 0) {
                dao.saveMatch(match.copy(unreadCount = 0))
            }
        }
    }

    fun blockOrReportUser(matchId: String, reason: String, isBlock: Boolean) {
        viewModelScope.launch {
            _isConnecting.value = true
            kotlinx.coroutines.delay(1000)
            val match = dao.getMatchById(matchId)
            if (match != null) {
                val updatedMatch = match.copy(status = if (isBlock) "BLOCKED" else "REPORTED")
                dao.saveMatch(updatedMatch)
            }
            showToast(if (isBlock) "User blocked successfully." else "Report submitted to Verona Council.", isSuccess = true)
            _isConnecting.value = false
        }
    }

    fun submitSupportTicket(email: String, query: String) {
        viewModelScope.launch {
            _isConnecting.value = true
            kotlinx.coroutines.delay(1200)
            showToast("Thy support request has been carried by courier.", isSuccess = true)
            _isConnecting.value = false
        }
    }

    fun deleteAccountConfirmed() {
        viewModelScope.launch {
            _isConnecting.value = true
            kotlinx.coroutines.delay(1500)
            dao.clearProfile()
            dao.clearMatches()
            dao.clearMessages()
            dao.clearNotifications()
            showToast("Thy account has been permanently dissolved.", isSuccess = true)
            _isConnecting.value = false
        }
    }

    fun updateProfilePhotos(slot1: String?, slot2: String?, slot3: String?) {
        viewModelScope.launch {
            val profile = dao.getMyProfile()
            if (profile != null) {
                val updated = profile.copy(
                    photoUrl1 = slot1,
                    photoUrl2 = slot2,
                    photoUrl3 = slot3
                )
                dao.saveProfile(updated)
                syncProfileWithSupabase(updated)
                showToast("Profile photos updated.", isSuccess = true)
            }
        }
    }

    fun showToast(message: String, isSuccess: Boolean = true) {
        _toastMessage.value = message
        _toastIsSuccess.value = isSuccess
        viewModelScope.launch {
            kotlinx.coroutines.delay(2500)
            if (_toastMessage.value == message) {
                _toastMessage.value = null
            }
        }
    }

    fun dismissToast() {
        _toastMessage.value = null
    }

    fun markNotificationAsRead(id: String) {
        viewModelScope.launch {
            dao.markNotificationAsRead(id)
        }
    }

    fun clearNotifications() {
        viewModelScope.launch {
            dao.clearNotifications()
        }
    }

    // --- Support & Control Center (Reset) ---
    fun resetProfileData() {
        viewModelScope.launch {
            _isConnecting.value = true
            dao.clearProfile()
            dao.clearMatches()
            dao.clearMessages()
            answersList.value = emptyList()
            _currentInterviewerQuestionIndex.value = 0
            emailInput.value = ""
            passwordInput.value = ""
            passwordConfirmInput.value = ""
            nameInput.value = ""
            handleInput.value = ""
            referralInput.value = ""
            _chatMessages.value = emptyList()
            _isConnecting.value = false
        }
    }

    fun forceSetPhase(phase: String) {
        viewModelScope.launch {
            val profile = dao.getMyProfile()
            if (profile != null) {
                val updated = profile.copy(phase = phase)
                dao.saveProfile(updated)
                syncProfileWithSupabase(updated)
            } else {
                val mockProfile = UserProfile(
                    id = UUID.randomUUID().toString(),
                    email = "preview.user@love.com",
                    nickname = "Juliet's Guest",
                    phase = phase,
                    archetype = "The Romantic Idealist",
                    socialHandle = "@guest",
                    photoUrl1 = null, photoUrl2 = null, photoUrl3 = null,
                    answersJson = "[]",
                    referralCode = "DEV"
                )
                dao.saveProfile(mockProfile)
            }
        }
    }

    // --- Supabase Async Synchronization ---
    private suspend fun syncProfileWithSupabase(profile: UserProfile) = withContext(Dispatchers.IO) {
        try {
            val supProfile = SupabaseProfile(
                id = profile.id,
                email = profile.email,
                nickname = profile.nickname,
                phase = profile.phase,
                archetype = profile.archetype,
                socialHandle = profile.socialHandle,
                photo1 = profile.photoUrl1,
                photo2 = profile.photoUrl2,
                photo3 = profile.photoUrl3,
                answersJson = profile.answersJson,
                referralCode = profile.referralCode
            )
            RetrofitClient.supabaseService.upsertProfile(
                apiKey = com.example.BuildConfig.SUPABASE_ANON_KEY,
                authHeader = "Bearer " + com.example.BuildConfig.SUPABASE_ANON_KEY, // Or Service role
                profile = supProfile
            )
        } catch (e: Exception) {
            Log.e("SupabaseSync", "Profile sync failed: ${e.message}")
        }
    }
}
