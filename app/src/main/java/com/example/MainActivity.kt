package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.NiViDatabase
import com.example.data.local.UserPreferencesManager
import com.example.data.model.PracticeSection
import com.example.data.repository.NiViRepository
import com.example.reminders.ReminderReceiver
import com.example.ui.components.NiViBottomBar
import com.example.ui.components.NiViDestination
import com.example.ui.components.NiViNavRail
import com.example.ui.screens.GoalsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.MySpaceScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.theme.NiViTheme
import com.example.ui.theme.WarmCream
import com.example.ui.viewmodel.NiViViewModel
import com.example.ui.viewmodel.NiViViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ReminderReceiver.ensureChannel(this)

        val database = NiViDatabase.getInstance(applicationContext)
        val prefsManager = UserPreferencesManager(applicationContext)
        val repository = NiViRepository(database, prefsManager)

        setContent {
            NiViTheme {
                val viewModel: NiViViewModel = viewModel(
                    factory = NiViViewModelFactory(repository)
                )
                NiViApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun NiViApp(viewModel: NiViViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var requestedPracticeSection by remember { mutableStateOf(PracticeSection.GRATITUDE) }

    val navigateTo: (NiViDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmCream)
    ) {
        val useNavRail = maxWidth >= 600.dp

        if (useNavRail) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
            ) {
                NiViNavRail(
                    currentRoute = currentRoute,
                    onNavigate = navigateTo
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NiViNavHost(
                        navController = navController,
                        uiState = uiState,
                        viewModel = viewModel,
                        requestedPracticeSection = requestedPracticeSection,
                        onPracticeSectionChanged = { requestedPracticeSection = it },
                        onOpenPractice = { section ->
                            requestedPracticeSection = section
                            navigateTo(NiViDestination.PRACTICE)
                        },
                        onOpenJournal = { navigateTo(NiViDestination.JOURNAL) },
                        modifier = Modifier.widthIn(max = 720.dp)
                    )
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = WarmCream,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    NiViBottomBar(
                        currentRoute = currentRoute,
                        onNavigate = navigateTo
                    )
                }
            ) { innerPadding ->
                NiViNavHost(
                    navController = navController,
                    uiState = uiState,
                    viewModel = viewModel,
                    requestedPracticeSection = requestedPracticeSection,
                    onPracticeSectionChanged = { requestedPracticeSection = it },
                    onOpenPractice = { section ->
                        requestedPracticeSection = section
                        navigateTo(NiViDestination.PRACTICE)
                    },
                    onOpenJournal = { navigateTo(NiViDestination.JOURNAL) },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun NiViNavHost(
    navController: androidx.navigation.NavHostController,
    uiState: com.example.ui.viewmodel.NiViUiState,
    viewModel: NiViViewModel,
    requestedPracticeSection: PracticeSection,
    onPracticeSectionChanged: (PracticeSection) -> Unit,
    onOpenPractice: (PracticeSection) -> Unit,
    onOpenJournal: () -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NiViDestination.HOME.route,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
        modifier = modifier
    ) {
        composable(NiViDestination.HOME.route) {
            HomeScreen(
                uiState = uiState,
                onSaveIntention = viewModel::saveTodayIntention,
                onCycleAffirmation = viewModel::cycleDailyAffirmation,
                onToggleAffirmationFavorite = {
                    val current = uiState.affirmations.firstOrNull {
                        it.text == uiState.todayIntention.affirmationText
                    }
                    if (current != null) {
                        viewModel.toggleAffirmationFavorite(current)
                    }
                },
                onToggleRitual = viewModel::toggleRitual,
                onOpenPractice = onOpenPractice,
                onOpenJournal = onOpenJournal
            )
        }
        composable(NiViDestination.PRACTICE.route) {
            PracticeScreen(
                uiState = uiState,
                initialSection = requestedPracticeSection,
                onSectionChanged = onPracticeSectionChanged,
                onAddGratitude = viewModel::addGratitude,
                onDeleteGratitude = viewModel::deleteGratitude,
                onToggleAffirmationFavorite = viewModel::toggleAffirmationFavorite,
                onUseAffirmationToday = viewModel::setDailyAffirmation,
                onAddCustomAffirmation = viewModel::addCustomAffirmation,
                onDeleteAffirmation = viewModel::deleteAffirmation,
                onSaveManifestation = viewModel::saveManifestation,
                onCompleteBreath = {
                    if (!uiState.todayIntention.morningBreathDone) {
                        viewModel.toggleRitual("breath")
                    }
                }
            )
        }
        composable(NiViDestination.GOALS.route) {
            GoalsScreen(
                uiState = uiState,
                onAddGoal = viewModel::addGoal,
                onStepGoal = viewModel::stepGoal,
                onToggleComplete = viewModel::toggleGoalComplete,
                onDeleteGoal = viewModel::deleteGoal
            )
        }
        composable(NiViDestination.JOURNAL.route) {
            JournalScreen(
                uiState = uiState,
                onSaveEntry = viewModel::saveJournalEntry,
                onDeleteEntry = viewModel::deleteJournalEntry
            )
        }
        composable(NiViDestination.MY_SPACE.route) {
            MySpaceScreen(
                uiState = uiState,
                onUpdateProfile = viewModel::updateProfile,
                onUpdateHaptics = viewModel::updateHaptics,
                onUpdateReminder = viewModel::updateReminder,
                onBuildExportSummary = viewModel::buildExportSummary
            )
        }
    }
}
