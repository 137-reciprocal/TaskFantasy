package com.example.tq.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tq.navigation.Screen
import com.example.tq.ui.components.BottomNavItem

@Composable
fun MainScreen(
    onNavigateToCreateQuest: () -> Unit,
    onNavigateToQuestDetail: (String) -> Unit,
    onNavigateToEditQuest: (String) -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToHabits: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToContainers: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                val items = listOf(
                    BottomNavItem.Dashboard,
                    BottomNavItem.Quests,
                    BottomNavItem.Character,
                    BottomNavItem.Emergency
                )

                items.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    onNavigateToQuests = {
                        navController.navigate(Screen.Quests.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToCharacter = {
                        navController.navigate(Screen.Character.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToEmergency = {
                        navController.navigate(Screen.Emergency.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToCreateQuest = onNavigateToCreateQuest,
                    onNavigateToQuestDetail = onNavigateToQuestDetail,
                    onNavigateToContainers = onNavigateToContainers
                )
            }

            composable(Screen.Quests.route) {
                QuestListScreen(
                    onNavigateBack = { },
                    onQuestClick = onNavigateToQuestDetail,
                    onCreateQuest = onNavigateToCreateQuest,
                    onNavigateToSettings = onNavigateToSettings
                )
            }

            composable(Screen.Character.route) {
                CharacterScreen(
                    onNavigateBack = { },
                    onNavigateToRewards = onNavigateToRewards,
                    onNavigateToSettings = onNavigateToSettings
                )
            }

            composable(Screen.Emergency.route) {
                EmergencyModeScreen(
                    onExit = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    }
}
