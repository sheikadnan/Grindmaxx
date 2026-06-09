package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_quests")
data class DailyQuest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // e.g., "Physical", "Mental", "Hydration", "Social", "Cleanliness"
    val points: Int,
    val dateString: String, // "YYYY-MM-DD"
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

@Entity(tableName = "user_profiles")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single local user profile
    val username: String = "Habit Explorer",
    val totalScore: Int = 0,
    val streakCount: Int = 0,
    val lastCompletedDate: String? = null, // "YYYY-MM-DD"
    val avatarIndex: Int = 0,
    val level: Int = 1,
    val joinedDate: String // "YYYY-MM-DD"
)

@Entity(tableName = "leaderboard_players")
data class LeaderboardPlayer(
    @PrimaryKey val playerId: String, // Unique player key (like "player_1" or "me")
    val username: String,
    val score: Int,
    val avatarIndex: Int,
    val isMe: Boolean = false,
    val rank: Int = 0
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey val id: String, // e.g. "streak_7", "first_quest", "cat_Physical", "cat_Mental" etc.
    val title: String,
    val description: String,
    val isUnlocked: Boolean = false,
    val progress: Int = 0,
    val target: Int = 1,
    val unlockDate: String? = null,
    val category: String = "" // e.g., "Physical", "Mental", "Social", "Hydration", "Cleanliness", or "Streak"
)

@Entity(tableName = "habit_groups")
data class HabitGroup(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val category: String, // e.g., "Body & Physical", "Mental Wellness", "Hydration", "Kindness & Social", "Clean Workspace"
    val memberCount: Int = 1,
    val isJoined: Boolean = false,
    val lastCompletionRate: Int = 0, // e.g. 75%
    val isPreset: Boolean = false
)

@Entity(tableName = "group_challenges")
data class GroupChallenge(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val groupId: Int,
    val title: String,
    val description: String,
    val pointsReward: Int = 200,
    val durationDays: Int = 5,
    val participantCount: Int = 3,
    val completionTarget: Int = 3, // e.g. Complete 3 daily tasks toward this
    val userProgress: Int = 0,
    val peerProgressMax: Int = 3,
    val isAccepted: Boolean = false,
    val isCompleted: Boolean = false
)
