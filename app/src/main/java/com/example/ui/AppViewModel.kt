package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AuthRepository
import com.example.data.CollegeRepository
import com.example.data.HistoryRepository
import com.example.data.SchemeRepository
import com.example.engine.ScholarshipMatchingEngine
import com.example.model.AcademicFeeBreakdown
import com.example.model.BillCalculationResult
import com.example.model.College
import com.example.model.Scheme
import com.example.model.SchemeHistoryItem
import com.example.model.StudentProfile
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Screen {
    OPENING_ANIMATION,
    HOME,
    STUDENT_FORM,
    RESULTS,
    POS_BILL,
    SCHEME_DETAILS,
    HISTORY
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val collegeRepo = CollegeRepository(application)
    val schemeRepo = SchemeRepository(application)
    val historyRepo = HistoryRepository(application)
    val authRepo = AuthRepository(application)

    val colleges: List<College> = collegeRepo.getColleges()
    val allSchemes: List<Scheme> = schemeRepo.getSchemes()

    private val _currentScreen = MutableStateFlow(Screen.OPENING_ANIMATION)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    private val _studentProfile = MutableStateFlow(
        StudentProfile(
            collegeId = colleges.firstOrNull()?.id ?: "sample-001",
            collegeName = colleges.firstOrNull()?.name ?: "SAMPLE College 1 (Engineering & Technology)",
            courseName = colleges.firstOrNull()?.courses?.firstOrNull()?.name ?: "B.Tech Computer Science"
        )
    )
    val studentProfile: StateFlow<StudentProfile> = _studentProfile.asStateFlow()

    private val _academicFees = MutableStateFlow<AcademicFeeBreakdown?>(null)
    val academicFees: StateFlow<AcademicFeeBreakdown?> = _academicFees.asStateFlow()

    private val _billResult = MutableStateFlow<BillCalculationResult?>(null)
    val billResult: StateFlow<BillCalculationResult?> = _billResult.asStateFlow()

    private val _selectedSchemeForDetail = MutableStateFlow<Pair<Scheme, Int>?>(null)
    val selectedSchemeForDetail: StateFlow<Pair<Scheme, Int>?> = _selectedSchemeForDetail.asStateFlow()

    // History stream: merges Firestore snapshot listener when signed in with local cache
    val historyItems: StateFlow<List<SchemeHistoryItem>> = authRepo.currentUser
        .flatMapLatest { user ->
            if (user != null && user.uid.isNotBlank()) {
                historyRepo.observeFirestoreHistory(user.uid)
            } else {
                historyRepo.localHistory
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = historyRepo.localHistory.value
        )

    val currentUser: StateFlow<FirebaseUser?> = authRepo.currentUser

    init {
        // Attempt silent Google Sign-In on startup
        authRepo.attemptAutoSignIn(viewModelScope)
    }

    fun finishOpeningAnimation() {
        if (_currentScreen.value == Screen.OPENING_ANIMATION) {
            _currentScreen.value = Screen.HOME
        }
    }

    fun navigateToHome() {
        _currentScreen.value = Screen.HOME
    }

    fun navigateToSearch() {
        _currentScreen.value = Screen.STUDENT_FORM
    }

    fun navigateToHistory() {
        _currentScreen.value = Screen.HISTORY
    }

    fun navigateToBill() {
        if (_billResult.value != null) {
            _currentScreen.value = Screen.POS_BILL
        }
    }

    fun navigateBack() {
        _currentScreen.value = when (_currentScreen.value) {
            Screen.STUDENT_FORM -> Screen.HOME
            Screen.RESULTS -> Screen.STUDENT_FORM
            Screen.POS_BILL -> Screen.RESULTS
            Screen.SCHEME_DETAILS -> {
                if (_billResult.value != null) Screen.RESULTS else Screen.HISTORY
            }
            Screen.HISTORY -> Screen.HOME
            else -> Screen.HOME
        }
    }

    fun submitStudentForm(profile: StudentProfile, feeBreakdown: AcademicFeeBreakdown) {
        _studentProfile.value = profile
        _academicFees.value = feeBreakdown

        val matches = ScholarshipMatchingEngine.matchSchemes(profile, allSchemes, feeBreakdown)
        val bill = ScholarshipMatchingEngine.calculateBill(feeBreakdown, matches)

        _billResult.value = bill
        _currentScreen.value = Screen.RESULTS
    }

    fun openSchemeDetails(scheme: Scheme, estimatedSavings: Int) {
        _selectedSchemeForDetail.value = Pair(scheme, estimatedSavings)
        _currentScreen.value = Screen.SCHEME_DETAILS

        viewModelScope.launch {
            historyRepo.recordSchemeOpened(
                schemeId = scheme.id,
                schemeName = scheme.name,
                provider = scheme.provider,
                estimatedSavings = estimatedSavings
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepo.clearHistory()
        }
    }
}
