package com.example.tq.navigation

sealed class Screen(val route: String) {
    object SortingCeremony : Screen("sorting_ceremony")
    object Dashboard : Screen("dashboard")
    object Containers : Screen("containers")
    object ContainerDetail : Screen("container_detail/{containerId}") {
        fun createRoute(containerId: String) = "container_detail/$containerId"
    }
    object CreateContainer : Screen("create_container")
    object Quests : Screen("quests")
    object QuestDetail : Screen("quest_detail/{questId}") {
        fun createRoute(questId: String) = "quest_detail/$questId"
    }
    object CreateQuest : Screen("create_quest")
    object EditQuest : Screen("edit_quest/{questId}") {
        fun createRoute(questId: String) = "edit_quest/$questId"
    }
    object Character : Screen("character")
    object Emergency : Screen("emergency")
    object Settings : Screen("settings")
    object Habits : Screen("habits")
    object Rewards : Screen("rewards")
}
