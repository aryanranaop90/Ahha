package com.example.data.local

import androidx.room.*
import com.example.data.model.GiveawayEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface GiveawayDao {
    @Query("SELECT * FROM giveaway_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<GiveawayEntry>>

    @Query("SELECT * FROM giveaway_entries WHERE id = :id")
    suspend fun getEntryById(id: String): GiveawayEntry?

    @Query("SELECT * FROM giveaway_entries WHERE robloxUsername LIKE '%' || :searchQuery || '%' ORDER BY timestamp DESC")
    fun searchEntries(searchQuery: String): Flow<List<GiveawayEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: GiveawayEntry)

    @Update
    suspend fun updateEntry(entry: GiveawayEntry)

    @Delete
    suspend fun deleteEntry(entry: GiveawayEntry)

    @Query("DELETE FROM giveaway_entries")
    suspend fun deleteAllEntries()
}
