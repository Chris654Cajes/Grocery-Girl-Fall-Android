# Grocery Girl Fall 🛒

A clean and aesthetic grocery shopping list app for Android, built with Kotlin and modern Android architecture components.

## Features

- **Add Grocery Items**: Create items with name, quantity, or measurement units
- **Manage Cart**: Toggle items as "in cart" with visual feedback
- **Edit Items**: Modify existing items through an intuitive dialog
- **Delete Items**: Remove items with undo support via Snackbar
- **Clear All**: One-tap option to clear the entire list
- **Light/Dark Theme**: Automatic theme switching based on system preferences
- **Empty State**: Beautiful empty state when no items exist
- **Material Design 3**: Modern UI following Material You guidelines

## Tech Stack

- **Language**: Kotlin (K2 mode)
- **Architecture**: MVVM (Model-View-ViewModel)
- **Database**: Room (SQLite)
- **UI**: XML Layouts (No Jetpack Compose)
- **Min SDK**: 24+
- **JDK**: 17
- **IDE**: Android Studio Narwhal 2025.1.3 compatible

## Dependencies

- **AndroidX Core**: Core Android compatibility libraries
- **AndroidX AppCompat**: App compatibility support
- **Material Design**: Material 3 components
- **RecyclerView**: Efficient list display
- **Room**: Local database with LiveData support
- **Lifecycle**: ViewModel and LiveData for reactive UI
- **Coroutines**: Asynchronous operations

## Project Structure

```
app/
├── src/main/
│   ├── java/com/grocerygirlfall/app/
│   │   ├── data/
│   │   │   ├── entity/
│   │   │   │   └── GroceryItem.kt          # Data model
│   │   │   ├── dao/
│   │   │   │   └── GroceryDao.kt           # Database access
│   │   │   ├── database/
│   │   │   │   └── AppDatabase.kt          # Room database
│   │   │   └── repository/
│   │   │       └── GroceryRepository.kt    # Data abstraction
│   │   ├── ui/
│   │   │   ├── activity/
│   │   │   │   └── MainActivity.kt         # Main screen
│   │   │   ├── adapter/
│   │   │   │   └── GroceryAdapter.kt       # RecyclerView adapter
│   │   │   ├── dialog/
│   │   │   │   └── AddEditItemDialog.kt    # Add/Edit modal
│   │   │   └── viewmodel/
│   │   │       ├── GroceryViewModel.kt     # Business logic
│   │   │       └── GroceryViewModelFactory.kt
│   │   └── util/
│   │       └── PreferenceManager.kt        # Theme preferences
│   └── res/
│       ├── layout/                         # XML layouts
│       ├── values/                         # Colors, strings, themes
│       ├── values-night/                   # Dark theme overrides
│       ├── drawable/                       # Vector icons
│       └── menu/                           # Toolbar menu
```

## Design System

### Colors
- **Primary**: #FFAA75 (Warm orange)
- **Light Background**: #FFFFFF
- **Dark Background**: #121212
- **Cart Item Background**: #FFE4CC (light) / #2A1F15 (dark)

### Typography
- **Title**: 20sp, Bold
- **Subtitle**: 16sp, Medium
- **Body**: 14sp, Regular

## Getting Started

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd GroceryGirlFall
   ```

2. **Open in Android Studio**
   - Open Android Studio Narwhal 2025.1.3 or later
   - Select "Open an Existing Project"
   - Navigate to the GroceryGirlFall directory

3. **Sync Gradle**
   - Android Studio will automatically sync Gradle files
   - Wait for the sync to complete

4. **Run the app**
   - Connect an Android device or start an emulator (API 24+)
   - Click the "Run" button or press Shift+F10

## Usage

### Adding Items
1. Tap the floating action button (+) in the bottom right corner
2. Enter the item name
3. Choose between Quantity or Measurement mode using the toggle
4. Enter the quantity number or select a measurement unit
5. Tap "Save"

### Managing Cart
- Tap the checkbox next to an item to mark it as "in cart"
- Items in cart will have a different background color and reduced opacity
- Tap again to remove from cart

### Editing Items
- Tap the edit icon (pencil) on any item
- Modify the details in the dialog
- Tap "Save" to update

### Deleting Items
- Tap the delete icon (trash) on any item
- Use the "UNDO" button in the Snackbar to restore
- Use "Clear All" in the toolbar to remove all items

### Theme Switching
- The app automatically follows the system theme
- Light mode: Clean white background with orange accents
- Dark mode: Dark background with adjusted colors

## Database Schema

### GroceryItem Table
| Column | Type | Description |
|--------|------|-------------|
| id | Long (PK) | Auto-generated unique identifier |
| name | String | Item name |
| quantity | Int? | Optional quantity (numeric) |
| measurement | String? | Optional measurement unit (kg, g, L, etc.) |
| isInCart | Boolean | Cart status (default: false) |
| timestamp | Long | Creation timestamp |

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is open source and available for educational purposes.

## Acknowledgments

- Material Design 3 guidelines
- AndroidX libraries team
- Room persistence library

---

**Built with ❤️ using Kotlin and Android Architecture Components**