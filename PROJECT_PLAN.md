# Grocery Girl Fall - Project Plan

## 📋 Project Overview
A grocery shopping list app with clean, aesthetic UI and theme customization.

## 🏗️ Project Structure

```
GroceryGirlFall/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/grocerygirlfall/app/
│   │   │   │   ├── data/
│   │   │   │   │   ├── entity/
│   │   │   │   │   │   └── GroceryItem.kt
│   │   │   │   │   ├── dao/
│   │   │   │   │   │   └── GroceryDao.kt
│   │   │   │   │   ├── database/
│   │   │   │   │   │   └── AppDatabase.kt
│   │   │   │   │   └── repository/
│   │   │   │   │       └── GroceryRepository.kt
│   │   │   │   ├── ui/
│   │   │   │   │   ├── activity/
│   │   │   │   │   │   └── MainActivity.kt
│   │   │   │   │   ├── viewmodel/
│   │   │   │   │   │   └── GroceryViewModel.kt
│   │   │   │   │   ├── adapter/
│   │   │   │   │   │   └── GroceryAdapter.kt
│   │   │   │   │   └── dialog/
│   │   │   │   │       └── AddEditItemDialog.kt
│   │   │   │   └── util/
│   │   │   │       └── PreferenceManager.kt
│   │   │   ├── res/
│   │   │   │   ├── layout/
│   │   │   │   │   ├── activity_main.xml
│   │   │   │   │   ├── dialog_add_edit_item.xml
│   │   │   │   │   └── item_grocery.xml
│   │   │   │   ├── values/
│   │   │   │   │   ├── colors.xml
│   │   │   │   │   ├── strings.xml
│   │   │   │   │   ├── themes.xml
│   │   │   │   │   └── arrays.xml
│   │   │   │   ├── values-night/
│   │   │   │   │   └── themes.xml
│   │   │   │   ├── drawable/
│   │   │   │   │   ├── ic_add.xml
│   │   │   │   │   ├── ic_check.xml
│   │   │   │   │   ├── ic_delete.xml
│   │   │   │   │   ├── ic_edit.xml
│   │   │   │   │   ├── ic_clear_all.xml
│   │   │   │   │   └── item_background.xml
│   │   │   │   ├── menu/
│   │   │   │   │   └── menu_main.xml
│   │   │   │   └── mipmap-*/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## 🔄 MVVM Data Flow

```
User Interaction (UI)
        ↓
    Activity/Fragment
        ↓
    ViewModel (GroceryViewModel)
        ↓
    Repository (GroceryRepository)
        ↓
    Database (Room - AppDatabase)
        ↓
    LiveData/StateFlow returns to ViewModel
        ↓
    UI observes and updates
```

## 📱 UI Screen Breakdown

### 1. Main Screen (MainActivity)
- **Header**: App title + Clear All button
- **Content**: RecyclerView displaying grocery items
- **FAB**: Floating Action Button to add new items
- **Empty State**: Shown when no items exist

### 2. Add/Edit Item Modal (Dialog)
- **Item Name**: EditText for item name
- **Input Mode Toggle**: Switch between Quantity and Measurement
- **Quantity Mode**: Numeric input field
- **Measurement Mode**: Dropdown spinner (kg, g, L, pcs, etc.)
- **Action Buttons**: Save and Cancel

### 3. Grocery Item Row
- **Item Name**: Primary text
- **Quantity/Measurement**: Secondary text
- **Checkbox**: Toggle cart status
- **Edit Button**: Open edit modal
- **Delete Button**: Remove item
- **Visual Indicator**: Background color change when in cart

## 🗄️ Database Design

### Entity: GroceryItem
```kotlin
@Entity(tableName = "grocery_items")
data class GroceryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "quantity") val quantity: Int? = null,
    @ColumnInfo(name = "measurement") val measurement: String? = null,
    @ColumnInfo(name = "is_in_cart") val isInCart: Boolean = false,
    @ColumnInfo(name = "timestamp") val timestamp: Long = System.currentTimeMillis()
)
```

### DAO: GroceryDao
- `@Insert suspend fun insert(item: GroceryItem): Long`
- `@Update suspend fun update(item: GroceryItem)`
- `@Delete suspend fun delete(item: GroceryItem)`
- `@Query("SELECT * FROM grocery_items ORDER BY timestamp DESC") fun getAllItems(): LiveData<List<GroceryItem>>`
- `@Query("DELETE FROM grocery_items") suspend fun clearAll()`

### Database: AppDatabase
- Single database with GroceryItem entity
- Version 1
- Type converters if needed

## 🎨 Design System

### Colors
- **Primary**: #FFAA75
- **Light Background**: #FFFFFF
- **Dark Background**: #121212
- **Text Primary**: #000000 (light) / #FFFFFF (dark)
- **Text Secondary**: #666666 (light) / #AAAAAA (dark)
- **Cart Item Background**: #FFE4CC (light) / #2A1F15 (dark)

### Typography
- **Title**: 20sp, Bold
- **Subtitle**: 16sp, Medium
- **Body**: 14sp, Regular
- **Caption**: 12sp, Regular

### Spacing
- **Small**: 8dp
- **Medium**: 16dp
- **Large**: 24dp

## 🚀 Implementation Steps

1. ✅ Create project structure and configuration files
2. ⏳ Create database layer (Entity, DAO, Database)
3. ⏳ Create Repository
4. ⏳ Create ViewModel
5. ⏳ Create UI layouts (XML)
6. ⏳ Create Adapter for RecyclerView
7. ⏳ Create Dialog for Add/Edit
8. ⏳ Create MainActivity
9. ⏳ Implement theme switching
10. ⏳ Test and polish

## 📦 Dependencies Required

- AndroidX Core
- AndroidX AppCompat
- AndroidX ConstraintLayout
- AndroidX RecyclerView
- Room (Runtime, Compiler)
- Lifecycle (ViewModel, LiveData)
- Kotlin Coroutines
- Material Design