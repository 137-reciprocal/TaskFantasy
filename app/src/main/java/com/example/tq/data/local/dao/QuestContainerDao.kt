package com.example.tq.data.local.dao

import androidx.room.*
import com.example.tq.data.local.entities.QuestContainer
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestContainerDao {
    @Query("SELECT * FROM quest_containers WHERE userId = :userId AND active = 1 ORDER BY createdAt DESC")
    fun getActiveContainers(userId: String): Flow<List<QuestContainer>>

    @Query("SELECT * FROM quest_containers WHERE id = :containerId")
    fun getContainerById(containerId: String): Flow<QuestContainer?>

    @Query("SELECT * FROM quest_containers WHERE id = :containerId")
    suspend fun getContainerByIdSync(containerId: String): QuestContainer?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContainer(container: QuestContainer)

    @Update
    suspend fun updateContainer(container: QuestContainer)

    @Delete
    suspend fun deleteContainer(container: QuestContainer)

    @Query("UPDATE quest_containers SET completedQuests = completedQuests + 1 WHERE id = :containerId")
    suspend fun incrementCompletedQuests(containerId: String)

    @Query("UPDATE quest_containers SET totalQuests = :total, totalXPReward = :totalXP WHERE id = :containerId")
    suspend fun updateContainerStats(containerId: String, total: Int, totalXP: Int)

    @Query("SELECT COUNT(*) FROM quest_containers WHERE userId = :userId AND active = 1")
    fun getActiveContainerCount(userId: String): Flow<Int>
}
