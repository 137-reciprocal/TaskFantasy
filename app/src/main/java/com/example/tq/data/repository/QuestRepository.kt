package com.example.tq.data.repository

import com.example.tq.data.local.dao.QuestDao
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import com.example.tq.data.model.QuestStatus
import kotlinx.coroutines.flow.Flow
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestRepository @Inject constructor(
    private val questDao: QuestDao
) {
    fun getActiveQuests(userId: String): Flow<List<Quest>> {
        return questDao.getActiveQuests(userId)
    }

    fun getTodaysQuests(userId: String): Flow<List<Quest>> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        val startOfDay = calendar.timeInMillis

        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        val endOfDay = calendar.timeInMillis

        return questDao.getTodaysQuests(userId, startOfDay, endOfDay)
    }

    fun getOverdueQuests(userId: String): Flow<List<Quest>> {
        return questDao.getOverdueQuests(userId, System.currentTimeMillis())
    }

    fun getQuestsByEnergyLevel(userId: String, energyLevel: EnergyLevel): Flow<List<Quest>> {
        return questDao.getQuestsByEnergy(userId, energyLevel)
    }

    fun getHighPriorityQuests(userId: String): Flow<List<Quest>> {
        return questDao.getQuestsByPriorities(userId, listOf(Priority.CRITICAL, Priority.HIGH))
    }

    fun getQuestById(questId: String): Flow<Quest?> {
        return questDao.getQuestById(questId)
    }

    suspend fun getQuestByIdSync(questId: String): Quest? {
        return questDao.getQuestByIdSync(questId)
    }

    fun getSubQuests(userId: String, parentId: String): Flow<List<Quest>> {
        return questDao.getSubQuests(userId, parentId)
    }

    fun getRecentlyCompleted(userId: String, limit: Int = 10): Flow<List<Quest>> {
        return questDao.getRecentlyCompleted(userId, limit)
    }

    fun getActiveQuestCount(userId: String): Flow<Int> {
        return questDao.getActiveQuestCount(userId)
    }

    suspend fun insertQuest(quest: Quest): Long {
        return questDao.insertQuest(quest)
    }

    suspend fun updateQuest(quest: Quest) {
        questDao.updateQuest(quest)
    }

    suspend fun deleteQuest(quest: Quest) {
        questDao.deleteQuest(quest)
    }

    suspend fun completeQuest(questId: String, duration: Int? = null) {
        questDao.completeQuest(questId, System.currentTimeMillis(), duration)
    }

    suspend fun deferQuest(questId: String) {
        questDao.deferQuest(questId, System.currentTimeMillis())
    }

    suspend fun batchDeferQuests(questIds: List<String>) {
        questDao.batchDeferQuests(questIds, System.currentTimeMillis())
    }

    suspend fun updateQuestStatus(questId: String, status: QuestStatus) {
        questDao.updateQuestStatus(questId, status, System.currentTimeMillis())
    }

    suspend fun getAverageCompletionTime(userId: String): Float {
        return questDao.getAverageCompletionTime(userId) ?: 0f
    }

    fun getQuestsByTag(userId: String, tag: String): Flow<List<Quest>> {
        return questDao.getQuestsByTag(userId, tag)
    }
}
