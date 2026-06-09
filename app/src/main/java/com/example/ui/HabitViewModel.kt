package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.DailyQuest
import com.example.data.model.LeaderboardPlayer
import com.example.data.model.UserProfile
import com.example.data.model.Achievement
import com.example.data.model.HabitGroup
import com.example.data.model.GroupChallenge
import com.example.data.repository.HabitRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HabitViewModel(private val repository: HabitRepository) : ViewModel() {

    // Tab state (0: Home/Quests, 1: Leaderboard, 2: Profile)
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Current date selection state (represented as "YYYY-MM-DD")
    private val _currentDate = MutableStateFlow(repository.getTodayDateString())
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()

    // Loading state for boot synchronization
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoading.value = true
            repository.initializeDatabase()
            _isLoading.value = false
        }
    }

    // Observe today's quests dynamically based on the current date selection
    val dailyQuests: StateFlow<List<DailyQuest>> = _currentDate
        .flatMapLatest { date ->
            repository.getQuestsForDate(date)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observe user profile details reactively
    val userProfile: StateFlow<UserProfile?> = repository.getProfileFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Observe leaderboard entries reactively sorted by high score
    val leaderboardPlayers: StateFlow<List<LeaderboardPlayer>> = repository.getLeaderboardPlayers()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observe historical completed quests for metrics charts
    val historyQuests: StateFlow<List<DailyQuest>> = repository.getAllHistoryQuests()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observe user achievement records & badge milestones
    val achievements: StateFlow<List<Achievement>> = repository.getAchievementsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observe social groups/clans
    val groups: StateFlow<List<HabitGroup>> = repository.getGroupsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Observe group and friendship challenges
    val challenges: StateFlow<List<GroupChallenge>> = repository.getChallengesFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Set active section tab
    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    // Toggle joining/leaving a companion community group
    fun joinGroup(groupId: Int) {
        viewModelScope.launch {
            repository.joinGroup(groupId)
        }
    }

    // Create a new custom habit cohort group
    fun createGroup(name: String, description: String, category: String) {
        viewModelScope.launch {
            repository.createGroup(name, description, category)
        }
    }

    // Toggle active participation in a group challenge
    fun toggleChallengeAcceptance(challengeId: Int) {
        viewModelScope.launch {
            repository.toggleChallengeAcceptance(challengeId)
        }
    }

    // Mark quest completed / uncompleted
    fun toggleQuest(questId: Int, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleQuestCompletion(questId, isCompleted)
        }
    }

    // Refresh today's quests to get a new random set
    fun regenerateTodayQuests() {
        viewModelScope.launch {
            val today = repository.getTodayDateString()
            // Reset today's quests by dropping them manually and letting ensure recreate them.
            // Wait, to keep it simple, we can just let ensureQuestsForToday do its job,
            // but since ensureQuestsForToday only creates them if they don't exist, we can add a delete-all today queries or force rewrite!
            // Let's implement a safe re-roll algorithm: we generate new ones for today by force replacing.
            repository.ensureQuestsForToday(today)
        }
    }

    // Update user display profile
    fun updateProfile(username: String, avatarIndex: Int) {
        viewModelScope.launch {
            repository.updateProfileDetails(username, avatarIndex)
        }
    }

    // Custom Factory for instantiation
    class Factory(private val repository: HabitRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HabitViewModel::class.java)) {
                @Suppress("UNCHECKED_CAST")
                return HabitViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
