# Grocery Girl Fall 🛒

A clean and aesthetic grocery shopping list app for Android, built with Kotlin and modern Android architecture components. Version 2.0 with enhanced features like reminders, exports, and a modern edge-to-edge UI.

## Features

- **Add Grocery Items**: Create items with name, quantity, or measurement units.
- **Manage Cart**: Toggle items as "in cart" with visual feedback.
- **Edit & Delete**: Modify existing items or remove them with undo support.
- **Paste & Import**: Quickly import a list of items from your clipboard.
- **Export & Share**: Save your list to a text file and share it via other apps.
- **Smart Reminders**: Schedule notifications to remind you when it's time to shop.
- **Edge-to-Edge UI**: Modern immersive experience with content drawing behind system bars.
- **Navigation Drawer**: Easy access to advanced features like clearing all, export, and themes.
- **Light/Dark Theme**: Beautifully crafted themes for day and night use.
- **Material Design 3**: Modern UI following Material You guidelines.

## Tech Stack

- **Language**: Kotlin (K2 mode)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite) with **KSP** (Kotlin Symbol Processing)
- **UI**: XML Layouts with ViewBinding
- **Background Tasks**: AlarmManager (for exact alarm scheduling)
- **Min SDK**: 24+
- **JDK**: 17
- **Build**: Gradle 8.7.0 (Kotlin DSL)

## Dependencies

| Library | Purpose |
|---------|---------|
| AndroidX Core KTX | Modern Kotlin extensions for Android |
| Material Design (M3) | Google's latest UI components |
| Room Persistence | Robust local database handling with KSP |
| Lifecycle (ViewModel + LiveData) | Reactive UI updates |
| Coroutines | High-performance asynchronous operations |
| ConstraintLayout | Flexible layout positioning |
| RecyclerView | Efficient list rendering with DiffUtil |
| DrawerLayout | Navigation drawer support |

All dependencies are sourced exclusively from **Google Maven** and **Maven Central** — official, verified repositories only.

## Project Structure

```
app/
├── src/main/
│   ├── java/com/grocerygirlfall/app/
│   │   ├── data/
│   │   │   ├── entity/              # GroceryItem data model
│   │   │   ├── dao/                 # Room DAO (GroceryDao)
│   │   │   ├── database/            # AppDatabase singleton
│   │   │   └── repository/          # GroceryRepository abstraction
│   │   ├── receiver/
│   │   │   ├── BootReceiver.kt      # Reschedules reminders after reboot
│   │   │   └── ReminderReceiver.kt  # Fires notification on alarm trigger
│   │   ├── ui/
│   │   │   ├── activity/            # MainActivity (edge-to-edge, drawer, insets)
│   │   │   ├── adapter/             # GroceryAdapter with DiffUtil
│   │   │   ├── dialog/              # AddEditItem, PasteList, Reminder dialogs
│   │   │   └── viewmodel/           # GroceryViewModel
│   │   └── util/
│   │       ├── ExportManager.kt     # TXT export via MediaStore / legacy + sharing
│   │       ├── GroceryListParser.kt # Smart clipboard text parser
│   │       ├── PreferenceManager.kt # SharedPreferences wrapper (theme, reminders)
│   │       ├── ReminderManager.kt   # AlarmManager exact-alarm scheduling
│   │       └── ThemeManager.kt      # Light/dark theme toggle
│   └── res/
│       ├── layout/          # XML layouts (activity, dialogs, item, nav header)
│       ├── values/          # Colors, themes, strings, arrays, attrs
│       ├── values-night/    # Dark theme overrides
│       ├── drawable/        # Vector icons and dialog backgrounds
│       ├── drawable-night/  # Night-mode drawable overrides
│       ├── menu/            # Toolbar overflow + navigation drawer menus
│       └── xml/             # Backup rules, FileProvider paths
```

## Getting Started

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd Grocery-Girl-Fall-Android
   ```

2. **Open in Android Studio**
   - Use Android Studio Narwhal 2025.1.3 or later.
   - Wait for Gradle Sync to complete.

3. **Run the app**
   - Connect an Android device (API 24+) and click "Run".

## Usage

### Importing a List
Open the navigation drawer and select **"Paste List"**. You can paste a multi-line list of items, and the app will automatically parse them and skip duplicates.

### Setting Reminders
Select **"Set Reminder"** from the drawer or overflow menu. Grant notification permissions (Android 13+) to receive a shopping alert at your chosen time.

### Exporting
Use the **"Export List"** feature to generate a `.txt` file of your current items. You can immediately share this via SMS, Email, or other apps.

### Navigation
- Tap the **Hamburger Icon** or swipe from the left to open the menu.
- Tap the **Theme Toggle** in the menu to switch manually between light and dark modes.

## Security & Quality

- **Verified Dependencies**: All project dependencies are sourced from official Google and Maven repositories.
- **Modern Standards**: Uses `OnBackPressedDispatcher` for navigation and `WindowInsets` for edge-to-edge layout management.
- **Database Migration**: Room migration (v1 → v2) ensures data is preserved across schema updates.

## Contributing

1. Fork the repository.
2. Create a feature branch.
3. Submit a pull request.

## License

This project is open source and available for educational purposes.

---

**Built with ❤️ using Kotlin and Android Architecture Components**
