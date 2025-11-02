# Hogwarts Task Manager - Complete Implementation Guide

## Project Overview

Building a gamified task management app for neurodivergent users with theme switching between Hogwarts, Middle Earth, MCU, and Professional themes. Core features include XP/leveling, emergency support mode, and ADHD-optimized UI.

## 1. Database Architecture

### Core Tables Structure

**users table**
```sql
- id: UUID primary key
- username: String
- email: String  
- created_at: Timestamp
- theme_preference: Enum ('hogwarts', 'middle_earth', 'mcu', 'professional')
- color_mode: Enum ('light', 'dark', 'system')
- color_intensity: Enum ('pastel', 'normal', 'vibrant')
- density_preference: JSON (per-screen settings)
- onboarding_completed: Boolean
- faction: String (house/race/team based on theme)
```

**user_profile table**
```sql
- user_id: UUID foreign key
- level: Integer
- total_xp: Integer  
- current_xp: Integer
- xp_to_next_level: Integer
- energy_pattern: JSON (tracks energy levels by hour/day)
- streak_current: Integer
- streak_longest: Integer
- last_active: Timestamp
- emergency_mode_count: Integer
- last_emergency_mode: Timestamp
- total_quests_completed: Integer
- total_quests_deferred: Integer
- average_quest_completion_time: Float
```

**quests table**
```sql
- id: UUID primary key
- user_id: UUID foreign key
- title: String
- description: String nullable
- priority: Enum ('critical', 'high', 'medium', 'low')
- energy_required: Enum ('high', 'medium', 'low')
- estimated_duration: Integer (minutes)
- actual_duration: Integer nullable
- due_date: Timestamp nullable
- completed_at: Timestamp nullable
- created_at: Timestamp
- updated_at: Timestamp
- xp_reward: Integer
- context: String nullable ('home', 'work', 'errand', etc)
- parent_quest_id: UUID nullable (for subtasks)
- times_deferred: Integer default 0
- defer_history: JSON array
- status: Enum ('active', 'completed', 'deferred', 'cancelled')
- recurrence_rule: JSON nullable
```

**daily_habits table**
```sql
- id: UUID primary key
- user_id: UUID foreign key
- title: String
- energy_required: Enum
- time_of_day: Enum ('morning', 'afternoon', 'evening', 'any')
- xp_reward: Integer
- streak_count: Integer
- completed_dates: JSON array
- skip_dates: JSON array
- active: Boolean
```

**rewards table**
```sql
- id: UUID primary key
- user_id: UUID foreign key nullable (null = system reward)
- title: String
- description: String
- cost: Integer (in points)
- type: Enum ('cosmetic', 'functional', 'permission')
- theme_specific: JSON (different assets per theme)
- unlocked: Boolean
- equipped: Boolean
- unlock_level: Integer nullable
```

**emergency_support_log table**
```sql
- id: UUID primary key  
- user_id: UUID foreign key
- triggered_at: Timestamp
- trigger_reason: String
- mood_selected: String
- actions_taken: JSON array
- duration_minutes: Integer
- quests_deferred: Integer
```

### Database Implementation with Room

```kotlin
// Entity definitions
@Entity(tableName = "users")
data class User(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val username: String,
    val email: String,
    val createdAt: Long = System.currentTimeMillis(),
    val themePreference: ThemeType = ThemeType.HOGWARTS,
    val colorMode: ColorMode = ColorMode.SYSTEM,
    val colorIntensity: ColorIntensity = ColorIntensity.NORMAL,
    val densityPreference: String = "{}",
    val onboardingCompleted: Boolean = false,
    val faction: String? = null
)

@Entity(tableName = "quests")
data class Quest(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val description: String? = null,
    val priority: Priority,
    val energyRequired: EnergyLevel,
    val estimatedDuration: Int,
    val actualDuration: Int? = null,
    val dueDate: Long? = null,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val xpReward: Int,
    val context: String? = null,
    val parentQuestId: String? = null,
    val timesDeferred: Int = 0,
    val deferHistory: String = "[]",
    val status: QuestStatus = QuestStatus.ACTIVE,
    val recurrenceRule: String? = null
)
```

## 2. Repository Layer

### Repository Pattern Implementation

Each repository handles a specific domain with clear responsibilities:

**QuestRepository**
- `getAllActiveQuests()`: Returns Flow<List<Quest>>
- `getQuestsByEnergyLevel(energy: EnergyLevel)`: Filtered queries
- `getTodaysQuests()`: Combines due today + daily habits
- `completeQuest(questId: String)`: Updates quest, calculates XP, checks level up
- `deferQuest(questId: String, reason: String?)`: Tracks deferral patterns
- `batchDeferQuests(questIds: List<String>)`: For emergency mode
- `getQuestCompletionStats()`: For analytics

**UserProgressRepository**
- `calculateAndUpdateXP(questXP: Int)`: Handles level progression
- `updateStreak()`: Called daily at first quest completion
- `checkLevelUp()`: Returns celebration data if leveled
- `getEnergyPattern()`: Analyzes best times for tasks
- `getDeferralPatterns()`: Identifies problem task types

**EmergencyModeRepository**
- `triggerEmergencyMode(reason: String)`: Logs usage, defers tasks
- `getEmergencyModeHistory()`: For pattern recognition
- `suggestBreakdownTasks()`: AI-like task simplification

## 3. Business Logic Layer

### Core Use Cases

**Quest Management**
```kotlin
class CompleteQuestUseCase(
    private val questRepo: QuestRepository,
    private val userProgressRepo: UserProgressRepository,
    private val celebrationEngine: CelebrationEngine
) {
    suspend operator fun invoke(questId: String): CompletionResult {
        // 1. Mark quest complete
        // 2. Calculate bonus XP for streaks/difficulty
        // 3. Update user progress
        // 4. Check for level up
        // 5. Trigger appropriate celebration
        // 6. Check for unlocked rewards
        return CompletionResult(
            xpGained = totalXP,
            leveledUp = leveledUp,
            celebrationType = celebrationType,
            unlockedRewards = rewards
        )
    }
}
```

**Smart Scheduling**
```kotlin
class SmartQuestScheduler(
    private val questRepo: QuestRepository,
    private val userProfile: UserProgressRepository
) {
    suspend fun suggestOptimalSchedule(): List<Quest> {
        // Analyze user energy patterns
        // Consider quest priorities and deadlines  
        // Balance high/low energy tasks
        // Account for estimated durations
        // Return optimized order
    }
}
```

### XP Calculation Engine

```kotlin
object XPCalculator {
    fun calculateQuestXP(
        baseXP: Int,
        priority: Priority,
        energyUsed: EnergyLevel,
        timesDeferred: Int,
        completedInEstimatedTime: Boolean
    ): Int {
        var xp = baseXP
        
        // Priority multipliers
        xp *= when(priority) {
            Priority.CRITICAL -> 2.0
            Priority.HIGH -> 1.5
            Priority.MEDIUM -> 1.0
            Priority.LOW -> 0.8
        }
        
        // Difficulty bonus
        if (energyUsed == EnergyLevel.HIGH) xp *= 1.3
        
        // Overcame procrastination bonus
        if (timesDeferred > 0) xp += (timesDeferred * 10)
        
        // Efficiency bonus
        if (completedInEstimatedTime) xp *= 1.1
        
        return xp.toInt()
    }
}
```

## 4. ViewModel Architecture

### Main ViewModels

**DashboardViewModel**
```kotlin
@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val questRepo: QuestRepository,
    private val userProgressRepo: UserProgressRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    
    // UI State
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()
    
    // Combine multiple data streams
    val dashboardData = combine(
        questRepo.getTodaysQuests(),
        userProgressRepo.getUserProgress(),
        userProgressRepo.getCurrentStreak()
    ) { quests, progress, streak ->
        DashboardData(
            todaysQuests = quests,
            userLevel = progress.level,
            currentXP = progress.currentXP,
            xpToNext = progress.xpToNextLevel,
            currentStreak = streak,
            questStats = calculateStats(quests)
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardData()
    )
    
    fun onQuickAddQuest() {
        // Show bottom sheet with smart defaults
    }
    
    fun onFilterChanged(filter: QuestFilter) {
        // Update quest list
    }
    
    fun onEmergencyMode() {
        viewModelScope.launch {
            emergencyModeRepo.triggerEmergencyMode("User triggered")
            // Navigate to emergency screen
        }
    }
}
```

### State Management Pattern

```kotlin
data class DashboardUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val showCelebration: CelebrationData? = null,
    val selectedFilter: QuestFilter = QuestFilter.ALL,
    val densityMode: DensityMode = DensityMode.COMFORTABLE,
    val quickAddSheetOpen: Boolean = false
)

sealed class DashboardEvent {
    data class QuestCompleted(val questId: String) : DashboardEvent()
    data class QuestDeferred(val questId: String) : DashboardEvent()
    object RefreshRequested : DashboardEvent()
    data class FilterChanged(val filter: QuestFilter) : DashboardEvent()
}
```

## 5. UI Implementation

### Navigation Structure

```kotlin
@Composable
fun HogwartsNavHost(
    navController: NavHostController,
    themeManager: ThemeManager
) {
    NavHost(
        navController = navController,
        startDestination = if (userPrefs.onboardingCompleted) 
            "dashboard" else "sorting_ceremony"
    ) {
        // Onboarding Flow
        composable("sorting_ceremony") {
            SortingCeremonyScreen(
                onComplete = { faction ->
                    themeManager.setUserFaction(faction)
                    navController.navigate("dashboard") {
                        popUpTo("sorting_ceremony") { inclusive = true }
                    }
                }
            )
        }
        
        // Main App
        composable("dashboard") {
            DashboardScreen(
                onNavigateToQuests = { navController.navigate("quests") },
                onEmergencyMode = { navController.navigate("emergency") }
            )
        }
        
        composable("quests") {
            QuestListScreen(
                onQuestClick = { questId ->
                    navController.navigate("quest_detail/$questId")
                }
            )
        }
        
        composable(
            "quest_detail/{questId}",
            arguments = listOf(navArgument("questId") { type = NavType.StringType })
        ) { backStackEntry ->
            QuestDetailScreen(
                questId = backStackEntry.arguments?.getString("questId")!!,
                onComplete = { navController.popBackStack() }
            )
        }
        
        composable("emergency") {
            EmergencyModeScreen(
                onExit = { navController.popBackStack() }
            )
        }
        
        composable("character") {
            CharacterSheetScreen()
        }
        
        composable("settings") {
            SettingsScreen(
                onThemeChange = { newTheme ->
                    themeManager.switchTheme(newTheme)
                }
            )
        }
    }
}
```

### Adaptive UI Components

```kotlin
@Composable
fun AdaptiveQuestCard(
    quest: Quest,
    density: DensityMode,
    theme: ThemeType,
    onComplete: () -> Unit,
    onDefer: () -> Unit,
    onClick: () -> Unit
) {
    val cardHeight = when(density) {
        DensityMode.COMPACT -> 64.dp
        DensityMode.COMFORTABLE -> 96.dp
        DensityMode.SPACIOUS -> 140.dp
    }
    
    val swipeState = rememberSwipeableState(SwipeValue.Center)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(cardHeight)
            .swipeable(
                state = swipeState,
                anchors = mapOf(
                    -300.dp.toPx() to SwipeValue.Left,  // Defer
                    0f to SwipeValue.Center,
                    300.dp.toPx() to SwipeValue.Right    // Complete
                ),
                orientation = Orientation.Horizontal
            )
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = when(theme) {
                ThemeType.HOGWARTS -> MaterialTheme.colorScheme.surface
                ThemeType.MIDDLE_EARTH -> Color(0xFFFAF0E6)
                ThemeType.MCU -> Color(0xFF1A1A2E)
                ThemeType.PROFESSIONAL -> Color.White
            }
        )
    ) {
        // Card content based on density
        when(density) {
            DensityMode.COMPACT -> CompactContent(quest)
            DensityMode.COMFORTABLE -> ComfortableContent(quest)
            DensityMode.SPACIOUS -> SpaciousContent(quest)
        }
    }
}
```

### Theme System Implementation

```kotlin
@Composable
fun HogwartsTheme(
    themeType: ThemeType,
    colorMode: ColorMode,
    colorIntensity: ColorIntensity,
    content: @Composable () -> Unit
) {
    val colors = when(themeType) {
        ThemeType.HOGWARTS -> hogwartsColorScheme(colorMode, colorIntensity)
        ThemeType.MIDDLE_EARTH -> middleEarthColorScheme(colorMode, colorIntensity)
        ThemeType.MCU -> mcuColorScheme(colorMode, colorIntensity)
        ThemeType.PROFESSIONAL -> professionalColorScheme(colorMode, colorIntensity)
    }
    
    MaterialTheme(
        colorScheme = colors,
        typography = getThemeTypography(themeType),
        content = content
    )
}

fun hogwartsColorScheme(
    mode: ColorMode,
    intensity: ColorIntensity
): ColorScheme {
    val baseColors = if (mode == ColorMode.DARK) {
        darkColorScheme(
            primary = Color(0xFF740001),      // Gryffindor Red
            secondary = Color(0xFFD3A625),    // Gold
            tertiary = Color(0xFF2A623D),     // Slytherin Green
            surface = Color(0xFF1A0E1F),      // Dark Purple
            background = Color(0xFF0D0D0D)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF740001),
            secondary = Color(0xFFD3A625),
            tertiary = Color(0xFF2A623D),
            surface = Color(0xFFF5F5DC),      // Parchment
            background = Color(0xFFFFFBF0)
        )
    }
    
    return adjustIntensity(baseColors, intensity)
}
```

## 6. Emergency Support Mode

### Emergency Mode Implementation

```kotlin
@Composable
fun EmergencyModeScreen(
    viewModel: EmergencyViewModel = hiltViewModel()
) {
    // Always use calming colors
    val calmingColors = lightColorScheme(
        primary = Color(0xFF5E8C61),
        surface = Color(0xFFF0F4F8),
        background = Color(0xFFF5F7FA)
    )
    
    MaterialTheme(colorScheme = calmingColors) {
        Scaffold { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Breathing Exercise Component
                BreathingGuide(
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                // Mood Selection Grid
                Text(
                    "How are you feeling?",
                    style = MaterialTheme.typography.headlineMedium
                )
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(MoodOption.values()) { mood ->
                        MoodCard(
                            mood = mood,
                            onClick = { viewModel.onMoodSelected(mood) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { viewModel.deferAllTasks() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Defer Everything")
                    }
                    
                    Button(
                        onClick = { viewModel.selectOneTinyTask() },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("One Tiny Thing")
                    }
                }
            }
        }
    }
}
```

## 7. Features Implementation Priority

### Phase 1: Core Functionality (Weeks 1-2)
1. Database setup with Room
2. Basic quest CRUD operations
3. Simple XP system
4. Navigation structure
5. Basic theme switching (just colors)

### Phase 2: Gamification (Weeks 3-4)
1. Complete XP/leveling system
2. Faction assignment (sorting ceremony)
3. Daily habits
4. Streak tracking
5. Basic rewards

### Phase 3: ADHD Features (Weeks 5-6)
1. Emergency support mode
2. Smart quest scheduling
3. Energy level tracking
4. Deferral pattern recognition
5. Adaptive density UI

### Phase 4: Polish (Weeks 7-8)
1. All four themes fully implemented
2. Animations and celebrations
3. Statistics and charts
4. Settings and customization
5. Performance optimization

## 8. Key Implementation Details

### Notification System
```kotlin
class QuestNotificationManager(context: Context) {
    fun scheduleQuestReminder(quest: Quest) {
        // Use WorkManager for reliable scheduling
        val reminderWork = OneTimeWorkRequestBuilder<QuestReminderWorker>()
            .setInitialDelay(calculateDelay(quest.dueDate))
            .setInputData(workDataOf("quest_id" to quest.id))
            .build()
            
        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                "quest_${quest.id}",
                ExistingWorkPolicy.REPLACE,
                reminderWork
            )
    }
}
```

### Celebration Engine
```kotlin
class CelebrationEngine {
    fun determineCelebration(
        quest: Quest,
        userProgress: UserProgress,
        completionContext: CompletionContext
    ): CelebrationData {
        return when {
            userProgress.justLeveledUp -> LevelUpCelebration()
            quest.timesDeferred > 3 -> OvercomeProcrastinationCelebration()
            completionContext.isFirstToday -> DayStarterCelebration()
            completionContext.completedStreak(5) -> StreakCelebration()
            else -> StandardCelebration()
        }
    }
}
```

### Data Persistence Strategy
- Use Room for all local data
- Implement proper migration strategies
- Cache calculations aggressively
- Use DataStore for user preferences
- Implement SavedStateHandle in ViewModels for process death

### Performance Requirements
- App launch to interactive: < 2 seconds
- Quest completion animation: < 100ms to start
- Theme switch: < 500ms complete
- List scrolling: 60fps minimum
- Database queries: < 50ms for common operations

## 9. Testing Strategy

### Essential Test Coverage
1. Quest completion flow with XP calculation
2. Emergency mode activation and recovery
3. Theme switching without data loss
4. Streak calculation across time zones
5. Database migrations
6. Process death and restoration

### Accessibility Requirements
- All interactive elements minimum 48dp touch target
- Proper content descriptions for screen readers
- Color contrast ratios meeting WCAG AA
- Keyboard navigation support
- Reduced motion options

## 10. Deployment Checklist

1. **Pre-launch**
   - Complete onboarding flow tested
   - All four themes functional
   - Emergency mode accessible within 2 taps
   - Database migrations tested
   - Analytics integrated

2. **Launch Requirements**
   - Minimum Android 8.0 (API 26)
   - Target latest SDK
   - ProGuard rules configured
   - App Bundle generation
   - Privacy policy implemented

3. **Post-launch Monitoring**
   - Crash reporting via Firebase Crashlytics
   - Performance monitoring for key flows
   - User engagement metrics
   - Emergency mode usage patterns
   - Quest completion rates

This implementation guide provides the complete technical specification for building the Hogwarts Task Manager exactly as designed, with all features supporting neurodivergent users through gamification and thoughtful UX.
