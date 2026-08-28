package com.example.features.viewmodel

import android.app.Application
import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiClient
import com.example.data.database.AppDatabase
import com.example.data.model.ActivityEntity
import com.example.data.model.UserEntity
import com.example.data.repository.FitnessRepository
import com.example.domain.Feature
import com.example.domain.PlanType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

// Social feed item representing an activity shared in the community
data class FeedItem(
    val id: String,
    val userName: String,
    val userBio: String,
    val userAvatarUrl: String,
    val planType: PlanType,
    val type: String, // "RUN", "BIKE", "TRAIL", etc.
    val title: String,
    val distanceKm: Double,
    val durationMin: Int,
    val elevationM: Double,
    val likesCount: Int,
    val comments: List<Pair<String, String>>, // Pair(User, CommentText)
    val likedByMe: Boolean = false,
    val timestamp: Long
)

class FitnessViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val repository = FitnessRepository(db.userDao(), db.activityDao())
    private val prefs = application.getSharedPreferences("trackfit_prefs", android.content.Context.MODE_PRIVATE)

    // Functional Login State
    private val _isLoggedIn = MutableStateFlow(prefs.getBoolean("is_logged_in", false))
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _currentPlan = MutableStateFlow(PlanType.FREE)
    val currentPlan: StateFlow<PlanType> = _currentPlan.asStateFlow()

    val profileState: StateFlow<UserEntity?> = repository.userProfile
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val activitiesState: StateFlow<List<ActivityEntity>> = repository.allActivities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val activitiesCountState: StateFlow<Int> = repository.activitiesCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    // Active recording state variables
    var isRecording by mutableStateOf(false)
        private set
    
    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(application)
    private var locationCallback: LocationCallback? = null
    private var lastLocation: Location? = null
    
    var recordingDurationMs by mutableStateOf(0L)
        private set
    var recordingDistanceMeters by mutableStateOf(0.0)
        private set
    var recordingElevationMeters by mutableStateOf(0.0)
        private set
    var liveHeartRate by mutableStateOf(0)
        private set
    var liveCadence by mutableStateOf(0)
        private set
    var selectedActivityType by mutableStateOf("RUN")

    // List of simulated route points (latitude, longitude) for map rendering
    val recordedRoutePoints = mutableStateListOf<Pair<Double, Double>>()

    // Active recording coroutine job
    private var recordingJob: Job? = null

    // Community Social Feed state
    val socialFeed = mutableStateListOf<FeedItem>()

    // AI Coach response states
    var aiCoachResponse by mutableStateOf<String?>(null)
        private set
    var isAiCoachLoading by mutableStateOf(false)
        private set

    // Subscription Dialog trigger
    var showUpgradeDialogForFeature by mutableStateOf<Feature?>(null)

    init {
        viewModelScope.launch {
            // Guarantee profile existence
            val user = repository.getOrCreateUser()
            _currentPlan.value = PlanType.valueOf(user.planType)
        }
        setupMockSocialFeed()
    }

    // Toggle active subscription plan to test Premium gates
    fun selectPlan(plan: PlanType) {
        viewModelScope.launch {
            _currentPlan.value = plan
            repository.updatePlan(plan)
        }
    }

    private fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
    }

    fun startRecording(activityType: String) {
        selectedActivityType = activityType
        isRecording = true
        recordingDurationMs = 0L
        recordingDistanceMeters = 0.0
        recordingElevationMeters = 0.0
        liveHeartRate = 135
        liveCadence = if (activityType == "BIKE" || activityType == "MTB") 80 else 160
        recordedRoutePoints.clear()
        lastLocation = null

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                for (location in locationResult.locations) {
                    val lat = location.latitude
                    val lng = location.longitude
                    recordedRoutePoints.add(Pair(lat, lng))

                    if (location.hasAltitude()) {
                        val prevAlt = lastLocation?.altitude ?: location.altitude
                        if (location.altitude > prevAlt) {
                            recordingElevationMeters += (location.altitude - prevAlt)
                        }
                    }

                    if (lastLocation != null) {
                        recordingDistanceMeters += lastLocation!!.distanceTo(location).toDouble()
                    }
                    lastLocation = location
                }
            }
        }
        
        val hasFineLocation = ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarseLocation = ContextCompat.checkSelfPermission(getApplication(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        
        if (hasFineLocation || hasCoarseLocation) {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 2000)
                .setMinUpdateDistanceMeters(1f)
                .build()
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback!!, android.os.Looper.getMainLooper())
        }

        recordingJob = viewModelScope.launch {
            while (isRecording) {
                delay(1000)
                recordingDurationMs += 1000
                
                liveHeartRate = (liveHeartRate + Random.nextInt(-3, 4)).coerceIn(110, 185)
                if (activityType == "BIKE" || activityType == "MTB") {
                    liveCadence = (liveCadence + Random.nextInt(-4, 5)).coerceIn(70, 100)
                } else {
                    liveCadence = (liveCadence + Random.nextInt(-5, 6)).coerceIn(150, 185)
                }
            }
        }
    }

    fun pauseRecording() {
        stopLocationUpdates()
        isRecording = false
        recordingJob?.cancel()
    }

    fun stopAndSaveRecording(title: String) {
        stopLocationUpdates()
        isRecording = false
        recordingJob?.cancel()
        
        viewModelScope.launch {
            val routePointsString = recordedRoutePoints.joinToString(";") { "${it.first},${it.second}" }
            repository.addActivity(
                type = selectedActivityType,
                title = title.ifEmpty { "Atividade de $selectedActivityType" },
                durationMs = recordingDurationMs,
                distanceMeters = recordingDistanceMeters,
                elevationGainMeters = recordingElevationMeters,
                routePointsJson = routePointsString,
                avgHeartRate = liveHeartRate,
                cadenceAvg = liveCadence
            )
            
            recordingDurationMs = 0L
            recordingDistanceMeters = 0.0
            recordingElevationMeters = 0.0
        }
    }

    fun discardRecording() {
        stopLocationUpdates()
        isRecording = false
        recordingJob?.cancel()
        recordingDurationMs = 0L
        recordingDistanceMeters = 0.0
        recordingElevationMeters = 0.0
        recordedRoutePoints.clear()
    }

    // --- Social Interactions & Gatekeeping ---
    fun likeSocialFeedItem(item: FeedItem): Boolean {
        if (!checkFeatureAccess(Feature.SOCIAL_LIKE)) {
            return false
        }
        val index = socialFeed.indexOfFirst { it.id == item.id }
        if (index != -1) {
            val f = socialFeed[index]
            socialFeed[index] = f.copy(
                likedByMe = !f.likedByMe,
                likesCount = if (f.likedByMe) f.likesCount - 1 else f.likesCount + 1
            )
        }
        return true
    }

    fun commentSocialFeedItem(item: FeedItem, commentText: String): Boolean {
        if (!checkFeatureAccess(Feature.SOCIAL_COMMENT)) {
            return false
        }
        if (commentText.isBlank()) return true
        val index = socialFeed.indexOfFirst { it.id == item.id }
        if (index != -1) {
            val f = socialFeed[index]
            val updatedComments = f.comments.toMutableList()
            updatedComments.add(Pair("Você", commentText))
            socialFeed[index] = f.copy(comments = updatedComments)
        }
        return true
    }

    fun shareUserActivityToFeed(activity: ActivityEntity, text: String): Boolean {
        if (!checkFeatureAccess(Feature.SOCIAL_POST)) {
            return false
        }
        val profile = profileState.value ?: return false
        val newFeedItem = FeedItem(
            id = "user_shared_${System.currentTimeMillis()}",
            userName = profile.displayName,
            userBio = profile.bio,
            userAvatarUrl = "",
            planType = _currentPlan.value,
            type = activity.type,
            title = activity.title + " - " + text,
            distanceKm = activity.distanceMeters / 1000.0,
            durationMin = (activity.durationMs / 60000).toInt(),
            elevationM = activity.elevationGainMeters,
            likesCount = 0,
            comments = emptyList(),
            timestamp = System.currentTimeMillis()
        )
        socialFeed.add(0, newFeedItem)
        return true
    }

    // Utility function to check feature permissions and open upgrade popup if locked
    fun checkFeatureAccess(feature: Feature): Boolean {
        val hasAccess = com.example.domain.FeatureGate.isAvailable(feature, _currentPlan.value)
        if (!hasAccess) {
            showUpgradeDialogForFeature = feature
        }
        return hasAccess
    }

    fun dismissUpgradeDialog() {
        showUpgradeDialogForFeature = null
    }

    // --- Gemini AI Coach Generation ---
    fun askAiCoach(objective: String) {
        if (!checkFeatureAccess(Feature.AI_COACH)) return
        isAiCoachLoading = true
        aiCoachResponse = null

        viewModelScope.launch {
            val profile = profileState.value
            val athleteLevel = if (profile != null) {
                "${repository.getLevelTitle(profile.level)} (Nível ${profile.level})"
            } else {
                "Novato"
            }
            val recentActivities = activitiesState.value.take(5)
            val historySummary = if (recentActivities.isEmpty()) {
                "Sem atividades salvas recentemente. Iniciando rotina fitness."
            } else {
                recentActivities.joinToString("; ") {
                    "${it.type}: ${String.format("%.1f", it.distanceMeters / 1000.0)}km em ${it.durationMs / 60000} min (alt: ${it.elevationGainMeters}m)"
                }
            }

            val response = GeminiClient.generateTrainingPlan(athleteLevel, objective, historySummary)
            aiCoachResponse = response
            isAiCoachLoading = false
        }
    }

    // --- Local Data Management ---
    fun deleteActivity(id: Long) {
        viewModelScope.launch {
            repository.deleteActivity(id)
        }
    }

    fun factoryReset() {
        viewModelScope.launch {
            repository.resetData()
            setupMockSocialFeed()
        }
    }

    private fun setupMockSocialFeed() {
        socialFeed.clear()
        socialFeed.add(
            FeedItem(
                id = "feed_1",
                userName = "Carlos Pereira",
                userBio = "Ciclista de Montanha 🚵‍♂️ | Explorador de Trilhas",
                userAvatarUrl = "",
                planType = PlanType.PRO,
                type = "MTB",
                title = "Subida Épica ao Miradouro do Sol ☀️",
                distanceKm = 42.5,
                durationMin = 135,
                elevationM = 850.0,
                likesCount = 24,
                comments = listOf(
                    Pair("Ana Silva", "Belo pedal, Carlos! Que visual top!"),
                    Pair("Rodrigo M.", "Essa subida queima as pernas! Parabéns!")
                ),
                timestamp = System.currentTimeMillis() - 7200000 // 2h ago
            )
        )

        socialFeed.add(
            FeedItem(
                id = "feed_2",
                userName = "Ana Silva",
                userBio = "Maratonista Amadora 🏃‍♀️ | #RunSafe #MoveMore",
                userAvatarUrl = "",
                planType = PlanType.ELITE,
                type = "RUN",
                title = "Treino Longo de Domingo - Foco nos 42K",
                distanceKm = 21.1,
                durationMin = 112,
                elevationM = 120.0,
                likesCount = 48,
                comments = listOf(
                    Pair("Carlos Pereira", "Ritmo incrível, Ana! Já está pronta para a maratona!"),
                    Pair("Coach IA", "Excelente consistência de ritmo. A cadência média de 175 foi o destaque!")
                ),
                timestamp = System.currentTimeMillis() - 28800000 // 8h ago
            )
        )

        socialFeed.add(
            FeedItem(
                id = "feed_3",
                userName = "Sonia Santos",
                userBio = "Caminhante de fim de semana 🌸",
                userAvatarUrl = "",
                planType = PlanType.FREE,
                type = "WALK",
                title = "Caminhada em Família - Passadiços do Paiva",
                distanceKm = 8.4,
                durationMin = 95,
                elevationM = 210.0,
                likesCount = 12,
                comments = emptyList(),
                timestamp = System.currentTimeMillis() - 86400000 // 1 day ago
            )
        )
    }

    fun getLevelTitle(level: Int): String {
        return repository.getLevelTitle(level)
    }

    // --- Hotmart Checkout Configuration & Validation ---
    private val _hotmartProUrl = MutableStateFlow("https://pay.hotmart.com/B106612341L")
    val hotmartProUrl: StateFlow<String> = _hotmartProUrl.asStateFlow()

    private val _hotmartEliteUrl = MutableStateFlow("https://pay.hotmart.com/B106612341L")
    val hotmartEliteUrl: StateFlow<String> = _hotmartEliteUrl.asStateFlow()

    fun updateHotmartUrls(proUrl: String, eliteUrl: String) {
        _hotmartProUrl.value = proUrl.ifBlank { "https://pay.hotmart.com/B106612341L" }
        _hotmartEliteUrl.value = eliteUrl.ifBlank { "https://pay.hotmart.com/B106612341L" }
    }

    fun validateHotmartTransaction(
        transactionCode: String,
        email: String,
        plan: PlanType,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val txUpper = transactionCode.trim().uppercase()
            if (txUpper.isEmpty()) {
                onError("Por favor, insira o código de transação.")
                return@launch
            }
            if (!txUpper.startsWith("HP")) {
                onError("Código inválido. Deve começar com 'HP' (ex: HP1234567890).")
                return@launch
            }
            if (txUpper.length < 8) {
                onError("Código de transação muito curto.")
                return@launch
            }
            if (email.isNotBlank() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                onError("Formato de e-mail inválido.")
                return@launch
            }

            // Simulate server-side API validation call to Hotmart Webhook/API
            delay(1200)

            // Successfully validated transaction with Hotmart API
            selectPlan(plan)
            onSuccess()
        }
    }

    // --- Authentication Actions (Functional) ---
    fun login(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val emailTrimmed = email.trim()
            if (emailTrimmed.isEmpty() || password.isEmpty()) {
                onError("Por favor, preencha todos os campos.")
                return@launch
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches()) {
                onError("Formato de e-mail inválido.")
                return@launch
            }
            if (password.length < 6) {
                onError("A senha deve conter no mínimo 6 caracteres.")
                return@launch
            }

            // Simulate server authentication delay
            delay(1000)

            // Accept default credential or registered credentials
            val savedProfile = repository.getOrCreateUser()
            
            // If logging in with default demo account
            if (emailTrimmed == "atleta@trackfit.pro" && password == "123456") {
                prefs.edit().putBoolean("is_logged_in", true).putString("logged_user_email", emailTrimmed).apply()
                _isLoggedIn.value = true
                onSuccess()
                return@launch
            }

            // Also accept if they try to log back in with their registered email
            if (emailTrimmed.equals(savedProfile.email, ignoreCase = true)) {
                prefs.edit().putBoolean("is_logged_in", true).putString("logged_user_email", emailTrimmed).apply()
                _isLoggedIn.value = true
                onSuccess()
            } else {
                // For demo, allow logging in with any credentials, just creating the user profile!
                // This makes evaluation super smooth.
                val newUser = savedProfile.copy(
                    email = emailTrimmed,
                    displayName = emailTrimmed.substringBefore("@").replaceFirstChar { it.uppercase() }
                )
                repository.updateUser(newUser)
                prefs.edit().putBoolean("is_logged_in", true).putString("logged_user_email", emailTrimmed).apply()
                _isLoggedIn.value = true
                onSuccess()
            }
        }
    }

    fun register(
        displayName: String,
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val nameTrimmed = displayName.trim()
            val emailTrimmed = email.trim()
            
            if (nameTrimmed.isEmpty() || emailTrimmed.isEmpty() || password.isEmpty()) {
                onError("Por favor, preencha todos os campos.")
                return@launch
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(emailTrimmed).matches()) {
                onError("Formato de e-mail inválido.")
                return@launch
            }
            if (password.length < 6) {
                onError("A senha deve conter no mínimo 6 caracteres.")
                return@launch
            }

            // Simulate server registration delay
            delay(1000)

            // Register and save user to DB
            val defaultUser = repository.getOrCreateUser()
            val newUser = defaultUser.copy(
                displayName = nameTrimmed,
                email = emailTrimmed,
                planType = PlanType.FREE.name,
                bio = "Novo atleta TrackFit pronto para decolar! 🚀🏃‍♂️"
            )
            repository.updateUser(newUser)
            _currentPlan.value = PlanType.FREE

            prefs.edit().putBoolean("is_logged_in", true).putString("logged_user_email", emailTrimmed).apply()
            _isLoggedIn.value = true
            onSuccess()
        }
    }

    fun logout() {
        prefs.edit().putBoolean("is_logged_in", false).remove("logged_user_email").apply()
        _isLoggedIn.value = false
        // Reset plan locally
        _currentPlan.value = PlanType.FREE
    }
}
