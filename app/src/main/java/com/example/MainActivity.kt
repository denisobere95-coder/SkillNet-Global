package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.SkillNetViewModel
import com.example.ui.navigation.Screen
import com.example.ui.navigation.navItems
import com.example.ui.screens.CvBuilderScreen
import com.example.ui.screens.InterviewCoachScreen
import com.example.ui.screens.JobsFeedScreen
import com.example.ui.screens.SkillVerificationScreen
import com.example.ui.screens.UserProfileScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.DarkNavyText
import com.example.ui.theme.LightSurfaceVariant
import com.example.ui.theme.LightTextSecondary
import com.example.ui.theme.OceanBluePrimary
import com.example.ui.theme.SkillNetTheme
import com.example.ui.theme.SkyBlueContainer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkillNetTheme {
                val viewModel: SkillNetViewModel = viewModel()
                SkillNetApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SkillNetApp(
    viewModel: SkillNetViewModel
) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Jobs) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("bottom_navigation_bar"),
                containerColor = LightSurfaceVariant,
                contentColor = DarkNavyText
            ) {
                navItems.forEach { screen ->
                    val isSelected = currentScreen.route == screen.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { currentScreen = screen },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title
                            )
                        },
                        label = { Text(text = screen.title) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DarkNavyText,
                            selectedTextColor = DarkNavyText,
                            indicatorColor = SkyBlueContainer,
                            unselectedIconColor = LightTextSecondary,
                            unselectedTextColor = LightTextSecondary
                        ),
                        modifier = Modifier.testTag("nav_item_${screen.route}")
                    )
                }
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier.padding(innerPadding)
        when (currentScreen) {
            Screen.Jobs -> JobsFeedScreen(viewModel = viewModel, modifier = screenModifier)
            Screen.CvBuilder -> CvBuilderScreen(viewModel = viewModel, modifier = screenModifier)
            Screen.InterviewCoach -> InterviewCoachScreen(viewModel = viewModel, modifier = screenModifier)
            Screen.Verification -> SkillVerificationScreen(viewModel = viewModel, modifier = screenModifier)
            Screen.Wallet -> WalletScreen(viewModel = viewModel, modifier = screenModifier)
            Screen.Profile -> UserProfileScreen(
                viewModel = viewModel,
                onNavigateToCvBuilder = { currentScreen = Screen.CvBuilder },
                onNavigateToVerification = { currentScreen = Screen.Verification },
                onNavigateToJobs = { currentScreen = Screen.Jobs },
                modifier = screenModifier
            )
        }
    }
}
