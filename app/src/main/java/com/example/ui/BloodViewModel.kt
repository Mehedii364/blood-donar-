package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.GeminiRepository
import com.example.data.database.AppDatabase
import com.example.data.model.BloodRequestEntity
import com.example.data.model.DonationHistoryEntity
import com.example.data.model.DonorEntity
import com.example.data.model.ProfileEntity
import com.example.data.repository.BloodRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
    object Dashboard : Screen()
    object FindDonors : Screen()
    object CreateRequest : Screen()
    object Profile : Screen()
    object AIChat : Screen()
}

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class BloodViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BloodRepository
    private val geminiRepository = GeminiRepository()

    // --- Database Flows ---
    val profile: StateFlow<ProfileEntity?>
    val allDonors: StateFlow<List<DonorEntity>>
    val allRequests: StateFlow<List<BloodRequestEntity>>
    val donationHistory: StateFlow<List<DonationHistoryEntity>>

    // --- Screen Navigation ---
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // --- Search Filters ---
    val searchBloodGroup = MutableStateFlow("A+")
    val searchDivision = MutableStateFlow("Dhaka")
    val searchDistrict = MutableStateFlow("")

    // Combine donors and search queries for real-time local search results
    val searchResults: StateFlow<List<DonorEntity>>

    // --- AI Chat States ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("Hello! I am your BloodBD AI Health Assistant. Ask me about blood eligibility, compatibility, or draft an emergency appeal!", false)
    ))
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading: StateFlow<Boolean> = _isChatLoading.asStateFlow()

    // --- Active Emergency SOS Simulation Banner State ---
    private val _activeSos = MutableStateFlow<BloodRequestEntity?>(null)
    val activeSos: StateFlow<BloodRequestEntity?> = _activeSos.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BloodRepository(database.bloodDao())

        profile = repository.profile.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        allDonors = repository.allDonors.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        allRequests = repository.allRequests.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        donationHistory = repository.donationHistory.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Real-time filtering combine
        searchResults = combine(
            allDonors,
            searchBloodGroup,
            searchDivision,
            searchDistrict
        ) { donors, bg, div, dist ->
            donors.filter { donor ->
                donor.bloodGroup == bg &&
                donor.division.equals(div, ignoreCase = true) &&
                (dist.isEmpty() || donor.district.equals(dist, ignoreCase = true))
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Run pre-seeding
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun updateProfile(fullName: String, bloodGroup: String, phone: String, division: String, district: String, age: Int, weight: Float) {
        viewModelScope.launch {
            val current = profile.value ?: ProfileEntity()
            repository.updateProfile(
                current.copy(
                    fullName = fullName,
                    bloodGroup = bloodGroup,
                    phone = phone,
                    division = division,
                    district = district,
                    age = age,
                    weight = weight
                )
            )
        }
    }

    fun addBloodRequest(patientName: String, hospital: String, bloodGroup: String, division: String, district: String, urgency: String, units: Int, contact: String, date: String, time: String) {
        viewModelScope.launch {
            val request = BloodRequestEntity(
                patientName = patientName,
                hospitalName = hospital,
                bloodGroup = bloodGroup,
                division = division,
                district = district,
                urgency = urgency,
                unitsNeeded = units,
                contact = contact,
                date = date,
                time = time
            )
            repository.addRequest(request)
        }
    }

    fun deleteBloodRequest(id: Int) {
        viewModelScope.launch {
            repository.deleteRequest(id)
        }
    }

    fun acceptBloodRequest(request: BloodRequestEntity) {
        viewModelScope.launch {
            repository.updateRequestStatus(request.id, "Accepted")
        }
    }

    fun completeBloodRequest(request: BloodRequestEntity) {
        viewModelScope.launch {
            repository.updateRequestStatus(request.id, "Completed")
        }
    }

    fun simulateDonation(location: String, recipient: String) {
        viewModelScope.launch {
            val donation = DonationHistoryEntity(
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                location = location,
                recipient = recipient,
                pointsEarned = 100
            )
            repository.addDonation(donation)
        }
    }

    // Trigger one-tap emergency SOS
    fun triggerEmergencySos(bloodGroup: String, hospitalName: String, contact: String) {
        viewModelScope.launch {
            val sosRequest = BloodRequestEntity(
                patientName = "EMERGENCY PATIENT",
                hospitalName = hospitalName,
                bloodGroup = bloodGroup,
                division = profile.value?.division ?: "Dhaka",
                district = profile.value?.district ?: "Dhaka",
                urgency = "Critical",
                unitsNeeded = 3,
                date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date()),
                time = "NOW",
                contact = contact,
                status = "Open"
            )
            repository.addRequest(sosRequest)
            _activeSos.value = sosRequest
        }
    }

    fun clearActiveSos() {
        _activeSos.value = null
    }

    // --- Gemini Chat API Interaction ---
    fun sendChatMessage(text: String) {
        if (text.trim().isEmpty()) return

        val userMsg = ChatMessage(text, true)
        _chatMessages.value = _chatMessages.value + userMsg
        _isChatLoading.value = true

        viewModelScope.launch {
            val systemInstruction = """
                You are BloodBD AI Health Assistant, a professional medical and logistics advisor for blood donations in Bangladesh.
                Keep answers precise, premium, highly accurate, and in a friendly mix of English and Bengali where appropriate.
                Offer advice on donor eligibility (e.g. weight, last donation, medication, malaria/dengue recovery), 
                blood compatibility matching, or draft emergency appeal messages.
                Disclaimer: Remind users that you are an AI assistant and they should verify medical conditions with a doctor in critical emergencies.
            """.trimIndent()

            val aiResponse = geminiRepository.askGemini(text, systemInstruction)
            _chatMessages.value = _chatMessages.value + ChatMessage(aiResponse, false)
            _isChatLoading.value = false
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage("Hello! I am your BloodBD AI Health Assistant. Ask me about blood eligibility, compatibility, or draft an emergency appeal!", false)
        )
    }
}
