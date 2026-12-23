package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyIntentionDao {
    @Query("SELECT * FROM daily_intentions WHERE dateKey = :dateKey LIMIT 1")
    fun observeIntentionForDate(dateKey: String): Flow<DailyIntentionEntity?>

    @Query("SELECT * FROM daily_intentions WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getIntentionForDate(dateKey: String): DailyIntentionEntity?

    @Query("SELECT * FROM daily_intentions ORDER BY dateKey DESC LIMIT 30")
    fun observeRecentIntentions(): Flow<List<DailyIntentionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(intention: DailyIntentionEntity)
}

@Dao
interface GratitudeDao {
    @Query("SELECT * FROM gratitude_entries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<GratitudeEntryEntity>>

    @Query("SELECT COUNT(*) FROM gratitude_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: GratitudeEntryEntity): Long

    @Delete
    suspend fun delete(entry: GratitudeEntryEntity)
}

@Dao
interface AffirmationDao {
    @Query("SELECT * FROM affirmations ORDER BY isFavorite DESC, createdAt DESC")
    fun observeAll(): Flow<List<AffirmationEntity>>

    @Query("SELECT COUNT(*) FROM affirmations")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(affirmation: AffirmationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(affirmations: List<AffirmationEntity>)

    @Update
    suspend fun update(affirmation: AffirmationEntity)

    @Delete
    suspend fun delete(affirmation: AffirmationEntity)
}

@Dao
interface ManifestationDao {
    @Query("SELECT * FROM manifestation_exercises ORDER BY id ASC")
    fun observeAll(): Flow<List<ManifestationEntity>>

    @Query("SELECT COUNT(*) FROM manifestation_exercises")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ManifestationEntity>)

    @Update
    suspend fun update(item: ManifestationEntity)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY isCompleted ASC, createdAt DESC")
    fun observeAll(): Flow<List<GoalEntity>>

    @Query("SELECT COUNT(*) FROM goals")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: GoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<GoalEntity>)

    @Update
    suspend fun update(goal: GoalEntity)

    @Delete
    suspend fun delete(goal: GoalEntity)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<JournalEntryEntity>>

    @Query("SELECT COUNT(*) FROM journal_entries")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: JournalEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<JournalEntryEntity>)

    @Update
    suspend fun update(entry: JournalEntryEntity)

    @Delete
    suspend fun delete(entry: JournalEntryEntity)
}
