package com.dhidroid.dhidroidbrowser.ui.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dhidroid.dhidroidbrowser.browser.tabs.BrowserViewModel
import com.dhidroid.dhidroidbrowser.ui.bookmarks.BookmarksScreen
import com.dhidroid.dhidroidbrowser.ui.bookmarks.BookmarksViewModel
import com.dhidroid.dhidroidbrowser.ui.browser.BrowserScreen
import com.dhidroid.dhidroidbrowser.ui.components.BrowserBottomBar
import com.dhidroid.dhidroidbrowser.ui.home.HistoryScreen
import com.dhidroid.dhidroidbrowser.ui.home.HomeScreen
import com.dhidroid.dhidroidbrowser.ui.onboarding.OnboardingScreen
import com.dhidroid.dhidroidbrowser.ui.onboarding.OnboardingViewModel
import com.dhidroid.dhidroidbrowser.ui.settings.SettingsScreen
import com.dhidroid.dhidroidbrowser.ui.tabs.TabSwitcherScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "browser"

    val browserViewModel: BrowserViewModel = viewModel()
    val onboardingViewModel: OnboardingViewModel = viewModel()
    val bookmarksViewModel: BookmarksViewModel = viewModel()
    
    val onboardingCompleted by onboardingViewModel.isOnboardingCompleted.collectAsState(initial = null)
    val tabs by browserViewModel.tabs.collectAsState()
    var showMenuSheet by remember { mutableStateOf(false) }

    if (onboardingCompleted == null) return

    val startDest = if (onboardingCompleted == true) "browser" else "onboarding"

    Scaffold(
        modifier = modifier,
        bottomBar = {
            if (currentRoute != "onboarding") {
                BrowserBottomBar(
                    currentRoute = currentRoute,
                    tabCount = tabs.size,
                    onNavigateToHome = {
                        navController.navigate("home") {
                            popUpTo("browser")
                            launchSingleTop = true
                        }
                    },
                    onNavigateToTabs = {
                        if (currentRoute == "browser") {
                            navController.navigate("tab_switcher") {
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate("browser") {
                                popUpTo("browser")
                                launchSingleTop = true
                            }
                        }
                    },
                    onNavigateToBookmarks = {
                        navController.navigate("bookmarks") {
                            popUpTo("browser")
                            launchSingleTop = true
                        }
                    },
                    onNavigateToHistory = {
                        navController.navigate("history") {
                            popUpTo("browser")
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDest,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("onboarding") {
                OnboardingScreen(
                    onFinished = {
                        onboardingViewModel.completeOnboarding()
                        navController.navigate("browser") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                )
            }
            composable("home") {
                HomeScreen(
                    onNavigateToUrl = { url ->
                        val formattedUrl = if (url.startsWith("http")) url else "https://www.google.com/search?q=$url"
                        browserViewModel.createNewTab(formattedUrl)
                        navController.navigate("browser") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    onNavigateToBookmarks = {
                        navController.navigate("bookmarks") { launchSingleTop = true }
                    },
                    onNavigateToHistory = {
                        navController.navigate("history") { launchSingleTop = true }
                    }
                )
            }
            composable("history") {
                HistoryScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToUrl = { url ->
                        browserViewModel.createNewTab(url)
                        navController.navigate("browser") {
                            popUpTo("browser")
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("browser") {
                BrowserScreen(
                    viewModel = browserViewModel,
                    onAddBookmark = { title, url ->
                        bookmarksViewModel.addBookmark(title, url)
                    }
                )
            }
            composable("tab_switcher") {
                TabSwitcherScreen(
                    viewModel = browserViewModel,
                    onTabSelected = {
                        navController.navigate("browser") {
                            popUpTo("browser")
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("bookmarks") {
                BookmarksScreen(
                    viewModel = bookmarksViewModel,
                    onNavigateToUrl = { url ->
                        browserViewModel.createNewTab(url)
                        navController.navigate("browser") {
                            popUpTo("browser")
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable("settings") {
                SettingsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }

        if (showMenuSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMenuSheet = false }
            ) {
                ListItem(
                    headlineContent = { Text("Settings") },
                    leadingContent = { Icon(Icons.Default.Settings, contentDescription = null) },
                    modifier = Modifier.clickable {
                        showMenuSheet = false
                        navController.navigate("settings") { launchSingleTop = true }
                    }
                )
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
