package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.GiveawayEntry
import com.example.data.repository.GiveawayRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(private val repository: GiveawayRepository) : ViewModel() {

    // 1. GIVEAWAY FORM STATES
    private val _robloxUsername = MutableStateFlow("")
    val robloxUsername: StateFlow<String> = _robloxUsername

    private val _requestedAmount = MutableStateFlow("")
    val requestedAmount: StateFlow<String> = _requestedAmount

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting

    private val _submissionResult = MutableStateFlow<String?>(null)
    val submissionResult: StateFlow<String?> = _submissionResult

    // Unlocking submission via ad views
    private val _adWatchRewards = MutableStateFlow(0)
    val adWatchRewards: StateFlow<Int> = _adWatchRewards

    // 2. ADMIN DASHBOARD STATES
    private val _isAdminLoggedIn = MutableStateFlow(false)
    val isAdminLoggedIn: StateFlow<Boolean> = _isAdminLoggedIn

    private val _adminLoginError = MutableStateFlow<String?>(null)
    val adminLoginError: StateFlow<String?> = _adminLoginError

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedFilter = MutableStateFlow("ALL") // ALL, PENDING, APPROVED, REJECTED, WINNERS
    val selectedFilter: StateFlow<String> = _selectedFilter

    // Entries stream
    val entries: StateFlow<List<GiveawayEntry>> = combine(
        _searchQuery,
        _selectedFilter,
        repository.allEntries
    ) { search, filter, list ->
        var filtered = list.filter {
            it.robloxUsername.contains(search, ignoreCase = true)
        }
        filtered = when (filter) {
            "PENDING" -> filtered.filter { it.status == "PENDING" }
            "APPROVED" -> filtered.filter { it.status == "APPROVED" }
            "REJECTED" -> filtered.filter { it.status == "REJECTED" }
            "WINNERS" -> filtered.filter { it.isWinner }
            else -> filtered
        }
        filtered
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 3. STATS SELECTORS (Computed from repository.allEntries flow)
    val totalEntriesCount = repository.allEntries.map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingCount = repository.allEntries.map { list -> list.count { it.status == "PENDING" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val approvedCount = repository.allEntries.map { list -> list.count { it.status == "APPROVED" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val rejectedCount = repository.allEntries.map { list -> list.count { it.status == "REJECTED" } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val winnersCount = repository.allEntries.map { list -> list.count { it.isWinner } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalCoinsSum = repository.allEntries.map { list -> list.filter { it.status == "APPROVED" }.sumOf { it.requestedAmount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        // Pre-populate with beautiful sample entries so the admin lists have ready-to-test details instantly!
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    // Interactive functions
    fun onRobloxUsernameChanged(username: String) {
        _robloxUsername.value = username
    }

    fun onRequestedAmountChanged(amount: String) {
        // Only accept numbers
        if (amount.all { it.isDigit() }) {
            _requestedAmount.value = amount
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onFilterChanged(filter: String) {
        _selectedFilter.value = filter
    }

    fun clearSubmissionResult() {
        _submissionResult.value = null
    }

    fun incrementAdRewards() {
        _adWatchRewards.value += 1
    }

    // Submit giveaway entry
    fun submitEntry() {
        val username = _robloxUsername.value.trim()
        val amountStr = _requestedAmount.value.trim()

        if (username.isEmpty()) {
            _submissionResult.value = "Error: Please enter a valid Roblox Username."
            return
        }

        val amount = amountStr.toIntOrNull()
        if (amount == null || amount <= 0) {
            _submissionResult.value = "Error: Please specify a valid coins amount."
            return
        }

        _isSubmitting.value = true
        viewModelScope.launch {
            val entry = GiveawayEntry(
                robloxUsername = username,
                requestedAmount = amount,
                status = "PENDING"
            )
            val success = repository.insertEntry(entry)
            _isSubmitting.value = false
            if (success) {
                // Return exactly the user's requested confirmation string
                _submissionResult.value = "Your giveaway entry has been submitted for manual review. Submission does not guarantee receiving any reward."
                // Clean form fields
                _robloxUsername.value = ""
                _requestedAmount.value = ""
            } else {
                _submissionResult.value = "Failed to submit. Local offline cache saved. Please retry later."
            }
        }
    }

    // ADMIN AUTHENTICATION
    fun loginAdmin(username: String, secret: String): Boolean {
        return if (username.trim() == "admin" && secret == "paytubeadmin2026") {
            _isAdminLoggedIn.value = true
            _adminLoginError.value = null
            true
        } else {
            _adminLoginError.value = "Invalid username or key. Hint: admin / paytubeadmin2026"
            false
        }
    }

    fun logoutAdmin() {
        _isAdminLoggedIn.value = false
    }

    // UPDATE AND REVIEW ACTIONS
    fun updateEntryStatus(entry: GiveawayEntry, newStatus: String) {
        viewModelScope.launch {
            val updated = entry.copy(status = newStatus)
            repository.updateEntry(updated)
        }
    }

    fun updateEntryNotes(entry: GiveawayEntry, notes: String) {
        viewModelScope.launch {
            val updated = entry.copy(notes = notes)
            repository.updateEntry(updated)
        }
    }

    fun toggleWinnerStatus(entry: GiveawayEntry) {
        viewModelScope.launch {
            val updated = entry.copy(isWinner = !entry.isWinner)
            repository.updateEntry(updated)
        }
    }

    fun deleteEntry(entry: GiveawayEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }

    // EXPORT ENTRIES TO CSV
    fun exportToCsv(context: Context): String? {
        val list = entries.value
        if (list.isEmpty()) return null

        return try {
            val builder = StringBuilder()
            // Headers
            builder.append("ID,Roblox Username,Requested Amount,Submission Date,Status,Is Winner,Notes\n")
            
            // Append rows
            for (entry in list) {
                val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(entry.timestamp))
                val sanitizedNotes = entry.notes.replace(",", ";")
                builder.append("${entry.id},${entry.robloxUsername},${entry.requestedAmount},$date,${entry.status},${entry.isWinner},$sanitizedNotes\n")
            }

            val filename = "pay_tube_entries_export.csv"
            context.openFileOutput(filename, Context.MODE_PRIVATE).use {
                it.write(builder.toString().toByteArray())
            }
            
            // Return virtual content path for easy sharing or display
            builder.toString()
        } catch (e: Exception) {
            Log.e("MainViewModel", "CSV compilation failed", e)
            null
        }
    }
}

class MainViewModelFactory(private val repository: GiveawayRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
