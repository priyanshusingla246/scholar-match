package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.BillCalculationResult
import com.example.ui.AppViewModel
import com.example.ui.Screen
import com.example.ui.components.OpeningAnimation
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.POSBillScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SchemeDetailsScreen
import com.example.ui.screens.StudentFormScreen
import com.example.ui.theme.ScholarMatchTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ScholarMatchTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ScholarMatchApp()
                }
            }
        }
    }
}

@Composable
fun ScholarMatchApp(viewModel: AppViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val studentProfile by viewModel.studentProfile.collectAsState()
    val academicFees by viewModel.academicFees.collectAsState()
    val billResult by viewModel.billResult.collectAsState()
    val selectedScheme by viewModel.selectedSchemeForDetail.collectAsState()
    val historyItems by viewModel.historyItems.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    when (currentScreen) {
        Screen.OPENING_ANIMATION -> {
            OpeningAnimation(
                onFinished = { viewModel.finishOpeningAnimation() }
            )
        }

        Screen.HOME -> {
            HomeScreen(
                historyItems = historyItems,
                currentUser = currentUser,
                authRepository = viewModel.authRepo,
                onNavigateToSearch = { viewModel.navigateToSearch() },
                onNavigateToHistory = { viewModel.navigateToHistory() }
            )
        }

        Screen.STUDENT_FORM -> {
            StudentFormScreen(
                colleges = viewModel.colleges,
                initialProfile = studentProfile,
                onBack = { viewModel.navigateBack() },
                onSubmit = { profile, feeBreakdown ->
                    viewModel.submitStudentForm(profile, feeBreakdown)
                }
            )
        }

        Screen.RESULTS -> {
            val result = billResult
            if (result != null) {
                ResultsScreen(
                    billResult = result,
                    onBack = { viewModel.navigateBack() },
                    onExploreScheme = { scheme, amount ->
                        viewModel.openSchemeDetails(scheme, amount)
                    },
                    onViewBill = { viewModel.navigateToBill() }
                )
            } else {
                viewModel.navigateToSearch()
            }
        }

        Screen.POS_BILL -> {
            val result = billResult
            if (result != null) {
                POSBillScreen(
                    student = studentProfile,
                    billResult = result,
                    onBack = { viewModel.navigateBack() },
                    onExploreSchemes = {
                        viewModel.navigateBack() // returns to Results
                    }
                )
            } else {
                viewModel.navigateToSearch()
            }
        }

        Screen.SCHEME_DETAILS -> {
            val schemePair = selectedScheme
            if (schemePair != null) {
                SchemeDetailsScreen(
                    scheme = schemePair.first,
                    estimatedAmount = schemePair.second,
                    academicFees = academicFees,
                    historyRepository = viewModel.historyRepo,
                    onBack = { viewModel.navigateBack() }
                )
            } else {
                viewModel.navigateBack()
            }
        }

        Screen.HISTORY -> {
            HistoryScreen(
                historyItems = historyItems,
                allSchemes = viewModel.allSchemes,
                onBack = { viewModel.navigateBack() },
                onSelectScheme = { scheme, amount ->
                    viewModel.openSchemeDetails(scheme, amount)
                },
                onClearHistory = { viewModel.clearHistory() },
                onStartSearch = { viewModel.navigateToSearch() }
            )
        }
    }
}
