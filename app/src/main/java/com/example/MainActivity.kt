package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.local.AppDatabase
import com.example.data.repository.GiveawayRepository
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.util.UnityAdsManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize Room Local Fallback Caching Storage
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = GiveawayRepository(database.giveawayDao())
        val viewModel = MainViewModel(repository)

        // 2. Initialize Unity Ads SDK with our custom Game ID
        UnityAdsManager.initialize(applicationContext, testMode = true)

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                MainAppLayout(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout(viewModel: MainViewModel) {
    // Current tab selection state
    var currentTab by remember { mutableStateOf("home") }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                val tabs = listOf(
                    NavigationItem("home", "Home", Icons.Default.Home),
                    NavigationItem("giveaway", "Giveaway", Icons.Default.Upload),
                    NavigationItem("profile", "Profile", Icons.Default.Person),
                    NavigationItem("settings", "Settings", Icons.Default.Settings),
                    NavigationItem("admin", "Admin", Icons.Default.Lock)
                )

                for (tab in tabs) {
                    val isSelected = currentTab == tab.id
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentTab = tab.id },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                        label = { Text(text = tab.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        )
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen Switcher
            when (currentTab) {
                "home" -> HomeScreen(
                    viewModel = viewModel,
                    onNavigateToGiveaway = { currentTab = "giveaway" }
                )
                "giveaway" -> GiveawayScreen(viewModel = viewModel)
                "profile" -> ProfileScreen(viewModel = viewModel)
                "settings" -> SettingsScreen(viewModel = viewModel)
                "admin" -> AdminScreen(viewModel = viewModel)
            }
        }
    }
}

data class NavigationItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)
