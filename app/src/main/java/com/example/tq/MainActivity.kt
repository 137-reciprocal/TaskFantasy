package com.example.tq

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.compose.rememberNavController
import com.example.tq.data.model.ColorIntensity
import com.example.tq.data.model.ColorMode
import com.example.tq.data.model.ThemeType
import com.example.tq.data.repository.UserRepository
import com.example.tq.navigation.NavGraph
import com.example.tq.navigation.Screen
import com.example.tq.ui.theme.HogwartsTaskManagerTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var userRepository: UserRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var startDestination by remember { mutableStateOf<String?>(null) }
            var userTheme by remember { mutableStateOf(ThemeType.HOGWARTS) }
            var userColorMode by remember { mutableStateOf(ColorMode.SYSTEM) }
            var userColorIntensity by remember { mutableStateOf(ColorIntensity.NORMAL) }
            var userFaction by remember { mutableStateOf<String?>(null) }

            // Continuously observe user for theme changes
            LaunchedEffect(Unit) {
                userRepository.getUser().collect { user ->
                    if (user != null) {
                        userTheme = user.themePreference
                        userColorMode = user.colorMode
                        userColorIntensity = user.colorIntensity
                        userFaction = user.faction

                        if (startDestination == null) {
                            startDestination = if (user.onboardingCompleted) {
                                "main"
                            } else {
                                Screen.SortingCeremony.route
                            }
                        }
                    } else if (startDestination == null) {
                        startDestination = Screen.SortingCeremony.route
                    }
                }
            }

            HogwartsTaskManagerTheme(
                themeType = userTheme,
                colorMode = userColorMode,
                colorIntensity = userColorIntensity,
                faction = userFaction
            ) {
                if (startDestination != null) {
                    val navController = rememberNavController()
                    NavGraph(
                        navController = navController,
                        startDestination = startDestination!!
                    )
                }
            }
        }
    }
}
