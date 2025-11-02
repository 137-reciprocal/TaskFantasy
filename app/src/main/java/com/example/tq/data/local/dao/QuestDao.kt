package com.example.tq.data.local.dao

import androidx.room.*
import com.example.tq.data.local.entities.Quest
import com.example.tq.data.model.EnergyLevel
import com.example.tq.data.model.Priority
import com.example.tq.data.model.QuestStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests WHERE userId = :userId AND status = :status ORDER BY dueDate ASC, priority DESC")
    fun getQuestsByStatus(userId: String, status: QuestStatus): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE userId = :userId AND status = 'ACTIVE' ORDER BY dueDate ASC, priority DESC")
    fun getActiveQuests(userId: String): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE userId = :userId AND status = 'ACTIVE' AND (dueDate IS NULL OR dueDate >= :startOfDay) AND (dueDate IS NULL OR dueDate <= :endOfDay) ORDER BY priority DESC")
    fun getTodaysQuests(userId: String, startOfDay: Long, endOfDay: Long): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE userId = :userId AND status = 'ACTIVE' AND dueDate < :currentTime ORDER BY dueDate ASC")
    fun getOverdueQuests(userId: String, currentTime: Long): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE userId = :userId AND status = 'ACTIVE' AND energyRequired = :energyLevel ORDER BY priority DESC")
    fun getQuestsByEnergy(userId: String, energyLevel: EnergyLevel): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE userId = :userId AND status = 'ACTIVE' AND priority IN (:priorities) ORDER BY dueDate ASC")
    fun getQuestsByPriorities(userId: String, priorities: List<Priority>): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE id = :questId")
    fun getQuestById(questId: String): Flow<Quest?>

    @Query("SELECT * FROM quests WHERE id = :questId")
    suspend fun getQuestByIdSync(questId: String): Quest?

    @Query("SELECT * FROM quests WHERE userId = :userId AND parentQuestId = :parentId")
    fun getSubQuests(userId: String, parentId: String): Flow<List<Quest>>

    @Query("SELECT * FROM quests WHERE userId = :userId AND status = 'COMPLETED' ORDER BY completedAt DESC LIMIT :limit")
    fun getRecentlyCompleted(userId: String, limit: Int = 10): Flow<List<Quest>>

    @Query("SELECT COUNT(*) FROM quests WHERE userId = :userId AND status = 'ACTIVE'")
    fun getActiveQuestCount(userId: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: Quest): Long

    @Update
    suspend fun updateQuest(quest: Quest)

    @Delete
    suspend fun deleteQuest(quest: Quest)

    @Query("UPDATE quests SET status = :status, updatedAt = :timestamp WHERE id = :questId")
    suspend fun updateQuestStatus(questId: String, status: QuestStatus, timestamp: Long)

    @Query("UPDATE quests SET status = 'COMPLETED', completedAt = :timestamp, actualDuration = :duration WHERE id = :questId")
    suspend fun completeQuest(questId: String, timestamp: Long, duration: Int?)

    @Query("UPDATE quests SET timesDeferred = timesDeferred + 1, status = 'DEFERRED', updatedAt = :timestamp WHERE id = :questId")
    suspend fun deferQuest(questId: String, timestamp: Long)

    @Query("UPDATE quests SET status = 'DEFERRED', updatedAt = :timestamp WHERE id IN (:questIds)")
    suspend fun batchDeferQuests(questIds: List<String>, timestamp: Long)

    @Query("SELECT * FROM quests WHERE userId = :userId AND tags LIKE '%' || :tag || '%' AND status = 'ACTIVE'")
    fun getQuestsByTag(userId: String, tag: String): Flow<List<Quest>>

    @Query("SELECT AVG(actualDuration) FROM quests WHERE userId = :userId AND status = 'COMPLETED' AND actualDuration IS NOT NULL")
    suspend fun getAverageCompletionTime(userId: String): Float?
}
