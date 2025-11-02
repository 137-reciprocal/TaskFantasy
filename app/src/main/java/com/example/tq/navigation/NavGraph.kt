package com.example.tq.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.tq.ui.screens.*

@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Onboarding
        composable(Screen.SortingCeremony.route) {
            SortingCeremonyScreen(
                onComplete = { faction ->
                    navController.navigate("main") {
                        popUpTo(Screen.SortingCeremony.route) { inclusive = true }
                    }
                }
            )
        }

        // Main app with bottom navigation
        composable("main") {
            MainScreen(
                onNavigateToCreateQuest = {
                    navController.navigate(Screen.CreateQuest.route)
                },
                onNavigateToQuestDetail = { questId ->
                    navController.navigate(Screen.QuestDetail.createRoute(questId))
                },
                onNavigateToEditQuest = { questId ->
                    navController.navigate(Screen.EditQuest.createRoute(questId))
                },
                onNavigateToRewards = {
                    navController.navigate(Screen.Rewards.route)
                },
                onNavigateToHabits = {
                    navController.navigate(Screen.Habits.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToContainers = {
                    navController.navigate(Screen.Containers.route)
                }
            )
        }

        // Quest Detail
        composable(
            route = Screen.QuestDetail.route,
            arguments = listOf(navArgument("questId") { type = NavType.StringType })
        ) { backStackEntry ->
            val questId = backStackEntry.arguments?.getString("questId") ?: return@composable
            QuestDetailScreen(
                questId = questId,
                onNavigateBack = { navController.navigateUp() },
                onEdit = { navController.navigate(Screen.EditQuest.createRoute(questId)) }
            )
        }

        // Create Quest
        composable(Screen.CreateQuest.route) {
            CreateQuestScreen(
                onNavigateBack = { navController.navigateUp() },
                onQuestCreated = { navController.navigateUp() }
            )
        }

        // Edit Quest
        composable(
            route = Screen.EditQuest.route,
            arguments = listOf(navArgument("questId") { type = NavType.StringType })
        ) { backStackEntry ->
            val questId = backStackEntry.arguments?.getString("questId") ?: return@composable
            EditQuestScreen(
                questId = questId,
                onNavigateBack = { navController.navigateUp() },
                onQuestUpdated = { navController.navigateUp() }
            )
        }

        // Settings
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        // Habits
        composable(Screen.Habits.route) {
            HabitsScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        // Rewards
        composable(Screen.Rewards.route) {
            RewardsScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }

        // Containers (Projects/Raids/Missions/Adventures)
        composable(Screen.Containers.route) {
            ContainersScreen(
                onNavigateBack = { navController.navigateUp() },
                onNavigateToCreateContainer = {
                    navController.navigate(Screen.CreateContainer.route)
                },
                onContainerClick = { containerId ->
                    navController.navigate(Screen.ContainerDetail.createRoute(containerId))
                }
            )
        }

        // Create Container
        composable(Screen.CreateContainer.route) {
            CreateContainerScreen(
                onNavigateBack = { navController.navigateUp() },
                onContainerCreated = { navController.navigateUp() }
            )
        }

        // Container Detail
        composable(
            route = Screen.ContainerDetail.route,
            arguments = listOf(navArgument("containerId") { type = NavType.StringType })
        ) { backStackEntry ->
            val containerId = backStackEntry.arguments?.getString("containerId") ?: return@composable
            ContainerDetailScreen(
                containerId = containerId,
                onNavigateBack = { navController.navigateUp() },
                onNavigateToCreateQuest = {
                    navController.navigate(Screen.CreateQuest.route)
                },
                onNavigateToQuestDetail = { questId ->
                    navController.navigate(Screen.QuestDetail.createRoute(questId))
                }
            )
        }
    }
}
