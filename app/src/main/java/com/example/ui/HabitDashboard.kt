package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.DailyQuest
import com.example.data.model.LeaderboardPlayer
import com.example.data.model.UserProfile
import com.example.data.model.Achievement
import com.example.data.model.HabitGroup
import com.example.data.model.GroupChallenge
import androidx.compose.foundation.lazy.LazyRow
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

// -------------------------------------------------------------------------
// COMPONENT: ARTISTIC SHADOW CARD (NEO-BRUTALIST HARD SHADOW STYLE)
// -------------------------------------------------------------------------
@Composable
fun ArtisticCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    shadowColor: Color = MaterialTheme.colorScheme.onBackground,
    shadowOffset: Dp = 5.dp,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.dp,
    borderColor: Color = MaterialTheme.colorScheme.onBackground,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .padding(bottom = shadowOffset, end = shadowOffset)
    ) {
        // Dynamic flat cartoon shadow background
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = shadowOffset, y = shadowOffset)
                .background(shadowColor, shape)
        )
        // High-contrast foreground item block with solid borders
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(containerColor, shape)
                .border(borderWidth, borderColor, shape)
        ) {
            content()
        }
    }
}

// Avatar configurations
fun getAvatarIcon(index: Int): ImageVector {
    return when (index) {
        0 -> Icons.Filled.DirectionsRun
        1 -> Icons.Filled.SelfImprovement
        2 -> Icons.Filled.WaterDrop
        3 -> Icons.Filled.WbSunny
        4 -> Icons.Filled.Psychology
        5 -> Icons.Filled.Favorite
        else -> Icons.Filled.Person
    }
}

fun getAvatarName(index: Int): String {
    return when (index) {
        0 -> "Agile Athlete"
        1 -> "Zen Master"
        2 -> "Water Wizard"
        3 -> "Early Bird"
        4 -> "Mindful Sage"
        5 -> "Kind Heart"
        else -> "Explorer"
    }
}

fun getAvatarColor(index: Int): Color {
    return when (index) {
        0 -> Color(0xFF2ECC71) // Emerald Green
        1 -> Color(0xFF9B59B6) // Amethyst Purple
        2 -> Color(0xFF3498DB) // Water Blue
        3 -> Color(0xFFF1C40F) // Sun Gold
        4 -> Color(0xFFE67E22) // Pumpkin Orange
        5 -> Color(0xFFE74C3C) // Coral Red
        else -> Color(0xFF7F8C8D) // Slate Grey
    }
}

// Category mappings
fun getCategoryIcon(category: String): ImageVector {
    return when (category) {
        "Physical" -> Icons.Filled.DirectionsRun
        "Mental" -> Icons.Filled.SelfImprovement
        "Hydration" -> Icons.Filled.WaterDrop
        "Social" -> Icons.Filled.People
        "Cleanliness" -> Icons.Filled.Brush
        else -> Icons.Filled.TaskAlt
    }
}

fun getCategoryColor(category: String): Color {
    return when (category) {
        "Physical" -> ActiveEmerald
        "Mental" -> Color(0xFF9B59B6)
        "Hydration" -> HydrationBlue
        "Social" -> AccentOrange
        "Cleanliness" -> SplashBlue40
        else -> CleanGrey
    }
}

// Quotes bank mapped by calendar day
val habitQuotes = listOf(
    "Habits are the compound interest of self-improvement.",
    "We are what we repeatedly do. Excellence, then, is not an act, but a habit.",
    "Small daily improvements over time lead to stunning results.",
    "The secret of your future is hidden in your daily routine.",
    "Your habits define your future. Start small, stay consistent.",
    "A healthy habit is a gift that keeps on giving.",
    "You do not rise to the level of your goals. You fall to the level of your systems."
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun HabitDashboard(
    viewModel: HabitViewModel,
    modifier: Modifier = Modifier
) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val quests by viewModel.dailyQuests.collectAsState()
    val profile by viewModel.userProfile.collectAsState()
    val leaderboard by viewModel.leaderboardPlayers.collectAsState()
    val historyQuests by viewModel.historyQuests.collectAsState()
    val achievements by viewModel.achievements.collectAsState()
    val groups by viewModel.groups.collectAsState()
    val challenges by viewModel.challenges.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }

    if (isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Syncing with Habit League...",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    val shape = RoundedCornerShape(32.dp)
                    // Flat Shadow layer
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .offset(x = 4.dp, y = 4.dp)
                            .background(MaterialTheme.colorScheme.onBackground, shape)
                    )
                    // Foreground content
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(66.dp)
                            .background(MaterialTheme.colorScheme.surface, shape)
                            .border(3.dp, MaterialTheme.colorScheme.onBackground, shape)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        val navItems = listOf(
                            Triple(0, Icons.Filled.Bolt, "Quests"),
                            Triple(1, Icons.Filled.EmojiEvents, "Leaderboard"),
                            Triple(2, Icons.Filled.Group, "Social"),
                            Triple(3, Icons.Filled.Person, "Profile")
                        )

                        navItems.forEach { (index, icon, label) ->
                            val isSelected = selectedTab == index

                            Box(
                                modifier = Modifier
                                    .testTag(
                                        when (index) {
                                            0 -> "home_tab"
                                            1 -> "leaderboard_tab"
                                            2 -> "social_tab"
                                            else -> "profile_tab"
                                        }
                                    )
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { viewModel.selectTab(index) }
                                    .padding(vertical = 8.dp, horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                                        modifier = Modifier.size(if (isSelected) 28.dp else 24.dp)
                                    )
                                    if (isSelected) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Black,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                AnimatedContent(
                    targetState = selectedTab,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { width -> width } + fadeIn()).with(
                                slideOutHorizontally { width -> -width } + fadeOut())
                        } else {
                            (slideInHorizontally { width -> -width } + fadeIn()).with(
                                slideOutHorizontally { width -> width } + fadeOut())
                        }.using(SizeTransform(clip = false))
                    },
                    label = "TabTransitions"
                ) { targetTab ->
                    when (targetTab) {
                        0 -> HomeScreen(
                            quests = quests,
                            profile = profile,
                            onToggleQuest = { id, completed -> viewModel.toggleQuest(id, completed) }
                        )
                        1 -> LeaderboardScreen(
                            players = leaderboard,
                            userProfile = profile
                        )
                        2 -> SocialScreen(
                            groups = groups,
                            challenges = challenges,
                            onJoinGroup = { id -> viewModel.joinGroup(id) },
                            onCreateGroup = { name, desc, cat -> viewModel.createGroup(name, desc, cat) },
                            onToggleChallenge = { id -> viewModel.toggleChallengeAcceptance(id) }
                        )
                        3 -> ProfileScreen(
                            profile = profile,
                            history = historyQuests,
                            achievements = achievements,
                            onEditClick = { showEditProfileDialog = true }
                        )
                    }
                }

                // Edit Profile Dialog
                if (showEditProfileDialog && profile != null) {
                    EditProfileDialog(
                        currentProfile = profile!!,
                        onDismiss = { showEditProfileDialog = false },
                        onSave = { name, avatarIdx ->
                            viewModel.updateProfile(name, avatarIdx)
                            showEditProfileDialog = false
                        }
                    )
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Screen 1: HOME/QUESTS SCREEN
// -------------------------------------------------------------------------
@Composable
fun HomeScreen(
    quests: List<DailyQuest>,
    profile: UserProfile?,
    onToggleQuest: (Int, Boolean) -> Unit
) {
    val completedCount = quests.count { it.isCompleted }
    val totalCount = quests.size
    val progressPercent = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
    val ptsForNextLevel = 400

    // Retrieve daily quote based on the day of month
    val calendar = Calendar.getInstance()
    val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
    val quoteOfTheDay = habitQuotes[dayOfMonth % habitQuotes.size]
    
    // Smooth readable date format: e.g. "Tuesday, Jun 9"
    val dateDisplay = SimpleDateFormat("EEEE, MMM d", Locale.getDefault()).format(Date())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // App top identity with username greeting
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = dateDisplay.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = ArtisticWarmGrey,
                        letterSpacing = 1.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Daily Habits",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 34.sp
                            ),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = ".",
                            style = MaterialTheme.typography.headlineLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 34.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Active level badge inside elegant border container
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MilitaryTech,
                            contentDescription = "User Level Badge",
                            tint = ArtisticOrange,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Lvl ${profile?.level ?: 1}",
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Calming Wellness Tip Banner inside an Artistic Card
        item {
            ArtisticCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                shadowOffset = 4.dp,
                cornerRadius = 16.dp
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TipsAndUpdates,
                        contentDescription = "Daily wellness advice icon",
                        tint = ArtisticOrange,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "DAILY INSIGHT",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Black,
                            color = ArtisticWarmGrey,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "\"$quoteOfTheDay\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Progress Circular Indicator & Status summary: The Featured Mission Card
        item {
            ArtisticCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                shadowOffset = 6.dp,
                cornerRadius = 28.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Beautiful angled badge matching "DAILY DROP" sticker from the design mockup
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-8).dp, y = (-2).dp)
                            .graphicsLayer(rotationZ = 10f)
                            .background(ArtisticOrange, RoundedCornerShape(12.dp))
                            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "DAILY GOAL",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            fontSize = 8.sp,
                            letterSpacing = 1.2.sp
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "The Mission",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = ArtisticWarmGrey,
                                letterSpacing = 1.5.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (totalCount == completedCount && totalCount > 0)
                                    "Daily streak successfully defended!"
                                    else "Complete your active daily goals to earn +$ptsForNextLevel XP!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground,
                                lineHeight = 26.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$completedCount/$totalCount",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        fontSize = 28.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Quests Completed",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Black,
                                    color = ArtisticWarmGrey,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Satisfying custom Arc or standard Circular meter
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(76.dp)
                        ) {
                            val animatedProgress by animateFloatAsState(
                                targetValue = progressPercent,
                                animationSpec = spring(stiffness = Spring.StiffnessLow),
                                label = "RadialProgress"
                            )

                            Canvas(modifier = Modifier.size(72.dp)) {
                                // Background circle
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.5f),
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                                // Foreground progress arc
                                drawArc(
                                    color = ArtisticCharcoal,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }

                            Text(
                                text = "${(progressPercent * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }
            }
        }

        // Active Tasks Label
        item {
            Text(
                text = "TODAY'S DAILY HABITS",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (quests.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddTask,
                            contentDescription = "No tasks icon",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Preparing Quests...",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else {
            items(quests, key = { it.id }) { quest ->
                QuestItemCard(
                    quest = quest,
                    onToggle = { isCompleted -> onToggleQuest(quest.id, isCompleted) }
                )
            }
        }
    }
}

@Composable
fun QuestItemCard(
    quest: DailyQuest,
    onToggle: (Boolean) -> Unit
) {
    var checkState by remember { mutableStateOf(quest.isCompleted) }

    // Safely sync with backend data updates
    LaunchedEffect(quest.isCompleted) {
        checkState = quest.isCompleted
    }

    val cardColor by animateColorAsState(
        targetValue = if (checkState) MaterialTheme.colorScheme.surfaceVariant
        else Color.White,
        label = "CheckedCardColor"
    )

    ArtisticCard(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        containerColor = cardColor,
        shadowOffset = 4.dp,
        cornerRadius = 16.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Category Circular Icon with border
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(getCategoryColor(quest.category).copy(alpha = 0.15f))
                    .border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getCategoryIcon(quest.category),
                    contentDescription = quest.category,
                    tint = getCategoryColor(quest.category),
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Metadata Detail
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Category Badge with border
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = getCategoryColor(quest.category).copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onBackground)
                    ) {
                        Text(
                            text = quest.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    // Reward Score Indicator Badge
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ArtisticOrange.copy(alpha = 0.12f),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.onBackground)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Points Reward",
                                tint = MentalGold,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = "+${quest.points} XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = quest.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    textDecoration = if (checkState) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (checkState) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = quest.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (checkState) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Custom Checkbox
            IconButton(
                onClick = {
                    val newState = !checkState
                    checkState = newState
                    onToggle(newState)
                },
                modifier = Modifier
                    .testTag("quest_item_checkbox_${quest.id}")
                    .size(48.dp)
            ) {
                Icon(
                    imageVector = if (checkState) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = if (checkState) "Mark incomplete" else "Mark complete",
                    tint = if (checkState) ArtisticSage else MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}


// -------------------------------------------------------------------------
// Screen 2: LEADERBOARD SCREEN
// -------------------------------------------------------------------------
@Composable
fun LeaderboardScreen(
    players: List<LeaderboardPlayer>,
    userProfile: UserProfile?
) {
    // Find our own player standings
    val mePlayer = players.find { it.isMe }
    val myRank = mePlayer?.rank ?: 0
    val myScore = mePlayer?.score ?: 0

    // Safely structure top 3 podium entries
    val top1 = players.find { it.rank == 1 }
    val top2 = players.find { it.rank == 2 }
    val top3 = players.find { it.rank == 3 }

    // Remaining scrollable list
    val runnerUps = players.filter { it.rank > 3 }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            // Header title banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 8.dp, start = 16.dp, end = 16.dp)
            ) {
                Text(
                    text = "LEAGUE STANDINGS",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = ArtisticWarmGrey,
                    letterSpacing = 1.8.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Global Ranking",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 32.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = ".",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 32.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Complete your daily habits consistently to defend your position!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )
            }

            // High aesthetic PODIUM columns representing ranks 1, 2, 3
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Podium Column 2: Silver (Left)
                PodiumColumn(
                    player = top2,
                    place = 2,
                    heightMultiplier = 0.72f,
                    modifier = Modifier.weight(1f)
                )

                // Podium Column 1: Gold (Center)
                PodiumColumn(
                    player = top1,
                    place = 1,
                    heightMultiplier = 0.98f,
                    modifier = Modifier.weight(1.1f)
                )

                // Podium Column 3: Bronze (Right)
                PodiumColumn(
                    player = top3,
                    place = 3,
                    heightMultiplier = 0.58f,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Scrollable listing for remaining runner-ups
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 144.dp), // Extra spacing for pinned floating banner at bottom plus navbar padding
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (runnerUps.isEmpty()) {
                    item {
                        ArtisticCard(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            containerColor = MaterialTheme.colorScheme.surface,
                            shadowOffset = 3.dp,
                            cornerRadius = 12.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Keep completing daily habits to populate the ranks!",
                                    color = ArtisticWarmGrey,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(runnerUps, key = { it.playerId }) { player ->
                        LeaderboardRow(player = player)
                    }
                }
            }
        }

        // FLOATING STICKY BANNER display at bottom
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp) // Lifted offset above nested bottom bar limits
        ) {
            ArtisticCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primary, // Sage Green
                shadowOffset = 4.dp,
                cornerRadius = 20.dp
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Rank placement circle
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.onBackground)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "#$myRank",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }

                        // Avatar representation
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.5.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = getAvatarIcon(userProfile?.avatarIndex ?: 1),
                                contentDescription = "My Avatar",
                                tint = getAvatarColor(userProfile?.avatarIndex ?: 1),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "${userProfile?.username ?: "Me"} (You)",
                                fontWeight = FontWeight.Black,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Text(
                                text = "Streak: ${userProfile?.streakCount ?: 0} days 🔥",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                            )
                        }
                    }

                    // Total score
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Score point icon",
                            tint = MentalGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$myScore pts",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PodiumColumn(
    player: LeaderboardPlayer?,
    place: Int,
    heightMultiplier: Float,
    modifier: Modifier = Modifier
) {
    val scoreText = if (player != null) "${player.score} pts" else "---"
    val nameText = player?.username ?: "Empty slot"

    val podiumColor = when (place) {
        1 -> MentalGold
        2 -> Color(0xFFBDC3C7) // Silver grey
        3 -> Color(0xFFD35400) // Bronze copper
        else -> Color.Gray
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Player Avatar with Crown decoration for #1
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.size(56.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                    .align(Alignment.BottomCenter),
                contentAlignment = Alignment.Center
            ) {
                if (player != null) {
                    Icon(
                        imageVector = getAvatarIcon(player.avatarIndex),
                        contentDescription = player.username,
                        tint = getAvatarColor(player.avatarIndex),
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Placeholder profile",
                        tint = Color.LightGray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            // Crown ornament
            if (place == 1) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Gold Crown Award",
                    tint = MentalGold,
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.TopCenter)
                        .offset(y = (-6).dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Username
        Text(
            text = nameText,
            fontWeight = FontWeight.Black,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        // Points
        Text(
            text = scoreText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            color = if (place == 1) ArtisticOrange else ArtisticWarmGrey
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Column pillar base wrapped in ArtisticCard style
        ArtisticCard(
            modifier = Modifier
                .fillMaxWidth()
                .height((100 * heightMultiplier).dp),
            containerColor = podiumColor.copy(alpha = 0.2f),
            shadowOffset = 3.dp,
            cornerRadius = 12.dp,
            borderWidth = 2.dp,
            borderColor = MaterialTheme.colorScheme.onBackground
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                Text(
                    text = "#$place",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
fun LeaderboardRow(player: LeaderboardPlayer) {
    ArtisticCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = if (player.isMe) MaterialTheme.colorScheme.primaryContainer else Color.White,
        shadowOffset = 3.dp,
        cornerRadius = 12.dp
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank Number
            Text(
                text = "${player.rank}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.Center
            )

            // Avatar representation in crisp border circle
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(getAvatarColor(player.avatarIndex).copy(alpha = 0.15f))
                    .border(1.5.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getAvatarIcon(player.avatarIndex),
                    contentDescription = player.username,
                    tint = getAvatarColor(player.avatarIndex),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Player identity and name details
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.username + if (player.isMe) " (You)" else "",
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.bodyLarge
                )

                // Level badge representation
                val estimatedLvl = maxOf(1, (player.score / 400) + 1)
                Text(
                    text = "Habit Level $estimatedLvl",
                    style = MaterialTheme.typography.labelSmall,
                    color = ArtisticWarmGrey,
                    fontWeight = FontWeight.Bold
                )
            }

            // Score with graphic
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = MentalGold,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${player.score}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}// -------------------------------------------------------------------------
// Screen 3: PROFILE & METRICS SCREEN
// -------------------------------------------------------------------------
@Composable
fun ProfileScreen(
    profile: UserProfile?,
    history: List<DailyQuest>,
    achievements: List<Achievement>,
    onEditClick: () -> Unit
) {
    val totalQuestsSolved = history.count { it.isCompleted }

    // Dynamic Level status
    val userLevel = profile?.level ?: 1
    val ptsForNextLevel = 400
    val ptsInCurrentLevel = (profile?.totalScore ?: 0) % ptsForNextLevel
    val progressionRatio = ptsInCurrentLevel.toFloat() / ptsForNextLevel

    // Count completions by categories for custom metrics
    val categoryCounts = history.filter { it.isCompleted }.groupBy { it.category }.mapValues { it.value.size }

    // Master Category List
    val masterCategories = listOf("Physical", "Mental", "Hydration", "Social", "Cleanliness")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Upper Title Header
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "HABIT USER SUMMARY",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = ArtisticWarmGrey,
                    letterSpacing = 1.8.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "User Profile",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 32.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = ".",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 32.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Main Core Profile Banner card
        item {
            ArtisticCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White,
                shadowOffset = 5.dp,
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Editable option button with high contrast borders
                        IconButton(
                            onClick = onEditClick,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("edit_profile_button")
                                .background(Color.White, CircleShape)
                                .border(1.5.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Profile Details",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Large circular icon avatar representation
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(getAvatarColor(profile?.avatarIndex ?: 1).copy(alpha = 0.15f))
                            .border(3.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = getAvatarIcon(profile?.avatarIndex ?: 1),
                            contentDescription = "User current Profile Avatar",
                            tint = getAvatarColor(profile?.avatarIndex ?: 1),
                            modifier = Modifier.size(48.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = profile?.username ?: "Habit Hero",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 24.sp),
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    // Title Designation
                    Text(
                        text = when {
                            userLevel >= 10 -> "🏆 Master Wellness Sage"
                            userLevel >= 7 -> "🌟 Ultimate Habit Champion"
                            userLevel >= 4 -> "🔥 Health Enthusiast"
                            else -> "🌱 Consistent Habit Builder"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Clean level meter slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Level $userLevel",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$ptsInCurrentLevel / $ptsForNextLevel XP",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = ArtisticWarmGrey
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    LinearProgressIndicator(
                        progress = progressionRatio,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(5.dp)),
                        color = ArtisticSage,
                        trackColor = Color.White
                    )
                }
            }
        }

        // Horizontal Grid of core operational stat numbers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Stat 1: Daily Streak flame
                StatOverviewCard(
                    title = "Daily Streak",
                    value = "${profile?.streakCount ?: 0} Days",
                    icon = Icons.Filled.LocalFireDepartment,
                    iconColor = ArtisticOrange,
                    modifier = Modifier.weight(1f)
                )

                // Stat 2: Total score star
                StatOverviewCard(
                    title = "Total Points",
                    value = "${profile?.totalScore ?: 0} XP",
                    icon = Icons.Filled.Star,
                    iconColor = MentalGold,
                    modifier = Modifier.weight(1f)
                )

                // Stat 3: Total quests solved count
                StatOverviewCard(
                    title = "Quests Done",
                    value = "$totalQuestsSolved Done",
                    icon = Icons.Filled.CheckCircle,
                    iconColor = ArtisticSage,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Habits category metrics chart section
        item {
            ArtisticCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White,
                shadowOffset = 5.dp,
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Habit Category Metrics",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Distribution of completed health habits by category.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArtisticWarmGrey,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Render linear customized progress bar metrics representing each category!
                    masterCategories.forEach { category ->
                        val count = categoryCounts[category] ?: 0
                        val maxCompletions = maxOf(1, categoryCounts.values.maxOrNull() ?: 1)
                        val ratio = count.toFloat() / maxCompletions

                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = getCategoryIcon(category),
                                        contentDescription = category,
                                        tint = getCategoryColor(category),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "$count completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Black,
                                    color = getCategoryColor(category)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))

                            // Visual bar with border
                            LinearProgressIndicator(
                                progress = ratio,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(4.dp)),
                                color = getCategoryColor(category),
                                trackColor = Color.LightGray.copy(alpha = 0.2f)
                            )
                        }
                    }
                }
            }
        }

        // Achievements & Badges shelf!
        item {
            ArtisticCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White,
                shadowOffset = 5.dp,
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "Achievements & Trophies",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Earn badges for streaks, score growth, and category masteries.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ArtisticWarmGrey,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (achievements.isEmpty()) {
                        Text(
                            text = "No achievements defined yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ArtisticWarmGrey
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            achievements.forEach { achievement ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            if (achievement.isUnlocked) getCategoryColor(achievement.category).copy(alpha = 0.05f) 
                                            else Color.Transparent, 
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.5.dp, 
                                            if (achievement.isUnlocked) getCategoryColor(achievement.category) 
                                            else CleanGrey.copy(alpha = 0.3f), 
                                            RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Trophy Icon slot based on status
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(
                                                if (achievement.isUnlocked) getCategoryColor(achievement.category).copy(alpha = 0.15f) 
                                                else Color.White, 
                                                CircleShape
                                            )
                                            .border(
                                                2.dp, 
                                                if (achievement.isUnlocked) getCategoryColor(achievement.category) 
                                                else CleanGrey, 
                                                CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (achievement.id.startsWith("streak")) Icons.Filled.LocalFireDepartment 
                                                         else if (achievement.id == "pts_1000") Icons.Filled.Stars
                                                         else if (achievement.id == "first_quest") Icons.Filled.CheckCircle
                                                         else Icons.Filled.EmojiEvents,
                                            contentDescription = achievement.title,
                                            tint = if (achievement.isUnlocked) getCategoryColor(achievement.category) 
                                                   else CleanGrey,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = achievement.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Black,
                                                color = if (achievement.isUnlocked) MaterialTheme.colorScheme.onSurface 
                                                       else ArtisticWarmGrey
                                            )
                                            if (achievement.isUnlocked) {
                                                Box(
                                                    modifier = Modifier
                                                        .background(getCategoryColor(achievement.category), RoundedCornerShape(10.dp))
                                                        .padding(horizontal = 8.dp, vertical = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "UNLOCKED",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                        fontWeight = FontWeight.Black,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = achievement.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (achievement.isUnlocked) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f) 
                                                   else ArtisticWarmGrey.copy(alpha = 0.7f)
                                        )

                                        Spacer(modifier = Modifier.height(4.dp))

                                        // Progress Row
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val progressPercent = achievement.progress.toFloat() / achievement.target
                                            LinearProgressIndicator(
                                                progress = progressPercent,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(3.dp))
                                                    .border(
                                                        1.dp, 
                                                        if (achievement.isUnlocked) getCategoryColor(achievement.category) 
                                                        else CleanGrey, 
                                                        RoundedCornerShape(3.dp)
                                                    ),
                                                color = getCategoryColor(achievement.category),
                                                trackColor = Color.LightGray.copy(alpha = 0.15f)
                                            )
                                            Text(
                                                text = "${achievement.progress}/${achievement.target}",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Black,
                                                color = if (achievement.isUnlocked) getCategoryColor(achievement.category) 
                                                       else ArtisticWarmGrey
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatOverviewCard(
    title: String,
    value: String,
    icon: ImageVector,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    ArtisticCard(
        modifier = modifier,
        containerColor = Color.White,
        shadowOffset = 3.dp,
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontWeight = FontWeight.Black,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = ArtisticWarmGrey,
                textAlign = TextAlign.Center,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// -------------------------------------------------------------------------
// COMPONENT: EDIT PROFILE DIALOG
// -------------------------------------------------------------------------
@Composable
fun EditProfileDialog(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var textValue by remember { mutableStateOf(currentProfile.username) }
    var selectedAvatarIdx by remember { mutableStateOf(currentProfile.avatarIndex) }

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            ArtisticCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.White,
                shadowOffset = 6.dp,
                cornerRadius = 24.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Edit Profile",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Name field input
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        label = { Text("Your Habit Name") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onBackground,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Choose Your Persona Avatar",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Preset Grid of 6 Avatars
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        for (row in 0..1) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                for (col in 0..2) {
                                    val index = row * 3 + col
                                    val isSelected = selectedAvatarIdx == index
                                    val primaryAvatarCol = getAvatarColor(index)

                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) primaryAvatarCol.copy(alpha = 0.15f)
                                                else Color.LightGray.copy(alpha = 0.15f)
                                            )
                                            .border(
                                                width = if (isSelected) 3.dp else 1.5.dp,
                                                color = if (isSelected) primaryAvatarCol else MaterialTheme.colorScheme.onBackground,
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { selectedAvatarIdx = index }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = getAvatarIcon(index),
                                                contentDescription = getAvatarName(index),
                                                tint = if (isSelected) primaryAvatarCol else Color.Gray,
                                                modifier = Modifier.size(24.dp)
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = getAvatarName(index).split(" ").last(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isSelected) primaryAvatarCol else Color.Gray,
                                                fontSize = 9.sp,
                                                fontWeight = if (isSelected) FontWeight.Black else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Action buttons row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Cancel", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f), fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        
                        // Solid Retro Comic Button
                        Box(
                            modifier = Modifier
                                .testTag("save_profile_button")
                                .clickable {
                                    val nameToSave = textValue.trim()
                                    if (nameToSave.isNotEmpty()) {
                                        onSave(nameToSave, selectedAvatarIdx)
                                    }
                                }
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                                .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "Save Details",
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// Screen 4: COHORT GROUPS & FRIENDSHIP CHALLENGES (SOCIAL)
// -------------------------------------------------------------------------
@Composable
fun SocialScreen(
    groups: List<HabitGroup>,
    challenges: List<GroupChallenge>,
    onJoinGroup: (Int) -> Unit,
    onCreateGroup: (String, String, String) -> Unit,
    onToggleChallenge: (Int) -> Unit
) {
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var activeSubTab by remember { mutableStateOf(0) } // 0: Groups, 1: Challenges

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Horizontal Switcher for Sub-tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Clans sub-tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (activeSubTab == 0) MaterialTheme.colorScheme.primary 
                        else Color.White
                    )
                    .border(
                        2.dp, 
                        MaterialTheme.colorScheme.onBackground, 
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { activeSubTab = 0 }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = "Groups",
                        tint = if (activeSubTab == 0) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Habit Groups",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = if (activeSubTab == 0) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // Challenges sub-tab
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (activeSubTab == 1) MaterialTheme.colorScheme.primary 
                        else Color.White
                    )
                    .border(
                        2.dp, 
                        MaterialTheme.colorScheme.onBackground, 
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { activeSubTab = 1 }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Challenges",
                        tint = if (activeSubTab == 1) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Competitions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Black,
                        color = if (activeSubTab == 1) Color.White else MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Sub tab contents
        if (activeSubTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                               text = "COMMUNITY COHORTS",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = ArtisticWarmGrey,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "Habit Clans",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Create Cohort button
                        Box(
                            modifier = Modifier
                                .testTag("create_cohort_button")
                                .clip(RoundedCornerShape(12.dp))
                                .background(ActiveEmerald, RoundedCornerShape(12.dp))
                                .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                                .clickable { showCreateGroupDialog = true }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "+ Create",
                                fontWeight = FontWeight.Black,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                if (groups.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.LightGray.copy(alpha = 0.1f))
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Filled.Group, contentDescription = null, tint = Color.Gray)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("No groups found. Tap Create to launch one!", color = Color.Gray, textAlign = TextAlign.Center)
                            }
                        }
                    }
                } else {
                    items(groups.size) { idx ->
                        val group = groups[idx]
                        GroupCard(
                            group = group,
                            onJoinClick = { onJoinGroup(group.id) }
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = "FRIENDLY WARS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = ArtisticWarmGrey,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Group Challenges",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                // Check accepted
                val acceptedChallenges = challenges.filter { it.isAccepted }
                val otherChallenges = challenges.filter { !it.isAccepted }

                if (acceptedChallenges.isNotEmpty()) {
                    item {
                        Text(
                            text = "Active Cohort Competitions",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                        )
                    }

                    items(acceptedChallenges.size) { idx ->
                        val chan = acceptedChallenges[idx]
                        ChallengeCard(
                            challenge = chan,
                            onToggleAccept = { onToggleChallenge(chan.id) }
                        )
                    }
                }

                if (otherChallenges.isNotEmpty()) {
                    item {
                        Text(
                            text = "Suggested Challenges",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                        )
                    }

                    items(otherChallenges.size) { idx ->
                        val chan = otherChallenges[idx]
                        ChallengeCard(
                            challenge = chan,
                            onToggleAccept = { onToggleChallenge(chan.id) }
                        )
                    }
                }

                if (challenges.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No active challenges available. Join groups to initiate friendly wars!", color = Color.Gray, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }

    if (showCreateGroupDialog) {
        CreateGroupDialog(
            onDismiss = { showCreateGroupDialog = false },
            onCreate = { name, desc, category ->
                onCreateGroup(name, desc, category)
                showCreateGroupDialog = false
            }
        )
    }
}

@Composable
fun GroupCard(
    group: HabitGroup,
    onJoinClick: () -> Unit
) {
    ArtisticCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Color.White,
        shadowOffset = 4.dp,
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // Category chip
                    Box(
                        modifier = Modifier
                            .background(getCategoryColor(getCatColorMap(group.category)).copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                            .border(1.dp, getCategoryColor(getCatColorMap(group.category)), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = group.category,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Black,
                            color = getCategoryColor(getCatColorMap(group.category))
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = group.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Action Join button
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (group.isJoined) CleanGrey.copy(alpha = 0.15f)
                            else AccentOrange, 
                            RoundedCornerShape(12.dp)
                        )
                        .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                        .clickable { onJoinClick() }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (group.isJoined) "Leave" else "Join Clan",
                        fontWeight = FontWeight.Black,
                        color = if (group.isJoined) MaterialTheme.colorScheme.onBackground else Color.White,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = group.description,
                style = MaterialTheme.typography.bodySmall,
                color = ArtisticWarmGrey
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.LightGray.copy(alpha = 0.4f))
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Members",
                        tint = ArtisticWarmGrey,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${group.memberCount} active members",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ArtisticWarmGrey
                    )
                }

                Text(
                    text = "Weekly Completion: ${group.lastCompletionRate}%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = getCategoryColor(getCatColorMap(group.category))
                )
            }
        }
    }
}

@Composable
fun ChallengeCard(
    challenge: GroupChallenge,
    onToggleAccept: () -> Unit
) {
    val challengeBg = if (challenge.isCompleted) ActiveEmerald.copy(alpha = 0.05f) 
                      else if (challenge.isAccepted) Color.White 
                      else Color.LightGray.copy(alpha = 0.05f)

    ArtisticCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = challengeBg,
        shadowOffset = 4.dp,
        cornerRadius = 16.dp,
        borderWidth = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challenge.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = challenge.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = ArtisticWarmGrey
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Acceptance trigger
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (challenge.isCompleted) ActiveEmerald
                            else if (challenge.isAccepted) CleanGrey.copy(alpha = 0.15f)
                            else AccentOrange, 
                            RoundedCornerShape(12.dp)
                        )
                        .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                        .clickable { if (!challenge.isCompleted) onToggleAccept() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (challenge.isCompleted) "Completed 🎉" 
                               else if (challenge.isAccepted) "Decline" 
                               else "Accept",
                        fontWeight = FontWeight.Black,
                        color = if (challenge.isCompleted) Color.White 
                               else if (challenge.isAccepted) MaterialTheme.colorScheme.onBackground 
                               else Color.White,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Score and countdown row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(MentalGold.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .border(1.dp, MentalGold, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "+${challenge.pointsReward} XP Reward",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD4AC0D),
                        fontWeight = FontWeight.Black
                    )
                }

                Text(
                    text = "⏱️ ${challenge.durationDays} days left",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    color = ArtisticOrange
                )
            }

            if (challenge.isAccepted) {
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Your Progress:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    val ratio = challenge.userProgress.toFloat() / challenge.completionTarget
                    LinearProgressIndicator(
                        progress = ratio,
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .border(1.5.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(4.dp)),
                        color = ActiveEmerald,
                        trackColor = Color.LightGray.copy(alpha = 0.15f)
                    )

                    Text(
                        text = "${challenge.userProgress}/${challenge.completionTarget}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Black,
                        color = ActiveEmerald
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Clan Comrades:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = ArtisticWarmGrey
                    )

                    val peerRatio = challenge.peerProgressMax.toFloat() / challenge.completionTarget
                    LinearProgressIndicator(
                        progress = peerRatio,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = ArtisticOrange.copy(alpha = 0.6f),
                        trackColor = Color.LightGray.copy(alpha = 0.15f)
                    )

                    Text(
                        text = "${challenge.peerProgressMax}/${challenge.completionTarget}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ArtisticOrange
                    )
                }
            }
        }
    }
}

// Dialog for creating custom habit cohort group
@Composable
fun CreateGroupDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Body & Physical") }
    val categories = listOf("Body & Physical", "Mental Wellness", "Hydration", "Kindness & Social", "Clean Workspace")

    Dialog(onDismissRequest = onDismiss) {
        ArtisticCard(
            modifier = Modifier.fillMaxWidth(),
            containerColor = Color.White,
            shadowOffset = 6.dp,
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Launch Habit Clan",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "CLAN COHORT NAME", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ArtisticWarmGrey)
                    TextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth().testTag("clan_name_input"),
                        placeholder = { Text("e.g. Early Birds") },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = Color.Gray
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "DESCRIPTION & OBJECTIVES", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ArtisticWarmGrey)
                    TextField(
                        value = description,
                        onValueChange = { description = it },
                        modifier = Modifier.fillMaxWidth().height(80.dp).testTag("clan_desc_input"),
                        placeholder = { Text("e.g. Waking up early and drinking wake-up water together.") },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = Color.Gray
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "HABIT FOCUS CATEGORY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = ArtisticWarmGrey)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories.size) { index ->
                            val cat = categories[index]
                            val isSelected = selectedCategory == cat
                            Box(
                                modifier = Modifier
                                    .testTag("cat_option_${index}")
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.15f))
                                    .border(if (isSelected) 2.dp else 1.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                                    .clickable { selectedCategory = cat }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .testTag("submit_clan_button")
                            .clickable {
                                if (name.trim().isNotEmpty()) {
                                    onCreate(name.trim(), description.trim(), selectedCategory)
                                }
                            }
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                            .border(2.dp, MaterialTheme.colorScheme.onBackground, RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Launch",
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

fun getCatColorMap(cat: String): String {
    return when (cat) {
        "Body & Physical" -> "Physical"
        "Mental Wellness" -> "Mental"
        "Hydration" -> "Hydration"
        "Kindness & Social" -> "Social"
        "Clean Workspace" -> "Cleanliness"
        else -> "Physical"
    }
}
