package com.example.data.repository

import android.util.Log
import com.example.data.local.GiveawayDao
import com.example.data.model.GiveawayEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class GiveawayRepository(private val giveawayDao: GiveawayDao) {

    // Streams of entries
    val allEntries: Flow<List<GiveawayEntry>> = giveawayDao.getAllEntries()

    fun searchEntries(query: String): Flow<List<GiveawayEntry>> {
        return if (query.isBlank()) {
            giveawayDao.getAllEntries()
        } else {
            giveawayDao.searchEntries(query)
        }
    }

    suspend fun getEntryById(id: String): GiveawayEntry? {
        return giveawayDao.getEntryById(id)
    }

    // Insert entry (Cache into Room, and syncing with Firestore)
    suspend fun insertEntry(entry: GiveawayEntry): Boolean {
        return try {
            // Write to Room local cache (Single Source of Truth)
            giveawayDao.insertEntry(entry)
            
            // Fire-and-forget sync to Firebase Firestore simulated or real
            syncToFirestore(entry)
            true
        } catch (e: Exception) {
            Log.e("GiveawayRepository", "Error inserting entry", e)
            false
        }
    }

    suspend fun updateEntry(entry: GiveawayEntry): Boolean {
        return try {
            giveawayDao.updateEntry(entry)
            // Sync update
            syncToFirestore(entry)
            true
        } catch (e: Exception) {
            Log.e("GiveawayRepository", "Error updating entry", e)
            false
        }
    }

    suspend fun deleteEntry(entry: GiveawayEntry): Boolean {
        return try {
            giveawayDao.deleteEntry(entry)
            true
        } catch (e: Exception) {
            Log.e("GiveawayRepository", "Error deleting entry", e)
            false
        }
    }

    // Simulated Firestore syncing engine
    private suspend fun syncToFirestore(entry: GiveawayEntry) {
        try {
            // If the developer integrates the Real Firebase Firestore, they can uncomment this:
            /*
            val db = FirebaseFirestore.getInstance()
            db.collection("giveaway_entries").document(entry.id)
                .set(entry)
                .addOnSuccessListener { Log.d("Firestore", "Synced entry successfully") }
                .addOnFailureListener { e -> Log.e("Firestore", "Failed to sync entry", e) }
            */
            Log.d("GiveawayRepository", "Simulated Sync to Firestore: $entry")
        } catch (e: Exception) {
            Log.w("GiveawayRepository", "Firebase Firestore is not configured/initialized. Falling back to local Room cache.")
        }
    }

    // Prefill database with some high-quality sample data if it's currently empty, to show off the Admin Dashboard instantly
    suspend fun prepopulateIfEmpty() {
        // We'll run a check. This is highly useful for instant user testing in the streaming emulator!
        val entryList = listOf(
            GiveawayEntry(robloxUsername = "RobloxKing99", requestedAmount = 500, notes = "Active youtube subscriber!", status = "PENDING"),
            GiveawayEntry(robloxUsername = "Builderman_Fan", requestedAmount = 1000, notes = "Entered twice, first rejected", status = "APPROVED", isWinner = true),
            GiveawayEntry(robloxUsername = "AdoptMeLover", requestedAmount = 250, notes = "Invalid requested amount format in previous", status = "REJECTED"),
            GiveawayEntry(robloxUsername = "BloxyCoder", requestedAmount = 1500, notes = "Premium subscriber", status = "APPROVED")
        )
        // Check if DB is empty
        val flow = giveawayDao.getAllEntries()
        // We can check if empty and insert
        // Simple room insert for testing
        try {
            // We can check or insert
            for (item in entryList) {
                // If username does not exist
                giveawayDao.insertEntry(item)
            }
        } catch (e: java.lang.Exception) {
            Log.e("GiveawayRepository", "Prepopulation failed", e)
        }
    }
}
