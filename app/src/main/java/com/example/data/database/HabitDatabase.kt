package com.example.data.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.DailyQuest
import com.example.data.model.LeaderboardPlayer
import com.example.data.model.UserProfile
import com.example.data.model.Achievement
import com.example.data.model.HabitGroup
import com.example.data.model.GroupChallenge
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyQuestDao {
    @Query("SELECT * FROM daily_quests WHERE dateString = :date ORDER BY id ASC")
    fun getQuestsForDate(date: String): Flow<List<DailyQuest>>

    @Query("SELECT * FROM daily_quests WHERE dateString = :date ORDER BY id ASC")
    suspend fun getQuestsDirectForDate(date: String): List<DailyQuest>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuests(quests: List<DailyQuest>)

    @Update
    suspend fun updateQuest(quest: DailyQuest)

    @Query("SELECT COUNT(*) FROM daily_quests WHERE dateString = :date AND isCompleted = 1")
    suspend fun getCompletedCountForDate(date: String): Int

    @Query("SELECT * FROM daily_quests WHERE isCompleted = 1")
    suspend fun getCompletedQuestsDirect(): List<DailyQuest>

    @Query("SELECT * FROM daily_quests ORDER BY dateString DESC, id ASC")
    fun getAllHistoryQuests(): Flow<List<DailyQuest>>
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    fun getProfileFlow(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profiles WHERE id = 1 LIMIT 1")
    suspend fun getProfileDirect(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: UserProfile)
}

@Dao
interface LeaderboardDao {
    @Query("SELECT * FROM leaderboard_players ORDER BY score DESC")
    fun getPlayersFlow(): Flow<List<LeaderboardPlayer>>

    @Query("SELECT * FROM leaderboard_players ORDER BY score DESC")
    suspend fun getPlayersDirect(): List<LeaderboardPlayer>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<LeaderboardPlayer>)

    @Update
    suspend fun updatePlayer(player: LeaderboardPlayer)

    @Update
    suspend fun updatePlayers(players: List<LeaderboardPlayer>)
    
    @Query("DELETE FROM leaderboard_players")
    suspend fun clearLeaderboard()
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY isUnlocked DESC, id ASC")
    fun getAchievementsFlow(): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements")
    suspend fun getAllAchievementsDirect(): List<Achievement>

    @Query("SELECT * FROM achievements WHERE id = :id LIMIT 1")
    suspend fun getAchievementDirect(id: String): Achievement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<Achievement>)

    @Update
    suspend fun updateAchievement(achievement: Achievement)
}

@Dao
interface HabitGroupDao {
    @Query("SELECT * FROM habit_groups ORDER BY isJoined DESC, id ASC")
    fun getGroupsFlow(): Flow<List<HabitGroup>>

    @Query("SELECT * FROM habit_groups ORDER BY id ASC")
    suspend fun getGroupsDirect(): List<HabitGroup>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroup(group: HabitGroup)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<HabitGroup>)

    @Update
    suspend fun updateGroup(group: HabitGroup)
    
    @Query("SELECT * FROM habit_groups WHERE id = :id LIMIT 1")
    suspend fun getGroupByIdDirect(id: Int): HabitGroup?
}

@Dao
interface GroupChallengeDao {
    @Query("SELECT * FROM group_challenges ORDER BY isCompleted ASC, id ASC")
    fun getChallengesFlow(): Flow<List<GroupChallenge>>

    @Query("SELECT * FROM group_challenges WHERE groupId = :groupId ORDER BY id ASC")
    fun getChallengesForGroupFlow(groupId: Int): Flow<List<GroupChallenge>>

    @Query("SELECT * FROM group_challenges")
    suspend fun getChallengesDirect(): List<GroupChallenge>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenge(challenge: GroupChallenge)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChallenges(challenges: List<GroupChallenge>)

    @Update
    suspend fun updateChallenge(challenge: GroupChallenge)
}

@Database(
    entities = [
        DailyQuest::class, 
        UserProfile::class, 
        LeaderboardPlayer::class,
        Achievement::class,
        HabitGroup::class,
        GroupChallenge::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dailyQuestDao(): DailyQuestDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun leaderboardDao(): LeaderboardDao
    abstract fun achievementDao(): AchievementDao
    abstract fun habitGroupDao(): HabitGroupDao
    abstract fun groupChallengeDao(): GroupChallengeDao
}
