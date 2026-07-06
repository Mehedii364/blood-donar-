package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.BloodViewModel
import com.example.ui.Screen
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: BloodViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppShell(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(viewModel: BloodViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier.testTag("bottom_nav_bar")
            ) {
                NavigationBarItem(
                    selected = currentScreen is Screen.Dashboard,
                    onClick = { viewModel.navigateTo(Screen.Dashboard) },
                    icon = {
                        Icon(
                            imageVector = if (currentScreen is Screen.Dashboard) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Dashboard"
                        )
                    },
                    label = { Text("Home") },
                    modifier = Modifier.testTag("nav_home")
                )

                NavigationBarItem(
                    selected = currentScreen is Screen.FindDonors,
                    onClick = { viewModel.navigateTo(Screen.FindDonors) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Find Donors"
                        )
                    },
                    label = { Text("Find Donors") },
                    modifier = Modifier.testTag("nav_search")
                )

                NavigationBarItem(
                    selected = currentScreen is Screen.CreateRequest,
                    onClick = { viewModel.navigateTo(Screen.CreateRequest) },
                    icon = {
                        Icon(
                            imageVector = if (currentScreen is Screen.CreateRequest) Icons.Default.AddCircle else Icons.Outlined.AddCircle,
                            contentDescription = "Request Blood"
                        )
                    },
                    label = { Text("Request") },
                    modifier = Modifier.testTag("nav_request")
                )

                NavigationBarItem(
                    selected = currentScreen is Screen.AIChat,
                    onClick = { viewModel.navigateTo(Screen.AIChat) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Assistant"
                        )
                    },
                    label = { Text("AI Helper") },
                    modifier = Modifier.testTag("nav_ai")
                )

                NavigationBarItem(
                    selected = currentScreen is Screen.Profile,
                    onClick = { viewModel.navigateTo(Screen.Profile) },
                    icon = {
                        Icon(
                            imageVector = if (currentScreen is Screen.Profile) Icons.Default.AccountCircle else Icons.Outlined.AccountCircle,
                            contentDescription = "Profile"
                        )
                    },
                    label = { Text("Profile") },
                    modifier = Modifier.testTag("nav_profile")
                )
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentScreen,
            modifier = Modifier.padding(innerPadding),
            transitionSpec = {
                (fadeIn() + slideInVertically { it / 3 }).togetherWith(fadeOut())
            },
            label = "screen_transition"
        ) { screen ->
            when (screen) {
                is Screen.Dashboard -> DashboardScreen(viewModel = viewModel)
                is Screen.FindDonors -> FindDonorsScreen(viewModel = viewModel)
                is Screen.CreateRequest -> CreateRequestScreen(viewModel = viewModel)
                is Screen.AIChat -> AIChatScreen(viewModel = viewModel)
                is Screen.Profile -> ProfileScreen(viewModel = viewModel)
            }
        }
    }
}
