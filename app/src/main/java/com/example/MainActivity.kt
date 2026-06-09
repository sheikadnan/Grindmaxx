package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.room.Room
import com.example.data.database.AppDatabase
import com.example.data.repository.HabitRepository
import com.example.ui.HabitDashboard
import com.example.ui.HabitViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    private lateinit var database: AppDatabase
    private lateinit var repository: HabitRepository
    private lateinit var viewModel: HabitViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite Room Database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "habit_database"
        ).fallbackToDestructiveMigration().build()

        // Create Repository
        repository = HabitRepository(
            dailyQuestDao = database.dailyQuestDao(),
            userProfileDao = database.userProfileDao(),
            leaderboardDao = database.leaderboardDao(),
            achievementDao = database.achievementDao(),
            habitGroupDao = database.habitGroupDao(),
            groupChallengeDao = database.groupChallengeDao()
        )

        // Instantiate ViewModel
        viewModel = ViewModelProvider(
            this,
            HabitViewModel.Factory(repository)
        )[HabitViewModel::class.java]

        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    HabitDashboard(viewModel = viewModel)
                }
            }
        }
    }
}
