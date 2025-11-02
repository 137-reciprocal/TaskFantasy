# Technical Lead Guide: Hogwarts Task Manager Development

## Project Overview & Your Mission

You're building a mental health-focused task management system disguised as a game. This isn't just another to-do app - it's a support system for neurodivergent users who struggle with executive dysfunction, ADHD paralysis, and task initiation. The gamification isn't decoration; it's the core mechanism that makes productivity accessible when traditional methods fail.

Think of yourself as building a companion, not a taskmaster. Every design decision should ask: "Will this help someone on their worst day, not just their best?"

## Architecture Philosophy

### Why We're Using Clean Architecture

We're implementing a modified Clean Architecture pattern because our users need reliability above all else. When someone with ADHD is having a bad executive function day, our app cannot fail them. This means:

The database is the single source of truth. Never trust in-memory state alone - someone might close the app mid-thought and need everything exactly as they left it when they return. Room database with proper migrations ensures their progress is never lost.

The Repository pattern acts as our data gatekeeper. All data operations flow through repositories because we need centralized logic for syncing experience points, calculating streaks, and managing the complex relationships between quests, habits, and user progress. This isn't over-engineering - it's protecting our users from data inconsistencies that could break their trust.

ViewModels hold our business logic because Compose UI should be purely reactive. When a user is overwhelmed, the UI needs to respond instantly to their actions. No loading spinners for local operations, no janky animations that might trigger sensory issues.

## Core System Design

### Database Architecture Strategy

Start with the `UserProfile` entity as your anchor point. This isn't just user preferences - it's their entire progression state. Design this table to include:

Their current theme selection, but store it as configuration JSON so you can extend themes without database migrations. Include XP, level, house/faction, streak data, and emergency contact information. Add a `last_emergency_mode` timestamp - if they've used emergency mode recently, the app should subtly adjust difficulty.

For the `Quest` entity (our tasks), think beyond simple to-do items. Each quest needs energy_required (high/medium/low), estimated_duration, actual_duration (tracked after completion), urgency_level, and critically: `times_deferred` and `times_partially_completed`. These metrics let us learn user patterns and adjust.

Create a `DeferralHistory` table. This isn't for shaming - it's for pattern recognition. If someone always defers "call doctor" tasks, we can suggest breaking them into smaller quests or scheduling them for high-energy times.

The `Reward` system needs careful thought. Store both cosmetic rewards and functional ones. Functional rewards might include "Skip one daily habit guilt-free" or "Auto-sort tasks for today". Make rewards feel earned but accessible.

### State Management Philosophy

Use Kotlin Flow throughout, but understand why: Flows provide backpressure handling, which matters when users rapid-fire complete tasks during hyperfocus periods. They also allow us to combine multiple data streams elegantly - essential for calculating real-time XP, streak status, and daily progress simultaneously.

For UI state, implement a `UiState` sealed class pattern:
- `Loading` (with progress percentage when possible)
- `Success` (with the data)
- `Error` (with user-friendly messages and recovery actions)
- `Empty` (with motivational messages, not blank screens)

Never show empty states without guidance. "No quests yet" should become "Your adventure awaits! Create your first quest to begin earning XP."

### Navigation Architecture

Implement navigation with clear mental models. Users with ADHD often lose track of where they are in apps. Use a bottom navigation bar with maximum 4 items:
- Dashboard (home/overview)
- Quests (task list)
- Character (progress/rewards)
- Support (includes emergency mode)

Deep-linking is critical. Users should be able to return to any screen directly from notifications. Someone might set a reminder to check their daily habits - make sure that notification takes them directly there.

## Coding Standards & Practices

### Naming Conventions That Reduce Cognitive Load

Use descriptive names that tell a story. Instead of `taskCompleted()`, use `celebrateQuestCompletion()`. Instead of `updateUser()`, use `grantExperienceAndCheckLevelUp()`. Your code should read like documentation.

For suspend functions, prefix with verbs that indicate the operation type:
- `fetch*` for network operations (future-proofing)
- `load*` for database reads
- `save*` for database writes
- `calculate*` for complex computations
- `validate*` for input checking

### Error Handling That Builds Trust

Never use generic error messages. "Something went wrong" erodes user confidence. Instead:
- "Quest save interrupted - don't worry, we'll try again"
- "Can't load your character sheet right now - your progress is safe"
- "Energy calculation needs a moment - carry on, we'll catch up"

Implement exponential backoff for retries, but with user-visible progress. If saving fails, show "Attempting save... (try 2 of 3)" so users know the app is working for them.

### Performance Considerations for Neurodivergent Users

Reduce decision fatigue through smart defaults:
- Pre-select medium energy for new quests
- Default to 30-minute durations
- Auto-suggest quest names based on previous patterns

Implement aggressive caching but with clear invalidation. Daily habits should load instantly from cache, updating in background. XP calculations should be memo-ized within sessions.

Animation duration should be customizable. Some users with ADHD find animations helpful for tracking state changes, others find them distracting. Default to 300ms but allow adjustment from 0-500ms.

## UI/UX Implementation Strategy

### Adaptive Density System

Don't just implement three density modes - make them smart. Track which mode users prefer at different times. Someone might want Compact mode during morning hyperfocus but Spacious mode during evening wind-down.

Store density preference per screen. The Dashboard might be information-dense while Quest Creation stays spacious for clarity.

### Color System Architecture

Implement theme colors as semantic tokens, not hard-coded values:
- `questUrgentColor` not `redColor`
- `experienceGainedColor` not `greenColor`
- `energyLowColor` not `orangeColor`

This allows themes to maintain their personality while serving functional purposes. Hogwarts might use Gryffindor red for urgent, while MCU uses arc reactor blue.

### Component Design Philosophy

Every interactive component needs three states minimum:
1. Default (ready for interaction)
2. Active (being interacted with)
3. Completed (post-interaction feedback)

For quest cards specifically, implement swipe gestures:
- Swipe right: complete quest
- Swipe left: defer quest
- Long press: enter focus mode for that quest
- Tap: view details

But make all gestures discoverable through visual hints and optional tutorials.

### Celebration Mechanics

Implement a `CelebrationEngine` that scales rewards based on context:
- Completing first quest of the day: bigger celebration
- Breaking a streak: gentle encouragement, not shame
- Completing after multiple deferrals: extra recognition

Store celebration preferences per user. Some want confetti, others just want a subtle checkmark. Never force joy - let it be earned and optional.

## Emergency Mode Implementation

This is your most critical feature. Emergency mode needs its own simplified navigation stack, its own database queries (optimized for speed), and its own UI theme (always calming regardless of main theme).

When triggered, immediately:
1. Pause all notifications
2. Defer all non-critical quests to tomorrow
3. Switch to breathing exercise screen
4. Disable any gamification pressure

Track emergency mode usage patterns. If someone uses it every Monday, suggest adjusting Monday's quest load preemptively.

## Testing Strategy

### Critical User Journeys to Test

1. **The Overwhelm Spiral**: User has 15 overdue quests
   - Test that the app suggests breaking them down
   - Verify emergency mode is easily accessible
   - Ensure batch deferral works

2. **The Hyperfocus Session**: User completes 20 quests rapidly
   - Test that XP calculations don't lag
   - Verify celebrations don't stack overwhelming
   - Ensure database can handle rapid writes

3. **The Return After Absence**: User opens app after 2 weeks
   - Test that streaks handle gaps gracefully
   - Verify overdue quests don't create anxiety
   - Ensure welcome back message is encouraging

### Performance Benchmarks

- Cold start to interactive: <2 seconds
- Quest completion to celebration: <100ms
- Theme switch: <500ms
- Database query for daily quests: <50ms

## Data Flow Architecture

Think of data flow as a river system:

The Database is your lake - deep, persistent, reliable. All streams flow from and to here.

Repositories are your dams - controlling flow, preventing floods, ensuring consistent pressure.

ViewModels are your treatment plants - purifying data for consumption, adding business logic nutrients.

The UI is your distribution network - delivering clean, processed data exactly where users need it.

State flows downstream only. Never let UI components reach backward up the river. If the UI needs something, it asks its ViewModel, which asks its Repository, which queries the Database.

## Delegation Checkpoints

As you build, validate each milestone:

### Week 1-2: Foundation
- Database schema complete with test data
- Basic repository implementations
- Core data models with validation

### Week 3-4: Business Logic
- XP calculation engine
- Streak tracking system  
- Quest scheduling algorithm
- Emergency mode triggers

### Week 5-6: UI Framework
- Theme system with hot-swapping
- Navigation with deep linking
- Basic screens without styling

### Week 7-8: Polish
- Animations and celebrations
- Accessibility features
- Performance optimization
- Edge case handling

## Final Technical Notes

Remember that our users' brains work differently. They might:
- Close the app mid-thought and need perfect state restoration
- Hyperfocus and need the app to keep up with rapid input
- Experience time blindness and need gentle reminders
- Have rejection sensitive dysphoria and need encouragement not criticism

Every technical decision should serve these needs. We're not building software; we're building a support system that happens to be software.

Use coroutines liberally but wisely. Scope them properly - ViewModelScope for UI operations, GlobalScope only for critical emergency saves. 

Make the app resilient to process death. Use SavedStateHandle in ViewModels. Implement proper state restoration. Someone might switch away to answer a text and Android might kill our process - when they return, everything should be exactly as they left it.

The codebase should be a joy to maintain. Comment the "why" not the "what". Use TODO comments with issue tracker links. Write tests for the anxious cases, not just the happy paths.

You're not just coding an app. You're crafting a daily companion for people whose brains society wasn't built for. Build it with compassion, architect it with understanding, and code it with care.
