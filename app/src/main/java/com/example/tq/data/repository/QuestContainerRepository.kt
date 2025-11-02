package com.example.tq.data.repository

import com.example.tq.data.local.dao.QuestContainerDao
import com.example.tq.data.local.dao.QuestDao
import com.example.tq.data.local.entities.QuestContainer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestContainerRepository @Inject constructor(
    private val questContainerDao: QuestContainerDao,
    private val questDao: QuestDao
) {
    fun getActiveContainers(userId: String): Flow<List<QuestContainer>> {
        return questContainerDao.getActiveContainers(userId)
    }

    fun getContainerById(containerId: String): Flow<QuestContainer?> {
        return questContainerDao.getContainerById(containerId)
    }

    suspend fun getContainerByIdSync(containerId: String): QuestContainer? {
        return questContainerDao.getContainerByIdSync(containerId)
    }

    suspend fun insertContainer(container: QuestContainer) {
        questContainerDao.insertContainer(container)
    }

    suspend fun updateContainer(container: QuestContainer) {
        questContainerDao.updateContainer(container)
    }

    suspend fun deleteContainer(container: QuestContainer) {
        questContainerDao.deleteContainer(container)
    }

    suspend fun incrementCompletedQuests(containerId: String) {
        questContainerDao.incrementCompletedQuests(containerId)
    }

    suspend fun updateContainerStats(containerId: String, userId: String) {
        // Get all quests in this container
        val quests = questDao.getActiveQuests(userId).first()
            .filter { it.containerId == containerId }

        val total = quests.size
        val totalXP = quests.sumOf { it.xpReward }

        questContainerDao.updateContainerStats(containerId, total, totalXP)
    }

    fun getActiveContainerCount(userId: String): Flow<Int> {
        return questContainerDao.getActiveContainerCount(userId)
    }
}
