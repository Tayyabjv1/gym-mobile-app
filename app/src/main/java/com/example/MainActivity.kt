package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.GymViewModel
import com.example.ui.screens.*
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {

    private val viewModel: GymViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            GymPlanTheme {
                GymAppMain(viewModel = viewModel)
            }
        }
    }
}

enum class NavigationTab(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector, val tag: String) {
    TODAY("Today", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "tab_today"),
    MACHINES("Machines", Icons.Filled.QrCodeScanner, Icons.Outlined.QrCodeScanner, "tab_machines"),
    AI_PLAN("AI Plan", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_ai_plan"),
    WEIGHT("Weight", Icons.Filled.MonitorWeight, Icons.Outlined.MonitorWeight, "tab_weight"),
    HABITS("Habits", Icons.Filled.Restaurant, Icons.Outlined.Restaurant, "tab_habits")
}

@Composable
fun GymAppMain(viewModel: GymViewModel) {
    var currentTab by remember { mutableStateOf(NavigationTab.TODAY) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val statusMessage by viewModel.statusMessage.collectAsState()

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = SlateDarkCard,
                contentColor = VibrantOrange,
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                NavigationTab.values().forEach { tab ->
                    val isSelected = !isSettingsOpen && currentTab == tab
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            isSettingsOpen = false
                            currentTab = tab
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.title
                            )
                        },
                        label = { Text(tab.title, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CrispWhiteText,
                            selectedTextColor = VibrantOrange,
                            indicatorColor = VibrantOrange,
                            unselectedIconColor = TextLightMuted,
                            unselectedTextColor = TextLightMuted
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            if (isSettingsOpen) {
                SettingsScreen(
                    viewModel = viewModel,
                    onBackClick = { isSettingsOpen = false }
                )
            } else {
                when (currentTab) {
                    NavigationTab.TODAY -> TodayDashboardScreen(
                        viewModel = viewModel,
                        onNavigateToScan = { currentTab = NavigationTab.MACHINES },
                        onNavigateToPlan = { currentTab = NavigationTab.AI_PLAN },
                        onNavigateToWeight = { currentTab = NavigationTab.WEIGHT },
                        onNavigateToDiet = { currentTab = NavigationTab.HABITS },
                        onNavigateToSettings = { isSettingsOpen = true }
                    )
                    NavigationTab.MACHINES -> EquipmentScanScreen(viewModel = viewModel)
                    NavigationTab.AI_PLAN -> PlanGeneratorScreen(
                        viewModel = viewModel,
                        onNavigateToSettings = { isSettingsOpen = true }
                    )
                    NavigationTab.WEIGHT -> WeightTrackerScreen(viewModel = viewModel)
                    NavigationTab.HABITS -> EatingHabitsScreen(viewModel = viewModel)
                }
            }
        }
    }
}
