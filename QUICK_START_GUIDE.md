# Hogwarts Task Manager - Quick Start Guide

## 🚀 Getting Started

### Step 1: Open the Project
```bash
# In Android Studio:
File → Open → Navigate to /home/m/AndroidStudioProjects/tq/
```

### Step 2: Sync Gradle
- Wait for "Gradle Sync" to complete automatically
- This will download all dependencies (~2-5 minutes first time)
- You'll see "Gradle sync finished" when ready

### Step 3: Run the App
1. **Start an emulator** OR **connect a physical device**
2. Click the green **Run** button (▶️)
3. Select your device
4. Wait for build and installation

### Step 4: First Launch Experience
1. **Sorting Ceremony** screen appears
2. Tap a theme to expand:
   - **Hogwarts** - Harry Potter themed
   - **Middle Earth** - Lord of the Rings themed
   - **MCU** - Marvel Cinematic Universe themed
   - **Professional** - Clean and focused
3. Select your faction
4. Tap "Begin Your Adventure"
5. You're in! 🎉

---

## 🎮 Using the App

### Creating Your First Quest
1. Tap the **+ button** (bottom right)
2. Fill in:
   - **Title**: "Learn Android Development"
   - **Description**: Optional details
   - **Priority**: Choose from Critical/High/Medium/Low
   - **Energy**: How much effort required
   - **Duration**: Estimated minutes
3. Tap "Create Quest"
4. Quest appears on dashboard!

### Completing a Quest
**Method 1 - Swipe Gesture:**
- Swipe the quest card **right** ➡️
- Celebration dialog appears!
- XP increases, might level up!

**Method 2 - Details:**
- Tap the quest card
- View full details
- Tap "Start Quest"
- Complete when done

### Deferring a Quest
- Swipe the quest card **left** ⬅️
- Quest moved to later (no shame!)
- Counter tracks deferrals

---

## 🎯 Key Features to Try

### Dashboard (Home)
- See your level and XP progress
- View current streak 🔥
- Today's quest list
- Quick stats

### Bottom Navigation
Four main sections:
- **🏠 Dashboard** - Main hub
- **📋 Quests** - All quests
- **👤 Character** - Your stats
- **❤️ Support** - Emergency mode

### Emergency Mode ❤️
**When overwhelmed:**
1. Tap heart icon (top bar) OR bottom nav
2. Take breathing exercise (guided)
3. Select your mood
4. Options:
   - "Defer Everything" - Move all tasks
   - "One Tiny Thing" - Suggests easiest task

### Theme Switching
1. Dashboard → Settings (⚙️ top right)
2. Choose Theme section
3. Select: Hogwarts / Middle Earth / MCU / Professional
4. **Entire app changes instantly!**

### Light/Dark Mode
- Settings → Color Mode
- Choose: Light / Dark / System
- Applies to current theme

### Character Sheet
- Bottom nav → Character (👤)
- See:
  - Current level
  - Total XP earned
  - Streak count
  - Quests completed
  - Unlocked rewards

### Habits (Daily)
- Bottom nav → Character → "View All" rewards
- Or navigate via dashboard
- Create daily habits
- Build streaks for bonus XP

---

## 💡 Pro Tips

### Maximize XP
- Complete quests on time = bonus XP
- Build daily streaks = multiplier
- Overcome procrastination (after deferrals) = extra XP
- Complete critical priority = 2x XP
- High energy tasks = 1.3x XP

### Stay Motivated
- First quest of day = special celebration
- Level up unlocks rewards
- 7-day streak = milestone bonus
- Check character sheet for progress

### Emergency Mode
- Use when genuinely overwhelmed
- No judgment, just support
- Breathing exercise actually helps!
- Defer all is okay sometimes

### Organizing Quests
- Use priority wisely:
  - **Critical** = Must do today
  - **High** = Important, soon
  - **Medium** = Normal tasks
  - **Low** = When you can

- Energy levels help scheduling:
  - **High** = Do when fresh (morning)
  - **Medium** = Anytime
  - **Low** = Easy wins (evening)

---

## 🎨 Customization

### Animation Speed
Settings → Animation Speed slider
- 0 = No animations (ADHD-friendly)
- 300 = Normal
- 500 = Slower, easier to follow

### Color Intensity
Settings → Color Intensity
- **Pastel** - Soft, gentle
- **Normal** - Standard
- **Vibrant** - Bold, energetic

### Density (Per Screen)
- Stored automatically
- Adapts to your preference

---

## 🔧 Troubleshooting

### App Won't Build
```bash
# Try cleaning:
./gradlew clean
./gradlew build

# Or in Android Studio:
Build → Clean Project
Build → Rebuild Project
```

### Gradle Sync Issues
```bash
# In Android Studio:
File → Invalidate Caches → Invalidate and Restart
```

### Emulator Not Starting
- AVD Manager → Create new device
- Recommended: Pixel 5, API 35
- Allocate 2GB+ RAM

### App Crashes
- Check Logcat in Android Studio
- Look for error messages
- Database usually initializes automatically

### Data Reset (If Needed)
```bash
# Uninstall and reinstall:
./gradlew uninstallAll
./gradlew installDebug
```

---

## 📱 Manual Testing Checklist

After running, test these flows:

**Basic Flow:**
1. ✅ Complete onboarding
2. ✅ Create a quest
3. ✅ Swipe right to complete
4. ✅ See celebration
5. ✅ Check XP increased
6. ✅ Navigate bottom bar

**Advanced:**
1. ✅ Switch themes (all 4)
2. ✅ Toggle light/dark mode
3. ✅ Create 5+ quests
4. ✅ Defer a quest (swipe left)
5. ✅ View quest details
6. ✅ Edit a quest
7. ✅ Use emergency mode
8. ✅ Check character stats

**Stress Test:**
1. ✅ Create 20+ quests
2. ✅ Scroll smoothly
3. ✅ Complete many rapidly
4. ✅ Level up works
5. ✅ Kill app, reopen (data persists)

---

## 🎯 What to Expect

### On First Launch
- Sorting Ceremony
- User auto-created
- Database initialized
- Theme selection
- Redirect to dashboard

### Daily Use
- Open to dashboard
- See today's quests
- Swipe to complete
- Build streaks
- Level up over time
- Unlock rewards

### Progression
- Level 1 → 2: 100 XP
- Each level: 20% more XP needed
- Streaks provide multipliers
- Habits give consistent XP
- Rewards unlock at milestones

---

## 📚 Project Structure

```
app/src/main/java/com/example/tq/
├── data/           # Database, repositories
├── domain/         # Business logic
├── ui/
│   ├── screens/    # All UI screens
│   ├── components/ # Reusable widgets
│   ├── theme/      # Theming system
│   └── viewmodel/  # ViewModels
├── navigation/     # Navigation graph
└── di/             # Dependency injection
```

---

## 🎉 You're Ready!

**Enjoy your compassionate, gamified task manager!**

Questions or issues? Check:
- `APP_SUMMARY.md` - Full feature list
- `BUGS_FIXED.md` - Bug tracking
- `FINAL_VERIFICATION.md` - Complete verification report

**Happy questing! 🧙‍♂️✨**
