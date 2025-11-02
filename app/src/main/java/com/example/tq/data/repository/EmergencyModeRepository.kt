package com.example.tq.data.repository

import com.example.tq.data.local.dao.EmergencySupportLogDao
import com.example.tq.data.local.entities.EmergencySupportLog
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.MoodOption
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EmergencyModeRepository @Inject constructor(
    private val emergencyLogDao: EmergencySupportLogDao,
    private val questRepository: QuestRepository,
    private val userProgressRepository: UserProgressRepository
) {
    fun getEmergencyLogs(userId: String): Flow<List<EmergencySupportLog>> {
        return emergencyLogDao.getEmergencyLogs(userId)
    }

    fun getRecentEmergencyLogs(userId: String, limit: Int = 10): Flow<List<EmergencySupportLog>> {
        return emergencyLogDao.getRecentEmergencyLogs(userId, limit)
    }

    suspend fun triggerEmergencyMode(userId: String, reason: String?): String {
        val log = EmergencySupportLog(
            userId = userId,
            triggerReason = reason ?: "user_initiated",
            triggeredAt = System.currentTimeMillis()
        )

        val logId = emergencyLogDao.insertLog(log)

        // Record in user profile
        userProgressRepository.recordEmergencyMode(userId)

        return log.id
    }

    suspend fun exitEmergencyMode(logId: String, duration: Int) {
        emergencyLogDao.updateLogExit(logId, System.currentTimeMillis(), duration)
    }

    suspend fun updateEmergencyLog(log: EmergencySupportLog) {
        emergencyLogDao.updateLog(log)
    }

    suspend fun deferAllActiveQuests(userId: String): Int {
        val activeQuests = questRepository.getActiveQuests(userId).first()
        val questIds = activeQuests.map { it.id }

        if (questIds.isNotEmpty()) {
            questRepository.batchDeferQuests(questIds)
        }

        return questIds.size
    }

    suspend fun deferNonCriticalQuests(userId: String): Int {
        val activeQuests = questRepository.getActiveQuests(userId).first()
        val nonCriticalIds = activeQuests
            .filter { it.priority != com.example.tq.data.model.Priority.CRITICAL }
            .map { it.id }

        if (nonCriticalIds.isNotEmpty()) {
            questRepository.batchDeferQuests(nonCriticalIds)
        }

        return nonCriticalIds.size
    }

    suspend fun suggestOneTinyTask(userId: String): Quest? {
        // Find the easiest active quest
        val activeQuests = questRepository.getActiveQuests(userId).first()

        return activeQuests
            .filter { it.energyRequired == com.example.tq.data.model.EnergyLevel.LOW }
            .minByOrNull { it.estimatedDuration }
            ?: activeQuests.minByOrNull { it.estimatedDuration }
    }

    suspend fun getTotalEmergencyModeCount(userId: String): Int {
        return emergencyLogDao.getTotalEmergencyModeCount(userId)
    }

    suspend fun getEmergencyModeCountThisWeek(userId: String): Int {
        val oneWeekAgo = System.currentTimeMillis() - (7 * 24 * 60 * 60 * 1000L)
        return emergencyLogDao.getEmergencyModeCountSince(userId, oneWeekAgo)
    }

    suspend fun shouldSuggestEmergencyMode(userId: String): Boolean {
        // Check if user has many overdue quests
        val overdueCount = questRepository.getOverdueQuests(userId).first().size

        // Check if user has used emergency mode recently
        val recentUsage = getEmergencyModeCountThisWeek(userId)

        // Suggest emergency mode if overwhelmed but hasn't used it recently
        return overdueCount > 10 && recentUsage < 3
    }
}
