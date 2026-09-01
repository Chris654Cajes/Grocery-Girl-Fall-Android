# Grocery Girl Fall: Arcade Quest 🛒🎮

A clean, aesthetic, and gamified grocery shopping list app for Android. Built with Kotlin and modern Android architecture components, this app turns mundane shopping trips into an arcade adventure.

## Features

### 🎮 Gamification System
- **Level & XP**: Earn XP by adding and completing items. Level up to become a Grocery Legend.
- **Quest Log**: Conquer **Daily, Weekly, and Monthly** quests. From "Stock Up" (Daily) to "Grocery Legend" (Monthly).
- **Achievements**: Unlock specialized badges like "Century Club", "Streak Warrior", and "Tidy Shopper".
- **Daily Streaks**: Maintain your shopping momentum to earn bonus rewards.
- **Arcade HUD**: Real-time tracking of Level, XP progress, Coins, and Streaks.

### 📝 List Management
- **Smart Parsing**: Paste multi-line text in any format, and our parser will extract items automatically.
- **Quantities & Units**: Support for simple quantities (e.g., 2) or measurement units (e.g., 1.5 kg).
- **Undo Support**: Accidentally deleted an item? Restore it instantly with one tap.
- **Clear All**: Reset your quest log for a fresh start.

### 📤 Export & Sharing
- **PDF Reports**: Generate detailed, arcade-themed PDF reports of your shopping history.
- **PNG Quest Cards**: Create compact, shareable image cards of your list to show off your progress.
- **Multi-Share**: Export in both formats simultaneously and share via any app.

### ⏰ Smart Reminders
- **Precise Scheduling**: Set reminders for specific dates and times.
- **Weekly Repeats**: Automatically reschedule reminders for recurring shopping trips.
- **Notification Alerts**: Never forget an item with custom arcade-themed alerts.

### 🎨 Visuals & UI
- **Consolidated Actions**: All tools (Import, Export, Quests, etc.) are unified in a clean, themed Main Menu accessible via the triple-dot icon.
- **Intro & Tutorial**: A seamless onboarding experience for new users, introducing all arcade mechanics.
- **Theme Manager**: Switch between Light, Dark, and "Alien Neon" modes.
- **Edge-to-Edge**: Immersive UI that respects system bars and navigation areas.

## Tech Stack

- **Language**: Kotlin (K2 mode)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite) with **KSP** (Kotlin Symbol Processing)
- **UI**: XML Layouts with ViewBinding & ConstraintLayout
- **Background Tasks**: AlarmManager for precise notifications.
- **Min SDK**: 24+
- **JDK**: 17
- **Build**: Gradle 8.7.0 (Kotlin DSL)

## Project Structure

```
app/
├── src/main/
│   ├── java/com/grocerygirlfall/app/
│   │   ├── data/
│   │   │   ├── entity/              # Quest, Achievement, GroceryItem models
│   │   │   ├── dao/                 # Room DAOs (QuestDao, AchievementDao, etc.)
│   │   │   ├── database/            # AppDatabase with TypeConverters
│   │   │   └── repository/          # Data repository layer
│   │   ├── ui/
│   │   │   ├── activity/            # MainActivity & IntroActivity
│   │   │   ├── adapter/             # RecyclerView adapters (Grocery, Quest, Intro)
│   │   │   ├── dialog/              # Themed modals (MainMenu, Quests, Achievements)
│   │   │   └── viewmodel/           # GroceryViewModel central logic
│   │   └── util/
│   │       ├── GamificationManager.kt # XP, Level, and Quest evaluation engine
│   │       ├── ExportManager.kt     # Canvas-based PDF and PNG generation
│   │       ├── ThemeManager.kt      # Dynamic theme switching
│   │       └── ReminderManager.kt   # Exact alarm scheduling logic
```

## Getting Started

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Grocery-Girl-Fall-Android
   ```

2. **Open in Android Studio**
   - Use Android Studio Narwhal 2025.1.3 or later.
   - Perform a **Gradle Sync**.

3. **Run the app**
   - Connect an Android device (API 24+) and launch. The **Intro Tutorial** will guide you through the features on first run.

## License

This project is open source and available for educational purposes.

---

**Level up your life, one grocery item at a time.**
