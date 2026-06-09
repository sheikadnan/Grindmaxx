package com.example.data.repository

import com.example.data.database.DailyQuestDao
import com.example.data.database.LeaderboardDao
import com.example.data.database.UserProfileDao
import com.example.data.database.AchievementDao
import com.example.data.database.HabitGroupDao
import com.example.data.database.GroupChallengeDao
import com.example.data.model.DailyQuest
import com.example.data.model.LeaderboardPlayer
import com.example.data.model.UserProfile
import com.example.data.model.Achievement
import com.example.data.model.HabitGroup
import com.example.data.model.GroupChallenge
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class HabitRepository(
    private val dailyQuestDao: DailyQuestDao,
    private val userProfileDao: UserProfileDao,
    private val leaderboardDao: LeaderboardDao,
    private val achievementDao: AchievementDao,
    private val habitGroupDao: HabitGroupDao,
    private val groupChallengeDao: GroupChallengeDao
) {
    // Flow observables for UI
    fun getQuestsForDate(date: String): Flow<List<DailyQuest>> = dailyQuestDao.getQuestsForDate(date)
    fun getProfileFlow(): Flow<UserProfile?> = userProfileDao.getProfileFlow()
    fun getLeaderboardPlayers(): Flow<List<LeaderboardPlayer>> = leaderboardDao.getPlayersFlow()
    fun getAllHistoryQuests(): Flow<List<DailyQuest>> = dailyQuestDao.getAllHistoryQuests()
    fun getAchievementsFlow(): Flow<List<Achievement>> = achievementDao.getAchievementsFlow()
    fun getGroupsFlow(): Flow<List<HabitGroup>> = habitGroupDao.getGroupsFlow()
    fun getChallengesFlow(): Flow<List<GroupChallenge>> = groupChallengeDao.getChallengesFlow()

    // Helper to get today's date string
    fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    // Master Catalog of habit quests
    private val questCatalog = listOf(
        // Physical
        DailyQuest(title = "Morning Stretch", description = "Perform 5 minutes of full-body stretching to wake up your muscles.", category = "Physical", points = 100, dateString = ""),
        DailyQuest(title = "Brisk Walk", description = "Take a quick 10-minute walk outside to get fresh air and active steps.", category = "Physical", points = 100, dateString = ""),
        DailyQuest(title = "Bodyweight Squats", description = "Do 15 bodyweight squats with good form (chest up, knees tracking toes).", category = "Physical", points = 100, dateString = ""),
        DailyQuest(title = "Hydration Squats", description = "Do 10 squats while waiting for your water or tea to boil.", category = "Physical", points = 100, dateString = ""),
        DailyQuest(title = "Core Strength", description = "Hold a plank position for 45 seconds to strengthen your core.", category = "Physical", points = 100, dateString = ""),
        DailyQuest(title = "Stair Climber", description = "Skip the elevator/escalator today and climb at least 3 flights of stairs.", category = "Physical", points = 100, dateString = ""),

        // Mental & Mindfulness
        DailyQuest(title = "Gratitude Journal", description = "Write down 3 things you are genuinely grateful for and why.", category = "Mental", points = 100, dateString = ""),
        DailyQuest(title = "Mindful Breathing", description = "Sit comfortably in silence and focus entirely on your breath for 5 minutes.", category = "Mental", points = 100, dateString = ""),
        DailyQuest(title = "Page Turner", description = "Read at least 5 pages of a physical book or educational article (no social media).", category = "Mental", points = 100, dateString = ""),
        DailyQuest(title = "Sleep Focus Prep", description = "Go completely screen-free for 30 minutes before sleep tonight.", category = "Mental", points = 100, dateString = ""),
        DailyQuest(title = "Reflective Writing", description = "Compose 3 sentences summarizing your central goal for today.", category = "Mental", points = 100, dateString = "") ,

        // Hydration & Health
        DailyQuest(title = "Wake-up Water", description = "Drink a large glass of water within 15 minutes of waking up.", category = "Hydration", points = 100, dateString = ""),
        DailyQuest(title = "Water Tracker", description = "Drink at least 8 glasses (2 liters) of plain water throughout the day.", category = "Hydration", points = 100, dateString = ""),
        DailyQuest(title = "Soda Swap", description = "Replace one sugary drink, soda, or heavy caffeine cup with water or herbal tea.", category = "Hydration", points = 100, dateString = ""),
        DailyQuest(title = "Apple a Day", description = "Eat at least one raw fruit or raw vegetable with your lunch/dinner.", category = "Hydration", points = 100, dateString = ""),

        // Social & Kindness
        DailyQuest(title = "Appreciation Message", description = "Send a text or call a friend/family member just to express appreciation for them.", category = "Social", points = 100, dateString = ""),
        DailyQuest(title = "Active Compliment", description = "Offer a genuine, meaningful compliment to a colleague or server today.", category = "Social", points = 100, dateString = ""),
        DailyQuest(title = "Small Favor", description = "Do a helpful errand or small task for a family member or coworker unprompted.", category = "Social", points = 100, dateString = ""),
        DailyQuest(title = "Warm Greeter", description = "Smile and greet at least 3 people today with high, positive energy.", category = "Social", points = 100, dateString = ""),

        // Cleanliness & Organization
        DailyQuest(title = "Make Your Bed", description = "Make your bed beautifully immediately after getting up.", category = "Cleanliness", points = 100, dateString = ""),
        DailyQuest(title = "Workspace Clear", description = "Spend 5 minutes decluttering and disinfecting your desk or working surface.", category = "Cleanliness", points = 100, dateString = ""),
        DailyQuest(title = "Instant Dish Clean", description = "Wash all your eating utensils and plates immediately after eating this meal.", category = "Cleanliness", points = 100, dateString = ""),
        DailyQuest(title = "Digital Housecleaning", description = "Organize 10 computer desktop files or unsubscribe from 3 unwanted newsletters.", category = "Cleanliness", points = 100, dateString = "")
    )

    // Ensure state is fully initialized (User Profile + Leaderboard Players)
    suspend fun initializeDatabase() {
        val today = getTodayDateString()

        // 1. Initialize User Profile
        var user = userProfileDao.getProfileDirect()
        if (user == null) {
            user = UserProfile(
                username = "Habit Hero",
                totalScore = 0,
                streakCount = 0,
                lastCompletedDate = null,
                avatarIndex = 1,
                joinedDate = today
            )
            userProfileDao.insertProfile(user)
        }

        // 2. Initialize Leaderboard
        val count = leaderboardDao.getPlayersDirect().size
        if (count == 0) {
            val players = mutableListOf(
                LeaderboardPlayer("me", user.username, user.totalScore, user.avatarIndex, isMe = true, rank = 13),
                LeaderboardPlayer("p1", "Amina_Active", 2150, 2, isMe = false, rank = 1),
                LeaderboardPlayer("p2", "ZenScribe", 1950, 3, isMe = false, rank = 2),
                LeaderboardPlayer("p3", "WaterWarrior", 1600, 4, isMe = false, rank = 3),
                LeaderboardPlayer("p4", "Yuki_Runs", 1450, 5, isMe = false, rank = 4),
                LeaderboardPlayer("p5", "SipStretch", 1200, 6, isMe = false, rank = 5),
                LeaderboardPlayer("p6", "GratitudeGal", 950, 7, isMe = false, rank = 6),
                LeaderboardPlayer("p7", "FitFocus", 750, 8, isMe = false, rank = 7),
                LeaderboardPlayer("p8", "MindfulMatt", 600, 2, isMe = false, rank = 8),
                LeaderboardPlayer("p9", "DeskShine", 450, 3, isMe = false, rank = 9),
                LeaderboardPlayer("p10", "EcoSlick", 300, 4, isMe = false, rank = 10),
                LeaderboardPlayer("p11", "BookDevourer", 200, 5, isMe = false, rank = 11),
                LeaderboardPlayer("p12", "HabitBeginner", 100, 6, isMe = false, rank = 12)
            )
            leaderboardDao.insertPlayers(players)
            recalculateLeaderboardRanks()
        } else {
            // Sync user profile name and points with "me" on leaderboard
            val mePlayer = leaderboardDao.getPlayersDirect().find { it.isMe }
            if (mePlayer != null && (mePlayer.score != user.totalScore || mePlayer.username != user.username || mePlayer.avatarIndex != user.avatarIndex)) {
                leaderboardDao.updatePlayer(mePlayer.copy(
                    username = user.username,
                    score = user.totalScore,
                    avatarIndex = user.avatarIndex
                ))
                recalculateLeaderboardRanks()
            }
        }

        // 3. Generate quests for today if missing
        ensureQuestsForToday(today)

        // 4. Initialize achievements if empty
        val achievementsCount = achievementDao.getAllAchievementsDirect().size
        if (achievementsCount == 0) {
            val presets = listOf(
                Achievement("first_quest", "First Step", "Complete your first ever daily quest", target = 1, category = "General"),
                Achievement("streak_3", "Habit Builder", "Maintain a 3-day quest streak", target = 3, category = "Streak"),
                Achievement("streak_7", "Unstoppable", "Maintain a 7-day solid quest streak", target = 7, category = "Streak"),
                Achievement("cat_Physical", "Body Sculptor", "Complete 5 Physical quests", target = 5, category = "Physical"),
                Achievement("cat_Mental", "Mind Over Matter", "Complete 5 Mental/Mindfulness quests", target = 5, category = "Mental"),
                Achievement("cat_Hydration", "Hydration Elite", "Complete 5 Hydration health quests", target = 5, category = "Hydration"),
                Achievement("cat_Social", "Kindness Master", "Complete 5 Social & Kindness quests", target = 5, category = "Social"),
                Achievement("cat_Cleanliness", "Sparkling Space", "Complete 5 Organization/Cleanliness quests", target = 5, category = "Cleanliness"),
                Achievement("pts_1000", "Points Tycoon", "Reach 1,000 global experience points", target = 1000, category = "General")
            )
            achievementDao.insertAchievements(presets)
        }
        
        // 5. Initialize groups if empty
        val groupsCount = habitGroupDao.getGroupsDirect().size
        if (groupsCount == 0) {
            val presets = listOf(
                HabitGroup(name = "Body Builders", description = "For those devoted to daily stretching, squats, and basic physical exercises.", category = "Body & Physical", memberCount = 142, isJoined = true, lastCompletionRate = 84, isPreset = true),
                HabitGroup(name = "Mindful Masters", description = "Discuss daily gratitudes, reflective writing tips, and mindfulness breathwork.", category = "Mental Wellness", memberCount = 98, isJoined = false, lastCompletionRate = 72, isPreset = true),
                HabitGroup(name = "H2O Warriors", description = "Drink that water! Keep track of clean hydration goals, replacing unhealthy choices.", category = "Hydration", memberCount = 215, isJoined = false, lastCompletionRate = 91, isPreset = true),
                HabitGroup(name = "Empathetic Hearts", description = "Acts of kindness, appreciations, active compliments. Build a warm world together.", category = "Kindness & Social", memberCount = 45, isJoined = false, lastCompletionRate = 60, isPreset = true),
                HabitGroup(name = "Clean Desks, Shiny Lives", description = "Workplace organizing, sorting, physical cleanliness. Bring focus to your surrounding universe.", category = "Clean Workspace", memberCount = 76, isJoined = true, lastCompletionRate = 78, isPreset = true)
            )
            habitGroupDao.insertGroups(presets)
        }

        // 6. Initialize group challenges if empty
        val challengesCount = groupChallengeDao.getChallengesDirect().size
        if (challengesCount == 0) {
            val allGroups = habitGroupDao.getGroupsDirect()
            val challenges = mutableListOf<GroupChallenge>()
            allGroups.forEach { group ->
                when (group.name) {
                    "Body Builders" -> {
                        challenges.add(GroupChallenge(groupId = group.id, title = "Fit Sprint 5K", description = "Complete at least 3 Physical daily quests this week to compete with the squad.", pointsReward = 200, durationDays = 5, participantCount = 12, completionTarget = 3, userProgress = 0, peerProgressMax = 3, isAccepted = true))
                    }
                    "Mindful Masters" -> {
                        challenges.add(GroupChallenge(groupId = group.id, title = "Gratitude Loop", description = "Write 5 Gratitude Journals / reflective summaries. Stand out in wellness.", pointsReward = 250, durationDays = 7, participantCount = 8, completionTarget = 5, userProgress = 0, peerProgressMax = 5, isAccepted = false))
                    }
                    "H2O Warriors" -> {
                        challenges.add(GroupChallenge(groupId = group.id, title = "Sip of Honor", description = "Complete 3 Hydration quests to maintain pristine internal energy.", pointsReward = 150, durationDays = 4, participantCount = 37, completionTarget = 3, userProgress = 0, peerProgressMax = 3, isAccepted = false))
                    }
                    "Empathetic Hearts" -> {
                        challenges.add(GroupChallenge(groupId = group.id, title = "Kindness Surge", description = "Spread the love by completing 3 Social daily tasks with friends.", pointsReward = 300, durationDays = 7, participantCount = 14, completionTarget = 3, userProgress = 0, peerProgressMax = 2, isAccepted = false))
                    }
                    "Clean Desks, Shiny Lives" -> {
                        challenges.add(GroupChallenge(groupId = group.id, title = "The Spotless Desk", description = "Complete 3 Workspace / cleanliness habits in a row.", pointsReward = 180, durationDays = 5, participantCount = 9, completionTarget = 3, userProgress = 0, peerProgressMax = 3, isAccepted = true))
                    }
                }
            }
            if (challenges.isNotEmpty()) {
                groupChallengeDao.insertChallenges(challenges)
            }
        }
    }

    // Generate daily quests for today
    suspend fun ensureQuestsForToday(dateString: String): List<DailyQuest> {
        val existing = dailyQuestDao.getQuestsDirectForDate(dateString)
        if (existing.isNotEmpty()) {
            return existing
        }

        // Generate 3 unique tasks from balanced categories
        // Group catalog by category
        val categories = questCatalog.groupBy { it.category }
        val selectedQuests = mutableListOf<DailyQuest>()

        // Pick 3 random distinct categories
        val availableCategories = categories.keys.shuffled()
        for (i in 0 until minOf(3, availableCategories.size)) {
            val cat = availableCategories[i]
            val questListInCat = categories[cat] ?: emptyList()
            if (questListInCat.isNotEmpty()) {
                val base = questListInCat.random()
                selectedQuests.add(base.copy(dateString = dateString))
            }
        }

        // If for any reason we couldn't get 3, pad with random ones
        while (selectedQuests.size < 3) {
            val base = questCatalog.random()
            if (selectedQuests.none { it.title == base.title }) {
                selectedQuests.add(base.copy(dateString = dateString))
            }
        }

        dailyQuestDao.insertQuests(selectedQuests)
        return selectedQuests
    }

    // Complete/Uncomplete a quest
    suspend fun toggleQuestCompletion(questId: Int, isCompleted: Boolean) {
        val today = getTodayDateString()
        val existing = dailyQuestDao.getQuestsDirectForDate(today).find { it.id == questId } ?: return

        // Create updated quest
        val updatedQuest = existing.copy(
            isCompleted = isCompleted,
            completedAt = if (isCompleted) System.currentTimeMillis() else null
        )
        dailyQuestDao.updateQuest(updatedQuest)

        // Update user profile points & streak
        val profile = userProfileDao.getProfileDirect() ?: return
        var newScore = profile.totalScore
        var newStreak = profile.streakCount
        var newLastCompleted = profile.lastCompletedDate

        val pointsDelta = if (isCompleted) existing.points else -existing.points
        newScore = maxOf(0, newScore + pointsDelta)

        if (isCompleted) {
            // Update streak
            // Yesterday format checker
            val yesterdayString = getYesterdayDateString()

            if (newLastCompleted == null) {
                // First ever completion
                newStreak = 1
                newLastCompleted = today
            } else if (newLastCompleted == yesterdayString) {
                // Streak continued
                newStreak += 1
                newLastCompleted = today
            } else if (newLastCompleted == today) {
                // Already did a task today, streak is maintained, do not increment further for subsequent tasks
            } else {
                // Streak broken (not today or yesterday)
                newStreak = 1
                newLastCompleted = today
            }
        } else {
            // If the user unchecks the only task completed today, we don't strictly break their streak
            // but if they have completed 0 tasks on today, we can preserve streak until midnight or just let it stay.
            // Let's keep streak lenient: do not decrement streak on unchecking, to avoid frustrating the user.
        }

        // Score based level calculation: e.g. 1 level per 400 score
        val newLevel = maxOf(1, (newScore / 400) + 1)

        val updatedProfile = profile.copy(
            totalScore = newScore,
            streakCount = newStreak,
            lastCompletedDate = newLastCompleted,
            level = newLevel
        )
        userProfileDao.insertProfile(updatedProfile)

        // Sync with Leaderboard Player entry
        val mePlayer = leaderboardDao.getPlayersDirect().find { it.isMe }
        if (mePlayer != null) {
            leaderboardDao.updatePlayer(mePlayer.copy(
                score = newScore
            ))
        }

        // Simulate active opponent progression!
        // When the user does something, other players have a small chance to get some active points
        // simulating a live ranking database.
        if (isCompleted) {
            simulateOpponentProgression()
        }

        // Recalculate rankings
        recalculateLeaderboardRanks()

        // Sync achievements and active group challenges progress
        updateStatsAndMilestones(newScore, newStreak)
    }

    // Update achievements/badges and community challenge progress
    private suspend fun updateStatsAndMilestones(newScore: Int, streakCount: Int) {
        val completedQuestsList = dailyQuestDao.getCompletedQuestsDirect()
        val totalCompletedCount = completedQuestsList.size
        
        // Count completions by category
        val countByCat = completedQuestsList.groupBy { it.category }.mapValues { it.value.size }

        // Fetch and update achievements
        val achievements = achievementDao.getAllAchievementsDirect()
        val updatedAchievements = achievements.map { achievement ->
            var currentProgress = achievement.progress
            var isUnlocked = achievement.isUnlocked
            var unlockDate = achievement.unlockDate

            when (achievement.id) {
                "first_quest" -> {
                    currentProgress = if (totalCompletedCount >= 1) 1 else 0
                }
                "streak_3" -> {
                    currentProgress = maxOf(achievement.progress, streakCount)
                }
                "streak_7" -> {
                    currentProgress = maxOf(achievement.progress, streakCount)
                }
                "cat_Physical" -> {
                    currentProgress = countByCat["Physical"] ?: 0
                }
                "cat_Mental" -> {
                    currentProgress = countByCat["Mental"] ?: 0
                }
                "cat_Hydration" -> {
                    currentProgress = countByCat["Hydration"] ?: 0
                }
                "cat_Social" -> {
                    currentProgress = countByCat["Social"] ?: 0
                }
                "cat_Cleanliness" -> {
                    currentProgress = countByCat["Cleanliness"] ?: 0
                }
                "pts_1000" -> {
                    currentProgress = newScore
                }
            }

            // Bound progress to target
            currentProgress = minOf(currentProgress, achievement.target)

            if (currentProgress >= achievement.target && !isUnlocked) {
                isUnlocked = true
                unlockDate = getTodayDateString()
            }

            achievement.copy(
                progress = currentProgress,
                isUnlocked = isUnlocked,
                unlockDate = unlockDate
            )
        }
        achievementDao.insertAchievements(updatedAchievements)

        // Update active group challenges progress
        val challenges = groupChallengeDao.getChallengesDirect()
        val updatedChallenges = challenges.map { challenge ->
            if (challenge.isAccepted && !challenge.isCompleted) {
                val associatedGroup = habitGroupDao.getGroupByIdDirect(challenge.groupId)
                if (associatedGroup != null) {
                    val catMatches = when (associatedGroup.category) {
                        "Body & Physical" -> countByCat["Physical"] ?: 0
                        "Mental Wellness" -> countByCat["Mental"] ?: 0
                        "Hydration" -> countByCat["Hydration"] ?: 0
                        "Kindness & Social" -> countByCat["Social"] ?: 0
                        "Clean Workspace" -> countByCat["Cleanliness"] ?: 0
                        else -> totalCompletedCount
                    }
                    val progressCount = minOf(catMatches, challenge.completionTarget)
                    val completedNow = progressCount >= challenge.completionTarget
                    
                    challenge.copy(
                        userProgress = progressCount,
                        isCompleted = completedNow
                    )
                } else {
                    challenge
                }
            } else {
                challenge
            }
        }
        groupChallengeDao.insertChallenges(updatedChallenges)
    }

    // Join or leave a companion group
    suspend fun joinGroup(groupId: Int) {
        val group = habitGroupDao.getGroupByIdDirect(groupId) ?: return
        val willJoin = !group.isJoined
        val updatedGroup = group.copy(
            isJoined = willJoin,
            memberCount = if (willJoin) group.memberCount + 1 else maxOf(0, group.memberCount - 1)
        )
        habitGroupDao.updateGroup(updatedGroup)
        
        // When joining a group, auto-accept its active challenges.
        // When leaving, we auto-decline/unaccept them.
        val challenges = groupChallengeDao.getChallengesDirect()
        challenges.filter { it.groupId == groupId }.forEach { challenge ->
            groupChallengeDao.updateChallenge(challenge.copy(isAccepted = willJoin))
        }
    }

    // Create a new customized user group
    suspend fun createGroup(name: String, description: String, category: String) {
        val newGroup = HabitGroup(
            name = name,
            description = description,
            category = category,
            memberCount = 1,
            isJoined = true,
            lastCompletionRate = Random.nextInt(40, 95),
            isPreset = false
        )
        habitGroupDao.insertGroup(newGroup)
        
        // Dynamically insert a group challenge for this brand new custom group!
        val allGroups = habitGroupDao.getGroupsDirect()
        val created = allGroups.find { it.name == name && !it.isPreset }
        if (created != null) {
            val challenge = GroupChallenge(
                groupId = created.id,
                title = "$category Launch Challenge",
                description = "Celebrate joining of your brand new habit cohort! Done 3 simple daily tasks in $category.",
                pointsReward = 200,
                durationDays = 7,
                participantCount = 1,
                completionTarget = 3,
                userProgress = 0,
                peerProgressMax = 1,
                isAccepted = true,
                isCompleted = false
            )
            groupChallengeDao.insertChallenge(challenge)
        }
    }

    // Accept or decline a specific group challenge
    suspend fun toggleChallengeAcceptance(challengeId: Int) {
        val challenges = groupChallengeDao.getChallengesDirect()
        val chal = challenges.find { it.id == challengeId } ?: return
        groupChallengeDao.updateChallenge(chal.copy(isAccepted = !chal.isAccepted))
    }

    // Simulate other player progress to keep the competition dynamic
    private suspend fun simulateOpponentProgression() {
        val players = leaderboardDao.getPlayersDirect().map { player ->
            if (player.isMe) {
                player
            } else {
                // 30% chance each player finishes a task, gaining 50-100 points
                if (Random.nextDouble() < 0.35) {
                    val progressPoints = (listOf(50, 100).random())
                    player.copy(score = player.score + progressPoints)
                } else {
                    player
                }
            }
        }
        leaderboardDao.updatePlayers(players)
    }

    // Sort players by score and write ranks
    private suspend fun recalculateLeaderboardRanks() {
        val raw = leaderboardDao.getPlayersDirect()
        // Sort descending by score
        val sorted = raw.sortedByDescending { it.score }
        val updated = sorted.mapIndexed { index, player ->
            player.copy(rank = index + 1)
        }
        leaderboardDao.updatePlayers(updated)
    }

    // Helper to gain yesterday's date string
    private fun getYesterdayDateString(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DATE, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
    }

    // Edit user name or avatar
    suspend fun updateProfileDetails(newName: String, avatarIndex: Int) {
        val profile = userProfileDao.getProfileDirect() ?: return
        val updated = profile.copy(username = newName, avatarIndex = avatarIndex)
        userProfileDao.insertProfile(updated)

        // Clear and sync with "me"
        val mePlayer = leaderboardDao.getPlayersDirect().find { it.isMe }
        if (mePlayer != null) {
            leaderboardDao.updatePlayer(mePlayer.copy(
                username = newName,
                avatarIndex = avatarIndex
            ))
            recalculateLeaderboardRanks()
        }
    }
}
